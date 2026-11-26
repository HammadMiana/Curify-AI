package com.hammad.AdminModule

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.firestore.FirebaseFirestore
import com.hammad.curify.admin.AdminOrderDetailsActivity
import com.hammad.curify.admin.AdminOrdersAdapter
import com.hammad.curify.admin.OrderModel
import com.hammad.curify.databinding.ActivityAcceptedOrdersBinding

class AcceptedOrdersActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAcceptedOrdersBinding
    private val list = ArrayList<OrderModel>()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAcceptedOrdersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.recyclerAccepted.layoutManager = LinearLayoutManager(this)

        loadAccepted()
    }

    private fun loadAccepted() {
        db.collection("Orders")
            .whereEqualTo("status", "Accepted")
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

                        // ✅ ONLY OPEN DETAILS
                        val i = Intent(this, AdminOrderDetailsActivity::class.java)
                        i.putExtra("orderId", order.orderId)
                        startActivity(i)
                    }
                )

                binding.recyclerAccepted.adapter = adapter
            }
    }
}
