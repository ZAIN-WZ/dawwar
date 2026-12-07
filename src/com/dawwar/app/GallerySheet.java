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

import java.util.List;

public class GallerySheet extends Dialog {
    public interface OnPick {
        void onPick(Templates.Template t);

        void onPickStyle(String name, Wheel w);
    }

    private final Activity a;
    private final OnPick callback;
    private final Store store;
    private LinearLayout content;
    private LinearLayout header;

    public GallerySheet(Activity a, OnPick cb) {
        super(a, R.style.Theme_Dawwar_Sheet);
        this.a = a;
        this.callback = cb;
        this.store = new Store(a);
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
        TextView title = Ui.text(a, "القوالب", 17, Ui.TEXT, true);
        header.addView(title, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        header.addView(Ui.text(a, "جاهزة للاستخدام", 11, Ui.DIM, false),
                lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(header, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView sv = new ScrollView(a);
        sv.setFillViewport(true);
        content = Ui.col(a);
        content.setPadding(dp(10), dp(4), dp(10), dp(24));
        sv.addView(content, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(sv, lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        populate();
        setContentView(root);
        root.setOnApplyWindowInsetsListener((v, ins) -> {
            header.setPadding(dp(6), ins.getSystemWindowInsetTop(), dp(10), 0);
            return ins;
        });
        root.requestApplyInsets();
    }

    private void populate() {
        content.removeAllViews();

        List<Store.Saved> styles = store.wheelStyles();
        if (!styles.isEmpty()) {
            TextView title = Ui.text(a, "ستايلاتي", 14, Ui.TEXT, true);
            title.setPadding(dp(4), dp(6), dp(4), dp(4));
            content.addView(title, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            TextView hint = Ui.text(a, "اضغط لتطبيق الستايل، ومطولاً لحذفه.", 11, Ui.DIM, false);
            hint.setPadding(dp(4), 0, dp(4), dp(4));
            content.addView(hint, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            for (int i = 0; i < styles.size(); i += 2) {
                addPair(buildStyleCard(styles.get(i)),
                        i + 1 < styles.size() ? buildStyleCard(styles.get(i + 1)) : null);
            }
            TextView templatesTitle = Ui.text(a, "قوالب جاهزة", 14, Ui.TEXT, true);
            templatesTitle.setPadding(dp(4), dp(12), dp(4), dp(4));
            content.addView(templatesTitle, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        List<Templates.Template> all = Templates.all();
        for (int i = 0; i < all.size(); i += 2) {
            addPair(buildCard(all.get(i)),
                    i + 1 < all.size() ? buildCard(all.get(i + 1)) : null);
        }
    }

    private void addPair(View first, View second) {
        LinearLayout row = Ui.row(a);
        LinearLayout.LayoutParams rlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = dp(6);
        rlp.bottomMargin = dp(6);
        content.addView(row, rlp);

        LinearLayout.LayoutParams c1 = lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        c1.setMarginEnd(dp(5));
        row.addView(first, c1);

        if (second != null) {
            LinearLayout.LayoutParams c2 = lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
            c2.setMarginStart(dp(5));
            row.addView(second, c2);
        } else {
            View filler = new View(a);
            LinearLayout.LayoutParams c2 = lp(0, 1, 1f);
            c2.setMarginStart(dp(5));
            row.addView(filler, c2);
        }
    }

    private View buildCard(final Templates.Template t) {
        Wheel tw = new Wheel();
        tw.entries.clear();
        for (String s : t.entries) tw.entries.add(new Entry(s));
        tw.palette.clear();
        for (int c : t.palette) tw.palette.add(c);
        tw.title = t.name;

        View card = cardShell(tw, t.name, t.entries.length + " إدخالات", false);
        card.setOnClickListener(v -> {
            dismiss();
            if (callback != null) callback.onPick(t);
        });
        return card;
    }

    private View buildStyleCard(final Store.Saved saved) {
        final Wheel tw = store.open(saved);
        int count = 0;
        if (tw != null) count = tw.entries.size();
        View card = cardShell(tw, saved.name, count + " إدخال  •  ستايل عجلة", true);
        card.setOnClickListener(v -> {
            dismiss();
            if (callback != null && tw != null) callback.onPickStyle(saved.name, tw);
        });
        card.setOnLongClickListener(v -> {
            new AlertDialog.Builder(a)
                    .setTitle("حذف الستايل")
                    .setMessage("هل تريد حذف «" + saved.name + "» من ستايلاتك؟")
                    .setPositiveButton("حذف", (d, ww) -> {
                        store.deleteWheelStyle(saved.id);
                        populate();
                    })
                    .setNegativeButton("إلغاء", null)
                    .show();
            return true;
        });
        return card;
    }

    private View cardShell(Wheel tw, String name, String subtitle, boolean custom) {
        LinearLayout card = Ui.col(a);
        card.setPadding(dp(10), dp(10), dp(10), dp(12));
        Ui.ripple(card, Ui.round(a, Ui.SURFACE, 16));

        if (tw != null) {
            WheelView preview = new WheelView(a);
            preview.setPreview(true);
            preview.setWheel(tw);
            FrameLayout frame = new FrameLayout(a);
            frame.addView(preview, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
            card.addView(frame, lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(112)));
        } else {
            LinearLayout empty = Ui.col(a);
            empty.setGravity(Gravity.CENTER);
            empty.addView(Ui.icon(a, R.drawable.ic_grid, Ui.FAINT, 28));
            card.addView(empty, lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(112)));
        }

        TextView title = Ui.text(a, name, 13, Ui.TEXT, true);
        title.setGravity(Gravity.CENTER);
        title.setSingleLine(true);
        title.setEllipsize(android.text.TextUtils.TruncateAt.END);
        LinearLayout.LayoutParams nlp = lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        nlp.topMargin = dp(8);
        card.addView(title, nlp);

        TextView count = Ui.text(a, subtitle, 10.5f, custom ? Ui.ACCENT_LIGHT : Ui.DIM, custom);
        count.setGravity(Gravity.CENTER);
        count.setSingleLine(true);
        card.addView(count, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return card;
    }
}
