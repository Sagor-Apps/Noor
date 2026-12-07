package com.example.presentation.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Build
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.core.designsystem.IslamicPatternBackground
import com.example.core.designsystem.NoorThemeTokens
import com.example.presentation.calendar.CalendarScreen
import com.example.presentation.home.HomeScreen
import com.example.presentation.prayer.PrayerTimesScreen
import com.example.presentation.quran.QuranHomeScreen
import com.example.presentation.quran.QuranMemorizerScreen
import com.example.presentation.quran.SurahReaderScreen
import com.example.presentation.settings.AboutScreen
import com.example.presentation.settings.SettingsScreen
import com.example.presentation.tools.DuasScreen
import com.example.presentation.tools.FitrahScreen
import com.example.presentation.tools.MirathScreen
import com.example.presentation.tools.PrayerTrackerScreen
import com.example.presentation.tools.QiblaScreen
import com.example.presentation.tools.TasbihScreen
import com.example.presentation.tools.ToolsHubScreen
import com.example.presentation.tools.ZakatScreen
import kotlinx.serialization.Serializable

@Serializable object HomeRoute
@Serializable object QuranRoute
@Serializable data class SurahReaderRoute(val surahNumber: Int, val initialAyah: Int = 1)
@Serializable object CalendarRoute
@Serializable object ToolsRoute
@Serializable object SettingsRoute
@Serializable object PrayerTimesRoute
@Serializable object QiblaRoute
@Serializable object TasbihRoute
@Serializable object ZakatRoute
@Serializable object MirathRoute
@Serializable object FitrahRoute
@Serializable object DuasRoute
@Serializable object PrayerTrackerRoute
@Serializable object QuranMemorizerRoute
@Serializable object AboutRoute

private data class TopLevelTab(
    val route: Any,
    val routeClass: kotlin.reflect.KClass<*>,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String,
)

