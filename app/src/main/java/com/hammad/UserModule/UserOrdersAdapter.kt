package com.hammad.UserModule

import UserOrderModel
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.hammad.curify.databinding.ItemUserOrderBinding

class UserOrdersAdapter(private val list: ArrayList<UserOrderModel>) :
    RecyclerView.Adapter<UserOrdersAdapter.OrderViewHolder>() {

    inner class OrderViewHolder(val binding: ItemUserOrderBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): OrderViewHolder {
        return OrderViewHolder(
            ItemUserOrderBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )
        )
    }

    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(holder: OrderViewHolder, position: Int) {

        val item = list[position]

        holder.binding.orderId.text = "Order ID: ${item.orderId}"
        holder.binding.orderAmount.text = "Total: PKR ${item.totalAmount}"

        when (item.status.lowercase()) {

            "pending" -> {
                holder.binding.orderStatus.setTextColor(Color.parseColor("#FF9800"))
                holder.binding.orderStatus.text = "Pending"
            }

            "accepted" -> {
                holder.binding.orderStatus.setTextColor(Color.parseColor("#009688"))
                holder.binding.orderStatus.text = "Accepted"
            }

            "processing" -> {
                holder.binding.orderStatus.setTextColor(Color.parseColor("#2196F3"))
                holder.binding.orderStatus.text = "Processing"
            }

            "dispatched" -> {
                holder.binding.orderStatus.setTextColor(Color.parseColor("#673AB7"))
                holder.binding.orderStatus.text = "Dispatched"
            }

            "delivered" -> {
                holder.binding.orderStatus.setTextColor(Color.parseColor("#4CAF50"))
                holder.binding.orderStatus.text = "Delivered"
            }

            "completed" -> {
                holder.binding.orderStatus.setTextColor(Color.parseColor("#2E7D32"))
                holder.binding.orderStatus.text = "Completed"
            }

            "rejected" -> {
                holder.binding.orderStatus.setTextColor(Color.parseColor("#F44336"))
                holder.binding.orderStatus.text = "Rejected"
            }

            else -> {
                holder.binding.orderStatus.setTextColor(Color.GRAY)
                holder.binding.orderStatus.text = "Unknown"
            }
        }
    }
}
