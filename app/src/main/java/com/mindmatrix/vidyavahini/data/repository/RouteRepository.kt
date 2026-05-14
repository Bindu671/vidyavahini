package com.mindmatrix.vidyavahini.data.repository

import com.mindmatrix.vidyavahini.data.SampleData
import com.mindmatrix.vidyavahini.data.local.dao.RouteDao
import com.mindmatrix.vidyavahini.data.local.toEntity
import com.mindmatrix.vidyavahini.data.local.toModel
import com.mindmatrix.vidyavahini.data.model.TransportRoute
import com.mindmatrix.vidyavahini.data.remote.FirebaseRealtimeDataSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withTimeoutOrNull

class RouteRepository(
    private val remote: FirebaseRealtimeDataSource,
    private val routeDao: RouteDao
) {
    val routes: Flow<List<TransportRoute>> = routeDao.observeRoutes().map { it.map { entity -> entity.toModel() } }

    fun observeRoute(routeId: String): Flow<TransportRoute?> = routeDao.observeRoute(routeId).map { it?.toModel() }

    suspend fun route(routeId: String): TransportRoute? = routeDao.getRoute(routeId)?.toModel()

    suspend fun refreshRoutes() {
        // First launch must work even before Firebase is configured or reachable.
        routeDao.upsertAll(SampleData.routes.map { it.toEntity() })

        val remoteRoutes = runCatching {
            withTimeoutOrNull(2_500) { remote.fetchRoutes() }.orEmpty()
        }.getOrDefault(emptyList())
        if (remoteRoutes.isNotEmpty()) {
            routeDao.upsertAll(remoteRoutes.map { it.toEntity() })
        }
    }
}
