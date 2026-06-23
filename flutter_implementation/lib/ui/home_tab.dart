import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import '../viewmodel/campus_viewmodel.dart';
import '../data/campus_models.dart';

class HomeTab extends StatelessWidget {
  final VoidCallback onGoToSearch;

  const HomeTab({super.key, required this.onGoToSearch});

  @override
  Widget build(BuildContext context) {
    final viewModel = Provider.of<CampusViewModel>(context);

    return ListView(
      padding: const EdgeInsets.all(16.0),
      children: [
        // 1. Decorative Sunset Header Backdrop
        Container(
          width: double.infinity,
          height: 140,
          decoration: BoxDecoration(
            borderRadius: BorderRadius.circular(32),
            gradient: const LinearGradient(
              colors: [
                Color(0xFFFFB280), // Peach sunset
                Color(0xFF6750A4), // Deep Purple
              ],
              begin: Alignment.topLeft,
              end: Alignment.bottomRight,
            ),
            border: Border.all(color: const Color(0xFFD0BCFF).withOpacity(0.5)),
            boxShadow: [
              BoxShadow(
                color: Colors.black.withOpacity(0.1),
                blurRadius: 10,
                offset: const Offset(0, 4),
              )
            ],
          ),
          padding: const EdgeInsets.all(24.0),
          child: Column(
            crossAxisAlignment: CrossAxisAlignment.start,
            mainAxisAlignment: MainAxisAlignment.center,
            children: const [
              Text(
                'RitNavify',
                style: TextStyle(
                  color: Colors.white,
                  fontSize: 28,
                  fontWeight: FontWeight.black,
                  letterSpacing: -0.5,
                ),
              ),
              SizedBox(height: 4),
              Text(
                'RIT Islampur offline-safe navigation hub',
                style: TextStyle(
                  color: Color(0xFFEADDFF),
                  fontSize: 12,
                  fontWeight: FontWeight.bold,
                ),
              ),
            ],
          ),
        ),
        const SizedBox(height: 16),

        // 2. Simulated Telemetry Panel
        Card(
          color: const Color(0xFFF3EDF7),
          shape: RoundedRectangleBorder(
            borderRadius: BorderRadius.circular(32),
            side: BorderSide(color: const Color(0xFFCAC4D0).withOpacity(0.6)),
          ),
          child: Padding(
            padding: const EdgeInsets.all(24.0),
            child: Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: [
                Row(
                  mainAxisAlignment: MainAxisAlignment.spaceBetween,
                  children: [
                    Column(
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: const [
                        Text(
                          'Simulated Telemetry',
                          style: TextStyle(
                            fontSize: 16,
                            fontWeight: FontWeight.bold,
                            color: Color(0xFF1D1B20),
                          ),
                        ),
                        Text(
                          'Provides automated drift coordinate ticks',
                          style: TextStyle(
                            fontSize: 12,
                            color: Color(0xFF49454F),
                          ),
                        ),
                      ],
                    ),
                    Switch(
                      value: viewModel.isSimulationMode,
                      onChanged: (val) {
                        viewModel.toggleSimulationMode(val);
                      },
                      activeColor: const Color(0xFF6750A4),
                    )
                  ],
                ),
                const SizedBox(height: 16),
                const Divider(color: Color(0xFFCAC4D0)),
                const SizedBox(height: 16),
                Row(
                  children: [
                    Expanded(
                      child: _buildTelemetryDetail(
                        label: 'LATITUDE',
                        value: viewModel.userLatitude.toStringAsFixed(6),
                      ),
                    ),
                    const SizedBox(width: 8),
                    Expanded(
                      child: _buildTelemetryDetail(
                        label: 'LONGITUDE',
                        value: viewModel.userLongitude.toStringAsFixed(6),
                      ),
                    ),
                  ],
                )
              ],
            ),
          ),
        ),
        const SizedBox(height: 16),

        // 3. About RIT bento box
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
              children: const [
                Text(
                  'About Rajarambapu Institute of Technology',
                  style: TextStyle(
                    fontSize: 14,
                    fontWeight: FontWeight.black,
                    color: Color(0xFF21005D),
                  ),
                ),
                SizedBox(height: 8),
                Text(
                  'RIT Islampur stands as a premier autonomous technological campus in western Maharashtra. Rebuilt offline-first, this map operates independently of mobile carrier grids for smooth student and faculty guidance.',
                  style: TextStyle(
                    fontSize: 12,
                    color: Color(0xFF49454F),
                    height: 1.5,
                  ),
                ),
              ],
            ),
          ),
        ),
        const SizedBox(height: 20),

        // 4. Campus Events & Alerts
        const Padding(
          padding: EdgeInsets.symmetric(horizontal: 4.0),
          child: Text(
            'Campus Events & Alerts',
            style: TextStyle(
              fontSize: 18,
              fontWeight: FontWeight.bold,
              color: Color(0xFF1D1B20),
            ),
          ),
        ),
        const SizedBox(height: 12),

        // List out the events
        ...EventData.events.map((evt) {
          final isNavigatingToTarget = viewModel.isNavigatingTo?.id == evt.spotId;

          return Card(
            key: ValueKey(evt.id),
            color: const Color(0xFFFFD8E4), // Pale Pink/Red color matching our Bento aesthetic
            shape: RoundedRectangleBorder(
              borderRadius: BorderRadius.circular(24),
              side: BorderSide(color: const Color(0xFFF9BBD0).withOpacity(0.8)),
            ),
            margin: const EdgeInsets.only(bottom: 12.0),
            child: Padding(
              padding: const EdgeInsets.all(18.0),
              child: Column(
                crossAxisAlignment: CrossAxisAlignment.start,
                children: [
                  Row(
                    mainAxisAlignment: MainAxisAlignment.spaceBetween,
                    children: [
                      Container(
                        decoration: BoxDecoration(
                          color: _getCategoryColor(evt.category),
                          borderRadius: BorderRadius.circular(12),
                        ),
                        padding: const EdgeInsets.symmetric(horizontal: 10, vertical: 4),
                        child: Text(
                          evt.category.toUpperCase(),
                          style: const TextStyle(
                            color: Colors.white,
                            fontSize: 9,
                            fontWeight: FontWeight.black,
                          ),
                        ),
                      ),
                      Text(
                        evt.dateTime,
                        style: const TextStyle(
                          fontSize: 11,
                          fontWeight: FontWeight.bold,
                          color: Color(0xFF5E3F4C),
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 10),
                  Text(
                    evt.title,
                    style: const TextStyle(
                      fontSize: 15,
                      fontWeight: FontWeight.bold,
                      color: Color(0xFF31111D),
                    ),
                  ),
                  const SizedBox(height: 4),
                  Row(
                    children: [
                      const Icon(Icons.place_outlined, size: 14, color: Color(0xFF5E3F4C)),
                      const SizedBox(width: 4),
                      Expanded(
                        child: Text(
                          evt.customLocationName,
                          style: const TextStyle(
                            fontSize: 12,
                            fontWeight: FontWeight.bold,
                            color: Color(0xFF5E3F4C),
                          ),
                        ),
                      ),
                    ],
                  ),
                  const SizedBox(height: 8),
                  Text(
                    evt.description,
                    style: const TextStyle(
                      fontSize: 12,
                      color: Color(0xFF5E3F4C),
                      height: 1.4,
                    ),
                  ),
                  const SizedBox(height: 12),
                  Row(
                    mainAxisAlignment: MainAxisAlignment.end,
                    children: [
                      ElevatedButton.icon(
                        style: ElevatedButton.styleFrom(
                          backgroundColor: const Color(0xFF6750A4),
                          foregroundColor: Colors.white,
                          shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
                          padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 8),
                        ),
                        onPressed: () {
                          // Find matching spot and center it on Map!
                          final matchedSpot = CampusData.spots.firstWhere(
                            (spot) => spot.id == evt.spotId,
                            orElse: () => CampusData.spots.first,
                          );
                          viewModel.selectSpot(matchedSpot);
                          onGoToSearch();
                        },
                        icon: const Icon(Icons.map, size: 14),
                        label: const Text('FIND', style: TextStyle(fontSize: 11, fontWeight: FontWeight.bold)),
                      ),
                      const SizedBox(width: 8),
                      OutlinedButton.icon(
                        style: OutlinedButton.styleFrom(
                          foregroundColor: const Color(0xFFB3261E),
                          side: const BorderSide(color: Color(0xFFF9BBD0)),
                          shape: RoundedRectangleBorder(borderRadius: BorderRadius.circular(12)),
                          padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 8),
                        ),
                        onPressed: () {
                          viewModel.triggerMockNotification(evt);
                        },
                        icon: const Icon(Icons.notification_important, size: 14),
                        label: const Text('TEST BANNER', style: TextStyle(fontSize: 11, fontWeight: FontWeight.bold)),
                      ),
                    ],
                  )
                ],
              ),
            ),
          );
        }).toList(),
      ],
    );
  }

  Widget _buildTelemetryDetail({required String label, required String value}) {
    return Container(
      decoration: BoxDecoration(
        color: Colors.white,
        borderRadius: BorderRadius.circular(16),
        border: Border.all(color: const Color(0xFFCAC4D0)),
      ),
      padding: const EdgeInsets.symmetric(horizontal: 14, vertical: 12),
      child: Column(
        crossAxisAlignment: CrossAxisAlignment.start,
        children: [
          Text(
            label,
            style: const TextStyle(
              fontSize: 10,
              fontWeight: FontWeight.black,
              color: Color(0xFF6750A4),
            ),
          ),
          const SizedBox(height: 2),
          Text(
            value,
            style: const TextStyle(
              fontSize: 14,
              fontFamily: 'monospace',
              fontWeight: FontWeight.bold,
              color: Color(0xFF1D1B20),
            ),
          )
        ],
      ),
    );
  }

  Color _getCategoryColor(String cat) {
    switch (cat.toLowerCase()) {
      case 'tech':
        return const Color(0xFF21005D);
      case 'academic':
        return const Color(0xFF0F5257);
      case 'cultural':
        return const Color(0xFFB3261E);
      case 'sports':
        return const Color(0xFF0B57D0);
      default:
        return const Color(0xFF6750A4);
    }
  }
}
