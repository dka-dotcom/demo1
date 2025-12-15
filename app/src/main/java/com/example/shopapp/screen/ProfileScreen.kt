package com.example.shopapp.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.shopapp.model.Order
import com.example.shopapp.nav.Routes // Import Routes
import com.example.shopapp.viewmodel.AuthViewModel
import com.example.shopapp.viewmodel.OrderViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ProfileScreen(
    navController: NavController, // 🔥 Thêm tham số này
    authViewModel: AuthViewModel
) {
    val orderViewModel: OrderViewModel = viewModel()

    LaunchedEffect(Unit) {
        orderViewModel.loadOrders()
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // --- Header (Giữ nguyên) ---
        Icon(Icons.Default.Person, null, modifier = Modifier.size(80.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(modifier = Modifier.height(8.dp))
        Button(
            onClick = { authViewModel.logout() },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
        ) { Text("Đăng xuất") }
        Spacer(modifier = Modifier.height(24.dp))
        Divider()
        Spacer(modifier = Modifier.height(16.dp))

        // --- Danh sách đơn hàng ---
        Text("Lịch sử đơn hàng (${orderViewModel.orders.size})", style = MaterialTheme.typography.titleLarge, modifier = Modifier.align(Alignment.Start))
        Spacer(modifier = Modifier.height(8.dp))

        if (orderViewModel.orders.isEmpty()) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Text("Bạn chưa có đơn hàng nào", color = MaterialTheme.colorScheme.secondary)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(orderViewModel.orders) { order ->
                    OrderItemCard(
                        order = order,
                        onClick = {
                            // 🔥 Điều hướng sang trang chi tiết
                            navController.navigate("${Routes.ORDER_DETAIL}/${order.id}")
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun OrderItemCard(
    order: Order,
    onClick: () -> Unit // 🔥 Thêm tham số onClick
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }, // 🔥 Bắt sự kiện click
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Ngày: ${formatDate(order.createdAt)}", style = MaterialTheme.typography.bodySmall)
                Text(
                    text = if (order.status == "pending") "Đang xử lý" else "Đã duyệt",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (order.status == "pending") MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text("Tổng tiền: ${order.totalPrice} đ", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(4.dp))
            val summary = order.items.joinToString(", ") { "${it.name} x${it.quantity}" }
            Text(summary, style = MaterialTheme.typography.bodyMedium, maxLines = 2)

            // Dòng gợi ý bấm xem chi tiết
            Spacer(modifier = Modifier.height(8.dp))
            Text("Bấm để xem chi tiết >>", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
        }
    }
}

fun formatDate(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}