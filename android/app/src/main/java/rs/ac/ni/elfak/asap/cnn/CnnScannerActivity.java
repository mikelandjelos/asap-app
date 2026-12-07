package rs.ac.ni.elfak.asap.cnn;

import android.Manifest;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.Bundle;
import android.util.Log;
import android.util.Size;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;
import androidx.camera.core.CameraSelector;
import androidx.camera.core.ImageAnalysis;
import androidx.camera.core.Preview;
import androidx.camera.core.resolutionselector.ResolutionSelector;
import androidx.camera.core.resolutionselector.ResolutionStrategy;
import androidx.camera.lifecycle.ProcessCameraProvider;
import androidx.camera.view.PreviewView;
import androidx.core.content.ContextCompat;
import java.util.Locale;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import rs.ac.ni.elfak.asap.BuildConfig;
import rs.ac.ni.elfak.asap.R;

/**
 * Own barcode scanner (T-015): CameraX frames → {@link CnnBarcodeReader} → value confirmed in two consecutive frames.
 * Result extras: {@link #EXTRA_VALUE}. {@link #RESULT_MODEL_FAILED} tells the caller the CNN could not be loaded,
 * so it may fall back to Google Code Scanner. Every confirmed read is logged with tag {@code ASAP_CNN}.
 */
public final class CnnScannerActivity extends AppCompatActivity {

    public static final String EXTRA_VALUE = "value";
    public static final int RESULT_MODEL_FAILED = 2;
    public static final String TAG = "ASAP_CNN";
    private static final String PREFS = "scanner";
    private static final String PREF_MLKIT = "mlkit_reference";

    private final ExecutorService analysis = Executors.newSingleThreadExecutor();
    private ReadVote.Confirmer confirmer = new ReadVote.Confirmer();
    private CnnBarcodeReader cnnReader;
    private MlKitReferenceReader mlKitReader;  // created only when the reference switch is turned on
    private FrameReader reader;  // used and swapped only on the analysis thread
    private PreviewView preview;
    private BoxView overlay;
    private long firstFrameNs;
    private int frames;
    private volatile boolean done;

