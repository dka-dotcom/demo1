package com.example.shopapp.screen

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.example.shopapp.model.CartItem
import com.example.shopapp.viewmodel.AuthViewModel
import com.example.shopapp.viewmodel.CartViewModel
import com.example.shopapp.viewmodel.OrderViewModel
import java.text.NumberFormat
import java.util.Locale

@Composable
fun CartScreen(
    navController: NavController,
    cartViewModel: CartViewModel
) {
    val orderViewModel: OrderViewModel = viewModel()
    val authViewModel: AuthViewModel = viewModel()
    val context = LocalContext.current
    var showDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxSize().padding(12.dp)
    ) {
        if (cartViewModel.cartItems.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Text("🛒 Giỏ hàng trống", style = MaterialTheme.typography.titleMedium)
            }
        } else {
            // Danh sách sản phẩm
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(cartViewModel.cartItems) { item ->
                    CartItemRow(
                        item = item,
                        onIncrease = { cartViewModel.increase(item) },
                        onDecrease = { cartViewModel.decrease(item) },
                        onRemove = { cartViewModel.remove(item) }
                    )
                }
            }

            Divider(modifier = Modifier.padding(vertical = 12.dp))

            // Tổng tiền & Thanh toán
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Tổng cộng:", style = MaterialTheme.typography.bodyMedium)
                    // 🔥 Format tổng tiền
                    Text(
                        text = cartViewModel.getTotalPrice().toVND(),
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Bold
                    )
                }

                Button(
                    onClick = { showDialog = true },
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text("Đặt hàng")
                }
            }
        }
    }

    // Dialog nhập thông tin
    if (showDialog) {
        val currentUser = authViewModel.currentUser
        DeliveryInfoDialog(
            totalPrice = cartViewModel.getTotalPrice(),
            initialName = currentUser?.fullName ?: "",
            initialPhone = currentUser?.phoneNumber ?: "",
            initialAddress = currentUser?.address ?: "",
            onDismiss = { showDialog = false },
            onConfirm = { name, phone, address ->
                orderViewModel.placeOrder(
                    cartItems = cartViewModel.cartItems,
                    totalPrice = cartViewModel.getTotalPrice(),
                    fullName = name,
                    phoneNumber = phone,
                    address = address,
                    onSuccess = {
                        showDialog = false
                        cartViewModel.clearCart()
                        authViewModel.updateUserProfile(name, phone, address)
                        Toast.makeText(context, "Đặt hàng thành công!", Toast.LENGTH_SHORT).show()
                    },
                    onFailure = { msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                )
            }
        )
    }
}

@Composable
fun CartItemRow(
    item: CartItem,
    onIncrease: () -> Unit,
    onDecrease: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier.padding(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Ảnh nhỏ
            AsyncImage(
                model = item.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(70.dp)
                    .padding(4.dp),
                contentScale = ContentScale.Crop
            )

            Spacer(modifier = Modifier.width(8.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(item.name, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                // 🔥 Format giá từng món
                Text(
                    text = item.price.toVND(),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilledIconButton(
                        onClick = onDecrease,
                        modifier = Modifier.size(28.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color.LightGray)
                    ) { Text("-", color = Color.Black) }

                    Spacer(Modifier.width(12.dp))
                    Text("${item.quantity}", fontWeight = FontWeight.Bold)
                    Spacer(Modifier.width(12.dp))

                    FilledIconButton(
                        onClick = onIncrease,
                        modifier = Modifier.size(28.dp),
                        colors = IconButtonDefaults.filledIconButtonColors(containerColor = MaterialTheme.colorScheme.primary)
                    ) { Text("+") }
                }
            }

            IconButton(onClick = onRemove) {
                Text("X", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.Bold)
            }
        }
    }
}

// Dialog nhập thông tin
@Composable
fun DeliveryInfoDialog(
    totalPrice: Int,
    initialName: String,
    initialPhone: String,
    initialAddress: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String, String) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var phone by remember { mutableStateOf(initialPhone) }
    var address by remember { mutableStateOf(initialAddress) }
    var isLoading by remember { mutableStateOf(false) }

    Dialog(onDismissRequest = onDismiss) {
        Card(
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Thông tin giao hàng", style = MaterialTheme.typography.headlineSmall)
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Họ tên") }, modifier = Modifier.fillMaxWidth(), singleLine = true)
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = phone, onValueChange = { if (it.length <= 11) phone = it }, label = { Text("Số điện thoại") }, modifier = Modifier.fillMaxWidth(), singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(value = address, onValueChange = { address = it }, label = { Text("Địa chỉ") }, modifier = Modifier.fillMaxWidth(), maxLines = 3)
                Spacer(modifier = Modifier.height(24.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Hủy") }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            if (name.isBlank() || phone.isBlank() || address.isBlank()) return@Button
                            isLoading = true
                            onConfirm(name, phone, address)
                        },
                        enabled = !isLoading
                    ) {
                        if (isLoading) CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White)
                        else Text("Xác nhận (${totalPrice.toVND()})") // 🔥 Format tiền trong nút bấm
                    }
                }
            }
        }
    }
}
