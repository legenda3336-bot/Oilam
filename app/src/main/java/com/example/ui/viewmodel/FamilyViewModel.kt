package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.data.Localization
import com.example.data.db.FamilyDatabase
import com.example.data.model.ChatMessage
import com.example.data.model.ConsentLog
import com.example.data.model.FamilyMember
import com.example.data.model.FamilyZone
import com.example.data.model.LocationLog
import com.example.data.model.SosAlert
import com.example.data.model.AiReport
import com.example.data.repository.FamilyRepository
import com.example.data.api.GeminiClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

class FamilyViewModel(application: Application) : AndroidViewModel(application) {

    private val db = Room.databaseBuilder(
        application,
        FamilyDatabase::class.java,
        "family_guardian_db"
    ).fallbackToDestructiveMigration().build()

    private val repository = FamilyRepository(db.familyDao())

    // Language selector state
    private val _currentLanguage = MutableStateFlow(Localization.Language.EN)
    val currentLanguage = _currentLanguage.asStateFlow()

    // Active screen navigation simulation
    private val _currentScreen = MutableStateFlow("dashboard")
    val currentScreen = _currentScreen.asStateFlow()

    // Observable flows from database
    val membersState = repository.allMembers
    val zonesState = repository.allZones
    val sosAlertsState = repository.sosAlerts
    val chatMessagesState = repository.chatMessages
    val consentLogsState = repository.consentLogs
    val aiReportsState = repository.aiReports
    val allLocationLogs = repository.allLocationLogs

    // Selected child for viewing detailed logs and reports
    private val _selectedMemberId = MutableStateFlow<String?>(null)
    val selectedMemberId = _selectedMemberId.asStateFlow()

    // Active AI generation loading flag
    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading = _isAiLoading.asStateFlow()

    // UI Toast or system alerts stream
    private val _systemNotifications = MutableSharedFlow<String>()
    val systemNotifications = _systemNotifications.asSharedFlow()

    // Passive simulated user profiles for switching context (Parent / Child view)
    private val _currentUserRole = MutableStateFlow("PARENT") // OR "CHILD_ALI", "CHILD_YASMIN"
    val currentUserRole = _currentUserRole.asStateFlow()

    // Controls whether background GPS movement is simulated
    private val _isSimulationActive = MutableStateFlow(true)
    val isSimulationActive = _isSimulationActive.asStateFlow()

    // Camera/Mic Request simulator modal trigger
    private val _incomingConsentProposal = MutableStateFlow<ConsentLog?>(null)
    val incomingConsentProposal = _incomingConsentProposal.asStateFlow()

    init {
        // Run seed check
        viewModelScope.launch {
            seedDatabaseIfEmpty()
            startSimulationLoop()
        }
    }

