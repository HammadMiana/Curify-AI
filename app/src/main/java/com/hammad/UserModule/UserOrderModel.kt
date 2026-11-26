import com.hammad.domain.entities.CartItem

data class UserOrderModel(
    var orderId: String = "",
    var userEmail: String = "",
    var items: List<CartItem> = emptyList(),
    var totalAmount: String = "0",

    var status: String = "Pending",
    var timestamp: Long = System.currentTimeMillis()
)
