package com.mindmatrix.vidyavahini.presentation.screens

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Login
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.mindmatrix.vidyavahini.R
import com.mindmatrix.vidyavahini.data.model.BusStatus
import com.mindmatrix.vidyavahini.data.model.RouteAlert
import com.mindmatrix.vidyavahini.data.model.Stop
import com.mindmatrix.vidyavahini.data.model.TransportRoute
import com.mindmatrix.vidyavahini.presentation.navigation.NavRoutes
import com.mindmatrix.vidyavahini.presentation.viewmodel.AuthViewModel
import com.mindmatrix.vidyavahini.presentation.viewmodel.DashboardViewModel
import com.mindmatrix.vidyavahini.presentation.viewmodel.PingViewModel
import com.mindmatrix.vidyavahini.presentation.viewmodel.ProfileViewModel
import com.mindmatrix.vidyavahini.presentation.viewmodel.RouteSelectionViewModel
import com.mindmatrix.vidyavahini.presentation.viewmodel.SettingsViewModel
import com.mindmatrix.vidyavahini.presentation.viewmodel.SplashViewModel
import com.mindmatrix.vidyavahini.presentation.viewmodel.SyncViewModel
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(navController: NavController, vm: SplashViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    LaunchedEffect(Unit) {
        delay(700)
        vm.decideDestination()
    }
    LaunchedEffect(state.ready) {
        if (state.ready) {
            navController.navigate(state.destination) {
                popUpTo(NavRoutes.SPLASH) { inclusive = true }
            }
        }
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            AppLogo()
            Spacer(Modifier.height(18.dp))
            Text(
                text = stringResource(R.string.brand_kn),
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "MindMatrix VTU Internship Program",
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

@Composable
fun LanguageSelectionScreen(navController: NavController, vm: SettingsViewModel = viewModel()) {
    SimpleScreen(title = "ಭಾಷೆ / Language", showBack = false) {
        Text("ಮೊದಲು ಕನ್ನಡ, ಅಗತ್ಯವಿದ್ದಾಗ English.", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(24.dp))
        LargeButton(Icons.Default.Language, "ಕನ್ನಡ", "Kannada-first interface") {
            vm.setLanguage("kn")
            navController.navigateClear(NavRoutes.LOGIN)
        }
        Spacer(Modifier.height(12.dp))
        LargeButton(Icons.Default.Language, "English", "Kannada labels remain visible") {
            vm.setLanguage("en")
            navController.navigateClear(NavRoutes.LOGIN)
        }
    }
}

@Composable
fun LoginRegisterScreen(navController: NavController, vm: AuthViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val activity = LocalContext.current.findActivity()
    SimpleScreen(title = "ಲಾಗಿನ್ / Login", showBack = false) {
        OutlinedTextField(
            value = state.phone,
            onValueChange = vm::updatePhone,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.phone_number)) },
            singleLine = true
        )
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = { vm.sendOtp(activity) },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = !state.loading
        ) {
            Icon(Icons.Default.Login, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.send_otp))
        }
        Spacer(Modifier.height(20.dp))
        OutlinedTextField(
            value = state.otp,
            onValueChange = vm::updateOtp,
            modifier = Modifier.fillMaxWidth(),
            label = { Text(stringResource(R.string.otp_code)) },
            singleLine = true
        )
        Spacer(Modifier.height(12.dp))
        Button(
            onClick = { vm.verifyOtp { navController.navigateClear(NavRoutes.PROFILE) } },
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            enabled = !state.loading
        ) {
            Text(stringResource(R.string.verify_otp))
        }
        Spacer(Modifier.height(12.dp))
        OutlinedButton(
            onClick = { vm.continueDemo { navController.navigateClear(NavRoutes.PROFILE) } },
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.loading
        ) {
            Text("Continue in demo mode")
        }
        StatusLine(state.loading, state.message)
    }
}