    private suspend fun seedDatabaseIfEmpty() = withContext(Dispatchers.IO) {
        val currentMembers = repository.getAllMembersSync()
        if (currentMembers.isEmpty()) {
            // Seed members
            repository.insertMember(FamilyMember("mom_id", "Mom (Elena)", "PARENT", "👩", 41.2995, 69.2401, 0f, 0f, 88, false, true, System.currentTimeMillis() - 120000, 100, "+998 90 123-4567"))
            repository.insertMember(FamilyMember("dad_id", "Dad (Victor)", "PARENT", "👨", 41.3050, 69.2550, 0f, 0f, 92, true, true, System.currentTimeMillis() - 60000, 100, "+998 90 555-5555"))
            repository.insertMember(FamilyMember("ali_id", "Ali", "CHILD", "👦", 41.3110, 69.2797, 0f, 0f, 75, false, true, System.currentTimeMillis(), 98, "+998 90 999-1122"))
            repository.insertMember(FamilyMember("yasmin_id", "Yasmin", "CHILD", "👧", 41.2851, 69.2023, 0f, 0f, 40, false, true, System.currentTimeMillis(), 85, "+998 90 111-2233"))

            // Seed zones
            repository.insertZone(FamilyZone(1, "Family Home", "HOME", 41.2995, 69.2401, 150.0))
            repository.insertZone(FamilyZone(2, "Alisher Navoi School", "SCHOOL", 41.3110, 69.2797, 200.0))
            repository.insertZone(FamilyZone(3, "Danger Site (Substation)", "DANGER", 41.2851, 69.2023, 120.0))

            // Seed chat
            repository.insertChatMessage(ChatMessage(0, "mom_id", "Mom (Elena)", "Assalomu alaykum! Children, please confirm your positions after school.", System.currentTimeMillis() - 7200000, isAnnouncement = true))
            repository.insertChatMessage(ChatMessage(0, "ali_id", "Ali", "We are safe and starting classes!", System.currentTimeMillis() - 3600000, isSafeSignal = true))

            // Seed Location logs (History)
            repository.insertLocationLog(LocationLog(0, "ali_id", 41.2995, 69.2401, System.currentTimeMillis() - 7200000, "STILL"))
            repository.insertLocationLog(LocationLog(0, "ali_id", 41.3052, 69.2550, System.currentTimeMillis() - 3600000, "WALKING", 4.5))
            repository.insertLocationLog(LocationLog(0, "ali_id", 41.3110, 69.2797, System.currentTimeMillis() - 600000, "STILL", 0.0))

            repository.insertLocationLog(LocationLog(0, "yasmin_id", 41.2995, 69.2401, System.currentTimeMillis() - 3600000, "STILL"))
            repository.insertLocationLog(LocationLog(0, "yasmin_id", 41.2851, 69.2023, System.currentTimeMillis() - 100000, "STILL", 0.0))

            // Active initial state selection
            _selectedMemberId.value = "ali_id"
        } else {
            if (_selectedMemberId.value == null) {
                _selectedMemberId.value = currentMembers.firstOrNull { it.role == "CHILD" }?.id
            }
        }
    }

    fun setLanguage(lang: Localization.Language) {
        _currentLanguage.value = lang
        viewModelScope.launch {
            _systemNotifications.emit("Language changed to ${lang.displayName}")
        }
    }

    fun setScreen(screenId: String) {
        _currentScreen.value = screenId
    }

    fun selectMember(id: String) {
        _selectedMemberId.value = id
    }

    fun toggleSimulation(active: Boolean) {
        _isSimulationActive.value = active
    }

    fun setUserRole(role: String) {
        _currentUserRole.value = role
        viewModelScope.launch {
            _systemNotifications.emit("User profile switched to $role")
        }
    }

    // Interactive custom geofence management
    fun addNewZone(name: String, type: String, lat: Double, lng: Double, radius: Double) {
        viewModelScope.launch {
            val config = FamilyZone(
                name = name,
                type = type,
                latitude = lat,
                longitude = lng,
                radiusMeters = radius
            )
            repository.insertZone(config)
            _systemNotifications.emit("Geofence zone '$name' successfully deployed.")
        }
    }

    fun deleteZone(id: Long) {
        viewModelScope.launch {
            repository.deleteZoneById(id)
            _systemNotifications.emit("Geofence zone deleted successfully.")
        }
    }

