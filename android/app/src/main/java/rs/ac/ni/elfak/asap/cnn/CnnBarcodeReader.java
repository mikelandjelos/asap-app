package rs.ac.ni.elfak.asap.cnn;

import ai.onnxruntime.OnnxTensor;
import ai.onnxruntime.OrtEnvironment;
import ai.onnxruntime.OrtSession;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Rect;
import androidx.camera.core.ImageProxy;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import net.sourceforge.zbar.Config;
import net.sourceforge.zbar.Image;
import net.sourceforge.zbar.ImageScanner;
import net.sourceforge.zbar.Symbol;
import zxingcpp.BarcodeReader;

/**
 * The reader chosen in notebook 09: Zharkov segmentation CNN (BarBeR, fold 1, input edge 480) finds barcode regions;
 * zxing-cpp and ZBar read each padded region and vote ({@link ReadVote}); if no region gives a value, the whole frame
 * is decoded the same way. Runs entirely on the phone. Not thread-safe: one analysis thread.
 */
public final class CnnBarcodeReader implements FrameReader {

    static final int MODEL_EDGE = 480;
    /** BarBeR's crop padding, defined on a frame with a 1280 px longest edge. */
    static final int PADDING_AT_1280 = 20;

    /** One analysed frame. Coordinates are in the image buffer (sensor orientation). */
    public static final class Frame {
        public final String value;
        public final String stage;
        public final Rect box;
        public final long modelMs;
        public final long decodeMs;

        Frame(String value, String stage, Rect box, long modelMs, long decodeMs) {
            this.value = value;
            this.stage = stage;
            this.box = box;
            this.modelMs = modelMs;
            this.decodeMs = decodeMs;
        }
    }

    private final OrtEnvironment env = OrtEnvironment.getEnvironment();
    private final OrtSession session;
    private final BarcodeReader zxing;
    private final ImageScanner zbar;
    private byte[] gray = new byte[0];

    public CnnBarcodeReader(Context context) throws Exception {
        byte[] model;
        try (InputStream in = context.getAssets().open("zharkov480.onnx")) {
            model = readAll(in);
        }
        OrtSession.SessionOptions options = new OrtSession.SessionOptions();
        options.setIntraOpNumThreads(2);
        session = env.createSession(model, options);
        BarcodeReader.Options zo = new BarcodeReader.Options();
        zo.setFormats(EnumSet.of(BarcodeReader.Format.EAN_13, BarcodeReader.Format.EAN_8,
                BarcodeReader.Format.UPC_A, BarcodeReader.Format.UPC_E));
        zxing = new BarcodeReader(zo);
        zbar = new ImageScanner();
        zbar.setConfig(0, Config.ENABLE, 0);
        for (int symbol : new int[]{Symbol.EAN13, Symbol.EAN8, Symbol.UPCA, Symbol.UPCE}) {
            zbar.setConfig(symbol, Config.ENABLE, 1);
        }
    }

