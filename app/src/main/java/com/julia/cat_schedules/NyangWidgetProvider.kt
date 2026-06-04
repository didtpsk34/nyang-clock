package com.julia.cat_schedules

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.widget.RemoteViews
import java.util.Calendar
import android.app.PendingIntent
import android.content.Intent

class NyangWidgetProvider : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray
    ) {
        for (appWidgetId in appWidgetIds) {

            val views = RemoteViews(
                context.packageName,
                R.layout.widget_nyang
            )
            val intent = Intent(
                context,
                MainActivity::class.java
            )

            val pendingIntent = PendingIntent.getActivity(
                context,
                0,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )

            views.setOnClickPendingIntent(
                R.id.widgetRoot,
                pendingIntent
            )

            views.setTextViewText(
                R.id.widgetTitle,
                "리아의 냥생활시계"
            )

            views.setTextViewText(
                R.id.widgetContent,
                getTodayScheduleText(context)
            )

            appWidgetManager.updateAppWidget(
                appWidgetId,
                views
            )
        }
    }
}

fun getTodayScheduleText(context: Context): String {
    val todayDay = getTodayDay()

    val plans = loadWidgetPlans(context)
        .filter { it.day == todayDay }
        .sortedBy { it.startHour }

    if (plans.isEmpty()) {
        return "오늘 일정이 없어요 🐾"
    }

    return plans.joinToString("\n") {
        "${formatWidgetTime(it.startHour)} ${it.title}"
    }
}

fun getTodayDay(): String {
    val calendar = Calendar.getInstance()

    return when (calendar.get(Calendar.DAY_OF_WEEK)) {
        Calendar.MONDAY -> "월"
        Calendar.TUESDAY -> "화"
        Calendar.WEDNESDAY -> "수"
        Calendar.THURSDAY -> "목"
        Calendar.FRIDAY -> "금"
        Calendar.SATURDAY -> "토"
        else -> "일"
    }
}

fun loadWidgetPlans(context: Context): List<WidgetPlan> {
    val prefs = context.getSharedPreferences(
        "nyang_plans",
        Context.MODE_PRIVATE
    )

    val text = prefs.getString("plans", "") ?: ""

    if (text.isBlank()) {
        return emptyList()
    }

    return text.split("|").mapNotNull { item ->
        val parts = item.split(",")

        if (parts.size < 5) {
            return@mapNotNull null
        }

        WidgetPlan(
            day = parts[1],
            title = parts[2],
            startHour = parts[3].toFloat()
        )
    }
}

data class WidgetPlan(
    val day: String,
    val title: String,
    val startHour: Float
)

fun formatWidgetTime(time: Float): String {
    val hour = time.toInt()
    val minute = ((time - hour) * 60).toInt()
    return "%02d:%02d".format(hour, minute)
}