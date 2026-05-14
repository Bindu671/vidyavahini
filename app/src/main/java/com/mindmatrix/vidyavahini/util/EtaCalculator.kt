package com.mindmatrix.vidyavahini.util

import com.mindmatrix.vidyavahini.data.model.BusStatus
import com.mindmatrix.vidyavahini.data.model.Stop
import com.mindmatrix.vidyavahini.data.model.TransportRoute
import kotlin.math.max

object EtaCalculator {
    fun etaMinutes(route: TransportRoute?, status: BusStatus?, userStopId: String): Int? {
        if (route == null || status == null || userStopId.isBlank()) return null
        val current = route.stops.firstOrNull { it.id == status.currentStopId } ?: return null
        val target = route.stops.firstOrNull { it.id == userStopId } ?: return null
        val base = target.avgMinutesFromStart - current.avgMinutesFromStart
        return max(0, base + status.delayMinutes)
    }

    fun nextStop(route: TransportRoute?, currentStopId: String): Stop? {
        val stops = route?.stops.orEmpty()
        val index = stops.indexOfFirst { it.id == currentStopId }
        return if (index >= 0 && index + 1 < stops.size) stops[index + 1] else null
    }
}
