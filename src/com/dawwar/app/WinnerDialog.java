package com.dawwar.app;

import android.app.Activity;
import android.app.Dialog;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.os.Bundle;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public class WinnerDialog extends Dialog {
    private final Activity act;
    private final String winner;
    private final int[] colors;
    private final boolean confettiOn;
    private final Runnable onRemove;
    private ConfettiView confetti;

    public WinnerDialog(Activity a, String winner, int[] colors, boolean confettiOn, Runnable onRemove) {
        super(a, R.style.Theme_Dawwar_Winner);
        this.act = a;
        this.winner = winner;
        this.colors = colors;
        this.confettiOn = confettiOn;
        this.onRemove = onRemove;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        requestWindowFeature(Window.FEATURE_NO_TITLE);
        Window win = getWindow();
        if (win != null) {
            win.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            win.setLayout(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT);
            win.setGravity(Gravity.CENTER);
        }
        setCanceledOnTouchOutside(true);

        final Activity a = act;
        int dp = Ui.dp(a, 1);

        FrameLayout root = new FrameLayout(a);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);

        confetti = new ConfettiView(a);
        root.addView(confetti, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        LinearLayout card = new LinearLayout(a);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setGravity(Gravity.CENTER_HORIZONTAL);
        card.setPadding(dp * 22, dp * 10, dp * 22, dp * 24);
        card.setBackground(Ui.round(a, 0xFF1F1F1F, 22));
        card.setElevation(dp * 12);

        LinearLayout topRow = Ui.row(a);
        topRow.setGravity(Gravity.CENTER_VERTICAL);
        View topSpacer = new View(a);
        topRow.addView(topSpacer, new LinearLayout.LayoutParams(0, 1, 1f));
        ImageView x = Ui.iconBtn(a, R.drawable.ic_close, 0xFFDADDF0, 36, 8);
        x.setOnClickListener(v -> dismiss());
        topRow.addView(x, new LinearLayout.LayoutParams(dp * 36, dp * 36));
        card.addView(topRow, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout dots = new LinearLayout(a);
        dots.setGravity(Gravity.CENTER);
        dots.setOrientation(LinearLayout.HORIZONTAL);
        int[] dotColors = colors == null || colors.length == 0
                ? new int[]{0xFF88E1AE, 0xFF64B1E3, 0xFFB280C7, 0xFFF8DE75} : colors;
        for (int i = 0; i < Math.min(5, Math.max(3, dotColors.length)); i++) {
            View d = new View(a);
            d.setBackground(Ui.circle(a, dotColors[i % dotColors.length], 0));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp * 9, dp * 9);
            lp.setMarginEnd(dp * 6);
            dots.addView(d, lp);
        }
        card.addView(dots);

        TextView small = Ui.text(a, "لدينا فائز!", 15, Ui.ACCENT_LIGHT, true);
        small.setGravity(Gravity.CENTER);
        small.setLetterSpacing(0.06f);
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = dp * 16;
        card.addView(small, slp);

        TextView name = Ui.text(a, winner == null || winner.isEmpty() ? "بدون اسم" : winner, 44, Ui.TEXT, true);
        name.setGravity(Gravity.CENTER);
        name.setMaxLines(4);
        name.setAutoSizeTextTypeUniformWithConfiguration(18, 46, 1, TypedValue.COMPLEX_UNIT_SP);
        name.setPadding(0, dp * 8, 0, dp * 22);
        name.setShadowLayer(dp * 8, 0, dp * 2, 0x99000000);
        card.addView(name, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout buttons = new LinearLayout(a);
        buttons.setOrientation(LinearLayout.HORIZONTAL);
        buttons.setGravity(Gravity.CENTER);
        TextView remove = Ui.button(a, "إزالة", true);
        TextView close = Ui.button(a, "إغلاق", false);
        LinearLayout.LayoutParams lp1 = new LinearLayout.LayoutParams(0, dp * 48, 1f);
        lp1.setMarginEnd(dp * 6);
        LinearLayout.LayoutParams lp2 = new LinearLayout.LayoutParams(0, dp * 48, 1f);
        lp2.setMarginStart(dp * 6);
        buttons.addView(remove, lp1);
        buttons.addView(close, lp2);
        card.addView(buttons, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        TextView hint = Ui.text(a, "اضغط في أي مكان للإغلاق", 11, Ui.DIM, false);
        hint.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.topMargin = dp * 14;
        card.addView(hint, hlp);

        FrameLayout.LayoutParams cardLp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        cardLp.gravity = Gravity.CENTER;
        cardLp.setMargins(dp * 22, dp * 22, dp * 22, dp * 22);
        root.addView(card, cardLp);

        remove.setOnClickListener(v -> {
            dismiss();
            if (onRemove != null) onRemove.run();
        });
        close.setOnClickListener(v -> dismiss());

        setContentView(root);
    }

    @Override
    public void show() {
        super.show();
        if (confettiOn && confetti != null) {
            confetti.post(() -> confetti.burst(colors));
        }
    }

    @Override
    public void dismiss() {
        if (confetti != null) confetti.stop();
        super.dismiss();
    }
}
