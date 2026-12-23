package com.luisfagundes.core.dictionary.di

import android.content.Context
import androidx.room.Room
import com.luisfagundes.core.dictionary.data.local.DictionaryDao
import com.luisfagundes.core.dictionary.data.local.DictionaryDatabase
import com.luisfagundes.core.dictionary.data.local.ReviewDao
import com.luisfagundes.core.dictionary.data.local.SavedWordDao
import com.luisfagundes.core.dictionary.data.remote.DictionaryApi
import com.luisfagundes.core.dictionary.data.repository.DictionaryRepositoryImpl
import com.luisfagundes.core.dictionary.data.repository.ReviewRepositoryImpl
import com.luisfagundes.core.dictionary.data.repository.SavedWordRepositoryImpl
import com.luisfagundes.core.dictionary.domain.repository.DictionaryRepository
import com.luisfagundes.core.dictionary.domain.repository.ReviewRepository
import com.luisfagundes.core.dictionary.domain.repository.SavedWordRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory

@Module
@InstallIn(SingletonComponent::class)
internal abstract class DictionaryDataBindsModule {

    @Binds
    abstract fun bindDictionaryRepository(impl: DictionaryRepositoryImpl): DictionaryRepository

    @Binds
    abstract fun bindSavedWordRepository(impl: SavedWordRepositoryImpl): SavedWordRepository

    @Binds
    abstract fun bindReviewRepository(impl: ReviewRepositoryImpl): ReviewRepository
}

@Module
@InstallIn(SingletonComponent::class)
internal object DictionaryDataProvidesModule {

    @Provides
    @Singleton
    fun provideDictionaryJson(): Json = Json { ignoreUnknownKeys = true }

    @Provides
    @Singleton
    fun provideDictionaryDatabase(@ApplicationContext context: Context): DictionaryDatabase =
        Room.databaseBuilder(context, DictionaryDatabase::class.java, DictionaryDatabase.NAME)
            .addMigrations(
                DictionaryDatabase.MIGRATION_1_2,
                DictionaryDatabase.MIGRATION_2_3,
                DictionaryDatabase.MIGRATION_3_4,
                DictionaryDatabase.MIGRATION_4_5,
            )
            .build()

    @Provides
    fun provideDictionaryDao(database: DictionaryDatabase): DictionaryDao = database.dictionaryDao()

    @Provides
    fun provideSavedWordDao(database: DictionaryDatabase): SavedWordDao = database.savedWordDao()

    @Provides
    fun provideReviewDao(database: DictionaryDatabase): ReviewDao = database.reviewDao()

    @Provides
    @Singleton
    fun provideDictionaryApi(json: Json): DictionaryApi = Retrofit.Builder()
        .baseUrl(DictionaryApi.BASE_URL)
        .client(OkHttpClient())
        .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
        .build()
        .create(DictionaryApi::class.java)
}
