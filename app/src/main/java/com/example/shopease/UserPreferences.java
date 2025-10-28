package com.example.shopease;

import android.content.Context;
import android.content.SharedPreferences;

public class UserPreferences {
    private static final String PREFS_NAME = "userPrefs";
    private static final String CURRENT_USER_ID = "currentUserId";

    public static int getCurrentUserId(Context context) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        return prefs.getInt(CURRENT_USER_ID, -1); // Default is -1 if not set
    }

    public static void setCurrentUserId(Context context, int userId) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt(CURRENT_USER_ID, userId);
        editor.apply();
    }
}