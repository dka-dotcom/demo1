package com.example.shopapp.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage // Thư viện load ảnh từ URL
import com.example.shopapp.nav.Routes
import com.example.shopapp.viewmodel.*
import java.text.NumberFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    navController: NavController,
    productId: String,
    cartViewModel: CartViewModel,
    productViewModel: ProductViewModel = viewModel()
) {
    // Tìm sản phẩm theo ID từ danh sách đã load trong ViewModel
    val product = productViewModel.products.find { it.id == productId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Chi tiết sản phẩm") },
                // Nút quay lại (Back Button)
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Default.ArrowBack,
                            contentDescription = "Quay lại"
                        )
                    }
                }
            )
        }
    ) { padding ->
        // Trường hợp không tìm thấy sản phẩm (ví dụ ID sai hoặc dữ liệu chưa kịp load)
        if (product == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Đang tải hoặc không tìm thấy sản phẩm...", style = MaterialTheme.typography.bodyLarge)
            }
            return@Scaffold
        }

        // Nội dung chi tiết (cho phép cuộn dọc)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
        ) {
            // 1. Ảnh sản phẩm lớn (Load từ URL)
            AsyncImage(
                model = product.imageUrl,
                contentDescription = product.name,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp), // Chiều cao ảnh cố định
                contentScale = ContentScale.Crop // Cắt ảnh để lấp đầy khung
            )

            Column(modifier = Modifier.padding(16.dp)) {
                // 2. Tên sản phẩm
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(8.dp))

                // 3. Giá tiền (Đã format VND)
                Text(
                    text = formatCurrency(product.price),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )

                Spacer(modifier = Modifier.height(24.dp))

                Divider() // Đường kẻ ngang phân cách

                Spacer(modifier = Modifier.height(16.dp))

                // 4. Mô tả sản phẩm
                Text(
                    text = "Mô tả sản phẩm",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Hiển thị mô tả (nếu rỗng thì hiện text mặc định)
                Text(
                    text = if (product.description.isNotBlank()) product.description else "Sản phẩm này chưa có mô tả chi tiết.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(32.dp))

                // 5. Nút Thêm vào giỏ hàng
                Button(
                    onClick = {
                        cartViewModel.addToCart(product)
                        // Chuyển hướng sang giỏ hàng ngay lập tức
                        navController.navigate(Routes.CART)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = MaterialTheme.shapes.medium
                ) {
                    Text(
                        text = "Thêm vào giỏ hàng",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}

// Hàm format tiền tệ VNĐ (để ngay trong file này hoặc tách ra file Utils.kt tùy bạn)
fun formatCurrency(amount: Int): String {
    val format = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
    return format.format(amount)
}