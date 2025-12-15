package com.example.shopapp.viewmodel

import android.util.Log
import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.example.shopapp.data.FirebaseService
import com.example.shopapp.model.Product
import com.google.firebase.firestore.ListenerRegistration
import java.util.UUID

class ProductViewModel : ViewModel() {

    val products = mutableStateListOf<Product>()
    private var listener: ListenerRegistration? = null

    init {
        observeProducts()
    }

    // 1. Xem danh sách
    private fun observeProducts() {
        listener = FirebaseService.db.collection("products")
            .addSnapshotListener { snapshot, error ->
                if (error != null || snapshot == null) return@addSnapshotListener
                products.clear()
                products.addAll(snapshot.toObjects(Product::class.java))
            }
    }

    // 2. Xóa sản phẩm
    fun deleteProduct(productId: String) {
        FirebaseService.db.collection("products").document(productId)
            .delete()
            .addOnFailureListener { Log.e("PRODUCT", "Xóa lỗi: ${it.message}") }
    }

    // 3. Thêm hoặc Sửa sản phẩm
    fun saveProduct(
        id: String? = null,
        name: String,
        price: Int,
        imageUrl: String,
        description: String,
        onSuccess: () -> Unit
    ) {
        val productId = id ?: UUID.randomUUID().toString() // Có ID thì dùng, ko có thì tạo mới

        val product = Product(
            id = productId,
            name = name,
            price = price,
            imageUrl = imageUrl,
            description = description
        )

        FirebaseService.db.collection("products").document(productId)
            .set(product)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { Log.e("PRODUCT", "Lưu lỗi: ${it.message}") }
    }

    override fun onCleared() {
        super.onCleared()
        listener?.remove()
    }
}