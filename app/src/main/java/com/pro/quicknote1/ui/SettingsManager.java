package com.pro.quicknote1.ui;

import android.content.Context;
import android.content.SharedPreferences;

public class SettingsManager {
    private static final String PREFS = "quicknote_prefs";
    private static final String KEY_SORT_DESC = "sort_desc";

    private final SharedPreferences sp;

    public SettingsManager(Context ctx) {
        sp = ctx.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    public boolean isSortDesc() { return sp.getBoolean(KEY_SORT_DESC, true); }
    public void setSortDesc(boolean v) { sp.edit().putBoolean(KEY_SORT_DESC, v).apply(); }
}