import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../viewmodel/campus_viewmodel.dart';
import '../data/campus_models.dart';
import 'campus_map_painter.dart';

class LocationTab extends StatefulWidget {
  const LocationTab({super.key});

  @override
  State<LocationTab> createState() => _LocationTabState();
}

class _LocationTabState extends State<LocationTab> with SingleTickerProviderStateMixin {
  final TextEditingController _searchController = TextEditingController();
  late AnimationController _pulseController;

  double _mapScale = 1.0;
  Offset _mapOffset = Offset.zero;

  @override
  void initState() {
    super.initState();
    _pulseController = AnimationController(
      vsync: this,
      duration: const Duration(milliseconds: 1500),
    )..repeat();
  }

  @override
  void dispose() {
    _searchController.dispose();
    _pulseController.dispose();
    super.dispose();
  }

  @override
  Widget build(BuildContext context) {
    final viewModel = Provider.of<CampusViewModel>(context);

    // Sync input controller with state
    if (_searchController.text != viewModel.searchQuery) {
      _searchController.text = viewModel.searchQuery;
    }

    // Filter spots
    final filteredSpots = CampusData.spots.where((spot) {
      final matchesQuery = spot.name.toLowerCase().contains(viewModel.searchQuery.toLowerCase()) ||
          spot.description.toLowerCase().contains(viewModel.searchQuery.toLowerCase()) ||
          spot.department.toLowerCase().contains(viewModel.searchQuery.toLowerCase());

      final matchesFilter = viewModel.selectedTypeFilter == null || spot.type == viewModel.selectedTypeFilter;

      return matchesQuery && matchesFilter;
    }).toList();

    return Column(
      children: [
        // Upper persistent Map Section
        Expanded(
          flex: 4,
          child: Container(
            margin: const EdgeInsets.symmetric(horizontal: 16.0, vertical: 8.0),
            decoration: BoxDecoration(
              color: const Color(0xFF0F172A),
              borderRadius: BorderRadius.circular(32),
              border: Border.all(color: const Color(0xFFD0BCFF).withOpacity(0.8)),
            ),
            clipBehavior: Clip.antiAlias,
            child: Stack(
              children: [
                // Base custom painted map with gesture detector
                GestureDetector(
                  onScaleUpdate: (details) {
                    setState(() {
                      _mapScale = (_mapScale * details.scale).clamp(0.5, 3.5);
                      _mapOffset += details.focalPointDelta;
                    });
                  },
                  child: AnimatedBuilder(
                    animation: _pulseController,
                    builder: (context, child) {
                      // Pulsing radius anim from 10 to 35
                      final pulseRadius = 10.0 + _pulseController.value * 25.0;
                      // Pulse alpha anim from 0.6 to 0.0
                      final pulseAlpha = 0.6 * (1.0 - _pulseController.value);

                      return CustomPaint(
                        size: Size.infinite,
                        painter: CampusMapPainter(
                          scale: _mapScale,
                          offset: _mapOffset,
                          selectedSpot: viewModel.selectedSpot,
                          userLat: viewModel.userLatitude,
                          userLng: viewModel.userLongitude,
                          isSimulation: viewModel.isSimulationMode,
                          isNavigating: viewModel.isNavigatingTo,
                          pulseRadius: pulseRadius,
                          pulseAlpha: pulseAlpha,
                        ),
                      );
                    },
                  ),
                ),

                // Floating compass label (Top Right)
                Positioned(
                  top: 16,
                  right: 16,
                  child: Container(
                    decoration: BoxDecoration(
                      color: const Color(0x3B0F172A),
                      borderRadius: BorderRadius.circular(16),
                    ),
                    padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 6),
                    child: Row(
                      mainAxisSize: MainAxisSize.min,
                      children: [
                        Container(
                          width: 8,
                          height: 8,
                          decoration: const BoxDecoration(
                            color: Colors.red,
                            shape: BoxShape.circle,
                          ),
                        ),
                        const SizedBox(width: 6),
                        const Text(
                          'N',
                          style: TextStyle(
                            color: Colors.white,
                            fontSize: 11,
                            fontWeight: FontWeight.bold,
                          ),
                        )
                      ],
                    ),
                  ),
                ),

                // Simulation mode badge
                if (viewModel.isSimulationMode)
                  Positioned(
                    top: 16,
                    left: 16,
                    child: Container(
                      decoration: BoxDecoration(
                        color: const Color(0xDFD97706),
                        borderRadius: BorderRadius.circular(16),
                      ),
                      padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 6),
                      child: const Text(
                        'GPS Simulation Active',
                        style: TextStyle(
                          color: Colors.white,
                          fontSize: 11,
                          fontWeight: FontWeight.bold,
                        ),
                      ),
                    ),
                  ),

                // Floating controls (receter, zoom + / -)
                Positioned(
                  bottom: 16,
                  right: 16,
                  child: Column(
                    mainAxisSize: MainAxisSize.min,
                    children: [
                      FloatingActionButton.small(
                        backgroundColor: const Color(0xFFEADDFF),
                        foregroundColor: const Color(0xFF21005D),
                        onPressed: () {
                          setState(() {
                            _mapScale = 1.3;
                            _mapOffset = Offset.zero;
                          });
                        },
                        child: const Icon(Icons.my_location, size: 18),
                      ),
                      const SizedBox(height: 8),
                      FloatingActionButton.small(
                        backgroundColor: Colors.white,
                        foregroundColor: Colors.black87,
                        onPressed: () {
                          setState(() {
                            _mapScale = (_mapScale * 1.3).clamp(0.5, 3.5);
                          });
                        },
                        child: const Icon(Icons.add, size: 18),
                      ),
                      const SizedBox(height: 8),
                      FloatingActionButton.small(
                        backgroundColor: Colors.white,
                        foregroundColor: Colors.black87,
                        onPressed: () {
                          setState(() {
                            _mapScale = (_mapScale / 1.3).clamp(0.5, 3.5);
                          });
                        },
                        child: const Icon(Icons.remove, size: 18),
                      ),
                    ],
                  ),
                ),

                // Guided Walking Navigation HUD Overlay
                if (viewModel.isNavigatingTo != null)
                  Positioned(
                    top: 16,
                    left: 16,
                    right: 16,
                    child: Card(
                      color: const Color(0xECE8DEF8),
                      shape: RoundedRectangleBorder(
                        borderRadius: BorderRadius.circular(24),
                        side: const BorderSide(color: Color(0xFFD0BCFF)),
                      ),
                      elevation: 6,
                      child: Padding(
                        padding: const EdgeInsets.all(16.0),
                        child: Row(
                          children: [
                            Container(
                              width: 10,
                              height: 10,
                              decoration: const BoxDecoration(
                                color: Color(0xFFB3261E),
                                shape: BoxShape.circle,
                              ),
                            ),
                            const SizedBox(width: 12),
                            Expanded(
                              child: Column(
                                crossAxisAlignment: CrossAxisAlignment.start,
                                mainAxisSize: MainAxisSize.min,
                                children: [
                                  const Text(
                                    'GUIDED WALKING TO',
                                    style: TextStyle(
                                      fontSize: 9,
                                      fontWeight: FontWeight.bold,
                                      color: Color(0xFF6750A4),
                                    ),
                                  ),
                                  Text(
                                    viewModel.isNavigatingTo!.name,
                                    style: const TextStyle(
                                      fontSize: 14,
                                      fontWeight: FontWeight.bold,
                                      color: Color(0xFF1D1B20),
                                    ),
                                    maxLines: 1,
                                    overflow: TextOverflow.ellipsis,
                                  ),
                                  Text(
                                    'Distance: ${viewModel.getDistanceToSpot(viewModel.isNavigatingTo!)} • Est. ${viewModel.getETAToSpot(viewModel.isNavigatingTo!)}',
                                    style: const TextStyle(
                                      fontSize: 12,
                                      fontWeight: FontWeight.medium,
                                      color: Color(0xFF49454F),
                                    ),
                                  ),
                                ],
                              ),
                            ),
                            ElevatedButton(
                              style: ElevatedButton.styleFrom(
                                backgroundColor: const Color(0xFFB3261E),
                                foregroundColor: Colors.white,
                                shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
                                padding: const EdgeInsets.symmetric(horizontal: 14),
                              ),
                              onPressed: () {
                                viewModel.stopNavigation();
                              },
                              child: const Text('STOP', style: TextStyle(fontSize: 11, fontWeight: FontWeight.bold)),
                            )
                          ],
                        ),
                      ),
                    ),
                  )
              ],
            ),
          ),
        ),

        // Lower searchable list section
        Expanded(
          flex: 6,
          child: Column(
            children: [
              // Search Input panel
              Padding(
                padding: const EdgeInsets.symmetric(horizontal: 16.0, vertical: 8.0),
                child: TextField(
                  controller: _searchController,
                  onChanged: (text) {
                    viewModel.setSearchQuery(text);
                  },
                  decoration: InputDecoration(
                    hintText: 'Search labs, classrooms, offices...',
                    hintStyle: const TextStyle(color: Color(0xFF49454F)),
                    prefixIcon: const Icon(Icons.search, color: Color(0xFF49454F)),
                    suffixIcon: viewModel.searchQuery.isNotEmpty
                        ? IconButton(
                            icon: const Icon(Icons.clear, color: Color(0xFF49454F)),
                            onPressed: () {
                              _searchController.clear();
                              viewModel.setSearchQuery('');
                            },
                          )
                        : null,
                    filled: true,
                    fillColor: const Color(0xFFF3EDF7),
                    contentPadding: const EdgeInsets.symmetric(vertical: 16.0),
                    border: OutlineInputBorder(
                      borderRadius: BorderRadius.circular(32),
                      borderSide: const BorderSide(color: Color(0xFFCAC4D0)),
                    ),
                    focusedBorder: OutlineInputBorder(
                      borderRadius: BorderRadius.circular(32),
                      borderSide: const BorderSide(color: Color(0xFF6750A4), width: 1.5),
                    ),
                  ),
                  style: const TextStyle(color: Color(0xFF1D1B20)),
                ),
              ),

              // Chip Filters ROW
              SingleChildScrollView(
                scrollDirection: Axis.horizontal,
                padding: const EdgeInsets.symmetric(horizontal: 16.0, vertical: 4.0),
                child: Row(
                  children: [
                    _buildFilterChip(
                      label: 'All Spots',
                      isSelected: viewModel.selectedTypeFilter == null,
                      onSelected: () => viewModel.setFilterType(null),
                    ),
                    const SizedBox(width: 8),
                    _buildFilterChip(
                      label: 'Labs',
                      isSelected: viewModel.selectedTypeFilter == SpotType.lab,
                      onSelected: () => viewModel.setFilterType(SpotType.lab),
                    ),
                    const SizedBox(width: 8),
                    _buildFilterChip(
                      label: 'Classrooms',
                      isSelected: viewModel.selectedTypeFilter == SpotType.classroom,
                      onSelected: () => viewModel.setFilterType(SpotType.classroom),
                    ),
                    const SizedBox(width: 8),
                    _buildFilterChip(
                      label: 'Offices',
                      isSelected: viewModel.selectedTypeFilter == SpotType.office,
                      onSelected: () => viewModel.setFilterType(SpotType.office),
                    ),
                    const SizedBox(width: 8),
                    _buildFilterChip(
                      label: 'Amenities',
                      isSelected: viewModel.selectedTypeFilter == SpotType.amenity,
                      onSelected: () => viewModel.setFilterType(SpotType.amenity),
                    ),
                  ],
                ),
              ),

              // Scrollable spots list
              Expanded(
                child: filteredSpots.isEmpty
                    ? Center(
                        child: Column(
                          mainAxisAlignment: MainAxisAlignment.center,
                          children: const [
                            Icon(Icons.place_outlined, size: 48, color: Color(0xFFCAC4D0)),
                            SizedBox(height: 8),
                            Text(
                              'No spots matched filters',
                              style: TextStyle(color: Color(0xFF49454F), fontWeight: FontWeight.bold),
                            ),
                          ],
                        ),
                      )
                    : ListView.builder(
                        padding: const EdgeInsets.all(16.0),
                        itemCount: filteredSpots.length,
                        itemBuilder: (context, index) {
                          final spot = filteredSpots[index];
                          final isSelected = viewModel.selectedSpot?.id == spot.id;
                          final isSaved = viewModel.isSpotSaved(spot.id);

                          return _buildSpotBentoCard(
                            spot: spot,
                            isSelected: isSelected,
                            isSaved: isSaved,
                            onItemClick: () {
                              viewModel.selectSpot(spot);
                              // center on map
                              setState(() {
                                _mapScale = 1.6;
                                // approximate offset to focus center
                                final scaleRatio = min(MediaQuery.of(context).size.width, MediaQuery.of(context).size.height) / 1000.0;
                                final midX = MediaQuery.of(context).size.width / 2;
                                final midY = (MediaQuery.of(context).size.height * 0.4) / 2; // approximation of Map upper bounds
                                // Map offsets are calculated so focused spot stays centered
                                _mapOffset = Offset(
                                  -(spot.mapX - 500) * scaleRatio * 1.6,
                                  -(spot.mapY - 480) * scaleRatio * 1.6,
                                );
                              });
                            },
                            onToggleSave: () {
                              viewModel.toggleSaveSpot(spot);
                            },
                            onStartNavigation: () {
                              viewModel.startNavigation(spot);
                            },
                            getDistance: () => viewModel.getDistanceToSpot(spot),
                          );
                        },
                      ),
              ),
            ],
          ),
        ),
      ],
    );
  }

  Widget _buildFilterChip({
    required String label,
    required bool isSelected,
    required VoidCallback onSelected,
  }) {
    return FilterChip(
      selected: isSelected,
      onSelected: (_) => onSelected(),
      label: Text(label, style: const TextStyle(fontWeight: FontWeight.bold)),
      backgroundColor: const Color(0xFFF3EDF7),
      selectedColor: const Color(0xFFEADDFF),
      labelStyle: TextStyle(
        color: isSelected ? const Color(0xFF21005D) : const Color(0xFF49454F),
        fontSize: 13,
      ),
      side: BorderSide(
        color: isSelected ? const Color(0xFF6750A4) : const Color(0xFFCAC4D0),
        width: 1.0,
      ),
      shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
    );
  }

  Widget _buildSpotBentoCard({
    required CampusSpot spot,
    required bool isSelected,
    required bool isSaved,
    required VoidCallback onItemClick,
    required VoidCallback onToggleSave,
    required VoidCallback onStartNavigation,
    required String Function() getDistance,
  }) {
    Color bentoContainerColor;
    Color bentoBorderColor;
    Color bentoTextColor;
    Color bentoSubTextColor;
    Color bentoHighlightColor;

    if (isSelected) {
      bentoContainerColor = const Color(0xFFEADDFF); // Lilac focus
      bentoBorderColor = const Color(0xFF6750A4);
      bentoTextColor = const Color(0xFF21005D);
      bentoSubTextColor = const Color(0xFF49454F);
      bentoHighlightColor = const Color(0xFF6750A4);
    } else {
      switch (spot.type) {
        case SpotType.lab:
          bentoContainerColor = const Color(0xFFE8DEF8);
          bentoBorderColor = const Color(0xFFD0BCFF);
          bentoTextColor = const Color(0xFF1D1B20);
          bentoSubTextColor = const Color(0xFF49454F);
          bentoHighlightColor = const Color(0xFF6750A4);
          break;
        case SpotType.classroom:
          bentoContainerColor = const Color(0xFFFFD8E4);
          bentoBorderColor = const Color(0xFFF9BBD0);
          bentoTextColor = const Color(0xFF31111D);
          bentoSubTextColor = const Color(0xFF5E3F4C);
          bentoHighlightColor = const Color(0xFFB3261E);
          break;
        case SpotType.amenity:
          bentoContainerColor = const Color(0xFFD3E3FD);
          bentoBorderColor = const Color(0xFFA8C7FA);
          bentoTextColor = const Color(0xFF041E49);
          bentoSubTextColor = const Color(0xFF2B4365);
          bentoHighlightColor = const Color(0xFF0B57D0);
          break;
        case SpotType.office:
          bentoContainerColor = const Color(0xFFF3EDF7);
          bentoBorderColor = const Color(0xFFCAC4D0);
          bentoTextColor = const Color(0xFF1D1B20);
          bentoSubTextColor = const Color(0xFF49454F);
          bentoHighlightColor = const Color(0xFF6750A4);
          break;
      }
    }

    return Card(
      color: bentoContainerColor,
      shape: RoundedRectangleBorder(
        borderRadius: BorderRadius.circular(24),
        side: BorderSide(color: bentoBorderColor.withOpacity(0.8)),
      ),
      margin: const EdgeInsets.only(bottom: 12.0),
      clipBehavior: Clip.antiAlias,
      child: InkWell(
        onTap: onItemClick,
        child: Padding(
          padding: const EdgeInsets.all(18.0),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            children: [
              Row(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Expanded(
                    child: Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Text(
                          spot.name,
                          style: TextStyle(
                            fontSize: 16,
                            fontWeight: FontWeight.bold,
                            color: bentoTextColor,
                          ),
                        ),
                        Text(
                          '${spot.getFloorString()} • ${spot.department}',
                          style: TextStyle(
                            fontWeight: FontWeight.bold,
                            color: bentoSubTextColor,
                            fontSize: 12,
                          ),
                        )
                      ],
                    ),
                  ),
                  IconButton(
                    onPressed: onToggleSave,
                    icon: Icon(
                      isSaved ? Icons.bookmark : Icons.bookmark_border,
                      color: isSaved ? bentoHighlightColor : bentoSubTextColor.withOpacity(0.6),
                    ),
                  )
                ],
              ),
              const SizedBox(height: 8),
              Text(
                spot.description,
                style: TextStyle(
                  color: bentoSubTextColor,
                  fontSize: 12,
                  height: 1.4,
                ),
                maxLines: isSelected ? 5 : 2,
                overflow: TextOverflow.ellipsis,
              ),

              // Expanded block when selected
              if (isSelected) ...[
                const SizedBox(height: 12),
                Divider(color: bentoBorderColor.withOpacity(0.5)),
                const SizedBox(height: 10),
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    Text(
                      'Distance: ${getDistance()}',
                      style: TextStyle(
                        fontFamily: 'monospace',
                        fontSize: 11,
                        color: bentoHighlightColor,
                        fontWeight: FontWeight.bold,
                      ),
                    ),
                    ElevatedButton.icon(
                      style: ElevatedButton.styleFrom(
                        backgroundColor: const Color(0xFF6750A4),
                        foregroundColor: Colors.white,
                        shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
                        padding: const EdgeInsets.symmetric(horizontal: 14),
                      ),
                      onPressed: onStartNavigation,
                      icon: const Icon(Icons.directions_walk, size: 16),
                      label: const Text('WALK', style: TextStyle(fontSize: 11, fontWeight: FontWeight.bold)),
                    )
                  ],
                )
              ]
            ],
          ),
        ),
      ),
    );
  }
}
