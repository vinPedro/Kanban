package com.example.kanban.ui

import android.graphics.Color
import android.os.Bundle
import android.view.*
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.kanban.R
import com.example.kanban.data.KanbanRepository
import com.example.kanban.model.Task
import android.widget.EditText
import android.widget.Spinner
import android.widget.Button
import androidx.fragment.app.FragmentManager
import com.skydoves.colorpickerview.listeners.ColorEnvelopeListener
import com.skydoves.colorpickerview.ColorEnvelope
import com.skydoves.colorpickerview.ColorPickerDialog


class AddTaskFragment : Fragment() {

    companion object {
        fun newInstance(): AddTaskFragment = AddTaskFragment()
    }

    // COR FINAL ESCOLHIDA PELO USUÁRIO
    private var chosenColor: Int = Color.parseColor("#2196F3")

    interface AddTaskListener {
        fun onTaskSaved(columnId: String, task: Task)
    }

    private var listener: AddTaskListener? = null

    override fun onAttach(context: android.content.Context) {
        super.onAttach(context)
        if (context is AddTaskListener) listener = context
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, state: Bundle?): View {
        return inflater.inflate(R.layout.fragment_add_task, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        val etTitle = view.findViewById<EditText>(R.id.etTitle)
        val etDescription = view.findViewById<EditText>(R.id.etDescription)
        val spinnerColumns = view.findViewById<Spinner>(R.id.spinnerColumns)
        val btnSave = view.findViewById<Button>(R.id.btnSave)
        val btnCancel = view.findViewById<Button>(R.id.btnCancel)
        val btnPickColor = view.findViewById<Button>(R.id.btnPickColor)
        val colorPreview = view.findViewById<View>(R.id.colorPreview)

        // Exibe a cor inicial
        colorPreview.setBackgroundColor(chosenColor)

        // ----- CARREGA COLUNAS -----
        val columns = KanbanRepository.getColumns()
        val names = columns.map { it.name }

        spinnerColumns.adapter = ArrayAdapter(
            requireContext(),
            android.R.layout.simple_spinner_item,
            names
        ).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        // ----- COLOR PICKER -----
        btnPickColor.setOnClickListener {
            ColorPickerDialog.Builder(requireContext())
                .setTitle("Escolher cor")
                .setPreferenceName("MyColorPicker")

                .setPositiveButton(
                    "OK",
                    ColorEnvelopeListener { envelope, _ ->
                        val color = envelope?.color ?: Color.BLUE
                        chosenColor = color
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



        // ----- SALVAR TAREFA -----
        btnSave.setOnClickListener {

            val title = etTitle.text.toString().trim()

            if (title.isEmpty()) {
                Toast.makeText(requireContext(), "Título obrigatório", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val desc = etDescription.text.toString()

            val selectedColumn =
                columns.getOrNull(spinnerColumns.selectedItemPosition) ?: columns.first()

            val task = Task(
                title = title,
                description = desc,
                color = chosenColor ?: Color.parseColor("#2196F3") // fallback
            )

            KanbanRepository.addTask(selectedColumn.id, task)

            listener?.onTaskSaved(selectedColumn.id, task)
        }

        // ----- CANCELAR -----
        btnCancel.setOnClickListener {
            parentFragmentManager.popBackStack(
                null,
                FragmentManager.POP_BACK_STACK_INCLUSIVE
            )
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, BoardFragment())
                .commit()
        }
    }
}
