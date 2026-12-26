package com.example

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.DirectionsRun
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.DirectionsRun
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.HealthSyncViewModel
import com.example.ui.screens.ActivityScreen
import com.example.ui.screens.AiAssistantScreen
import com.example.ui.screens.AnalyticsScreen
import com.example.ui.screens.BodyAnalysisScreen
import com.example.ui.screens.EmergencySosScreen
import com.example.ui.screens.FamilyHealthScreen
import com.example.ui.screens.HealthHubScreen
import com.example.ui.screens.HealthReportsScreen
import com.example.ui.screens.HomeDashboardScreen
import com.example.ui.screens.MedicalRecordsScreen
import com.example.ui.screens.NotificationsScreen
import com.example.ui.screens.NutritionTrackingScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProfileSetupScreen
import com.example.ui.screens.SettingsPrivacyScreen
import com.example.ui.screens.SleepTrackingScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.WellnessHabitsMoodScreen
import com.example.ui.theme.HealthSyncTheme
import com.example.ui.theme.LocalHealthColors

private object Routes {
    const val SPLASH = "splash"
    const val ONBOARDING = "onboarding"
    const val PROFILE_SETUP = "profile_setup"
    const val PROFILE_EDIT = "profile_edit"
    const val HOME = "home"
    const val ACTIVITY = "activity"
    const val HEALTH = "health"
    const val AI = "ai"
    const val PROFILE = "profile"
    const val SLEEP = "sleep"
    const val NUTRITION = "nutrition"
    const val BODY = "body"
    const val MEDICAL = "medical"
    const val HABITS_MOOD = "habits_mood"
    const val ANALYTICS = "analytics"
    const val REPORTS = "reports"
    const val NOTIFICATIONS = "notifications"
    const val FAMILY = "family"
    const val SOS = "sos"
    const val SETTINGS = "settings"
}

private data class BottomTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
)

private val MAIN_TABS = listOf(
    BottomTab(Routes.HOME, "Home", Icons.Rounded.Home, Icons.Outlined.Home, "tab_home"),
    BottomTab(Routes.ACTIVITY, "Activity", Icons.Rounded.DirectionsRun, Icons.Outlined.DirectionsRun, "tab_activity"),
    BottomTab(Routes.HEALTH, "Health", Icons.Rounded.Favorite, Icons.Outlined.FavoriteBorder, "tab_health"),
    BottomTab(Routes.AI, "AI", Icons.Rounded.AutoAwesome, Icons.Outlined.AutoAwesome, "tab_ai"),
    BottomTab(Routes.PROFILE, "Profile", Icons.Rounded.Person, Icons.Outlined.Person, "tab_profile"),
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HealthSyncApp()
        }
    }
}

