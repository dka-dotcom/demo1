package com.example.shopapp.nav

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.shopapp.screen.*
import com.example.shopapp.viewmodel.*

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    // Khởi tạo các ViewModel
    val authViewModel: AuthViewModel = viewModel()
    val cartViewModel: CartViewModel = viewModel()

    // Theo dõi màn hình hiện tại để quyết định có hiện BottomBar không
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Logic: Ẩn BottomBar nếu là màn hình Login hoặc Admin
    val showBottomBar = currentRoute !in listOf(Routes.LOGIN, Routes.ADMIN)

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                MyBottomBar(navController, currentRoute)
            }
        }
    ) { innerPadding ->
        // NavHost nằm bên trong Scaffold -> Thừa hưởng BottomBar
        NavHost(
            navController = navController,
            startDestination = Routes.LOGIN,
            modifier = Modifier.padding(innerPadding)
        ) {
            // 1. Màn hình Đăng nhập
            composable(Routes.LOGIN) {
                LoginScreen(authViewModel)
            }

            // 2. Màn hình Admin
            composable(Routes.ADMIN) {
                AdminScreen(navController, authViewModel)
            }

            // 3. Màn hình Trang chủ
            composable(Routes.HOME) {
                HomeScreen(navController, cartViewModel)
            }

            // 4. Màn hình Giỏ hàng
            composable(Routes.CART) {
                CartScreen(navController, cartViewModel)
            }

            // 5. Màn hình Cá nhân
            composable(Routes.PROFILE) {
                ProfileScreen(navController, authViewModel) // 🔥 Truyền thêm navController
            }

            // 6. Chi tiết sản phẩm
            composable(Routes.PRODUCT_DETAIL + "/{productId}") { backStack ->
                val productId = backStack.arguments?.getString("productId") ?: ""
                ProductDetailScreen(
                    navController = navController,
                    productId = productId,
                    cartViewModel = cartViewModel
                )
            }

            // 🔥 7. Chi tiết đơn hàng (Thêm mới đoạn này)
            composable(Routes.ORDER_DETAIL + "/{orderId}") { backStack ->
                val orderId = backStack.arguments?.getString("orderId") ?: ""
                OrderDetailScreen(
                    navController = navController,
                    orderId = orderId
                )
            }
        }
    }

    // Logic tự động điều hướng khi Login/Logout
    val authState by authViewModel.authState.collectAsState()

    LaunchedEffect(authState) {
        when (authState) {
            AuthState.LoggedOut -> {
                navController.navigate(Routes.LOGIN) { popUpTo(0) }
            }
            is AuthState.LoggedIn -> {
                // 🔥 SỬA LỖI Ở ĐÂY: Truy cập user trước rồi mới lấy role
                val role = (authState as AuthState.LoggedIn).user.role

                // Chỉ điều hướng nếu đang đứng ở màn hình Login (tránh reload app bị nhảy về Home)
                if (navController.currentDestination?.route == Routes.LOGIN) {
                    navController.navigate(if (role == "admin") Routes.ADMIN else Routes.HOME) {
                        popUpTo(0)
                    }
                }
            }
            else -> {}
        }
    }
}

@Composable
fun MyBottomBar(navController: NavController, currentRoute: String?) {
    NavigationBar {
        val items = listOf(
            Triple(Routes.HOME, "Trang chủ", Icons.Default.Home),
            Triple(Routes.CART, "Giỏ hàng", Icons.Default.ShoppingCart),
            Triple(Routes.PROFILE, "Tài khoản", Icons.Default.Person)
        )

        items.forEach { (route, title, icon) ->
            // Logic để icon sáng lên:
            // 1. Đúng route
            // 2. HOẶC đang ở 'Chi tiết SP' thì vẫn sáng icon 'Trang chủ'
            val isSelected = currentRoute == route ||
                    (route == Routes.HOME && currentRoute?.startsWith(Routes.PRODUCT_DETAIL) == true)

            NavigationBarItem(
                icon = { Icon(icon, contentDescription = title) },
                label = { Text(title) },
                selected = isSelected,
                onClick = {
                    if (currentRoute != route) {
                        navController.navigate(route) {
                            // Quay về màn hình đầu tiên của stack để tránh bị chồng chất màn hình
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    }
}