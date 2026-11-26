package com.hammad.AdminModule

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import com.hammad.curify.admin.AdminOrderDetailsActivity
import com.hammad.curify.admin.AdminOrdersAdapter
import com.hammad.curify.admin.OrderModel
import com.hammad.curify.databinding.ActivityAdminOrdersBinding

class AdminOrdersActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAdminOrdersBinding
    private val db = FirebaseFirestore.getInstance()

    private val orders = ArrayList<OrderModel>()
    private lateinit var adapter: AdminOrdersAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAdminOrdersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ✅ ✅ ✅ CORRECT ADAPTER CALL (MATCHES YOUR ADAPTER 100%)
        adapter = AdminOrdersAdapter(orders) { order ->

            // ✅ Open Order Details Only
            val intent = Intent(this, AdminOrderDetailsActivity::class.java)
            intent.putExtra("orderId", order.orderId)
            startActivity(intent)
        }

        binding.ordersRecycler.layoutManager = LinearLayoutManager(this)
        binding.ordersRecycler.adapter = adapter

        loadOrders()
    }

    private fun loadOrders() {
        db.collection("Orders")
            .get()
            .addOnSuccessListener { result ->

                orders.clear()

                for (doc in result) {
                    val order = doc.toObject(OrderModel::class.java)
                    order.orderId = doc.id   // ✅ VERY IMPORTANT
                    orders.add(order)
                }

                binding.noOrdersTxt.visibility =
                    if (orders.isEmpty()) View.VISIBLE else View.GONE

                adapter.notifyDataSetChanged()
            }
    }
}
