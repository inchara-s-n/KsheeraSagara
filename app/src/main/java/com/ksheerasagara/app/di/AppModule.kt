package com.ksheerasagara.app.di

import android.content.Context
import androidx.room.Room
import com.ksheerasagara.app.data.local.AppDatabase
import com.ksheerasagara.app.data.preferences.PreferencesRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides
    @Singleton
    fun database(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "ksheera_sagara.db").build()

    @Provides
    @Singleton
    fun preferencesRepository(@ApplicationContext context: Context): PreferencesRepository =
        PreferencesRepository(context)

    @Provides fun cowDao(db: AppDatabase) = db.cowDao()
    @Provides fun incomeDao(db: AppDatabase) = db.incomeDao()
    @Provides fun expenseDao(db: AppDatabase) = db.expenseDao()
}