@Composable
fun NoorAppRoot() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDest = backStackEntry?.destination
    val ext = NoorThemeTokens.colors

    val tabs = listOf(
        TopLevelTab(HomeRoute, HomeRoute::class, R.string.nav_home, Icons.Filled.Home, Icons.Outlined.Home, "nav_home"),
        TopLevelTab(QuranRoute, QuranRoute::class, R.string.nav_quran, Icons.AutoMirrored.Filled.MenuBook, Icons.AutoMirrored.Outlined.MenuBook, "nav_quran"),
        TopLevelTab(CalendarRoute, CalendarRoute::class, R.string.nav_calendar, Icons.Filled.CalendarMonth, Icons.Outlined.CalendarMonth, "nav_calendar"),
        TopLevelTab(ToolsRoute, ToolsRoute::class, R.string.nav_tools, Icons.Filled.Build, Icons.Outlined.Build, "nav_tools"),
        TopLevelTab(SettingsRoute, SettingsRoute::class, R.string.nav_settings, Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings"),
    )

    val showBottomBar = tabs.any { tab ->
        currentDest?.hierarchy?.any { it.hasRoute(tab.routeClass) } == true
    }

    fun navigateToTab(route: Any) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    IslamicPatternBackground {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = Color.Transparent,
                contentColor = MaterialTheme.colorScheme.onBackground,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                bottomBar = {
                    if (showBottomBar && !useRail) {
                        NoorPillBottomBar(
                            tabs = tabs,
                            currentDest = currentDest,
                            onSelectTab = ::navigateToTab,
                        )
                    }
                },
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                ) {
                    if (showBottomBar && useRail) {
                        NavigationRail(
                            containerColor = ext.navBarContainer.copy(alpha = 0.94f),
                            modifier = Modifier.fillMaxHeight(),
                        ) {
                            tabs.forEach { tab ->
                                val isSelected = currentDest?.hierarchy?.any { it.hasRoute(tab.routeClass) } == true
                                val label = stringResource(tab.labelRes)
                                NavigationRailItem(
                                    selected = isSelected,
                                    onClick = { navigateToTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = label,
                                        )
                                    },
                                    label = { Text(label, maxLines = 1) },
                                    modifier = Modifier.testTag(tab.tag),
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .then(if (showBottomBar) Modifier.statusBarsPadding() else Modifier),
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = HomeRoute,
                            enterTransition = {
                                val targetIsTab = tabs.any { t -> targetState.destination.hasRoute(t.routeClass) }
                                if (targetIsTab) {
                                    fadeIn(animationSpec = tween(220)) +
                                        scaleIn(initialScale = 0.985f, animationSpec = tween(220))
                                } else {
                                    slideInHorizontally(animationSpec = tween(260)) { it / 4 } +
                                        fadeIn(animationSpec = tween(220))
                                }
                            },
                            exitTransition = {
                                fadeOut(animationSpec = tween(180))
                            },
                            popEnterTransition = {
                                fadeIn(animationSpec = tween(220))
                            },
                            popExitTransition = {
                                val initialIsTab = tabs.any { t -> initialState.destination.hasRoute(t.routeClass) }
                                if (initialIsTab) {
                                    fadeOut(animationSpec = tween(180))
                                } else {
                                    slideOutHorizontally(animationSpec = tween(240)) { it / 4 } +
                                        fadeOut(animationSpec = tween(180))
                                }
                            },
                        ) {
                            composable<HomeRoute> {
                                HomeScreen(
                                    onOpenPrayerSchedule = { navController.navigate(PrayerTimesRoute) },
                                    onOpenQuran = { navigateToTab(QuranRoute) },
                                    onContinueSurah = { surah, ayah ->
                                        navController.navigate(SurahReaderRoute(surah, ayah))
                                    },
                                    onOpenQibla = { navController.navigate(QiblaRoute) },
                                    onOpenTasbih = { navController.navigate(TasbihRoute) },
                                    onOpenZakat = { navController.navigate(ZakatRoute) },
                                    onOpenDuas = { navController.navigate(DuasRoute) },
                                    onOpenMirath = { navController.navigate(MirathRoute) },
                                    onOpenCalendar = { navigateToTab(CalendarRoute) },
                                    onOpenTracker = { navController.navigate(PrayerTrackerRoute) },
                                    onOpenMemorizer = { navController.navigate(QuranMemorizerRoute) },
                                )
                            }
                            composable<QuranRoute> {
                                QuranHomeScreen(
                                    onOpenSurah = { surah, ayah ->
                                        navController.navigate(SurahReaderRoute(surah, ayah))
                                    },
                                    onOpenMemorizer = { navController.navigate(QuranMemorizerRoute) },
                                )
                            }
                            composable<SurahReaderRoute> {
                                SurahReaderScreen(onBack = { navController.popBackStack() })
                            }
                            composable<CalendarRoute> {
                                CalendarScreen()
                            }
                            composable<ToolsRoute> {
                                ToolsHubScreen(
                                    onOpenPrayerSchedule = { navController.navigate(PrayerTimesRoute) },
                                    onOpenQibla = { navController.navigate(QiblaRoute) },
                                    onOpenTasbih = { navController.navigate(TasbihRoute) },
                                    onOpenZakat = { navController.navigate(ZakatRoute) },
                                    onOpenMirath = { navController.navigate(MirathRoute) },
                                    onOpenFitrah = { navController.navigate(FitrahRoute) },
                                    onOpenDuas = { navController.navigate(DuasRoute) },
                                    onOpenTracker = { navController.navigate(PrayerTrackerRoute) },
                                    onOpenMemorizer = { navController.navigate(QuranMemorizerRoute) },
                                )
                            }
                            composable<SettingsRoute> {
                                SettingsScreen(onOpenAbout = { navController.navigate(AboutRoute) })
                            }
                            composable<PrayerTimesRoute> {
                                PrayerTimesScreen(
                                    onBack = { navController.popBackStack() },
                                    onOpenQibla = { navController.navigate(QiblaRoute) },
                                )
                            }
                            composable<QiblaRoute> {
                                QiblaScreen(onBack = { navController.popBackStack() })
                            }
                            composable<TasbihRoute> {
                                TasbihScreen(onBack = { navController.popBackStack() })
                            }
                            composable<ZakatRoute> {
                                ZakatScreen(onBack = { navController.popBackStack() })
                            }
                            composable<MirathRoute> {
                                MirathScreen(onBack = { navController.popBackStack() })
                            }
                            composable<FitrahRoute> {
                                FitrahScreen(onBack = { navController.popBackStack() })
                            }
                            composable<DuasRoute> {
                                DuasScreen(onBack = { navController.popBackStack() })
                            }
                            composable<PrayerTrackerRoute> {
                                PrayerTrackerScreen(onBack = { navController.popBackStack() })
                            }
                            composable<QuranMemorizerRoute> {
                                QuranMemorizerScreen(onBack = { navController.popBackStack() })
                            }
                            composable<AboutRoute> {
                                AboutScreen(onBack = { navController.popBackStack() })
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NoorPillBottomBar(
    tabs: List<TopLevelTab>,
    currentDest: androidx.navigation.NavDestination?,
    onSelectTab: (Any) -> Unit,
) {
    val ext = NoorThemeTokens.colors
    Surface(
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        color = ext.navBarContainer,
        border = BorderStroke(0.75.dp, ext.dividerColor.copy(alpha = 0.6f)),
        shadowElevation = 10.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            tabs.forEach { tab ->
                val isSelected = currentDest?.hierarchy?.any { it.hasRoute(tab.routeClass) } == true
                val label = stringResource(tab.labelRes)
                val pillColor by animateColorAsState(
                    targetValue = if (isSelected) ext.navBarPill else Color.Transparent,
                    animationSpec = tween(220),
                    label = "nav_pill_${tab.tag}",
                )
                val iconTint by animateColorAsState(
                    targetValue = if (isSelected) ext.textPrimary else ext.textSecondary,
                    animationSpec = tween(220),
                    label = "nav_tint_${tab.tag}",
                )

                Surface(
                    shape = RoundedCornerShape(50),
                    color = pillColor,
                    modifier = Modifier
                        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
                        .clip(RoundedCornerShape(50))
                        .clickable(
                            role = Role.Tab,
                            onClick = { onSelectTab(tab.route) },
                        )
                        .semantics {
                            selected = isSelected
                            contentDescription = label
                        }
                        .testTag(tab.tag),
                ) {
                    Row(
                        modifier = Modifier
                            .height(48.dp)
                            .padding(horizontal = if (isSelected) 16.dp else 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                    ) {
                        Icon(
                            imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                            contentDescription = null,
                            tint = iconTint,
                            modifier = Modifier.size(22.dp),
                        )
                        AnimatedVisibility(visible = isSelected) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Spacer(modifier = Modifier.width(7.dp))
                                Text(
                                    text = label,
                                    color = ext.textPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
