package rs.ac.ni.elfak.asap.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.util.TypedValue;
import android.view.MotionEvent;
import android.view.View;
import com.google.android.material.color.MaterialColors;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import rs.ac.ni.elfak.asap.network.V2ApiModels;

/**
 * "You vs themes" PCA(2) chart (D-033, D-039): the user's themes and the largest themes as bubbles sized by theme
 * size, or every theme as a small dot ("Show all", {@link ThemeMapLayout}); the user's history as dots, the latest
 * scan as a ring and "You" as a star. Tapping selects the nearest drawn theme.
 */
public final class ThemeMapView extends View {

    public interface OnThemeSelected {
        void onTheme(V2ApiModels.ThemePoint theme);
    }

    private final Paint bubble = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint bubbleStroke = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint selected = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dot = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint faint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mineFill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint star = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint label = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint labelHalo = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path starPath = new Path();
    private ThemeMapLayout layout = ThemeMapLayout.of(null, Collections.<String>emptyList(), false);
    private List<double[]> history = Collections.emptyList();
    private double[] latest;
    private double[] you;
    private V2ApiModels.ThemePoint chosen;
    private OnThemeSelected listener;
    private final RectF bounds = new RectF();
    private final List<RectF> placed = new ArrayList<>();

    public ThemeMapView(Context context, AttributeSet attrs) {
        super(context, attrs);
        int primary = MaterialColors.getColor(this, androidx.appcompat.R.attr.colorPrimary);
        int secondary = MaterialColors.getColor(this, com.google.android.material.R.attr.colorSecondary);
        int onSurface = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurface);
        bubble.setColor(primary);
        bubble.setAlpha(46);
        bubbleStroke.setStyle(Paint.Style.STROKE);
        bubbleStroke.setColor(primary);
        bubbleStroke.setAlpha(110);
        bubbleStroke.setStrokeWidth(dp(1));
        selected.setStyle(Paint.Style.STROKE);
        selected.setColor(primary);
        selected.setStrokeWidth(dp(2.5f));
        faint.setColor(onSurface);
        faint.setAlpha(70);
        mineFill.setColor(primary);
        mineFill.setAlpha(120);
        dot.setColor(secondary);
        dot.setAlpha(170);
        ring.setStyle(Paint.Style.STROKE);
        ring.setColor(secondary);
        ring.setStrokeWidth(dp(2.5f));
        star.setColor(secondary);
        label.setColor(onSurface);
        label.setTextSize(TypedValue.applyDimension(TypedValue.COMPLEX_UNIT_SP, 11, getResources().getDisplayMetrics()));
        labelHalo.set(label);
        labelHalo.setColor(MaterialColors.getColor(this, com.google.android.material.R.attr.colorSurface));
        labelHalo.setStyle(Paint.Style.STROKE);
        labelHalo.setStrokeWidth(dp(3));
        setClickable(true);
    }

    /**
     * @param focusLabels the user's top themes, most scanned first
     * @param showAll     draw every theme as a small dot instead of the user's and the largest themes as bubbles
     */
    public void setData(List<V2ApiModels.ThemePoint> themes, List<double[]> history, double[] latest, double[] you,
            List<String> focusLabels, boolean showAll) {
        this.history = history;
        this.latest = latest;
        this.you = you;
        layout = ThemeMapLayout.of(themes, focusLabels, showAll);
        if (chosen != null && !layout.visible().contains(chosen)) {
            chosen = null;
        }
        computeBounds();
        invalidate();
    }

    public void setOnThemeSelected(OnThemeSelected listener) {
        this.listener = listener;
    }

    private void computeBounds() {
        bounds.setEmpty();
        boolean first = true;
        List<double[]> all = new ArrayList<>(history);
        for (V2ApiModels.ThemePoint t : layout.visible()) {
            all.add(new double[] {t.x, t.y});
        }
        if (you != null) {
            all.add(you);
        }
        for (double[] p : all) {
            if (first) {
                bounds.set((float) p[0], (float) p[1], (float) p[0], (float) p[1]);
                first = false;
            } else {
                bounds.union((float) p[0], (float) p[1]);
            }
        }
        float pad = layout.showAll ? 0.05f : 0.12f;
        float padX = Math.max(bounds.width() * pad, 1e-2f);
        float padY = Math.max(bounds.height() * pad, 1e-2f);
        bounds.inset(-padX, -padY);
    }

    private float sx(double x) {
        return (float) (getPaddingLeft() + (x - bounds.left) / bounds.width() * (getWidth() - getPaddingLeft() - getPaddingRight()));
    }

    /** PCA y grows upwards on the chart. */
    private float sy(double y) {
        return (float) (getPaddingTop() + (bounds.bottom - y) / bounds.height() * (getHeight() - getPaddingTop() - getPaddingBottom()));
    }

    private float radius(V2ApiModels.ThemePoint t) {
        if (layout.showAll) {
            return layout.mine.contains(t) ? dp(4.5f) : dp(2.5f);
        }
        return dp(5) + dp(0.7f) * (float) Math.sqrt(t.size);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (layout.visible().isEmpty()) {
            return;
        }
        for (V2ApiModels.ThemePoint t : layout.dots) {
            canvas.drawCircle(sx(t.x), sy(t.y), radius(t), layout.mine.contains(t) ? mineFill : faint);
        }
        for (V2ApiModels.ThemePoint t : layout.bubbles) {
            float x = sx(t.x);
            float y = sy(t.y);
            canvas.drawCircle(x, y, radius(t), layout.mine.contains(t) ? mineFill : bubble);
            canvas.drawCircle(x, y, radius(t), bubbleStroke);
        }
        for (double[] p : history) {
            canvas.drawCircle(sx(p[0]), sy(p[1]), dp(3.5f), dot);
        }
        if (latest != null) {
            canvas.drawCircle(sx(latest[0]), sy(latest[1]), dp(9), ring);
        }
        if (you != null) {
            drawStar(canvas, sx(you[0]), sy(you[1]), dp(11));
        }
        placed.clear();
        if (chosen != null) {
            drawLabel(canvas, chosen, true);
        }
        for (V2ApiModels.ThemePoint t : layout.labelled) {
            if (t != chosen) {
                drawLabel(canvas, t, false);
            }
        }
        if (chosen != null) {
            canvas.drawCircle(sx(chosen.x), sy(chosen.y), radius(chosen) + dp(2), selected);
        }
    }

    /** Labels are drawn in priority order; one that would overlap an earlier label is skipped unless forced. */
    private void drawLabel(Canvas canvas, V2ApiModels.ThemePoint t, boolean force) {
        String text = t.label.length() <= 22 ? t.label : t.label.substring(0, 21) + "…";
        float width = label.measureText(text);
        float x = Math.max(getPaddingLeft(), Math.min(sx(t.x) - width / 2, getWidth() - getPaddingRight() - width));
        float y = sy(t.y) - radius(t) - dp(3);
        RectF box = new RectF(x - dp(2), y + label.ascent() - dp(1), x + width + dp(2), y + label.descent() + dp(1));
        if (!force) {
            for (RectF other : placed) {
                if (RectF.intersects(box, other)) {
                    return;
                }
            }
        }
        placed.add(box);
        canvas.drawText(text, x, y, labelHalo);
        canvas.drawText(text, x, y, label);
    }

    private void drawStar(Canvas canvas, float cx, float cy, float r) {
        starPath.reset();
        for (int i = 0; i < 10; i++) {
            double angle = Math.PI / 2 + i * Math.PI / 5;
            float rr = i % 2 == 0 ? r : r * 0.45f;
            float x = cx + (float) (rr * Math.cos(angle));
            float y = cy - (float) (rr * Math.sin(angle));
            if (i == 0) {
                starPath.moveTo(x, y);
            } else {
                starPath.lineTo(x, y);
            }
        }
        starPath.close();
        canvas.drawPath(starPath, star);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        List<V2ApiModels.ThemePoint> visible = layout.visible();
        if (event.getAction() == MotionEvent.ACTION_UP && !visible.isEmpty()) {
            V2ApiModels.ThemePoint best = null;
            float bestD = Float.MAX_VALUE;
            for (V2ApiModels.ThemePoint t : visible) {
                float dx = sx(t.x) - event.getX();
                float dy = sy(t.y) - event.getY();
                float d = dx * dx + dy * dy;
                if (d < bestD) {
                    bestD = d;
                    best = t;
                }
            }
            chosen = best;
            invalidate();
            if (listener != null && best != null) {
                listener.onTheme(best);
            }
            performClick();
        }
        return true;
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    private float dp(float v) {
        return v * getResources().getDisplayMetrics().density;
    }
}
