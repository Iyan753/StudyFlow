package com.studyflow.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.studyflow.receiver.TaskReminderReceiver
import android.util.Log

object AlarmScheduler {

    fun scheduleReminder(
        context: Context,
        title: String,
        triggerAtMillis: Long
    ) {

        val intent = Intent(
            context,
            TaskReminderReceiver::class.java
        )

        intent.putExtra(
            "title",
            title
        )

        val pendingIntent =
            PendingIntent.getBroadcast(
                context,
                title.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or
                        PendingIntent.FLAG_IMMUTABLE
            )

        val alarmManager =
            context.getSystemService(
                Context.ALARM_SERVICE
            ) as AlarmManager
        Log.d(
            "STUDYFLOW",
            "Alarm dibuat: $title | $triggerAtMillis"
        )

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            triggerAtMillis,
            pendingIntent
        )
    }
}