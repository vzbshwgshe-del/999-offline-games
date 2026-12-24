package com.example.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "game_records")
data class GameRecord(
    @PrimaryKey val gameId: String,
    val bestScore: Int = 0,
    val playCount: Int = 0,
    val winCount: Int = 0,
    val isFavorite: Boolean = false,
    val lastPlayedAt: Long = 0L
)

@Dao
interface GameRecordDao {
    @Query("SELECT * FROM game_records")
    fun observeAll(): Flow<List<GameRecord>>

    @Query("SELECT * FROM game_records WHERE gameId = :gameId LIMIT 1")
    suspend fun getById(gameId: String): GameRecord?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(record: GameRecord)

    @Query("DELETE FROM game_records")
    suspend fun clearAll()
}

@Database(entities = [GameRecord::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun gameRecordDao(): GameRecordDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "offline_games.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
