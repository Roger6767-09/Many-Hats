package com.manyhats.desk;

import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.webkit.JavascriptInterface;

/** Lets the page keep its tasks in the app's own storage, so the widget can read them. */
public class Bridge {
    static final String PREFS = "desk";
    static final String KEY = "data";
    private final Activity activity;

    Bridge(Activity activity) {
        this.activity = activity;
    }

    @JavascriptInterface
    public String load() {
        return activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY, "");
    }

    @JavascriptInterface
    public void save(String json) {
        activity.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString(KEY, json).apply();
        DeskWidget.updateAll(activity.getApplicationContext());
    }

    @JavascriptInterface
    public void share(final String text) {
        activity.runOnUiThread(() -> {
            Intent send = new Intent(Intent.ACTION_SEND);
            send.setType("text/plain");
            send.putExtra(Intent.EXTRA_SUBJECT, "Many Hats backup");
            send.putExtra(Intent.EXTRA_TEXT, text);
            activity.startActivity(Intent.createChooser(send, "Save or send your backup"));
        });
    }
}
