package com.hammad.curify.doctor

import DoctorsViewModel
import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.hammad.UserModule.DoctorDetailActivity
import com.hammad.adapters.GenericListAdapter
import com.hammad.curify.databinding.FragmentDoctorsBinding
import com.hammad.curify.databinding.ItemDoctorBinding
import com.hammad.domain.entities.Doctor
import kotlinx.coroutines.launch
import java.time.LocalTime
import java.time.format.DateTimeFormatter

class DoctorsFragment : Fragment() {

    lateinit var binding: FragmentDoctorsBinding
    private lateinit var adapter: GenericListAdapter<Doctor, ItemDoctorBinding>
    private val all = ArrayList<Doctor>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentDoctorsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        adapter = GenericListAdapter(
            inflate = { parent ->
                ItemDoctorBinding.inflate(LayoutInflater.from(parent.context), parent, false)
            },
            bind = { b, d ->


                b.root.setOnClickListener {
                    val ctx = b.root.context
                    val intent = Intent(ctx, DoctorDetailActivity::class.java)

                    intent.putExtra("name", d.name)
                    intent.putExtra("age", d.age)
                    intent.putExtra("gender", d.gender)
                    intent.putExtra("qualification", d.qualification)
                    intent.putExtra("specialization", d.specialization)
                    intent.putExtra("hospital", d.hospital)
                    intent.putExtra("fee", d.fee)
                    intent.putExtra("startTime", d.startTime)
                    intent.putExtra("endTime", d.endTime)
                    intent.putExtra("email", d.email)
                    intent.putExtra("photo", d.photo)

                    ctx.startActivity(intent)
                }


                b.name.text = d.name
                b.specialty.text = d.specialization
                b.hospital.text = d.hospital
                b.fee.text = d.fee

                Glide.with(b.root.context).load(d.photo).into(b.photo)


                val status = getStatusWithDot(d.startTime, d.endTime)
                b.status.text = status

                if (status.contains("Available")) {
                    b.status.setTextColor(Color.parseColor("#00C853"))   // Green
                } else {
                    b.status.setTextColor(Color.parseColor("#D50000"))   // Red
                }
            },
            diff = GenericListAdapter.simpleDiff(
                areItemsTheSame = { old, new -> old.id == new.id },
                areContentsTheSame = { old, new -> old == new }
            )
        )

        binding.list.layoutManager = LinearLayoutManager(requireContext())
        binding.list.adapter = adapter

        val vm = DoctorsViewModel()

        viewLifecycleOwner.lifecycleScope.launch {
            vm.data.collect { list ->
                all.clear()
                all.addAll(list)
                adapter.submitList(list)

                binding.empty.visibility =
                    if (list.isEmpty()) View.VISIBLE else View.GONE
            }
        }


        binding.search.addTextChangedListener { text ->
            val q = text.toString().lowercase()

            adapter.submitList(
                if (q.isEmpty()) all
                else all.filter { d ->
                    d.name.lowercase().contains(q)
                            || d.specialization.lowercase().contains(q)
                            || d.hospital.lowercase().contains(q)
                }
            )
        }
    }

    private fun getStatusWithDot(start: String, end: String): String {
        return try {
            val formatter = DateTimeFormatter.ofPattern("H:mm")
            val now = LocalTime.now()

            val s = LocalTime.parse(start, formatter)
            val e = LocalTime.parse(end, formatter)

            if (now.isAfter(s) && now.isBefore(e)) "● Available"
            else "● Offline"

        } catch (e: Exception) {
            "● Offline"
        }
    }
}