    @Override
    public Frame read(ImageProxy image) throws Exception {
        int w = image.getWidth(), h = image.getHeight();
        copyLuma(image, w, h);
        Bitmap color = image.toBitmap();

        long t0 = System.nanoTime();
        double s = (double) MODEL_EDGE / Math.max(w, h);
        int sw = (int) Math.round(w * s), sh = (int) Math.round(h * s);
        Bitmap small = Bitmap.createScaledBitmap(color, sw, sh, true);
        int[] px = new int[sw * sh];
        small.getPixels(px, 0, sw, 0, 0, sw, sh);
        FloatBuffer input = FloatBuffer.allocate(3 * sw * sh);
        int plane = sw * sh;
        float[] chw = new float[3 * plane];
        for (int i = 0; i < plane; i++) {  // the model was trained on OpenCV images: BGR, scaled to [0, 1]
            int p = px[i];
            chw[i] = (p & 0xff) / 255f;
            chw[plane + i] = ((p >> 8) & 0xff) / 255f;
            chw[2 * plane + i] = ((p >> 16) & 0xff) / 255f;
        }
        input.put(chw).rewind();
        List<BarcodeLocalizer.Box> boxes;
        int hw, hh;
        try (OnnxTensor tensor = OnnxTensor.createTensor(env, input, new long[]{1, 3, sh, sw});
             OrtSession.Result out = session.run(Collections.singletonMap("image", tensor))) {
            float[][][][] heat = (float[][][][]) out.get(0).getValue();
            hh = heat[0][0].length;
            hw = heat[0][0][0].length;
            float[] det = new float[hw * hh], oneD = new float[hw * hh];
            for (int y = 0; y < hh; y++) {
                System.arraycopy(heat[0][0][y], 0, det, y * hw, hw);
                System.arraycopy(heat[0][1][y], 0, oneD, y * hw, hw);
            }
            boxes = BarcodeLocalizer.locate(det, oneD, hw, hh);
        }
        long modelMs = (System.nanoTime() - t0) / 1_000_000;

        long t1 = System.nanoTime();
        double f = (double) w / hw;  // heatmap px -> frame px (one scale for both axes, as in notebook 09)
        int pad = (int) Math.round(PADDING_AT_1280 * Math.max(w, h) / 1280.0);
        for (BarcodeLocalizer.Box b : boxes) {
            Rect r = new Rect(Math.max(0, (int) (b.x0 * f) - pad), Math.max(0, (int) (b.y0 * f) - pad),
                    Math.min(w, (int) (b.x1 * f) + pad), Math.min(h, (int) (b.y1 * f) + pad));
            if (r.width() <= pad || r.height() <= pad) {
                continue;
            }
            String v = ReadVote.vote(readZxing(color, r), readZbar(w, h, r));
            if (v != null) {
                return new Frame(v, "cnn", r, modelMs, (System.nanoTime() - t1) / 1_000_000);
            }
        }
        Rect all = new Rect(0, 0, w, h);
        String v = ReadVote.vote(readZxing(color, all), readZbar(w, h, all));
        Rect shown = boxes.isEmpty() ? null : scaled(boxes.get(0), f, w, h);
        return new Frame(v, v == null ? "none" : "full", shown, modelMs, (System.nanoTime() - t1) / 1_000_000);
    }

    private static Rect scaled(BarcodeLocalizer.Box b, double f, int w, int h) {
        return new Rect((int) (b.x0 * f), (int) (b.y0 * f), Math.min(w, (int) (b.x1 * f)), Math.min(h, (int) (b.y1 * f)));
    }

    private List<String> readZxing(Bitmap color, Rect r) {
        List<String> out = new ArrayList<>();
        for (BarcodeReader.Result res : zxing.read(color, r, 0)) {
            if (res.getText() != null) {
                out.add(res.getText());
            }
        }
        return out;
    }

    private List<String> readZbar(int w, int h, Rect r) {
        Image img = new Image(w, h, "Y800");
        img.setData(gray);
        img.setCrop(r.left, r.top, r.width(), r.height());
        List<String> out = new ArrayList<>();
        try {
            if (zbar.scanImage(img) > 0) {
                for (Symbol sym : zbar.getResults()) {
                    out.add(sym.getData());
                }
            }
        } finally {
            img.destroy();
        }
        return out;
    }

    private void copyLuma(ImageProxy image, int w, int h) {
        if (gray.length != w * h) {
            gray = new byte[w * h];
        }
        ImageProxy.PlaneProxy y = image.getPlanes()[0];
        ByteBuffer buf = y.getBuffer();
        int stride = y.getRowStride();
        for (int row = 0; row < h; row++) {
            buf.position(row * stride);
            buf.get(gray, row * w, w);
        }
        buf.rewind();
    }

    private static byte[] readAll(InputStream in) throws java.io.IOException {
        java.io.ByteArrayOutputStream out = new java.io.ByteArrayOutputStream();
        byte[] chunk = new byte[16384];
        for (int n; (n = in.read(chunk)) > 0; ) {
            out.write(chunk, 0, n);
        }
        return out.toByteArray();
    }

    @Override
    public String source() {
        return "CNN";
    }

    @Override
    public void close() throws Exception {
        session.close();
        zbar.destroy();
    }

}