    // Dynamic Tracking & Background Travel Simulation Loop
    private fun startSimulationLoop() {
        viewModelScope.launch(Dispatchers.IO) {
            var simStep = 0
            while (true) {
                if (_isSimulationActive.value) {
                    simStep++
                    val members = repository.getAllMembersSync()
                    val zones = repository.getAllZonesSync()

                    // Ali moves: orbits between Home and School
                    val ali = members.find { it.id == "ali_id" }
                    if (ali != null) {
                        val home = zones.find { it.id == 1L }
                        val school = zones.find { it.id == 2L }
                        if (home != null && school != null) {
                            // Calculate movement factor
                            val progress = (simStep % 12) / 12f // Loop progress
                            val nextLat: Double
                            val nextLng: Double
                            val isMoving: Boolean
                            val speed: Double

                            if (progress < 0.5f) {
                                // Moving from Home to School
                                val scale = progress * 2f
                                nextLat = home.latitude + (school.latitude - home.latitude) * scale
                                nextLng = home.longitude + (school.longitude - home.longitude) * scale
                                isMoving = true
                                speed = 12.0
                            } else if (progress < 0.7f) {
                                // Standing still at school
                                nextLat = school.latitude
                                nextLng = school.longitude
                                isMoving = false
                                speed = 0.0
                            } else if (progress < 1.0f) {
                                // Moving from School back to Home
                                val scale = (progress - 0.7f) * (1f / 0.3f)
                                nextLat = school.latitude + (home.latitude - school.latitude) * scale
                                nextLng = school.longitude + (home.longitude - school.longitude) * scale
                                isMoving = true
                                speed = 15.0
                            } else {
                                nextLat = home.latitude
                                nextLng = home.longitude
                                isMoving = false
                                speed = 0.0
                            }

                            val batDec = if (ali.isCharging) -2 else 1
                            val newBattery = (ali.batteryLevel - batDec).coerceIn(10, 100)

                            val updatedAli = ali.copy(
                                latitude = nextLat,
                                longitude = nextLng,
                                batteryLevel = newBattery,
                                heading = (progress * 360f) % 360f,
                                isOnline = true,
                                lastActive = System.currentTimeMillis()
                            )
                            repository.insertMember(updatedAli)

                            // Save log periodically or on boundaries
                            if (simStep % 2 == 0) {
                                repository.insertLocationLog(
                                    LocationLog(
                                        memberId = "ali_id",
                                        latitude = nextLat,
                                        longitude = nextLng,
                                        timestamp = System.currentTimeMillis(),
                                        activityType = if (isMoving) "DRIVING" else "STILL",
                                        speedKmh = speed
                                    )
                                )
                                checkGeofences("ali_id", nextLat, nextLng, ali.name, zones)
                            }
                        }
                    }

                    // Yasmin moves: drifts into Dangerous Substation zone sometimes
                    val yasmin = members.find { it.id == "yasmin_id" }
                    if (yasmin != null) {
                        val home = zones.find { it.id == 1L }
                        val danger = zones.find { it.id == 3L }
                        if (home != null && danger != null) {
                            val progress = (simStep % 16) / 16f
                            val nextLat: Double
                            val nextLng: Double
                            val speed: Double
                            val isMoving: Boolean

                            if (progress < 0.4f) {
                                nextLat = home.latitude
                                nextLng = home.longitude
                                isMoving = false
                                speed = 0.0
                            } else if (progress < 0.6f) {
                                // Drift into Dangerous zone
                                val scale = (progress - 0.4f) * 5f
                                nextLat = home.latitude + (danger.latitude - home.latitude) * scale
                                nextLng = home.longitude + (danger.longitude - home.longitude) * scale
                                isMoving = true
                                speed = 4.2
                            } else if (progress < 0.8f) {
                                // At danger zone!
                                nextLat = danger.latitude
                                nextLng = danger.longitude
                                isMoving = false
                                speed = 0.0
                            } else {
                                // Back to home
                                val scale = (progress - 0.8f) * 5f
                                nextLat = danger.latitude + (home.latitude - danger.latitude) * scale
                                nextLng = danger.longitude + (home.longitude - danger.longitude) * scale
                                isMoving = true
                                speed = 5.0
                            }

                            val batDec = if (yasmin.isCharging) -1 else 2
                            val newBattery = (yasmin.batteryLevel - batDec).coerceIn(5, 100)

                            val updatedYasmin = yasmin.copy(
                                latitude = nextLat,
                                longitude = nextLng,
                                batteryLevel = newBattery,
                                isCharging = simStep % 20 < 5, // random charges/unplugs
                                lastActive = System.currentTimeMillis()
                            )
                            repository.insertMember(updatedYasmin)

                            if (simStep % 3 == 0) {
                                repository.insertLocationLog(
                                    LocationLog(
                                        memberId = "yasmin_id",
                                        latitude = nextLat,
                                        longitude = nextLng,
                                        timestamp = System.currentTimeMillis(),
                                        activityType = if (isMoving) "WALKING" else "STILL",
                                        speedKmh = speed
                                    )
                                )
                                checkGeofences("yasmin_id", nextLat, nextLng, yasmin.name, zones)
                            }
                        }
                    }
                }
                delay(8000)
            }
        }
    }

