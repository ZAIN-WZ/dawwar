package com.dawwar.app;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

public class ColorPickerDialog extends Dialog {
    public interface OnPick {
        void onPick(int color);
    }

    private static final int[] PRESETS = {
            0xFFF8DE75, 0xFFF7A35C, 0xFFE57373, 0xFFF49AC1, 0xFFB280C7, 0xFF64B1E3,
            0xFF6FD6C6, 0xFF88E1AE, 0xFFA5D6A7, 0xFFFFF59D, 0xFFFFCC80, 0xFFBCAAA4,
            0xFFFFFFFF, 0xFFE0E0E0, 0xFF9E9E9E, 0xFF616161, 0xFF37474F, 0xFF263238,
            0xFF4A45B0, 0xFF7E57C2, 0xFF26A69A, 0xFF42A5F5, 0xFFEF5350, 0xFFFF7043
    };

    private final Activity act;
    private final int initial;
    private final OnPick callback;
    private int current;
    private View preview;
    private EditText hex;
    private HsvPickerView spectrum;
    private boolean updating;
    private final List<View> swatches = new ArrayList<>();
    private final List<Integer> swatchColors = new ArrayList<>();

    public ColorPickerDialog(Activity a, int initial, OnPick cb) {
        super(a, R.style.Theme_Dawwar_Dialog);
        this.act = a;
        this.initial = initial;
        this.callback = cb;
    }

    public static void show(Activity a, int initial, OnPick cb) {
        new ColorPickerDialog(a, initial, cb).show();
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        Activity a = act;
        int dp = Ui.dp(a, 1);
        current = initial;

        LinearLayout root = new LinearLayout(a);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp * 20, dp * 18, dp * 20, dp * 14);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        TextView title = Ui.text(a, "اختر لوناً", 17, Ui.TEXT, true);
        root.addView(title);

        LinearLayout row = new LinearLayout(a);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp * 14;
        root.addView(row, rlp);

        preview = new View(a);
        preview.setBackground(Ui.circle(a, current, 0x66FFFFFF));
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(dp * 44, dp * 44);
        plp.setMarginEnd(dp * 12);
        row.addView(preview, plp);

        hex = new EditText(a);
        hex.setText(hexOf(current));
        hex.setTextColor(Ui.TEXT);
        hex.setTextSize(15);
        hex.setSingleLine(true);
        hex.setTypeface(android.graphics.Typeface.MONOSPACE);
        hex.setBackground(Ui.round(a, Ui.SURFACE2, 10));
        hex.setPadding(dp * 12, dp * 10, dp * 12, dp * 10);
        hex.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_CHARACTERS);
        hex.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int st, int c, int af) { }
            public void onTextChanged(CharSequence s, int st, int b, int c) {
                if (updating) return;
                int col = parseHex(s.toString());
                if (col != 0) {
                    current = col;
                    preview.setBackground(Ui.circle(a, current, 0x66FFFFFF));
                    if (spectrum != null) spectrum.setColor(current);
                    updateSwatches();
                }
            }
            public void afterTextChanged(Editable s) { }
        });
        row.addView(hex, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        TextView spectrumLabel = Ui.text(a, "درجات الألوان — اختر أي لون", 12, Ui.DIM, false);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp * 16;
        root.addView(spectrumLabel, slp);

        spectrum = new HsvPickerView(a);
        spectrum.setColor(current);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, dp * 170);
        hlp.topMargin = dp * 6;
        root.addView(spectrum, hlp);

        spectrum.setOnColorChanged(c -> {
            if (updating) return;
            updating = true;
            current = c;
            preview.setBackground(Ui.circle(a, current, 0x66FFFFFF));
            hex.setText(hexOf(c));
            hex.setSelection(hex.getText().length());
            updateSwatches();
            updating = false;
        });

        LinearLayout grid = new LinearLayout(a);
        grid.setOrientation(LinearLayout.VERTICAL);
        LinearLayout.LayoutParams glp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        glp.topMargin = dp * 16;
        root.addView(grid, glp);

        int cols = 6;
        for (int i = 0; i < PRESETS.length; i += cols) {
            LinearLayout line = new LinearLayout(a);
            line.setOrientation(LinearLayout.HORIZONTAL);
            for (int j = 0; j < cols && i + j < PRESETS.length; j++) {
                final int color = PRESETS[i + j];
                View sw = new View(a);
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp * 38, 1f);
                lp.setMargins(dp * 3, dp * 3, dp * 3, dp * 3);
                sw.setBackground(Ui.circle(a, color, 0x33FFFFFF));
                sw.setOnClickListener(v -> {
                    current = color;
                    hex.setText(hexOf(color));
                    hex.setSelection(hex.getText().length());
                    preview.setBackground(Ui.circle(a, current, 0x66FFFFFF));
                    updateSwatches();
                });
                line.addView(sw, lp);
                swatches.add(sw);
                swatchColors.add(color);
            }
            grid.addView(line, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        LinearLayout buttons = new LinearLayout(a);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.topMargin = dp * 18;
        root.addView(buttons, blp);

        TextView cancel = Ui.button(a, "إلغاء", false);
        TextView ok = Ui.button(a, "موافق", true);
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, dp * 46, 1f);
        lp1.setMarginEnd(dp * 6);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, dp * 46, 1f);
        lp2.setMarginStart(dp * 6);
        buttons.addView(cancel, lp1);
        buttons.addView(ok, lp2);

        cancel.setOnClickListener(v -> dismiss());
        ok.setOnClickListener(v -> {
            int col = parseHex(hex.getText().toString());
            if (col == 0) {
                Ui.toast(a, "اكتب لوناً صحيحاً مثل #F8DE75");
                return;
            }
            dismiss();
            if (callback != null) callback.onPick(col);
        });

        setContentView(root);
        updateSwatches();

        Window w = getWindow();
        if (w != null) {
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setLayout(Math.min(dp * 340, a.getResources().getDisplayMetrics().widthPixels - dp * 32),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            w.setGravity(Gravity.CENTER);
        }
    }

    private void updateSwatches() {
        for (int i = 0; i < swatches.size(); i++) {
            int c = swatchColors.get(i);
            swatches.get(i).setBackground(Ui.circle(act, c,
                    c == current ? 0xFFFFFFFF : 0x33FFFFFF));
        }
    }

    private static String hexOf(int c) {
        return String.format("#%06X", c & 0xFFFFFF);
    }

    private static int parseHex(String s) {
        try {
            String v = s.trim();
            if (v.startsWith("#")) v = v.substring(1);
            if (v.length() == 3) {
                v = "" + v.charAt(0) + v.charAt(0) + v.charAt(1) + v.charAt(1) + v.charAt(2) + v.charAt(2);
            }
            if (v.length() == 6) v = "FF" + v;
            if (v.length() != 8) return 0;
            return (int) Long.parseLong(v, 16);
        } catch (Exception e) {
            return 0;
        }
    }
}
