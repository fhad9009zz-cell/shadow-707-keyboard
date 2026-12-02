package com.shadow.keyboard;

import android.inputmethodservice.InputMethodService;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.*;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.content.ClipboardManager;
import android.content.ClipData;

public class ShadowKeyboardService extends InputMethodService {
    private LinearLayout mainLayout, actionRow;
    private int mode = 0; // 0: عربي, 1: إنجليزي, 2: أرقام

    @Override
    public View onCreateInputView() {
        mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setBackgroundColor(Color.parseColor("#0E051D"));
        mainLayout.setPadding(4, 4, 4, 8);

        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        actionRow = new LinearLayout(this);
        scroll.addView(actionRow);
        mainLayout.addView(scroll);

        setupToolbar();
        renderKeys();
        return mainLayout;
    }

    private Button makeBtn(String txt, int bg, int fg, float weight, View.OnClickListener clk) {
        Button b = new Button(this);
        b.setText(txt);
        b.setTextColor(fg);
        b.setTextSize(14);
        GradientDrawable d = new GradientDrawable();
        d.setColor(bg);
        d.setCornerRadius(10);
        d.setStroke(1, Color.parseColor("#481878"));
        b.setBackground(d);
        int h = (int)(48 * getResources().getDisplayMetrics().density);
        LinearLayout.LayoutParams p = (weight > 0) ?
            new LinearLayout.LayoutParams(0, h, weight) :
            new LinearLayout.LayoutParams(-2, h);
        p.setMargins(2, 2, 2, 2);
        b.setLayoutParams(p);
        b.setOnClickListener(clk);
        return b;
    }

