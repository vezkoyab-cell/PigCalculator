package com.example.pigcalc;

import android.animation.ObjectAnimator;
import android.animation.PropertyValuesHolder;
import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.LayerDrawable;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Build;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.animation.OvershootInterpolator;
import android.widget.Button;
import android.widget.GridLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity {

    private TextView tvResult;
    private String current = "";
    private double firstNum = 0;
    private String operator = "";
    private boolean newNumber = true;

    private ToneGenerator toneGen;
    private boolean soundOn = true;
    private Vibrator vibrator;
    private boolean vibrationOn = true;

    // Цвета хрюшки
    private static final int PIG_PINK      = Color.parseColor("#FFB6C1");
    private static final int PIG_DARK_PINK = Color.parseColor("#FF8FA3");
    private static final int PIG_SNOUT     = Color.parseColor("#FFC0CB");
    private static final int PIG_EAR       = Color.parseColor("#F7A8B8");
    private static final int SCREEN_BG     = Color.parseColor("#FFF0F5");
    private static final int SCREEN_TEXT   = Color.parseColor("#8B3A52");

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        vibrator = getVibrator(this);
        toneGen = new ToneGenerator(AudioManager.STREAM_MUSIC, 80);

        // Корневой контейнер
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(SCREEN_BG);
        int pad = dp(12);
        root.setPadding(pad, pad, pad, pad);

        // Экран
        tvResult = new TextView(this);
        tvResult.setText("0");
        tvResult.setTextSize(56);
        tvResult.setTypeface(null, Typeface.BOLD);
        tvResult.setTextColor(SCREEN_TEXT);
        tvResult.setGravity(Gravity.END | Gravity.CENTER_VERTICAL);
        tvResult.setBackgroundColor(Color.WHITE);
        tvResult.setPadding(dp(20), dp(20), dp(20), dp(20));
        tvResult.setElevation(dp(4));
        LinearLayout.LayoutParams screenLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1.3f);
        root.addView(tvResult, screenLp);

        // Кнопка звука
        Button btnSound = new Button(this);
        btnSound.setText("🔊");
        btnSound.setTextSize(20);
        LinearLayout.LayoutParams sndLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        sndLp.gravity = Gravity.END;
        sndLp.topMargin = dp(8);
        root.addView(btnSound, sndLp);

        // Сетка
        GridLayout grid = new GridLayout(this);
        grid.setColumnCount(4);
        grid.setRowCount(5);
        grid.setUseDefaultMargins(true);
        LinearLayout.LayoutParams gridLp =
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 4f);
        gridLp.topMargin = dp(8);
        root.addView(grid, gridLp);

        // Ряд 1: пусто, пусто, пусто, C
        for (int i = 0; i < 3; i++) grid.addView(emptyCell(), cellLp());
        Button btnC = makePigButton("C");
        btnC.setOnClickListener(v -> { playTone(600, 60); vibrate(25); bounce(v); clear(); });
        grid.addView(btnC, cellLp());

        // Ряд 2: 7 8 9 ÷
        addDigitButton(grid, "7", 900);
        addDigitButton(grid, "8", 900);
        addDigitButton(grid, "9", 900);
        addOperatorButton(grid, "÷", 1200);

        // Ряд 3: 4 5 6 ×
        addDigitButton(grid, "4", 800);
        addDigitButton(grid, "5", 800);
        addDigitButton(grid, "6", 800);
        addOperatorButton(grid, "×", 1200);

        // Ряд 4: 1 2 3 −
        addDigitButton(grid, "1", 700);
        addDigitButton(grid, "2", 700);
        addDigitButton(grid, "3", 700);
        addOperatorButton(grid, "−", 1100);

        // Ряд 5: 0 . = +
        addDigitButton(grid, "0", 600);
        Button btnDot = makePigButton(".");
        btnDot.setOnClickListener(v -> { playTone(700, 40); vibrate(25); bounce(v); addDot(); });
        grid.addView(btnDot, cellLp());

        Button btnEq = makePigButton("=");
        btnEq.setOnClickListener(v -> { playTone(1500, 120); vibrate(60); bounce(v); calculate(); });
        grid.addView(btnEq, cellLp());

        addOperatorButton(grid, "+", 1000);

        // Кнопка звука — переключатель
        btnSound.setOnClickListener(v -> {
            soundOn = !soundOn;
            vibrationOn = soundOn;
            btnSound.setText(soundOn ? "🔊" : "🔇");
            bounce(v);
        });

        setContentView(root);
    }

    // ---------- Кнопки-хрюшки ----------

    private void addDigitButton(GridLayout grid, String text, int toneFreq) {
        Button b = makePigButton(text);
        b.setOnClickListener(v -> {
            playTone(toneFreq, 50);
            vibrate(25);
            bounce(v);
            addDigit(text);
        });
        grid.addView(b, cellLp());
    }

    private void addOperatorButton(GridLayout grid, String text, int toneFreq) {
        Button b = makePigButton(text);
        b.setOnClickListener(v -> {
            playTone(toneFreq, 70);
            vibrate(25);
            bounce(v);
            setOperator(text);
        });
        grid.addView(b, cellLp());
    }

    /** Создаёт кнопку с мордочкой хрюшки (программно) */
    private Button makePigButton(String text) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextSize(26);
        b.setTypeface(null, Typeface.BOLD);
        b.setTextColor(SCREEN_TEXT);
        b.setPadding(0, dp(18), 0, 0);
        b.setAllCaps(false);
        b.setBackground(pigDrawable());
        b.setStateListAnimator(null);
        return b;
    }

    /** Рисует мордочку хрюшки как LayerDrawable */
    private Drawable pigDrawable() {
        // Ушки
        GradientDrawable earL = oval(PIG_EAR);
        GradientDrawable earR = oval(PIG_EAR);
        // Голова
        GradientDrawable head = oval(PIG_PINK);
        head.setStroke(dp(3), PIG_DARK_PINK);
        // Глазки
        GradientDrawable eyeL = oval(0xFF8B3A52);
        GradientDrawable eyeR = oval(0xFF8B3A52);
        // Пятачок
        GradientDrawable snout = oval(PIG_SNOUT);
        snout.setStroke(dp(2), 0xFFF08080);

        LayerDrawable ld = new LayerDrawable(new Drawable[]{
                earL, earR, head, eyeL, eyeR, snout
        });
        // Позиции в пикселях (условно от размера кнопки ~ 90dp)
        ld.setLayerInset(0, dp(10), dp(2), dp(50), dp(50));   // левое ухо
        ld.setLayerInset(1, dp(50), dp(2), dp(10), dp(50));   // правое ухо
        ld.setLayerInset(2, 0, dp(14), 0, 0);                 // голова
        ld.setLayerInset(3, dp(35), dp(42), dp(50), dp(40));  // левый глаз
        ld.setLayerInset(4, dp(50), dp(42), dp(35), dp(40));  // правый глаз
        ld.setLayerInset(5, dp(55), dp(58), dp(55), dp(18));  // пятачок
        return ld;
    }

    private GradientDrawable oval(int color) {
        GradientDrawable g = new GradientDrawable();
        g.setShape(GradientDrawable.OVAL);
        g.setColor(color);
        return g;
    }

    private View emptyCell() {
        return new View(this);
    }

    private GridLayout.LayoutParams cellLp() {
        GridLayout.LayoutParams lp = new GridLayout.LayoutParams();
        lp.width = 0;
        lp.height = 0;
        lp.columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        lp.rowSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f);
        return lp;
    }

    private int dp(int v) {
        return Math.round(v * getResources().getDisplayMetrics().density);
    }

    // ---------- Звук (ToneGenerator, без mp3) ----------

    private void playTone(int freqHz, int durationMs) {
        if (!soundOn || toneGen == null) return;
        try {
            toneGen.startTone(ToneGenerator.TONE_PROP_BEEP, durationMs);
        } catch (Exception ignored) { }
    }

    // ---------- Вибрация ----------

    private static Vibrator getVibrator(Context ctx) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibratorManager vm = (VibratorManager) ctx.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
            return vm.getDefaultVibrator();
        } else {
            return (Vibrator) ctx.getSystemService(Context.VIBRATOR_SERVICE);
        }
    }

    private void vibrate(int ms) {
        if (!vibrationOn || vibrator == null || !vibrator.hasVibrator()) return;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(ms, VibrationEffect.DEFAULT_AMPLITUDE));
        } else {
            vibrator.vibrate(ms);
        }
    }

    // ---------- Анимация ----------

    private void bounce(View v) {
        v.animate().cancel();
        v.setScaleX(0.88f);
        v.setScaleY(0.88f);
        ObjectAnimator a = ObjectAnimator.ofPropertyValuesHolder(
                v,
                PropertyValuesHolder.ofFloat(View.SCALE_X, 0.88f, 1.12f, 1.0f),
                PropertyValuesHolder.ofFloat(View.SCALE_Y, 0.88f, 1.12f, 1.0f)
        );
        a.setDuration(320);
        a.setInterpolator(new OvershootInterpolator(3f));
        a.start();
    }

    // ---------- Логика ----------

    private void addDigit(String d) {
        if (newNumber) { current = ""; newNumber = false; }
        if (current.equals("0")) current = "";
        current += d;
        tvResult.setText(current);
    }

    private void addDot() {
        if (newNumber) { current = "0"; newNumber = false; }
        if (!current.contains(".")) { current += "."; tvResult.setText(current); }
    }

    private void clear() {
        current = ""; firstNum = 0; operator = ""; newNumber = true;
        tvResult.setText("0");
    }

    private void setOperator(String op) {
        if (!current.isEmpty()) firstNum = Double.parseDouble(current);
        operator = op; newNumber = true;
    }

    private void calculate() {
        if (operator.isEmpty() || current.isEmpty()) return;
        double second = Double.parseDouble(current);
        double result = 0;
        switch (operator) {
            case "+": result = firstNum + second; break;
            case "−": result = firstNum - second; break;
            case "×": result = firstNum * second; break;
            case "÷":
                if (second == 0) { tvResult.setText("Хрю! 🤯"); current = ""; newNumber = true; return; }
                result = firstNum / second; break;
        }
        if (result == Math.floor(result)) tvResult.setText(String.valueOf((long) result));
        else tvResult.setText(String.valueOf(result));
        current = tvResult.getText().toString();
        newNumber = true;
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (toneGen != null) toneGen.release();
    }
}
