package dev.fbaldhagen.slant.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import dev.fbaldhagen.slant.data.local.dao.GameStatsDao
import dev.fbaldhagen.slant.data.local.dao.SavedGameDao
import dev.fbaldhagen.slant.data.local.entity.GameStatsEntity
import dev.fbaldhagen.slant.data.local.entity.SavedGameEntity

@Database(
    entities = [SavedGameEntity::class, GameStatsEntity::class],
    version = 1,
    exportSchema = true
)
abstract class GameDatabase : RoomDatabase() {
    abstract fun savedGameDao(): SavedGameDao
    abstract fun gameStatsDao(): GameStatsDao

    companion object {
        const val DATABASE_NAME = "slant_puzzle_db"
    }
}