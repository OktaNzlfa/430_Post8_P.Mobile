package com.example.post_pmob8okta

import android.app.DatePickerDialog
import android.content.Context
import android.view.LayoutInflater
import android.widget.Toast
import com.example.post_pmob8okta.databinding.UploadTaskDialogBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddTaskDialog(
    private val context: Context,
    private val ref: DatabaseReference,
    private val task: Task? = null
) {

    fun show() {
        val bind = UploadTaskDialogBinding.inflate(LayoutInflater.from(context))

        // kalau edit → isi dulu
        if (task != null) {
            bind.etTitle.setText(task.title)
            bind.etDesc.setText(task.desc)
            bind.etDeadline.setText(task.deadline)
        }

        bind.etDeadline.setOnClickListener {
            val c = Calendar.getInstance()

            val dialog = DatePickerDialog(
                context,
                { _, year, month, day ->
                    val cal = Calendar.getInstance()
                    cal.set(year, month, day)
                    val fmt = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
                    bind.etDeadline.setText(fmt.format(cal.time))
                },
                c.get(Calendar.YEAR),
                c.get(Calendar.MONTH),
                c.get(Calendar.DAY_OF_MONTH)
            )

            dialog.datePicker.minDate = System.currentTimeMillis()
            dialog.show()
        }

        val titleDialog = if (task == null) "Tambah Tugas Baru" else "Edit Tugas"

        MaterialAlertDialogBuilder(context)
            .setTitle(titleDialog)
            .setView(bind.root)
            .setPositiveButton("Simpan") { _, _ ->

                val title = bind.etTitle.text.toString()
                val desc = bind.etDesc.text.toString()
                val deadline = bind.etDeadline.text.toString()

                if (title.isEmpty() || deadline.isEmpty()) {
                    Toast.makeText(context, "Judul & Deadline wajib diisi!", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }

                if (task == null) save(title, desc, deadline)
                else update(title, desc, deadline)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun save(title: String, desc: String, deadline: String) {
        val id = ref.push().key!!
        val newTask = Task(id, title, desc, deadline, false)

        ref.child(id).setValue(newTask)
            .addOnSuccessListener {
                Toast.makeText(context, "Tugas berhasil ditambah!", Toast.LENGTH_SHORT).show()
            }
    }

    private fun update(title: String, desc: String, deadline: String) {
        val updateTask = Task(task!!.id, title, desc, deadline, task.done)

        ref.child(task.id!!).setValue(updateTask)
            .addOnSuccessListener {
                Toast.makeText(context, "Tugas berhasil diubah!", Toast.LENGTH_SHORT).show()
            }
    }
}
