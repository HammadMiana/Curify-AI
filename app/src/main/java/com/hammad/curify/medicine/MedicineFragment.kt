package com.hammad.curify.medicine

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.Fragment
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.GridLayoutManager
import com.bumptech.glide.Glide
import com.google.gson.Gson
import com.hammad.adapters.GenericListAdapter
import com.hammad.curify.R
import com.hammad.curify.databinding.FragmentMedicineBinding
import com.hammad.curify.databinding.ItemMedicineBinding
import com.hammad.curify.medicine.prescription.UploadPrescriptionActivity
import com.hammad.domain.entities.Drugs
import kotlinx.coroutines.launch

class MedicineFragment : Fragment() {

    private lateinit var binding: FragmentMedicineBinding
    private lateinit var adapter: GenericListAdapter<Drugs, ItemMedicineBinding>
    private val allMedicines = ArrayList<Drugs>()
    private lateinit var vm: MedicineFragmentViewModel

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentMedicineBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // ✅ ACTIVITY-SCOPED VIEWMODEL (STATE SAFE)
        vm = ViewModelProvider(requireActivity())[MedicineFragmentViewModel::class.java]

        binding.loginbtn.setOnClickListener {
            startActivity(Intent(requireContext(), UploadPrescriptionActivity::class.java))
        }

        // Adapter
        adapter = GenericListAdapter(
            inflate = { parent ->
                ItemMedicineBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            },
            bind = { b, medicine ->
                b.title.text = medicine.title
                b.weight.text = medicine.weight
                b.status.text = medicine.status
                b.price.text = medicine.price.toString()

                Glide.with(b.root.context)
                    .load(medicine.image)
                    .placeholder(R.drawable.logo_curify)
                    .error(R.drawable.logo_curify)
                    .into(b.productImage)

                b.root.setOnClickListener {
                    val intent = Intent(
                        b.root.context,
                        com.hammad.MedicalStoreModule.MedicineDetailActivity::class.java
                    )
                    intent.putExtra("data", Gson().toJson(medicine))
                    b.root.context.startActivity(intent)
                }
            },
            diff = GenericListAdapter.simpleDiff(
                areItemsTheSame = { old, new -> old.id == new.id },
                areContentsTheSame = { old, new -> old == new }
            )
        )

        binding.recyclerview.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.recyclerview.adapter = adapter

        // ✅ LIFECYCLE SAFE COLLECT (NO EMPTY STATE)
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                vm.data.collect { list ->
                    if (!list.isNullOrEmpty()) {
                        allMedicines.clear()
                        allMedicines.addAll(list)
                        adapter.submitList(allMedicines.toList())
                    }
                }
            }
        }

        // Search
        binding.searchBox.addTextChangedListener { text ->
            val query = text?.toString()?.trim()?.lowercase().orEmpty()
            if (query.isEmpty()) {
                adapter.submitList(allMedicines.toList())
            } else {
                val filtered = allMedicines.filter {
                    it.title.lowercase().contains(query)
                }
                adapter.submitList(filtered)
            }
        }
    }

    // ✅ IMPORTANT: RE-ATTACH LIST WHEN COMING BACK
    override fun onResume() {
        super.onResume()
        if (allMedicines.isNotEmpty()) {
            adapter.submitList(allMedicines.toList())
        }
    }
}
