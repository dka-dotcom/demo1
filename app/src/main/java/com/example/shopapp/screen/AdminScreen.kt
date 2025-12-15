package com.example.shopapp.screen

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.shopapp.model.Order
import com.example.shopapp.model.Product
import com.example.shopapp.nav.Routes
import com.example.shopapp.viewmodel.AuthViewModel
import com.example.shopapp.viewmodel.OrderViewModel
import com.example.shopapp.viewmodel.ProductViewModel
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.*

// Enum để quản lý các Tab
enum class AdminTab { ORDERS, PRODUCTS }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminScreen(
    navController: NavController,
    authViewModel: AuthViewModel
) {
    // Khởi tạo các ViewModel
    val orderViewModel: OrderViewModel = viewModel()
    val productViewModel: ProductViewModel = viewModel()

    // State quản lý Tab hiện tại (Mặc định là xem Đơn hàng)
    var currentTab by remember { mutableStateOf(AdminTab.ORDERS) }

    // State quản lý Dialog Thêm/Sửa sản phẩm
    var showProductDialog by remember { mutableStateOf(false) }
    var editingProduct by remember { mutableStateOf<Product?>(null) } // Nếu null là Thêm, có giá trị là Sửa

    // Load dữ liệu khi mở màn hình
    LaunchedEffect(Unit) {
        orderViewModel.loadAllOrdersForAdmin()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (currentTab == AdminTab.ORDERS) "Quản lý đơn hàng" else "Kho sản phẩm") },
                actions = {
                    TextButton(onClick = { authViewModel.logout() }) {
                        Text("Đăng xuất", color = MaterialTheme.colorScheme.error)
                    }
                }
            )
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentTab == AdminTab.ORDERS,
                    onClick = { currentTab = AdminTab.ORDERS },
                    icon = { Icon(Icons.Default.ShoppingCart, null) },
                    label = { Text("Đơn hàng") }
                )
                NavigationBarItem(
                    selected = currentTab == AdminTab.PRODUCTS,
                    onClick = { currentTab = AdminTab.PRODUCTS },
                    icon = { Icon(Icons.Default.List, null) },
                    label = { Text("Sản phẩm") }
                )
            }
        },
        floatingActionButton = {
            // Chỉ hiện nút "Thêm" khi ở tab Sản phẩm
            if (currentTab == AdminTab.PRODUCTS) {
                FloatingActionButton(
                    onClick = {
                        editingProduct = null // Reset để thành form thêm mới
                        showProductDialog = true
                    }
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Thêm")
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            when (currentTab) {
                AdminTab.ORDERS -> AdminOrderList(orderViewModel, navController)
                AdminTab.PRODUCTS -> AdminProductList(
                    productViewModel,
                    onEdit = { product ->
                        editingProduct = product
                        showProductDialog = true
                    }
                )
            }
        }
    }

    // 🔥 Hiển thị Dialog Thêm/Sửa nếu biến showProductDialog = true
    if (showProductDialog) {
        AddEditProductDialog(
            product = editingProduct,
            onDismiss = { showProductDialog = false },
            onSave = { id, name, price, img, desc ->
                productViewModel.saveProduct(id, name, price, img, desc) {
                    showProductDialog = false
                }
            }
        )
    }
}

// --- PHẦN 1: QUẢN LÝ ĐƠN HÀNG (Logic cũ) ---
@Composable
fun AdminOrderList(orderViewModel: OrderViewModel, navController: NavController) {
    if (orderViewModel.orders.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Chưa có đơn hàng nào") }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(orderViewModel.orders) { order ->
                AdminOrderRow(
                    order = order,
                    onUpdateStatus = { newStatus -> orderViewModel.updateOrderStatus(order.id, newStatus) },
                    onClick = { navController.navigate("${Routes.ORDER_DETAIL}/${order.id}") }
                )
            }
        }
    }
}

