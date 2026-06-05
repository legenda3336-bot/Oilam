package com.example.data.db

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Update
import com.example.data.model.ChatMessage
import com.example.data.model.ConsentLog
import com.example.data.model.FamilyMember
import com.example.data.model.FamilyZone
import com.example.data.model.LocationLog
import com.example.data.model.SosAlert
import com.example.data.model.AiReport
import kotlinx.coroutines.flow.Flow

@Dao
interface FamilyDao {
    // Family members queries
    @Query("SELECT * FROM family_members ORDER BY role DESC, name ASC")
    fun getAllMembers(): Flow<List<FamilyMember>>

    @Query("SELECT * FROM family_members WHERE id = :id")
    suspend fun getMemberById(id: String): FamilyMember?

    @Query("SELECT * FROM family_members")
    suspend fun getAllMembersSync(): List<FamilyMember>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMember(member: FamilyMember)

    @Update
    suspend fun updateMember(member: FamilyMember)

    @Query("DELETE FROM family_members WHERE id = :id")
    suspend fun deleteMemberById(id: String)

    // Geofencing queries
    @Query("SELECT * FROM family_zones ORDER BY id DESC")
    fun getAllZones(): Flow<List<FamilyZone>>

    @Query("SELECT * FROM family_zones")
    suspend fun getAllZonesSync(): List<FamilyZone>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertZone(zone: FamilyZone)

    @Query("DELETE FROM family_zones WHERE id = :id")
    suspend fun deleteZoneById(id: Long)

    // Location Logs (Tracking / History)
    @Query("SELECT * FROM location_logs WHERE memberId = :memberId ORDER BY timestamp DESC LIMIT 40")
    fun getLocationLogsForMember(memberId: String): Flow<List<LocationLog>>

    @Query("SELECT * FROM location_logs ORDER BY timestamp DESC LIMIT 100")
    fun getAllLocationLogs(): Flow<List<LocationLog>>

    @Query("SELECT * FROM location_logs")
    suspend fun getAllLocationLogsSync(): List<LocationLog>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLocationLog(log: LocationLog)

    @Query("DELETE FROM location_logs WHERE memberId = :memberId")
    suspend fun clearLocationLogsForMember(memberId: String)

    // SOS Alerts
    @Query("SELECT * FROM sos_alerts ORDER BY timestamp DESC")
    fun getSosAlerts(): Flow<List<SosAlert>>

    @Query("SELECT * FROM sos_alerts")
    suspend fun getSosAlertsSync(): List<SosAlert>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSosAlert(alert: SosAlert)

    @Update
    suspend fun updateSosAlert(alert: SosAlert)

    @Query("UPDATE sos_alerts SET status = 'RESOLVED', resolvedBy = :resolvedBy, resolvedTimestamp = :timestamp WHERE id = :id")
    suspend fun resolveSosAlert(id: Long, resolvedBy: String, timestamp: Long)

    // Chat
    @Query("SELECT * FROM chat_messages ORDER BY timestamp ASC LIMIT 200")
    fun getChatMessages(): Flow<List<ChatMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertChatMessage(message: ChatMessage)

    // Consent Request Logs
    @Query("SELECT * FROM consent_logs ORDER BY timestamp DESC")
    fun getConsentLogs(): Flow<List<ConsentLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertConsentLog(log: ConsentLog)

    @Query("UPDATE consent_logs SET status = :status WHERE id = :id")
    suspend fun updateConsentStatus(id: Long, status: String)

    // AI Reports
    @Query("SELECT * FROM ai_reports ORDER BY timestamp DESC")
    fun getAiReports(): Flow<List<AiReport>>

    @Query("SELECT * FROM ai_reports WHERE targetMemberId = :memberId ORDER BY timestamp DESC LIMIT 20")
    fun getAiReportsForMember(memberId: String): Flow<List<AiReport>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAiReport(report: AiReport)
}

@Database(
    entities = [
        FamilyMember::class,
        FamilyZone::class,
        LocationLog::class,
        SosAlert::class,
        ChatMessage::class,
        ConsentLog::class,
        AiReport::class
    ],
    version = 1,
    exportSchema = false
)
abstract class FamilyDatabase : RoomDatabase() {
    abstract fun familyDao(): FamilyDao
}
