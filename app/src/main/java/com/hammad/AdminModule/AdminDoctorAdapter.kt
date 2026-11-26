package com.hammad.AdminModule

import android.app.AlertDialog
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.hammad.curify.databinding.ItemDoctorAdminBinding
import com.hammad.domain.entities.Doctor

class AdminDoctorAdapter(
    private val list: List<Doctor>,
    private val onDelete: (String) -> Unit,
    private val onUpdate: (Doctor) -> Unit
) : RecyclerView.Adapter<AdminDoctorAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemDoctorAdminBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val b = ItemDoctorAdminBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(b)
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val d = list[position]

        holder.binding.name.text = d.name
        holder.binding.special.text = d.specialization

        Glide.with(holder.itemView.context)
            .load(d.photo)
            .into(holder.binding.photo)

        holder.itemView.setOnClickListener {
            onUpdate(d)
        }

        holder.itemView.setOnLongClickListener {
            AlertDialog.Builder(holder.itemView.context)
                .setTitle("Delete Doctor?")
                .setMessage("Are you sure you want to delete ${d.name}?")
                .setPositiveButton("Delete") { _, _ ->
                    onDelete(d.id)
                }
                .setNegativeButton("Cancel", null)
                .show()
            true
        }
    }
}
