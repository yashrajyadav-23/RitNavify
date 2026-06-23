package com.example.data

data class CampusEvent(
    val id: String,
    val title: String,
    val description: String,
    val spotId: String, // CampusSpot.id if matchable
    val customLocationName: String,
    val dateTime: String,
    val category: String, // "Tech", "Cultural", "Sports", "Academic"
    val imagePlaceholderId: Int = 0 // Future use if needed
)

object EventData {
    val events = listOf(
        CampusEvent(
            id = "evt_hackathon",
            title = "RIT Pinnacle Hackathon",
            description = "A 24-hour national-level coding sprint where students build smart software answers for actual industrial and municipal hurdles.",
            spotId = "cse_coding_club",
            customLocationName = "Coding Club, CSE Block 2nd Floor",
            dateTime = "June 25, 09:00 AM",
            category = "Tech"
        ),
        CampusEvent(
            id = "evt_workshop",
            title = "Aerodynamic Design Workshop",
            description = "Practical demonstration of aerospace structures and CFD modeling using advanced fluids solvers.",
            spotId = "mech_cad_cam",
            customLocationName = "Mech Computer Lab, Ground Floor",
            dateTime = "June 28, 11:30 AM",
            category = "Academic"
        ),
        CampusEvent(
            id = "evt_cultural",
            title = "RIT Spark: Annual Cultural Showcase",
            description = "A grand celebration of music, dramatic arts, dance ensembles and technical showcases featuring talented clubs from across Maharashtra.",
            spotId = "sports_gymkhana",
            customLocationName = "RIT Gymkhana & Amphitheatre",
            dateTime = "July 02, 05:00 PM",
            category = "Cultural"
        ),
        CampusEvent(
            id = "evt_iot_iot",
            title = "Smart Hardware Ideation Boot Camp",
            description = "Hands-on ideation jam working with MicroPython boards, wireless transceiver meshes, and sensory chips.",
            spotId = "entc_iot_lab",
            customLocationName = "IoT Research Lab, ENTC Block",
            dateTime = "July 05, 02:00 PM",
            category = "Tech"
        ),
        CampusEvent(
            id = "evt_sports",
            title = "Inter-College Cricket & Football Finals",
            description = "Support RIT Tigers in the ultimate championship match. Hot food, energetic cheering zones, and trophies.",
            spotId = "sports_gymkhana",
            customLocationName = "RIT Sports Complex & Playground",
            dateTime = "July 10, 10:00 AM",
            category = "Sports"
        )
    )
}
