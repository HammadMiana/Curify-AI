package com.hammad.curify

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.hammad.MedicalStoreModule.MyCartViewModel
import com.hammad.adapters.CartAdapter
import com.hammad.curify.databinding.ActivityMyCartBinding
import com.hammad.curify.payment.PaymentMethods
import com.hammad.domain.entities.MyCartData
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MyCart : AppCompatActivity() {

    private lateinit var binding: ActivityMyCartBinding
    private lateinit var adapter: CartAdapter
    private val items = ArrayList<MyCartData>()

    private val viewModel: MyCartViewModel by viewModels()

    // ✅ FORCE DEFAULT — NEVER EMPTY
    private var currentUserName: String = "Unknown"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMyCartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        loadUserName()   // ✅ MUST LOAD BEFORE CHECKOUT

        binding.img.setImageResource(PaymentMethods.selectedImageResId)

        if (!PaymentMethods.jazzcash && !PaymentMethods.easypaisa) {
            binding.img.visibility = View.GONE
            binding.changepaymentmethodtxt.visibility = View.GONE
            binding.addpaymentmtd.visibility = View.VISIBLE
        } else {
            binding.img.visibility = View.VISIBLE
            binding.changepaymentmethodtxt.visibility = View.VISIBLE
            binding.addpaymentmtd.visibility = View.GONE
        }

        adapter = CartAdapter(items)
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter

        binding.addpaymentmtd.setOnClickListener {
            startActivity(Intent(this, PaymentMethods::class.java))
        }
        binding.changepaymentmethodtxt.setOnClickListener {
            startActivity(Intent(this, PaymentMethods::class.java))
        }

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: ""

        lifecycleScope.launch {
            viewModel.failuremessge.collect {
                it?.let { msg ->
                    Toast.makeText(this@MyCart, msg, Toast.LENGTH_SHORT).show()
                }
            }
        }

        viewModel.readmycart(uid)

        lifecycleScope.launch {
            viewModel.data.collect { list ->
                list?.let {
                    items.clear()
                    items.addAll(it)
                    adapter.notifyDataSetChanged()
                    updateTotalPrice()
                }
            }
        }

        binding.checkoutbtn.setOnClickListener {
            performCheckout()
        }
    }

    // ✅ ✅ ✅ FINAL REAL NAME LOAD
    private fun loadUserName() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val db = FirebaseFirestore.getInstance()

        db.collection("users").document(uid)
            .get()
            .addOnSuccessListener { snap ->
                if (snap.exists()) {
                    currentUserName = snap.getString("name") ?: "Unknown"
                }
            }
            .addOnFailureListener {
                currentUserName = "Unknown"
            }
    }

    private fun performCheckout() {

        // ✅ NEVER BLOCK CHECKOUT
        if (currentUserName.isEmpty()) {
            currentUserName = "Unknown"
        }

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val db = FirebaseFirestore.getInstance()

        val orderId = db.collection("Orders").document().id

        val totalAmount = binding.totaltxt2.text
            .toString()
            .replace("PKR", "")
            .trim()

        val orderData = hashMapOf(
            "orderId" to orderId,
            "userId" to uid,
            "userName" to currentUserName,   // ✅ REAL NAME SAVE
            "totalAmount" to totalAmount,
            "status" to "Pending",
            "paymentMethod" to PaymentMethods.selectedMethod,
            "timestamp" to System.currentTimeMillis()
        )

        // ✅ ADMIN SIDE
        db.collection("Orders").document(orderId)
            .set(orderData)
            .addOnSuccessListener {

                val adminItemsRef = db.collection("Orders")
                    .document(orderId)
                    .collection("Items")

                for (item in items) {
                    adminItemsRef.document(item.id).set(item)
                }

                // ✅ USER SIDE
                val userOrderRef = db.collection("MyOrders")
                    .document(uid)
                    .collection("orders")
                    .document(orderId)

                userOrderRef.set(orderData)
                    .addOnSuccessListener {

                        val userItemsRef = userOrderRef.collection("Items")
                        for (item in items) {
                            userItemsRef.document(item.id).set(item)
                        }

                        Toast.makeText(this, "Order Placed Successfully", Toast.LENGTH_SHORT).show()
                        startActivity(Intent(this, PaymentMethods::class.java))
                        finish()
                    }
            }
    }

    fun refreshCart() {
        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        viewModel.readmycart(uid)
    }

    private fun updateTotalPrice() {
        var total = 0

        for (item in items) {
            val unitPrice = item.price.replace("PKR", "").trim().toIntOrNull() ?: 0
            val qty = item.quantity.toIntOrNull() ?: 1
            total += (unitPrice * qty)
        }

        binding.totaltxt1.text = "PKR $total"
        binding.totaltxt2.text = "PKR $total"
    }
}

