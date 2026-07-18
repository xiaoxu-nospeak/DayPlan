package com.dayplan.app.ui.navigation

sealed class Route(val route: String) {
    data object Home : Route("home")
    data object TaskDetail : Route("task_detail/{taskId}") {
        fun createRoute(taskId: Long? = null): String {
            return if (taskId != null) "task_detail/$taskId" else "task_detail/-1"
        }
    }
    data object Calendar : Route("calendar")
    data object Pomodoro : Route("pomodoro/{taskId}") {
        fun createRoute(taskId: Long? = null): String {
            return if (taskId != null) "pomodoro/$taskId" else "pomodoro/-1"
        }
    }
    data object Statistics : Route("statistics")
    data object Search : Route("search")
    data object Settings : Route("settings")
    data object ListView : Route("list/{listId}") {
        fun createRoute(listId: Long): String = "list/$listId"
    }
}
