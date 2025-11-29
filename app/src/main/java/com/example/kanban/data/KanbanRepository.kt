package com.example.kanban.data

import com.example.kanban.model.Column
import com.example.kanban.model.Task

object KanbanRepository {
    private val columns = mutableListOf<Column>()
    private val listeners = mutableListOf<() -> Unit>()

    init {
        // Dados iniciais de exemplo
        columns.add(Column(name = "To Do", color = 0xFF89CFF0.toInt()))
        columns.add(Column(name = "Doing", color = 0xFFFADCDC.toInt()))
        columns.add(Column(name = "Done", color = 0xFF77DD77.toInt()))
    }

    fun getColumns(): List<Column> = columns

    fun addColumn(column: Column) {
        columns.add(column)
        notifyChanged()
    }

    fun removeColumn(columnId: String): Boolean {
        val col = columns.find { it.id == columnId } ?: return false
        if (col.tasks.isNotEmpty()) return false // não pode deletar se houver tarefas
        columns.remove(col)
        notifyChanged()
        return true
    }

    fun addTask(columnId: String, task: Task) {
        columns.find { it.id == columnId }?.tasks?.add(task)
        notifyChanged()
    }

    fun removeTask(taskId: String) {
        columns.forEach { col ->
            val t = col.tasks.find { it.id == taskId }
            if (t != null) {
                col.tasks.remove(t)
                notifyChanged()
                return
            }
        }
    }

    fun updateTask(updated: Task) {
        columns.forEach { col ->
            val idx = col.tasks.indexOfFirst { it.id == updated.id }
            if (idx >= 0) {
                col.tasks[idx] = updated
                notifyChanged()
                return
            }
        }
    }

    fun moveTask(taskId: String, toColumnId: String, toPosition: Int = -1) {
        var movingTask: Task? = null
        var fromColumn: Column? = null
        columns.forEach { col ->
            val t = col.tasks.find { it.id == taskId }
            if (t != null) {
                movingTask = t
                fromColumn = col
            }
        }
        if (movingTask == null) return
        fromColumn?.tasks?.remove(movingTask)
        val toCol = columns.find { it.id == toColumnId } ?: return
        if (toPosition >= 0 && toPosition <= toCol.tasks.size) {
            toCol.tasks.add(toPosition, movingTask!!)
        } else {
            toCol.tasks.add(movingTask!!)
        }
        notifyChanged()
    }

    fun subscribe(listener: () -> Unit) {
        listeners.add(listener)
    }

    fun unsubscribe(listener: () -> Unit) {
        listeners.remove(listener)
    }

    private fun notifyChanged() {
        listeners.forEach { it.invoke() }
    }

    fun updateColumn(columnId: String, name: String, color: Int): Boolean {
        val col = columns.find { it.id == columnId } ?: return false
        col.name = name
        col.color = color
        return true
    }


    fun getColumnById(id: String): Column? {
        return columns.find { it.id == id }
    }
}
