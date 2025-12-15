package com.example.shopapp.data

import android.content.Context
import com.example.shopapp.model.Product
import com.google.gson.Gson

object JsonLoader {

    fun loadProducts(context: Context): List<Product> {
        val json = context.assets
            .open("products.json")
            .bufferedReader()
            .use { it.readText() }

        return Gson().fromJson(
            json,
            Array<Product>::class.java
        ).toList()
    }
}
