package com.example.post_pmob8okta

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.example.post_pmob8okta.databinding.ItemTaskBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.firebase.database.DatabaseReference

class TaskAdapter(
    private val tasks: List<Task>,
    private val ref: DatabaseReference,
    private val context: Context
) : RecyclerView.Adapter<TaskAdapter.TaskVH>() {

    inner class TaskVH(val b: ItemTaskBinding): RecyclerView.ViewHolder(b.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskVH {
        val bind = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskVH(bind)
    }

    override fun getItemCount() = tasks.size

    override fun onBindViewHolder(holder: TaskVH, position: Int) {
        val t = tasks[position]
        val b = holder.b

        b.tvTitle.text = t.title
        b.tvDesc.text = t.desc
        b.tvDeadline.text = "Deadline: ${t.deadline}"
        b.cbDone.isChecked = t.done

        b.cbDone.setOnCheckedChangeListener { _, checked ->
            ref.child(t.id!!).child("done").setValue(checked)
        }

        b.btnEdit.setOnClickListener {
            AddTaskDialog(context, ref, t).show()
        }

        b.btnDelete.setOnClickListener {
            MaterialAlertDialogBuilder(context)
                .setTitle("Hapus Tugas?")
                .setMessage("Yakin ingin menghapus tugas ini?")
                .setPositiveButton("Hapus") {_, _ ->
                    ref.child(t.id!!).removeValue()
                    Toast.makeText(context, "Tugas dihapus!", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Batal", null)
                .show()
        }
    }
}
