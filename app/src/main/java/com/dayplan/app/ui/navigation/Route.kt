package com.dayplan.app.ui.navigation

sealed class Route(val route: String) {
    data object Home : Route("home")
    data object TaskDetail : Route("task_detail/{taskId}?dueDate={dueDate}&dueTime={dueTime}&listId={listId}") {
        fun createRoute(taskId: Long? = null, dueDate: Long? = null, dueTime: Long? = null, listId: Long? = null): String {
            val base = if (taskId != null) "task_detail/$taskId" else "task_detail/-1"
            val params = mutableListOf<String>()
            dueDate?.let { params.add("dueDate=$it") }
            dueTime?.let { params.add("dueTime=$it") }
            listId?.let { params.add("listId=$it") }
            return if (params.isEmpty()) base else "$base?${params.joinToString("&")}"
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
    data object Templates : Route("templates")
    data object Habits : Route("habits")
    data object ListView : Route("list/{listId}") {
        fun createRoute(listId: Long): String = "list/$listId"
    }
    data object PrivacyPolicy : Route("privacy_policy")
}
