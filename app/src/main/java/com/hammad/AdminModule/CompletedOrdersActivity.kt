package com.hammad.AdminModule

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import com.hammad.curify.admin.AdminOrderDetailsActivity
import com.hammad.curify.admin.AdminOrdersAdapter
import com.hammad.curify.admin.OrderModel
import com.hammad.curify.databinding.ActivityCompletedOrdersBinding

class CompletedOrdersActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCompletedOrdersBinding
    private val list = ArrayList<OrderModel>()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityCompletedOrdersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recyclerCompleted.layoutManager = LinearLayoutManager(this)

        loadCompleted()
    }

    private fun loadCompleted() {
        db.collection("Orders")
            .whereEqualTo("status", "Completed")
            .get()
            .addOnSuccessListener { snap ->

                list.clear()

                for (d in snap) {
                    val model = d.toObject(OrderModel::class.java)
                    model.orderId = d.id   // ✅ SAFE ID
                    list.add(model)
                }

                val adapter = AdminOrdersAdapter(
                    list,
                    onOpenDetails = { order ->

                        // ✅ Sirf Order Details Open hongi
                        val i = Intent(this, AdminOrderDetailsActivity::class.java)
                        i.putExtra("orderId", order.orderId)
                        startActivity(i)
                    }
                )

                binding.recyclerCompleted.adapter = adapter
            }
    }
}
