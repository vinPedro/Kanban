package com.example.kanban.ui

import android.content.ClipDescription
import android.os.Bundle
import android.view.*
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.kanban.R
import com.example.kanban.data.KanbanRepository
import com.example.kanban.model.Column

class BoardFragment : Fragment() {


    interface BoardActions {
        fun openTaskDetail(taskId: String)
        fun openColumnDetail(columnId: String)   // ← ADICIONE ISTO
    }

    private var actions: BoardActions? = null

    override fun onAttach(context: android.content.Context) {
        super.onAttach(context)
        if (context is BoardActions) actions = context
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_board, container, false)
    }

    private lateinit var columnsContainer: LinearLayout

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        columnsContainer = view.findViewById(R.id.columnsContainer)
        KanbanRepository.subscribe(::reload)
        reload()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        KanbanRepository.unsubscribe(::reload)
    }

    private fun reload() {
        columnsContainer.removeAllViews()

        val cols = KanbanRepository.getColumns()
        val lp = LinearLayout.LayoutParams(
            resources.getDimensionPixelSize(R.dimen.column_width),
            LinearLayout.LayoutParams.MATCH_PARENT
        )
        lp.setMargins(8, 8, 8, 8)

        for (col in cols) {
            columnsContainer.addView(buildColumnView(col), lp)
        }
    }

    private fun buildColumnView(column: Column): View {
        val ctx = requireContext()
        val view = LayoutInflater.from(ctx).inflate(R.layout.item_column, null)

        val root = view.findViewById<View>(R.id.columnContainer)
        val recycler = view.findViewById<RecyclerView>(R.id.columnRecycler)
        val title = view.findViewById<TextView>(R.id.columnTitle)

        // aplica a cor definida na coluna
        root.setBackgroundColor(column.color)

        // título
        title.text = column.name

        // abre detalhes da coluna
        title.setOnClickListener {
            actions?.openColumnDetail(column.id)
        }

        // lista de tasks
        recycler.layoutManager = LinearLayoutManager(ctx)
        recycler.adapter = TaskAdapter(column.tasks) { taskId ->
            actions?.openTaskDetail(taskId)
        }

        // drag & drop
        view.setOnDragListener { v, event ->
            when (event.action) {
                DragEvent.ACTION_DRAG_STARTED ->
                    event.clipDescription?.hasMimeType(ClipDescription.MIMETYPE_TEXT_PLAIN) == true

                DragEvent.ACTION_DRAG_ENTERED -> { v.alpha = 0.8f; true }
                DragEvent.ACTION_DRAG_EXITED -> { v.alpha = 1f; true }

                DragEvent.ACTION_DROP -> {
                    v.alpha = 1f
                    val item = event.clipData.getItemAt(0)
                    KanbanRepository.moveTask(item.text.toString(), column.id)
                    true
                }

                DragEvent.ACTION_DRAG_ENDED -> { v.alpha = 1f; true }
                else -> false
            }
        }

        return view
    }
}
