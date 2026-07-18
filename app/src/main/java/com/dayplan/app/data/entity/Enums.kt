package com.dayplan.app.data.entity

enum class Priority {
    LOW,
    MEDIUM,
    HIGH,
    URGENT
}

enum class RepeatType {
    NONE,
    DAILY,
    WEEKLY,
    MONTHLY,
    YEARLY
}

enum class TaskStatus {
    PENDING,
    IN_PROGRESS,
    COMPLETED,
    CANCELLED
}
