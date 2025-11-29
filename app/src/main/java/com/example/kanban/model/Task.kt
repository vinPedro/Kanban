package com.example.kanban.model

import java.util.UUID

data class Task(
    val id: String = UUID.randomUUID().toString(),
    var title: String,
    var description: String = "",
    var color: Int // color int (e.g. ContextCompat.getColor(...))
)