// --- PHẦN 2: QUẢN LÝ SẢN PHẨM (Mới) ---
@Composable
fun AdminProductList(
    productViewModel: ProductViewModel,
    onEdit: (Product) -> Unit
) {
    if (productViewModel.products.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { Text("Kho hàng trống") }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(productViewModel.products) { product ->
                Card(elevation = CardDefaults.cardElevation(4.dp)) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = product.imageUrl, contentDescription = null,
                            modifier = Modifier.size(60.dp), contentScale = ContentScale.Crop
                        )
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(product.name, fontWeight = FontWeight.Bold)
                            Text("${product.price} đ", color = MaterialTheme.colorScheme.primary)
                        }
                        IconButton(onClick = { onEdit(product) }) {
                            Icon(Icons.Default.Edit, contentDescription = "Sửa", tint = Color.Blue)
                        }
                        IconButton(onClick = { productViewModel.deleteProduct(product.id) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Xóa", tint = Color.Red)
                        }
                    }
                }
            }
        }
    }
}

// --- PHẦN 3: DIALOG THÊM / SỬA (Mới) ---
@Composable
fun AddEditProductDialog(
    product: Product?,
    onDismiss: () -> Unit,
    onSave: (String?, String, Int, String, String) -> Unit
) {
    var name by remember { mutableStateOf(product?.name ?: "") }
    var priceStr by remember { mutableStateOf(product?.price?.toString() ?: "") }
    var imageUrl by remember { mutableStateOf(product?.imageUrl ?: "") }
    var description by remember { mutableStateOf(product?.description ?: "") }
    val context = LocalContext.current

    Dialog(onDismissRequest = onDismiss) {
        Card(modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = if (product == null) "Thêm sản phẩm mới" else "Sửa sản phẩm",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(16.dp))

                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Tên sản phẩm") })
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = priceStr, onValueChange = { priceStr = it }, label = { Text("Giá (VNĐ)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = imageUrl, onValueChange = { imageUrl = it }, label = { Text("Link ảnh") })
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Mô tả") }, minLines = 3)

                Spacer(Modifier.height(24.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text("Hủy") }
                    Button(onClick = {
                        val price = priceStr.toIntOrNull()
                        if (name.isBlank() || price == null || imageUrl.isBlank()) {
                            Toast.makeText(context, "Vui lòng nhập đúng thông tin", Toast.LENGTH_SHORT).show()
                            return@Button
                        }
                        onSave(product?.id, name, price, imageUrl, description)
                    }) {
                        Text("Lưu")
                    }
                }
            }
        }
    }
}

// (Giữ nguyên AdminOrderRow và các hàm format cũ ở dưới...)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminOrderRow(
    order: Order,
    onUpdateStatus: (String) -> Unit,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        elevation = CardDefaults.cardElevation(4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("#${order.id.takeLast(8).uppercase()}", fontWeight = FontWeight.Bold)
                Text(formatDateAdmin(order.createdAt), style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(8.dp))
            Text("Khách: ${order.fullName}")
            Text("Tổng: ${formatMoneyAdmin(order.totalPrice)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(12.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text(if (order.status == "pending") "Chờ xử lý" else "Đã giao", color = if (order.status == "pending") Color(0xFFFFA000) else Color(0xFF4CAF50), fontWeight = FontWeight.Bold)
                if (order.status == "pending") {
                    Button(onClick = { onUpdateStatus("confirmed") }, modifier = Modifier.height(36.dp)) { Text("Duyệt") }
                } else {
                    OutlinedButton(onClick = { onUpdateStatus("pending") }, modifier = Modifier.height(36.dp)) { Text("Hoàn tác") }
                }
            }
        }
    }
}

fun formatDateAdmin(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

fun formatMoneyAdmin(amount: Int): String {
    val format = NumberFormat.getCurrencyInstance(Locale("vi", "VN"))
    return format.format(amount)
}