package lol.blik.widget.clock;

import android.app.AlarmManager;
import android.app.PendingIntent;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.os.Build;
import android.widget.RemoteViews;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class ClockWidgetProvider extends AppWidgetProvider {
    public static final String ACTION_AUTO_UPDATE = "lol.blik.widget.clock.ACTION_WIDGET_CLOCK_UPDATE";

    @Override
    public void onUpdate(Context context, AppWidgetManager appWidgetManager, int[] appWidgetIds) {
        for (int id : appWidgetIds) updateAppWidget(context, appWidgetManager, id);
        scheduleNextUpdate(context);
    }
    @Override
    public void onReceive(Context context, Intent intent) {
        super.onReceive(context, intent);
        String a = intent.getAction();
        if (ACTION_AUTO_UPDATE.equals(a) || Intent.ACTION_TIME_TICK.equals(a) || Intent.ACTION_TIME_CHANGED.equals(a)) {
            AppWidgetManager mgr = AppWidgetManager.getInstance(context);
            for (int id : mgr.getAppWidgetIds(new ComponentName(context, ClockWidgetProvider.class))) updateAppWidget(context, mgr, id);
            scheduleNextUpdate(context);
        }
    }

    static void updateAppWidget(Context ctx, AppWidgetManager mgr, int id) {
        RemoteViews v = new RemoteViews(ctx.getPackageName(), R.layout.widget_layout);
        Date now = new Date();
        v.setTextViewText(R.id.widget_time, new SimpleDateFormat("HH:mm", Locale.getDefault()).format(now));
        String d = new SimpleDateFormat("EEEE, d MMMM", new Locale("ru")).format(now);
        v.setTextViewText(R.id.widget_date, d.length() > 0 ? Character.toUpperCase(d.charAt(0)) + d.substring(1) : d);
        Intent li = ctx.getPackageManager().getLaunchIntentForPackage(ctx.getPackageName());
        if (li != null) {
            int f = Build.VERSION.SDK_INT >= 23 ? (PendingIntent.FLAG_UPDATE_CURRENT | 0x04000000) : PendingIntent.FLAG_UPDATE_CURRENT;
            v.setOnClickPendingIntent(R.id.widget_root, PendingIntent.getActivity(ctx, 0, li, f));
        }
        mgr.updateAppWidget(id, v);
    }

    private static void scheduleNextUpdate(Context ctx) {
        AlarmManager am = (AlarmManager) ctx.getSystemService(Context.ALARM_SERVICE);
        if (am == null) return;
        Intent i = new Intent(ctx, ClockWidgetProvider.class).setAction(ACTION_AUTO_UPDATE);
        int f = Build.VERSION.SDK_INT >= 23 ? (PendingIntent.FLAG_UPDATE_CURRENT | 0x04000000) : PendingIntent.FLAG_UPDATE_CURRENT;
        PendingIntent pi = PendingIntent.getBroadcast(ctx, 101, i, f);
        long now = System.currentTimeMillis();
        long next = now + (60000 - (now % 60000));
        if (Build.VERSION.SDK_INT >= 23) am.setExactAndAllowWhileIdle(AlarmManager.RTC, next, pi);
        else am.setExact(AlarmManager.RTC, next, pi);
    }
}