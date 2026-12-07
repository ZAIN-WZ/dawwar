package com.dawwar.app;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.Intent;
import android.graphics.Bitmap;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.util.TypedValue;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupMenu;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class MainActivity extends Activity {
    private static final int REQ_ENTRY_IMG = 101;
    private static final int REQ_BG = 102;
    private static final int REQ_CENTER = 103;
    private static final int REQ_IMPORT = 104;
    private static final int REQ_EXPORT = 105;

    private Wheel wheel;
    private Store store;
    private Sound sound;

    private LinearLayout root;
    private LinearLayout header;
    private LinearLayout wheelArea;
    private SquareLayout wheelSquare;
    private LinearLayout panel;
    private LinearLayout bottomBar;
    private LinearLayout toolbar;
    private HorizontalScrollView toolbarScroll;
    private LinearLayout entriesBox;
    private LinearLayout resultsBox;
    private ScrollView entriesScroll;
    private ScrollView resultsScroll;
    private WheelView wheelView;
    private ImageView bgImageView;
    private View scrim;
    private ImageView soundIcon;
    private ImageView fullscreenIcon;
    private TextView titleSub;
    private TextView hintView;
    private TextView badgeEntries;
    private TextView badgeResults;
    private TabView tabEntries;
    private TabView tabResults;
    private CustomizeSheet customizeSheet;

    private final ArrayList<EditText> rowEdits = new ArrayList<>();
    private boolean advanced = false;
    private boolean resultsTab = false;
    private boolean fullscreen = false;
    private boolean binding = false;
    private int pendingEntryIndex = -1;
    private String openedSavedName = null;
    private String openedSavedJson = null;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().getDecorView().setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        getWindow().setStatusBarColor(Ui.BG);
        getWindow().setNavigationBarColor(Ui.BG);

        store = new Store(this);
        wheel = store.loadCurrent();
        sound = new Sound(this);
        sound.enabled = wheel.sound;
        sound.volume = wheel.volume;

        buildUi();
        bindWheel(true);
    }

    private int dp(int v) {
        return Ui.dp(this, v);
    }

    private LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    private LinearLayout.LayoutParams lp(int w, int h, float weight) {
        return new LinearLayout.LayoutParams(w, h, weight);
    }

    private LinearLayout.LayoutParams lpM(int w, int h, int l, int t, int r, int b) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(w, h);
        p.setMargins(l, t, r, b);
        return p;
    }

    private void buildUi() {
        root = Ui.col(this);
        root.setBackgroundColor(Ui.BG);
        root.setLayoutDirection(View.LAYOUT_DIRECTION_RTL);
        setContentView(root, new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));

        header = buildHeader();
        root.addView(header, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        wheelArea = buildWheelArea();
        root.addView(wheelArea, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        panel = buildPanel();
        LinearLayout.LayoutParams plp = lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
        plp.setMargins(dp(8), dp(2), dp(8), dp(6));
        root.addView(panel, plp);

        bottomBar = buildBottomBar();
        root.addView(bottomBar, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        root.setOnApplyWindowInsetsListener((v, ins) -> {
            int top = ins.getSystemWindowInsetTop();
            int bottom = ins.getSystemWindowInsetBottom();
            if (Build.VERSION.SDK_INT >= 30) {
                int ime = ins.getInsets(WindowInsets.Type.ime()).bottom;
                if (ime > bottom) bottom = ime;
            }
            header.setPadding(dp(10), top, dp(4), 0);
            bottomBar.setPadding(0, 0, 0, bottom);
            return ins;
        });
        root.requestApplyInsets();
    }

    private LinearLayout buildHeader() {
        LinearLayout h = Ui.row(this);
        h.setBackgroundColor(Ui.HEADER);
        h.setMinimumHeight(dp(56));
        h.setPadding(dp(10), 0, dp(4), 0);

        ImageView logo = Ui.icon(this, R.drawable.ic_logo, 0xFFFFFFFF, 26);
        h.addView(logo, lp(dp(28), dp(28)));

        LinearLayout titles = Ui.col(this);
        TextView brand = Ui.text(this, "دوّار", 17, Ui.TEXT, true);
        titleSub = Ui.text(this, wheel.title, 11, Ui.DIM, false);
        titleSub.setSingleLine(true);
        titleSub.setEllipsize(TextUtils.TruncateAt.END);
        titles.addView(brand);
        titles.addView(titleSub);
        LinearLayout.LayoutParams tlp = lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        tlp.setMarginStart(dp(10));
        h.addView(titles, tlp);

        soundIcon = Ui.iconBtn(this, R.drawable.ic_volume_on, 0xFFDADDF0, 40, 9);
        fullscreenIcon = Ui.iconBtn(this, R.drawable.ic_fullscreen, 0xFFDADDF0, 40, 9);
        ImageView more = Ui.iconBtn(this, R.drawable.ic_more, 0xFFDADDF0, 40, 9);

        h.addView(soundIcon, lp(dp(40), dp(40)));
        h.addView(fullscreenIcon, lp(dp(40), dp(40)));
        h.addView(more, lp(dp(40), dp(40)));

        soundIcon.setOnClickListener(v -> toggleSound());
        fullscreenIcon.setOnClickListener(v -> toggleFullscreen());
        more.setOnClickListener(this::showMoreMenu);
        return h;
    }

    private LinearLayout buildWheelArea() {
        LinearLayout area = Ui.col(this);
        area.setBackgroundColor(wheel.bgColor);

        wheelSquare = new SquareLayout(this);
        wheelSquare.setMaxHeight((int) (getResources().getDisplayMetrics().heightPixels * 0.54f));

        bgImageView = new ImageView(this);
        bgImageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        bgImageView.setVisibility(View.GONE);
        wheelSquare.addView(bgImageView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        scrim = new View(this);
        scrim.setBackgroundColor(0x66000000);
        scrim.setVisibility(View.GONE);
        wheelSquare.addView(scrim, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        wheelView = new WheelView(this);
        wheelView.setListener(new WheelView.Listener() {
            public void onTick() {
                sound.tick();
            }

            public void onSpinEnd(Entry entry) {
                handleSpinEnd(entry);
            }
        });
        wheelView.setOnClickListener(v -> spin());
        wheelSquare.addView(wheelView, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        area.addView(wheelSquare, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        hintView = Ui.text(this, "اضغط على العجلة للدوران", 11.5f, Ui.DIM, false);
        hintView.setGravity(Gravity.CENTER);
        hintView.setPadding(0, dp(2), 0, dp(8));
        area.addView(hintView, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        return area;
    }

    private LinearLayout buildPanel() {
        LinearLayout panel = Ui.col(this);
        panel.setBackground(Ui.round(this, Ui.SURFACE, 14));

        LinearLayout tabs = Ui.row(this);
        tabs.setPadding(dp(6), 0, dp(6), 0);
        tabEntries = new TabView("الإدخالات");
        tabResults = new TabView("النتائج");
        badgeEntries = tabEntries.badge;
        badgeResults = tabResults.badge;
        tabs.addView(tabEntries, lp(ViewGroup.LayoutParams.WRAP_CONTENT, dp(48)));
        tabs.addView(tabResults, lp(ViewGroup.LayoutParams.WRAP_CONTENT, dp(48)));
        View spacer = new View(this);
        tabs.addView(spacer, lp(0, 1, 1f));
        tabEntries.setOnClickListener(v -> setTab(false));
        tabResults.setOnClickListener(v -> setTab(true));
        panel.addView(tabs, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        panel.addView(Ui.divider(this));

        toolbar = Ui.row(this);
        toolbar.setPadding(dp(10), dp(6), dp(10), dp(6));
        TextView shuffle = chip("خلط", R.drawable.ic_shuffle);
        shuffle.setOnClickListener(v -> shuffleEntries());
        TextView sort = chip("ترتيب", R.drawable.ic_sort);
        sort.setOnClickListener(v -> sortEntries());
        TextView paste = chip("لصق", R.drawable.ic_paste);
        paste.setOnClickListener(v -> pasteClipboard());
        TextView image = chip("صورة", R.drawable.ic_image);
        image.setOnClickListener(this::showImageMenu);
        TextView adv = chip("متقدم", R.drawable.ic_tune);
        adv.setOnClickListener(v -> toggleAdvanced());
        toolbar.addView(shuffle, chipLp());
        toolbar.addView(sort, chipLp());
        toolbar.addView(paste, chipLp());
        toolbar.addView(image, chipLp());
        toolbar.addView(adv, chipLp());

        toolbarScroll = new HorizontalScrollView(this);
        toolbarScroll.setHorizontalScrollBarEnabled(false);
        toolbarScroll.setClipToPadding(false);
        toolbarScroll.addView(toolbar, lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        panel.addView(toolbarScroll, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        FrameLayout content = new FrameLayout(this);

        entriesScroll = new ScrollView(this);
        entriesScroll.setFillViewport(true);
        entriesScroll.setClipToPadding(false);
        entriesBox = Ui.col(this);
        entriesBox.setPadding(0, dp(2), 0, dp(8));
        entriesScroll.addView(entriesBox, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        resultsScroll = new ScrollView(this);
        resultsScroll.setFillViewport(true);
        resultsScroll.setClipToPadding(false);
        resultsBox = Ui.col(this);
        resultsBox.setPadding(0, dp(2), 0, dp(8));
        resultsScroll.addView(resultsBox, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        resultsScroll.setVisibility(View.GONE);

        content.addView(entriesScroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        content.addView(resultsScroll, new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        panel.addView(content, lp(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));
        return panel;
    }

    private LinearLayout.LayoutParams chipLp() {
        LinearLayout.LayoutParams p = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        p.setMarginEnd(dp(4));
        return p;
    }

    private TextView chip(String label, int icon) {
        return Ui.chip(this, label, icon);
    }

    private LinearLayout buildBottomBar() {
        LinearLayout bar = Ui.row(this);
        bar.setBackgroundColor(0xFF181818);
        bar.setMinimumHeight(dp(58));
        bar.addView(navItem("تخصيص", R.drawable.ic_palette, this::customize), lp(0, dp(58), 1f));
        bar.addView(navItem("جديد", R.drawable.ic_new, this::newWheel), lp(0, dp(58), 1f));
        bar.addView(navItem("فتح", R.drawable.ic_folder, this::openSaved), lp(0, dp(58), 1f));
        bar.addView(navItem("حفظ", R.drawable.ic_save, this::saveWheel), lp(0, dp(58), 1f));
        bar.addView(navItem("القوالب", R.drawable.ic_grid, this::gallery), lp(0, dp(58), 1f));
        return bar;
    }

    private View navItem(String label, int icon, Runnable action) {
        LinearLayout v = Ui.col(this);
        v.setGravity(Gravity.CENTER);
        v.setPadding(0, dp(6), 0, dp(6));
        ImageView iv = Ui.icon(this, icon, 0xFFD5D8EC, 21);
        v.addView(iv, lp(dp(22), dp(22)));
        TextView t = Ui.text(this, label, 10, 0xFFB9BDD4, false);
        LinearLayout.LayoutParams tlp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = dp(3);
        v.addView(t, tlp);
        Ui.ripple(v, Ui.round(this, 0x00000000, 0));
        v.setOnClickListener(x -> action.run());
        return v;
    }

    private void updateHeaderTitle() {
        if (titleSub != null) titleSub.setText(openedSavedName != null ? openedSavedName : wheel.title);
    }

    private String wheelSnapshot() {
        try {
            JSONObject o = wheel.toJson(false);
            o.remove("results");
            return o.toString();
        } catch (Exception e) {
            return "";
        }
    }

    private void bindWheel(boolean reset) {
        if (reset) wheelView.setWheel(wheel);
        else wheelView.invalidate();
        updateHeaderTitle();
        applySound();
        applyBg();
        refreshEntries();
        refreshResults();
    }

    private void applySound() {
        sound.enabled = wheel.sound;
        sound.volume = wheel.volume;
        soundIcon.setImageResource(wheel.sound ? R.drawable.ic_volume_on : R.drawable.ic_volume_off);
    }

    private void applyBg() {
        wheelArea.setBackgroundColor(wheel.bgColor);
        if (wheel.bgImage != null) {
            Bitmap b = Store.loadBitmap(wheel.bgImage);
            if (b != null) {
                bgImageView.setImageBitmap(b);
                bgImageView.setVisibility(View.VISIBLE);
                scrim.setVisibility(View.VISIBLE);
                return;
            }
        }
        bgImageView.setImageDrawable(null);
        bgImageView.setVisibility(View.GONE);
        scrim.setVisibility(View.GONE);
    }

    private void refreshEntries() {
        binding = true;
        entriesBox.removeAllViews();
        rowEdits.clear();
        badgeEntries.setText(String.valueOf(wheel.entries.size()));

        if (advanced) {
            TextView hint = Ui.text(this,
                    "الوزن يحدد حجم القطاع • اضغط على الصورة لإضافتها، ومطولاً لإزالتها",
                    10.5f, Ui.DIM, false);
            hint.setPadding(dp(14), dp(6), dp(14), dp(6));
            entriesBox.addView(hint, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        for (int i = 0; i < wheel.entries.size(); i++) {
            entriesBox.addView(buildRow(i), lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            entriesBox.addView(Ui.divider(this));
        }
        entriesBox.addView(buildAddRow(), lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        binding = false;
        wheelView.invalidate();
    }

    private View buildRow(final int index) {
        final Entry entry = wheel.entries.get(index);
        LinearLayout row = Ui.row(this);
        row.setMinimumHeight(dp(48));
        row.setPadding(dp(4), 0, dp(4), 0);

        ImageView handle = Ui.icon(this, R.drawable.ic_more, Ui.FAINT, 16);
        handle.setPadding(dp(7), dp(7), dp(7), dp(7));
        Ui.borderless(handle);
        handle.setOnClickListener(v -> rowMenu(handle, index));
        row.addView(handle, lp(dp(30), dp(30)));

        if (advanced) {
            View swatch = new View(this);
            swatch.setBackground(Ui.circle(this, wheel.colorFor(index), 0x66FFFFFF));
            swatch.setOnClickListener(v -> ColorPickerDialog.show(this, wheel.colorFor(index), c -> {
                entry.color = c;
                swatch.setBackground(Ui.circle(this, c, 0x66FFFFFF));
                wheelView.invalidate();
                store.saveCurrent(wheel);
            }));
            LinearLayout.LayoutParams slp = lp(dp(24), dp(24));
            slp.setMarginEnd(dp(6));
            row.addView(swatch, slp);
        }

        EditText name = new EditText(this);
        name.setText(entry.text == null ? "" : entry.text);
        name.setHint("اسم");
        name.setHintTextColor(Ui.FAINT);
        name.setTextColor(Ui.TEXT);
        name.setTextSize(14);
        name.setSingleLine(true);
        name.setBackground(null);
        name.setPadding(0, 0, 0, 0);
        name.setImeOptions(EditorInfo.IME_ACTION_DONE);
        name.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES);
        name.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int st, int c, int af) { }

            public void onTextChanged(CharSequence s, int st, int b, int c) {
                if (binding) return;
                String str = s.toString();
                if (str.indexOf('\n') >= 0) {
                    handleMultiline(index, str);
                    return;
                }
                wheel.entries.get(index).text = str;
                wheelView.invalidate();
                store.saveCurrent(wheel);
            }

            public void afterTextChanged(Editable s) { }
        });
        LinearLayout.LayoutParams nlp = lp(0, dp(44), 1f);
        nlp.setMarginStart(dp(2));
        row.addView(name, nlp);
        rowEdits.add(name);

        if (advanced) {
            TextView wt = Ui.text(this, String.valueOf(Math.max(1, entry.weight)), 12, Ui.TEXT, true);
            wt.setGravity(Gravity.CENTER);
            wt.setBackground(Ui.round(this, Ui.SURFACE2, 8));
            wt.setOnClickListener(v -> showWeightDialog(entry));
            LinearLayout.LayoutParams wlp = lp(dp(42), dp(34));
            wlp.setMarginEnd(dp(4));
            row.addView(wt, wlp);

            ImageView img = Ui.icon(this, R.drawable.ic_image,
                    entry.image != null ? Ui.ACCENT_LIGHT : Ui.FAINT, 16);
            img.setPadding(dp(6), dp(6), dp(6), dp(6));
            Ui.borderless(img);
            img.setOnClickListener(v -> {
                pendingEntryIndex = index;
                pickImage(REQ_ENTRY_IMG);
            });
            img.setOnLongClickListener(v -> {
                entry.image = null;
                Store.clearCache();
                refreshEntries();
                wheelView.invalidate();
                store.saveCurrent(wheel);
                Ui.toast(this, "تمت إزالة الصورة");
                return true;
            });
            row.addView(img, lp(dp(28), dp(28)));
        }

        ImageView del = Ui.icon(this, R.drawable.ic_close, Ui.FAINT, 15);
        del.setPadding(dp(7), dp(7), dp(7), dp(7));
        Ui.borderless(del);
        del.setOnClickListener(v -> {
            if (index < wheel.entries.size()) {
                wheel.entries.remove(index);
                refreshEntries();
                store.saveCurrent(wheel);
            }
        });
        row.addView(del, lp(dp(30), dp(30)));
        return row;
    }

    private View buildAddRow() {
        TextView add = Ui.text(this, "إضافة إدخال", 13, Ui.ACCENT_LIGHT, true);
        Drawable d = getDrawable(R.drawable.ic_plus).mutate();
        d.setTint(Ui.ACCENT_LIGHT);
        add.setCompoundDrawablesRelativeWithIntrinsicBounds(d, null, null, null);
        add.setCompoundDrawablePadding(dp(6));
        add.setGravity(Gravity.CENTER_VERTICAL);
        add.setPadding(dp(14), dp(12), dp(14), dp(12));
        Ui.ripple(add, Ui.round(this, 0x00000000, 8));
        add.setOnClickListener(v -> addEntry());
        return add;
    }

    private void handleMultiline(int index, String raw) {
        if (binding) return;
        binding = true;
        String[] parts = raw.split("\n", -1);
        if (index < wheel.entries.size()) wheel.entries.get(index).text = parts[0].trim();
        int at = index + 1;
        for (int k = 1; k < parts.length; k++) {
            String p = parts[k].trim();
            if (!p.isEmpty()) wheel.entries.add(at++, new Entry(p));
        }
        binding = false;
        refreshEntries();
        focusRow(at - 1);
    }

    private void addEntry() {
        wheel.entries.add(new Entry(""));
        refreshEntries();
        focusRow(wheel.entries.size() - 1);
    }

    private void focusRow(int index) {
        if (index < 0 || index >= rowEdits.size()) return;
        final EditText et = rowEdits.get(index);
        et.post(() -> {
            et.requestFocus();
            et.setSelection(et.getText().length());
            InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
            if (imm != null) imm.showSoftInput(et, InputMethodManager.SHOW_IMPLICIT);
            entriesScroll.smoothScrollTo(0, et.getTop());
        });
    }

    private void rowMenu(View anchor, final int index) {
        PopupMenu m = new PopupMenu(this, anchor);
        m.getMenu().add(0, 1, 0, "تحريك لأعلى");
        m.getMenu().add(0, 2, 1, "تحريك لأسفل");
        m.getMenu().add(0, 3, 2, "حذف");
        m.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == 1 && index > 0) {
                Collections.swap(wheel.entries, index, index - 1);
                refreshEntries();
            } else if (id == 2 && index < wheel.entries.size() - 1) {
                Collections.swap(wheel.entries, index, index + 1);
                refreshEntries();
            } else if (id == 3) {
                wheel.entries.remove(index);
                refreshEntries();
                store.saveCurrent(wheel);
            }
            wheelView.invalidate();
            return true;
        });
        m.show();
    }

    private void shuffleEntries() {
        Collections.shuffle(wheel.entries);
        refreshEntries();
        wheelView.invalidate();
    }

    private void sortEntries() {
        Collections.sort(wheel.entries, (a, b) -> (a.text == null ? "" : a.text).compareToIgnoreCase(b.text == null ? "" : b.text));
        refreshEntries();
        wheelView.invalidate();
    }

    private void toggleAdvanced() {
        advanced = !advanced;
        refreshEntries();
    }

    private void refreshResults() {
        if (resultsBox == null) return;
        resultsBox.removeAllViews();
        int total = 0;
        for (int v : wheel.results.values()) total += v;

        LinearLayout head = Ui.row(this);
        head.setPadding(dp(14), dp(10), dp(10), dp(6));
        TextView title = Ui.text(this, "النتائج", 13, Ui.ACCENT_LIGHT, true);
        head.addView(title, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        head.addView(Ui.text(this, "المجموع: " + total, 12, Ui.DIM, false));
        if (total > 0) {
            TextView clear = Ui.text(this, "مسح", 12, 0xFFE57373, true);
            clear.setPadding(dp(10), dp(4), dp(10), dp(4));
            clear.setOnClickListener(v -> {
                wheel.results.clear();
                refreshResults();
                Ui.toast(this, "تم مسح النتائج");
            });
            LinearLayout.LayoutParams clp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.setMarginStart(dp(10));
            head.addView(clear, clp);
        }
        resultsBox.addView(head, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        if (total == 0) {
            TextView empty = Ui.text(this, "لا توجد نتائج بعد — دوّر العجلة!", 13, Ui.DIM, false);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, dp(28), 0, dp(28));
            resultsBox.addView(empty, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        } else {
            List<Map.Entry<String, Integer>> list = new ArrayList<>(wheel.results.entrySet());
            list.sort((a, b) -> Integer.compare(b.getValue(), a.getValue()));
            for (Map.Entry<String, Integer> en : list) {
                resultsBox.addView(buildResultRow(en.getKey(), en.getValue(), total),
                        lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            }
        }
        badgeResults.setText(String.valueOf(total));
    }

    private View buildResultRow(String name, int count, int total) {
        LinearLayout item = Ui.col(this);
        item.setPadding(dp(14), dp(8), dp(14), dp(6));
        LinearLayout top = Ui.row(this);
        top.addView(Ui.text(this, name, 14, Ui.TEXT, false),
                lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        int pct = total == 0 ? 0 : Math.round(count * 100f / total);
        top.addView(Ui.text(this, count + "  •  " + pct + "%", 12, Ui.ACCENT_LIGHT, true));
        item.addView(top, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        pb.setMax(total);
        pb.setProgress(count);
        pb.setProgressTintList(android.content.res.ColorStateList.valueOf(Ui.ACCENT_LIGHT));
        pb.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(0xFF2E2E2E));
        LinearLayout.LayoutParams plp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(8));
        plp.topMargin = dp(4);
        item.addView(pb, plp);
        return item;
    }

    private void setTab(boolean results) {
        resultsTab = results;
        tabEntries.setActive(!results);
        tabResults.setActive(results);
        entriesScroll.setVisibility(results ? View.GONE : View.VISIBLE);
        resultsScroll.setVisibility(results ? View.VISIBLE : View.GONE);
        toolbarScroll.setVisibility(results ? View.GONE : View.VISIBLE);
        if (results) refreshResults();
    }

    private void spin() {
        hideKeyboard();
        if (wheel.entries.isEmpty()) {
            Ui.toast(this, "أضف إدخالاً واحداً على الأقل");
            return;
        }
        wheelView.spin();
    }

    private void handleSpinEnd(Entry entry) {
        String name = entry.text == null || entry.text.trim().isEmpty() ? "بدون اسم" : entry.text;
        wheel.recordResult(name);
        store.addWinner(name, wheel.title);
        refreshResults();
        store.saveCurrent(wheel);
        if (wheel.sound) sound.win();
        new WinnerDialog(this, name, paletteArray(), wheel.confetti, () -> {
            int i = wheel.entries.indexOf(entry);
            if (i >= 0) {
                wheel.entries.remove(i);
                refreshEntries();
                wheelView.invalidate();
                store.saveCurrent(wheel);
            }
        }).show();
    }

    private int[] paletteArray() {
        int[] a = new int[wheel.palette.size()];
        for (int i = 0; i < a.length; i++) a[i] = wheel.palette.get(i);
        return a;
    }

    private void toggleSound() {
        wheel.sound = !wheel.sound;
        applySound();
        store.saveCurrent(wheel);
    }

    private void toggleFullscreen() {
        fullscreen = !fullscreen;
        if (fullscreen) {
            header.setVisibility(View.GONE);
            panel.setVisibility(View.GONE);
            bottomBar.setVisibility(View.GONE);
            hintView.setVisibility(View.GONE);
            wheelArea.setGravity(Gravity.CENTER);
            ViewGroup.LayoutParams wlp = wheelArea.getLayoutParams();
            wlp.height = ViewGroup.LayoutParams.MATCH_PARENT;
            wheelArea.setLayoutParams(wlp);
            wheelSquare.setMaxHeight(getResources().getDisplayMetrics().heightPixels);
            Ui.toast(this, "ملء الشاشة — اضغط زر الرجوع للخروج");
        } else {
            header.setVisibility(View.VISIBLE);
            panel.setVisibility(View.VISIBLE);
            bottomBar.setVisibility(View.VISIBLE);
            hintView.setVisibility(View.VISIBLE);
            wheelArea.setGravity(Gravity.NO_GRAVITY);
            ViewGroup.LayoutParams wlp = wheelArea.getLayoutParams();
            wlp.height = ViewGroup.LayoutParams.WRAP_CONTENT;
            wheelArea.setLayoutParams(wlp);
            wheelSquare.setMaxHeight((int) (getResources().getDisplayMetrics().heightPixels * 0.54f));
        }
        if (Build.VERSION.SDK_INT >= 30) {
            WindowInsetsController c = getWindow().getInsetsController();
            if (c != null) {
                if (fullscreen) {
                    c.hide(WindowInsets.Type.systemBars());
                    c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                } else {
                    c.show(WindowInsets.Type.systemBars());
                }
            }
        } else {
            View decor = getWindow().getDecorView();
            if (fullscreen) {
                decor.setSystemUiVisibility(View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY);
            } else {
                decor.setSystemUiVisibility(0);
            }
        }
        fullscreenIcon.setImageResource(fullscreen ? R.drawable.ic_fullscreen_exit : R.drawable.ic_fullscreen);
    }

    @Override
    public void onBackPressed() {
        if (fullscreen) {
            toggleFullscreen();
            return;
        }
        super.onBackPressed();
    }

    private void customize() {
        customizeSheet = new CustomizeSheet(this, wheel, new CustomizeSheet.Listener() {
            public void onChanged() {
                applySound();
                applyBg();
                updateHeaderTitle();
                wheelView.invalidate();
                store.saveCurrent(wheel);
            }

            public void pickImage(int request) {
                MainActivity.this.pickImage(request);
            }
        });
        customizeSheet.show();
    }

    private void gallery() {
        new GallerySheet(this, new GallerySheet.OnPick() {
            public void onPick(Templates.Template t) {
                applyTemplate(t);
            }

            public void onPickStyle(String name, Wheel w) {
                applyWheelStyle(name, w);
            }
        }).show();
    }

    private void applyWheelStyle(String name, Wheel w) {
        if (w == null) {
            Ui.toast(this, "تعذّر تطبيق الستايل");
            return;
        }
        wheel = w;
        wheel.results.clear();
        openedSavedName = null;
        openedSavedJson = null;
        bindWheel(true);
        store.saveCurrent(wheel);
        Ui.toast(this, "تم تطبيق: " + name);
    }

    private void applyTemplate(Templates.Template t) {
        wheel.entries.clear();
        for (String s : t.entries) wheel.entries.add(new Entry(s));
        wheel.palette.clear();
        for (int c : t.palette) wheel.palette.add(c);
        wheel.results.clear();
        wheel.title = t.name;
        openedSavedName = null;
        openedSavedJson = null;
        bindWheel(true);
        store.saveCurrent(wheel);
        Ui.toast(this, "تم تطبيق القالب: " + t.name);
    }

    private void openSaved() {
        new OpenSheet(this, store, new OpenSheet.Listener() {
            public void onOpen(Store.Saved s) {
                Wheel w = store.open(s);
                if (w == null) {
                    Ui.toast(MainActivity.this, "تعذّر فتح العجلة");
                    return;
                }
                wheel = w;
                openedSavedName = s.name;
                openedSavedJson = wheelSnapshot();
                bindWheel(true);
                store.saveCurrent(wheel);
                Ui.toast(MainActivity.this, "تم فتح: " + s.name);
            }

            public void onImport() {
                importFile();
            }
        }).show();
    }

    private void saveWheel() {
        if (openedSavedName != null && openedSavedJson != null) {
            if (wheelSnapshot().equals(openedSavedJson)) {
                Ui.toast(this, "لا توجد تعديلات جديدة على «" + openedSavedName + "»");
                return;
            }
            new AlertDialog.Builder(this)
                    .setTitle("تعديلات جديدة")
                    .setMessage("العجلة «" + openedSavedName + "» محفوظة مسبقاً وهناك تعديلات جديدة. هل تريد الحفظ فوق النسخة القديمة أم حفظ نسخة جديدة؟")
                    .setPositiveButton("فوق القديمة", (d, w) -> {
                        store.saveNamed(openedSavedName, wheel);
                        openedSavedJson = wheelSnapshot();
                        Ui.toast(this, "تم تحديث «" + openedSavedName + "»");
                    })
                    .setNeutralButton("نسخة جديدة", (d, w) -> saveAsNewDialog(openedSavedName))
                    .setNegativeButton("إلغاء", null)
                    .show();
            return;
        }
        saveAsNewDialog(null);
    }

    private void saveAsNewDialog(final String existingName) {
        String def = existingName == null ? wheel.title : existingName + " - نسخة";
        EditText input = dialogInput("اسم العجلة", def, false);
        input.setSelectAllOnFocus(true);
        LinearLayout box = Ui.col(this);
        box.setPadding(dp(20), dp(8), dp(20), 0);
        box.addView(input, lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(48)));

        new AlertDialog.Builder(this)
                .setTitle("حفظ العجلة")
                .setView(box)
                .setPositiveButton("حفظ", (d, w) -> {
                    String name = input.getText().toString().trim();
                    if (name.isEmpty()) name = def;
                    if (existingName != null && name.equals(existingName)) name = name + " - نسخة";
                    store.saveNamed(name, wheel);
                    openedSavedName = name;
                    openedSavedJson = wheelSnapshot();
                    updateHeaderTitle();
                    Ui.toast(this, "تم الحفظ باسم: " + name);
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private void newWheel() {
        new AlertDialog.Builder(this)
                .setTitle("عجلة جديدة")
                .setMessage("سيتم إنشاء عجلة فارغة جديدة ومسح الإدخالات والنتائج الحالية. هل تريد المتابعة؟")
                .setPositiveButton("إنشاء", (d, w) -> {
                    wheel = new Wheel();
                    wheel.entries.clear();
                    wheel.results.clear();
                    wheel.title = "عجلة جديدة";
                    openedSavedName = null;
                    openedSavedJson = null;
                    bindWheel(true);
                    store.saveCurrent(wheel);
                    Ui.toast(this, "تم إنشاء عجلة فارغة — أضف أسماءك");
                })
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private void showMoreMenu(View anchor) {
        PopupMenu m = new PopupMenu(this, anchor);
        m.getMenu().add(0, 1, 0, "لصق قائمة");
        m.getMenu().add(0, 2, 1, "نسخ القائمة");
        m.getMenu().add(0, 3, 2, "استيراد من ملف");
        m.getMenu().add(0, 4, 3, "تصدير إلى ملف");
        m.getMenu().add(0, 7, 4, "سجل الفائزين");
        m.getMenu().add(0, 5, 5, "مسح النتائج");
        m.getMenu().add(0, 6, 6, "حول التطبيق");
        m.setOnMenuItemClickListener(item -> {
            switch (item.getItemId()) {
                case 1: pasteList(); return true;
                case 2: copyList(); return true;
                case 3: importFile(); return true;
                case 4: exportFile(); return true;
                case 7: showWinnerLog(); return true;
                case 5:
                    wheel.results.clear();
                    refreshResults();
                    Ui.toast(this, "تم مسح النتائج");
                    return true;
                case 6: about(); return true;
            }
            return false;
        });
        m.show();
    }

    private void showWinnerLog() {
        List<Store.Winner> list = store.winners();
        LinearLayout box = Ui.col(this);
        box.setPadding(dp(20), dp(8), dp(20), 0);

        if (list.isEmpty()) {
            TextView empty = Ui.text(this, "لا يوجد فائزون بعد. أدر العجلة ليظهر أول فائز هنا.", 13, Ui.DIM, false);
            empty.setGravity(Gravity.CENTER);
            empty.setPadding(0, dp(20), 0, dp(20));
            box.addView(empty, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        } else {
            ScrollView sv = new ScrollView(this);
            LinearLayout rows = Ui.col(this);
            java.text.SimpleDateFormat fmt = new java.text.SimpleDateFormat("d MMM yyyy • h:mm a", new Locale("ar"));
            for (Store.Winner w : list) {
                LinearLayout row = Ui.row(this);
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(2), dp(8), dp(2), dp(8));

                TextView name = Ui.text(this, w.name, 14, Ui.TEXT, true);
                name.setSingleLine(true);
                name.setEllipsize(TextUtils.TruncateAt.END);
                row.addView(name, lp(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

                TextView meta = Ui.text(this, (w.wheel == null || w.wheel.isEmpty() ? "عجلة" : w.wheel)
                        + "  •  " + fmt.format(new java.util.Date(w.time)), 10.5f, Ui.DIM, false);
                row.addView(meta, lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT));

                rows.addView(row, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
                rows.addView(Ui.divider(this));
            }
            sv.addView(rows, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            box.addView(sv, lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(340)));
        }

        AlertDialog.Builder b = new AlertDialog.Builder(this)
                .setTitle("سجل الفائزين")
                .setView(box)
                .setPositiveButton("إغلاق", null);
        if (!list.isEmpty()) {
            b.setNeutralButton("مسح السجل", (d, w) -> {
                store.clearWinners();
                Ui.toast(this, "تم مسح سجل الفائزين");
            });
        }
        b.show();
    }

    private void pasteList() {
        EditText input = dialogInput("اسم في كل سطر", "", true);
        input.setMinLines(6);
        input.setGravity(Gravity.TOP | Gravity.START);
        LinearLayout box = Ui.col(this);
        box.setPadding(dp(20), dp(8), dp(20), 0);
        box.addView(input, lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(180)));

        new AlertDialog.Builder(this)
                .setTitle("لصق قائمة")
                .setMessage("اكتب أو الصق الأسماء، كل اسم في سطر. اختر «استبدال» لمسح القائمة الحالية، أو «دمج» لإضافتها إليها.")
                .setView(box)
                .setPositiveButton("استبدال", (d, w) -> applyPastedList(parseLines(input.getText().toString()), true))
                .setNeutralButton("دمج", (d, w) -> applyPastedList(parseLines(input.getText().toString()), false))
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private ArrayList<Entry> parseLines(String text) {
        ArrayList<Entry> list = new ArrayList<>();
        for (String line : text.split("\\r?\\n")) {
            String s = line.trim();
            if (!s.isEmpty()) list.add(new Entry(s));
        }
        return list;
    }

    private void applyPastedList(ArrayList<Entry> list, boolean replace) {
        if (list.isEmpty()) {
            Ui.toast(this, "القائمة فارغة");
            return;
        }
        if (replace) {
            wheel.entries.clear();
            wheel.results.clear();
            wheel.entries.addAll(list);
        } else {
            wheel.entries.addAll(list);
        }
        refreshEntries();
        refreshResults();
        wheelView.invalidate();
        store.saveCurrent(wheel);
        Ui.toast(this, replace
                ? "تم استبدال القائمة بـ " + list.size() + " إدخالاً"
                : "تمت إضافة " + list.size() + " إدخالاً");
    }

    private void pasteClipboard() {
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm == null || !cm.hasPrimaryClip()) {
            Ui.toast(this, "الحافظة فارغة");
            return;
        }
        ClipData clip = cm.getPrimaryClip();
        if (clip == null || clip.getItemCount() == 0) {
            Ui.toast(this, "الحافظة فارغة");
            return;
        }
        CharSequence cs = clip.getItemAt(0).coerceToText(this);
        String text = cs == null ? "" : cs.toString();
        final ArrayList<Entry> list = parseLines(text);
        if (list.isEmpty()) {
            Ui.toast(this, "لا يوجد نص في الحافظة");
            return;
        }
        if (wheel.entries.isEmpty()) {
            applyPastedList(list, true);
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle("لصق " + list.size() + " إدخالاً")
                .setMessage("هل تريد استبدال القائمة الحالية بالقائمة الملصقة، أم دمجها معها؟")
                .setPositiveButton("استبدال", (d, w) -> applyPastedList(list, true))
                .setNeutralButton("دمج", (d, w) -> applyPastedList(list, false))
                .setNegativeButton("إلغاء", null)
                .show();
    }

    private void copyList() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < wheel.entries.size(); i++) {
            if (i > 0) sb.append('\n');
            sb.append(wheel.entries.get(i).text == null ? "" : wheel.entries.get(i).text);
        }
        ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null) {
            cm.setPrimaryClip(ClipData.newPlainText("قائمة العجلة", sb.toString()));
            Ui.toast(this, "تم نسخ القائمة");
        }
    }

    private void about() {
        new AlertDialog.Builder(this)
                .setTitle("دوّار")
                .setMessage("عجلة أسماء عربية تعمل بدون إنترنت.\n\nكل شيء محفوظ على جهازك فقط: لا حساب، ولا سحابة، ولا إعلانات.\n\nالإصدار 1.0")
                .setPositiveButton("حسناً", null)
                .show();
    }

    private void showWeightDialog(final Entry entry) {
        LinearLayout box = Ui.col(this);
        box.setPadding(dp(20), dp(8), dp(20), 0);

        TextView info = Ui.text(this,
                "الوزن يحدد حجم قطاع الاسم في العجلة وفرص ظهوره. 1 = عادي، وكلما زاد الرقم كبر القطاع.",
                12, Ui.DIM, false);
        box.addView(info, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        final EditText input = new EditText(this);
        input.setText(String.valueOf(Math.max(1, entry.weight)));
        input.setTextColor(Ui.TEXT);
        input.setTextSize(20);
        input.setGravity(Gravity.CENTER);
        input.setSingleLine(true);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setImeOptions(EditorInfo.IME_ACTION_DONE);
        input.setSelectAllOnFocus(true);
        input.setBackground(Ui.round(this, Ui.SURFACE2, 10));
        input.setPadding(dp(12), dp(10), dp(12), dp(10));
        LinearLayout.LayoutParams ilp = lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(52));
        ilp.topMargin = dp(12);
        box.addView(input, ilp);

        LinearLayout quick = Ui.row(this);
        quick.setGravity(Gravity.CENTER);
        for (final int q : new int[]{1, 2, 3, 5, 10}) {
            TextView b = Ui.text(this, String.valueOf(q), 14, Ui.TEXT, true);
            b.setGravity(Gravity.CENTER);
            b.setBackground(Ui.round(this, Ui.SURFACE2, 8));
            b.setOnClickListener(v -> {
                input.setText(String.valueOf(q));
                input.setSelection(input.getText().length());
            });
            LinearLayout.LayoutParams qlp = lp(0, dp(38), 1f);
            qlp.setMargins(dp(3), dp(10), dp(3), 0);
            quick.addView(b, qlp);
        }
        box.addView(quick, lp(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));

        String whose = entry.text == null || entry.text.trim().isEmpty() ? "بدون اسم" : entry.text;
        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("وزن: " + whose)
                .setView(box)
                .setPositiveButton("حفظ", null)
                .setNegativeButton("إلغاء", null)
                .create();

        dialog.setOnShowListener(d -> {
            android.view.Window win = dialog.getWindow();
            if (win != null) {
                win.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE
                        | WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_VISIBLE);
            }
            input.requestFocus();
            input.postDelayed(() -> {
                InputMethodManager imm = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                if (imm != null) imm.showSoftInput(input, InputMethodManager.SHOW_IMPLICIT);
                input.selectAll();
            }, 150);
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                int w = 1;
                try {
                    w = Integer.parseInt(input.getText().toString().trim());
                } catch (Exception ignored) { }
                w = Math.max(1, Math.min(999, w));
                entry.weight = w;
                hideKeyboard();
                dialog.dismiss();
                refreshEntries();
                wheelView.invalidate();
                store.saveCurrent(wheel);
                Ui.toast(this, "الوزن: " + w);
            });
        });

        dialog.show();
    }

    private EditText dialogInput(String hint, String value, boolean multiline) {
        EditText et = new EditText(this);
        et.setHint(hint);
        et.setText(value);
        et.setTextColor(Ui.TEXT);
        et.setHintTextColor(Ui.FAINT);
        et.setTextSize(14);
        et.setBackground(Ui.round(this, Ui.SURFACE2, 10));
        et.setPadding(dp(12), dp(10), dp(12), dp(10));
        if (multiline) {
            et.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
            et.setSingleLine(false);
        } else {
            et.setSingleLine(true);
        }
        return et;
    }

    private void showImageMenu(View anchor) {
        PopupMenu m = new PopupMenu(this, anchor);
        m.getMenu().add(0, 1, 0, "صورة خلفية");
        m.getMenu().add(0, 2, 1, "صورة في المنتصف");
        m.getMenu().add(0, 3, 2, "صورة كإدخال جديد");
        m.setOnMenuItemClickListener(item -> {
            switch (item.getItemId()) {
                case 1:
                    pickImage(REQ_BG);
                    return true;
                case 2:
                    pickImage(REQ_CENTER);
                    return true;
                case 3:
                    pendingEntryIndex = -1;
                    pickImage(REQ_ENTRY_IMG);
                    return true;
            }
            return false;
        });
        m.show();
    }

    private void pickImage(int request) {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("image/*");
        startActivityForResult(i, request);
    }

    private void importFile() {
        Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("*/*");
        startActivityForResult(i, REQ_IMPORT);
    }

    private void exportFile() {
        Intent i = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        i.addCategory(Intent.CATEGORY_OPENABLE);
        i.setType("application/json");
        i.putExtra(Intent.EXTRA_TITLE, "dawwar-" + (wheel.title == null ? "wheel" : wheel.title) + ".json");
        startActivityForResult(i, REQ_EXPORT);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) return;
        Uri uri = data.getData();

        if (requestCode == REQ_ENTRY_IMG) {
            String path = store.importImage(uri);
            if (path == null) {
                Ui.toast(this, "تعذّر فتح الصورة");
                return;
            }
            if (pendingEntryIndex >= 0 && pendingEntryIndex < wheel.entries.size()) {
                wheel.entries.get(pendingEntryIndex).image = path;
                refreshEntries();
            } else {
                Entry e = new Entry("");
                e.image = path;
                wheel.entries.add(e);
                refreshEntries();
                focusRow(wheel.entries.size() - 1);
            }
            pendingEntryIndex = -1;
            wheelView.invalidate();
            store.saveCurrent(wheel);
        } else if (requestCode == REQ_BG) {
            String path = store.importImage(uri);
            if (path != null) {
                wheel.bgImage = path;
                applyBg();
                if (customizeSheet != null) customizeSheet.refreshImages();
                store.saveCurrent(wheel);
            }
        } else if (requestCode == REQ_CENTER) {
            String path = store.importImage(uri);
            if (path != null) {
                wheel.centerImage = path;
                wheelView.invalidate();
                if (customizeSheet != null) customizeSheet.refreshImages();
                store.saveCurrent(wheel);
            }
        } else if (requestCode == REQ_EXPORT) {
            try {
                OutputStream os = getContentResolver().openOutputStream(uri);
                if (os != null) {
                    os.write(wheel.toJson(true).toString(2).getBytes("UTF-8"));
                    os.close();
                    Ui.toast(this, "تم تصدير الملف");
                }
            } catch (Exception e) {
                Ui.toast(this, "تعذّر التصدير");
            }
        } else if (requestCode == REQ_IMPORT) {
            try {
                InputStream is = getContentResolver().openInputStream(uri);
                ByteArrayOutputStream bos = new ByteArrayOutputStream();
                byte[] buf = new byte[8192];
                int n;
                while (is != null && (n = is.read(buf)) > 0) bos.write(buf, 0, n);
                if (is != null) is.close();
                String text = new String(bos.toByteArray(), "UTF-8");
                wheel = Wheel.fromJson(new JSONObject(text));
                openedSavedName = null;
                openedSavedJson = null;
                bindWheel(true);
                store.saveCurrent(wheel);
                Ui.toast(this, "تم استيراد العجلة");
            } catch (Exception e) {
                Ui.toast(this, "الملف غير صالح");
            }
        }
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        View f = getCurrentFocus();
        if (imm != null && f != null) {
            imm.hideSoftInputFromWindow(f.getWindowToken(), 0);
            f.clearFocus();
        }
    }

    @Override
    protected void onPause() {
        super.onPause();
        store.saveCurrent(wheel);
    }

    @Override
    protected void onDestroy() {
        sound.release();
        super.onDestroy();
    }

    private class TabView extends LinearLayout {
        final TextView label;
        final TextView badge;
        final View indicator;

        TabView(String name) {
            super(MainActivity.this);
            setOrientation(VERTICAL);
            setGravity(Gravity.CENTER);
            setPadding(dp(12), 0, dp(12), 0);

            LinearLayout r = Ui.row(MainActivity.this);
            label = Ui.text(MainActivity.this, name, 14, Ui.DIM, true);
            badge = Ui.text(MainActivity.this, "0", 11, Ui.TEXT, true);
            badge.setBackground(Ui.round(MainActivity.this, 0xFF3A3A3A, 10));
            badge.setPadding(dp(6), dp(1), dp(6), dp(1));
            r.addView(label);
            LinearLayout.LayoutParams blp = lp(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.setMarginStart(dp(6));
            r.addView(badge, blp);
            addView(r, lp(ViewGroup.LayoutParams.WRAP_CONTENT, 0, 1f));

            indicator = new View(MainActivity.this);
            addView(indicator, lp(ViewGroup.LayoutParams.MATCH_PARENT, dp(2)));
            setActive(false);
        }

        void setActive(boolean active) {
            label.setTextColor(active ? Ui.TEXT : Ui.DIM);
            indicator.setBackgroundColor(active ? Ui.ACCENT : 0x00000000);
        }

        void setBadge(int n) {
            badge.setText(String.valueOf(n));
        }
    }
}
