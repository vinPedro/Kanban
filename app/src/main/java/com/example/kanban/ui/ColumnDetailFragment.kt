package com.example.kanban.ui

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import androidx.fragment.app.Fragment
import com.example.kanban.R
import com.example.kanban.data.KanbanRepository
import yuku.ambilwarna.AmbilWarnaDialog

class ColumnDetailFragment : Fragment() {

    interface ColumnDetailListener {
        fun onColumnUpdated()
        fun onColumnDeleted()
    }

    private var listener: ColumnDetailListener? = null
    private lateinit var columnId: String

    private lateinit var edtName: EditText
    private lateinit var colorPreview: View
    private lateinit var btnPickColor: Button
    private lateinit var btnSave: Button
    private lateinit var btnDelete: Button
    private lateinit var btnBack: Button

    private var currentColor: Int = Color.LTGRAY

    companion object {
        private const val ARG_ID = "column_id"

        fun newInstance(columnId: String): ColumnDetailFragment {
            val f = ColumnDetailFragment()
            val b = Bundle()
            b.putString(ARG_ID, columnId)
            f.arguments = b
            return f
        }
    }

    override fun onAttach(context: android.content.Context) {
        super.onAttach(context)
        if (context is ColumnDetailListener) listener = context
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        columnId = requireArguments().getString(ARG_ID)!!
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(R.layout.fragment_column_detail, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        edtName = view.findViewById(R.id.etColumnName)
        colorPreview = view.findViewById(R.id.colorPreviewColumn)
        btnPickColor = view.findViewById(R.id.btnPickColorColumn)
        btnSave = view.findViewById(R.id.btnSaveColumn)
        btnDelete = view.findViewById(R.id.btnDeleteColumn)
        btnBack = view.findViewById(R.id.btnBack)

        val col = KanbanRepository.getColumnById(columnId) ?: return

        edtName.setText(col.name)
        currentColor = col.color
        colorPreview.setBackgroundColor(currentColor)

        // Botão escolher cor
        btnPickColor.setOnClickListener {
            val cp = AmbilWarnaDialog(requireContext(), currentColor, object : AmbilWarnaDialog.OnAmbilWarnaListener {
                override fun onCancel(dialog: AmbilWarnaDialog?) {}
                override fun onOk(dialog: AmbilWarnaDialog?, color: Int) {
                    currentColor = color
                    colorPreview.setBackgroundColor(color)
                }
            })
            cp.show()
        }

        // Botão salvar
        btnSave.setOnClickListener {
            val updated = KanbanRepository.updateColumn(columnId, edtName.text.toString(), currentColor)
            if (updated) listener?.onColumnUpdated()
        }

        // Botão excluir
        btnDelete.setOnClickListener {
            val ok = KanbanRepository.removeColumn(columnId)
            if (ok) listener?.onColumnDeleted()
        }

        // Botão voltar
        btnBack.setOnClickListener {
            requireActivity().supportFragmentManager.popBackStack()
        }
    }
}
