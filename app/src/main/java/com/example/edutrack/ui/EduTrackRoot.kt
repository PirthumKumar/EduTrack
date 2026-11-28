package com.example.edutrack.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Category
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.edutrack.ui.components.AuroraBackground
import com.example.edutrack.ui.screens.DashboardScreen
import com.example.edutrack.ui.screens.HistoryScreen
import com.example.edutrack.ui.screens.SessionDetailScreen
import com.example.edutrack.ui.screens.SessionFormScreen
import com.example.edutrack.ui.screens.StatsScreen
import com.example.edutrack.ui.screens.SubjectsScreen
import com.example.edutrack.ui.screens.TimerScreen
import com.example.edutrack.ui.theme.Edu
import com.example.edutrack.viewmodel.DashboardViewModel
import com.example.edutrack.viewmodel.DetailViewModel
import com.example.edutrack.viewmodel.HistoryViewModel
import com.example.edutrack.viewmodel.SessionFormViewModel
import com.example.edutrack.viewmodel.StatsViewModel
import com.example.edutrack.viewmodel.SubjectsViewModel
import com.example.edutrack.viewmodel.TimerViewModel
import com.example.edutrack.viewmodel.eduViewModel
import kotlinx.coroutines.launch

object Routes {
    const val DASHBOARD = "dashboard"
    const val HISTORY = "history"
    const val TIMER = "timer"
    const val SUBJECTS = "subjects"
    const val STATS = "stats"
    const val FORM = "session_form/{sessionId}"
    const val DETAIL = "session_detail/{sessionId}"
    const val ARG_ID = "sessionId"

    fun form(sessionId: Long = -1L) = "session_form/$sessionId"
    fun detail(sessionId: Long) = "session_detail/$sessionId"
}

private data class NavItem(val route: String, val label: String, val icon: ImageVector)

private val navItems = listOf(
    NavItem(Routes.DASHBOARD, "Home", Icons.Rounded.Home),
    NavItem(Routes.HISTORY, "History", Icons.Rounded.History),
    NavItem(Routes.TIMER, "Focus", Icons.Rounded.Timer),
    NavItem(Routes.SUBJECTS, "Subjects", Icons.Rounded.Category),
    NavItem(Routes.STATS, "Stats", Icons.Rounded.BarChart)
)

