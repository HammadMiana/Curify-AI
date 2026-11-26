package com.hammad.curify.admin

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.firestore.FirebaseFirestore
import com.hammad.curify.databinding.ItemAdminOrderBinding

class AdminOrdersAdapter(
    private val list: ArrayList<OrderModel>,
    private val onOpenDetails: (OrderModel) -> Unit
) : RecyclerView.Adapter<AdminOrdersAdapter.ViewHolder>() {

    private val db = FirebaseFirestore.getInstance()

    inner class ViewHolder(val binding: ItemAdminOrderBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val b = ItemAdminOrderBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ViewHolder(b)
    }

    override fun getItemCount(): Int = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val order = list[position]

        holder.binding.orderId.text = "Order ID: ${order.orderId}"
        holder.binding.username.text = "Customer: ${order.userName}"
        holder.binding.amount.text = "PKR ${order.totalAmount}"
        holder.binding.status.text = order.status

        holder.itemView.setOnClickListener {
            onOpenDetails(order)
        }


        holder.binding.acceptBtn.visibility = View.GONE
        holder.binding.processingBtn.visibility = View.GONE
        holder.binding.dispatchBtn.visibility = View.GONE
        holder.binding.deliveredBtn.visibility = View.GONE
        holder.binding.completedBtn.visibility = View.GONE

        when (order.status.lowercase()) {


            "pending" -> {
                holder.binding.acceptBtn.visibility = View.VISIBLE
                holder.binding.acceptBtn.setOnClickListener {
                    updateStatus(order, "Accepted", position)
                }
            }


            "accepted" -> {
                holder.binding.dispatchBtn.visibility = View.VISIBLE
                holder.binding.dispatchBtn.setOnClickListener {
                    updateStatus(order, "Dispatched", position)
                }
            }


            "dispatched" -> {
                holder.binding.deliveredBtn.visibility = View.VISIBLE
                holder.binding.deliveredBtn.setOnClickListener {
                    updateStatus(order, "Delivered", position)
                }
            }

            // ✅ 4. Delivered → Completed
            "delivered" -> {
                holder.binding.completedBtn.visibility = View.VISIBLE
                holder.binding.completedBtn.setOnClickListener {
                    updateStatus(order, "Completed", position)
                }
            }
        }
    }


    private fun updateStatus(order: OrderModel, newStatus: String, position: Int) {
        db.collection("Orders")
            .document(order.orderId)
            .update("status", newStatus)
            .addOnSuccessListener {


                list.removeAt(position)
                notifyItemRemoved(position)
                notifyItemRangeChanged(position, list.size)

                Toast.makeText(
                    FirebaseFirestore.getInstance().app.applicationContext,
                    "Order moved to $newStatus",
                    Toast.LENGTH_SHORT
                ).show()
            }
    }
}
