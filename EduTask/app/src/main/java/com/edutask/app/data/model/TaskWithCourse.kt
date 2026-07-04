package com.edutask.app.data.model

import androidx.room.Embedded
import androidx.room.Relation

data class TaskWithCourse(
    @Embedded val task: Task,
    @Relation(
        parentColumn = "course_id",
        entityColumn = "id"
    )
    val course: Course?
)
