package com.dawwar.app;

import org.json.JSONException;
import org.json.JSONObject;

public class Entry {
    public String text;
    public int weight = 1;
    public Integer color = null;
    public String image = null;

    public Entry() { }

    public Entry(String text) { this.text = text; }

    public Entry copy() {
        Entry e = new Entry(text);
        e.weight = weight;
        e.color = color;
        e.image = image;
        return e;
    }

    public JSONObject toJson() throws JSONException {
        JSONObject o = new JSONObject();
        o.put("text", text == null ? "" : text);
        o.put("weight", weight);
        if (color != null) o.put("color", Colors.toHex(color));
        if (image != null) o.put("image", image);
        return o;
    }

    public static Entry fromJson(JSONObject o) {
        Entry e = new Entry(o.optString("text", ""));
        e.weight = Math.max(1, o.optInt("weight", 1));
        String c = o.optString("color", null);
        if (c != null && !c.isEmpty()) e.color = Colors.parse(c, 0);
        e.image = o.optString("image", null);
        if (e.image != null && e.image.isEmpty()) e.image = null;
        return e;
    }
}
