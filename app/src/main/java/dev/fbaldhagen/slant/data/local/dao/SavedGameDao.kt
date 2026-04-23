package dev.fbaldhagen.slant.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import dev.fbaldhagen.slant.data.local.entity.SavedGameEntity

@Dao
interface SavedGameDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun saveGame(game: SavedGameEntity)

    @Query("SELECT * FROM saved_games WHERE id = 1")
    suspend fun loadGame(): SavedGameEntity?

    @Query("DELETE FROM saved_games WHERE id = 1")
    suspend fun deleteSavedGame()

    @Query("SELECT EXISTS(SELECT 1 FROM saved_games WHERE id = 1)")
    suspend fun hasSavedGame(): Boolean
}