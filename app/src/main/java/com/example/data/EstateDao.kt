package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface EstateDao {
    // Quests: Penalty quests pinned first, then active, then completed
    @Query("SELECT * FROM quests ORDER BY isCompleted ASC, isPenalty DESC, isBoss DESC, createdAtMillis DESC")
    fun observeAllQuests(): Flow<List<QuestEntity>>

    @Query("SELECT * FROM quests")
    suspend fun getAllQuestsOnce(): List<QuestEntity>

    @Query("SELECT * FROM quests WHERE id = :questId LIMIT 1")
    suspend fun getQuestById(questId: Long): QuestEntity?

    @Query("SELECT COUNT(*) FROM quests WHERE isPenalty = 1 AND isCompleted = 0")
    suspend fun countActivePenaltyQuests(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuest(quest: QuestEntity): Long

    @Update
    suspend fun updateQuest(quest: QuestEntity)

    @Query("DELETE FROM quests WHERE id = :questId")
    suspend fun deleteQuestById(questId: Long)

    // Host Profile
    @Query("SELECT * FROM host_profile WHERE id = 1 LIMIT 1")
    fun observeHostProfile(): Flow<HostProfileEntity?>

    @Query("SELECT * FROM host_profile WHERE id = 1 LIMIT 1")
    suspend fun getHostProfileOnce(): HostProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHostProfile(profile: HostProfileEntity)

    // Memes
    @Query("SELECT * FROM memes ORDER BY isBuiltIn ASC, createdAtMillis DESC")
    fun observeAllMemes(): Flow<List<CustomMemeEntity>>

    @Query("SELECT * FROM memes WHERE trigger = :trigger")
    suspend fun getMemesByTrigger(trigger: String): List<CustomMemeEntity>

    @Query("SELECT COUNT(*) FROM memes WHERE isBuiltIn = 1")
    suspend fun countBuiltInMemes(): Int

    @Query("SELECT * FROM memes WHERE isBuiltIn = 1")
    suspend fun getBuiltInMemes(): List<CustomMemeEntity>

    @Query("DELETE FROM memes WHERE isBuiltIn = 1")
    suspend fun deleteBuiltInMemes()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMeme(meme: CustomMemeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMemes(memes: List<CustomMemeEntity>)

    @Query("DELETE FROM memes WHERE id = :memeId AND isBuiltIn = 0")
    suspend fun deleteCustomMeme(memeId: Long)

    // Roast Logs
    @Query("SELECT * FROM roast_logs ORDER BY timestampMillis DESC LIMIT 60")
    fun observeRoastLogs(): Flow<List<RoastLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRoastLog(log: RoastLogEntity): Long

    @Query("DELETE FROM roast_logs")
    suspend fun clearRoastLogs()
}