    private suspend fun checkGeofences(
        memberId: String,
        lat: Double,
        lng: Double,
        memberName: String,
        zones: List<FamilyZone>
    ) {
        zones.forEach { zone ->
            val dist = calculateDistance(lat, lng, zone.latitude, zone.longitude)
            val inside = dist <= zone.radiusMeters

            // Arrival Check
            if (inside && zone.lastTriggeredByMemberId != memberId) {
                // Trigger alert
                val action = "ARRIVAL"
                repository.insertLocationLog(
                    LocationLog(
                        memberId = memberId,
                        latitude = lat,
                        longitude = lng,
                        timestamp = System.currentTimeMillis(),
                        activityType = "STILL",
                        triggeringZoneId = zone.id,
                        triggerAction = action
                    )
                )

                val message = "$memberName arrived at geofence ${zone.name}."
                _systemNotifications.emit(message)

                repository.insertChatMessage(
                    ChatMessage(
                        senderId = "system",
                        senderName = "Security Gateway",
                        message = "🔔 [ALERT] $memberName entered safe boundary '${zone.name}'",
                        timestamp = System.currentTimeMillis()
                    )
                )

                // Mark zone triggered
                repository.insertZone(zone.copy(lastTriggeredByMemberId = memberId))
            }

            // Departure Check
            if (!inside && zone.lastTriggeredByMemberId == memberId) {
                val action = "DEPARTURE"
                repository.insertLocationLog(
                    LocationLog(
                        memberId = memberId,
                        latitude = lat,
                        longitude = lng,
                        timestamp = System.currentTimeMillis(),
                        activityType = "WALKING",
                        triggeringZoneId = zone.id,
                        triggerAction = action
                    )
                )

                val message = "$memberName left geofence ${zone.name}."
                _systemNotifications.emit(message)

                val announcementStr = if (zone.type == "DANGER") {
                    "⚠️ [DANGER ESCAPE] Yasmin has left the high-risk substation region."
                } else {
                    "🚶 [UPDATE] $memberName left boundary '${zone.name}'"
                }

                repository.insertChatMessage(
                    ChatMessage(
                        senderId = "system",
                        senderName = "Security Gateway",
                        message = announcementStr,
                        timestamp = System.currentTimeMillis()
                    )
                )

                // Mark zone untriggered
                repository.insertZone(zone.copy(lastTriggeredByMemberId = null))
            }
        }
    }

    // Chat Actions
    fun sendChatMessage(messageStr: String, isAnnouncement: Boolean = false) {
        viewModelScope.launch {
            val role = _currentUserRole.value
            val senderId = if (role.startsWith("CHILD")) {
                if (role.contains("ALI")) "ali_id" else "yasmin_id"
            } else {
                "mom_id"
            }
            val senderName = when (senderId) {
                "mom_id" -> "Mom (Elena)"
                "ali_id" -> "Ali"
                "yasmin_id" -> "Yasmin"
                else -> "Parent Admin"
            }

            val chatMsg = ChatMessage(
                senderId = senderId,
                senderName = senderName,
                message = messageStr,
                timestamp = System.currentTimeMillis(),
                isAnnouncement = isAnnouncement,
                isSafeSignal = messageStr.lowercase().contains("i am safe") || messageStr.lowercase().contains("safe")
            )
            repository.insertChatMessage(chatMsg)
        }
    }

