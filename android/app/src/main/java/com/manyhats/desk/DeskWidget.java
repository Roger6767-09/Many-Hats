package com.manyhats.desk;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.view.View;
import android.widget.RemoteViews;

import org.json.JSONArray;
import org.json.JSONObject;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/** Home-screen dashboard: today's date, the "doing now" task, what's left today, and replies waiting. */
public class DeskWidget extends AppWidgetProvider {
    private static final int[] ROWS = {R.id.row1, R.id.row2, R.id.row3, R.id.row4};
    private static final int[] DOTS = {R.id.dot1, R.id.dot2, R.id.dot3, R.id.dot4};
    private static final int[] TIMES = {R.id.time1, R.id.time2, R.id.time3, R.id.time4};
    private static final int[] TITLES = {R.id.title1, R.id.title2, R.id.title3, R.id.title4};
    private static final int GRAY = Color.parseColor("#8A8A96");

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        RemoteViews views = build(context);
        for (int id : ids) manager.updateAppWidget(id, views);
    }

    public static void updateAll(Context context) {
        AppWidgetManager manager = AppWidgetManager.getInstance(context);
        int[] ids = manager.getAppWidgetIds(new ComponentName(context, DeskWidget.class));
        if (ids == null || ids.length == 0) return;
        RemoteViews views = build(context);
        for (int id : ids) manager.updateAppWidget(id, views);
    }

    private static RemoteViews build(Context c) {
        RemoteViews v = new RemoteViews(c.getPackageName(), R.layout.desk_widget);
        Intent open = new Intent(c, MainActivity.class);
        open.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, 0, open,
                PendingIntent.FLAG_IMMUTABLE | PendingIntent.FLAG_UPDATE_CURRENT);
        v.setOnClickPendingIntent(R.id.root, pi);

        LocalDate day = LocalDate.now();
        String today = day.toString();
        v.setTextViewText(R.id.date, day.format(DateTimeFormatter.ofPattern("EEE d MMM", Locale.ENGLISH)));

        Map<String, Integer> cols = new HashMap<>();
        cols.put("ifdi", Color.parseColor("#2B59FF"));
        cols.put("jour", Color.parseColor("#D62F33"));
        cols.put("bied", Color.parseColor("#CF8A00"));
        cols.put("ppl", Color.parseColor("#9B3FD0"));
        cols.put("phd", Color.parseColor("#0A7F57"));
        cols.put("life", Color.parseColor("#0AA5B8"));

        List<JSONObject> list = new ArrayList<>();
        JSONObject now = null;
        int replies = 0;
        String raw = c.getSharedPreferences(Bridge.PREFS, Context.MODE_PRIVATE).getString(Bridge.KEY, "");
        try {
            if (raw != null && !raw.isEmpty()) {
                JSONObject o = new JSONObject(raw);
                JSONArray hats = o.optJSONArray("hats");
                if (hats != null) {
                    for (int i = 0; i < hats.length(); i++) {
                        JSONObject h = hats.optJSONObject(i);
                        if (h == null) continue;
                        try {
                            cols.put(h.optString("id"), Color.parseColor(h.optString("col")));
                        } catch (Exception ignored) {
                        }
                    }
                }
                JSONArray ts = o.optJSONArray("tasks");
                if (ts != null) {
                    for (int i = 0; i < ts.length(); i++) {
                        JSONObject t = ts.optJSONObject(i);
                        if (t == null) continue;
                        boolean done = t.optBoolean("done", false);
                        String kind = t.optString("kind", "task");
                        if ("reply".equals(kind) && !done) replies++;
                        if (done) continue;
                        String date = t.optString("date", "");
                        boolean work = "task".equals(kind) || "meet".equals(kind)
                                || ("reach".equals(kind) && "set".equals(t.optString("stage")) && !date.isEmpty());
                        if (!work) continue;
                        if (t.optBoolean("now", false)) {
                            now = t;
                            continue;
                        }
                        if (!date.isEmpty() && date.compareTo(today) <= 0) list.add(t);
                    }
                }
            }
        } catch (Exception ignored) {
        }

        list.sort((a, b) -> {
            String ta = a.optString("time", ""), tb = b.optString("time", "");
            int r = (ta.isEmpty() ? "99" : ta).compareTo(tb.isEmpty() ? "99" : tb);
            if (r != 0) return r;
            r = Boolean.compare(b.optBoolean("star"), a.optBoolean("star"));
            if (r != 0) return r;
            return Double.compare(a.optDouble("created", 0), b.optDouble("created", 0));
        });

        int left = list.size() + (now != null ? 1 : 0);
        String counts = left + " left today";
        if (replies > 0) counts += " · " + replies + " to reply";
        v.setTextViewText(R.id.counts, counts);

        if (now != null) {
            v.setTextViewText(R.id.now_title, label(now));
            v.setTextColor(R.id.now_dot, colour(cols, now));
            v.setViewVisibility(R.id.now_dot, View.VISIBLE);
        } else {
            v.setTextViewText(R.id.now_title, left > 0 ? "Tap to pick one thing" : "Desk is clear");
            v.setViewVisibility(R.id.now_dot, View.GONE);
        }

        for (int i = 0; i < ROWS.length; i++) {
            if (i < list.size()) {
                JSONObject t = list.get(i);
                v.setViewVisibility(ROWS[i], View.VISIBLE);
                v.setTextColor(DOTS[i], colour(cols, t));
                String time = t.optString("time", "");
                String date = t.optString("date", "");
                String tag = date.compareTo(today) < 0 ? "late" : (time.isEmpty() ? "" : fmtTime(time));
                v.setTextViewText(TIMES[i], tag);
                v.setViewVisibility(TIMES[i], tag.isEmpty() ? View.GONE : View.VISIBLE);
                v.setTextViewText(TITLES[i], label(t));
            } else if (i == 0) {
                v.setViewVisibility(ROWS[0], View.VISIBLE);
                v.setTextColor(DOTS[0], GRAY);
                v.setViewVisibility(TIMES[0], View.GONE);
                v.setTextViewText(TITLES[0], "Nothing else for today");
            } else {
                v.setViewVisibility(ROWS[i], View.GONE);
            }
        }
        int more = list.size() - ROWS.length;
        v.setTextViewText(R.id.more, more > 0 ? "+" + more + " more" : "");
        v.setViewVisibility(R.id.more, more > 0 ? View.VISIBLE : View.GONE);
        return v;
    }

    private static int colour(Map<String, Integer> cols, JSONObject t) {
        Integer c = cols.get(t.optString("hat", ""));
        return c == null ? GRAY : c;
    }

    private static String label(JSONObject t) {
        String kind = t.optString("kind", "task"), who = t.optString("who", ""), title = t.optString("t", "");
        if ("reach".equals(kind)) return (who.isEmpty() ? "Meet" : "Meet " + who) + (title.isEmpty() ? "" : ": " + title);
        return title.isEmpty() ? "(untitled)" : title;
    }

    private static String fmtTime(String hhmm) {
        try {
            String[] p = hhmm.split(":");
            int h = Integer.parseInt(p[0]), m = Integer.parseInt(p[1]);
            String ap = h < 12 ? "am" : "pm";
            int h12 = h % 12 == 0 ? 12 : h % 12;
            return h12 + (m == 0 ? "" : ":" + (m < 10 ? "0" + m : String.valueOf(m))) + ap;
        } catch (Exception e) {
            return hhmm;
        }
    }
}