@Composable
fun ProfileSetupScreen(navController: NavController, vm: ProfileViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    SimpleScreen(title = "ವಿದ್ಯಾರ್ಥಿ ವಿವರ / Profile", showBack = false) {
        OutlinedTextField(state.name, vm::updateName, Modifier.fillMaxWidth(), label = { Text("ಹೆಸರು / Name") })
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(state.college, vm::updateCollege, Modifier.fillMaxWidth(), label = { Text("ಕಾಲೇಜು / College") })
        Spacer(Modifier.height(12.dp))
        OutlinedTextField(
            state.emergencyContact,
            vm::updateEmergency,
            Modifier.fillMaxWidth(),
            label = { Text("ಪೋಷಕರ ಸಂಖ್ಯೆ / Emergency contact") }
        )
        Spacer(Modifier.height(20.dp))
        LargeButton(Icons.Default.Person, "ಪ್ರೊಫೈಲ್ ಉಳಿಸಿ", "Save profile") {
            vm.save { navController.navigateClear(NavRoutes.ROUTE_SELECTION) }
        }
        StatusLine(state.saving, state.message)
    }
}

@Composable
fun RouteSelectionScreen(navController: NavController, vm: RouteSelectionViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    val selectedRoute = state.routes.firstOrNull { it.id == state.selectedRouteId }
    SimpleScreen(title = "ಮಾರ್ಗ ಆಯ್ಕೆ / Route", showBack = false) {
        Text("ಕಾಲೇಜು / ಶಾಲಾ ಮಾರ್ಗ", fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(8.dp))
        state.routes.forEach { route ->
            RouteOption(route, state.selectedRouteId == route.id) { vm.selectRoute(route.id) }
            Spacer(Modifier.height(8.dp))
        }
        Spacer(Modifier.height(12.dp))
        Text("ಬಸ್ ನಿಲ್ದಾಣ / Bus stop", fontWeight = FontWeight.Bold)
        selectedRoute?.stops.orEmpty().forEach { stop ->
            StopOption(stop, state.selectedStopId == stop.id) { vm.selectStop(stop.id) }
        }
        Spacer(Modifier.height(16.dp))
        LargeButton(Icons.Default.Map, "ಆಯ್ಕೆ ಉಳಿಸಿ", "Save route and stop") {
            vm.save { navController.navigateClear(NavRoutes.DASHBOARD) }
        }
        MessageText(state.message)
    }
}