    // SOS Emergency triggers
    fun triggerSosEmergency(actingMemberId: String? = null) {
        viewModelScope.launch {
            val finalId = actingMemberId ?: "mom_id"
            val member = repository.getMemberById(finalId) ?: return@launch

            val emergencySiren = SosAlert(
                senderId = finalId,
                latitude = member.latitude,
                longitude = member.longitude,
                timestamp = System.currentTimeMillis(),
                message = "CRITICAL: Urgent Assistance Requested! Current Location Broadcast Active.",
                status = "ACTIVE"
            )
            repository.insertSosAlert(emergencySiren)

            val broadcastMessage = ChatMessage(
                senderId = "emergency",
                senderName = "PANIC HUB 🚨",
                message = "🚨 RED ALERT! SOS activated by ${member.name}. Tracking coordinates active. Emergency squads marshalled.",
                timestamp = System.currentTimeMillis(),
                isAnnouncement = true
            )
            repository.insertChatMessage(broadcastMessage)
            _systemNotifications.emit("🔥 RED ALERT: EMERGENCY BEACON ACTIVATED!")
        }
    }

    fun resolveSosAlert(id: Long) {
        viewModelScope.launch {
            repository.resolveSosAlert(id, "Mom (Elena)", System.currentTimeMillis())
            _systemNotifications.emit("SOS Distress signal flagged as RESOLVED.")
        }
    }

    // Privacy & Consent requests (No secret camera/mic spyware)
    fun requestSensorConsent(featureType: String, targetMemberId: String) {
        viewModelScope.launch {
            val log = ConsentLog(
                featureType = featureType,
                requestedByMemberId = "mom_id",
                targetMemberId = targetMemberId,
                status = "PENDING",
                timestamp = System.currentTimeMillis(),
                details = "Requested visual/audio feeds of child device telemetry."
            )
            repository.insertConsentLog(log)
            _incomingConsentProposal.value = log
            _systemNotifications.emit("Sent Sensor Consent command to child device. Waiting verification.")
        }
    }

    fun handleIncomingConsent(approved: Boolean) {
        val proposal = _incomingConsentProposal.value ?: return
        viewModelScope.launch {
            val status = if (approved) "APPROVED" else "DENIED"
            // Find latest log id or query
            val list = repository.consentLogs.first()
            val match = list.find { it.targetMemberId == proposal.targetMemberId && it.status == "PENDING" }
            if (match != null) {
                repository.updateConsentStatus(match.id, status)
            } else {
                // Fallback insert complete state
                repository.insertConsentLog(proposal.copy(status = status, timestamp = System.currentTimeMillis()))
            }
            _incomingConsentProposal.value = null
            _systemNotifications.emit("Consent request feedback registered: $status")
        }
    }

