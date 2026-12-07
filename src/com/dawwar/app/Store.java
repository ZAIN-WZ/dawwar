package com.dawwar.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Base64;
import android.util.LruCache;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

public class Store {
    private static final String PREFS = "dawwar";
    private static Context app;
    private static final LruCache<String, Bitmap> CACHE = new LruCache<String, Bitmap>(12 * 1024 * 1024) {
        @Override
        protected int sizeOf(String key, Bitmap value) {
            return value.getByteCount();
        }
    };

    private final SharedPreferences sp;

    public Store(Context c) {
        app = c.getApplicationContext();
        sp = app.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public static File imagesDir() {
        File f = new File(app.getFilesDir(), "images");
        if (!f.exists()) f.mkdirs();
        return f;
    }

    public Wheel loadCurrent() {
        String s = sp.getString("current", null);
        if (s != null) {
            try {
                return Wheel.fromJson(new JSONObject(s));
            } catch (Exception ignored) { }
        }
        return new Wheel();
    }

    public void saveCurrent(Wheel w) {
        try {
            sp.edit().putString("current", w.toJson(false).toString()).apply();
        } catch (Exception ignored) { }
    }

    public List<Saved> saved() {
        List<Saved> out = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(sp.getString("saved", "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                Saved s = new Saved();
                s.id = o.getString("id");
                s.name = o.getString("name");
                s.updated = o.optLong("updated", 0);
                s.json = o.getString("json");
                out.add(s);
            }
        } catch (Exception ignored) { }
        Collections.sort(out, (a, b) -> Long.compare(b.updated, a.updated));
        return out;
    }

    public void saveNamed(String name, Wheel w) {
        try {
            List<Saved> list = saved();
            String json = w.toJson(false).toString();
            boolean replaced = false;
            for (Saved s : list) {
                if (s.name.equals(name)) {
                    s.json = json;
                    s.updated = System.currentTimeMillis();
                    replaced = true;
                    break;
                }
            }
            if (!replaced) {
                Saved s = new Saved();
                s.id = UUID.randomUUID().toString();
                s.name = name;
                s.updated = System.currentTimeMillis();
                s.json = json;
                list.add(s);
            }
            JSONArray arr = new JSONArray();
            for (Saved s : list) {
                JSONObject o = new JSONObject();
                o.put("id", s.id);
                o.put("name", s.name);
                o.put("updated", s.updated);
                o.put("json", s.json);
                arr.put(o);
            }
            sp.edit().putString("saved", arr.toString()).apply();
        } catch (Exception ignored) { }
    }

    public void deleteSaved(String id) {
        try {
            List<Saved> list = saved();
            JSONArray arr = new JSONArray();
            for (Saved s : list) {
                if (s.id.equals(id)) continue;
                JSONObject o = new JSONObject();
                o.put("id", s.id);
                o.put("name", s.name);
                o.put("updated", s.updated);
                o.put("json", s.json);
                arr.put(o);
            }
            sp.edit().putString("saved", arr.toString()).apply();
        } catch (Exception ignored) { }
    }

    public List<Saved> wheelStyles() {
        List<Saved> out = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(sp.getString("styles", "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                Saved s = new Saved();
                s.id = o.getString("id");
                s.name = o.getString("name");
                s.updated = o.optLong("updated", 0);
                s.json = o.getString("json");
                out.add(s);
            }
        } catch (Exception ignored) { }
        Collections.sort(out, (a, b) -> Long.compare(b.updated, a.updated));
        return out;
    }

    public void saveWheelStyle(String name, Wheel w) {
        try {
            List<Saved> list = wheelStyles();
            String json = w.toJson(false).toString();
            boolean replaced = false;
            for (Saved s : list) {
                if (s.name.equals(name)) {
                    s.json = json;
                    s.updated = System.currentTimeMillis();
                    replaced = true;
                    break;
                }
            }
            if (!replaced) {
                Saved s = new Saved();
                s.id = UUID.randomUUID().toString();
                s.name = name;
                s.updated = System.currentTimeMillis();
                s.json = json;
                list.add(s);
            }
            JSONArray arr = new JSONArray();
            for (Saved s : list) {
                JSONObject o = new JSONObject();
                o.put("id", s.id);
                o.put("name", s.name);
                o.put("updated", s.updated);
                o.put("json", s.json);
                arr.put(o);
            }
            sp.edit().putString("styles", arr.toString()).apply();
        } catch (Exception ignored) { }
    }

    public void deleteWheelStyle(String id) {
        try {
            List<Saved> list = wheelStyles();
            JSONArray arr = new JSONArray();
            for (Saved s : list) {
                if (s.id.equals(id)) continue;
                JSONObject o = new JSONObject();
                o.put("id", s.id);
                o.put("name", s.name);
                o.put("updated", s.updated);
                o.put("json", s.json);
                arr.put(o);
            }
            sp.edit().putString("styles", arr.toString()).apply();
        } catch (Exception ignored) { }
    }

    public Wheel open(Saved s) {
        try {
            return Wheel.fromJson(new JSONObject(s.json));
        } catch (Exception e) {
            return null;
        }
    }

    public List<Palettes.Preset> customPalettes() {
        List<Palettes.Preset> out = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(sp.getString("palettes", "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                String name = o.optString("name", "نمط");
                JSONArray c = o.optJSONArray("colors");
                if (c == null || c.length() == 0) continue;
                int[] cols = new int[c.length()];
                for (int j = 0; j < cols.length; j++) {
                    cols[j] = Colors.parse(c.optString(j, "#FF888888"), 0xFF888888);
                }
                out.add(new Palettes.Preset(name, cols, true));
            }
        } catch (Exception ignored) { }
        return out;
    }

    public void saveCustomPalette(String name, List<Integer> colors) {
        try {
            List<Palettes.Preset> list = customPalettes();
            int[] cols = new int[colors.size()];
            for (int i = 0; i < cols.length; i++) cols[i] = colors.get(i);
            boolean replaced = false;
            for (int i = 0; i < list.size(); i++) {
                if (list.get(i).name.equals(name)) {
                    list.set(i, new Palettes.Preset(name, cols, true));
                    replaced = true;
                    break;
                }
            }
            if (!replaced) list.add(new Palettes.Preset(name, cols, true));
            sp.edit().putString("palettes", paletteJson(list)).apply();
        } catch (Exception ignored) { }
    }

    public void deleteCustomPalette(String name) {
        try {
            List<Palettes.Preset> list = customPalettes();
            JSONArray arr = new JSONArray();
            for (Palettes.Preset p : list) {
                if (p.name.equals(name)) continue;
                JSONObject o = new JSONObject();
                o.put("name", p.name);
                JSONArray c = new JSONArray();
                for (int col : p.colors) c.put(Colors.toHex(col));
                o.put("colors", c);
                arr.put(o);
            }
            sp.edit().putString("palettes", arr.toString()).apply();
        } catch (Exception ignored) { }
    }

    private static String paletteJson(List<Palettes.Preset> list) throws Exception {
        JSONArray arr = new JSONArray();
        for (Palettes.Preset p : list) {
            JSONObject o = new JSONObject();
            o.put("name", p.name);
            JSONArray c = new JSONArray();
            for (int col : p.colors) c.put(Colors.toHex(col));
            o.put("colors", c);
            arr.put(o);
        }
        return arr.toString();
    }

    public static String base64File(String path) {
        try {
            File f = new File(path);
            if (!f.exists() || f.length() > 6 * 1024 * 1024) return null;
            byte[] b = new byte[(int) f.length()];
            java.io.FileInputStream in = new java.io.FileInputStream(f);
            int off = 0;
            while (off < b.length) {
                int r = in.read(b, off, b.length - off);
                if (r < 0) break;
                off += r;
            }
            in.close();
            return Base64.encodeToString(b, Base64.NO_WRAP);
        } catch (Exception e) {
            return null;
        }
    }

    public static String saveBase64Image(String b64) {
        try {
            byte[] b = Base64.decode(b64, Base64.DEFAULT);
            File f = new File(imagesDir(), UUID.randomUUID() + ".png");
            FileOutputStream out = new FileOutputStream(f);
            out.write(b);
            out.close();
            return f.getAbsolutePath();
        } catch (Exception e) {
            return null;
        }
    }

    public String importImage(Uri uri) {
        try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            InputStream in = app.getContentResolver().openInputStream(uri);
            BitmapFactory.decodeStream(in, null, o);
            if (in != null) in.close();
            int sample = 1;
            int max = Math.max(o.outWidth, o.outHeight);
            while (max / sample > 1000) sample *= 2;
            BitmapFactory.Options o2 = new BitmapFactory.Options();
            o2.inSampleSize = sample;
            in = app.getContentResolver().openInputStream(uri);
            Bitmap bmp = BitmapFactory.decodeStream(in, null, o2);
            if (in != null) in.close();
            if (bmp == null) return null;
            File f = new File(imagesDir(), UUID.randomUUID() + ".png");
            FileOutputStream out = new FileOutputStream(f);
            bmp.compress(Bitmap.CompressFormat.PNG, 100, out);
            out.close();
            bmp.recycle();
            return f.getAbsolutePath();
        } catch (Exception e) {
            return null;
        }
    }

