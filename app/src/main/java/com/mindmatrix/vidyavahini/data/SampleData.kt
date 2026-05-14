package com.mindmatrix.vidyavahini.data

import com.mindmatrix.vidyavahini.data.model.Stop
import com.mindmatrix.vidyavahini.data.model.TransportRoute

/**
 * Offline-first demo routes. Admins can replace these from Firebase /routes.
 */
object SampleData {
    val routes = listOf(
        TransportRoute(
            id = "college_hassan_vtu_01",
            routeType = "COLLEGE",
            nameKn = "ಹಾಸನ - VTU ಕಾಲೇಜು ಮಾರ್ಗ",
            nameEn = "Hassan - VTU College Route",
            stops = listOf(
                Stop("hassan_bus_stand", "ಹಾಸನ ಬಸ್ ನಿಲ್ದಾಣ", "Hassan Bus Stand", 0, 0, 13.0068, 76.0996),
                Stop("b_m_road", "ಬಿ.ಎಂ. ರಸ್ತೆ", "B.M. Road", 1, 8, 13.0038, 76.1121),
                Stop("salagame_gate", "ಸಾಲಗಾಮೆ ಗೇಟ್", "Salagame Gate", 2, 18, 12.9905, 76.1390),
                Stop("engineering_college", "ಎಂಜಿನಿಯರಿಂಗ್ ಕಾಲೇಜು", "Engineering College", 3, 30, 12.9717, 76.1555),
                Stop("vtu_campus", "VTU ಕ್ಯಾಂಪಸ್", "VTU Campus", 4, 38, 12.9667, 76.1603)
            )
        ),
        TransportRoute(
            id = "school_arkalgud_01",
            routeType = "SCHOOL",
            nameKn = "ಅರಕಲಗೂಡು - ಶಾಲಾ ಮಾರ್ಗ",
            nameEn = "Arkalgud - School Route",
            stops = listOf(
                Stop("arkalgud_stand", "ಅರಕಲಗೂಡು ನಿಲ್ದಾಣ", "Arkalgud Stand", 0, 0, 12.7615, 76.0603),
                Stop("kattaya_cross", "ಕಟ್ಟಾಯ ಕ್ರಾಸ್", "Kattaya Cross", 1, 12, 12.7900, 76.0747),
                Stop("village_temple", "ಗ್ರಾಮದ ದೇವಾಲಯ", "Village Temple", 2, 22, 12.8120, 76.0862),
                Stop("school_gate", "ಶಾಲೆ ಗೇಟ್", "School Gate", 3, 34, 12.8300, 76.0927)
            )
        )
    )
}
