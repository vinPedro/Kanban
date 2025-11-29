package com.example.kanban

import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import com.example.kanban.model.Column
import com.example.kanban.model.Task
import com.example.kanban.ui.*

class MainActivity : AppCompatActivity(),
    BoardFragment.BoardActions,
    AddColumnFragment.AddColumnListener,
    AddTaskFragment.AddTaskListener,
    ColumnDetailFragment.ColumnDetailListener,
    TaskDetailFragment.TaskDetailListener {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, BoardFragment())
                .commit()
        }

        findViewById<Button>(R.id.btnAddTask).setOnClickListener {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, AddTaskFragment.newInstance())
                .addToBackStack(null)
                .commit()
        }

        findViewById<Button>(R.id.btnAddColumn).setOnClickListener {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, AddColumnFragment.newInstance())
                .addToBackStack(null)
                .commit()
        }
    }

    override fun openTaskDetail(taskId: String) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, TaskDetailFragment.newInstance(taskId))
            .addToBackStack(null)
            .commit()
    }

    override fun openColumnDetail(columnId: String) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, ColumnDetailFragment.newInstance(columnId))
            .addToBackStack(null)
            .commit()
    }

    override fun onColumnSaved(column: Column) {
        supportFragmentManager.popBackStack()
    }

    override fun onTaskSaved(columnId: String, task: Task) {
        supportFragmentManager.popBackStack()
    }

    override fun onColumnUpdated() { supportFragmentManager.popBackStack() }
    override fun onColumnDeleted() { supportFragmentManager.popBackStack() }
    override fun onTaskUpdated() { supportFragmentManager.popBackStack() }
    override fun onTaskDeleted() { supportFragmentManager.popBackStack() }
}
