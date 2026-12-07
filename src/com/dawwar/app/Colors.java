package com.dawwar.app;

import android.graphics.Color;

public final class Colors {
    private Colors() { }

    public static String toHex(int c) {
        return String.format("#%08X", c);
    }

    public static int parse(String s, int fallback) {
        if (s == null) return fallback;
        try {
            if (s.startsWith("#")) {
                if (s.length() == 7) return 0xFF000000 | Integer.parseInt(s.substring(1), 16);
                if (s.length() == 9) return (int) Long.parseLong(s.substring(1), 16);
            }
            return Color.parseColor(s);
        } catch (Exception e) {
            return fallback;
        }
    }

    public static boolean isLight(int c) {
        double r = Color.red(c) / 255.0, g = Color.green(c) / 255.0, b = Color.blue(c) / 255.0;
        double lum = 0.2126 * lin(r) + 0.7152 * lin(g) + 0.0722 * lin(b);
        return lum > 0.32;
    }

    private static double lin(double v) {
        return v <= 0.03928 ? v / 12.92 : Math.pow((v + 0.055) / 1.055, 2.4);
    }

    public static int textOn(int bg) {
        return isLight(bg) ? 0xFF262626 : 0xFFFFFFFF;
    }

    public static int mix(int a, int b, float f) {
        int ar = Color.red(a), ag = Color.green(a), ab = Color.blue(a);
        int br = Color.red(b), bg = Color.green(b), bb = Color.blue(b);
        return Color.rgb((int) (ar + (br - ar) * f), (int) (ag + (bg - ag) * f), (int) (ab + (bb - ab) * f));
    }
}
