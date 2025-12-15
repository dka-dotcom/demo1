package com.example.shopapp.model

data class CartItem(
    val productId: String = "",
    val name: String = "",
    val price: Int = 0,
    var quantity: Int = 1,
    val imageUrl: String = ""
)
