package com.example.kanban.ui

import android.graphics.Color
import android.os.Bundle
import android.view.*
import android.widget.Button
import android.widget.EditText
import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import com.example.kanban.R
import com.example.kanban.data.KanbanRepository
import com.example.kanban.model.Column
import com.skydoves.colorpickerview.listeners.ColorEnvelopeListener
import com.skydoves.colorpickerview.ColorEnvelope
import com.skydoves.colorpickerview.ColorPickerDialog
import java.util.*

class AddColumnFragment : Fragment() {

    companion object {
        fun newInstance(): AddColumnFragment = AddColumnFragment()
    }

    // COR FINAL ESCOLHIDA PELO USUÁRIO
    private var chosenColor: Int = Color.parseColor("#2196F3")

    interface AddColumnListener {
        fun onColumnSaved(column: Column)
    }

    private var listener: AddColumnListener? = null

    override fun onAttach(context: android.content.Context) {
        super.onAttach(context)
        if (context is AddColumnListener) listener = context
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_add_column, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        val etName = view.findViewById<EditText>(R.id.etColumnName)
        val btnSave = view.findViewById<Button>(R.id.btnSaveColumn)
        val btnBack = view.findViewById<Button>(R.id.btnBack)

        val btnPickColor = view.findViewById<Button>(R.id.btnPickColorColumn)
        val colorPreview = view.findViewById<View>(R.id.colorPreviewColumn)

        // Exibe a cor inicial
        colorPreview.setBackgroundColor(chosenColor)

        // seletor de cor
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

        // salvar
        btnSave.setOnClickListener {
            val name = etName.text.toString().trim()
            if (name.isEmpty()) return@setOnClickListener

            val newColumn = Column(
                id = UUID.randomUUID().toString(),
                name = name,
                color = chosenColor,
                tasks = mutableListOf()
            )

            KanbanRepository.addColumn(newColumn)
            listener?.onColumnSaved(newColumn)
        }

        // voltar
        btnBack.setOnClickListener {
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
