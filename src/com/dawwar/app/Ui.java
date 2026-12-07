package com.dawwar.app;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.ShapeDrawable;
import android.graphics.drawable.shapes.OvalShape;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

public final class Ui {
    public static final int BG = 0xFF121212;
    public static final int SURFACE = 0xFF1D1D1D;
    public static final int SURFACE2 = 0xFF262626;
    public static final int HEADER = 0xFF212121;
    public static final int ACCENT = 0xFF4A45B0;
    public static final int ACCENT_LIGHT = 0xFFB9B4FF;
    public static final int TEXT = 0xFFFFFFFF;
    public static final int DIM = 0xFF9AA0B5;
    public static final int FAINT = 0xFF6B7088;
    public static final int DIVIDER = 0x14FFFFFF;

    private Ui() { }

    public static int dp(Context c, float v) {
        return Math.round(v * c.getResources().getDisplayMetrics().density);
    }

    public static Drawable round(Context c, int color, float radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(c, radiusDp));
        return g;
    }

    public static Drawable roundStroke(Context c, int fill, int stroke, float radiusDp) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(fill);
        g.setCornerRadius(dp(c, radiusDp));
        g.setStroke(dp(c, 1), stroke);
        return g;
    }

    public static Drawable oval(int color) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(color);
        return g;
    }

    public static Drawable circle(Context c, int color, int stroke) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(color);
        if (stroke != 0) g.setStroke(dp(c, 1.5f), stroke);
        return g;
    }

    public static void ripple(View v, Drawable content) {
        v.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), content, null));
    }

    public static void borderless(View v) {
        ShapeDrawable mask = new ShapeDrawable(new OvalShape());
        mask.getPaint().setColor(Color.WHITE);
        v.setBackground(new RippleDrawable(ColorStateList.valueOf(0x33FFFFFF), null, mask));
    }

    public static TextView text(Context c, CharSequence s, float sizeSp, int color, boolean bold) {
        TextView t = new TextView(c);
        t.setText(s);
        t.setTextSize(TypedValue.COMPLEX_UNIT_SP, sizeSp);
        t.setTextColor(color);
        t.setTypeface(Typeface.create("sans-serif", bold ? Typeface.BOLD : Typeface.NORMAL));
        t.setIncludeFontPadding(false);
        return t;
    }

    public static TextView button(Context c, String s, boolean primary) {
        TextView t = text(c, s, 14, primary ? 0xFFFFFFFF : ACCENT_LIGHT, true);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(c, 18), 0, dp(c, 18), 0);
        t.setMinHeight(dp(c, 46));
        Drawable bg = primary ? round(c, ACCENT, 12) : roundStroke(c, 0x00000000, ACCENT, 12);
        ripple(t, bg);
        return t;
    }

    public static ImageView icon(Context c, int res, int tint, float sizeDp) {
        ImageView v = new ImageView(c);
        v.setImageResource(res);
        v.setColorFilter(tint);
        v.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
        return v;
    }

    public static ImageView iconBtn(Context c, int res, int tint, float sizeDp, float padDp) {
        ImageView v = icon(c, res, tint, sizeDp);
        int p = dp(c, padDp);
        v.setPadding(p, p, p, p);
        borderless(v);
        return v;
    }

    public static TextView chip(Context c, String label, int iconRes) {
        TextView t = text(c, label, 12, 0xFFEBECF8, true);
        t.setGravity(Gravity.CENTER_VERTICAL);
        t.setPadding(dp(c, 8), dp(c, 5), dp(c, 8), dp(c, 5));
        if (iconRes != 0) {
            Drawable d = c.getResources().getDrawable(iconRes, c.getTheme());
            d = d.mutate();
            d.setTint(0xFFC9CCE8);
            int s = dp(c, 14);
            d.setBounds(0, 0, s, s);
            t.setCompoundDrawablesRelativeWithIntrinsicBounds(d, null, null, null);
            t.setCompoundDrawablePadding(dp(c, 5));
        }
        ripple(t, round(c, SURFACE2, 8));
        return t;
    }

    public static LinearLayout row(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    public static LinearLayout col(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    public static View divider(Context c) {
        View v = new View(c);
        v.setBackgroundColor(DIVIDER);
        v.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(c, 1)));
        return v;
    }

    public static void margins(View v, int l, int t, int r, int b) {
        ViewGroup.LayoutParams lp = v.getLayoutParams();
        if (lp instanceof ViewGroup.MarginLayoutParams) {
            ((ViewGroup.MarginLayoutParams) lp).setMargins(l, t, r, b);
            v.setLayoutParams(lp);
        }
    }

    public static void toast(Context c, String s) {
        Toast.makeText(c, s, Toast.LENGTH_SHORT).show();
    }

    public static void tintSwitch(Switch sw) {
        int[][] states = new int[][]{{android.R.attr.state_checked}, {}};
        sw.setThumbTintList(new ColorStateList(states, new int[]{ACCENT_LIGHT, 0xFF8A8FA8}));
        sw.setTrackTintList(new ColorStateList(states, new int[]{0x884A45B0, 0xFF3A3A3A}));
    }

    public static void tintSeek(SeekBar sb) {
        sb.setProgressTintList(ColorStateList.valueOf(ACCENT_LIGHT));
        sb.setThumbTintList(ColorStateList.valueOf(ACCENT_LIGHT));
        sb.setProgressBackgroundTintList(ColorStateList.valueOf(0xFF3A3A3A));
    }

    public static TextView sectionTitle(Context c, String s) {
        TextView t = text(c, s, 13, ACCENT_LIGHT, true);
        t.setPadding(0, dp(c, 2), 0, dp(c, 8));
        return t;
    }

    public static TextView label(Context c, String s) {
        return text(c, s, 14, TEXT, false);
    }

    public static TextView dim(Context c, String s, float size) {
        return text(c, s, size, DIM, false);
    }

    public static View space(Context c, float h) {
        View v = new View(c);
        v.setLayoutParams(new LinearLayout.LayoutParams(1, dp(c, h)));
        return v;
    }

    public static int alpha(int color, int a) {
        return (color & 0x00FFFFFF) | (a << 24);
    }
}
