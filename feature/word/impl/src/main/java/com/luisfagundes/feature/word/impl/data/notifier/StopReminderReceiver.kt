package com.luisfagundes.feature.word.impl.data.notifier

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationManagerCompat
import com.luisfagundes.feature.word.impl.domain.usecase.StopWordReminderUseCase
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@AndroidEntryPoint
internal class StopReminderReceiver : BroadcastReceiver() {
    @Inject
    lateinit var stopWordReminder: StopWordReminderUseCase

    override fun onReceive(context: Context, intent: Intent) {
        val word = intent.data?.lastPathSegment ?: return
        val pendingResult = goAsync()
        CoroutineScope(Dispatchers.IO).launch {
            try {
                // On failure the notification stays, so the action can be tapped again.
                stopWordReminder(word).onSuccess {
                    NotificationManagerCompat.from(context).cancel(word.hashCode())
                }
            } finally {
                pendingResult.finish()
            }
        }
    }
}
