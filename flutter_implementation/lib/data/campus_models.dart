enum SpotType {
  lab,
  classroom,
  amenity,
  office,
}

class CampusSpot {
  final String id;
  final String name;
  final SpotType type;
  final String department;
  final int floor;
  final String description;
  final double mapX;
  final double mapY;
  final double latitude;
  final double longitude;

  CampusSpot({
    required this.id,
    required this.name,
    required this.type,
    required this.department,
    required this.floor,
    required this.description,
    required this.mapX,
    required this.mapY,
    required this.latitude,
    required this.longitude,
  });

  String getFloorString() {
    switch (floor) {
      case 0:
        return 'Ground Floor';
      case 1:
        return '1st Floor';
      case 2:
        return '2nd Floor';
      default:
        return 'Floor $floor';
    }
  }
}

class CampusEvent {
  final String id;
  final String title;
  final String description;
  final String spotId;
  final String customLocationName;
  final String dateTime;
  final String category;

  CampusEvent({
    required this.id,
    required this.title,
    required this.description,
    required this.spotId,
    required this.customLocationName,
    required this.dateTime,
    required this.category,
  });
}

class CampusData {
  static const double campusLat = 17.046345;
  static const double campusLng = 74.269123;

  static final List<CampusSpot> spots = [
    CampusSpot(
      id: 'cse_aiml_lab',
      name: 'Advanced AI & ML Lab',
      type: SpotType.lab,
      department: 'Computer Science & Eng',
      floor: 1,
      description: 'High-performance computing systems for deep learning and neural networks research.',
      mapX: 250.0,
      mapY: 300.0,
      latitude: 17.046800,
      longitude: 74.268700,
    ),
    CampusSpot(
      id: 'cse_dbms_lab',
      name: 'DBMS & Network Lab',
      type: SpotType.lab,
      department: 'Computer Science & Eng',
      floor: 1,
      description: 'Computer lab dedicated to database engineering and network configuration practicals.',
      mapX: 220.0,
      mapY: 340.0,
      latitude: 17.046700,
      longitude: 74.268600,
    ),
    CampusSpot(
      id: 'cse_coding_club',
      name: 'Coding Club & Hackathon Arena',
      type: SpotType.amenity,
      department: 'Computer Science & Eng',
      floor: 2,
      description: 'Collaborative co-working space supporting high-speed dev sessions and coding events.',
      mapX: 240.0,
      mapY: 260.0,
      latitude: 17.046900,
      longitude: 74.268800,
    ),
    CampusSpot(
      id: 'admin_director',
      name: 'Director & Admin Office',
      type: SpotType.office,
      department: 'Administration',
      floor: 0,
      description: 'Main administrative wing, Director\'s office and registry desk.',
      mapX: 500.0,
      mapY: 480.0,
      latitude: 17.046345,
      longitude: 74.269123,
    ),
    CampusSpot(
      id: 'central_library',
      name: 'Central Library Block',
      type: SpotType.amenity,
      department: 'Central Academic',
      floor: 1,
      description: 'Multi-story library with vast online registries, group study spaces, and reference volumes.',
      mapX: 480.0,
      mapY: 560.0,
      latitude: 17.046100,
      longitude: 74.269200,
    ),
    CampusSpot(
      id: 'lecture_l101',
      name: 'Lecture Hall L-101',
      type: SpotType.classroom,
      department: 'Basic Sciences',
      floor: 0,
      description: 'Spacious lecture theater equipped with interactive smart board facilities.',
      mapX: 420.0,
      mapY: 460.0,
      latitude: 17.046400,
      longitude: 74.268900,
    ),
    CampusSpot(
      id: 'lecture_l102',
      name: 'Lecture Hall L-102',
      type: SpotType.classroom,
      department: 'Basic Sciences',
      floor: 0,
      description: 'Smart classroom for interactive seminars and general lectures.',
      mapX: 450.0,
      mapY: 440.0,
      latitude: 17.046450,
      longitude: 74.269000,
    ),
    CampusSpot(
      id: 'mech_workshop',
      name: 'Main Engineering Workshop',
      type: SpotType.lab,
      department: 'Mechanical Eng',
      floor: 0,
      description: 'Heavy machine tools, welding bays, foundry simulation and physical manufacturing equipment.',
      mapX: 750.0,
      mapY: 650.0,
      latitude: 17.045800,
      longitude: 74.269700,
    ),
    CampusSpot(
      id: 'mech_cad_cam',
      name: 'CAD & CAM Simulation Lab',
      type: SpotType.lab,
      department: 'Mechanical Eng',
      floor: 1,
      description: 'High-precision technical software workspace for computing product and aerodynamic structures.',
      mapX: 700.0,
      mapY: 600.0,
      latitude: 17.045950,
      longitude: 74.269550,
    ),
    CampusSpot(
      id: 'entc_iot_lab',
      name: 'IoT & Embedded Systems Lab',
      type: SpotType.lab,
      department: 'Electronics & Telecom',
      floor: 2,
      description: 'Microprocessors, microcontroller programming and wireless hardware testing suite.',
      mapX: 720.0,
      mapY: 280.0,
      latitude: 17.046750,
      longitude: 74.269600,
    ),
    CampusSpot(
      id: 'entc_vlsi_lab',
      name: 'VLSI & Chip Design Lab',
      type: SpotType.lab,
      department: 'Electronics & Telecom',
      floor: 1,
      description: 'FPGA board programming and advanced integrated circuit verification workstation.',
      mapX: 760.0,
      mapY: 320.0,
      latitude: 17.046650,
      longitude: 74.269800,
    ),
    CampusSpot(
      id: 'campus_canteen',
      name: 'Campus Canteen Oasis',
      type: SpotType.amenity,
      department: 'Logistics',
      floor: 0,
      description: 'Popular food hub serving quality beverages, traditional state staples, and snacks.',
      mapX: 150.0,
      mapY: 750.0,
      latitude: 17.045500,
      longitude: 74.267800,
    ),
    CampusSpot(
      id: 'sports_gymkhana',
      name: 'Sports Gymkhana & Arena',
      type: SpotType.amenity,
      department: 'Sports',
      floor: 0,
      description: 'Indoor sports facility with multi-gym setups, table tennis, and athletics office.',
      mapX: 520.0,
      mapY: 820.0,
      latitude: 17.045200,
      longitude: 74.269300,
    ),
  ];
}

