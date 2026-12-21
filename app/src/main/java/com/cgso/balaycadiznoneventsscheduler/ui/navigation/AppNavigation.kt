package com.cgso.balaycadiznoneventsscheduler.ui.navigation

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cgso.balaycadiznoneventsscheduler.data.model.OfficeMember
import com.cgso.balaycadiznoneventsscheduler.ui.components.AppFloatingSnackbarHost
import com.cgso.balaycadiznoneventsscheduler.ui.components.AppIcons
import com.cgso.balaycadiznoneventsscheduler.ui.components.AppSnackbarVisuals
import com.cgso.balaycadiznoneventsscheduler.ui.dashboard.DashboardScreen
import com.cgso.balaycadiznoneventsscheduler.ui.payments.PaymentsScreen
import com.cgso.balaycadiznoneventsscheduler.ui.schedule.EventDetailScreen
import com.cgso.balaycadiznoneventsscheduler.ui.schedule.EventFormScreen
import com.cgso.balaycadiznoneventsscheduler.ui.schedule.NotificationTone
import com.cgso.balaycadiznoneventsscheduler.ui.schedule.ScheduleScreen
import com.cgso.balaycadiznoneventsscheduler.ui.schedule.ScheduleViewModel
import com.cgso.balaycadiznoneventsscheduler.ui.team.TeamSettingsScreen
import com.cgso.balaycadiznoneventsscheduler.ui.theme.LocalStatusColors
import com.cgso.balaycadiznoneventsscheduler.ui.theme.LocalUiScale
import com.cgso.balaycadiznoneventsscheduler.ui.theme.UiScale
import com.cgso.balaycadiznoneventsscheduler.ui.updates.InAppUpdateDialog
import com.cgso.balaycadiznoneventsscheduler.util.ApkDownloaderInstaller

private object Routes {
    const val DASHBOARD = "dashboard"
    const val SCHEDULE = "schedule"
    const val PAYMENTS = "payments"
    const val TEAM = "team"
    const val EVENT_DETAIL = "event_detail/{eventId}"
    const val EVENT_CREATE = "event_create"
    const val EVENT_EDIT = "event_edit/{eventId}"

    fun detail(eventId: String) = "event_detail/$eventId"
    fun edit(eventId: String) = "event_edit/$eventId"
}

private enum class TopDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    DASHBOARD(Routes.DASHBOARD, "Dashboard", AppIcons.Dashboard),
    SCHEDULE(Routes.SCHEDULE, "Schedule", AppIcons.Calendar),
    PAYMENTS(Routes.PAYMENTS, "Payments", AppIcons.Payments),
    TEAM(Routes.TEAM, "Office", AppIcons.Team)
}

