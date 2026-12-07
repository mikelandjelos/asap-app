package rs.ac.ni.elfak.asap.cnn;

import java.util.ArrayList;
import java.util.List;

/**
 * Heatmap → barcode boxes, as in notebook 09 (Zharkov segmentation, BarBeR reading protocol): pixels with barcode
 * probability above {@link #THRESHOLD} form 8-connected regions; regions larger than the minimum area whose mean
 * 1D probability is at least 0.5 become boxes, strongest first. Pure Java, checked against the notebook's
 * post-processing by {@code BarcodeLocalizerParityTest}.
 */
public final class BarcodeLocalizer {

    public static final float THRESHOLD = 0.4f;
    /** Notebook 09 choice: minimum area 30 heatmap pixels at input edge 320, scaled to edge 480. */
    public static final double MIN_AREA = 30 * (480.0 / 320) * (480.0 / 320);

    /** Box in heatmap pixels, half-open: [x0, x1) × [y0, y1). */
    public static final class Box {
        public final int x0, y0, x1, y1;
        public final float confidence;

        Box(int x0, int y0, int x1, int y1, float confidence) {
            this.x0 = x0;
            this.y0 = y0;
            this.x1 = x1;
            this.y1 = y1;
            this.confidence = confidence;
        }
    }

    private BarcodeLocalizer() {
    }

    /**
     * @param det barcode probability per heatmap pixel, row-major
     * @param oneD probability that the barcode is 1D (vs 2D), row-major
     */
    public static List<Box> locate(float[] det, float[] oneD, int w, int h) {
        boolean[] on = new boolean[w * h];
        for (int i = 0; i < on.length; i++) {
            on[i] = det[i] > THRESHOLD;
        }
        boolean[] seen = new boolean[w * h];
        int[] stack = new int[w * h];
        List<Box> boxes = new ArrayList<>();
        for (int start = 0; start < on.length; start++) {
            if (!on[start] || seen[start]) {
                continue;
            }
            int top = 0, count = 0, edge = 0;
            int x0 = w, y0 = h, x1 = -1, y1 = -1;
            double detSum = 0, oneDSum = 0;
            stack[top++] = start;
            seen[start] = true;
            while (top > 0) {
                int p = stack[--top];
                int x = p % w, y = p / w;
                count++;
                detSum += det[p];
                oneDSum += oneD[p];
                x0 = Math.min(x0, x);
                y0 = Math.min(y0, y);
                x1 = Math.max(x1, x);
                y1 = Math.max(y1, y);
                boolean border = false;
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dx = -1; dx <= 1; dx++) {
                        if (dx == 0 && dy == 0) {
                            continue;
                        }
                        int nx = x + dx, ny = y + dy;
                        if (nx < 0 || ny < 0 || nx >= w || ny >= h) {
                            border |= dx == 0 || dy == 0;
                            continue;
                        }
                        int q = ny * w + nx;
                        if (!on[q]) {
                            border |= dx == 0 || dy == 0;
                        } else if (!seen[q]) {
                            seen[q] = true;
                            stack[top++] = q;
                        }
                    }
                }
                if (border) {
                    edge++;
                }
            }
            // OpenCV's contour area runs through boundary pixel centres: about half a pixel less per boundary pixel.
            double area = count - edge / 2.0;
            if (area <= MIN_AREA || oneDSum / count < 0.5) {
                continue;
            }
            boxes.add(new Box(x0, y0, x1 + 1, y1 + 1, (float) (detSum / count)));
        }
        boxes.sort((a, b) -> Float.compare(b.confidence, a.confidence));
        return boxes;
    }
}
