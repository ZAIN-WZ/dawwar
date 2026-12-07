package com.dawwar.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class OpenSheet extends Dialog {
    public interface Listener {
        void onOpen(Store.Saved s);
        void onImport();
    }

    private final Activity a;
    private final Store store;
    private final Listener listener;
    private LinearLayout list;
    private LinearLayout header;

    public OpenSheet(Activity a, Store store, Listener l) {
        super(a, R.style.Theme_Dawwar_Sheet);
        this.a = a;
        this.store = store;
        this.listener = l;
    }

    private int dp(int v) {
        return Ui.dp(a, v);
    }

    private LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    private LinearLayout.LayoutParams lp(int w, int h, float weight) {
        return new LinearLayout.LayoutParams(w, h, weight);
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

        header = Ui.row(a);
        header.setMinimumHeight(dp(56));
        header.setPadding(dp(6), 0, dp(10), 0);
        ImageView close = Ui.iconBtn(a, R.drawable.ic_close, 0xFFDADDF0, 40, 10);
        close.setOnClickListener(v -> dismiss());
        header.addView(close, lp(dp(40), dp(40)));
        TextView title = Ui.text(a, "فتح عجلة", 17, Ui.TEXT, true);
        header.addView(title, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(header, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView sv = new ScrollView(a);
        sv.setFillViewport(true);
        list = Ui.col(a);
        list.setPadding(dp(10), dp(4), dp(10), dp(16));
        sv.addView(list, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(sv, lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        TextView importBtn = Ui.button(a, "استيراد من ملف", false);
        LinearLayout.LayoutParams blp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(48));
        blp.setMargins(dp(14), dp(6), dp(14), dp(16));
        importBtn.setOnClickListener(v -> {
            dismiss();
            if (listener != null) listener.onImport();
        });
        root.addView(importBtn, blp);

        reload();
        setContentView(root);
        root.setOnApplyWindowInsetsListener((v, ins) -> {
            header.setPadding(dp(6), ins.getSystemWindowInsetTop(), dp(10), 0);
            return ins;
        });
        root.requestApplyInsets();
    }

    private void reload() {
        if (list == null) return;
        list.removeAllViews();
        List<Store.Saved> saved = store.saved();
        if (saved.isEmpty()) {
            TextView empty = Ui.text(a, "لا توجد عجلات محفوظة بعد", 14, Ui.DIM, false);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, dp(60), 0, dp(10));
            list.addView(empty, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            TextView hint = Ui.text(a, "اضغط «حفظ» في الشريط السفلي لحفظ عجلتك على الجهاز.", 12, Ui.FAINT, false);
            hint.setGravity(Gravity.CENTER);
            hint.setPadding(dp(30), 0, dp(30), dp(20));
            list.addView(hint, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            return;
        }
        for (Store.Saved s : saved) {
            list.addView(buildRow(s), lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            list.addView(Ui.divider(a));
        }
    }

    private View buildRow(final Store.Saved s) {
        LinearLayout row = Ui.row(a);
        row.setPadding(dp(12), dp(10), dp(6), dp(10));
        Ui.ripple(row, Ui.round(a, 0x00000000, 10));

        int count = 0;
        try {
            JSONObject o = new JSONObject(s.json);
            if (o.optJSONArray("entries") != null) count = o.optJSONArray("entries").length();
        } catch (Exception ignored) { }

        Wheel w = store.open(s);
        FrameLayout thumb = new FrameLayout(a);
        thumb.setBackground(Ui.round(a, Ui.SURFACE2, 12));
        if (w != null) {
            WheelView pv = new WheelView(a);
            pv.setPreview(true);
            pv.setWheel(w);
            thumb.addView(pv, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        } else {
            ImageView ic = Ui.icon(a, R.drawable.ic_folder, Ui.FAINT, 22);
            FrameLayout.LayoutParams ilp = new FrameLayout.LayoutParams(dp(22), dp(22));
            ilp.gravity = Gravity.CENTER;
            thumb.addView(ic, ilp);
        }
        LinearLayout.LayoutParams tlp = lp(dp(44), dp(44));
        tlp.setMarginEnd(dp(12));
        row.addView(thumb, tlp);

        LinearLayout texts = Ui.col(a);
        TextView name = Ui.text(a, s.name, 14, Ui.TEXT, true);
        name.setSingleLine(true);
        name.setEllipsize(android.text.TextUtils.TruncateAt.END);
        texts.addView(name);
        String date = new SimpleDateFormat("d MMM yyyy", new Locale("ar")).format(new Date(s.updated));
        texts.addView(Ui.text(a, count + " إدخال  •  " + date, 11, Ui.DIM, false));
        row.addView(texts, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        ImageView del = Ui.icon(a, R.drawable.ic_trash, 0xFFE57373, 18);
        del.setPadding(dp(8), dp(8), dp(8), dp(8));
        Ui.borderless(del);
        del.setOnClickListener(v -> new AlertDialog.Builder(a)
                .setTitle("حذف العجلة")
                .setMessage("هل تريد حذف «" + s.name + "» من الجهاز؟")
                .setPositiveButton("حذف", (d, ww) -> {
                    store.deleteSaved(s.id);
                    reload();
                })
                .setNegativeButton("إلغاء", null)
                .show());
        row.addView(del, lp(dp(36), dp(36)));

        row.setOnClickListener(v -> {
            dismiss();
            if (listener != null) listener.onOpen(s);
        });
        return row;
    }
}
