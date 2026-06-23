import 'dart:async';
import 'dart:math';
import 'package:flutter/foundation.dart';
import '../data/campus_models.dart';

class CampusViewModel extends ChangeNotifier {
  // State holdings
  String _searchQuery = '';
  String get searchQuery => _searchQuery;

  SpotType? _selectedTypeFilter;
  SpotType? get selectedTypeFilter => _selectedTypeFilter;

  CampusSpot? _selectedSpot;
  CampusSpot? get selectedSpot => _selectedSpot;

  double _userLatitude = CampusData.campusLat;
  double get userLatitude => _userLatitude;

  double _userLongitude = CampusData.campusLng;
  double get userLongitude => _userLongitude;

  bool _isSimulationMode = true; // Enabled by default for easy offline testing
  bool get isSimulationMode => _isSimulationMode;

  CampusEvent? _activeNotification;
  CampusEvent? get activeNotification => _activeNotification;

  CampusSpot? _isNavigatingTo;
  CampusSpot? get isNavigatingTo => _isNavigatingTo;

  final Set<String> _savedSpotIds = {};
  List<CampusSpot> get favoriteSpots {
    return CampusData.spots.where((spot) => _savedSpotIds.contains(spot.id)).toList();
  }

  Timer? _simulationTimer;
  double _theta = 0.0;

  CampusViewModel() {
    startSimulationMovement();
  }

  void setSearchQuery(String query) {
    _searchQuery = query;
    notifyListeners();
  }

  void setFilterType(SpotType? type) {
    _selectedTypeFilter = type;
    notifyListeners();
  }

  void selectSpot(CampusSpot? spot) {
    _selectedSpot = spot;
    notifyListeners();
  }

  void toggleSimulationMode(bool enabled) {
    _isSimulationMode = enabled;
    if (enabled) {
      startSimulationMovement();
    } else {
      _simulationTimer?.cancel();
      // If live GPS was used, we would request it. Here we stay at last position or snap to center.
      notifyListeners();
    }
  }

  void startNavigation(CampusSpot spot) {
    _isNavigatingTo = spot;
    _selectedSpot = spot;
    notifyListeners();
  }

  void stopNavigation() {
    _isNavigatingTo = null;
    notifyListeners();
  }

  void toggleSaveSpot(CampusSpot spot) {
    if (_savedSpotIds.contains(spot.id)) {
      _savedSpotIds.remove(spot.id);
    } else {
      _savedSpotIds.add(spot.id);
    }
    notifyListeners();
  }

  bool isSpotSaved(String spotId) {
    return _savedSpotIds.contains(spotId);
  }

  // Math calculators
  String getDistanceToSpot(CampusSpot spot) {
    return getDistanceFormatted(_userLatitude, _userLongitude, spot.latitude, spot.longitude);
  }

  String getETAToSpot(CampusSpot spot) {
    final distMeters = _getDistanceInMeters(_userLatitude, _userLongitude, spot.latitude, spot.longitude);
    if (distMeters > 5000) {
      final hours = (distMeters / 1000 / 60).round();
      return hours <= 0 ? '1 hr+' : '$hours hrs';
    }
    final walkingTimeMinutes = (distMeters / 80).round();
    return walkingTimeMinutes <= 0 ? 'Under 1 min' : '$walkingTimeMinutes mins';
  }

  double _getDistanceInMeters(double lat1, double lon1, double lat2, double lon2) {
    const r = 6371e3; // Earth's radius in meters
    final phi1 = lat1 * pi / 180;
    final phi2 = lat2 * pi / 180;
    final dPhi = (lat2 - lat1) * pi / 180;
    final dLambda = (lon2 - lon1) * pi / 180;

    final a = sin(dPhi / 2) * sin(dPhi / 2) +
        cos(phi1) * cos(phi2) * sin(dLambda / 2) * sin(dLambda / 2);
    final c = 2 * atan2(sqrt(a), sqrt(1 - a));

    return r * c;
  }

  String getDistanceFormatted(double lat1, double lon1, double lat2, double lon2) {
    final meters = _getDistanceInMeters(lat1, lon1, lat2, lon2);
    if (meters >= 1000) {
      return '${(meters / 1000).toStringAsFixed(1)} km';
    } else {
      return '${meters.toStringAsFixed(0)} m';
    }
  }

  void startSimulationMovement() {
    _simulationTimer?.cancel();
    _simulationTimer = Timer.periodic(const Duration(seconds: 1), (timer) {
      if (!_isSimulationMode) {
        timer.cancel();
        return;
      }

      _theta += 0.04;
      final navigateTo = _isNavigatingTo;

      if (navigateTo != null) {
        final dx = navigateTo.latitude - _userLatitude;
        final dy = navigateTo.longitude - _userLongitude;
        final dist = _getDistanceInMeters(_userLatitude, _userLongitude, navigateTo.latitude, navigateTo.longitude);

        if (dist > 5.0) {
          // Move 3 meters closer every second
          final stepRatio = 3.0 / dist;
          _userLatitude += dx * stepRatio;
          _userLongitude += dy * stepRatio;

          _checkProximityAnnouncements(navigateTo);
        } else {
          // Arrived! Show notification banner
          triggerMockNotification(
            CampusEvent(
              id: 'arrival_notification',
              title: 'Arrived at ${navigateTo.name}',
              description: 'You have reached your destination. ${navigateTo.description}',
              spotId: navigateTo.id,
              customLocationName: navigateTo.getFloorString(),
              dateTime: 'Just Now',
              category: 'Tech',
            ),
          );
          _isNavigatingTo = null;
        }
      } else {
        // Idle strolling around campus center
        _userLatitude = CampusData.campusLat + 0.0003 * sin(_theta);
        _userLongitude = CampusData.campusLng + 0.0004 * cos(_theta);
      }

      notifyListeners();
    });
  }

  void _checkProximityAnnouncements(CampusSpot dest) {
    final dist = _getDistanceInMeters(_userLatitude, _userLongitude, dest.latitude, dest.longitude);
    if (dist >= 10.0 && dist <= 15.0) {
      final matchingEvent = EventData.events.firstWhere(
        (e) => e.spotId == dest.id,
        orElse: () => EventData.events.first, // fallback if none, or we can just ignore
      );
      if (matchingEvent.spotId == dest.id) {
        triggerMockNotification(matchingEvent);
      }
    }
  }

  void triggerMockNotification(CampusEvent event) {
    _activeNotification = event;
    notifyListeners();

    // Auto clear banner after 6 seconds
    Timer(const Duration(seconds: 6), () {
      if (_activeNotification?.id == event.id) {
        _activeNotification = null;
        notifyListeners();
      }
    });
  }

  void dismissNotification() {
    _activeNotification = null;
    notifyListeners();
  }

  @override
  void dispose() {
    _simulationTimer?.cancel();
    super.dispose();
  }
}
