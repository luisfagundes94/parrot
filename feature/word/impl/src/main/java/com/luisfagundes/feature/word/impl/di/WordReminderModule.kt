package com.luisfagundes.feature.word.impl.di

import com.luisfagundes.feature.word.impl.data.schedule.WorkManagerReminderScheduler
import com.luisfagundes.feature.word.impl.domain.schedule.ReminderScheduler
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import java.time.Clock

@Module
@InstallIn(SingletonComponent::class)
internal abstract class WordReminderModule {

    @Binds
    abstract fun bindReminderScheduler(impl: WorkManagerReminderScheduler): ReminderScheduler

    companion object {
        @Provides
        fun provideClock(): Clock = Clock.systemDefaultZone()
    }
}
