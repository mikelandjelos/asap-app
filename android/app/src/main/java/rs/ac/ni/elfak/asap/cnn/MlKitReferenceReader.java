package rs.ac.ni.elfak.asap.cnn;

import android.graphics.Bitmap;
import androidx.camera.core.ImageProxy;
import com.google.android.gms.tasks.Tasks;
import com.google.mlkit.vision.barcode.BarcodeScanner;
import com.google.mlkit.vision.barcode.BarcodeScannerOptions;
import com.google.mlkit.vision.barcode.BarcodeScanning;
import com.google.mlkit.vision.barcode.common.Barcode;
import com.google.mlkit.vision.common.InputImage;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Reference reader for the phone measurement only (T-015/C3, debug build with {@code -Pasap.reader=mlkit}): Google's
 * bundled ML Kit barcode model reads the same CameraX frames under the same check-digit filter and the same
 * confirmation rule as our reader. It is never part of our reader and its reads are logged as {@code source=MLKIT}.
 */
final class MlKitReferenceReader implements FrameReader {

    private final BarcodeScanner scanner = BarcodeScanning.getClient(new BarcodeScannerOptions.Builder()
            .setBarcodeFormats(Barcode.FORMAT_EAN_13, Barcode.FORMAT_EAN_8, Barcode.FORMAT_UPC_A, Barcode.FORMAT_UPC_E)
            .build());

    @Override
    public CnnBarcodeReader.Frame read(ImageProxy image) throws Exception {
        long t0 = System.nanoTime();
        Bitmap bitmap = image.toBitmap();  // same frame conversion as our reader
        List<Barcode> found = Tasks.await(scanner.process(
                InputImage.fromBitmap(bitmap, image.getImageInfo().getRotationDegrees())));
        List<String> values = new ArrayList<>();
        for (Barcode b : found) {
            if (b.getRawValue() != null) {
                values.add(b.getRawValue());
            }
        }
        // the same acceptance as one decoder in our vote: one unambiguous check-digit-valid value, else nothing
        String v = ReadVote.vote(values, Collections.emptyList());
        long ms = (System.nanoTime() - t0) / 1_000_000;
        return new CnnBarcodeReader.Frame(v, v == null ? "none" : "mlkit", null, 0, ms);
    }

    @Override
    public String source() {
        return "MLKIT";
    }

    @Override
    public void close() {
        scanner.close();
    }
}