@Composable
fun EduTrackRoot(timerVm: TimerViewModel, darkTheme: Boolean, onToggleTheme: () -> Unit) {
    val nav = rememberNavController()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // One place for all CRUD feedback: a Snackbar.
    val onMessage: (String) -> Unit = { msg ->
        scope.launch {
            snackbar.currentSnackbarData?.dismiss()
            snackbar.showSnackbar(msg, duration = SnackbarDuration.Short)
        }
    }

    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val isTopLevel = navItems.any { it.route == route }
    val showFab = route == Routes.DASHBOARD || route == Routes.HISTORY

    AuroraBackground {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = {
                SnackbarHost(snackbar) { data ->
                    Snackbar(
                        data, shape = RoundedCornerShape(16.dp),
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    )
                }
            },
            floatingActionButton = {
                AnimatedVisibility(showFab, enter = scaleIn() + fadeIn(), exit = scaleOut() + fadeOut()) {
                    ExtendedFloatingActionButton(
                        onClick = { nav.navigate(Routes.form()) },
                        icon = { Icon(Icons.Rounded.Add, null) },
                        text = { Text("Log session") },
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    )
                }
            },
            bottomBar = {
                AnimatedVisibility(isTopLevel, enter = slideInVertically { it } + fadeIn(), exit = slideOutVertically { it } + fadeOut()) {
                    GlassNavBar(route) { target -> navigateTopLevel(nav, target) }
                }
            }
        ) { inner ->
            NavHost(
                navController = nav,
                startDestination = Routes.DASHBOARD,
                modifier = Modifier.padding(inner),
                enterTransition = { fadeIn(tween(300)) + slideInHorizontally(tween(300)) { it / 12 } },
                exitTransition = { fadeOut(tween(200)) },
                popEnterTransition = { fadeIn(tween(300)) },
                popExitTransition = { fadeOut(tween(200)) + slideOutHorizontally(tween(300)) { it / 12 } }
            ) {
                composable(Routes.DASHBOARD) {
                    DashboardScreen(
                        vm = eduViewModel<DashboardViewModel>(),
                        darkTheme = darkTheme, onToggleTheme = onToggleTheme,
                        onOpenTimer = { navigateTopLevel(nav, Routes.TIMER) },
                        onOpenSubjects = { navigateTopLevel(nav, Routes.SUBJECTS) },
                        onMessage = onMessage
                    )
                }
                composable(Routes.HISTORY) {
                    HistoryScreen(eduViewModel<HistoryViewModel>(), onOpenSession = { nav.navigate(Routes.detail(it)) })
                }
                composable(Routes.TIMER) {
                    TimerScreen(timerVm, onMessage, onOpenSubjects = { navigateTopLevel(nav, Routes.SUBJECTS) })
                }
                composable(Routes.SUBJECTS) { SubjectsScreen(eduViewModel<SubjectsViewModel>(), onMessage) }
                composable(Routes.STATS) { StatsScreen(eduViewModel<StatsViewModel>()) }

                // Add / Edit form: sessionId = -1 means "new".
                composable(
                    Routes.FORM,
                    arguments = listOf(navArgument(Routes.ARG_ID) { type = NavType.LongType; defaultValue = -1L })
                ) { be ->
                    val id = be.arguments?.getLong(Routes.ARG_ID) ?: -1L
                    SessionFormScreen(
                        vm = eduViewModel<SessionFormViewModel>(id),
                        onBack = { nav.popBackStack() },
                        onSaved = { msg -> onMessage(msg); nav.popBackStack() },
                        onGoToSubjects = { navigateTopLevel(nav, Routes.SUBJECTS) }
                    )
                }
                composable(
                    Routes.DETAIL,
                    arguments = listOf(navArgument(Routes.ARG_ID) { type = NavType.LongType })
                ) { be ->
                    val id = be.arguments?.getLong(Routes.ARG_ID) ?: -1L
                    SessionDetailScreen(
                        vm = eduViewModel<DetailViewModel>(id),
                        onBack = { nav.popBackStack() },
                        onEdit = { nav.navigate(Routes.form(it)) },
                        onDeleted = { msg -> onMessage(msg); nav.popBackStack() }
                    )
                }
            }
        }
    }
}

private fun navigateTopLevel(nav: NavHostController, route: String) {
    nav.navigate(route) {
        popUpTo(nav.graph.findStartDestination().id) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/** Floating, rounded "glass" navigation bar. The selected tab expands to show its label. */
@Composable
private fun GlassNavBar(currentRoute: String?, onSelect: (String) -> Unit) {
    val shape = RoundedCornerShape(32.dp)
    Box(Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 12.dp, vertical = 10.dp)) {
        Row(
            Modifier.fillMaxWidth().clip(shape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.94f))
                .border(1.dp, Edu.colors.glassBorder, shape)
                .padding(6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            navItems.forEach { item -> NavTab(item, item.route == currentRoute) { onSelect(item.route) } }
        }
    }
}

@Composable
private fun NavTab(item: NavItem, selected: Boolean, onClick: () -> Unit) {
    val scheme = MaterialTheme.colorScheme
    val bg by animateColorAsState(if (selected) scheme.primary else Color.Transparent, label = "tab_bg")
    val fg by animateColorAsState(if (selected) scheme.onPrimary else scheme.onSurfaceVariant, label = "tab_fg")
    Row(
        Modifier.clip(CircleShape).background(bg).clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 10.dp).animateContentSize(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(item.icon, item.label, tint = fg)
        AnimatedVisibility(selected) {
            Text(item.label, color = fg, style = MaterialTheme.typography.labelLarge, maxLines = 1, modifier = Modifier.padding(start = 6.dp))
        }
    }
}
