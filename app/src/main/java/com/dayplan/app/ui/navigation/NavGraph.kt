package com.dayplan.app.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.dayplan.app.ui.components.BottomNavBar
import com.dayplan.app.ui.screens.calendar.CalendarScreen
import com.dayplan.app.ui.screens.calendar.CalendarViewModel
import com.dayplan.app.ui.screens.home.HomeScreen
import com.dayplan.app.ui.screens.home.HomeViewModel
import com.dayplan.app.ui.screens.home.ListScreen
import com.dayplan.app.ui.screens.home.ListViewModel
import com.dayplan.app.ui.screens.pomodoro.PomodoroScreen
import com.dayplan.app.ui.screens.pomodoro.PomodoroViewModel
import com.dayplan.app.ui.screens.search.SearchScreen
import com.dayplan.app.ui.screens.search.SearchViewModel
import com.dayplan.app.ui.screens.settings.SettingsScreen
import com.dayplan.app.ui.screens.stats.StatisticsScreen
import com.dayplan.app.ui.screens.task.TaskDetailScreen
import com.dayplan.app.ui.screens.task.TaskDetailViewModel

private val defaultEnterTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    slideIntoContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.Left,
        animationSpec = tween(300)
    ) + fadeIn(animationSpec = tween(300))
}

private val defaultExitTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    slideOutOfContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.Left,
        animationSpec = tween(300)
    ) + fadeOut(animationSpec = tween(300))
}

private val defaultPopEnterTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> EnterTransition = {
    slideIntoContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.Right,
        animationSpec = tween(300)
    ) + fadeIn(animationSpec = tween(300))
}

private val defaultPopExitTransition: AnimatedContentTransitionScope<NavBackStackEntry>.() -> ExitTransition = {
    slideOutOfContainer(
        towards = AnimatedContentTransitionScope.SlideDirection.Right,
        animationSpec = tween(300)
    ) + fadeOut(animationSpec = tween(300))
}