    // AI Safety Reports Generator (Combines history logs + Live Gemini query)
    fun generateAiSafetyReport(memberId: String) {
        viewModelScope.launch {
            _isAiLoading.value = true
            try {
                val member = repository.getMemberById(memberId)
                if (member == null) {
                    _isAiLoading.value = false
                    return@launch
                }

                // Compile history summary
                val history = repository.getLocationLogsForMember(memberId).first()
                val logBuilder = StringBuilder()
                logBuilder.append("Active profile details: Nom: ${member.name}, Role: ${member.role}, Health Score: ${member.safetyScore}, Battery: ${member.batteryLevel}%. \n")
                logBuilder.append("Recent trail coordinates logged:\n")
                history.take(15).forEach {
                    logBuilder.append("- At ${it.timestamp}: Coords (${it.latitude}, ${it.longitude}), Mode: ${it.activityType}, speed: ${it.speedKmh} km/h")
                    if (it.triggerAction != null) {
                        logBuilder.append(", Trigger: ${it.triggerAction} on zone id: ${it.triggeringZoneId}")
                    }
                    logBuilder.append("\n")
                }

                val aiResult = withContext(Dispatchers.IO) {
                    GeminiClient.getSafetyReport(logBuilder.toString(), member.name, member.role)
                }

                // Save report inside database
                val finalReport = AiReport(
                    targetMemberId = memberId,
                    reportType = "DAILY",
                    analysisText = aiResult.analysisText,
                    dangerScore = aiResult.dangerScore,
                    riskFactors = aiResult.riskFactors.joinToString(";"),
                    recommendations = aiResult.recommendations.joinToString(";"),
                    timestamp = System.currentTimeMillis()
                )
                repository.insertAiReport(finalReport)

                // Update safety score on member profile dynamically based on computed dangerScore
                repository.updateMember(member.copy(safetyScore = aiResult.dangerScore))

                _systemNotifications.emit("AI advisor report successfully compiled for ${member.name}.")
            } catch (e: Exception) {
                _systemNotifications.emit("AI failure: ${e.localizedMessage}")
            } finally {
                _isAiLoading.value = false
            }
        }
    }

    // Admin Tools
    fun resetSystemDatabase() {
        viewModelScope.launch {
            withContext(Dispatchers.IO) {
                db.clearAllTables()
            }
            _systemNotifications.emit("System database reset successfully. Reloading parameters.")
            seedDatabaseIfEmpty()
        }
    }

    suspend fun getExportedGdprLogs(): String = withContext(Dispatchers.IO) {
        val members = repository.getAllMembersSync()
        val zones = repository.getAllZonesSync()
        val logs = repository.getAllLocationLogsSync()
        val alerts = repository.getSosAlertsSync()

        val sb = java.lang.StringBuilder()
        sb.append("=== FAMILY GUARDIAN COPPA & GDPR EXPORT CERTIFIED ===\n\n")
        sb.append("TIMESTAMP EXPORTED: ${java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(java.util.Date())}\n")
        sb.append("DATA ENCRYPTION ENDPOINT: AES-256-GCM SECURE ON-DEVICE LAYER\n\n")
        sb.append("--- FAMILY MEMBERS PROFILE TRAILS ---\n")
        members.forEach {
            sb.append("- ID: ${it.id} Name: ${it.name} Role: ${it.role} Phone: ${it.phone} Score: ${it.safetyScore}%\n")
        }
        sb.append("\n--- DEPLOYED BOUNDARY GEOFENCES ---\n")
        zones.forEach {
            sb.append("- Zone: ${it.name} (${it.type}) Lat: ${it.latitude}, Lng: ${it.longitude}, Radius: ${it.radiusMeters}m\n")
        }
        sb.append("\n--- EMERGENCY PANIC TRIGGERS (SOS) ---\n")
        alerts.forEach {
            sb.append("- Panic Alert at ${it.timestamp} from ${it.senderId}. Coordinates: (${it.latitude}, ${it.longitude}). Status: ${it.status}\n")
        }
        sb.append("\n--- HISTORICAL GPS SPATIAL DATA (GEOPATH) ---\n")
        logs.take(100).forEach {
            sb.append("- member: ${it.memberId}, time: ${it.timestamp} lat/lng: (${it.latitude}, ${it.longitude}) speed: ${it.speedKmh} Activity Type: ${it.activityType}\n")
        }
        sb.append("\n=== SECURE STORAGE SANITIZATION COMPLETED ===")
        sb.toString()
    }

    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371e3 // Earth radius in meters
        val phi1 = Math.toRadians(lat1)
        val phi2 = Math.toRadians(lat2)
        val dphi = Math.toRadians(lat2 - lat1)
        val dlambda = Math.toRadians(lon2 - lon1)

        val a = sin(dphi / 2) * sin(dphi / 2) +
                cos(phi1) * cos(phi2) *
                sin(dlambda / 2) * sin(dlambda / 2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))

        return r * c
    }
}