@Composable
fun DashboardScreen(navController: NavController, vm: DashboardViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    SimpleScreen(title = stringResource(R.string.dashboard), showBack = false) {
        Text("ನಮಸ್ಕಾರ ${state.profile?.name.orEmpty()}", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Text(state.route?.nameKn ?: "ಮಾರ್ಗ ಆಯ್ಕೆಯಾಗಿಲ್ಲ", color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(12.dp))
        StatusCard(state.status, state.route, state.etaMinutes, state.online, state.pendingCount)
        Spacer(Modifier.height(14.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            DashboardTile(Icons.Default.Map, "ಲೈವ್", "Status", Modifier.weight(1f)) { navController.navigate(NavRoutes.LIVE_STATUS) }
            DashboardTile(Icons.Default.DirectionsBus, "ಪಿಂಗ್", "Ping", Modifier.weight(1f)) { navController.navigate(NavRoutes.PING) }
        }
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            DashboardTile(Icons.Default.Notifications, "ಅಲರ್ಟ್", "Alerts", Modifier.weight(1f)) { navController.navigate(NavRoutes.ALERTS) }
            DashboardTile(Icons.Default.Sync, "ಸಿಂಕ್", "Offline", Modifier.weight(1f)) { navController.navigate(NavRoutes.OFFLINE_SYNC) }
        }
        Spacer(Modifier.height(18.dp))
        LargeButton(Icons.Default.CheckCircle, stringResource(R.string.safe_reach), "Notify parent") { vm.safeReach() }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(onClick = { navController.navigate(NavRoutes.PARENT) }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Person, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("ಪೋಷಕರ ಮಾಹಿತಿ / Parent notification")
        }
        Spacer(Modifier.height(10.dp))
        LargeButton(Icons.Default.Warning, stringResource(R.string.breakdown), "Alert route users") { vm.reportBreakdown() }
        Spacer(Modifier.height(10.dp))
        OutlinedButton(onClick = { navController.navigate(NavRoutes.SETTINGS) }, modifier = Modifier.fillMaxWidth()) {
            Icon(Icons.Default.Settings, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text(stringResource(R.string.settings))
        }
        MessageText(state.message)
    }
}

@Composable
fun LiveBusStatusScreen(navController: NavController, vm: DashboardViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    SimpleScreen(title = stringResource(R.string.live_status), onBack = { navController.popBackStack() }) {
        StatusCard(state.status, state.route, state.etaMinutes, state.online, state.pendingCount)
        Spacer(Modifier.height(12.dp))
        RouteSketchMap(state.route, state.status, state.profile?.stopId, state.etaMinutes)
        Spacer(Modifier.height(16.dp))
        RouteLine(state.route, state.status?.currentStopId, state.profile?.stopId)
        Spacer(Modifier.height(12.dp))
        StopList(state.route?.stops.orEmpty(), state.status?.currentStopId, state.profile?.stopId)
    }
}

@Composable
fun PingScreen(navController: NavController, vm: PingViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    SimpleScreen(title = stringResource(R.string.ping_bus), onBack = { navController.popBackStack() }) {
        Text("ಬಸ್ ಈಗ ದಾಟಿದ landmark ಆಯ್ಕೆಮಾಡಿ.", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(12.dp))
        state.route?.stops.orEmpty().forEach { stop ->
            StopOption(stop, state.selectedStop?.id == stop.id) { vm.selectStop(stop) }
        }
        Spacer(Modifier.height(16.dp))
        LargeButton(Icons.Default.DirectionsBus, "Bus Just Crossed ${state.selectedStop?.nameKn.orEmpty()}", "One-tap report") {
            vm.sendPing()
        }
        StatusLine(state.sending, state.message)
    }
}

@Composable
fun AlertsScreen(navController: NavController, vm: DashboardViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    SimpleScreen(title = stringResource(R.string.alerts), onBack = { navController.popBackStack() }) {
        if (state.alerts.isEmpty()) {
            EmptyState("ಯಾವುದೇ ಎಚ್ಚರಿಕೆಗಳಿಲ್ಲ", "No active alerts")
        } else {
            state.alerts.forEach { AlertCard(it) }
        }
    }
}

@Composable
fun ParentNotificationScreen(navController: NavController, vm: DashboardViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    SimpleScreen(title = "ಪೋಷಕರ ಮಾಹಿತಿ / Parent", onBack = { navController.popBackStack() }) {
        Text("Emergency contact: ${state.profile?.emergencyContact.orEmpty()}")
        Spacer(Modifier.height(16.dp))
        LargeButton(Icons.Default.CheckCircle, "ಕಾಲೇಜಿಗೆ ತಲುಪಿದೆ", "Send safe-reach confirmation") {
            vm.safeReach()
        }
        MessageText(state.message)
    }
}

@Composable
fun SettingsScreen(navController: NavController, vm: SettingsViewModel = viewModel()) {
    val dark by vm.darkMode.collectAsStateWithLifecycle(initialValue = false)
    val language by vm.language.collectAsStateWithLifecycle(initialValue = "kn")
    SimpleScreen(title = stringResource(R.string.settings), onBack = { navController.popBackStack() }) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.weight(1f)) {
                Text("ಡಾರ್ಕ್ ಮೋಡ್", fontWeight = FontWeight.Bold)
                Text("Dark mode")
            }
            Switch(checked = dark, onCheckedChange = vm::setDarkMode)
        }
        Spacer(Modifier.height(16.dp))
        Text("ಭಾಷೆ / Language", fontWeight = FontWeight.Bold)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = language == "kn", onClick = { vm.setLanguage("kn") }, label = { Text("ಕನ್ನಡ") })
            FilterChip(selected = language == "en", onClick = { vm.setLanguage("en") }, label = { Text("English") })
        }
        Spacer(Modifier.height(24.dp))
        OutlinedButton(onClick = { vm.signOut { navController.navigateClear(NavRoutes.LOGIN) } }, modifier = Modifier.fillMaxWidth()) {
            Text("Sign out")
        }
    }
}

