package com.hammad.adapters

import android.app.AlertDialog
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.hammad.curify.MyCart
import com.hammad.curify.MyCartViewHolder
import com.hammad.curify.R
import com.hammad.curify.databinding.ItemAddedToCartBinding
import com.hammad.domain.entities.MyCartData

class CartAdapter(val items: MutableList<MyCartData>) :
    RecyclerView.Adapter<MyCartViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MyCartViewHolder {
        val binding = ItemAddedToCartBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return MyCartViewHolder(binding)
    }

    override fun getItemCount(): Int = items.size

    override fun onBindViewHolder(holder: MyCartViewHolder, position: Int) {

        val item = items[position]

        holder.binding.title.text = item.title
        holder.binding.weight.text = item.weight


        val unitPrice = item.price.replace("PKR", "").trim().toIntOrNull() ?: 0
        var qty = item.quantity.toIntOrNull() ?: 1
        var totalPrice = unitPrice * qty

        holder.binding.inputquantity.text = qty.toString()
        holder.binding.price.text = "PKR $totalPrice"


        Glide.with(holder.itemView.context)
            .load(item.image)
            .error(R.drawable.logo_curify)
            .placeholder(R.drawable.logo_curify)
            .into(holder.binding.productImage)

        // + BUTTON
        holder.binding.plus.setOnClickListener {
            qty++
            totalPrice = unitPrice * qty

            holder.binding.inputquantity.text = qty.toString()
            holder.binding.price.text = "PKR $totalPrice"

            updateQuantity(item.id, qty)
        }


        holder.binding.minus.setOnClickListener {
            if (qty > 1) {
                qty--
                totalPrice = unitPrice * qty

                holder.binding.inputquantity.text = qty.toString()
                holder.binding.price.text = "PKR $totalPrice"

                updateQuantity(item.id, qty)
            }
        }

        // DELETE
        holder.binding.productImage2.setOnClickListener {
            val context = holder.itemView.context

            AlertDialog.Builder(context)
                .setTitle("Remove Item")
                .setMessage("Do you want to remove this item?")
                .setNegativeButton("Delete") { d, _ ->
                    deleteItem(context as MyCart, item.id)
                    d.dismiss()
                }
                .setNeutralButton("Cancel") { d, _ -> d.dismiss() }
                .show()
        }
    }


    private fun updateQuantity(itemId: String, qty: Int) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .collection("cart")
            .document(itemId)
            .update("quantity", qty.toString())
    }

    private fun deleteItem(activity: MyCart, itemId: String) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return

        FirebaseFirestore.getInstance()
            .collection("users")
            .document(uid)
            .collection("cart")
            .document(itemId)
            .delete()

        activity.refreshCart()
    }
}
