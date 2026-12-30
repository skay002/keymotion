package com.keymotion.app;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.provider.Settings;
import android.view.inputmethod.InputMethodInfo;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.TextView;

public class MainActivity extends Activity {
    private IdleMascotView preview;
    private TextView keyboardStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(0xFF0B1020);
        root.setPadding(dp(20), dp(20), dp(20), dp(20));

        TextView title = new TextView(this);
        title.setText("KeyMotion");
        title.setTextSize(28f);
        title.setTextColor(0xFFFFFFFF);
        title.setGravity(Gravity.CENTER);
        LinearLayout.LayoutParams titleParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT);
        titleParams.bottomMargin = dp(8);
        root.addView(title, titleParams);

        TextView subtitle = new TextView(this);
        subtitle.setText("3 sn durunca animasyon klavyenin ust seridinde belirir.");
        subtitle.setTextSize(15f);
        subtitle.setTextColor(0xFFCBD5E1);
        subtitle.setGravity(Gravity.CENTER);
        root.addView(subtitle);

        keyboardStatus = new TextView(this);
        keyboardStatus.setTextSize(14f);
        keyboardStatus.setGravity(Gravity.CENTER);
        keyboardStatus.setPadding(dp(8), dp(10), dp(8), dp(10));
        root.addView(keyboardStatus);

        preview = new IdleMascotView(this);
        preview.setTheme(ThemeStore.get(this));
        preview.setActive(true);
        LinearLayout.LayoutParams previewParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(150));
        previewParams.topMargin = dp(18);
        previewParams.bottomMargin = dp(18);
        root.addView(preview, previewParams);

        TextView themeTitle = new TextView(this);
        themeTitle.setText(getString(R.string.theme_label));
        themeTitle.setTextSize(18f);
        themeTitle.setTextColor(0xFFFFFFFF);
        root.addView(themeTitle);

        LinearLayout themeRow = new LinearLayout(this);
        themeRow.setOrientation(LinearLayout.HORIZONTAL);
        themeRow.setWeightSum(4f);
        for (final ThemeStore.KeyTheme theme : ThemeStore.themes()) {
            Button button = new Button(this);
            button.setText(theme.name);
            button.setTextColor(theme.keyText);
            button.setBackgroundColor(theme.accent);
            button.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View view) {
                    ThemeStore.set(MainActivity.this, theme);
                    preview.setTheme(theme);
                }
            });
            LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(0, dp(56), 1f);
            params.setMargins(0, 0, dp(4), 0);
            themeRow.addView(button, params);
        }
        root.addView(themeRow);

        Button enable = makeActionButton(getString(R.string.enable_keyboard));
        enable.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                startActivity(new Intent(Settings.ACTION_INPUT_METHOD_SETTINGS));
            }
        });
        root.addView(enable);

        Button choose = makeActionButton(getString(R.string.choose_keyboard));
        choose.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                InputMethodManager manager =
                        (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
                manager.showInputMethodPicker();
            }
        });
        root.addView(choose);

        EditText input = new EditText(this);
        input.setHint("Burada yazarak testi dene");
        input.setTextColor(0xFFFFFFFF);
        input.setHintTextColor(0xFF94A3B8);
        input.setBackgroundColor(0xFF1F2937);
        input.setPadding(dp(14), dp(14), dp(14), dp(14));
        LinearLayout.LayoutParams inputParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(58));
        inputParams.topMargin = dp(14);
        root.addView(input, inputParams);

        setContentView(root);
        updateKeyboardStatus();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (keyboardStatus != null) updateKeyboardStatus();
    }

    private void updateKeyboardStatus() {
        InputMethodManager manager = (InputMethodManager) getSystemService(INPUT_METHOD_SERVICE);
        boolean enabled = false;
        if (manager != null) {
            for (InputMethodInfo method : manager.getEnabledInputMethodList()) {
                if (getPackageName().equals(method.getPackageName())) {
                    enabled = true;
                    break;
                }
            }
        }

        String current = Settings.Secure.getString(
                getContentResolver(), Settings.Secure.DEFAULT_INPUT_METHOD);
        boolean selected = current != null && current.startsWith(getPackageName() + "/");

        if (selected) {
            keyboardStatus.setText("KeyMotion secili. WhatsApp dahil tum desteklenen uygulamalarda 3 sn sonra ust serit belirir.");
            keyboardStatus.setTextColor(0xFF86EFAC);
        } else if (enabled) {
            keyboardStatus.setText("KeyMotion etkin. Animasyonu tum uygulamalarda gormek icin 'KeyMotion klavyesini sec' dugmesine dokun.");
            keyboardStatus.setTextColor(0xFFFCD34D);
        } else {
            keyboardStatus.setText("Animasyon klavyede gorunur. Once KeyMotion klavyesini etkinlestir, sonra sec.");
            keyboardStatus.setTextColor(0xFFFCD34D);
        }
    }

    private Button makeActionButton(String text) {
        Button button = new Button(this);
        button.setText(text);
        button.setTextColor(0xFFFFFFFF);
        button.setBackgroundColor(0xFF7C3AED);
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT, dp(52));
        params.topMargin = dp(8);
        button.setLayoutParams(params);
        return button;
    }

    private int dp(int value) {
        return (int) (value * getResources().getDisplayMetrics().density);
    }
}
