package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.WaterDrop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.HistoryStatsScreen
import com.example.ui.screens.SettingsScreen

sealed class NavItem(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    object Dashboard : NavItem("Hydration", Icons.Filled.WaterDrop, Icons.Outlined.WaterDrop, "nav_dashboard")
    object Analytics : NavItem("Analytics", Icons.Filled.BarChart, Icons.Outlined.BarChart, "nav_analytics")
    object Settings : NavItem("Settings", Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings")
}

@Composable
fun MainAppNav(viewModel: HydrationViewModel) {
    val items = listOf(
        NavItem.Dashboard,
        NavItem.Analytics,
        NavItem.Settings
    )

    var selectedIndex by remember { mutableIntStateOf(0) }

    // Collect States
    val currentIntakeMl by viewModel.currentIntakeMl.collectAsStateWithLifecycle()
    val effectiveGoalMl by viewModel.effectiveGoalMl.collectAsStateWithLifecycle()
    val streakDays by viewModel.streakDays.collectAsStateWithLifecycle()
    val exerciseBonusMl by viewModel.exerciseBonusMl.collectAsStateWithLifecycle()
    val todayLogs by viewModel.todayLogs.collectAsStateWithLifecycle()
    val userSettings by viewModel.userSettings.collectAsStateWithLifecycle()

    val weeklyData by viewModel.weeklyData.collectAsStateWithLifecycle()
    val beverageBreakdown by viewModel.beverageBreakdown.collectAsStateWithLifecycle()
    val totalLitersConsumed by viewModel.totalLitersConsumed.collectAsStateWithLifecycle()
    val averageDailyMl by viewModel.averageDailyMl.collectAsStateWithLifecycle()
    val bestStreakDays by viewModel.bestStreakDays.collectAsStateWithLifecycle()

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface
            ) {
                items.forEachIndexed { index, item ->
                    val isSelected = selectedIndex == index
                    NavigationBarItem(
                        selected = isSelected,
                        onClick = { selectedIndex = index },
                        label = {
                            Text(
                                text = item.title,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                            )
                        },
                        icon = {
                            Icon(
                                imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                contentDescription = item.title
                            )
                        },
                        modifier = Modifier.testTag(item.testTag)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(modifier = Modifier.padding(innerPadding)) {
            when (selectedIndex) {
                0 -> DashboardScreen(
                    currentIntakeMl = currentIntakeMl,
                    effectiveGoalMl = effectiveGoalMl,
                    streakDays = streakDays,
                    exerciseBonusMl = exerciseBonusMl,
                    todayLogs = todayLogs,
                    onQuickAdd = { amount, beverage, note ->
                        viewModel.addWaterLog(amount, beverage, note)
                    },
                    onDeleteLog = { log ->
                        viewModel.deleteWaterLog(log)
                    },
                    onLogExercise = { name, duration, intensity, extraWater ->
                        viewModel.logExercise(name, duration, intensity, extraWater)
                    }
                )

                1 -> HistoryStatsScreen(
                    weeklyData = weeklyData,
                    beverageBreakdown = beverageBreakdown,
                    totalLitersConsumed = totalLitersConsumed,
                    averageDailyMl = averageDailyMl,
                    bestStreakDays = bestStreakDays
                )

                2 -> SettingsScreen(
                    userSettings = userSettings,
                    onSaveSettings = { goal, weight, reminder, interval ->
                        viewModel.saveSettings(goal, weight, reminder, interval)
                    },
                    onResetData = {
                        viewModel.resetTodayData()
                    }
                )
            }
        }
    }
}
