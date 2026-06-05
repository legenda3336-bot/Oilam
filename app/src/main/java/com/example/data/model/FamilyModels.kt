package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.squareup.moshi.JsonClass

@Entity(tableName = "family_members")
@JsonClass(generateAdapter = true)
data class FamilyMember(
    @PrimaryKey val id: String,
    val name: String,
    val role: String, // "PARENT", "CHILD", "ELDERLY"
    val avatarUrl: String, // Emoji or icon name
    val latitude: Double,
    val longitude: Double,
    val speedPoints: Float = 0f,
    val heading: Float = 0f,
    val batteryLevel: Int,
    val isCharging: Boolean,
    val isOnline: Boolean,
    val lastActive: Long,
    val safetyScore: Int = 100, // Calculated dynamically
    val phone: String = ""
)

@Entity(tableName = "family_zones")
@JsonClass(generateAdapter = true)
data class FamilyZone(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val type: String, // "HOME", "SCHOOL", "SAFE", "DANGER", "WORK"
    val latitude: Double,
    val longitude: Double,
    val radiusMeters: Double,
    val alertOnArrival: Boolean = true,
    val alertOnDeparture: Boolean = true,
    val lastTriggeredByMemberId: String? = null
)

@Entity(tableName = "location_logs")
@JsonClass(generateAdapter = true)
data class LocationLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val memberId: String,
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long,
    val activityType: String, // "STILL", "WALKING", "RUNNING", "DRIVING"
    val speedKmh: Double = 0.0,
    val triggeringZoneId: Long? = null,
    val triggerAction: String? = null // "ARRIVAL", "DEPARTURE", "NONE"
)

@Entity(tableName = "sos_alerts")
@JsonClass(generateAdapter = true)
data class SosAlert(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val senderId: String,
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long,
    val message: String,
    val status: String, // "ACTIVE", "RESOLVED"
    val resolvedBy: String? = null,
    val resolvedTimestamp: Long? = null
)

@Entity(tableName = "chat_messages")
@JsonClass(generateAdapter = true)
data class ChatMessage(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val senderId: String,
    val senderName: String,
    val message: String,
    val timestamp: Long,
    val isAnnouncement: Boolean = false,
    val isSafeSignal: Boolean = false
)

@Entity(tableName = "consent_logs")
@JsonClass(generateAdapter = true)
data class ConsentLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val featureType: String, // "CAMERA", "MICROPHONE", "SCREEN_SHARE", "GEOLOCATION"
    val requestedByMemberId: String,
    val targetMemberId: String,
    val status: String, // "PENDING", "APPROVED", "DENIED", "EXPIRED"
    val timestamp: Long,
    val details: String = ""
)

@Entity(tableName = "ai_reports")
@JsonClass(generateAdapter = true)
data class AiReport(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val reportType: String, // "DAILY", "WEEKLY", "MONTHLY"
    val targetMemberId: String,
    val analysisText: String,
    val dangerScore: Int, // 0 to 100
    val riskFactors: String, // Separated string
    val recommendations: String, // Separated string
    val timestamp: Long
)