@Composable
fun MainAppScaffold(
    currentMember: OfficeMember,
    officeMembers: List<OfficeMember>,
    scheduleViewModel: ScheduleViewModel,
    onSignOut: () -> Unit
) {
    val navController = rememberNavController()
    val uiState by scheduleViewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current
    val uiScale = LocalUiScale.current
    val installedVersionCode = remember(context) { ApkDownloaderInstaller.getInstalledVersionCode(context) }
    val installedVersionName = remember(context) { ApkDownloaderInstaller.getInstalledVersionName(context) }
    var dismissedVersionCode by remember { mutableStateOf<Long?>(null) }

    val availableUpdate = uiState.latestRelease?.takeIf { it.isNewerThan(installedVersionCode) }
    val showUpdateDialog = availableUpdate != null && (
        availableUpdate.forceUpdate ||
            dismissedVersionCode != availableUpdate.latestVersionCode
        )

    LaunchedEffect(uiState.notification) {
        val notification = uiState.notification
        if (notification != null && notification.message.isNotBlank()) {
            snackbarHostState.showSnackbar(
                AppSnackbarVisuals(
                    message = notification.message,
                    tone = notification.tone,
                    duration = if (notification.tone == NotificationTone.ERROR) {
                        SnackbarDuration.Long
                    } else {
                        SnackbarDuration.Short
                    }
                )
            )
            scheduleViewModel.clearSnackbar()
        }
    }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route
    val isTopLevelRoute = TopDestination.entries.any { it.route == currentRoute }

    fun navigateTopLevel(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val useNavRail = maxWidth >= 600.dp
        val isNarrowPhone = maxWidth < 380.dp

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            snackbarHost = { AppFloatingSnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                if (isTopLevelRoute && !useNavRail) {
                    Column {
                        HorizontalDivider(color = LocalStatusColors.current.cardBorder)
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 0.dp,
                            modifier = Modifier.heightIn(min = uiScale.dp(68.dp))
                        ) {
                            TopDestination.entries.forEach { dest ->
                                val selected = currentRoute == dest.route
                                val navIconSize = if (isNarrowPhone) {
                                    uiScale.iconDp(21.dp, maxMultiplier = 1.2f)
                                } else {
                                    uiScale.iconDp(22.dp)
                                }
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopLevel(dest.route) },
                                    icon = {
                                        Icon(
                                            imageVector = dest.icon,
                                            contentDescription = dest.label,
                                            modifier = Modifier.size(navIconSize)
                                        )
                                    },
                                    label = {
                                        Text(
                                            text = dest.label,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            },
            floatingActionButton = {
                val showFab = isTopLevelRoute &&
                    !useNavRail &&
                    currentMember.canManage &&
                    (currentRoute == Routes.DASHBOARD || currentRoute == Routes.SCHEDULE)
                if (showFab) {
                    ExtendedFloatingActionButton(
                        onClick = { navController.navigate(Routes.EVENT_CREATE) },
                        shape = RoundedCornerShape(uiScale.dp(14.dp)),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.heightIn(min = uiScale.dp(52.dp)),
                        icon = {
                            Icon(
                                imageVector = AppIcons.Add,
                                contentDescription = null,
                                modifier = Modifier.size(uiScale.iconDp(20.dp))
                            )
                        },
                        text = { Text("New Event") }
                    )
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isTopLevelRoute && useNavRail) {
                    AppSidebarRail(
                        uiScale = uiScale,
                        canManage = currentMember.canManage,
                        currentRoute = currentRoute,
                        onCreateEventClick = { navController.navigate(Routes.EVENT_CREATE) },
                        onNavigate = { route -> navigateTopLevel(route) }
                    )
                }

                NavHost(
                    navController = navController,
                    startDestination = Routes.DASHBOARD,
                    modifier = Modifier.weight(1f),
                    enterTransition = {
                        val fromTab = TopDestination.entries.indexOfFirst { it.route == initialState.destination.route }
                        val toTab = TopDestination.entries.indexOfFirst { it.route == targetState.destination.route }
                        if (fromTab >= 0 && toTab >= 0) {
                            val forward = toTab >= fromTab
                            fadeIn(tween(180, easing = FastOutSlowInEasing)) +
                                slideInHorizontally(tween(200, easing = FastOutSlowInEasing)) { width ->
                                    if (forward) width / 16 else -width / 16
                                }
                        } else {
                            fadeIn(tween(200, easing = FastOutSlowInEasing)) +
                                slideInHorizontally(tween(220, easing = FastOutSlowInEasing)) { width -> width / 8 }
                        }
                    },
                    exitTransition = {
                        val fromTab = TopDestination.entries.indexOfFirst { it.route == initialState.destination.route }
                        val toTab = TopDestination.entries.indexOfFirst { it.route == targetState.destination.route }
                        if (fromTab >= 0 && toTab >= 0) {
                            val forward = toTab >= fromTab
                            fadeOut(tween(130, easing = FastOutSlowInEasing)) +
                                slideOutHorizontally(tween(180, easing = FastOutSlowInEasing)) { width ->
                                    if (forward) -width / 16 else width / 16
                                }
                        } else {
                            fadeOut(tween(140, easing = FastOutSlowInEasing)) +
                                slideOutHorizontally(tween(180, easing = FastOutSlowInEasing)) { width -> -width / 12 }
                        }
                    },
                    popEnterTransition = {
                        val fromTab = TopDestination.entries.indexOfFirst { it.route == initialState.destination.route }
                        val toTab = TopDestination.entries.indexOfFirst { it.route == targetState.destination.route }
                        if (fromTab >= 0 && toTab >= 0) {
                            val forward = toTab >= fromTab
                            fadeIn(tween(180, easing = FastOutSlowInEasing)) +
                                slideInHorizontally(tween(200, easing = FastOutSlowInEasing)) { width ->
                                    if (forward) width / 16 else -width / 16
                                }
                        } else {
                            fadeIn(tween(200, easing = FastOutSlowInEasing)) +
                                slideInHorizontally(tween(220, easing = FastOutSlowInEasing)) { width -> -width / 12 }
                        }
                    },
                    popExitTransition = {
                        val fromTab = TopDestination.entries.indexOfFirst { it.route == initialState.destination.route }
                        val toTab = TopDestination.entries.indexOfFirst { it.route == targetState.destination.route }
                        if (fromTab >= 0 && toTab >= 0) {
                            val forward = toTab >= fromTab
                            fadeOut(tween(130, easing = FastOutSlowInEasing)) +
                                slideOutHorizontally(tween(180, easing = FastOutSlowInEasing)) { width ->
                                    if (forward) -width / 16 else width / 16
                                }
                        } else {
                            fadeOut(tween(140, easing = FastOutSlowInEasing)) +
                                slideOutHorizontally(tween(180, easing = FastOutSlowInEasing)) { width -> width / 8 }
                        }
                    }
                ) {
                    composable(Routes.DASHBOARD) {
                        DashboardScreen(
                            uiState = uiState,
                            currentMember = currentMember,
                            onEventClick = { eventId -> navController.navigate(Routes.detail(eventId)) },
                            onOpenScheduleForDate = { date ->
                                scheduleViewModel.focusScheduleDate(date)
                                navigateTopLevel(Routes.SCHEDULE)
                            },
                            onOpenPayments = { navigateTopLevel(Routes.PAYMENTS) },
                            onCreateEventClick = { navController.navigate(Routes.EVENT_CREATE) },
                            onRetry = scheduleViewModel::retryLoadEvents
                        )
                    }

                    composable(Routes.SCHEDULE) {
                        ScheduleScreen(
                            uiState = uiState,
                            currentMember = currentMember,
                            onSelectDate = scheduleViewModel::onSelectDate,
                            onChangeMonth = scheduleViewModel::onChangeMonth,
                            onResetToToday = scheduleViewModel::onResetToToday,
                            onSearchQueryChange = scheduleViewModel::onSearchQueryChange,
                            onSelectCategoryFilter = scheduleViewModel::onSelectCategoryFilter,
                            onSelectStatusFilter = scheduleViewModel::onSelectStatusFilter,
                            onSelectBookingsViewMode = scheduleViewModel::onSelectBookingsViewMode,
                            onEventClick = { eventId -> navController.navigate(Routes.detail(eventId)) },
                            onCreateEventClick = { navController.navigate(Routes.EVENT_CREATE) },
                            onRetry = scheduleViewModel::retryLoadEvents
                        )
                    }

                    composable(Routes.PAYMENTS) {
                        PaymentsScreen(
                            uiState = uiState,
                            canManage = currentMember.canManage,
                            onSelectPaymentFilter = scheduleViewModel::onSelectPaymentFilter,
                            onEventClick = { eventId -> navController.navigate(Routes.detail(eventId)) },
                            onRecordPayment = { event, due, paid, status, orNo, date, onDone ->
                                scheduleViewModel.recordPayment(event, due, paid, status, orNo, date, onDone)
                            }
                        )
                    }

                    composable(Routes.TEAM) {
                        TeamSettingsScreen(
                            currentMember = currentMember,
                            officeMembers = officeMembers,
                            venue = uiState.primaryVenue,
                            isSaving = uiState.isMutating,
                            onSaveVenue = scheduleViewModel::saveVenue,
                            onSignOut = onSignOut
                        )
                    }

                    composable(
                        route = Routes.EVENT_DETAIL,
                        arguments = listOf(navArgument("eventId") { type = NavType.StringType })
                    ) { entry ->
                        val eventId = entry.arguments?.getString("eventId").orEmpty()
                        val event = uiState.events.firstOrNull { it.id == eventId }
                        EventDetailScreen(
                            event = event,
                            canManage = currentMember.canManage,
                            isMutating = uiState.isMutating,
                            onBack = { navController.popBackStack() },
                            onEdit = { navController.navigate(Routes.edit(eventId)) },
                            onUpdateStatus = scheduleViewModel::updateEventStatus,
                            onRecordPayment = { target, due, paid, status, orNo, date, onDone ->
                                scheduleViewModel.recordPayment(target, due, paid, status, orNo, date, onDone)
                            },
                            onDelete = { id ->
                                scheduleViewModel.deleteEvent(id) {
                                    navController.popBackStack()
                                }
                            }
                        )
                    }

                    composable(Routes.EVENT_CREATE) {
                        EventFormScreen(
                            existingEvent = null,
                            venue = uiState.primaryVenue,
                            initialDate = uiState.selectedDate,
                            isSaving = uiState.isMutating,
                            findConflicts = scheduleViewModel::findConflictingEvents,
                            onSave = { booking ->
                                scheduleViewModel.saveEvent(booking, currentMember.uid) {
                                    navController.popBackStack()
                                }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }

                    composable(
                        route = Routes.EVENT_EDIT,
                        arguments = listOf(navArgument("eventId") { type = NavType.StringType })
                    ) { entry ->
                        val eventId = entry.arguments?.getString("eventId").orEmpty()
                        val existing = scheduleViewModel.getEventById(eventId)
                        EventFormScreen(
                            existingEvent = existing,
                            venue = uiState.primaryVenue,
                            initialDate = existing?.startLocalDate(),
                            isSaving = uiState.isMutating,
                            findConflicts = scheduleViewModel::findConflictingEvents,
                            onSave = { booking ->
                                scheduleViewModel.saveEvent(booking, currentMember.uid) {
                                    navController.popBackStack()
                                }
                            },
                            onBack = { navController.popBackStack() }
                        )
                    }
                }
            }
        }
    }

    if (showUpdateDialog) {
        InAppUpdateDialog(
            updateInfo = availableUpdate,
            installedVersionName = installedVersionName,
            installedVersionCode = installedVersionCode,
            onDismiss = {
                dismissedVersionCode = availableUpdate.latestVersionCode
            }
        )
    }
}

@Composable
private fun AppSidebarRail(
    uiScale: UiScale,
    canManage: Boolean,
    currentRoute: String?,
    onCreateEventClick: () -> Unit,
    onNavigate: (String) -> Unit
) {
    val railWidth = when (uiScale) {
        UiScale.SMALL -> 84.dp
        UiScale.MEDIUM -> 104.dp
        UiScale.LARGE -> 124.dp
    }
    val fabSize = when (uiScale) {
        UiScale.SMALL -> 54.dp
        UiScale.MEDIUM -> 62.dp
        UiScale.LARGE -> 72.dp
    }

    Row(modifier = Modifier.fillMaxHeight()) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier
                .width(railWidth)
                .fillMaxHeight()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = uiScale.dp(6.dp),
                        vertical = uiScale.dp(12.dp)
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(uiScale.dp(8.dp))
            ) {
                if (canManage) {
                    FloatingActionButton(
                        onClick = onCreateEventClick,
                        shape = RoundedCornerShape(uiScale.dp(14.dp)),
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.size(fabSize)
                    ) {
                        Icon(
                            imageVector = AppIcons.Add,
                            contentDescription = "New Event",
                            modifier = Modifier.size(uiScale.iconDp(22.dp))
                        )
                    }
                    Spacer(modifier = Modifier.height(uiScale.dp(6.dp)))
                }

                TopDestination.entries.forEach { dest ->
                    val isSelected = currentRoute == dest.route
                    AppSidebarTabItem(
                        destination = dest,
                        selected = isSelected,
                        uiScale = uiScale,
                        onClick = { onNavigate(dest.route) }
                    )
                }
            }
        }
        VerticalDivider(color = LocalStatusColors.current.cardBorder)
    }
}

@Composable
private fun AppSidebarTabItem(
    destination: TopDestination,
    selected: Boolean,
    uiScale: UiScale,
    onClick: () -> Unit
) {
    val pillColor by animateColorAsState(
        targetValue = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "railPillBg"
    )
    val iconTint by animateColorAsState(
        targetValue = if (selected) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        },
        animationSpec = tween(180, easing = FastOutSlowInEasing),
        label = "railIconFg"
    )

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(uiScale.dp(14.dp)),
        color = Color.Transparent,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = uiScale.dp(60.dp))
            .semantics {
                role = Role.Tab
                this.selected = selected
            }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = uiScale.dp(4.dp),
                    vertical = uiScale.dp(8.dp)
                ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = pillColor,
                modifier = Modifier
                    .width(uiScale.dp(56.dp))
                    .height(uiScale.dp(32.dp))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = destination.icon,
                        contentDescription = destination.label,
                        tint = iconTint,
                        modifier = Modifier.size(uiScale.iconDp(22.dp))
                    )
                }
            }
            Spacer(modifier = Modifier.height(uiScale.dp(4.dp)))
            Text(
                text = destination.label,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
