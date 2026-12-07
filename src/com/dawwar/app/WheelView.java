package com.dawwar.app;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Rect;
import android.graphics.RectF;
import android.os.SystemClock;
import android.text.TextPaint;
import android.text.TextUtils;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;
import android.view.animation.PathInterpolator;

import java.util.List;

public class WheelView extends View {
    public interface Listener {
        void onTick();
        void onSpinEnd(Entry entry);
    }

    private Wheel wheel;
    private Listener listener;
    private float rotation = 0f;
    private boolean spinning = false;
    private boolean preview = false;
    private ValueAnimator animator;
    private long lastTickAt = 0;

    private final Paint segPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint linePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint hubPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint pointerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint shadowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint imgPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final TextPaint textPaint = new TextPaint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();
    private final Path clip = new Path();

    public WheelView(Context c) {
        super(c);
        init();
    }

    public WheelView(Context c, AttributeSet a) {
        super(c, a);
        init();
    }

    private void init() {
        setLayerType(LAYER_TYPE_HARDWARE, null);
        linePaint.setColor(0x66FFFFFF);
        linePaint.setStyle(Paint.Style.STROKE);
        linePaint.setStrokeWidth(dp(1.2f));
        pointerPaint.setColor(0xFFFFFFFF);
        shadowPaint.setColor(0x45000000);
        hubPaint.setColor(0xFFFFFFFF);
        textPaint.setTextAlign(Paint.Align.CENTER);
        textPaint.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.NORMAL));
    }

    private float dp(float v) {
        return v * getResources().getDisplayMetrics().density;
    }

    public void setWheel(Wheel w) {
        wheel = w;
        rotation = 0f;
        invalidate();
    }

    public Wheel getWheel() {
        return wheel;
    }

    public void setPreview(boolean p) {
        preview = p;
        invalidate();
    }

    public void setListener(Listener l) {
        listener = l;
    }

    public boolean isSpinning() {
        return spinning;
    }

    public void resetRotation() {
        if (animator != null) animator.cancel();
        spinning = false;
        rotation = 0f;
        invalidate();
    }

    @Override
    protected void onDetachedFromWindow() {
        if (animator != null) animator.cancel();
        super.onDetachedFromWindow();
    }

    private static float mod(float v, float m) {
        float r = v % m;
        return r < 0 ? r + m : r;
    }

    private int indexAt(float rot) {
        if (wheel == null || wheel.entries.isEmpty()) return -1;
        List<Entry> es = wheel.entries;
        float total = wheel.totalWeight();
        if (total <= 0) return -1;
        float span0 = 360f * Math.max(1, es.get(0).weight) / total;
        float p = mod(-rot, 360f);
        float cum = 0;
        int last = 0;
        for (int i = 0; i < es.size(); i++) {
            float span = 360f * Math.max(1, es.get(i).weight) / total;
            float start = cum - span0 / 2f;
            if (mod(p - start, 360f) < span) return i;
            cum += span;
            last = i;
        }
        return last;
    }

    public void spin() {
        if (spinning || preview || wheel == null || wheel.entries.isEmpty()) return;
        List<Entry> es = wheel.entries;
        float total = wheel.totalWeight();
        if (total <= 0) return;

        double rnd = Math.random() * total;
        int idx = es.size() - 1;
        float acc = 0;
        for (int i = 0; i < es.size(); i++) {
            float w = Math.max(1, es.get(i).weight);
            if (rnd < acc + w) {
                idx = i;
                break;
            }
            acc += w;
        }

        float span0 = 360f * Math.max(1, es.get(0).weight) / total;
        float cum = 0;
        for (int i = 0; i < idx; i++) cum += 360f * Math.max(1, es.get(i).weight) / total;
        float span = 360f * Math.max(1, es.get(idx).weight) / total;
        float frac = 0.22f + (float) Math.random() * 0.56f;
        float p = cum - span0 / 2f + span * frac;

        float targetMod = mod(-p, 360f);
        float curMod = mod(rotation, 360f);
        float delta = mod(targetMod - curMod, 360f);
        int turns = 3 + (int) (Math.random() * 3);
        delta += 360f * turns;

        final float from = rotation;
        final float to = rotation + delta;
        long duration = Math.max(1200, wheel.spinSeconds * 1000L);
        if (wheel.slowSpin) duration = (long) (duration * 1.8);

        spinning = true;
        final int[] lastIdx = {indexAt(from)};
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(duration);
        animator.setInterpolator(new PathInterpolator(0.12f, 0f, 0.08f, 1f));
        animator.addUpdateListener(a -> {
            float v = (float) a.getAnimatedValue();
            rotation = from + (to - from) * v;
            int ni = indexAt(rotation);
            if (ni != lastIdx[0]) {
                lastIdx[0] = ni;
                long now = SystemClock.uptimeMillis();
                if (now - lastTickAt > 34) {
                    lastTickAt = now;
                    if (listener != null) listener.onTick();
                }
            }
            invalidate();
        });
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                rotation = mod(to, 360f);
                spinning = false;
                invalidate();
                int fi = indexAt(rotation);
                if (fi < 0) fi = 0;
                if (listener != null && wheel != null && fi < wheel.entries.size()) {
                    listener.onSpinEnd(wheel.entries.get(fi));
                }
            }
        });
        animator.start();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (preview || wheel == null || wheel.entries.isEmpty()) return false;
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                setPressed(true);
                return true;
            case MotionEvent.ACTION_UP:
                setPressed(false);
                performClick();
                return true;
            case MotionEvent.ACTION_CANCEL:
                setPressed(false);
                return true;
        }
        return super.onTouchEvent(event);
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (wheel == null) return;
        int w = getWidth(), h = getHeight();
        if (w == 0 || h == 0) return;
        float cx = w / 2f, cy = h / 2f;
        float R = Math.min(w, h) / 2f - dp(12);
        if (R <= 10) return;

        List<Entry> es = wheel.entries;
        if (es.isEmpty()) {
            drawEmpty(canvas, cx, cy, R);
            return;
        }

        float total = wheel.totalWeight();
        float span0 = 360f * Math.max(1, es.get(0).weight) / total;

        // segments
        float start = -90f - span0 / 2f + rotation;
        oval.set(cx - R, cy - R, cx + R, cy + R);
        for (int i = 0; i < es.size(); i++) {
            float span = 360f * Math.max(1, es.get(i).weight) / total;
            segPaint.setColor(wheel.colorFor(i));
            canvas.drawArc(oval, start, span, true, segPaint);
            start += span;
        }

        // separators
        if (!preview) {
            start = -90f - span0 / 2f + rotation;
            for (int i = 0; i < es.size(); i++) {
                float span = 360f * Math.max(1, es.get(i).weight) / total;
                float rad = (float) Math.toRadians(start);
                canvas.drawLine(cx, cy, cx + (float) Math.cos(rad) * R, cy + (float) Math.sin(rad) * R, linePaint);
                start += span;
            }
        }

        // labels
        if (!preview) {
            start = -90f - span0 / 2f + rotation;
            for (int i = 0; i < es.size(); i++) {
                float span = 360f * Math.max(1, es.get(i).weight) / total;
                float mid = start + span / 2f;
                drawLabel(canvas, cx, cy, R, mid, span, es.get(i), wheel.colorFor(i));
                start += span;
            }
        }

        // hub
        float hub = R * 0.178f;
        canvas.drawCircle(cx, cy + dp(1.2f), hub, shadowPaint);
        canvas.drawCircle(cx, cy, hub, hubPaint);
        if (wheel.centerImage != null) {
            Bitmap b = Store.loadBitmap(wheel.centerImage);
            if (b != null) drawCircleBitmap(canvas, b, cx, cy, hub * 0.86f);
        } else if (!preview) {
            drawMiniWheel(canvas, cx, cy, hub * 0.62f);
        }

        // pointer
        if (!preview) {
            float tipY = cy - R + dp(8);
            float baseY = cy - R - dp(10);
            Path p = new Path();
            p.moveTo(cx - dp(9), baseY);
            p.lineTo(cx + dp(9), baseY);
            p.lineTo(cx, tipY);
            p.close();
            canvas.save();
            canvas.translate(0, dp(1.5f));
            canvas.drawPath(p, shadowPaint);
            canvas.restore();
            canvas.drawPath(p, pointerPaint);
        }
    }

    private void drawEmpty(Canvas canvas, float cx, float cy, float R) {
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE);
        p.setStrokeWidth(dp(2));
        p.setColor(0xFF3A3A3A);
        p.setPathEffect(new android.graphics.DashPathEffect(new float[]{dp(8), dp(7)}, 0));
        canvas.drawCircle(cx, cy, R * 0.92f, p);
        p.setPathEffect(null);
        p.setStyle(Paint.Style.FILL);
        p.setColor(0xFF6B7088);
        p.setTextAlign(Paint.Align.CENTER);
        p.setTextSize(dp(16));
        canvas.drawText("أضف إدخالات", cx, cy - dp(4), p);
        p.setTextSize(dp(12));
        p.setColor(0xFF4A4E63);
        canvas.drawText("اكتب الأسماء في القائمة بالأسفل", cx, cy + dp(16), p);
    }

    private void drawLabel(Canvas canvas, float cx, float cy, float R, float mid, float span, Entry e, int bg) {
        Bitmap img = e.image == null ? null : Store.loadBitmap(e.image);
        canvas.save();
        canvas.rotate(mid, cx, cy);

        float labelR = img == null ? R * 0.78f : R * 0.5f;
        int n = wheel == null ? 1 : Math.max(1, wheel.entries.size());
        float cap;
        if (n <= 4) cap = dp(20);
        else if (n <= 8) cap = dp(17);
        else if (n <= 16) cap = dp(14);
        else if (n <= 30) cap = dp(12);
        else cap = dp(10);

        // عرض القوس عند موضع النص يحدد أقصى حجم خط حتى لا تتداخل الكلمات
        float arc = (float) (R * 0.66f * Math.toRadians(span));
        float maxW = img == null ? R * 0.42f : R * 0.28f;

        String s = e.text == null ? "" : e.text;
        if (!s.isEmpty()) {
            float size = Math.min(cap, Math.max(dp(6), arc * 0.92f));
            textPaint.setTextSize(size);
            float tw = textPaint.measureText(s);
            if (tw > maxW && tw > 0) {
                float f = maxW / tw;
                size = Math.max(dp(6), size * f);
                textPaint.setTextSize(size);
                tw = textPaint.measureText(s);
            }
            if (tw > maxW) {
                s = TextUtils.ellipsize(s, textPaint, maxW, TextUtils.TruncateAt.END).toString();
            }
            textPaint.setColor(Colors.textOn(bg));
            Paint.FontMetrics fm = textPaint.getFontMetrics();
            float ty = cy - (fm.ascent + fm.descent) / 2f;
            Paint.Align oldAlign = textPaint.getTextAlign();
            textPaint.setTextAlign(Paint.Align.CENTER);
            canvas.drawText(s, cx + labelR, ty, textPaint);
            textPaint.setTextAlign(oldAlign);
        }

        if (img != null) {
            drawCircleBitmap(canvas, img, cx + R * 0.82f, cy, Math.min(R * 0.11f, R * 0.5f));
        }
        canvas.restore();
    }

    private void drawCircleBitmap(Canvas canvas, Bitmap b, float x, float y, float r) {
        clip.reset();
        clip.addCircle(x, y, r, Path.Direction.CW);
        canvas.save();
        canvas.clipPath(clip);
        float bw = b.getWidth(), bh = b.getHeight();
        float s = Math.min(bw, bh);
        Rect src = new Rect((int) ((bw - s) / 2), (int) ((bh - s) / 2), (int) ((bw + s) / 2), (int) ((bh + s) / 2));
        RectF dst = new RectF(x - r, y - r, x + r, y + r);
        canvas.drawBitmap(b, src, dst, imgPaint);
        canvas.restore();
    }

    private void drawMiniWheel(Canvas canvas, float cx, float cy, float r) {
        if (wheel == null || wheel.palette.isEmpty()) return;
        int n = 8;
        float span = 360f / n;
        RectF o = new RectF(cx - r, cy - r, cx + r, cy + r);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        for (int i = 0; i < n; i++) {
            p.setColor(wheel.palette.get(i % wheel.palette.size()));
            canvas.drawArc(o, -90 + i * span, span + 0.6f, true, p);
        }
        Paint w = new Paint(Paint.ANTI_ALIAS_FLAG);
        w.setColor(Color.WHITE);
        canvas.drawCircle(cx, cy, r * 0.34f, w);
        w.setColor(0xFF2B2B4A);
        canvas.drawCircle(cx, cy, r * 0.16f, w);
    }
}