class EventData {
  static final List<CampusEvent> events = [
    CampusEvent(
      id: 'evt_hackathon',
      title: 'RIT Pinnacle Hackathon',
      description: 'A 24-hour national-level coding sprint where students build smart software answers for actual industrial and municipal hurdles.',
      spotId: 'cse_coding_club',
      customLocationName: 'Coding Club, CSE Block 2nd Floor',
      dateTime: 'June 25, 09:00 AM',
      category: 'Tech',
    ),
    CampusEvent(
      id: 'evt_workshop',
      title: 'Aerodynamic Design Workshop',
      description: 'Practical demonstration of aerospace structures and CFD modeling using advanced fluids solvers.',
      spotId: 'mech_cad_cam',
      customLocationName: 'Mech Computer Lab, Ground Floor',
      dateTime: 'June 28, 11:30 AM',
      category: 'Academic',
    ),
    CampusEvent(
      id: 'evt_cultural',
      title: 'RIT Spark: Annual Cultural Showcase',
      description: 'A grand celebration of music, dramatic arts, dance ensembles and technical showcases featuring talented clubs from across Maharashtra.',
      spotId: 'sports_gymkhana',
      customLocationName: 'RIT Gymkhana & Amphitheatre',
      dateTime: 'July 02, 05:00 PM',
      category: 'Cultural',
    ),
    CampusEvent(
      id: 'evt_iot_iot',
      title: 'Smart Hardware Ideation Boot Camp',
      description: 'Hands-on ideation jam working with MicroPython boards, wireless transceiver meshes, and sensory chips.',
      spotId: 'entc_iot_lab',
      customLocationName: 'IoT Research Lab, ENTC Block',
      dateTime: 'July 05, 02:00 PM',
      category: 'Tech',
    ),
    CampusEvent(
      id: 'evt_sports',
      title: 'Inter-College Cricket & Football Finals',
      description: 'Support RIT Tigers in the ultimate championship match. Hot food, energetic cheering zones, and trophies.',
      spotId: 'sports_gymkhana',
      customLocationName: 'RIT Sports Complex & Playground',
      dateTime: 'July 10, 10:00 AM',
      category: 'Sports',
    ),
  ];
}
