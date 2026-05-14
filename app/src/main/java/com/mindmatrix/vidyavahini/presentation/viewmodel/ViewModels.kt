package com.mindmatrix.vidyavahini.presentation.viewmodel

import android.app.Activity
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mindmatrix.vidyavahini.ServiceLocator
import com.mindmatrix.vidyavahini.data.model.BusStatus
import com.mindmatrix.vidyavahini.data.model.RouteAlert
import com.mindmatrix.vidyavahini.data.model.Stop
import com.mindmatrix.vidyavahini.data.model.TransportRoute
import com.mindmatrix.vidyavahini.data.model.UserProfile
import com.mindmatrix.vidyavahini.notifications.NotificationHelper
import com.mindmatrix.vidyavahini.util.EtaCalculator
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

data class SplashState(val ready: Boolean = false, val destination: String = "")

class SplashViewModel(application: Application) : AndroidViewModel(application) {
    private val _state = MutableStateFlow(SplashState())
    val state: StateFlow<SplashState> = _state.asStateFlow()

    fun decideDestination() {
        viewModelScope.launch {
            ServiceLocator.routeRepository.refreshRoutes()
            val language = ServiceLocator.settingsRepository.language.first()
            val profile = ServiceLocator.authRepository.localProfile()
            val uid = ServiceLocator.authRepository.currentUid
            val destination = when {
                language.isBlank() -> "language"
                profile?.uid == "demo_user" && profile.name.isBlank() -> "profile"
                profile != null && (profile.routeId.isBlank() || profile.stopId.isBlank()) -> "route_selection"
                profile != null -> "dashboard"
                uid.isNullOrBlank() -> "login"
                else -> "dashboard"
            }
            _state.value = SplashState(ready = true, destination = destination)
        }
    }
}

data class AuthUiState(
    val phone: String = "+91",
    val otp: String = "",
    val verificationId: String = "",
    val loading: Boolean = false,
    val message: String = ""
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = ServiceLocator.authRepository
    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state.asStateFlow()

    fun updatePhone(value: String) {
        _state.value = _state.value.copy(phone = value, message = "")
    }

    fun updateOtp(value: String) {
        _state.value = _state.value.copy(otp = value, message = "")
    }

    fun sendOtp(activity: Activity) {
        val phone = state.value.phone.trim()
        if (phone.length < 10) {
            _state.value = _state.value.copy(message = "ಸರಿಯಾದ ಮೊಬೈಲ್ ಸಂಖ್ಯೆ ನಮೂದಿಸಿ / Enter a valid number")
            return
        }
        _state.value = _state.value.copy(loading = true)
        repo.startOtp(
            activity = activity,
            phone = phone,
            onCodeSent = { id ->
                _state.value = _state.value.copy(
                    loading = false,
                    verificationId = id,
                    message = "OTP ಕಳುಹಿಸಲಾಗಿದೆ / OTP sent"
                )
            },
            onVerified = {
                _state.value = _state.value.copy(loading = false, message = "ಪರಿಶೀಲನೆ ಯಶಸ್ವಿ / Verified")
            },
            onFailed = {
                _state.value = _state.value.copy(loading = false, message = it.localizedMessage ?: "OTP failed")
            }
        )
    }

    fun verifyOtp(onDone: () -> Unit) {
        val current = state.value
        if (current.verificationId.isBlank() || current.otp.length < 6) {
            _state.value = current.copy(message = "OTP ನಮೂದಿಸಿ / Enter OTP")
            return
        }
        viewModelScope.launch {
            _state.value = current.copy(loading = true)
            val result = runCatching { repo.verifyOtp(current.verificationId, current.otp) }
            _state.value = _state.value.copy(loading = false, message = result.exceptionOrNull()?.localizedMessage.orEmpty())
            if (result.isSuccess) onDone()
        }
    }

    fun continueDemo(onDone: () -> Unit) {
        viewModelScope.launch {
            _state.value = _state.value.copy(loading = true, message = "")
            ServiceLocator.authRepository.demoLogin(state.value.phone.trim())
            _state.value = _state.value.copy(loading = false, message = "Demo mode enabled")
            onDone()
        }
    }
}

