package com.luisfagundes.feature.word.impl.data.schedule

import android.content.Context
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.workDataOf
import com.luisfagundes.core.common.tools.safeRunCatching
import com.luisfagundes.feature.word.impl.domain.model.Reminder
import com.luisfagundes.feature.word.impl.domain.model.ReminderFrequency
import com.luisfagundes.feature.word.impl.domain.model.firstOccurrence
import com.luisfagundes.feature.word.impl.domain.schedule.ReminderScheduler
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Duration
import java.time.Instant
import java.time.LocalTime
import java.time.ZonedDateTime
import java.util.Locale
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import kotlinx.coroutines.flow.first

internal class WorkManagerReminderScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
) : ReminderScheduler {

    override fun schedule(word: String, frequency: ReminderFrequency, time: LocalTime) {
        val request = PeriodicWorkRequestBuilder<ReminderWorker>(frequency.days, TimeUnit.DAYS)
            .setInitialDelay(initialDelay(frequency, time))
            .setInputData(workDataOf(ReminderWorker.KEY_WORD to word))
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            workName(word),
            ExistingPeriodicWorkPolicy.CANCEL_AND_REENQUEUE,
            request,
        )
    }

    override fun cancel(word: String) {
        WorkManager.getInstance(context).cancelUniqueWork(workName(word))
    }

    private fun workName(word: String) = WORK_NAME_PREFIX + word.trim().lowercase(Locale.ROOT)

    override suspend fun nextRun(word: String): Instant? = safeRunCatching {
        WorkManager.getInstance(context)
            .getWorkInfosForUniqueWorkFlow(workName(word))
            .first()
            .firstOrNull { it.state == WorkInfo.State.ENQUEUED }
            ?.nextScheduleTimeMillis
            ?.takeIf { it != Long.MAX_VALUE }
            ?.let(Instant::ofEpochMilli)
    }.getOrNull()

    private fun initialDelay(
        frequency: ReminderFrequency,
        time: LocalTime,
        now: ZonedDateTime = ZonedDateTime.now(),
    ): Duration = Duration.between(now, Reminder(frequency, time).firstOccurrence(now))

    private companion object {
        const val WORK_NAME_PREFIX = "word_reminder_"
    }
}
