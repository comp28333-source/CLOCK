package lol.blik.widget.zap;

import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetProvider;
import android.content.Context;
import android.widget.RemoteViews;

public class ZapProvider extends AppWidgetProvider {
    @Override
    public void onUpdate(Context context, AppWidgetManager mgr, int[] ids) {
        for (int id : ids) {
            RemoteViews v = new RemoteViews(context.getPackageName(), R.layout.widget_layout);
            v.setTextViewText(R.id.widget_note_text, "Купить молоко, забрать посылку, сделать бэкап сервера...");
            mgr.updateAppWidget(id, v);
        }
    }
}