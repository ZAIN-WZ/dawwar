package com.dawwar.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Shader;
import android.view.MotionEvent;
import android.view.View;

public class HsvPickerView extends View {
    public interface OnColorChanged {
        void onColorChanged(int color);
    }

    private final Paint fill = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint ring = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF sv = new RectF();
    private final RectF hueBar = new RectF();
    private final int[] hueColors = {
            0xFFFF0000, 0xFFFFFF00, 0xFF00FF00, 0xFF00FFFF,
            0xFF0000FF, 0xFFFF00FF, 0xFFFF0000
    };

    private float hue = 0f;
    private float sat = 1f;
    private float val = 1f;
    private final float density;
    private boolean draggingHue = false;
    private OnColorChanged listener;

    public HsvPickerView(Context c) {
        super(c);
        density = c.getResources().getDisplayMetrics().density;
        ring.setStyle(Paint.Style.STROKE);
    }

    private float dp(float v) {
        return v * density;
    }

    public void setOnColorChanged(OnColorChanged l) {
        listener = l;
    }

    public void setColor(int color) {
        float[] hsv = new float[3];
        Color.colorToHSV(color, hsv);
        hue = hsv[0];
        sat = hsv[1];
        val = hsv[2];
        invalidate();
    }

    public int color() {
        return Color.HSVToColor(new float[]{hue, sat, val});
    }

    @Override
    protected void onMeasure(int widthSpec, int heightSpec) {
        int w = MeasureSpec.getSize(widthSpec);
        setMeasuredDimension(w, (int) dp(170));
    }

    @Override
    protected void onDraw(Canvas c) {
        float hueH = dp(18);
        float gap = dp(12);
        float pad = dp(1);
        float svH = getHeight() - hueH - gap - pad * 2;

        sv.set(pad, pad, getWidth() - pad, pad + svH);
        hueBar.set(pad, sv.bottom + gap, getWidth() - pad, sv.bottom + gap + hueH);

        fill.setShader(null);
        fill.setColor(Color.HSVToColor(new float[]{hue, 1f, 1f}));
        c.drawRect(sv, fill);

        fill.setShader(new LinearGradient(sv.left, 0, sv.right, 0,
                0xFFFFFFFF, 0x00FFFFFF, Shader.TileMode.CLAMP));
        c.drawRect(sv, fill);

        fill.setShader(new LinearGradient(0, sv.top, 0, sv.bottom,
                0x00000000, 0xFF000000, Shader.TileMode.CLAMP));
        c.drawRect(sv, fill);

        fill.setShader(new LinearGradient(hueBar.left, 0, hueBar.right, 0,
                hueColors, null, Shader.TileMode.CLAMP));
        c.drawRect(hueBar, fill);
        fill.setShader(null);

        float sx = sv.left + sat * sv.width();
        float sy = sv.top + (1f - val) * sv.height();
        drawRing(c, sx, sy, dp(7));

        float hx = hueBar.left + (hue / 360f) * hueBar.width();
        drawRing(c, hx, hueBar.centerY(), dp(7));
    }

    private void drawRing(Canvas c, float x, float y, float r) {
        ring.setStrokeWidth(dp(3.5f));
        ring.setColor(0x99000000);
        c.drawCircle(x, y, r, ring);
        ring.setStrokeWidth(dp(1.8f));
        ring.setColor(0xFFFFFFFF);
        c.drawCircle(x, y, r, ring);
    }

    @Override
    public boolean onTouchEvent(MotionEvent e) {
        switch (e.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                draggingHue = e.getY() > sv.bottom;
                apply(e.getX(), e.getY());
                return true;
            case MotionEvent.ACTION_MOVE:
                apply(e.getX(), e.getY());
                return true;
            case MotionEvent.ACTION_UP:
            case MotionEvent.ACTION_CANCEL:
                apply(e.getX(), e.getY());
                return true;
        }
        return super.onTouchEvent(e);
    }

    private void apply(float x, float y) {
        if (sv.width() <= 0) return;
        if (draggingHue) {
            float t = clamp((x - hueBar.left) / hueBar.width());
            hue = t * 360f;
        } else {
            sat = clamp((x - sv.left) / sv.width());
            val = 1f - clamp((y - sv.top) / sv.height());
        }
        if (listener != null) listener.onColorChanged(color());
        invalidate();
    }

    private float clamp(float v) {
        if (v < 0f) return 0f;
        if (v > 1f) return 1f;
        return v;
    }
}
