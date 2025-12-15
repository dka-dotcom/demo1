// shopapp/nav/Routes.kt

package com.example.shopapp.nav

object Routes {
    // ... Các route cũ giữ nguyên ...
    const val LOGIN = "login"
    const val HOME = "home"
    const val ADMIN = "admin" // Đây là màn hình Quản lý đơn hàng cũ
    const val CART = "cart"
    const val PROFILE = "profile"
    const val PRODUCT_DETAIL = "product_detail"
    const val ORDER_DETAIL = "order_detail"

    // 🔥 Thêm 2 route mới này:
    const val ADMIN_PRODUCT_LIST = "admin_product_list" // Quản lý sản phẩm
    const val ADD_EDIT_PRODUCT = "add_edit_product"     // Form Thêm/Sửa
}