@Composable
fun OfflineSyncScreen(navController: NavController, vm: SyncViewModel = viewModel()) {
    val state by vm.state.collectAsStateWithLifecycle()
    SimpleScreen(title = stringResource(R.string.offline_sync), onBack = { navController.popBackStack() }) {
        Text(if (state.online) "ಆನ್‌ಲೈನ್ / Online" else "ಆಫ್‌ಲೈನ್ / Offline", color = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(10.dp))
        Text("Pending updates: ${state.pendingCount}", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(18.dp))
        LargeButton(Icons.Default.Sync, "ಈಗ ಸಿಂಕ್ ಮಾಡಿ", "Sync now") { vm.syncNow() }
        MessageText(state.message)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SimpleScreen(
    title: String,
    showBack: Boolean = true,
    onBack: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, maxLines = 1) },
                navigationIcon = {
                    if (showBack && onBack != null) {
                        IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "Back") }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(18.dp),
            content = content
        )
    }
}

@Composable
private fun LargeButton(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(68.dp),
        shape = RoundedCornerShape(8.dp)
    ) {
        Icon(icon, contentDescription = null)
        Spacer(Modifier.width(12.dp))
        Column(horizontalAlignment = Alignment.Start, modifier = Modifier.weight(1f)) {
            Text(title, fontWeight = FontWeight.Bold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun DashboardTile(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    modifier: Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .height(94.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(8.dp)
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.SpaceBetween) {
            Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column {
                Text(title, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun RouteOption(route: TransportRoute, selected: Boolean, onClick: () -> Unit) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            RadioButton(selected = selected, onClick = onClick)
            Column {
                Text(route.nameKn, fontWeight = FontWeight.Bold)
                Text(route.nameEn, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun StopOption(stop: Stop, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Column {
            Text(stop.nameKn, fontWeight = FontWeight.SemiBold)
            Text(stop.nameEn, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun StatusCard(status: BusStatus?, route: TransportRoute?, eta: Int?, online: Boolean, pending: Int) {
    Card(shape = RoundedCornerShape(8.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
        Column(Modifier.padding(16.dp)) {
            Text("ಬಸ್ ಸ್ಥಿತಿ / Bus status", fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(status?.currentLandmarkKn ?: "ಇನ್ನೂ ಪಿಂಗ್ ಇಲ್ಲ / No ping yet", style = MaterialTheme.typography.titleMedium)
            Text("Next: ${route?.stops?.firstOrNull { it.id == status?.nextStopId }?.nameEn ?: "-"}")
            Text("ETA: ${eta?.let { "$it min" } ?: "-"}")
            Text(if (online) "Online" else "Offline mode", color = if (online) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error)
            if (pending > 0) Text("$pending offline updates waiting")
        }
    }
}

@Composable
private fun RouteSketchMap(route: TransportRoute?, status: BusStatus?, userStopId: String?, eta: Int?) {
    val stops = route?.stops.orEmpty()
    if (stops.isEmpty()) {
        EmptyState("ನಕ್ಷೆ ಲಭ್ಯವಿಲ್ಲ", "Map unavailable")
        return
    }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(230.dp),
        shape = RoundedCornerShape(8.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Map, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(8.dp))
                Column(Modifier.weight(1f)) {
                    Text("ಲೈವ್ ಮಾರ್ಗ ನಕ್ಷೆ", fontWeight = FontWeight.Bold)
                    Text("Billing-free route view", style = MaterialTheme.typography.bodySmall)
                }
                Text(eta?.let { "$it min" } ?: "--", color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
            }
            Spacer(Modifier.height(18.dp))
            RouteLine(route, status?.currentStopId, userStopId)
            Spacer(Modifier.height(8.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(stops.first().nameEn, style = MaterialTheme.typography.bodySmall)
                Text(stops.last().nameEn, style = MaterialTheme.typography.bodySmall, textAlign = TextAlign.End)
            }
            Spacer(Modifier.height(12.dp))
            Text("Current: ${status?.currentLandmarkEn ?: "No student ping yet"}")
            Text("Your stop: ${stops.firstOrNull { it.id == userStopId }?.nameEn ?: "-"}")
        }
    }
}

@Composable
private fun RouteLine(route: TransportRoute?, currentStopId: String?, userStopId: String?) {
    val stops = route?.stops.orEmpty()
    if (stops.isEmpty()) return
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp)
    ) {
        val y = size.height / 2
        val startX = 28.dp.toPx()
        val endX = size.width - 28.dp.toPx()
        drawLine(Color(0xFF2F6F4E), Offset(startX, y), Offset(endX, y), strokeWidth = 8f, cap = StrokeCap.Round)
        stops.forEachIndexed { index, stop ->
            val x = startX + (endX - startX) * (index / (stops.lastIndex.coerceAtLeast(1)).toFloat())
            val color = when (stop.id) {
                currentStopId -> Color(0xFFF4C542)
                userStopId -> Color(0xFF006875)
                else -> Color.White
            }
            drawCircle(color, 13.dp.toPx(), Offset(x, y))
            drawCircle(Color(0xFF2F6F4E), 13.dp.toPx(), Offset(x, y), style = Stroke(width = 4f))
        }
    }
}

@Composable
private fun StopList(stops: List<Stop>, currentStopId: String?, userStopId: String?) {
    stops.forEach { stop ->
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(vertical = 5.dp)) {
            Box(
                Modifier
                    .size(12.dp)
                    .clip(CircleShape)
                    .background(
                        when (stop.id) {
                            currentStopId -> Color(0xFFF4C542)
                            userStopId -> MaterialTheme.colorScheme.tertiary
                            else -> MaterialTheme.colorScheme.outline
                        }
                    )
            )
            Spacer(Modifier.width(10.dp))
            Text("${stop.order + 1}. ${stop.nameKn} / ${stop.nameEn}")
        }
    }
}

@Composable
private fun AlertCard(alert: RouteAlert) {
    Card(Modifier.fillMaxWidth().padding(bottom = 10.dp), shape = RoundedCornerShape(8.dp)) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(if (alert.type == "BREAKDOWN") Icons.Default.DirectionsBus else Icons.Default.Notifications, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(alert.titleKn, fontWeight = FontWeight.Bold)
            }
            Text(alert.messageKn)
            Text(alert.messageEn, style = MaterialTheme.typography.bodySmall)
            if (alert.alternateOptions.isNotBlank()) {
                Text("Alternate: ${alert.alternateOptions}", color = MaterialTheme.colorScheme.primary)
            }
        }
    }
}

@Composable
private fun EmptyState(kn: String, en: String) {
    Column(Modifier.fillMaxWidth().padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Text(kn, textAlign = TextAlign.Center, fontWeight = FontWeight.Bold)
        Text(en, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun StatusLine(loading: Boolean, message: String) {
    Spacer(Modifier.height(14.dp))
    if (loading) CircularProgressIndicator(Modifier.size(28.dp))
    MessageText(message)
}

@Composable
private fun MessageText(message: String) {
    if (message.isNotBlank()) {
        Spacer(Modifier.height(10.dp))
        Text(message, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun AppLogo() {
    Canvas(modifier = Modifier.size(96.dp)) {
        drawRoundRect(Color.White, cornerRadius = androidx.compose.ui.geometry.CornerRadius(18f, 18f))
        drawRoundRect(Color(0xFF2F6F4E), topLeft = Offset(12f, 24f), size = androidx.compose.ui.geometry.Size(size.width - 24f, size.height - 34f), cornerRadius = androidx.compose.ui.geometry.CornerRadius(14f, 14f))
        drawRect(Color(0xFFF4C542), topLeft = Offset(24f, 36f), size = androidx.compose.ui.geometry.Size(size.width - 48f, 22f))
        drawCircle(Color.Black, radius = 8f, center = Offset(34f, 76f))
        drawCircle(Color.Black, radius = 8f, center = Offset(68f, 76f))
    }
}

private fun NavController.navigateClear(route: String) {
    navigate(route) {
        popUpTo(graph.startDestinationId) { inclusive = true }
        launchSingleTop = true
    }
}

private fun Context.findActivity(): Activity {
    var context = this
    while (context is ContextWrapper) {
        if (context is Activity) return context
        context = context.baseContext
    }
    error("Activity not found")
}
