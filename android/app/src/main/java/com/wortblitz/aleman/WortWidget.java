package com.wortblitz.aleman;

import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Build;
import android.os.Bundle;
import android.util.ArrayMap;
import android.util.SizeF;
import java.util.Map;
import android.widget.RemoteViews;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;

/** Widget: racha 🔥, minutos de hoy y botón para jugar. Lee lo que el juego guarda en CapacitorStorage. */
public class WortWidget extends AppWidgetProvider {

    @Override
    public void onUpdate(Context context, AppWidgetManager manager, int[] ids) {
        for (int id : ids) manager.updateAppWidget(id, views(context, manager.getAppWidgetOptions(id)));
    }

    @Override
    public void onAppWidgetOptionsChanged(Context context, AppWidgetManager manager, int id, Bundle opts) {
        manager.updateAppWidget(id, views(context, opts));
    }

    public static void updateAll(Context context) {
        AppWidgetManager m = AppWidgetManager.getInstance(context);
        int[] ids = m.getAppWidgetIds(new ComponentName(context, WortWidget.class));
        for (int id : ids) m.updateAppWidget(id, views(context, m.getAppWidgetOptions(id)));
    }

    /** Elige el diseño según el tamaño: mini (2x1), fila (3-6x1), compacto (2x2), completo (3x2 o más). */
    static RemoteViews views(Context c, Bundle opts) {
        if (Build.VERSION.SDK_INT >= 31) {
            Map<SizeF, RemoteViews> m = new ArrayMap<>();
            m.put(new SizeF(40f, 40f), build(c, R.layout.wort_widget_s, 0));
            m.put(new SizeF(175f, 40f), build(c, R.layout.wort_widget_row, 1));
            m.put(new SizeF(100f, 100f), build(c, R.layout.wort_widget_m, 2));
            m.put(new SizeF(175f, 125f), build(c, R.layout.wort_widget, 3));
            return new RemoteViews(m);
        }
        int w = opts != null ? opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MIN_WIDTH, 110) : 110;
        int h = opts != null ? opts.getInt(AppWidgetManager.OPTION_APPWIDGET_MAX_HEIGHT, 50) : 50;
        if (w >= 175 && h >= 125) return build(c, R.layout.wort_widget, 3);
        if (h >= 100) return build(c, R.layout.wort_widget_m, 2);
        if (w >= 175) return build(c, R.layout.wort_widget_row, 1);
        return build(c, R.layout.wort_widget_s, 0);
    }

    private static int num(SharedPreferences p, String k, int def) {
        try { return Integer.parseInt(p.getString(k, String.valueOf(def))); } catch (Exception e) { return def; }
    }

    private static long daysBetween(String a, String b) {
        try {
            SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            return Math.round((f.parse(b).getTime() - f.parse(a).getTime()) / 86400000.0);
        } catch (Exception e) { return 999; }
    }

    static RemoteViews build(Context c, int layout, int mode) {
        SharedPreferences p = c.getSharedPreferences("CapacitorStorage", Context.MODE_PRIVATE);
        SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
        String today = f.format(new Date());
        String day = p.getString("wb_day", "");
        String last = p.getString("wb_last", "");
        int goal = num(p, "wb_goal", 15);
        int min = today.equals(day) ? num(p, "wb_min", 0) : 0;
        int streak = num(p, "wb_streak", 0);
        int freezes = num(p, "wb_freeze", 0);
        boolean done = today.equals(day) && min >= goal;
        if (last.isEmpty()) streak = 0;
        else {
            long gap = daysBetween(last, today);
            if (gap - 1 > freezes) streak = 0;   // racha perdida (sin congeladores suficientes)
        }

        RemoteViews v = new RemoteViews(c.getPackageName(), layout);
        v.setTextViewText(R.id.wStreak, "🔥 " + streak);
        v.setTextViewText(R.id.wDays, streak == 1 ? "día de racha" : "días de racha");
        if (mode == 0) v.setTextViewText(R.id.wMin, done ? "✅ " + min + " min" : min + " / " + goal + " min");
        else if (mode == 2) v.setTextViewText(R.id.wMin, done ? "✅ ¡Meta cumplida!" : "⏱️ " + min + " / " + goal + " min");
        else v.setTextViewText(R.id.wMin, done ? "✅ ¡Meta cumplida! (" + min + " min)" : "⏱️ " + min + " / " + goal + " min hoy");
        v.setProgressBar(R.id.wBar, Math.max(goal, 1), Math.min(min, goal), false);
        String msg;
        if (done) msg = "Vuelve mañana 💪";
        else if (streak > 0) msg = mode == 1 ? "¡Faltan " + (goal - min) + " min!" : "¡No pierdas tu racha! Faltan " + (goal - min) + " min";
        else msg = "Empieza hoy tu racha de alemán";
        v.setTextViewText(R.id.wMsg, msg);
        v.setTextViewText(R.id.wBtn, mode == 1 ? "▶" : (done ? "🧟 Jugar más" : "▶ ¡A jugar!"));

        Intent i = new Intent(c, MainActivity.class);
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        PendingIntent pi = PendingIntent.getActivity(c, 0, i, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);
        v.setOnClickPendingIntent(R.id.wRoot, pi);
        return v;
    }
}