    private final ActivityResultLauncher<String> permission = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    start();
                } else {
                    setResult(RESULT_CANCELED);
                    finish();
                }
            });

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.BLACK);
        preview = new PreviewView(this);
        preview.setScaleType(PreviewView.ScaleType.FILL_CENTER);
        overlay = new BoxView(this);
        TextView hint = new TextView(this);
        hint.setText(R.string.cnn_scanner_hint);
        hint.setTextColor(Color.WHITE);
        hint.setGravity(Gravity.CENTER);
        int padding = (int) (24 * getResources().getDisplayMetrics().density);
        hint.setPadding(padding, padding, padding, padding * 3);
        root.addView(preview, new FrameLayout.LayoutParams(-1, -1));
        root.addView(overlay, new FrameLayout.LayoutParams(-1, -1));
        root.addView(hint, new FrameLayout.LayoutParams(-1, -2, Gravity.BOTTOM));
        SwitchCompat reference = new SwitchCompat(this);
        reference.setText(R.string.cnn_scanner_reference);
        reference.setTextColor(Color.WHITE);
        reference.setShadowLayer(4, 0, 0, Color.BLACK);
        reference.setPadding(padding, padding / 2, padding, padding / 2);
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        boolean useMlKit = prefs.getBoolean(PREF_MLKIT, "mlkit".equals(BuildConfig.READER));
        reference.setChecked(useMlKit);
        reference.setOnCheckedChangeListener((button, on) -> {
            prefs.edit().putBoolean(PREF_MLKIT, on).apply();
            analysis.execute(() -> select(on));
        });
        root.addView(reference, new FrameLayout.LayoutParams(-2, -2, Gravity.TOP | Gravity.END));
        setContentView(root);
        setTitle(R.string.cnn_scanner_title);

        analysis.execute(() -> {
            try {
                cnnReader = new CnnBarcodeReader(getApplicationContext());
                select(useMlKit);
                runOnUiThread(this::requestCamera);
            } catch (Throwable t) {
                Log.w(TAG, "model failed to load", t);
                runOnUiThread(() -> {
                    setResult(RESULT_MODEL_FAILED);
                    finish();
                });
            }
        });
    }

    /**
     * Switches the frame reader (analysis thread only). The confirmation window and the timer restart, so a value is
     * always confirmed and timed by one reader and logged with that reader's source.
     */
    private void select(boolean mlKit) {
        if (mlKit && mlKitReader == null) {
            mlKitReader = new MlKitReferenceReader();
        }
        reader = mlKit ? mlKitReader : cnnReader;
        confirmer = new ReadVote.Confirmer();
        frames = 0;
        Log.i(TAG, "reader=" + reader.source());
    }

    private void requestCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) {
            start();
        } else {
            permission.launch(Manifest.permission.CAMERA);
        }
    }

    private void start() {
        var future = ProcessCameraProvider.getInstance(this);
        future.addListener(() -> {
            try {
                ProcessCameraProvider provider = future.get();
                Preview p = new Preview.Builder().build();
                p.setSurfaceProvider(preview.getSurfaceProvider());
                ImageAnalysis a = new ImageAnalysis.Builder()
                        .setResolutionSelector(new ResolutionSelector.Builder().setResolutionStrategy(
                                new ResolutionStrategy(new Size(1280, 720),
                                        ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER)).build())
                        .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                        .build();
                a.setAnalyzer(analysis, image -> {
                    try {
                        if (!done) {
                            analyse(image);
                        }
                    } catch (Throwable t) {
                        Log.w(TAG, "frame failed", t);
                    } finally {
                        image.close();
                    }
                });
                provider.unbindAll();
                provider.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, p, a);
            } catch (Exception e) {
                Log.w(TAG, "camera failed", e);
                setResult(RESULT_CANCELED);
                finish();
            }
        }, ContextCompat.getMainExecutor(this));
    }

    private void analyse(androidx.camera.core.ImageProxy image) throws Exception {
        if (frames++ == 0) {
            firstFrameNs = System.nanoTime();
        }
        CnnBarcodeReader.Frame f = reader.read(image);
        int rot = image.getImageInfo().getRotationDegrees();
        int w = image.getWidth(), h = image.getHeight();
        runOnUiThread(() -> overlay.show(f.box, w, h, rot, f.value != null));
        Log.d(TAG, String.format(Locale.ROOT, "frame=%d stage=%s modelMs=%d decodeMs=%d value=%s",
                frames, f.stage, f.modelMs, f.decodeMs, f.value));
        String confirmed = confirmer.offer(f.value);
        if (confirmed != null && !done) {
            done = true;
            long ms = (System.nanoTime() - firstFrameNs) / 1_000_000;
            Log.i(TAG, String.format(Locale.ROOT, "source=%s value=%s stage=%s frames=%d timeToValueMs=%d",
                    reader.source(), confirmed, f.stage, frames, ms));
            runOnUiThread(() -> {
                setResult(RESULT_OK, new Intent().putExtra(EXTRA_VALUE, confirmed));
                finish();
            });
        }
    }

    @Override
    protected void onDestroy() {
        done = true;
        analysis.execute(() -> {
            try {
                if (cnnReader != null) {
                    cnnReader.close();
                }
                if (mlKitReader != null) {
                    mlKitReader.close();
                }
            } catch (Exception ignored) {
                // closing on exit
            }
        });
        analysis.shutdown();
        super.onDestroy();
    }

    /** Draws the detected region over the preview (image buffer → upright → FILL_CENTER view coordinates). */
    static final class BoxView extends View {
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private RectF box;
        private boolean read;

        BoxView(Context c) {
            super(c);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(4 * c.getResources().getDisplayMetrics().density);
        }

        void show(Rect r, int w, int h, int rotation, boolean read) {
            this.read = read;
            if (r == null) {
                box = null;
            } else {
                int uw = rotation % 180 == 0 ? w : h, uh = rotation % 180 == 0 ? h : w;
                RectF u;
                switch (rotation) {
                    case 90: u = new RectF(h - r.bottom, r.left, h - r.top, r.right); break;
                    case 180: u = new RectF(w - r.right, h - r.bottom, w - r.left, h - r.top); break;
                    case 270: u = new RectF(r.top, w - r.right, r.bottom, w - r.left); break;
                    default: u = new RectF(r);
                }
                float s = Math.max(getWidth() / (float) uw, getHeight() / (float) uh);
                float dx = (getWidth() - uw * s) / 2, dy = (getHeight() - uh * s) / 2;
                box = new RectF(u.left * s + dx, u.top * s + dy, u.right * s + dx, u.bottom * s + dy);
            }
            invalidate();
        }

        @Override
        protected void onDraw(Canvas canvas) {
            if (box != null) {
                paint.setColor(read ? 0xFF0F8B8D : 0xFFF2A541);
                canvas.drawRoundRect(box, 12, 12, paint);
            }
        }
    }
}
