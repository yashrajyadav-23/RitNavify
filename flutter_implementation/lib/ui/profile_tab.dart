import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../viewmodel/campus_viewmodel.dart';
import '../data/campus_models.dart';

class ProfileTab extends StatelessWidget {
  final VoidCallback onNavigateToMap;

  const ProfileTab({super.key, required this.onNavigateToMap});

  @override
  Widget build(BuildContext context) {
    final viewModel = Provider.of<CampusViewModel>(context);
    final savedSpots = viewModel.favoriteSpots;

    return ListView(
      padding: const EdgeInsets.all(16.0),
      children: [
        // 1. Profile Header Box
        Card(
          color: const Color(0xFFF3EDF7),
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(32),
            side: BorderSide(color: const Color(0xFFCAC4D0).withOpacity(0.6)),
          ),
          child: Padding(
            padding: const EdgeInsets.all(24.0),
            child: Column(
              children: [
                // Avatar placeholder
                Container(
                  width: 72,
                  height: 72,
                  decoration: const BoxDecoration(
                    color: Color(0xFF6750A4),
                    shape: BoxShape.circle,
                  ),
                  alignment: Alignment.center,
                  child: const Text(
                    'YY',
                    style: TextStyle(
                      color: Colors.white,
                      fontSize: 24,
                      fontWeight: FontWeight.black,
                    ),
                  ),
                ),
                const SizedBox(height: 16),
                const Text(
                  'Yashraj Yadav',
                  style: TextStyle(
                    fontSize: 20,
                    fontWeight: FontWeight.bold,
                    color: Color(0xFF1D1B20),
                  ),
                ),
                const Text(
                  'RIT Campus Companion (Local Profile)',
                  style: TextStyle(
                    fontWeight: FontWeight.bold,
                    color: Color(0xFF6750A4),
                    fontSize: 13,
                  ),
                ),
                const SizedBox(height: 20),

                // Statistics row
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceEvenly,
                  children: [
                    _buildStatItem('Saved Spots', savedSpots.length.toString()),
                    _buildStatItem('Walk Mode', viewModel.isSimulationMode ? 'Simulated' : 'Actual GPS'),
                    _buildStatItem('Active Transit', viewModel.isNavigatingTo != null ? 'Yes' : 'No'),
                  ],
                )
              ],
            ),
          ),
        ),
        const SizedBox(height: 24),

        // 2. Saved spots header
        const Padding(
          padding: EdgeInsets.symmetric(horizontal: 4),
          child: Text(
            'Frequently Visited Spots',
            style: TextStyle(
              fontSize: 18,
              fontWeight: FontWeight.bold,
              color: Color(0xFF1D1B20),
            ),
          ),
        ),
        const SizedBox(height: 12),

        // List favorite spots or show empty slate
        if (savedSpots.isEmpty)
          Card(
            color: const Color(0xFFF3EDF7),
            shape: RoundedRectangleBorder(
              borderRadius: BorderRadius.circular(32),
              side: BorderSide(color: const Color(0xFFCAC4D0).withOpacity(0.6)),
            ),
            child: Padding(
              padding: const EdgeInsets.all(28.0),
              child: Column(
                children: const [
                  Icon(Icons.bookmark_border, size: 44, color: Color(0xFFCAC4D0)),
                  SizedBox(height: 10),
                  Text(
                    'No pinned favorites yet',
                    style: TextStyle(
                      fontSize: 14,
                      fontWeight: FontWeight.bold,
                      color: Color(0xFF1D1B20),
                    ),
                  ),
                  SizedBox(height: 6),
                  Text(
                    'Go to the \'Location\' search tab, select any classroom or lab, and tap the bookmark ribbon to list them here for quick transit.',
                    style: TextStyle(
                      color: Color(0xFF49454F),
                      fontSize: 12,
                      height: 1.5,
                    ),
                    textAlign: TextAlign.center,
                  ),
                ],
              ),
            ),
          )
        else
          ...savedSpots.map((spot) {
            Color bentoContainerColor;
            Color bentoBorderColor;
            Color bentoTextColor;
            Color bentoSubTextColor;

            switch (spot.type) {
              case SpotType.lab:
                bentoContainerColor = const Color(0xFFE8DEF8);
                bentoBorderColor = const Color(0xFFD0BCFF);
                bentoTextColor = const Color(0xFF1D1B20);
                bentoSubTextColor = const Color(0xFF49454F);
                break;
              case SpotType.classroom:
                bentoContainerColor = const Color(0xFFFFD8E4);
                bentoBorderColor = const Color(0xFFF9BBD0);
                bentoTextColor = const Color(0xFF31111D);
                bentoSubTextColor = const Color(0xFF5E3F4C);
                break;
              case SpotType.amenity:
                bentoContainerColor = const Color(0xFFD3E3FD);
                bentoBorderColor = const Color(0xFFA8C7FA);
                bentoTextColor = const Color(0xFF041E49);
                bentoSubTextColor = const Color(0xFF2B4365);
                break;
              case SpotType.office:
                bentoContainerColor = const Color(0xFFF3EDF7);
                bentoBorderColor = const Color(0xFFCAC4D0);
                bentoTextColor = const Color(0xFF1D1B20);
                bentoSubTextColor = const Color(0xFF49454F);
                break;
            }

            return Card(
              key: ValueKey(spot.id),
              color: bentoContainerColor,
              shape: RoundedRectangleBorder(
                borderRadius: BorderRadius.circular(24),
                side: BorderSide(color: bentoBorderColor.withOpacity(0.8)),
              ),
              margin: const EdgeInsets.only(bottom: 12),
              child: Padding(
                padding: const EdgeInsets.all(16.0),
                child: Row(
                  children: [
                    Container(
                      width: 40,
                      height: 40,
                      decoration: BoxDecoration(
                        color: bentoBorderColor.withOpacity(0.4),
                        borderRadius: BorderRadius.circular(12),
                      ),
                      alignment: Alignment.center,
                      child: Icon(Icons.bookmark, color: bentoTextColor, size: 18),
                    ),
                    const SizedBox(width: 12),
                    Expanded(
                      child: Column(
                        crossAxisAlignment: CrossAxisAlignment.start,
                        children: [
                          Text(
                            spot.name,
                            style: TextStyle(
                              fontSize: 15,
                              fontWeight: FontWeight.bold,
                              color: bentoTextColor,
                            ),
                          ),
                          Text(
                            '${spot.getFloorString()} • ${spot.department}',
                            style: TextStyle(
                              fontWeight: FontWeight.bold,
                              color: bentoSubTextColor,
                              fontSize: 11,
                            ),
                          )
                        ],
                      ),
                    ),
                    IconButton(
                      icon: const Icon(Icons.directions, color: Color(0xFF6750A4), size: 24),
                      onPressed: () {
                        viewModel.selectSpot(spot);
                        viewModel.startNavigation(spot);
                        onNavigateToMap();
                      },
                    ),
                    IconButton(
                      icon: const Icon(Icons.delete_outline, color: Color(0xFFB3261E), size: 24),
                      onPressed: () {
                        viewModel.toggleSaveSpot(spot);
                      },
                    ),
                  ],
                ),
              ),
            );
          }).toList(),

        const SizedBox(height: 16),

        // 3. Offline Navigation Guides card
        Card(
          color: const Color(0xFFE8DEF8),
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(32),
            side: BorderSide(color: const Color(0xFFD0BCFF).withOpacity(0.8)),
          ),
          child: Padding(
            padding: const EdgeInsets.all(24.0),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Row(
                  children: const [
                    Icon(Icons.info, color: Color(0xFF6750A4), size: 20),
                    SizedBox(width: 8),
                    Text(
                      'Campus Offline Navigation Guide',
                      style: TextStyle(
                        fontSize: 14,
                        fontWeight: FontWeight.bold,
                        color: Color(0xFF1D1B20),
                      ),
                    ),
                  ],
                ),
                const SizedBox(height: 10),
                const Text(
                  '1. Internet connection is optional. Coordinates, map shapes, events, and saved favorites are cached dynamically locally on standard device memory.\n'
                  '2. Real-time GPS coordinates updates and distance details require Fused Location permissions (Standard system prompt).\n'
                  '3. Guided walking ETA represents standard pedestrian transit averages (approx. 80 meters per minute speed estimation).',
                  style: TextStyle(
                    fontSize: 12,
                    fontWeight: FontWeight.medium,
                    color: Color(0xFF49454F),
                    height: 1.5,
                  ),
                ),
              ],
            ),
          ),
        )
      ],
    );
  }

  Widget _buildStatItem(String label, String value) {
    return Column(
      mainAxisSize: MainAxisSize.min,
      children: [
        Text(
          value,
          style: const TextStyle(
            fontSize: 18,
            fontWeight: FontWeight.bold,
            color: Color(0xFF1D1B20),
          ),
        ),
        Text(
          label,
          style: const TextStyle(
            fontWeight: FontWeight.bold,
            color: Color(0xFF49454F),
            fontSize: 11,
          ),
        )
      ],
    );
  }
}
