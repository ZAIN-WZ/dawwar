package com.dawwar.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.graphics.Bitmap;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

public class CustomizeSheet extends Dialog {
    public interface Listener {
        void onChanged();
        void pickImage(int request);
    }

    interface BoolCb {
        void on(boolean v);
    }

    interface IntCb {
        void on(int v);
    }

    public static final int REQ_BG = 102;
    public static final int REQ_CENTER = 103;

    private final Activity a;
    private final Wheel w;
    private final Listener listener;
    private final Store store;
    private ImageView bgPreview;
    private ImageView centerPreview;
    private LinearLayout paletteRow;
    private LinearLayout presetsRow;

    public CustomizeSheet(Activity a, Wheel w, Listener l) {
        super(a, R.style.Theme_Dawwar_Sheet);
        this.a = a;
        this.w = w;
        this.listener = l;
        this.store = new Store(a);
    }

    private int dp(int v) {
        return Ui.dp(a, v);
    }

    private LinearLayout.LayoutParams lp(int ww, int hh) {
        return new LinearLayout.LayoutParams(ww, hh);
    }

    private LinearLayout.LayoutParams lp(int ww, int hh, float weight) {
        return new LinearLayout.LayoutParams(ww, hh, weight);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        Window win = getWindow();
        if (win != null) {
            win.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            win.setBackgroundDrawable(new ColorDrawable(Ui.BG));
            win.setStatusBarColor(Ui.BG);
            win.setNavigationBarColor(Ui.BG);
        }

        LinearLayout root = Ui.col(a);
        root.setBackgroundColor(Ui.BG);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        final LinearLayout header = Ui.row(a);
        header.setMinimumHeight(dp(56));
        header.setPadding(dp(6), 0, dp(10), 0);

        ImageView back = Ui.iconBtn(a, R.drawable.ic_arrow_forward, 0xFFDADDF0, 40, 10);
        back.setOnClickListener(v -> dismiss());
        header.addView(back, lp(dp(40), dp(40)));

        TextView title = Ui.text(a, "تخصيص", 17, Ui.TEXT, true);
        header.addView(title, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView done = Ui.text(a, "تم", 14, Ui.ACCENT_LIGHT, true);
        done.setPadding(dp(12), dp(8), dp(12), dp(8));
        done.setOnClickListener(v -> dismiss());
        header.addView(done, lp(ViewGroup.LayoutParams.WRAP_CONTENT, dp(40)));
        root.addView(header, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView sv = new ScrollView(a);
        sv.setFillViewport(true);
        sv.setClipToPadding(false);
        LinearLayout content = Ui.col(a);
        content.setPadding(dp(12), dp(6), dp(12), dp(28));
        sv.addView(content, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(sv, lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // ---- wheel ----
        LinearLayout c1 = card(content, "العجلة");
        c1.addView(Ui.dim(a, "عنوان العجلة", 12));
        EditText titleInput = new EditText(a);
        titleInput.setText(w.title);
        titleInput.setTextColor(Ui.TEXT);
        titleInput.setTextSize(14);
        titleInput.setSingleLine(true);
        titleInput.setHint("عجلة الأسماء");
        titleInput.setHintTextColor(Ui.FAINT);
        titleInput.setBackground(Ui.round(a, Ui.SURFACE2, 10));
        titleInput.setPadding(dp(12), dp(10), dp(12), dp(10));
        titleInput.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int st, int c, int af) { }

            public void onTextChanged(CharSequence s, int st, int b, int c) {
                w.title = s.toString();
                listener.onChanged();
            }

            public void afterTextChanged(Editable s) { }
        });
        LinearLayout.LayoutParams tlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = dp(8);
        c1.addView(titleInput, tlp);

        // ---- spin ----
        LinearLayout c2 = card(content, "الدوران");
        sliderRow(c2, "مدة الدوران", 1, 10, w.spinSeconds, " ث", v -> {
            w.spinSeconds = v;
            listener.onChanged();
        });
        switchRow(c2, "دوران بطيء", w.slowSpin, v -> {
            w.slowSpin = v;
            listener.onChanged();
        });
        switchRow(c2, "إزالة الفائز بعد الدوران", w.removeWinner, v -> {
            w.removeWinner = v;
            listener.onChanged();
        });
        switchRow(c2, "الكونفيتي", w.confetti, v -> {
            w.confetti = v;
            listener.onChanged();
        });

        // ---- sound ----
        LinearLayout c3 = card(content, "الصوت");
        switchRow(c3, "الأصوات", w.sound, v -> {
            w.sound = v;
            listener.onChanged();
        });
        sliderRow(c3, "مستوى الصوت", 0, 100, Math.round(w.volume * 100), "%", v -> {
            w.volume = v / 100f;
            listener.onChanged();
        });

        // ---- colors ----
        LinearLayout c4 = card(content, "ألوان العجلة");

        TextView presetTitle = Ui.text(a, "أنماط جاهزة", 12, Ui.DIM, false);
        c4.addView(presetTitle, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        android.widget.HorizontalScrollView phs = new android.widget.HorizontalScrollView(a);
        phs.setHorizontalScrollBarEnabled(false);
        phs.setClipToPadding(false);
        presetsRow = Ui.row(a);
        phs.addView(presetsRow, lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout.LayoutParams phsLp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        phsLp.topMargin = dp(6);
        c4.addView(phs, phsLp);
        rebuildPresets();

        TextView customTitle = Ui.text(a, "ألوان العجلة", 12, Ui.DIM, false);
        LinearLayout.LayoutParams ctLp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ctLp.topMargin = dp(10);
        c4.addView(customTitle, ctLp);

        android.widget.HorizontalScrollView hs = new android.widget.HorizontalScrollView(a);
        hs.setHorizontalScrollBarEnabled(false);
        paletteRow = Ui.row(a);
        hs.addView(paletteRow, lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        c4.addView(hs, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        rebuildPalette();

        TextView palHint = Ui.text(a, "اضغط لتغيير اللون، ومطولاً لحذفه. الألوان تتكرر تلقائياً إذا زاد عدد الأسماء.", 11, Ui.DIM, false);
        LinearLayout.LayoutParams phlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        phlp.topMargin = dp(4);
        c4.addView(palHint, phlp);

        LinearLayout palActions = Ui.row(a);
        palActions.setGravity(Gravity.CENTER_VERTICAL);
        TextView saveStyle = Ui.text(a, "حفظ ستايل", 12, Ui.ACCENT_LIGHT, true);
        saveStyle.setPadding(0, dp(10), dp(16), 0);
        saveStyle.setOnClickListener(v -> saveStyleDialog());
        palActions.addView(saveStyle, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView reset = Ui.text(a, "إعادة تعيين الألوان", 12, Ui.DIM, false);
        reset.setPadding(0, dp(10), 0, 0);
        reset.setOnClickListener(v -> {
            w.palette.clear();
            for (int c : Wheel.DEFAULT_PALETTE) w.palette.add(c);
            rebuildPalette();
            listener.onChanged();
        });
        palActions.addView(reset, lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        c4.addView(palActions, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        // ---- background ----
        LinearLayout c5 = card(content, "الخلفية");
        LinearLayout colorRow = Ui.row(a);
        colorRow.setPadding(0, dp(6), 0, dp(6));
        colorRow.addView(Ui.label(a, "لون الخلفية"), lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final View bgSwatch = new View(a);
        bgSwatch.setBackground(Ui.circle(a, w.bgColor, 0x66FFFFFF));
        bgSwatch.setOnClickListener(v -> ColorPickerDialog.show(a, w.bgColor, c -> {
            w.bgColor = c;
            bgSwatch.setBackground(Ui.circle(a, c, 0x66FFFFFF));
            listener.onChanged();
        }));
        colorRow.addView(bgSwatch, lp(dp(36), dp(36)));
        c5.addView(colorRow, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        bgPreview = new ImageView(a);
        bgPreview.setScaleType(ImageView.ScaleType.CENTER_CROP);
        bgPreview.setBackground(Ui.round(a, Ui.SURFACE2, 10));
        bgPreview.setClipToOutline(true);
        c5.addView(imageRow("صورة الخلفية", bgPreview, REQ_BG, true),
                lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        centerPreview = new ImageView(a);
        centerPreview.setScaleType(ImageView.ScaleType.CENTER_CROP);
        centerPreview.setBackground(Ui.round(a, Ui.SURFACE2, 10));
        centerPreview.setClipToOutline(true);
        c5.addView(imageRow("شعار المركز", centerPreview, REQ_CENTER, false),
                lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView note = Ui.text(a, "كل التغييرات تُحفظ على جهازك فقط.", 11, Ui.DIM, false);
        note.setGravity(Gravity.CENTER);
        note.setPadding(0, dp(4), 0, dp(8));
        content.addView(note, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        refreshImages();
        setContentView(root);

        root.setOnApplyWindowInsetsListener((v, ins) -> {
            header.setPadding(dp(6), ins.getSystemWindowInsetTop(), dp(10), 0);
            return ins;
        });
        root.requestApplyInsets();
    }

    private LinearLayout card(LinearLayout parent, String title) {
        LinearLayout c = Ui.col(a);
        c.setBackground(Ui.round(a, Ui.SURFACE, 16));
        c.setPadding(dp(16), dp(14), dp(16), dp(14));
        c.addView(Ui.sectionTitle(a, title));
        LinearLayout.LayoutParams p = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.bottomMargin = dp(12);
        parent.addView(c, p);
        return c;
    }

    private void switchRow(LinearLayout card, String label, boolean checked, BoolCb cb) {
        LinearLayout r = Ui.row(a);
        r.setPadding(0, dp(8), 0, dp(8));
        r.addView(Ui.label(a, label), lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        Switch sw = new Switch(a);
        sw.setChecked(checked);
        Ui.tintSwitch(sw);
        sw.setOnCheckedChangeListener((b, v) -> cb.on(v));
        r.addView(sw, lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        card.addView(r, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void sliderRow(LinearLayout card, String label, int min, int max, int value, String suffix, IntCb cb) {
        LinearLayout top = Ui.row(a);
        top.setPadding(0, dp(8), 0, 0);
        top.addView(Ui.label(a, label), lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        final TextView val = Ui.text(a, value + suffix, 13, Ui.ACCENT_LIGHT, true);
        top.addView(val);
        card.addView(top, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        SeekBar sb = new SeekBar(a);
        sb.setMax(max - min);
        sb.setProgress(value - min);
        sb.setPadding(0, 0, 0, 0);
        Ui.tintSeek(sb);
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                int v = min + progress;
                val.setText(v + suffix);
                cb.on(v);
            }

            public void onStartTrackingTouch(SeekBar seekBar) { }

            public void onStopTrackingTouch(SeekBar seekBar) { }
        });
        card.addView(sb, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void rebuildPresets() {
        if (presetsRow == null) return;
        presetsRow.removeAllViews();
        List<Palettes.Preset> all = new ArrayList<>(store.customPalettes());
        all.addAll(Palettes.builtIn());
        for (Palettes.Preset p : all) {
            LinearLayout.LayoutParams clp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.setMarginEnd(dp(6));
            presetsRow.addView(presetChip(p), clp);
        }
    }

    private View presetChip(final Palettes.Preset p) {
        LinearLayout chip = Ui.row(a);
        chip.setGravity(Gravity.CENTER_VERTICAL);
        chip.setPadding(dp(12), dp(9), dp(12), dp(9));
        chip.setBackground(Ui.round(a, p.custom ? 0xFF2A2740 : Ui.SURFACE2, 22));
        for (int i = 0; i < Math.min(5, p.colors.length); i++) {
            View dot = new View(a);
            dot.setBackground(Ui.circle(a, p.colors[i], 0));
            LinearLayout.LayoutParams dlp = lp(dp(14), dp(14));
            dlp.setMarginEnd(dp(4));
            chip.addView(dot, dlp);
        }
        TextView name = Ui.text(a, p.name, 13, Ui.TEXT, true);
        LinearLayout.LayoutParams nlp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.setMarginStart(dp(7));
        chip.addView(name, nlp);
        chip.setOnClickListener(v -> {
            w.palette.clear();
            for (int c : p.colors) w.palette.add(c);
            rebuildPalette();
            listener.onChanged();
        });
        if (p.custom) {
            chip.setOnLongClickListener(v -> {
                new AlertDialog.Builder(a)
                        .setTitle("حذف النمط")
                        .setMessage("هل تريد حذف نمط «" + p.name + "»؟")
                        .setPositiveButton("حذف", (d, ww) -> {
                            store.deleteCustomPalette(p.name);
                            rebuildPresets();
                        })
                        .setNegativeButton("إلغاء", null)
                        .show();
                return true;
            });
        }
        return chip;
    }

    private void saveStyleDialog() {
        EditText input = new EditText(a);
        input.setHint("اسم الستايل");
        input.setHintTextColor(Ui.FAINT);
        input.setTextColor(Ui.TEXT);
        input.setTextSize(14);
        input.setSingleLine(true);
        input.setBackground(Ui.round(a, Ui.SURFACE2, 10));
        input.setPadding(dp(12), dp(10), dp(12), dp(10));

        LinearLayout box = Ui.col(a);
        box.setPadding(dp(20), dp(8), dp(20), 0);
        box.addView(input, lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(48)));

        new AlertDialog.Builder(a)
                .setTitle("حفظ ستايل")
                .setMessage("اكتب اسماً للستايل ثم اختر نوعه في الخطوة التالية.")
                .setView(box)
                .setPositiveButton("متابعة", (d, ww) -> {
                    String name = input.getText().toString().trim();
                    if (name.isEmpty()) name = "ستايلي";
                    askStyleType(name);
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private void askStyleType(final String name) {
        new AlertDialog.Builder(a)
                .setTitle("نوع الستايل")
                .setMessage("هل تريد حفظ «" + name + "» كستايل ألوان فقط، أم كستايل عجلة كامل بالأسماء والخلفية والإعدادات؟")
                .setPositiveButton("ألوان فقط", (d, ww) -> {
                    store.saveCustomPalette(name, w.palette);
                    rebuildPresets();
                    Ui.toast(a, "تم حفظ ستايل الألوان");
                })
                .setNeutralButton("عجلة كاملة", (d, ww) -> {
                    store.saveWheelStyle(name, w);
                    Ui.toast(a, "تم حفظ ستايل العجلة في القوالب");
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private void rebuildPalette() {
        if (paletteRow == null) return;
        paletteRow.removeAllViews();
        for (int i = 0; i < w.palette.size(); i++) {
            final int idx = i;
            final int color = w.palette.get(i);
            View sw = new View(a);
            sw.setBackground(Ui.circle(a, color, 0x66FFFFFF));
            LinearLayout.LayoutParams p = lp(dp(40), dp(40));
            p.setMargins(dp(4), dp(4), dp(4), dp(4));
            sw.setOnClickListener(v -> ColorPickerDialog.show(a, color, c -> {
                w.palette.set(idx, c);
                rebuildPalette();
                listener.onChanged();
            }));
            sw.setOnLongClickListener(v -> {
                if (w.palette.size() > 1) {
                    w.palette.remove(idx);
                    rebuildPalette();
                    listener.onChanged();
                }
                return true;
            });
            paletteRow.addView(sw, p);
        }
        TextView add = Ui.text(a, "+", 22, Ui.ACCENT_LIGHT, true);
        add.setGravity(Gravity.CENTER);
        Ui.ripple(add, Ui.circle(a, Ui.SURFACE2, 0x44FFFFFF));
        LinearLayout.LayoutParams p = lp(dp(40), dp(40));
        p.setMargins(dp(4), dp(4), dp(4), dp(4));
        add.setOnClickListener(v -> ColorPickerDialog.show(a, 0xFF64B1E3, c -> {
            w.palette.add(c);
            rebuildPalette();
            listener.onChanged();
        }));
        paletteRow.addView(add, p);
    }

    private LinearLayout imageRow(String label, ImageView preview, int req, boolean isBg) {
        LinearLayout r = Ui.row(a);
        r.setPadding(0, dp(8), 0, dp(4));
        r.addView(Ui.label(a, label), lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        r.addView(preview, lp(dp(44), dp(44)));

        TextView pick = Ui.text(a, "اختيار", 12, Ui.ACCENT_LIGHT, true);
        pick.setPadding(dp(8), dp(8), dp(8), dp(8));
        pick.setOnClickListener(v -> listener.pickImage(req));
        r.addView(pick, lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView clear = Ui.text(a, "إزالة", 12, Ui.DIM, false);
        clear.setPadding(dp(8), dp(8), dp(8), dp(8));
        clear.setOnClickListener(v -> {
            if (isBg) w.bgImage = null;
            else w.centerImage = null;
            Store.clearCache();
            refreshImages();
            listener.onChanged();
        });
        r.addView(clear, lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return r;
    }

    public void refreshImages() {
        setPreview(bgPreview, w.bgImage);
        setPreview(centerPreview, w.centerImage);
    }

    private void setPreview(ImageView v, String path) {
        if (v == null) return;
        if (path != null) {
            Bitmap b = Store.loadBitmap(path);
            if (b != null) {
                v.clearColorFilter();
                v.setPadding(0, 0, 0, 0);
                v.setImageBitmap(b);
                return;
            }
        }
        v.setImageDrawable(null);
        v.setColorFilter(Ui.FAINT);
        v.setImageResource(R.drawable.ic_image);
        v.setPadding(dp(10), dp(10), dp(10), dp(10));
    }
}
