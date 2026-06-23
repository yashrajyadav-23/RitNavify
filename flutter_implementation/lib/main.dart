import 'package:flutter/material.dart';
import 'package:provider/provider.dart';
import 'data/campus_models.dart';
import 'viewmodel/campus_viewmodel.dart';
import 'ui/home_tab.dart';
import 'ui/location_tab.dart';
import 'ui/profile_tab.dart';

void main() {
  runApp(
    ChangeNotifierProvider(
      create: (context) => CampusViewModel(),
      child: const RitNavifyApp(),
    ),
  );
}

class RitNavifyApp extends StatelessWidget {
  const RitNavifyApp({super.key});

  @override
  Widget build(BuildContext context) {
    return MaterialApp(
      title: 'RitNavify',
      debugShowCheckedModeBanner: false,
      theme: ThemeData(
        useMaterial3: true,
        fontFamily: 'System',
        colorScheme: ColorScheme.fromSeed(
          seedColor: const Color(0xFF6750A4), // Lilac / Purple theme matching Compose M3
          brightness: Brightness.light,
          primary: const Color(0xFF6750A4),
          primaryContainer: const Color(0xFFEADDFF),
          onPrimaryContainer: const Color(0xFF21005D),
          surface: const Color(0xFFFEF7FF),
        ),
      ),
      home: const MainScreen(),
    );
  }
}

class MainScreen extends StatefulWidget {
  const MainScreen({super.key});

  @override
  State<MainScreen> createState() => _MainScreenState();
}

class _MainScreenState extends State<MainScreen> {
  int _currentIndex = 0;

  @override
  Widget build(BuildContext context) {
    final viewModel = Provider.of<CampusViewModel>(context);
    final notification = viewModel.activeNotification;

    final List<Widget> tabs = [
      HomeTab(onGoToSearch: () {
        setState(() {
          _currentIndex = 1;
        });
      }),
      const LocationTab(),
      ProfileTab(onNavigateToMap: () {
        setState(() {
          _currentIndex = 1;
        });
      }),
    ];

    return Scaffold(
      backgroundColor: const Color(0xFFFEF7FF),
      appBar: AppBar(
        title: Row(
          children: [
            const Icon(Icons.explore_outlined, color: Color(0xFF6750A4), size: 28),
            const SizedBox(width: 8),
            Column(
              crossAxisAlignment: CrossAxisAlignment.start,
              children: const [
                Text(
                  'RitNavify',
                  style: TextStyle(fontWeight: FontWeight.black, fontSize: 20, letterSpacing: -0.5),
                ),
                Text(
                  'RIT Campus Companion',
                  style: TextStyle(fontSize: 11, fontWeight: FontWeight.bold, color: Colors.grey),
                ),
              ],
            ),
          ],
        ),
        backgroundColor: Colors.white,
        elevation: 0,
        surfaceTintColor: Colors.transparent,
        border: const Border(
          bottom: BorderSide(color: Color(0xFFCAC4D0), width: 0.5),
        ),
      ),
      body: Stack(
        children: [
          // Current Selected Tab
          tabs[_currentIndex],

          // Animated Global Event / Proximity Notification Banner Overlay (Bottom of View)
          if (notification != null)
            AnimatedPositioned(
              duration: const Duration(milliseconds: 300),
              bottom: 16,
              left: 16,
              right: 16,
              child: Dismissible(
                key: Key(notification.id),
                onDismissed: (_) {
                  viewModel.dismissNotification();
                },
                child: Card(
                  color: const Color(0xFF21005D), // Dark purple focus color
                  shape: RoundedRectangleBorder(
                    borderRadius: BorderRadius.circular(24),
                    side: const BorderSide(color: Color(0xFFEADDFF), width: 1.5),
                  ),
                  elevation: 8,
                  child: Padding(
                    padding: const EdgeInsets.all(16.0),
                    child: Column(
                      mainAxisSize: MainAxisSize.min,
                      crossAxisAlignment: CrossAxisAlignment.start,
                      children: [
                        Row(
                          children: [
                            const Icon(
                              Icons.notifications_active,
                              color: Color(0xFFFFD8E4),
                              size: 20,
                            ),
                            const SizedBox(width: 8),
                            const Text(
                              'CAMPUS PROXIMITY EVENT',
                              style: TextStyle(
                                fontSize: 10,
                                fontWeight: FontWeight.black,
                                color: Color(0xFFFFD8E4),
                                letterSpacing: 0.5,
                              ),
                            ),
                            const Spacer(),
                            IconButton(
                              padding: EdgeInsets.zero,
                              constraints: const BoxConstraints(),
                              icon: const Icon(Icons.close, color: Colors.white60, size: 16),
                              onPressed: () {
                                viewModel.dismissNotification();
                              },
                            )
                          ],
                        ),
                        const SizedBox(height: 8),
                        Text(
                          notification.title,
                          style: const TextStyle(
                            fontSize: 15,
                            fontWeight: FontWeight.bold,
                            color: Colors.white,
                          ),
                        ),
                        const SizedBox(height: 2),
                        Text(
                          'Location: ${notification.customLocationName}',
                          style: const TextStyle(
                            fontSize: 11,
                            fontWeight: FontWeight.bold,
                            color: Color(0xFFEADDFF),
                          ),
                        ),
                        const SizedBox(height: 6),
                        Text(
                          notification.description,
                          style: const TextStyle(
                            fontSize: 12,
                            color: Color(0xFFEADDFF),
                            height: 1.4,
                          ),
                        ),
                      ],
                    ),
                  ),
                ),
              ),
            ),
        ],
      ),
      bottomNavigationBar: NavigationBar(
        selectedIndex: _currentIndex,
        onDestinationSelected: (idx) {
          setState(() {
            _currentIndex = idx;
          });
        },
        backgroundColor: Colors.white,
        indicatorColor: const Color(0xFFEADDFF),
        destinations: const [
          NavigationDestination(
            icon: Icon(Icons.home_outlined),
            selectedIcon: Icon(Icons.home, color: Color(0xFF21005D)),
            label: 'Home',
          ),
          NavigationDestination(
            icon: Icon(Icons.place_outlined),
            selectedIcon: Icon(Icons.place, color: Color(0xFF21005D)),
            label: 'Location',
          ),
          NavigationDestination(
            icon: Icon(Icons.account_circle_outlined),
            selectedIcon: Icon(Icons.account_circle, color: Color(0xFF21005D)),
            label: 'Profile',
          ),
        ],
      ),
    );
  }
}
