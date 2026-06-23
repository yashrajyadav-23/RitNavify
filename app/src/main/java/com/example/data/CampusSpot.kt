package com.example.data

enum class SpotType {
    LAB,
    CLASSROOM,
    AMENITY,
    OFFICE
}

data class CampusSpot(
    val id: String,
    val name: String,
    val type: SpotType,
    val department: String,
    val floor: Int,
    val description: String,
    val mapX: Float, // Relative X coordinate for custom canvas map (0f to 1000f)
    val mapY: Float, // Relative Y coordinate for custom canvas map (0f to 1000f)
    val latitude: Double,  // Real world Latitude for GPS
    val longitude: Double  // Real world Longitude for GPS
) {
    fun getFloorString(): String {
        return when (floor) {
            0 -> "Ground Floor"
            1 -> "1st Floor"
            2 -> "2nd Floor"
            else -> "Floor $floor"
        }
    }
}

object CampusData {
    // RIT Islampur Central coordinates roughly at 17.046345, 74.269123
    const val CAMPUS_LAT = 17.046345
    const val CAMPUS_LNG = 74.269123

    val spots = listOf(
        // CSE & IT Block (Offset North-West on Canvas Map)
        CampusSpot(
            id = "cse_aiml_lab",
            name = "Advanced AI & ML Lab",
            type = SpotType.LAB,
            department = "Computer Science & Eng",
            floor = 1,
            description = "High-performance computing systems for deep learning and neural networks research.",
            mapX = 250f,
            mapY = 300f,
            latitude = 17.046800,
            longitude = 74.268700
        ),
        CampusSpot(
            id = "cse_dbms_lab",
            name = "DBMS & Network Lab",
            type = SpotType.LAB,
            department = "Computer Science & Eng",
            floor = 1,
            description = "Computer lab dedicated to database engineering and network configuration practicals.",
            mapX = 220f,
            mapY = 340f,
            latitude = 17.046700,
            longitude = 74.268600
        ),
        CampusSpot(
            id = "cse_coding_club",
            name = "Coding Club & Hackathon Arena",
            type = SpotType.AMENITY,
            department = "Computer Science & Eng",
            floor = 2,
            description = "Collaborative co-working space supporting high-speed dev sessions and coding events.",
            mapX = 240f,
            mapY = 260f,
            latitude = 17.046900,
            longitude = 74.268800
        ),

        // Main Academic & Admin Block (Center on Canvas)
        CampusSpot(
            id = "admin_director",
            name = "Director & Admin Office",
            type = SpotType.OFFICE,
            department = "Administration",
            floor = 0,
            description = "Main administrative wing, Director's office and registry desk.",
            mapX = 500f,
            mapY = 480f,
            latitude = 17.046345,
            longitude = 74.269123
        ),
        CampusSpot(
            id = "central_library",
            name = "Central Library Block",
            type = SpotType.AMENITY,
            department = "Central Academic",
            floor = 1,
            description = "Multi-story library with vast online registries, group study spaces, and reference volumes.",
            mapX = 480f,
            mapY = 560f,
            latitude = 17.046100,
            longitude = 74.269200
        ),
        CampusSpot(
            id = "lecture_l101",
            name = "Lecture Hall L-101",
            type = SpotType.CLASSROOM,
            department = "Basic Sciences",
            floor = 0,
            description = "Spacious lecture theater equipped with interactive smart board facilities.",
            mapX = 420f,
            mapY = 460f,
            latitude = 17.046400,
            longitude = 74.268900
        ),
        CampusSpot(
            id = "lecture_l102",
            name = "Lecture Hall L-102",
            type = SpotType.CLASSROOM,
            department = "Basic Sciences",
            floor = 0,
            description = "Smart classroom for interactive seminars and general lectures.",
            mapX = 450f,
            mapY = 440f,
            latitude = 17.046450,
            longitude = 74.269000
        ),

        // Mechanical Wing (South-East on Canvas)
        CampusSpot(
            id = "mech_workshop",
            name = "Main Engineering Workshop",
            type = SpotType.LAB,
            department = "Mechanical Eng",
            floor = 0,
            description = "Heavy machine tools, welding bays, foundry simulation and physical manufacturing equipment.",
            mapX = 750f,
            mapY = 650f,
            latitude = 17.045800,
            longitude = 74.269700
        ),
        CampusSpot(
            id = "mech_cad_cam",
            name = "CAD & CAM Simulation Lab",
            type = SpotType.LAB,
            department = "Mechanical Eng",
            floor = 1,
            description = "High-precision technical software workspace for computing product and aerodynamic structures.",
            mapX = 700f,
            mapY = 600f,
            latitude = 17.045950,
            longitude = 74.269550
        ),

        // Electronics & Telecom Wing (North-East on Canvas)
        CampusSpot(
            id = "entc_iot_lab",
            name = "IoT & Embedded Systems Lab",
            type = SpotType.LAB,
            department = "Electronics & Telecom",
            floor = 2,
            description = "Microprocessors, microcontroller programming and wireless hardware testing suite.",
            mapX = 720f,
            mapY = 280f,
            latitude = 17.046750,
            longitude = 74.269600
        ),
        CampusSpot(
            id = "entc_vlsi_lab",
            name = "VLSI & Chip Design Lab",
            type = SpotType.LAB,
            department = "Electronics & Telecom",
            floor = 1,
            description = "FPGA board programming and advanced integrated circuit verification workstation.",
            mapX = 760f,
            mapY = 320f,
            latitude = 17.046650,
            longitude = 74.269800
        ),

        // Hospitality & Recreation
        CampusSpot(
            id = "campus_canteen",
            name = "Campus Canteen Oasis",
            type = SpotType.AMENITY,
            department = "Logistics",
            floor = 0,
            description = "Popular food hub serving quality beverages, traditional state staples, and snacks.",
            mapX = 150f,
            mapY = 750f,
            latitude = 17.045500,
            longitude = 74.267800
        ),
        CampusSpot(
            id = "sports_gymkhana",
            name = "Sports Gymkhana & Arena",
            type = SpotType.AMENITY,
            department = "Sports",
            floor = 0,
            description = "Indoor sports facility with multi-gym setups, table tennis, and athletics office.",
            mapX = 520f,
            mapY = 820f,
            latitude = 17.045200,
            longitude = 74.269300
        )
    )
}