data class ProfileUiState(
    val name: String = "",
    val college: String = "",
    val emergencyContact: String = "",
    val saving: Boolean = false,
    val message: String = ""
)

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val _state = MutableStateFlow(ProfileUiState())
    val state: StateFlow<ProfileUiState> = _state.asStateFlow()

    fun updateName(value: String) { _state.value = _state.value.copy(name = value) }
    fun updateCollege(value: String) { _state.value = _state.value.copy(college = value) }
    fun updateEmergency(value: String) { _state.value = _state.value.copy(emergencyContact = value) }

    fun save(onDone: () -> Unit) {
        val uid = ServiceLocator.authRepository.currentUid ?: "demo_user"
        val phone = ServiceLocator.authRepository.currentPhone.ifBlank { "+910000000000" }
        val state = state.value
        if (uid.isBlank() || state.name.isBlank() || state.college.isBlank()) {
            _state.value = state.copy(message = "ಹೆಸರು ಮತ್ತು ಕಾಲೇಜು ಬೇಕು / Name and college required")
            return
        }
        viewModelScope.launch {
            _state.value = state.copy(saving = true)
            val profile = UserProfile(
                uid = uid,
                phone = phone,
                name = state.name.trim(),
                college = state.college.trim(),
                emergencyContact = state.emergencyContact.trim()
            )
            val result = runCatching { ServiceLocator.authRepository.saveProfile(profile) }
            _state.value = _state.value.copy(saving = false, message = result.exceptionOrNull()?.localizedMessage.orEmpty())
            if (result.isSuccess) onDone()
        }
    }
}

data class RouteSelectionState(
    val routes: List<TransportRoute> = emptyList(),
    val selectedRouteId: String = "",
    val selectedStopId: String = "",
    val message: String = ""
)

class RouteSelectionViewModel(application: Application) : AndroidViewModel(application) {
    private val _state = MutableStateFlow(RouteSelectionState())
    val state: StateFlow<RouteSelectionState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            ServiceLocator.routeRepository.refreshRoutes()
            ServiceLocator.routeRepository.routes.collect { routes ->
                _state.value = _state.value.copy(routes = routes)
            }
        }
    }

    fun selectRoute(id: String) {
        _state.value = _state.value.copy(selectedRouteId = id, selectedStopId = "")
    }

    fun selectStop(id: String) {
        _state.value = _state.value.copy(selectedStopId = id)
    }

    fun save(onDone: () -> Unit) {
        val current = state.value
        viewModelScope.launch {
            val profile = ServiceLocator.authRepository.localProfile()
            if (profile == null || current.selectedRouteId.isBlank() || current.selectedStopId.isBlank()) {
                _state.value = current.copy(message = "ಮಾರ್ಗ ಮತ್ತು ನಿಲ್ದಾಣ ಆಯ್ಕೆಮಾಡಿ / Select route and stop")
                return@launch
            }
            ServiceLocator.authRepository.saveProfile(
                profile.copy(routeId = current.selectedRouteId, stopId = current.selectedStopId)
            )
            onDone()
        }
    }
}

data class DashboardState(
    val profile: UserProfile? = null,
    val route: TransportRoute? = null,
    val status: BusStatus? = null,
    val alerts: List<RouteAlert> = emptyList(),
    val etaMinutes: Int? = null,
    val online: Boolean = true,
    val pendingCount: Int = 0,
    val message: String = ""
)

class DashboardViewModel(application: Application) : AndroidViewModel(application) {
    private val _state = MutableStateFlow(DashboardState())
    val state: StateFlow<DashboardState> = _state.asStateFlow()
    private var routeJob: Job? = null
    private var statusJob: Job? = null
    private var alertJob: Job? = null
    private var remoteAlertJob: Job? = null
    private var observedRouteId: String = ""

    init {
        viewModelScope.launch {
            combine(
                ServiceLocator.authRepository.profile,
                ServiceLocator.networkMonitor.isOnline,
                ServiceLocator.syncRepository.pendingCount
            ) { profile, online, pending -> Triple(profile, online, pending) }
                .collect { (profile, online, pending) ->
                    _state.value = _state.value.copy(profile = profile, online = online, pendingCount = pending)
                    observeRouteScoped(profile)
                }
        }
    }

    private fun observeRouteScoped(profile: UserProfile?) {
        val safeProfile = profile ?: return
        if (safeProfile.routeId.isBlank()) return
        val routeId = safeProfile.routeId
        val stopId = safeProfile.stopId
        if (observedRouteId == routeId) return
        observedRouteId = routeId
        routeJob?.cancel()
        statusJob?.cancel()
        alertJob?.cancel()
        remoteAlertJob?.cancel()
        routeJob = viewModelScope.launch {
            ServiceLocator.routeRepository.observeRoute(routeId).collect { route ->
                val eta = EtaCalculator.etaMinutes(route, _state.value.status, stopId)
                _state.value = _state.value.copy(route = route, etaMinutes = eta)
            }
        }
        statusJob = viewModelScope.launch {
            ServiceLocator.busRepository.observeBusStatus(routeId).collect { status ->
                val eta = EtaCalculator.etaMinutes(_state.value.route, status, stopId)
                _state.value = _state.value.copy(status = status, etaMinutes = eta)
            }
        }
        alertJob = viewModelScope.launch {
            ServiceLocator.alertRepository.observeAlerts(routeId).collect { alerts ->
                _state.value = _state.value.copy(alerts = alerts)
            }
        }
        remoteAlertJob = viewModelScope.launch {
            runCatching { ServiceLocator.alertRepository.refreshRemoteAlerts(routeId) }
        }
    }

