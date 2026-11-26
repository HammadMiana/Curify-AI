package com.saim.curify.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.saim.AuthenticationModule.LoginActivity
import com.saim.AdminModule.AuthViewModel
import com.saim.UserModule.MyOrdersActivity
import com.saim.UserModule.UserAppointmentsActivity
import com.saim.curify.MainActivity
import com.saim.curify.MyCart
import com.saim.curify.R
import com.saim.curify.databinding.FragmentProfileBinding
import com.saim.curify.payment.PaymentDetailActivity
import com.saim.curify.payment.PaymentMethods
import kotlinx.coroutines.launch

class ProfileFragment : Fragment() {

    private lateinit var binding: FragmentProfileBinding
    private lateinit var viewModel: AuthViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel = AuthViewModel()

        // Set user name
        binding.name.text = MainActivity.names


        binding.rowMyCart.setOnClickListener {
            startActivity(Intent(requireContext(), MyCart::class.java))
        }
        binding.mycartbtn.setOnClickListener {
            startActivity(Intent(requireContext(), MyCart::class.java))
        }

        // Appointments
        binding.rowAppointments.setOnClickListener {
            startActivity(Intent(requireContext(), UserAppointmentsActivity::class.java))
        }
        binding.checkappointmentbtn.setOnClickListener {
            startActivity(Intent(requireContext(), UserAppointmentsActivity::class.java))
        }

        // Payment Methods
        binding.rowPaymentMethods.setOnClickListener {
            openPaymentMethods()
        }
        binding.paymentmethodbtn.setOnClickListener {
            openPaymentMethods()
        }

        // Prescriptions
        binding.rowPrescriptions.setOnClickListener {
            findNavController().navigate(R.id.item_prescriptions)
        }
        binding.prescriptionsBtn.setOnClickListener {
            findNavController().navigate(R.id.item_prescriptions)
        }

        // My Orders
        binding.rowMyOrders.setOnClickListener {
            startActivity(Intent(requireContext(), MyOrdersActivity::class.java))
        }
        binding.myordersBtn.setOnClickListener {
            startActivity(Intent(requireContext(), MyOrdersActivity::class.java))
        }

        // Logout
        binding.rowLogout.setOnClickListener {
            viewModel.logout(true)
        }
        binding.logoutbtn.setOnClickListener {
            viewModel.logout(true)
        }

        // Observe logout
        lifecycleScope.launch {
            viewModel.islogoutsuccess.collect {
                if (it == true) {
                    Toast.makeText(context, "Logged out", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(context, LoginActivity::class.java))
                    requireActivity().finish()
                }
            }
        }
    }

    private fun openPaymentMethods() {
        if (PaymentMethods.easypaisa || PaymentMethods.jazzcash) {
            startActivity(Intent(requireContext(), PaymentDetailActivity::class.java))
        } else {
            startActivity(Intent(requireContext(), PaymentMethods::class.java))
        }
    }
}
