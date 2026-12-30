package com.keymotion.app;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;

import java.util.ArrayList;
import java.util.List;

public final class ThemeStore {
    private static final String PREFS_NAME = "keymotion_settings";

    public static final class KeyTheme {
        public final String id;
        public final String name;
        public final int background;
        public final int accent;
        public final int key;
        public final int keyText;

        KeyTheme(String id, String name, int background, int accent, int key, int keyText) {
            this.id = id;
            this.name = name;
            this.background = background;
            this.accent = accent;
            this.key = key;
            this.keyText = keyText;
        }
    }

    public static List<KeyTheme> themes() {
        List<KeyTheme> themes = new ArrayList<KeyTheme>();
        themes.add(new KeyTheme("ice", "Buz", Color.parseColor("#DDF5FF"), Color.parseColor("#48A9E8"), Color.parseColor("#B7E5FA"), Color.parseColor("#123B55")));
        themes.add(new KeyTheme("aurora", "Aurora", Color.parseColor("#111827"), Color.parseColor("#8B5CF6"), Color.parseColor("#1F2937"), Color.parseColor("#F9FAFB")));
        themes.add(new KeyTheme("ocean", "Okyanus", Color.parseColor("#0C4A6E"), Color.parseColor("#38BDF8"), Color.parseColor("#075985"), Color.parseColor("#F0F9FF")));
        themes.add(new KeyTheme("sunset", "Gun Batimi", Color.parseColor("#7C2D12"), Color.parseColor("#FB923C"), Color.parseColor("#9A3412"), Color.parseColor("#FFF7ED")));
        themes.add(new KeyTheme("forest", "Orman", Color.parseColor("#14532D"), Color.parseColor("#4ADE80"), Color.parseColor("#166534"), Color.parseColor("#F0FDF4")));
        return themes;
    }

    public static KeyTheme get(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        String id = prefs.getString("theme", "ice");
        for (KeyTheme theme : themes()) {
            if (theme.id.equals(id)) return theme;
        }
        return themes().get(0);
    }

    public static void set(Context context, KeyTheme theme) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString("theme", theme.id)
                .apply();
    }
}
