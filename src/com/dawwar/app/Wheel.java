package com.dawwar.app;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;

public class Wheel {
    public static final int[] DEFAULT_PALETTE = {
            0xFF88E1AE, 0xFF64B1E3, 0xFFB280C7, 0xFFF8DE75
    };
    public static final String DEFAULT_TITLE = "عجلة الأسماء";

    public String title = DEFAULT_TITLE;
    public final ArrayList<Entry> entries = new ArrayList<>();
    public final ArrayList<Integer> palette = new ArrayList<>();
    public final LinkedHashMap<String, Integer> results = new LinkedHashMap<>();

    public boolean sound = true;
    public boolean confetti = true;
    public boolean removeWinner = false;
    public boolean slowSpin = false;
    public int spinSeconds = 5;
    public float volume = 1f;

    public int bgColor = 0xFF121212;
    public String bgImage = null;
    public String centerImage = null;

    public Wheel() {
        for (int c : DEFAULT_PALETTE) palette.add(c);
        resetEntries();
    }

    public void resetEntries() {
        entries.clear();
        String[] names = {"علي", "بياتريس", "تشارلز", "ديا", "إيريك", "فاطمة", "غابرييل", "هناء"};
        for (String n : names) entries.add(new Entry(n));
        results.clear();
    }

    public float totalWeight() {
        float t = 0;
        for (Entry e : entries) t += Math.max(1, e.weight);
        return t;
    }

    public int colorFor(int index) {
        Entry e = entries.get(index);
        if (e.color != null) return e.color;
        if (palette.isEmpty()) return DEFAULT_PALETTE[index % DEFAULT_PALETTE.length];
        return palette.get(index % palette.size());
    }

    public int paletteColor(int index) {
        if (palette.isEmpty()) return DEFAULT_PALETTE[index % DEFAULT_PALETTE.length];
        return palette.get(index % palette.size());
    }

    public int resultCount(String name) {
        Integer v = results.get(name);
        return v == null ? 0 : v;
    }

    public void recordResult(String name) {
        results.put(name, resultCount(name) + 1);
    }

    public JSONObject toJson(boolean embedImages) throws JSONException {
        JSONObject o = new JSONObject();
        o.put("title", title);
        JSONArray arr = new JSONArray();
        for (Entry e : entries) {
            JSONObject eo = e.toJson();
            if (embedImages && e.image != null) eo.put("image", embed(e.image));
            arr.put(eo);
        }
        o.put("entries", arr);
        JSONArray pal = new JSONArray();
        for (int c : palette) pal.put(Colors.toHex(c));
        o.put("palette", pal);
        o.put("sound", sound);
        o.put("confetti", confetti);
        o.put("removeWinner", removeWinner);
        o.put("slowSpin", slowSpin);
        o.put("spinSeconds", spinSeconds);
        o.put("volume", volume);
        o.put("bgColor", Colors.toHex(bgColor));
        if (bgImage != null) o.put("bgImage", embedImages ? embed(bgImage) : bgImage);
        if (centerImage != null) o.put("centerImage", embedImages ? embed(centerImage) : centerImage);
        JSONObject res = new JSONObject();
        for (Map.Entry<String, Integer> en : results.entrySet()) res.put(en.getKey(), en.getValue());
        o.put("results", res);
        return o;
    }

    private String embed(String path) {
        String b = Store.base64File(path);
        return b == null ? "" : "b64:" + b;
    }

    public static Wheel fromJson(JSONObject o) {
        Wheel w = new Wheel();
        w.entries.clear();
        w.title = o.optString("title", DEFAULT_TITLE);
        JSONArray arr = o.optJSONArray("entries");
        if (arr != null) {
            for (int i = 0; i < arr.length(); i++) {
                JSONObject e = arr.optJSONObject(i);
                if (e != null) {
                    Entry entry = Entry.fromJson(e);
                    entry.image = decodeImage(entry.image);
                    w.entries.add(entry);
                }
            }
        }
        JSONArray pal = o.optJSONArray("palette");
        if (pal != null && pal.length() > 0) {
            w.palette.clear();
            for (int i = 0; i < pal.length(); i++) {
                w.palette.add(Colors.parse(pal.optString(i, "#FF888888"), 0xFF888888));
            }
        }
        w.sound = o.optBoolean("sound", true);
        w.confetti = o.optBoolean("confetti", true);
        w.removeWinner = o.optBoolean("removeWinner", false);
        w.slowSpin = o.optBoolean("slowSpin", false);
        w.spinSeconds = Math.max(1, Math.min(10, o.optInt("spinSeconds", 5)));
        w.volume = (float) o.optDouble("volume", 1.0);
        w.bgColor = Colors.parse(o.optString("bgColor", "#FF121212"), 0xFF121212);
        w.bgImage = decodeImage(o.optString("bgImage", null));
        w.centerImage = decodeImage(o.optString("centerImage", null));
        JSONObject res = o.optJSONObject("results");
        if (res != null) {
            for (java.util.Iterator<String> it = res.keys(); it.hasNext(); ) {
                String k = it.next();
                w.results.put(k, res.optInt(k, 0));
            }
        }
        if (w.entries.isEmpty()) w.resetEntries();
        return w;
    }

    private static String decodeImage(String v) {
        if (v == null || v.isEmpty()) return null;
        if (v.startsWith("b64:")) return Store.saveBase64Image(v.substring(4));
        return v;
    }
}