    fun reportBreakdown() {
        val profile = state.value.profile ?: return
        viewModelScope.launch {
            val result = ServiceLocator.alertRepository.reportBreakdown(profile)
            val message = if (result.isSuccess) "ಬಸ್ ಸಮಸ್ಯೆ ಕಳುಹಿಸಲಾಗಿದೆ / Breakdown sent" else "Saved offline"
            _state.value = _state.value.copy(message = message)
            NotificationHelper.show(getApplication(), "Bus breakdown", "Alert sent to route users")
        }
    }

    fun safeReach() {
        val profile = state.value.profile ?: return
        viewModelScope.launch {
            val result = ServiceLocator.parentNotificationRepository.sendSafeReach(profile)
            val message = if (result.isSuccess) "ಪೋಷಕರಿಗೆ ಮಾಹಿತಿ ಕಳುಹಿಸಲಾಗಿದೆ / Parent notified" else "Saved offline"
            _state.value = _state.value.copy(message = message)
            NotificationHelper.show(
                getApplication(),
                "Safe reach",
                "Parent notification recorded",
                NotificationHelper.SAFETY_CHANNEL
            )
        }
    }
}

data class PingState(
    val profile: UserProfile? = null,
    val route: TransportRoute? = null,
    val selectedStop: Stop? = null,
    val sending: Boolean = false,
    val message: String = ""
)

class PingViewModel(application: Application) : AndroidViewModel(application) {
    private val _state = MutableStateFlow(PingState())
    val state: StateFlow<PingState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            ServiceLocator.authRepository.profile.collect { profile ->
                val route = profile?.routeId?.let { ServiceLocator.routeRepository.route(it) }
                val stop = route?.stops?.firstOrNull { it.id == profile?.stopId }
                _state.value = _state.value.copy(profile = profile, route = route, selectedStop = stop)
            }
        }
    }

    fun selectStop(stop: Stop) {
        _state.value = _state.value.copy(selectedStop = stop)
    }

    fun sendPing() {
        val current = state.value
        val profile = current.profile ?: return
        val route = current.route ?: return
        val stop = current.selectedStop ?: return
        viewModelScope.launch {
            _state.value = current.copy(sending = true)
            val result = ServiceLocator.busRepository.reportBusCrossed(profile, route, stop)
            _state.value = _state.value.copy(
                sending = false,
                message = if (result.isSuccess) "Saved. Syncing to Firebase..." else "Saved offline"
            )
            NotificationHelper.show(getApplication(), "Bus update", "Bus crossed ${stop.nameEn}")
        }
    }
}

class SettingsViewModel(application: Application) : AndroidViewModel(application) {
    val darkMode = ServiceLocator.settingsRepository.darkMode
    val language = ServiceLocator.settingsRepository.language

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { ServiceLocator.settingsRepository.setDarkMode(enabled) }
    }

    fun setLanguage(language: String) {
        viewModelScope.launch { ServiceLocator.settingsRepository.setLanguage(language) }
    }

    fun signOut(onDone: () -> Unit) {
        viewModelScope.launch {
            ServiceLocator.authRepository.signOut()
            onDone()
        }
    }
}

data class SyncState(val pendingCount: Int = 0, val online: Boolean = true, val message: String = "")

class SyncViewModel(application: Application) : AndroidViewModel(application) {
    private val _state = MutableStateFlow(SyncState())
    val state: StateFlow<SyncState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            combine(ServiceLocator.syncRepository.pendingCount, ServiceLocator.networkMonitor.isOnline) { pending, online ->
                SyncState(pendingCount = pending, online = online)
            }.collect { _state.value = it }
        }
    }

    fun syncNow() {
        viewModelScope.launch {
            val result = ServiceLocator.syncRepository.syncPending()
            _state.value = _state.value.copy(
                message = result.fold(
                    onSuccess = { summary ->
                        if (summary.failed == 0) {
                            "${summary.synced} pending updates synced"
                        } else {
                            "${summary.synced} synced, ${summary.failed} failed: ${summary.lastError}"
                        }
                    },
                    onFailure = { it.localizedMessage ?: "Sync failed" }
                )
            )
        }
    }
}
