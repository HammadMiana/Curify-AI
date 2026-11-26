package com.hammad.MedicalStoreModule

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.activity.viewModels
import com.bumptech.glide.Glide
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.gson.Gson
import com.hammad.MedicalStoreModule.UpdateMedicine.Companion.medid
import com.hammad.curify.databinding.ActivityMedicineDetailBinding
import com.hammad.domain.entities.Drugs
import com.hammad.domain.entities.MyCartData
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MedicineDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMedicineDetailBinding
    private lateinit var medicine: Drugs
    private val viewModel: MyCartViewModel by viewModels()

    private var count = 1
    private var unitPrice = 0
    private var totalPrice = 0

    private val cartRef = FirebaseFirestore.getInstance().collection("mycart")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        binding = ActivityMedicineDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)


        medicine = Gson().fromJson(intent.getStringExtra("data"), Drugs::class.java)
        medid = medicine.id

        unitPrice = medicine.price.toIntOrNull() ?: 0
        totalPrice = unitPrice


        binding.medname.text = medicine.title
        binding.meddesc.text = medicine.description
        binding.medweight.text = medicine.weight
        binding.medprice.text = "PKR $totalPrice"

        Glide.with(this).load(medicine.image).into(binding.medicon)


        binding.plus.setOnClickListener {
            val maxQty = medicine.quantity.toIntOrNull() ?: 1
            if (count < maxQty) {
                count++
                totalPrice = unitPrice * count
                binding.inputquantity.text = count.toString()
                binding.medprice.text = "PKR $totalPrice"
            }
        }

        binding.minus.setOnClickListener {
            if (count > 1) {
                count--
                totalPrice = unitPrice * count
                binding.inputquantity.text = count.toString()
                binding.medprice.text = "PKR $totalPrice"
            }
        }

        binding.signbtn.setOnClickListener { addToCart() }
    }

    private fun addToCart() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: ""

        if (userId.isEmpty()) {
            Toast.makeText(this, "Login required", Toast.LENGTH_SHORT).show()
            return
        }


        cartRef.document(userId)
            .collection("items")
            .whereEqualTo("title", medicine.title)
            .get()
            .addOnSuccessListener { query ->

                if (!query.isEmpty) {
                    // 🔥 Update existing item instead of adding new one
                    val existing = query.documents[0]
                    val existingQty = existing.getString("quantity")?.toIntOrNull() ?: 1

                    val updatedQty = existingQty + count
                    val updatedTotal = updatedQty * unitPrice

                    existing.reference.update(
                        "quantity", updatedQty.toString(),
                        "price", "PKR $updatedTotal"
                    )

                    Toast.makeText(this, "Cart updated", Toast.LENGTH_SHORT).show()
                    return@addOnSuccessListener
                }


                val cartItem = MyCartData().apply {
                    title = medicine.title
                    price = unitPrice.toString()   // ALWAYS store **unit price**
                    quantity = count.toString()
                    weight = medicine.weight
                    image = medicine.image
                }

                viewModel.savemycart(userId, cartItem)
                Toast.makeText(this, "Added to cart", Toast.LENGTH_SHORT).show()
            }
    }
}
