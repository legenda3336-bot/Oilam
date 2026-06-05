package com.example.service

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import android.os.Looper
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.room.Room
import com.example.MainActivity
import com.example.data.db.FamilyDatabase
import com.example.data.model.ChatMessage
import com.example.data.model.FamilyMember
import com.example.data.model.FamilyZone
import com.example.data.model.LocationLog
import com.example.data.repository.FamilyRepository
import com.google.android.gms.location.*
import kotlinx.coroutines.*
import kotlin.math.*

class LocationTrackingService : Service() {

    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private lateinit var db: FamilyDatabase
    private lateinit var repository: FamilyRepository
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private var locationCallback: LocationCallback? = null

    private var activeMemberId: String = "mom_id" // default fallback
    private var isTracking = false

    companion object {
        private const val TAG = "LocationTrackingService"
        private const val CHANNEL_ID = "location_tracking_channel"
        private const val NOTIFICATION_ID = 1001

        const val ACTION_START = "ACTION_START_TRACKING"
        const val ACTION_STOP = "ACTION_STOP_TRACKING"
        const val EXTRA_MEMBER_ID = "EXTRA_MEMBER_ID"

        // Global status that UI can read easily
        @Volatile
        var isServiceRunning = false
    }

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "onCreate: Initializing components")
        
        db = Room.databaseBuilder(
            applicationContext,
            FamilyDatabase::class.java,
            "family_guardian_db"
        ).fallbackToDestructiveMigration().build()
        
        repository = FamilyRepository(db.familyDao())
        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val action = intent?.action
        val memberId = intent?.getStringExtra(EXTRA_MEMBER_ID)
        Log.d(TAG, "onStartCommand: action=$action, memberId=$memberId")

        if (memberId != null) {
            activeMemberId = memberId
        }

        when (action) {
            ACTION_START -> {
                if (!isTracking) {
                    startTrackingService()
                }
            }
            ACTION_STOP -> {
                stopTrackingService()
            }
        }

        return START_STICKY
    }

    private fun startTrackingService() {
        Log.d(TAG, "Starting location tracking service")
        isTracking = true
        isServiceRunning = true

        // Create foreground notification
        val notification = createNotification("Initializing GPS Tracking...")
        startForeground(NOTIFICATION_ID, notification)

        // Request real-time location updates from Google Play Services Fused Location
        requestLocationUpdates()
    }

    private fun stopTrackingService() {
        Log.d(TAG, "Stopping location tracking service")
        isTracking = false
        isServiceRunning = false
        
        locationCallback?.let {
            fusedLocationClient.removeLocationUpdates(it)
        }
        
        stopForeground(true)
        stopSelf()
    }

    private fun requestLocationUpdates() {
        if (ActivityCompat.checkSelfPermission(
                this,
                android.Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
                this,
                android.Manifest.permission.ACCESS_COARSE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            Log.e(TAG, "Location permissions not granted, cannot start updates")
            updateNotificationText("GPS Tracking Error: Permissions missing")
            return
        }

        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 10000L).apply {
            setMinUpdateIntervalMillis(5000L)
            setGranularity(Granularity.GRANULARITY_PERMISSION_LEVEL)
        }.build()

        locationCallback = object : LocationCallback() {
            override fun onLocationResult(locationResult: LocationResult) {
                val location = locationResult.lastLocation ?: return
                Log.d(TAG, "New GPS coordinate: ${location.latitude}, ${location.longitude}")
                
                // Keep notification updated
                val text = "Tracking Active: (%.4f, %.4f)".format(location.latitude, location.longitude)
                updateNotificationText(text)

                // Persist update in DB asynchronously
                serviceScope.launch {
                    processNewLocation(location.latitude, location.longitude, location.speed * 3.6)
                }
            }
        }

        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback!!,
            Looper.getMainLooper()
        )
    }

    private suspend fun processNewLocation(latitude: Double, longitude: Double, speedKmh: Double) {
        // 1. Fetch current profile
        val member = repository.getMemberById(activeMemberId)
        if (member != null) {
            // Update profile with live GPS coords
            val updatedMember = member.copy(
                latitude = latitude,
                longitude = longitude,
                speedPoints = speedKmh.toFloat(),
                lastActive = System.currentTimeMillis()
            )
            repository.insertMember(updatedMember)

            // 2. Insert trace log
            val log = LocationLog(
                memberId = activeMemberId,
                latitude = latitude,
                longitude = longitude,
                timestamp = System.currentTimeMillis(),
                activityType = when {
                    speedKmh < 1.0 -> "STILL"
                    speedKmh < 6.0 -> "WALKING"
                    speedKmh < 20.0 -> "RUNNING"
                    else -> "DRIVING"
                },
                speedKmh = speedKmh
            )
            repository.insertLocationLog(log)

            // 3. Geofence evaluation
            val zones = repository.getAllZonesSync()
            evaluateGeofences(activeMemberId, latitude, longitude, member.name, zones)
        }
    }

    private suspend fun evaluateGeofences(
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
                repository.insertLocationLog(
                    LocationLog(
                        memberId = memberId,
                        latitude = lat,
                        longitude = lng,
                        timestamp = System.currentTimeMillis(),
                        activityType = "STILL",
                        triggeringZoneId = zone.id,
                        triggerAction = "ARRIVAL"
                    )
                )

                repository.insertChatMessage(
                    ChatMessage(
                        senderId = "system",
                        senderName = "GPS Guardian Service",
                        message = "🔔 [REAL-TIME GPS] $memberName entered safe boundary '${zone.name}'",
                        timestamp = System.currentTimeMillis()
                    )
                )

                // Mark triggering zone
                repository.insertZone(zone.copy(lastTriggeredByMemberId = memberId))
            }

            // Departure Check
            if (!inside && zone.lastTriggeredByMemberId == memberId) {
                repository.insertLocationLog(
                    LocationLog(
                        memberId = memberId,
                        latitude = lat,
                        longitude = lng,
                        timestamp = System.currentTimeMillis(),
                        activityType = "WALKING",
                        triggeringZoneId = zone.id,
                        triggerAction = "DEPARTURE"
                    )
                )

                repository.insertChatMessage(
                    ChatMessage(
                        senderId = "system",
                        senderName = "GPS Guardian Service",
                        message = "🚶 [REAL-TIME GPS] $memberName exited boundary '${zone.name}'",
                        timestamp = System.currentTimeMillis()
                    )
                )

                // Unmark zone
                repository.insertZone(zone.copy(lastTriggeredByMemberId = null))
            }
        }
    }

    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371e3 // meters
        val phi1 = Math.toRadians(lat1)
        val phi2 = Math.toRadians(lat2)
        val dPhi = Math.toRadians(lat2 - lat1)
        val dLambda = Math.toRadians(lon2 - lon1)

        val a = sin(dPhi / 2).pow(2) + cos(phi1) * cos(phi2) * sin(dLambda / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))

        return r * c
    }

    private fun createNotification(contentText: String): Notification {
        val notificationIntent = Intent(this, MainActivity::class.java)
        val pendingIntent = PendingIntent.getActivity(
            this, 0, notificationIntent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("GPS Location Guardian")
            .setContentText(contentText)
            .setSmallIcon(android.R.drawable.ic_menu_mylocation)
            .setContentIntent(pendingIntent)
            .setOngoing(true)
            .setForegroundServiceBehavior(NotificationCompat.FOREGROUND_SERVICE_IMMEDIATE)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()
    }

    private fun updateNotificationText(newText: String) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(NOTIFICATION_ID, createNotification(newText))
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val serviceChannel = NotificationChannel(
                CHANNEL_ID,
                "Realtime Location Tracking Updates",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows real-time status of Family GPS connection"
            }
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(serviceChannel)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        Log.d(TAG, "onDestroy: Shutting down tracking task")
        serviceScope.cancel()
        super.onDestroy()
    }
}