@Composable
fun SetupNavigation(navController: NavHostController) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val showBottomBar = currentRoute in listOf(
        Route.Home.route,
        Route.Calendar.route,
        Route.Statistics.route,
        Route.Settings.route
    )

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                BottomNavBar(
                    currentRoute = currentRoute,
                    onNavigate = { route ->
                        if (route != currentRoute) {
                            navController.navigate(route) {
                                popUpTo(Route.Home.route) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    }
                )
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Route.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
        // Home Screen
        composable(
            route = Route.Home.route,
            enterTransition = defaultEnterTransition,
            exitTransition = defaultExitTransition,
            popEnterTransition = defaultPopEnterTransition,
            popExitTransition = defaultPopExitTransition
        ) {
            val viewModel: HomeViewModel = hiltViewModel()
            HomeScreen(
                onTaskClick = { taskId ->
                    navController.navigate(Route.TaskDetail.createRoute(taskId))
                },
                onAddTask = {
                    navController.navigate(Route.TaskDetail.createRoute())
                },
                onListClick = { listId ->
                    navController.navigate(Route.ListView.createRoute(listId))
                },
                onNavigateToSearch = {
                    navController.navigate(Route.Search.route)
                },
                viewModel = viewModel
            )
        }

        // Task Detail Screen
        composable(
            route = Route.TaskDetail.route,
            arguments = listOf(
                navArgument("taskId") {
                    type = NavType.LongType
                    defaultValue = -1L
                },
                navArgument("dueDate") {
                    type = NavType.LongType
                    nullable = true
                    defaultValue = null
                },
                navArgument("listId") {
                    type = NavType.LongType
                    nullable = true
                    defaultValue = null
                }
            ),
            enterTransition = defaultEnterTransition,
            exitTransition = defaultExitTransition,
            popEnterTransition = defaultPopEnterTransition,
            popExitTransition = defaultPopExitTransition
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getLong("taskId") ?: -1L
            val viewModel: TaskDetailViewModel = hiltViewModel()
            TaskDetailScreen(
                taskId = if (taskId == -1L) null else taskId,
                onNavigateBack = { navController.popBackStack() },
                onNavigateToPomodoro = { pomTaskId ->
                    navController.navigate(Route.Pomodoro.createRoute(pomTaskId))
                },
                viewModel = viewModel
            )
        }

        // Calendar Screen
        composable(
            route = Route.Calendar.route,
            enterTransition = defaultEnterTransition,
            exitTransition = defaultExitTransition,
            popEnterTransition = defaultPopEnterTransition,
            popExitTransition = defaultPopExitTransition
        ) {
            val viewModel: CalendarViewModel = hiltViewModel()
            CalendarScreen(
                onTaskClick = { taskId ->
                    navController.navigate(Route.TaskDetail.createRoute(taskId))
                },
                onAddTask = { date ->
                    navController.navigate(Route.TaskDetail.createRoute(dueDate = date.toEpochDay()))
                },
                onToggleComplete = { taskId ->
                    viewModel.toggleTaskComplete(taskId)
                },
                viewModel = viewModel
            )
        }

        // Pomodoro Screen
        composable(
            route = Route.Pomodoro.route,
            arguments = listOf(
                navArgument("taskId") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            ),
            enterTransition = defaultEnterTransition,
            exitTransition = defaultExitTransition,
            popEnterTransition = defaultPopEnterTransition,
            popExitTransition = defaultPopExitTransition
        ) { backStackEntry ->
            val taskId = backStackEntry.arguments?.getLong("taskId") ?: -1L
            val viewModel: PomodoroViewModel = hiltViewModel()
            PomodoroScreen(
                taskId = if (taskId == -1L) null else taskId,
                onNavigateBack = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        // Statistics Screen
        composable(
            route = Route.Statistics.route,
            enterTransition = defaultEnterTransition,
            exitTransition = defaultExitTransition,
            popEnterTransition = defaultPopEnterTransition,
            popExitTransition = defaultPopExitTransition
        ) {
            StatisticsScreen()
        }

        // Search Screen
        composable(
            route = Route.Search.route,
            enterTransition = defaultEnterTransition,
            exitTransition = defaultExitTransition,
            popEnterTransition = defaultPopEnterTransition,
            popExitTransition = defaultPopExitTransition
        ) {
            val viewModel: SearchViewModel = hiltViewModel()
            SearchScreen(
                onTaskClick = { taskId ->
                    navController.navigate(Route.TaskDetail.createRoute(taskId))
                },
                onNavigateBack = { navController.popBackStack() },
                viewModel = viewModel
            )
        }

        // Settings Screen
        composable(
            route = Route.Settings.route,
            enterTransition = defaultEnterTransition,
            exitTransition = defaultExitTransition,
            popEnterTransition = defaultPopEnterTransition,
            popExitTransition = defaultPopExitTransition
        ) {
            SettingsScreen()
        }

        // List View Screen
        composable(
            route = Route.ListView.route,
            arguments = listOf(
                navArgument("listId") {
                    type = NavType.LongType
                    defaultValue = -1L
                }
            ),
            enterTransition = defaultEnterTransition,
            exitTransition = defaultExitTransition,
            popEnterTransition = defaultPopEnterTransition,
            popExitTransition = defaultPopExitTransition
        ) { backStackEntry ->
            val listId = backStackEntry.arguments?.getLong("listId") ?: -1L
            val viewModel: ListViewModel = hiltViewModel()
            ListScreen(
                listId = listId,
                onTaskClick = { taskId ->
                    navController.navigate(Route.TaskDetail.createRoute(taskId))
                },
                onNavigateBack = { navController.popBackStack() },
                onAddTask = { listIdForTask ->
                    navController.navigate(Route.TaskDetail.createRoute(listId = listIdForTask))
                },
                viewModel = viewModel
            )
        }
    }
    }
}
