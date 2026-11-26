package com.hammad.AdminModule

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.hammad.curify.databinding.ActivityAdminManageOrdersBinding

class AdminManageOrders : AppCompatActivity() {

    private lateinit var binding: ActivityAdminManageOrdersBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityAdminManageOrdersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ✅ 1. Pending Orders
        binding.pendingOrdersBtn.setOnClickListener {
            startActivity(
                Intent(this, PendingOrdersActivity::class.java)
            )
        }

        // ✅ 2. Accepted Orders
        binding.acceptedOrdersBtn.setOnClickListener {
            startActivity(
                Intent(this, AcceptedOrdersActivity::class.java)
            )
        }

        // ✅ 3. Dispatched Orders
        binding.dispatchedOrdersBtn.setOnClickListener {
            startActivity(
                Intent(this, DispatchedOrdersActivity::class.java)
            )
        }

        // ✅ 4. Delivered Orders
        binding.deliveredOrdersBtn.setOnClickListener {
            startActivity(
                Intent(this, DeliveredOrdersActivity::class.java)
            )
        }

        // ✅ 5. Completed Orders
        binding.completedOrdersBtn.setOnClickListener {
            startActivity(
                Intent(this, CompletedOrdersActivity::class.java)
            )
        }
    }
}