    public static Bitmap loadBitmap(String path) {
        if (path == null) return null;
        Bitmap b = CACHE.get(path);
        if (b != null) return b;
        try {
            BitmapFactory.Options o = new BitmapFactory.Options();
            o.inJustDecodeBounds = true;
            BitmapFactory.decodeFile(path, o);
            int sample = 1;
            int max = Math.max(o.outWidth, o.outHeight);
            while (max / sample > 700) sample *= 2;
            BitmapFactory.Options o2 = new BitmapFactory.Options();
            o2.inSampleSize = sample;
            b = BitmapFactory.decodeFile(path, o2);
            if (b != null) CACHE.put(path, b);
            return b;
        } catch (Exception e) {
            return null;
        }
    }

    public static void clearCache() {
        CACHE.evictAll();
    }

    public static class Saved {
        public String id;
        public String name;
        public long updated;
        public String json;
    }

    public static class Winner {
        public String name;
        public String wheel;
        public long time;
    }

    public List<Winner> winners() {
        List<Winner> out = new ArrayList<>();
        try {
            JSONArray arr = new JSONArray(sp.getString("winners", "[]"));
            for (int i = 0; i < arr.length(); i++) {
                JSONObject o = arr.getJSONObject(i);
                Winner w = new Winner();
                w.name = o.optString("name", "");
                w.wheel = o.optString("wheel", "");
                w.time = o.optLong("time", 0);
                out.add(w);
            }
        } catch (Exception ignored) { }
        return out;
    }

    public void addWinner(String name, String wheelTitle) {
        try {
            List<Winner> list = winners();
            Winner w = new Winner();
            w.name = name == null ? "" : name;
            w.wheel = wheelTitle == null ? "" : wheelTitle;
            w.time = System.currentTimeMillis();
            list.add(0, w);
            while (list.size() > 300) list.remove(list.size() - 1);
            JSONArray arr = new JSONArray();
            for (Winner it : list) {
                JSONObject o = new JSONObject();
                o.put("name", it.name);
                o.put("wheel", it.wheel);
                o.put("time", it.time);
                arr.put(o);
            }
            sp.edit().putString("winners", arr.toString()).apply();
        } catch (Exception ignored) { }
    }

    public void clearWinners() {
        sp.edit().putString("winners", "[]").apply();
    }
}
