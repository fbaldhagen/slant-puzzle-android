package dev.fbaldhagen.slant.di

import android.content.Context
import androidx.room.Room
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import dev.fbaldhagen.slant.data.local.GameDatabase
import dev.fbaldhagen.slant.data.local.dao.GameStatsDao
import dev.fbaldhagen.slant.data.local.dao.SavedGameDao
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): GameDatabase {
        return Room.databaseBuilder(
            context,
            GameDatabase::class.java,
            GameDatabase.DATABASE_NAME
        ).build()
    }

    @Provides
    fun provideSavedGameDao(database: GameDatabase): SavedGameDao {
        return database.savedGameDao()
    }

    @Provides
    fun provideGameStatsDao(database: GameDatabase): GameStatsDao {
        return database.gameStatsDao()
    }
}