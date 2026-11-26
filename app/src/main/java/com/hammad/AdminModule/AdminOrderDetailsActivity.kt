package com.hammad.curify.admin

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import com.hammad.AdminModule.AdminOrderItemsAdapter
import com.hammad.curify.databinding.ActivityAdminOrderDetailsBinding

class AdminOrderDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminOrderDetailsBinding
    private val items = ArrayList<OrderItemModel>()
    private lateinit var adapter: AdminOrderItemsAdapter
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAdminOrderDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val orderId = intent.getStringExtra("orderId") ?: return

        adapter = AdminOrderItemsAdapter(items)
        binding.recyclerItems.layoutManager = LinearLayoutManager(this)
        binding.recyclerItems.adapter = adapter

        loadItems(orderId)

        binding.updateStatusBtn.setOnClickListener {
            updateStatus(orderId)
        }
    }

    private fun loadItems(orderId: String) {
        db.collection("Orders").document(orderId)
            .collection("Items")
            .get()
            .addOnSuccessListener { snap ->
                items.clear()
                for (d in snap) {
                    items.add(d.toObject(OrderItemModel::class.java))
                }
                adapter.notifyDataSetChanged()
            }
    }

    private fun updateStatus(orderId: String) {
        db.collection("Orders").document(orderId)
            .update("status", "Accepted")
            .addOnSuccessListener {
                Toast.makeText(this, "Status Updated!", Toast.LENGTH_SHORT).show()
            }
    }
}
