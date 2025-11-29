package com.example.kanban.ui

import android.graphics.Color
import android.os.Bundle
import android.view.*
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.Fragment
import com.example.kanban.R
import com.example.kanban.data.KanbanRepository
import com.example.kanban.model.Task
import com.skydoves.colorpickerview.listeners.ColorEnvelopeListener
import com.skydoves.colorpickerview.ColorEnvelope
import com.skydoves.colorpickerview.ColorPickerDialog

class TaskDetailFragment : Fragment() {

    interface TaskDetailListener {
        fun onTaskDeleted()
        fun onTaskUpdated()
    }

    private var listener: TaskDetailListener? = null
    private lateinit var taskId: String
    private var currentTask: Task? = null
    private var selectedColor: Int = Color.RED

    override fun onAttach(context: android.content.Context) {
        super.onAttach(context)
        if (context is TaskDetailListener) listener = context
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        taskId = arguments?.getString(ARG_TASK_ID) ?: ""
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, s: Bundle?): View {
        return inflater.inflate(R.layout.fragment_task_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        val etTitle = view.findViewById<EditText>(R.id.etTitle)
        val etDesc = view.findViewById<EditText>(R.id.etDescription)

        val btnPickColor = view.findViewById<Button>(R.id.btnPickColor)
        val colorPreview = view.findViewById<View>(R.id.colorPreview)

        val btnSave = view.findViewById<Button>(R.id.btnSave)
        val btnBack = view.findViewById<Button>(R.id.btnBack)
        val btnDelete = view.findViewById<Button>(R.id.btnDelete)

        // ------------ carregar task -------------
        currentTask = KanbanRepository.getColumns().flatMap { it.tasks }.find { it.id == taskId }

        currentTask?.let {
            etTitle.setText(it.title)
            etDesc.setText(it.description)
            selectedColor = it.color
            colorPreview.setBackgroundColor(it.color)
        }

        // ------------ COLOR PICKER --------------
        btnPickColor.setOnClickListener {
            ColorPickerDialog.Builder(requireContext())
                .setTitle("Escolher cor")
                .setPreferenceName("MyColorPicker")

                .setPositiveButton(
                    "OK",
                    ColorEnvelopeListener { envelope, _ ->
                        val color = envelope?.color ?: Color.BLUE
                        selectedColor = color
                        colorPreview.setBackgroundColor(color)
                    }
                )

                .setNegativeButton("Cancelar") { dialog, _ ->
                    dialog?.dismiss()
                }

                .attachAlphaSlideBar(true)
                .attachBrightnessSlideBar(true)
                .show()
        }

        // ------------ SALVAR --------------
        btnSave.setOnClickListener {
            val task = currentTask ?: return@setOnClickListener

            task.title = etTitle.text.toString()
            task.description = etDesc.text.toString()
            task.color = selectedColor

            KanbanRepository.updateTask(task)
            listener?.onTaskUpdated()
        }

        btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        btnDelete.setOnClickListener {
            KanbanRepository.removeTask(taskId)
            listener?.onTaskDeleted()
        }
    }

    companion object {
        private const val ARG_TASK_ID = "task_id"

        fun newInstance(taskId: String) = TaskDetailFragment().apply {
            arguments = Bundle().apply { putString(ARG_TASK_ID, taskId) }
        }
    }
}