package com.hammad.curify.profile

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.hammad.AuthenticationModule.LoginActivity
import com.hammad.AdminModule.AuthViewModel
import com.hammad.UserModule.MyOrdersActivity
import com.hammad.UserModule.UserAppointmentsActivity
import com.hammad.curify.MainActivity
import com.hammad.curify.MyCart
import com.hammad.curify.R
import com.hammad.curify.databinding.FragmentProfileBinding
import com.hammad.curify.payment.PaymentDetailActivity
import com.hammad.curify.payment.PaymentMethods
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
