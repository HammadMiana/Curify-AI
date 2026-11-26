package com.hammad.UserModule

import UserOrderModel
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.hammad.curify.databinding.ActivityMyOrdersBinding

class MyOrdersActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMyOrdersBinding
    private val db = FirebaseFirestore.getInstance()
    private val orderList = ArrayList<UserOrderModel>()
    private lateinit var adapter: UserOrdersAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyOrdersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recyclerOrders.layoutManager = LinearLayoutManager(this)
        adapter = UserOrdersAdapter(orderList)
        binding.recyclerOrders.adapter = adapter

        loadOrders()
    }

    private fun loadOrders() {

        val uid = FirebaseAuth.getInstance().currentUser?.uid

        if (uid == null) {
            Toast.makeText(this, "User not logged in", Toast.LENGTH_SHORT).show()
            return
        }

        db.collection("Orders")
            .whereEqualTo("userId", uid)
            .addSnapshotListener { value, error ->

                if (error != null) {
                    Toast.makeText(this, error.message, Toast.LENGTH_SHORT).show()
                    return@addSnapshotListener
                }

                orderList.clear()

                for (doc in value!!.documents) {
                    val order = doc.toObject(UserOrderModel::class.java)
                    if (order != null) {
                        orderList.add(order)
                    }
                }

                adapter.notifyDataSetChanged()
            }
    }
}
