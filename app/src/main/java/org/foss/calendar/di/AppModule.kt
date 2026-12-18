package org.foss.calendar.di

import android.content.Context
import androidx.room.Room
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import org.foss.calendar.data.local.CalendarDatabase
import org.foss.calendar.data.local.EventDao
import org.foss.calendar.data.repository.EventRepositoryImpl
import org.foss.calendar.domain.repository.EventRepository
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideCalendarDatabase(
        @ApplicationContext context: Context
    ): CalendarDatabase = Room.databaseBuilder(
        context,
        CalendarDatabase::class.java,
        CalendarDatabase.DATABASE_NAME
    ).build()

    @Provides
    @Singleton
    fun provideEventDao(database: CalendarDatabase): EventDao = database.eventDao()
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindEventRepository(impl: EventRepositoryImpl): EventRepository
}