    private void commit(String s) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.commitText(s, 1);
    }

    private void setupToolbar() {
        actionRow.removeAllViews();
        actionRow.addView(makeBtn("📋 حافظة", Color.parseColor("#240046"), Color.WHITE, 0, v -> pasteClipboard()));
        actionRow.addView(makeBtn("🐺 رسم ضخم", Color.parseColor("#3C096C"), Color.parseColor("#FFD700"), 0, v -> showArts()));
        actionRow.addView(makeBtn("⚔️ 707", Color.parseColor("#240046"), Color.parseColor("#E0AAFF"), 0, v -> commit("⚔️ ☬ 707 ☬ ⚔️ ")));
        actionRow.addView(makeBtn("🎮 تكتيك", Color.parseColor("#3C096C"), Color.WHITE, 0, v -> showMLBB()));
        actionRow.addView(makeBtn("🛠️ شبكات", Color.parseColor("#240046"), Color.parseColor("#9D4EDD"), 0, v -> showDev()));
    }

    private void pasteClipboard() {
        ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        if (cm != null && cm.hasPrimaryClip()) {
            ClipData.Item item = cm.getPrimaryClip().getItemAt(0);
            if (item != null && item.getText() != null) commit(item.getText().toString());
        }
    }

    private void showArts() {
        actionRow.removeAllViews();
        actionRow.addView(makeBtn("🔙 رجوع", Color.DKGRAY, Color.WHITE, 0, v -> setupToolbar()));
        actionRow.addView(makeBtn("🐺 ذئب عملاق", Color.parseColor("#3C096C"), Color.WHITE, 0, v -> commit(ArtVault.WOLF_DOG)));
        actionRow.addView(makeBtn("⚔️ درع 707", Color.parseColor("#5A189A"), Color.WHITE, 0, v -> commit(ArtVault.GHAMDI_707)));
        actionRow.addView(makeBtn("⚡ سيف شادو", Color.parseColor("#240046"), Color.WHITE, 0, v -> commit(ArtVault.SHADOW_SWORD)));
    }

    private void showMLBB() {
        actionRow.removeAllViews();
        actionRow.addView(makeBtn("🔙 رجوع", Color.DKGRAY, Color.WHITE, 0, v -> setupToolbar()));
        actionRow.addView(makeBtn("🛡️ غطي علي!", Color.parseColor("#240046"), Color.WHITE, 0, v -> commit("🛡️ غطي علي بلحق التانك! ")));
        actionRow.addView(makeBtn("⚔️ اللورد!", Color.parseColor("#3C096C"), Color.WHITE, 0, v -> commit("⚔️ ركزوا ع اللورد بسرعة! ")));
        actionRow.addView(makeBtn("💨 انسحبوا!", Color.parseColor("#5A189A"), Color.WHITE, 0, v -> commit("💨 انسحبوا لا تدرعمون! ")));
        actionRow.addView(makeBtn("🎯 ركز ع الميج", Color.parseColor("#240046"), Color.WHITE, 0, v -> commit("🎯 ركزوا على الميج والرامي! ")));
    }

    private void showDev() {
        actionRow.removeAllViews();
        actionRow.addView(makeBtn("🔙 رجوع", Color.DKGRAY, Color.WHITE, 0, v -> setupToolbar()));
        actionRow.addView(makeBtn("{ }", Color.parseColor("#240046"), Color.WHITE, 0, v -> commit("{}")));
        actionRow.addView(makeBtn("[ ]", Color.parseColor("#240046"), Color.WHITE, 0, v -> commit("[]")));
        actionRow.addView(makeBtn("&&", Color.parseColor("#3C096C"), Color.WHITE, 0, v -> commit(" && ")));
        actionRow.addView(makeBtn("|", Color.parseColor("#3C096C"), Color.WHITE, 0, v -> commit(" | ")));
        actionRow.addView(makeBtn("192.168.1.1", Color.parseColor("#5A189A"), Color.WHITE, 0, v -> commit("192.168.1.1")));
        actionRow.addView(makeBtn("sudo", Color.parseColor("#240046"), Color.WHITE, 0, v -> commit("sudo ")));
    }

    private void renderKeys() {
        while (mainLayout.getChildCount() > 1) mainLayout.removeViewAt(1);
        String[][] layouts = {
            {"ضصثقفغعهخحجد", "شسيبلاتنمكط", "ذءؤرلىةوزظ"},
            {"qwertyuiop", "asdfghjkl", "zxcvbnm"},
            {"1234567890", "@#$%&-+()/", "*\"':;!?"}
        };
        int keyBg = Color.parseColor("#1C0F33");
        for (String rStr : layouts[mode]) {
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER);
            for (char c : rStr.toCharArray()) {
                String s = String.valueOf(c);
                row.addView(makeBtn(s, keyBg, Color.WHITE, 1f, v -> commit(s)));
            }
            if (rStr.equals(layouts[mode][2])) {
                row.addView(makeBtn("⌫", Color.parseColor("#4A1270"), Color.WHITE, 1.2f, v -> {
                    InputConnection ic = getCurrentInputConnection();
                    if (ic != null) ic.deleteSurroundingText(1, 0);
                }));
            }
            mainLayout.addView(row);
        }

        LinearLayout bRow = new LinearLayout(this);
        bRow.setGravity(Gravity.CENTER);
        bRow.addView(makeBtn((mode == 2 ? "ABC" : "123"), Color.parseColor("#2E1052"), Color.WHITE, 1.5f, v -> {
            mode = (mode == 2) ? 0 : 2; renderKeys();
        }));
        bRow.addView(makeBtn("🌐", Color.parseColor("#2E1052"), Color.WHITE, 1.2f, v -> {
            mode = (mode == 0) ? 1 : 0; renderKeys();
        }));
        bRow.addView(makeBtn("مسافة", Color.parseColor("#150A26"), Color.parseColor("#E0AAFF"), 4.5f, v -> commit(" ")));
        bRow.addView(makeBtn(".", keyBg, Color.WHITE, 1f, v -> commit(".")));
        bRow.addView(makeBtn("↵", Color.parseColor("#7B2CBF"), Color.WHITE, 1.5f, v -> commit("\n")));
        mainLayout.addView(bRow);
    }
}
