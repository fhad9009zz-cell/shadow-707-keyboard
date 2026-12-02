package com.shadow.keyboard;

import android.inputmethodservice.InputMethodService;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.*;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;

public class ShadowKeyboardService extends InputMethodService {
    private LinearLayout mainLayout, actionRow;
    private boolean isArabic = true;

    @Override
    public View onCreateInputView() {
        mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setBackgroundColor(Color.parseColor("#0D0221"));
        mainLayout.setPadding(6, 6, 6, 12);

        HorizontalScrollView scroll = new HorizontalScrollView(this);
        scroll.setHorizontalScrollBarEnabled(false);
        actionRow = new LinearLayout(this);
        scroll.addView(actionRow);
        mainLayout.addView(scroll);

        setupAuraBar();
        renderKeyboard();
        return mainLayout;
    }

    private Button makeBtn(String txt, int bg, int fg, View.OnClickListener clk) {
        Button b = new Button(this);
        b.setText(txt);
        b.setTextColor(fg);
        b.setTextSize(13);
        GradientDrawable d = new GradientDrawable();
        d.setColor(bg);
        d.setCornerRadius(16);
        d.setStroke(2, Color.parseColor("#9D4EDD"));
        b.setBackground(d);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-2, 110);
        p.setMargins(4, 4, 4, 4);
        b.setLayoutParams(p);
        b.setOnClickListener(clk);
        return b;
    }

    private void commit(String s) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.commitText(s, 1);
    }

    private void setupAuraBar() {
        actionRow.removeAllViews();
        actionRow.addView(makeBtn("⚔️ 707", Color.parseColor("#3C096C"), Color.parseColor("#FFD700"), v -> commit("⚔️ ☬ 707 ☬ ⚔️ ")));
        actionRow.addView(makeBtn("⚛️ شادو", Color.parseColor("#240046"), Color.parseColor("#E0AAFF"), v -> commit("⚡「I AM ATOMIC」⚡ ")));
        actionRow.addView(makeBtn("🎮 تكتيك", Color.parseColor("#3C096C"), Color.WHITE, v -> showMLBB()));
        actionRow.addView(makeBtn("🛠️ شبكات", Color.parseColor("#240046"), Color.parseColor("#9D4EDD"), v -> showDev()));
        actionRow.addView(makeBtn("✧ أنمي", Color.parseColor("#3C096C"), Color.WHITE, v -> showAnime()));
        actionRow.addView(makeBtn("🌐 لغة", Color.parseColor("#5A189A"), Color.WHITE, v -> { isArabic = !isArabic; renderKeyboard(); }));
    }

    private void showMLBB() {
        actionRow.removeAllViews();
        actionRow.addView(makeBtn("🔙 رجوع", Color.DKGRAY, Color.WHITE, v -> setupAuraBar()));
        actionRow.addView(makeBtn("🛡️ غطي علي!", Color.parseColor("#240046"), Color.WHITE, v -> commit("🛡️ غطي علي بلحق التانك! ")));
        actionRow.addView(makeBtn("⚔️ اللورد!", Color.parseColor("#3C096C"), Color.WHITE, v -> commit("⚔️ ركزوا ع اللورد بسرعة! ")));
        actionRow.addView(makeBtn("💨 انسحبوا!", Color.parseColor("#5A189A"), Color.WHITE, v -> commit("💨 انسحبوا لا تدرعمون! ")));
        actionRow.addView(makeBtn("🎯 ركز ع الميج", Color.parseColor("#240046"), Color.WHITE, v -> commit("🎯 ركزوا على الميج والرامي! ")));
    }

    private void showDev() {
        actionRow.removeAllViews();
        actionRow.addView(makeBtn("🔙 رجوع", Color.DKGRAY, Color.WHITE, v -> setupAuraBar()));
        actionRow.addView(makeBtn("{ }", Color.parseColor("#240046"), Color.WHITE, v -> commit("{}")));
        actionRow.addView(makeBtn("[ ]", Color.parseColor("#240046"), Color.WHITE, v -> commit("[]")));
        actionRow.addView(makeBtn("&&", Color.parseColor("#3C096C"), Color.WHITE, v -> commit(" && ")));
        actionRow.addView(makeBtn("|", Color.parseColor("#3C096C"), Color.WHITE, v -> commit(" | ")));
        actionRow.addView(makeBtn("192.168.1.1", Color.parseColor("#5A189A"), Color.WHITE, v -> commit("192.168.1.1")));
        actionRow.addView(makeBtn("sudo", Color.parseColor("#240046"), Color.WHITE, v -> commit("sudo ")));
    }

    private void showAnime() {
        actionRow.removeAllViews();
        actionRow.addView(makeBtn("🔙 رجوع", Color.DKGRAY, Color.WHITE, v -> setupAuraBar()));
        actionRow.addView(makeBtn("(⌐■_■)", Color.parseColor("#3C096C"), Color.WHITE, v -> commit("(⌐■_■) 707 ")));
        actionRow.addView(makeBtn("(•̀ᴗ•́)و", Color.parseColor("#240046"), Color.WHITE, v -> commit("(•̀ᴗ•́)و ̑̑ ")));
        actionRow.addView(makeBtn("✧(>o<)✧", Color.parseColor("#5A189A"), Color.WHITE, v -> commit("✧(>o<)✧ ")));
        actionRow.addView(makeBtn("( ͡° ͜ʖ ͡°)", Color.parseColor("#3C096C"), Color.WHITE, v -> commit("( ͡° ͜ʖ ͡°) ")));
    }

    private void renderKeyboard() {
        while (mainLayout.getChildCount() > 1) mainLayout.removeViewAt(1);
        String[] rows = isArabic ?
            new String[]{"ضصثقفغعهخحج", "شسيبلاتنمكط", "ئءؤرلاىةوزظ"} :
            new String[]{"qwertyuiop", "asdfghjkl", "zxcvbnm"};

        for (String row : rows) {
            LinearLayout r = new LinearLayout(this);
            r.setGravity(Gravity.CENTER);
            for (char c : row.toCharArray()) {
                String ch = String.valueOf(c);
                r.addView(makeBtn(ch, Color.parseColor("#1B0A2A"), Color.WHITE, v -> commit(ch)));
            }
            mainLayout.addView(r);
        }

        LinearLayout bottom = new LinearLayout(this);
        bottom.setGravity(Gravity.CENTER);
        bottom.addView(makeBtn("⌫ مسح", Color.parseColor("#5A189A"), Color.WHITE, v -> {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) ic.deleteSurroundingText(1, 0);
        }));
        Button space = makeBtn("مسافة ⚔️ SHADOW 707 ⚔️", Color.parseColor("#140524"), Color.parseColor("#E0AAFF"), v -> commit(" "));
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(0, 110, 1f);
        sp.setMargins(4, 4, 4, 4);
        space.setLayoutParams(sp);
        bottom.addView(space);
        bottom.addView(makeBtn("↵ إدخال", Color.parseColor("#7B2CBF"), Color.WHITE, v -> commit("\n")));
        mainLayout.addView(bottom);
    }
}
