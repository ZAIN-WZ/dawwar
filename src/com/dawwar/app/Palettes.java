package com.dawwar.app;

import java.util.ArrayList;
import java.util.List;

public class Palettes {
    public static class Preset {
        public final String name;
        public final int[] colors;
        public final boolean custom;

        public Preset(String name, int[] colors, boolean custom) {
            this.name = name;
            this.colors = colors;
            this.custom = custom;
        }
    }

    public static List<Preset> builtIn() {
        List<Preset> out = new ArrayList<>();
        out.add(new Preset("الافتراضي", new int[]{
                0xFF88E1AE, 0xFF64B1E3, 0xFFB280C7, 0xFFF8DE75}, false));
        out.add(new Preset("غروب", new int[]{
                0xFFF8DE75, 0xFFF7A35C, 0xFFE57373, 0xFFB280C7, 0xFF7E57C2}, false));
        out.add(new Preset("محيط", new int[]{
                0xFF64B1E3, 0xFF6FD6C6, 0xFF88E1AE, 0xFF4A45B0, 0xFF26A69A}, false));
        out.add(new Preset("نيون", new int[]{
                0xFFF8DE75, 0xFF88E1AE, 0xFF64B1E3, 0xFFF49AC1, 0xFF7E57C2}, false));
        out.add(new Preset("حلوى", new int[]{
                0xFFF49AC1, 0xFFB280C7, 0xFFF8DE75, 0xFF6FD6C6, 0xFFF7A35C}, false));
        out.add(new Preset("غابة", new int[]{
                0xFFA5D6A7, 0xFF6FD6C6, 0xFF4A45B0, 0xFF88E1AE, 0xFF26A69A}, false));
        out.add(new Preset("حار", new int[]{
                0xFFEF5350, 0xFFFF7043, 0xFFF7A35C, 0xFFF8DE75, 0xFFE57373}, false));
        out.add(new Preset("رمادي", new int[]{
                0xFFE0E0E0, 0xFF9E9E9E, 0xFF616161, 0xFF37474F, 0xFFBDBDBD}, false));
        out.add(new Preset("ملكي", new int[]{
                0xFF4A45B0, 0xFF7E57C2, 0xFFB280C7, 0xFFF8DE75, 0xFF64B1E3}, false));
        out.add(new Preset("وردي", new int[]{
                0xFFF49AC1, 0xFFE57373, 0xFFF8DE75, 0xFFB280C7, 0xFFFFC1E1}, false));
        out.add(new Preset("سماوي", new int[]{
                0xFF64B1E3, 0xFF42A5F5, 0xFF6FD6C6, 0xFF88E1AE, 0xFFB3E5FC}, false));
        out.add(new Preset("صحراء", new int[]{
                0xFFF7A35C, 0xFFF8DE75, 0xFFBCAAA4, 0xFFA5D6A7, 0xFF8D6E63}, false));
        out.add(new Preset("زمردي", new int[]{
                0xFF88E1AE, 0xFF26A69A, 0xFF6FD6C6, 0xFFA5D6A7, 0xFF4A45B0}, false));
        out.add(new Preset("بنفسجي", new int[]{
                0xFFB280C7, 0xFF7E57C2, 0xFFF49AC1, 0xFF4A45B0, 0xFFF8DE75}, false));
        return out;
    }
}
