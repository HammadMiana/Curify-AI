package com.hammad.AdminModule

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.hammad.curify.R
import com.hammad.curify.admin.OrderItemModel
import com.hammad.curify.databinding.ItemAdminOrderItemBinding

class AdminOrderItemsAdapter(
    private val items: List<OrderItemModel>
) : RecyclerView.Adapter<AdminOrderItemsAdapter.ViewHolder>() {

    inner class ViewHolder(val binding: ItemAdminOrderItemBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemAdminOrderItemBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]

        holder.binding.itemName.text = item.title
        holder.binding.itemQty.text = "Qty: ${item.quantity}"
        holder.binding.itemPrice.text = "PKR ${item.price}"

        Glide.with(holder.itemView.context)
            .load(item.image)
            .placeholder(R.drawable.logo_curify)
            .into(holder.binding.itemImage)
    }
}
