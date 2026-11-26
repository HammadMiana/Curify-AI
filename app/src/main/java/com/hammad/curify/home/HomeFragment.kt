package com.hammad.curify.home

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
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.hammad.MedicalStoreModule.MedicineDetailActivity
import com.hammad.adapters.GenericListAdapter
import com.hammad.curify.MainActivity
import com.hammad.curify.R
import com.hammad.curify.databinding.FragmentHomeBinding
import com.hammad.curify.databinding.ItemMedicineBinding
import com.hammad.curify.medicine.MedicineFragmentViewModel
import com.hammad.domain.entities.Drugs
import kotlinx.coroutines.launch

class HomeFragment : Fragment() {

    private lateinit var binding: FragmentHomeBinding
    private lateinit var adapter: GenericListAdapter<Drugs, ItemMedicineBinding>
    private val allMedicines = ArrayList<Drugs>()
    private lateinit var vm: MedicineFragmentViewModel

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Greeting
        binding.greetingText.text = "Hi, ${MainActivity.names.ifBlank { "User" }}"

        // Search focus
        binding.searchInput.setOnClickListener {
            binding.searchInput.isFocusableInTouchMode = true
            binding.searchInput.isCursorVisible = true
            binding.searchInput.requestFocus()
        }

        // ✅ SEE ALL → SELECT MEDICINE TAB (3rd TAB)
        binding.seeAll.setOnClickListener {
            requireActivity()
                .findViewById<BottomNavigationView>(R.id.bottomNavigation)
                .selectedItemId = R.id.item_medicine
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
                    val intent = android.content.Intent(
                        b.root.context,
                        MedicineDetailActivity::class.java
                    )
                    intent.putExtra("data", Gson().toJson(medicine))
                    b.root.context.startActivity(intent)
                }
            },
            diff = GenericListAdapter.simpleDiff(
                areItemsTheSame = { o, n -> o.id == n.id },
                areContentsTheSame = { o, n -> o == n }
            )
        )

        binding.recyclerPopular.layoutManager = GridLayoutManager(requireContext(), 2)
        binding.recyclerPopular.adapter = adapter
        binding.recyclerPopular.isNestedScrollingEnabled = false

        // ✅ ACTIVITY-SCOPED VIEWMODEL (DATA ZINDA RAHEGA)
        vm = ViewModelProvider(requireActivity())[MedicineFragmentViewModel::class.java]

        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(androidx.lifecycle.Lifecycle.State.STARTED) {
                vm.data.collect { list ->
                    if (list != null) {
                        allMedicines.clear()
                        allMedicines.addAll(list)
                        adapter.submitList(allMedicines.take(10))
                        binding.empty.visibility =
                            if (list.isEmpty()) View.VISIBLE else View.GONE
                    }
                }
            }
        }

        // Search filter
        binding.searchInput.addTextChangedListener { text ->
            val query = text?.toString()?.trim()?.lowercase().orEmpty()
            if (query.isEmpty()) {
                adapter.submitList(allMedicines.take(10))
            } else {
                val filtered = allMedicines.filter {
                    it.title.lowercase().contains(query)
                }
                adapter.submitList(filtered)
            }
        }
    }
}
