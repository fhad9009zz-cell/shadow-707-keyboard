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
import com.shadow.keyboard.engine.WordPredictor;
import java.util.List;

public class ShadowKeyboardService extends InputMethodService {
    private LinearLayout mainLayout, suggestRow;
    private StringBuilder composing = new StringBuilder();
    private int mode = 0; // 0: عربي, 1: إنجليزي, 2: أرقام

    @Override
    public View onCreateInputView() {
        mainLayout = new LinearLayout(this);
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setBackgroundColor(Color.parseColor("#121217"));
        mainLayout.setPadding(4, 4, 4, 8);

        suggestRow = new LinearLayout(this);
        suggestRow.setOrientation(LinearLayout.HORIZONTAL);
        suggestRow.setGravity(Gravity.CENTER);
        mainLayout.addView(suggestRow);

        updateSuggestions();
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
        d.setCornerRadius(12);
        d.setStroke(1, Color.parseColor("#2C2C38"));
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
        composing.setLength(0);
        updateSuggestions();
    }

    private void updateSuggestions() {
        suggestRow.removeAllViews();
        suggestRow.addView(makeBtn("📋", Color.parseColor("#22222E"), Color.WHITE, 0, v -> pasteClip()));
        suggestRow.addView(makeBtn("🌐", Color.parseColor("#22222E"), Color.WHITE, 0, v -> {
            mode = (mode == 0) ? 1 : 0; renderKeys();
        }));

        List<String> preds = WordPredictor.predict(composing.toString());
        for (String p : preds) {
            suggestRow.addView(makeBtn(p, Color.parseColor("#1E1E28"), Color.parseColor("#4CC9F0"), 1f, v -> commit(p + " ")));
        }
    }

    private void pasteClip() {
        ClipboardManager cm = (ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        if (cm != null && cm.hasPrimaryClip()) {
            ClipData.Item item = cm.getPrimaryClip().getItemAt(0);
            if (item != null && item.getText() != null) commit(item.getText().toString());
        }
    }

    private void renderKeys() {
        while (mainLayout.getChildCount() > 1) mainLayout.removeViewAt(1);
        String[][] layouts = {
            {"ضصثقفغعهخحجد", "شسيبلاتنمكط", "ذءؤرلىةوزظ"},
            {"qwertyuiop", "asdfghjkl", "zxcvbnm"},
            {"1234567890", "@#$%&-+()/", "*\"':;!?"}
        };
        int keyBg = Color.parseColor("#22222E");
        for (String rStr : layouts[mode]) {
            LinearLayout row = new LinearLayout(this);
            row.setGravity(Gravity.CENTER);
            for (char c : rStr.toCharArray()) {
                String s = String.valueOf(c);
                row.addView(makeBtn(s, keyBg, Color.WHITE, 1f, v -> {
                    composing.append(s);
                    InputConnection ic = getCurrentInputConnection();
                    if (ic != null) ic.commitText(s, 1);
                    updateSuggestions();
                }));
            }
            if (rStr.equals(layouts[mode][2])) {
                row.addView(makeBtn("⌫", Color.parseColor("#343446"), Color.WHITE, 1.2f, v -> {
                    if (composing.length() > 0) composing.deleteCharAt(composing.length() - 1);
                    InputConnection ic = getCurrentInputConnection();
                    if (ic != null) ic.deleteSurroundingText(1, 0);
                    updateSuggestions();
                }));
            }
            mainLayout.addView(row);
        }

        LinearLayout bRow = new LinearLayout(this);
        bRow.setGravity(Gravity.CENTER);
        bRow.addView(makeBtn((mode == 2 ? "ABC" : "123"), Color.parseColor("#2D2D3D"), Color.WHITE, 1.5f, v -> {
            mode = (mode == 2) ? 0 : 2; renderKeys();
        }));
        bRow.addView(makeBtn("مسافة", Color.parseColor("#1E1E28"), Color.WHITE, 4.5f, v -> commit(" ")));
        bRow.addView(makeBtn(".", keyBg, Color.WHITE, 1f, v -> commit(".")));
        bRow.addView(makeBtn("↵", Color.parseColor("#4361EE"), Color.WHITE, 1.5f, v -> commit("\n")));
        mainLayout.addView(bRow);
    }
}
