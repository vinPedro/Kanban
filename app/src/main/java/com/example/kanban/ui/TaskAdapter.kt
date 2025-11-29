package com.example.kanban.ui

import android.content.ClipData
import android.content.ClipDescription
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.kanban.R
import com.example.kanban.model.Task

class TaskAdapter(
    private val tasks: List<Task>,
    private val onTaskClicked: (taskId: String) -> Unit
) : RecyclerView.Adapter<TaskAdapter.VH>() {

    inner class VH(view: View) : RecyclerView.ViewHolder(view) {
        val title: TextView = view.findViewById(R.id.taskTitle)
        val container: View = view.findViewById(R.id.taskContainer)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
        val v = LayoutInflater.from(parent.context).inflate(R.layout.item_task, parent, false)
        return VH(v)
    }

    override fun onBindViewHolder(holder: VH, position: Int) {
        val t = tasks[position]
        holder.title.text = t.title
        holder.container.setBackgroundColor(t.color)

        holder.container.setOnClickListener {
            onTaskClicked(t.id)
        }

        // Drag start on long click
        holder.container.setOnLongClickListener { v ->
            val clipText = t.id
            val item = ClipData.Item(clipText)
            val mime = arrayOf(ClipDescription.MIMETYPE_TEXT_PLAIN)
            val data = ClipData(clipText, mime, item)
            v.startDragAndDrop(data, View.DragShadowBuilder(v), null, 0)
            true
        }
    }

    override fun getItemCount(): Int = tasks.size
}