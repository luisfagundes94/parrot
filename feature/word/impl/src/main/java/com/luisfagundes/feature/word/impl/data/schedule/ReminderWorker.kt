package com.luisfagundes.feature.word.impl.data.schedule

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.luisfagundes.core.dictionary.domain.repository.SavedWordRepository
import com.luisfagundes.feature.word.impl.data.notifier.ReminderNotifier
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject

@HiltWorker
internal class ReminderWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted params: WorkerParameters,
    private val words: SavedWordRepository,
    private val notifier: ReminderNotifier,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val text = inputData.getString(KEY_WORD) ?: return stop()
        val word = words.getSavedWord(text).getOrElse { return Result.retry() }
        // The word may have been removed from the saved screen since the reminder was set.
        if (word?.reminder == null) return stop()
        notifier.show(word)
        return Result.success()
    }

    private fun stop(): Result {
        WorkManager.getInstance(applicationContext).cancelWorkById(id)
        return Result.success()
    }

    companion object {
        const val KEY_WORD = "word"
    }
}
