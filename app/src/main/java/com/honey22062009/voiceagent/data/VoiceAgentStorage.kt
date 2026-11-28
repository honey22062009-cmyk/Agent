package com.honey22062009.voiceagent.data

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "action_audit")
data class ActionAuditEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "action_type")
    val actionType: String,
    @ColumnInfo(name = "outcome")
    val outcome: String,
    @ColumnInfo(name = "created_at_epoch_ms")
    val createdAtEpochMs: Long = System.currentTimeMillis()
)

@Dao
interface ActionAuditDao {
    @Query("SELECT * FROM action_audit ORDER BY created_at_epoch_ms DESC LIMIT 100")
    fun observeRecent(): Flow<List<ActionAuditEntity>>

    @Insert
    suspend fun insert(entry: ActionAuditEntity): Long

    @Query("DELETE FROM action_audit WHERE created_at_epoch_ms < :cutoffEpochMs")
    suspend fun deleteOlderThan(cutoffEpochMs: Long): Int
}

@Database(
    entities = [ActionAuditEntity::class],
    version = 1,
    exportSchema = true
)
abstract class VoiceAgentDatabase : RoomDatabase() {
    abstract fun actionAuditDao(): ActionAuditDao
}
