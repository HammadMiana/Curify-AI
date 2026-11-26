import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.hammad.UserModule.UserAppointmentModel
import com.hammad.curify.databinding.ItemUserAppointmentBinding

class UserAppointmentsAdapter(
    private val list: List<UserAppointmentModel>,
    private val onLongPress: (UserAppointmentModel) -> Unit,
    private val onChatClick: (UserAppointmentModel) -> Unit   // ✅ ADDED
) : RecyclerView.Adapter<UserAppointmentsAdapter.ViewHolder>() {

    class ViewHolder(val binding: ItemUserAppointmentBinding)
        : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val b = ItemUserAppointmentBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(b)
    }

    override fun getItemCount() = list.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val a = list[position]

        holder.binding.doctorName.text = a.doctorName
        holder.binding.date.text = a.date
        holder.binding.time.text = a.time
        holder.binding.note.text = a.note
        holder.binding.status.text = a.status

        // ✅ LONG PRESS
        holder.binding.root.setOnLongClickListener {
            onLongPress(a)
            true
        }

        // ✅ CHAT BUTTON
        holder.binding.btnChat.setOnClickListener {
            onChatClick(a)
        }
    }
}
