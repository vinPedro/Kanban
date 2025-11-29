package com.example.kanban.ui


import android.view.DragEvent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.kanban.R
import com.example.kanban.model.Column
import com.example.kanban.model.Task

class ColumnAdapter(
    private val columns: List<Column>,
    private val onTaskMoved: (taskId: String, targetColumnId: String) -> Unit,
    private val onTaskClicked: (taskId: String) -> Unit
) : RecyclerView.Adapter<ColumnAdapter.ColumnVH>() {

    inner class ColumnVH(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.columnTitle)
        val recycler: RecyclerView = view.findViewById(R.id.columnRecycler)
        val container: View = view.findViewById(R.id.columnContainer)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ColumnVH {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_column, parent, false)
        return ColumnVH(v)
    }

    override fun onBindViewHolder(holder: ColumnVH, position: Int) {
        val col = columns[position]
        holder.title.text = col.name

        // TaskAdapter agora exige onTaskClicked → precisa passar
        val adapter = TaskAdapter(col.tasks, onTaskClicked)
        holder.recycler.layoutManager = LinearLayoutManager(holder.itemView.context)
        holder.recycler.adapter = adapter

        // Drag and Drop para mover tarefas
        holder.container.setOnDragListener { _, event ->
            when (event.action) {
                DragEvent.ACTION_DRAG_STARTED -> true

                DragEvent.ACTION_DROP -> {
                    val taskId = event.clipData.getItemAt(0).text.toString()
                    onTaskMoved(taskId, col.id)
                    true
                }

                else -> true
            }
        }
    }

    override fun getItemCount(): Int = columns.size
}