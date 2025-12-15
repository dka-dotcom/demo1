// shopapp/viewmodel/CartViewModel.kt

package com.example.shopapp.viewmodel

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.example.shopapp.model.CartItem
import com.example.shopapp.model.Product

class CartViewModel : ViewModel() {

    // Dùng mutableStateListOf để Compose theo dõi thay đổi
    val cartItems = mutableStateListOf<CartItem>()

    fun addToCart(product: Product) {
        val index = cartItems.indexOfFirst { it.productId == product.id }

        if (index != -1) {
            // Đã có -> Tăng số lượng (Dùng copy để trigger UI update)
            val item = cartItems[index]
            cartItems[index] = item.copy(quantity = item.quantity + 1)
        } else {
            // Chưa có -> Thêm mới
            cartItems.add(
                CartItem(
                    productId = product.id,
                    name = product.name,
                    price = product.price,
                    quantity = 1,
                    imageUrl = product.imageUrl
                )
            )
        }
    }

    fun increase(item: CartItem) {
        val index = cartItems.indexOf(item)
        if (index != -1) {
            cartItems[index] = item.copy(quantity = item.quantity + 1)
        }
    }

    fun decrease(item: CartItem) {
        val index = cartItems.indexOf(item)
        if (index != -1) {
            if (item.quantity > 1) {
                cartItems[index] = item.copy(quantity = item.quantity - 1)
            } else {
                cartItems.removeAt(index)
            }
        }
    }

    fun remove(item: CartItem) {
        cartItems.remove(item)
    }

    fun clearCart() {
        cartItems.clear()
    }

    fun getTotalPrice(): Int {
        return cartItems.sumOf { it.price * it.quantity }
    }
}