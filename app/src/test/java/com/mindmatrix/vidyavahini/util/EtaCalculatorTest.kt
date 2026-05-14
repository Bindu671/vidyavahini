package com.mindmatrix.vidyavahini.util

import com.mindmatrix.vidyavahini.data.model.BusStatus
import com.mindmatrix.vidyavahini.data.model.Stop
import com.mindmatrix.vidyavahini.data.model.TransportRoute
import org.junit.Assert.assertEquals
import org.junit.Test

class EtaCalculatorTest {
    private val route = TransportRoute(
        id = "test_route",
        stops = listOf(
            Stop(id = "a", order = 0, avgMinutesFromStart = 0),
            Stop(id = "b", order = 1, avgMinutesFromStart = 10),
            Stop(id = "c", order = 2, avgMinutesFromStart = 24)
        )
    )

    @Test
    fun etaIncludesDelayWhenUserStopIsAhead() {
        val status = BusStatus(routeId = route.id, currentStopId = "a", delayMinutes = 3)
        assertEquals(27, EtaCalculator.etaMinutes(route, status, "c"))
    }

    @Test
    fun etaDoesNotGoNegativeWhenBusAlreadyPassed() {
        val status = BusStatus(routeId = route.id, currentStopId = "c")
        assertEquals(0, EtaCalculator.etaMinutes(route, status, "a"))
    }
}
