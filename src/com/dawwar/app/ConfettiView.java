package com.dawwar.app;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.SystemClock;
import android.view.View;

import java.util.ArrayList;
import java.util.Random;

public class ConfettiView extends View {
    private static class P {
        float x, y, vx, vy, rot, vr, w, h;
        int color;
    }

    private final ArrayList<P> ps = new ArrayList<>();
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random rnd = new Random();
    private long lastFrame = 0;
    private boolean running = false;

    public ConfettiView(Context c) {
        super(c);
        paint.setStyle(Paint.Style.FILL);
    }

    public void burst(int[] colors) {
        ps.clear();
        float dp = getResources().getDisplayMetrics().density;
        int w = getWidth() > 0 ? getWidth() : getResources().getDisplayMetrics().widthPixels;
        int h = getHeight() > 0 ? getHeight() : getResources().getDisplayMetrics().heightPixels;
        int[] palette = (colors == null || colors.length == 0)
                ? new int[]{0xFF88E1AE, 0xFF64B1E3, 0xFFB280C7, 0xFFF8DE75, 0xFFFFD54F, 0xFFFFFFFF}
                : colors;
        for (int i = 0; i < 170; i++) {
            P p = new P();
            p.x = rnd.nextFloat() * w;
            p.y = -rnd.nextFloat() * h * 0.35f;
            p.vx = (rnd.nextFloat() - 0.5f) * 150 * dp;
            p.vy = (120 + rnd.nextFloat() * 300) * dp;
            p.w = (5 + rnd.nextFloat() * 7) * dp;
            p.h = (8 + rnd.nextFloat() * 10) * dp;
            p.rot = rnd.nextFloat() * 360;
            p.vr = (rnd.nextFloat() - 0.5f) * 540;
            p.color = palette[rnd.nextInt(palette.length)];
            ps.add(p);
        }
        lastFrame = SystemClock.uptimeMillis();
        running = true;
        postInvalidateOnAnimation();
    }

    public void stop() {
        ps.clear();
        running = false;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (!running || ps.isEmpty()) return;
        long now = SystemClock.uptimeMillis();
        float dt = Math.min(0.05f, (now - lastFrame) / 1000f);
        lastFrame = now;
        float dp = getResources().getDisplayMetrics().density;
        float gravity = 520 * dp;
        int h = getHeight();
        RectF r = new RectF();

        for (int i = ps.size() - 1; i >= 0; i--) {
            P p = ps.get(i);
            p.vy += gravity * dt;
            p.vx *= 0.995f;
            p.x += p.vx * dt;
            p.y += p.vy * dt;
            p.rot += p.vr * dt;
            if (p.y > h + 40 * dp) {
                ps.remove(i);
                continue;
            }
            paint.setColor(p.color);
            canvas.save();
            canvas.translate(p.x, p.y);
            canvas.rotate(p.rot);
            r.set(-p.w / 2, -p.h / 2, p.w / 2, p.h / 2);
            canvas.drawRoundRect(r, p.w * 0.25f, p.w * 0.25f, paint);
            canvas.restore();
        }
        if (ps.isEmpty()) {
            running = false;
        } else {
            postInvalidateOnAnimation();
        }
    }
}
