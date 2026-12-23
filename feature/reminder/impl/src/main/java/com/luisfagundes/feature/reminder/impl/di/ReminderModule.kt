package com.luisfagundes.feature.reminder.impl.di

import com.luisfagundes.feature.reminder.api.schedule.ReminderScheduler
import com.luisfagundes.feature.reminder.impl.data.schedule.WorkManagerReminderScheduler
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
internal abstract class ReminderModule {

    @Binds
    abstract fun bindReminderScheduler(impl: WorkManagerReminderScheduler): ReminderScheduler
}
