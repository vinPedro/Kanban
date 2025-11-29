package com.example.kanban.model

import java.util.UUID

data class Column(
    val id: String = UUID.randomUUID().toString(),
    var name: String,
    var color: Int,
    val tasks: MutableList<Task> = mutableListOf()
)