@Composable
fun HealthSyncApp(vm: HealthSyncViewModel = viewModel()) {
    val state by vm.uiState.collectAsStateWithLifecycle()
    val aiRecommendations by vm.aiRecommendations.collectAsStateWithLifecycle()
    val aiLoading by vm.aiLoading.collectAsStateWithLifecycle()
    val foodScanResult by vm.foodScanResult.collectAsStateWithLifecycle()
    val foodScanLoading by vm.foodScanLoading.collectAsStateWithLifecycle()
    val statusMessage by vm.statusMessage.collectAsStateWithLifecycle()
    val context = LocalContext.current

    // Optional real hardware step counter when enabled by user in Settings
    DisposableEffect(state.prefs.stepSensorEnabled) {
        if (!state.prefs.stepSensorEnabled) return@DisposableEffect onDispose {}
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val stepSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_STEP_COUNTER)
        if (sensorManager == null || stepSensor == null) return@DisposableEffect onDispose {}
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent?) {
                val count = event?.values?.firstOrNull()?.toInt() ?: return
                vm.syncHardwareStepDelta(count)
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        sensorManager.registerListener(listener, stepSensor, SensorManager.SENSOR_DELAY_UI)
        onDispose { sensorManager.unregisterListener(listener) }
    }

    HealthSyncTheme(darkTheme = state.prefs.darkMode) {
        val extras = LocalHealthColors.current
        val navController = rememberNavController()
        val snackbarHostState = remember { SnackbarHostState() }
        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route
        val showBottomChrome = currentRoute in MAIN_TABS.map { it.route }

        LaunchedEffect(statusMessage) {
            statusMessage?.let { msg ->
                snackbarHostState.showSnackbar(msg)
                vm.clearStatusMessage()
            }
        }

        fun navigateTab(route: String) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                launchSingleTop = true
                restoreState = true
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp && showBottomChrome
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(snackbarHostState) },
                bottomBar = {
                    if (showBottomChrome && !useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp,
                        ) {
                            MAIN_TABS.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = extras.emerald,
                                        selectedTextColor = extras.emerald,
                                        indicatorColor = extras.emerald.copy(alpha = 0.16f),
                                        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    ),
                                    modifier = Modifier.testTag(tab.testTag),
                                )
                            }
                        }
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (useRail) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            MAIN_TABS.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label,
                                        )
                                    },
                                    label = { Text(tab.label) },
                                )
                            }
                        }
                    }
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter,
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = Routes.SPLASH,
                            enterTransition = { fadeIn() },
                            exitTransition = { fadeOut() },
                            modifier = Modifier.widthIn(max = 720.dp).fillMaxSize(),
                        ) {
                            composable(Routes.SPLASH) {
                                SplashScreen(
                                    onFinish = {
                                        val next = when {
                                            !state.prefs.onboardingCompleted -> Routes.ONBOARDING
                                            !state.prefs.profileCompleted -> Routes.PROFILE_SETUP
                                            else -> Routes.HOME
                                        }
                                        navController.navigate(next) {
                                            popUpTo(Routes.SPLASH) { inclusive = true }
                                        }
                                    }
                                )
                            }
                            composable(Routes.ONBOARDING) {
                                OnboardingScreen(
                                    onFinished = {
                                        vm.completeOnboarding()
                                        navController.navigate(Routes.PROFILE_SETUP) {
                                            popUpTo(Routes.ONBOARDING) { inclusive = true }
                                        }
                                    }
                                )
                            }
                            composable(Routes.PROFILE_SETUP) {
                                ProfileSetupScreen(
                                    existing = state.prefs,
                                    isEditing = false,
                                    onSave = { name, email, age, gender, h, w, tw, blood, allergies, cond, steps, water, cal, sleep ->
                                        vm.saveProfile(name, email, age, gender, h, w, tw, blood, allergies, cond, steps, water, cal, sleep)
                                        navController.navigate(Routes.HOME) {
                                            popUpTo(Routes.PROFILE_SETUP) { inclusive = true }
                                        }
                                    },
                                )
                            }
                            composable(Routes.PROFILE_EDIT) {
                                ProfileSetupScreen(
                                    existing = state.prefs,
                                    isEditing = true,
                                    onBack = { navController.popBackStack() },
                                    onSave = { name, email, age, gender, h, w, tw, blood, allergies, cond, steps, water, cal, sleep ->
                                        vm.saveProfile(name, email, age, gender, h, w, tw, blood, allergies, cond, steps, water, cal, sleep)
                                        navController.popBackStack()
                                    },
                                )
                            }
                            composable(Routes.HOME) {
                                HomeDashboardScreen(
                                    state = state,
                                    aiRecommendations = aiRecommendations,
                                    onAddWater = vm::addWater,
                                    onAddSteps = vm::addSteps,
                                    onOpenActivity = { navigateTab(Routes.ACTIVITY) },
                                    onOpenSleep = { navController.navigate(Routes.SLEEP) },
                                    onOpenBody = { navController.navigate(Routes.BODY) },
                                    onOpenMedical = { navController.navigate(Routes.MEDICAL) },
                                    onOpenAi = { navigateTab(Routes.AI) },
                                    onOpenAnalytics = { navController.navigate(Routes.ANALYTICS) },
                                    onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                                    onOpenSos = { navController.navigate(Routes.SOS) },
                                )
                            }
                            composable(Routes.ACTIVITY) {
                                ActivityScreen(
                                    state = state,
                                    onAddSteps = vm::addSteps,
                                    onLogWorkout = vm::logWorkout,
                                    onDeleteWorkout = vm::deleteWorkout,
                                    onUpdateGoals = vm::updateFitnessGoals,
                                )
                            }
                            composable(Routes.HEALTH) {
                                HealthHubScreen(
                                    state = state,
                                    onOpenSleep = { navController.navigate(Routes.SLEEP) },
                                    onOpenNutrition = { navController.navigate(Routes.NUTRITION) },
                                    onOpenBody = { navController.navigate(Routes.BODY) },
                                    onOpenMedical = { navController.navigate(Routes.MEDICAL) },
                                    onOpenHabitsMood = { navController.navigate(Routes.HABITS_MOOD) },
                                )
                            }
                            composable(Routes.AI) {
                                AiAssistantScreen(
                                    messages = state.chatMessages,
                                    isLoading = aiLoading,
                                    onSendMessage = vm::sendChatMessage,
                                    onClearChat = vm::clearChat,
                                )
                            }
                            composable(Routes.PROFILE) {
                                ProfileScreen(
                                    state = state,
                                    onToggleDarkMode = vm::toggleDarkMode,
                                    onSelectPlan = vm::setPlanTier,
                                    onEditProfile = { navController.navigate(Routes.PROFILE_EDIT) },
                                    onOpenAnalytics = { navController.navigate(Routes.ANALYTICS) },
                                    onOpenReports = { navController.navigate(Routes.REPORTS) },
                                    onOpenNotifications = { navController.navigate(Routes.NOTIFICATIONS) },
                                    onOpenFamily = { navController.navigate(Routes.FAMILY) },
                                    onOpenSos = { navController.navigate(Routes.SOS) },
                                    onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                                )
                            }
                            composable(Routes.SLEEP) {
                                SleepTrackingScreen(
                                    state = state,
                                    onBack = { navController.popBackStack() },
                                    onLogSleep = vm::logSleep,
                                    onDeleteSleep = vm::deleteSleep,
                                    onUpdateSchedule = vm::updateSleepSchedule,
                                )
                            }
                            composable(Routes.NUTRITION) {
                                NutritionTrackingScreen(
                                    state = state,
                                    foodScanResult = foodScanResult,
                                    foodScanLoading = foodScanLoading,
                                    onBack = { navController.popBackStack() },
                                    onScanFood = vm::scanFoodPhoto,
                                    onClearScan = vm::clearFoodScan,
                                    onLogMeal = vm::logMeal,
                                    onDeleteMeal = vm::deleteMeal,
                                )
                            }
                            composable(Routes.BODY) {
                                BodyAnalysisScreen(
                                    state = state,
                                    onBack = { navController.popBackStack() },
                                    onLogBodyMetric = vm::logBodyMetric,
                                    onDeleteBodyMetric = vm::deleteBodyMetric,
                                )
                            }
                            composable(Routes.MEDICAL) {
                                MedicalRecordsScreen(
                                    state = state,
                                    onBack = { navController.popBackStack() },
                                    onLogVital = vm::logVital,
                                    onDeleteVital = vm::deleteVital,
                                    onAddDoc = vm::addMedicalDoc,
                                    onDeleteDoc = vm::deleteMedicalDoc,
                                    onAddReminder = vm::addReminder,
                                    onToggleReminder = vm::toggleReminder,
                                    onDeleteReminder = vm::deleteReminder,
                                )
                            }
                            composable(Routes.HABITS_MOOD) {
                                WellnessHabitsMoodScreen(
                                    state = state,
                                    onBack = { navController.popBackStack() },
                                    onSelectDate = vm::selectDate,
                                    onAddHabit = vm::addHabit,
                                    onToggleHabit = vm::toggleHabitToday,
                                    onDeleteHabit = vm::deleteHabit,
                                    onLogMood = vm::logMood,
                                    onDeleteMood = vm::deleteMood,
                                )
                            }
                            composable(Routes.ANALYTICS) {
                                AnalyticsScreen(state = state, onBack = { navController.popBackStack() })
                            }
                            composable(Routes.REPORTS) {
                                HealthReportsScreen(
                                    state = state,
                                    onBack = { navController.popBackStack() },
                                    onExportPdf = vm::exportPdf,
                                )
                            }
                            composable(Routes.NOTIFICATIONS) {
                                NotificationsScreen(
                                    state = state,
                                    onBack = { navController.popBackStack() },
                                    onAddReminder = vm::addReminder,
                                    onToggleReminder = vm::toggleReminder,
                                    onDeleteReminder = vm::deleteReminder,
                                    onMarkAllRead = vm::markAllNotificationsRead,
                                    onClearNotifications = vm::clearNotifications,
                                )
                            }
                            composable(Routes.FAMILY) {
                                FamilyHealthScreen(
                                    state = state,
                                    onBack = { navController.popBackStack() },
                                    onAddMember = vm::addFamilyMember,
                                    onDeleteMember = vm::deleteFamilyMember,
                                )
                            }
                            composable(Routes.SOS) {
                                EmergencySosScreen(
                                    state = state,
                                    onBack = { navController.popBackStack() },
                                    onAddContact = vm::addEmergencyContact,
                                    onDeleteContact = vm::deleteEmergencyContact,
                                )
                            }
                            composable(Routes.SETTINGS) {
                                SettingsPrivacyScreen(
                                    state = state,
                                    onBack = { navController.popBackStack() },
                                    onToggleDarkMode = vm::toggleDarkMode,
                                    onToggleMetric = vm::toggleMetricUnits,
                                    onToggleStepSensor = vm::setStepSensorEnabled,
                                    onUpdateConsent = vm::setConsent,
                                    onExportJson = vm::exportJson,
                                    onDeleteAllData = {
                                        vm.deleteAllLocalData()
                                        navController.navigate(Routes.ONBOARDING) {
                                            popUpTo(0) { inclusive = true }
                                        }
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
