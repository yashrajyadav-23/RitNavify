package com.example.viewmodel

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.os.Looper
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.*
import com.example.db.AppDatabase
import com.example.db.SavedSpot
import com.example.db.SavedSpotRepository
import com.google.android.gms.location.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import kotlin.math.*

class CampusViewModel(private val repository: SavedSpotRepository, context: Context) : ViewModel() {

    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context.applicationContext)

    // State holdings
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedTypeFilter = MutableStateFlow<SpotType?>(null)
    val selectedTypeFilter: StateFlow<SpotType?> = _selectedTypeFilter.asStateFlow()

    private val _selectedSpot = MutableStateFlow<CampusSpot?>(null)
    val selectedSpot: StateFlow<CampusSpot?> = _selectedSpot.asStateFlow()

    // GPS State
    private val _userLatitude = MutableStateFlow(CampusData.CAMPUS_LAT)
    val userLatitude: StateFlow<Double> = _userLatitude.asStateFlow()

    private val _userLongitude = MutableStateFlow(CampusData.CAMPUS_LNG)
    val userLongitude: StateFlow<Double> = _userLongitude.asStateFlow()

    private val _isSimulationMode = MutableStateFlow(true) // Enabled by default so users can test offline immediately
    val isSimulationMode: StateFlow<Boolean> = _isSimulationMode.asStateFlow()

    private val _simulationWalkAngle = MutableStateFlow(0f)

    // Notification / Notification Banner status
    private val _activeNotification = MutableStateFlow<CampusEvent?>(null)
    val activeNotification: StateFlow<CampusEvent?> = _activeNotification.asStateFlow()

    val campusEvents = MutableStateFlow<List<CampusEvent>>(emptyList())

    fun addEvent(event: CampusEvent) {
        campusEvents.value = campusEvents.value + event
    }

    // Navigation Status
    private val _isNavigatingTo = MutableStateFlow<CampusSpot?>(null)
    val isNavigatingTo: StateFlow<CampusSpot?> = _isNavigatingTo.asStateFlow()

    // Room DB integration: Expose saved favorite details mapped with original assets
    val favoriteSpots: StateFlow<List<CampusSpot>> = repository.allSavedSpots
        .map { savedList ->
            val savedIds = savedList.map { it.spotId }.toSet()
            CampusData.spots.filter { it.id in savedIds }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    private var locationCallback: LocationCallback? = null
    private var simulationJob: Job? = null

    init {
        startSimulationMovement() // Simulates gentle drifting/walking initially
        setupActualLocationTracking()
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setFilterType(type: SpotType?) {
        _selectedTypeFilter.value = type
    }

    fun selectSpot(spot: CampusSpot?) {
        _selectedSpot.value = spot
    }

    fun toggleSimulationMode(enabled: Boolean) {
        _isSimulationMode.value = enabled
        if (enabled) {
            startSimulationMovement()
        } else {
            simulationJob?.cancel()
            // Reset to actual GPS coordinates if available
            requestSingleActualLocation()
        }
    }

    fun startNavigation(spot: CampusSpot) {
        _isNavigatingTo.value = spot
        _selectedSpot.value = spot
    }

    fun stopNavigation() {
        _isNavigatingTo.value = null
    }

    // Room Actions
    fun toggleSaveSpot(spot: CampusSpot) {
        viewModelScope.launch {
            val isSaved = favoriteSpots.value.any { it.id == spot.id }
            if (isSaved) {
                repository.unsaveSpot(spot.id)
            } else {
                repository.saveSpot(spot.id)
            }
        }
    }

    fun isSavedFlow(spotId: String): Flow<Boolean> {
        return repository.isSpotSaved(spotId)
    }

    // High fidelity distance & bearing math
    fun getDistanceToSpot(spot: CampusSpot): String {
        return getDistanceFormatted(_userLatitude.value, _userLongitude.value, spot.latitude, spot.longitude)
    }

    fun getETAToSpot(spot: CampusSpot): String {
        val distMeters = getDistanceInMeters(_userLatitude.value, _userLongitude.value, spot.latitude, spot.longitude)
        if (distMeters > 5000) {
            val hours = (distMeters / 1000 / 60).roundToInt() // Assume driving at 60kmh
            return if (hours <= 0) "1 hr+" else "$hours hrs"
        }
        val walkingTimeMinutes = (distMeters / 80).roundToInt() // Average walking speed is ~80m/min
        return if (walkingTimeMinutes <= 0) "Under 1 min" else "$walkingTimeMinutes mins"
    }

    private fun getDistanceInMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
        val r = 6371e3 // Earth's radius in meters
        val phi1 = Math.toRadians(lat1)
        val phi2 = Math.toRadians(lat2)
        val dPhi = Math.toRadians(lat2 - lat1)
        val dLambda = Math.toRadians(lon2 - lon1)

        val a = sin(dPhi / 2).pow(2) + cos(phi1) * cos(phi2) * sin(dLambda / 2).pow(2)
        val c = 2 * atan2(sqrt(a), sqrt(1 - a))

        return r * c
    }

    fun getDistanceFormatted(lat1: Double, lon1: Double, lat2: Double, lon2: Double): String {
        val meters = getDistanceInMeters(lat1, lon1, lat2, lon2)
        return if (meters >= 1000) {
            String.format("%.1f km", meters / 1000)
        } else {
            String.format("%.0f m", meters)
        }
    }

    // Simulate real walking/drifting in campus for testing
    private fun startSimulationMovement() {
        simulationJob?.cancel()
        simulationJob = viewModelScope.launch {
            var theta = 0.0
            while (_isSimulationMode.value) {
                // Circular walking drift pattern around Central coordinate
                theta += 0.04
                _simulationWalkAngle.value = theta.toFloat()

                // Generate slight coordinate offsets (representing around 150m radius loop)
                val centerLat = CampusData.CAMPUS_LAT
                val centerLng = CampusData.CAMPUS_LNG

                // Let's create a small walking path simulation towards the currently navigated spot if active!
                val navigateTo = _isNavigatingTo.value
                if (navigateTo != null) {
                    // Gradual walk movement towards the targeted spot coordinates
                    val dx = navigateTo.latitude - _userLatitude.value
                    val dy = navigateTo.longitude - _userLongitude.value
                    val dist = getDistanceInMeters(_userLatitude.value, _userLongitude.value, navigateTo.latitude, navigateTo.longitude)

                    if (dist > 5.0) {
                        // Move 3 meters closer every second
                        val stepRatio = 3.0 / dist
                        _userLatitude.value += dx * stepRatio
                        _userLongitude.value += dy * stepRatio

                        // Trigger notifications or announcements if we get near!
                        checkProximityAnnouncements(navigateTo)
                    } else {
                        // Arrived! Show arrival notification and reset navigation
                        triggerMockNotification(
                            CampusEvent(
                                id = "arrival_notification",
                                title = "Arrived at ${navigateTo.name}",
                                description = "You have reached your destination. ${navigateTo.description}",
                                spotId = navigateTo.id,
                                customLocationName = navigateTo.getFloorString(),
                                dateTime = "Just Now",
                                category = "Tech"
                            )
                        )
                        _isNavigatingTo.value = null
                    }
                } else {
                    // Normal idle strolling in campus
                    _userLatitude.value = centerLat + 0.0003 * sin(theta)
                    _userLongitude.value = centerLng + 0.0004 * cos(theta)
                }

                delay(1000)
            }
        }
    }

    private fun checkProximityAnnouncements(dest: CampusSpot) {
        val dist = getDistanceInMeters(_userLatitude.value, _userLongitude.value, dest.latitude, dest.longitude)
        if (dist in 10.0..15.0) {
            // Find any upcoming event at this spot to alert
            val matchingEvent = campusEvents.value.firstOrNull { it.spotId == dest.id }
            if (matchingEvent != null) {
                triggerMockNotification(matchingEvent)
            }
        }
    }

    fun triggerMockNotification(event: CampusEvent) {
        viewModelScope.launch {
            _activeNotification.value = event
            delay(6000) // Clear banner after 6 seconds
            if (_activeNotification.value?.id == event.id) {
                _activeNotification.value = null
            }
        }
    }

    fun dismissNotification() {
        _activeNotification.value = null
    }

    // Actual Android GPS location services
    @SuppressLint("MissingPermission")
    private fun setupActualLocationTracking() {
        locationCallback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                if (!_isSimulationMode.value) {
                    result.lastLocation?.let {
                        _userLatitude.value = it.latitude
                        _userLongitude.value = it.longitude
                        Log.d("CampusVM", "Physical Location received: ${it.latitude}, ${it.longitude}")
                    }
                }
            }
        }
    }

    @SuppressLint("MissingPermission")
    private fun requestSingleActualLocation() {
        try {
            fusedLocationClient.lastLocation.addOnSuccessListener { loc: Location? ->
                if (loc != null && !_isSimulationMode.value) {
                    _userLatitude.value = loc.latitude
                    _userLongitude.value = loc.longitude
                }
            }
        } catch (e: SecurityException) {
            Log.e("CampusVM", "Location permissions absent: ${e.message}")
        }
    }

    @SuppressLint("MissingPermission")
    fun startActualGPSLocationUpdates() {
        if (_isSimulationMode.value) return
        val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 5000)
            .setMinUpdateIntervalMillis(2000)
            .build()
        try {
            locationCallback?.let {
                fusedLocationClient.requestLocationUpdates(request, it, Looper.getMainLooper())
            }
        } catch (e: SecurityException) {
            Log.e("CampusVM", "Permissions missing for actual GPS tracking.")
        }
    }

    fun stopActualGPSLocationUpdates() {
        locationCallback?.let {
            fusedLocationClient.removeLocationUpdates(it)
        }
    }

    override fun onCleared() {
        super.onCleared()
        simulationJob?.cancel()
        stopActualGPSLocationUpdates()
    }
}

// ViewModelFactory
class CampusViewModelFactory(
    private val repository: SavedSpotRepository,
    private val context: Context
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(CampusViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return CampusViewModel(repository, context) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
