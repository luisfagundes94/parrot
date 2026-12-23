package com.luisfagundes.feature.reminder.impl.data.notifier

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.net.toUri
import com.luisfagundes.core.dictionary.domain.model.SavedWord
import com.luisfagundes.feature.reminder.impl.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

private const val CHANNEL_ID = "word_reminders"

internal class ReminderNotifier @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    fun show(word: SavedWord): Boolean {
        val manager = NotificationManagerCompat.from(context)
        if (!manager.areNotificationsEnabled()) return false

        manager.createNotificationChannel(
            NotificationChannelCompat.Builder(CHANNEL_ID, NotificationManagerCompat.IMPORTANCE_DEFAULT)
                .setName(context.getString(R.string.word_reminders))
                .build()
        )

        val wordUri = "parrot://word/${Uri.encode(word.text)}".toUri()
        val intent = Intent(Intent.ACTION_VIEW, wordUri)
            .setPackage(context.packageName)
        val pendingIntent = PendingIntent.getActivity(
            context, 0, intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val stopIntent = PendingIntent.getBroadcast(
            context, 0, Intent(context, StopReminderReceiver::class.java).setData(wordUri),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_parrot)
            .setContentTitle(word.text)
            .setContentText(word.definition)
            .setContentIntent(pendingIntent)
            .addAction(0, context.getString(R.string.i_learned_it), stopIntent)
            .setAutoCancel(true)
            .build()

        return try {
            manager.notify(word.text.hashCode(), notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }
}