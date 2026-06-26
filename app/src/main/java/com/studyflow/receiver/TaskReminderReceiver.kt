package com.studyflow.receiver

import android.Manifest
import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import com.studyflow.R
import com.studyflow.notification.NotificationHelper
import android.util.Log

class TaskReminderReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent,

    ) {
        Log.d(
            "STUDYFLOW",
            "Receiver terpanggil"
        )

        val title =
            intent.getStringExtra("title")
                ?: "Tugas"

        val notification =
            NotificationCompat.Builder(
                context,
                NotificationHelper.CHANNEL_ID
            )
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("StudyFlow")
                .setContentText(
                    "Deadline tugas: $title"
                )
                .setPriority(
                    NotificationCompat.PRIORITY_HIGH
                )
                .build()

        val manager =
            context.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager

        if (
            ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            )
            == android.content.pm.PackageManager.PERMISSION_GRANTED
        ) {
            manager.notify(
                System.currentTimeMillis().toInt(),
                notification
            )
        }
    }
}