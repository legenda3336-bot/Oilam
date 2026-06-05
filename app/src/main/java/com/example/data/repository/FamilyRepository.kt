package com.example.data.repository

import com.example.data.db.FamilyDao
import com.example.data.model.ChatMessage
import com.example.data.model.ConsentLog
import com.example.data.model.FamilyMember
import com.example.data.model.FamilyZone
import com.example.data.model.LocationLog
import com.example.data.model.SosAlert
import com.example.data.model.AiReport
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class FamilyRepository(private val familyDao: FamilyDao) {

    // Member flows & actions
    val allMembers: Flow<List<FamilyMember>> = familyDao.getAllMembers()

    suspend fun getMemberById(id: String): FamilyMember? = withContext(Dispatchers.IO) {
        familyDao.getMemberById(id)
    }

    suspend fun getAllMembersSync(): List<FamilyMember> = withContext(Dispatchers.IO) {
        familyDao.getAllMembersSync()
    }

    suspend fun insertMember(member: FamilyMember) = withContext(Dispatchers.IO) {
        familyDao.insertMember(member)
    }

    suspend fun updateMember(member: FamilyMember) = withContext(Dispatchers.IO) {
        familyDao.updateMember(member)
    }

    suspend fun deleteMemberById(id: String) = withContext(Dispatchers.IO) {
        familyDao.deleteMemberById(id)
    }

    // Geofencing flows & actions
    val allZones: Flow<List<FamilyZone>> = familyDao.getAllZones()

    suspend fun getAllZonesSync(): List<FamilyZone> = withContext(Dispatchers.IO) {
        familyDao.getAllZonesSync()
    }

    suspend fun insertZone(zone: FamilyZone) = withContext(Dispatchers.IO) {
        familyDao.insertZone(zone)
    }

    suspend fun deleteZoneById(id: Long) = withContext(Dispatchers.IO) {
        familyDao.deleteZoneById(id)
    }

    // Location Logs flow & actions
    val allLocationLogs: Flow<List<LocationLog>> = familyDao.getAllLocationLogs()

    fun getLocationLogsForMember(memberId: String): Flow<List<LocationLog>> {
        return familyDao.getLocationLogsForMember(memberId)
    }

    suspend fun getAllLocationLogsSync(): List<LocationLog> = withContext(Dispatchers.IO) {
        familyDao.getAllLocationLogsSync()
    }

    suspend fun insertLocationLog(log: LocationLog) = withContext(Dispatchers.IO) {
        familyDao.insertLocationLog(log)
    }

    suspend fun clearLocationLogsForMember(memberId: String) = withContext(Dispatchers.IO) {
        familyDao.clearLocationLogsForMember(memberId)
    }

    // SOS Alerts flow & actions
    val sosAlerts: Flow<List<SosAlert>> = familyDao.getSosAlerts()

    suspend fun getSosAlertsSync(): List<SosAlert> = withContext(Dispatchers.IO) {
        familyDao.getSosAlertsSync()
    }

    suspend fun insertSosAlert(alert: SosAlert) = withContext(Dispatchers.IO) {
        familyDao.insertSosAlert(alert)
    }

    suspend fun updateSosAlert(alert: SosAlert) = withContext(Dispatchers.IO) {
        familyDao.updateSosAlert(alert)
    }

    suspend fun resolveSosAlert(id: Long, resolvedBy: String, timestamp: Long) = withContext(Dispatchers.IO) {
        familyDao.resolveSosAlert(id, resolvedBy, timestamp)
    }

    // Chat flows & actions
    val chatMessages: Flow<List<ChatMessage>> = familyDao.getChatMessages()

    suspend fun insertChatMessage(message: ChatMessage) = withContext(Dispatchers.IO) {
        familyDao.insertChatMessage(message)
    }

    // Consent logs flow & actions
    val consentLogs: Flow<List<ConsentLog>> = familyDao.getConsentLogs()

    suspend fun insertConsentLog(log: ConsentLog) = withContext(Dispatchers.IO) {
        familyDao.insertConsentLog(log)
    }

    suspend fun updateConsentStatus(id: Long, status: String) = withContext(Dispatchers.IO) {
        familyDao.updateConsentStatus(id, status)
    }

    // AI Reports flows & actions
    val aiReports: Flow<List<AiReport>> = familyDao.getAiReports()

    fun getAiReportsForMember(memberId: String): Flow<List<AiReport>> {
        return familyDao.getAiReportsForMember(memberId)
    }

    suspend fun insertAiReport(report: AiReport) = withContext(Dispatchers.IO) {
        familyDao.insertAiReport(report)
    }
}
