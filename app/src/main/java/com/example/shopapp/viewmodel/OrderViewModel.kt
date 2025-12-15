package com.example.shopapp.viewmodel

import android.util.Log
import androidx.compose.runtime.getValue          // Import mới
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf    // Import mới
import androidx.compose.runtime.setValue          // Import mới
import androidx.lifecycle.ViewModel
import com.example.shopapp.data.FirebaseService
import com.example.shopapp.model.CartItem
import com.example.shopapp.model.Order
import java.util.UUID

class OrderViewModel : ViewModel() {

    val orders = mutableStateListOf<Order>()

    // 🔥 Biến lưu đơn hàng đang xem chi tiết
    var selectedOrder by mutableStateOf<Order?>(null)

    // 🔥 Hàm lấy chi tiết 1 đơn hàng theo ID
    fun getOrderById(orderId: String) {
        selectedOrder = null // Reset trước khi load
        FirebaseService.db.collection("orders")
            .document(orderId)
            .get()
            .addOnSuccessListener { document ->
                selectedOrder = document.toObject(Order::class.java)
            }
            .addOnFailureListener {
                Log.e("ORDER", "Lỗi lấy chi tiết đơn: ${it.message}")
            }
    }

    // ... (Các hàm loadOrders, placeOrder cũ GIỮ NGUYÊN không đổi) ...
    fun loadOrders() {
        val userId = FirebaseService.auth.currentUser?.uid ?: return
        FirebaseService.db.collection("orders")
            .whereEqualTo("userId", userId)
            .get()
            .addOnSuccessListener { result ->
                orders.clear()
                val list = result.toObjects(Order::class.java)
                orders.addAll(list.sortedByDescending { it.createdAt })
            }
    }

    fun loadAllOrdersForAdmin() {
        FirebaseService.db.collection("orders")
            .get()
            .addOnSuccessListener { result ->
                orders.clear()
                val list = result.toObjects(Order::class.java)
                orders.addAll(list.sortedByDescending { it.createdAt })
            }
    }

    fun updateOrderStatus(orderId: String, newStatus: String) {
        FirebaseService.db.collection("orders")
            .document(orderId)
            .update("status", newStatus)
            .addOnSuccessListener {
                val index = orders.indexOfFirst { it.id == orderId }
                if (index != -1) {
                    orders[index] = orders[index].copy(status = newStatus)
                }
                // Cập nhật cả đơn đang xem nếu trùng
                if (selectedOrder?.id == orderId) {
                    selectedOrder = selectedOrder?.copy(status = newStatus)
                }
            }
    }

    fun placeOrder(
        cartItems: List<CartItem>,
        totalPrice: Int,
        fullName: String,
        phoneNumber: String,
        address: String,
        onSuccess: () -> Unit,
        onFailure: (String) -> Unit
    ) {
        val user = FirebaseService.auth.currentUser
        if (user == null) { onFailure("Bạn chưa đăng nhập!"); return }
        if (cartItems.isEmpty()) { onFailure("Giỏ hàng trống."); return }

        val order = Order(
            id = UUID.randomUUID().toString(),
            userId = user.uid,
            items = cartItems,
            totalPrice = totalPrice,
            status = "pending",
            createdAt = System.currentTimeMillis(),
            fullName = fullName,
            phoneNumber = phoneNumber,
            address = address
        )

        FirebaseService.db.collection("orders")
            .document(order.id)
            .set(order)
            .addOnSuccessListener {
                onSuccess()
                loadOrders()
            }
            .addOnFailureListener { e -> onFailure(e.message ?: "Lỗi hệ thống") }
    }
}