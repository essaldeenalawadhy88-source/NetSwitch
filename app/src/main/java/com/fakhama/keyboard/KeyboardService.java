package com.fakhama.keyboard;

import android.content.ClipData;
import android.content.ClipboardManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.inputmethodservice.InputMethodService;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.view.Gravity;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.InputConnection;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Toast;

public class KeyboardService extends InputMethodService {

    private final int[][] THEMES = {
        {0xFF0A0A12, 0xFF171724, 0xFFD4AF37, 0xFFFFFFFF},
        {0xFF0D0618, 0xFF1E1033, 0xFFA855F7, 0xFFFFFFFF},
        {0xFF050D1A, 0xFF0E1E33, 0xFF38BDF8, 0xFFFFFFFF},
        {0xFF04120C, 0xFF0B2418, 0xFF34D399, 0xFFFFFFFF},
        {0xFF180812, 0xFF2B1220, 0xFFF472B6, 0xFFFFFFFF},
        {0xFF000000, 0xFF1A1A1A, 0xFF666666, 0xFFFFFFFF}
    };
    private final String[] THEME_NAMES = {
        "👑 ذهبي ملكي", "💜 بنفسجي نيون", "💙 أزرق ليلي",
        "💚 زمردي", "🌸 وردي", "🖤 أسود مطفي"
    };

    private int theme = 0;
    private boolean arabic = true;
    private boolean symbols = false;
    private boolean emoji = false;
    private boolean shift = false;
    private LinearLayout root;
    private SharedPreferences prefs;

    @Override
    public View onCreateInputView() {
        prefs = getSharedPreferences("fakhama", MODE_PRIVATE);
        theme = prefs.getInt("theme", 0);
        arabic = prefs.getBoolean("arabic", true);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(10, 10, 10, 14);
        build();
        return root;
    }

    private GradientDrawable keyBg(boolean accent) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(accent ? THEMES[theme][2] : THEMES[theme][1]);
        d.setCornerRadius(18f);
        d.setStroke(2, THEMES[theme][2]);
        return d;
    }

    private Button makeKey(String label, float weight, boolean accent) {
        Button b = new Button(this);
        b.setText(label);
        b.setTextSize(label.length() > 2 ? 14 : 19);
        b.setTextColor(accent ? Color.BLACK : THEMES[theme][3]);
        b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setBackground(keyBg(accent));
        b.setAllCaps(false);
        b.setPadding(0, 0, 0, 0);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, 128, weight);
        p.setMargins(4, 4, 4, 4);
        b.setLayoutParams(p);
        return b;
    }

    private void vibrate() {
        Vibrator v = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        if (v != null) v.vibrate(VibrationEffect.createOneShot(18, 60));
    }

    private void send(String text) {
        InputConnection ic = getCurrentInputConnection();
        if (ic != null) ic.commitText(text, 1);
        vibrate();
    }

    private LinearLayout row() {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        r.setGravity(Gravity.CENTER);
        return r;
    }

    private void addRow(String[] keys) {
        LinearLayout r = row();
        for (String k : keys) {
            String label = (!arabic && shift) ? k.toUpperCase() : k;
            Button b = makeKey(label, 1f, false);
            b.setOnClickListener(v -> {
                send(label);
                if (shift) { shift = false; build(); }
            });
            r.addView(b);
        }
        root.addView(r);
    }

    private void build() {
        root.removeAllViews();
