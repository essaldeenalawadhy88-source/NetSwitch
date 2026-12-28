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

    // كل ثيم: خلفية، زر، حد مضيء، نص
    private final int[][] THEMES = {
        {0xFF0A0A12, 0xFF171724, 0xFFD4AF37, 0xFFFFFFFF}, // ذهبي ملكي
        {0xFF0D0618, 0xFF1E1033, 0xFFA855F7, 0xFFFFFFFF}, // بنفسجي نيون
        {0xFF050D1A, 0xFF0E1E33, 0xFF38BDF8, 0xFFFFFFFF}, // أزرق ليلي
        {0xFF04120C, 0xFF0B2418, 0xFF34D399, 0xFFFFFFFF}, // زمردي
        {0xFF180812, 0xFF2B1220, 0xFFF472B6, 0xFFFFFFFF}, // وردي
        {0xFF000000, 0xFF1A1A1A, 0xFF666666, 0xFFFFFFFF}  // أسود مطفي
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
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(
            0, 128, weight);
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
        root.setBackgroundColor(THEMES[theme][0]);

        // شريط الأدوات
        LinearLayout bar = row();
        Button themeBtn = makeKey("🎨 " + THEME_NAMES[theme], 2.4f, false);
        themeBtn.setOnClickListener(v -> {
            theme = (theme + 1) % THEMES.length;
            prefs.edit().putInt("theme", theme).apply();
            build();
            Toast.makeText(this, THEME_NAMES[theme], Toast.LENGTH_SHORT).show();
        });
        Button emojiBtn = makeKey("😀", 1f, false);
        emojiBtn.setOnClickListener(v -> { emoji = !emoji; symbols = false; build(); });
        Button clipBtn = makeKey("📋 لصق", 1.4f, false);
        clipBtn.setOnClickListener(v -> paste());
        Button langBtn = makeKey("🌐", 1f, false);
        langBtn.setOnClickListener(v -> {
            arabic = !arabic; emoji = false; symbols = false;
            prefs.edit().putBoolean("arabic", arabic).apply();
            build();
        });
        bar.addView(themeBtn); bar.addView(emojiBtn);
        bar.addView(clipBtn); bar.addView(langBtn);
        root.addView(bar);

        if (emoji) {
            addRow(new String[]{"😀","😂","🥰","😍","😎","🤔","😴","🥳"});
            addRow(new String[]{"❤️","🔥","👍","👏","🙏","💯","✨","👑"});
            addRow(new String[]{"🌹","☕","⚽","🚗","🏠","📱","💰","🎁"});
        } else if (symbols) {
            addRow(new String[]{"!","@","#","$","%","^","&","*","(",")"});
            addRow(new String[]{"-","_","=","+","[","]","{","}",";",":"});
            addRow(new String[]{"'","\"","<",">",",",".","/","?","\\","|"});
        } else {
            addRow(new String[]{"1","2","3","4","5","6","7","8","9","0"});
            if (arabic) {
                addRow(new String[]{"ض","ص","ث","ق","ف","غ","ع","ه","خ","ح","ج","د"});
                addRow(new String[]{"ش","س","ي","ب","ل","ا","ت","ن","م","ك","ط"});
                addRow(new String[]{"ئ","ء","ؤ","ر","لا","ى","ة","و","ز","ظ"});
            } else {
                addRow(new String[]{"q","w","e","r","t","y","u","i","o","p"});
                addRow(new String[]{"a","s","d","f","g","h","j","k","l"});
                LinearLayout r = row();
                Button sh = makeKey(shift ? "⬆️" : "⇧", 1.5f, shift);
                sh.setOnClickListener(v -> { shift = !shift; build(); });
                r.addView(sh);
                for (String k : new String[]{"z","x","c","v","b","n","m"}) {
                    String label = shift ? k.toUpperCase() : k;
                    Button b = makeKey(label, 1f, false);
                    b.setOnClickListener(v -> {
                        send(label);
                        if (shift) { shift = false; build(); }
                    });
                    r.addView(b);
                }
                r.addView(deleteKey());
                root.addView(r);
            }
            if (arabic) {
                LinearLayout r = row();
                Button hamza = makeKey("،", 1f, false);
                hamza.setOnClickListener(v -> send("،"));
                Button q = makeKey("؟", 1f, false);
                q.setOnClickListener(v -> send("؟"));
                r.addView(hamza); r.addView(q); r.addView(deleteKey());
                root.addView(r);
            }
        }

        // الصف السفلي
        LinearLayout bottom = row();
        Button symBtn = makeKey(symbols ? "أبجد" : "?123", 1.6f, false);
        symBtn.setOnClickListener(v -> { symbols = !symbols; emoji = false; build(); });
        Button comma = makeKey(arabic ? "،" : ",", 1f, false);
        comma.setOnClickListener(v -> send(arabic ? "،" : ","));
        Button space = makeKey("👑 كيبورد الفخامة", 4.5f, false);
        space.setOnClickListener(v -> send(" "));
        Button dot = makeKey(".", 1f, false);
        dot.setOnClickListener(v -> send("."));
        Button enter = makeKey("⏎", 1.6f, true);
        enter.setOnClickListener(v -> {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) ic.sendKeyEvent(new KeyEvent(
                KeyEvent.ACTION_DOWN, KeyEvent.KEYCODE_ENTER));
            vibrate();
        });
        bottom.addView(symBtn); bottom.addView(comma);
        bottom.addView(space); bottom.addView(dot); bottom.addView(enter);
        root.addView(bottom);
    }

    private Button deleteKey() {
        Button del = makeKey("⌫ حذف", 2f, false);
        del.setOnClickListener(v -> {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) ic.deleteSurroundingText(1, 0);
            vibrate();
        });
        del.setOnLongClickListener(v -> {
            InputConnection ic = getCurrentInputConnection();
            if (ic != null) ic.deleteSurroundingText(50, 0);
            vibrate();
            return true;
        });
        return del;
    }

    private void paste() {
        ClipboardManager cm = (ClipboardManager)
            getSystemService(Context.CLIPBOARD_SERVICE);
        if (cm != null && cm.hasPrimaryClip()) {
            ClipData clip = cm.getPrimaryClip();
            if (clip != null && clip.getItemCount() > 0) {
                CharSequence t = clip.getItemAt(0).coerceToText(this);
                if (t != null) { send(t.toString()); return; }
            }
        }
        Toast.makeText(this, "الحافظة فاضية", Toast.LENGTH_SHORT).show();
    }
}
