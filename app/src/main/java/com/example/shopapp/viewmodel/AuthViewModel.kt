package com.example.shopapp.viewmodel

import android.util.Log
import android.util.Patterns
import androidx.lifecycle.ViewModel
import com.example.shopapp.data.FirebaseService
import com.example.shopapp.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

sealed class AuthState {
    object Loading : AuthState()
    object LoggedOut : AuthState()
    data class LoggedIn(val user: User) : AuthState() // 🔥 Trả về cả object User
    data class Error(val message: String) : AuthState() // 🔥 Trạng thái lỗi
}

class AuthViewModel : ViewModel() {
    private val auth = FirebaseService.auth
    private val db = FirebaseService.db

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState

    // Biến lưu User hiện tại để các màn hình khác dùng (như CartScreen)
    var currentUser: User? = null
        private set

    init {
        checkCurrentUser()
    }

    private fun checkCurrentUser() {
        val firebaseUser = auth.currentUser
        if (firebaseUser == null) {
            _authState.value = AuthState.LoggedOut
            currentUser = null
            return
        }
        fetchUserInfo(firebaseUser.uid)
    }

    // Hàm lấy thông tin chi tiết User từ Firestore
    private fun fetchUserInfo(uid: String) {
        db.collection("users").document(uid).get()
            .addOnSuccessListener { doc ->
                val user = doc.toObject(User::class.java)?.copy(uid = uid)
                if (user != null) {
                    currentUser = user
                    _authState.value = AuthState.LoggedIn(user)
                } else {
                    _authState.value = AuthState.LoggedIn(User(uid = uid, role = "user"))
                }
            }
            .addOnFailureListener {
                _authState.value = AuthState.LoggedOut
            }
    }

    // 🔥 Hàm Login có bắt lỗi
    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("Vui lòng nhập đầy đủ Email và Mật khẩu")
            return
        }
        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            _authState.value = AuthState.Error("Email không đúng định dạng")
            return
        }

        _authState.value = AuthState.Loading
        auth.signInWithEmailAndPassword(email, password)
            .addOnSuccessListener { checkCurrentUser() }
            .addOnFailureListener { e ->
                _authState.value = AuthState.Error("Đăng nhập thất bại: ${e.message}")
            }
    }

    // 🔥 Hàm Register có bắt lỗi
    fun register(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            _authState.value = AuthState.Error("Không được để trống thông tin")
            return
        }
        if (password.length < 6) {
            _authState.value = AuthState.Error("Mật khẩu phải từ 6 ký tự trở lên")
            return
        }

        _authState.value = AuthState.Loading
        auth.createUserWithEmailAndPassword(email, password)
            .addOnSuccessListener { result ->
                val uid = result.user?.uid ?: return@addOnSuccessListener
                val newUser = User(uid = uid, email = email, role = "user")

                db.collection("users").document(uid).set(newUser)
                    .addOnSuccessListener { checkCurrentUser() }
            }
            .addOnFailureListener { e ->
                _authState.value = AuthState.Error("Đăng ký lỗi: ${e.message}")
            }
    }

    // 🔥 Hàm cập nhật thông tin cá nhân (Gọi khi đặt hàng)
    fun updateUserProfile(fullName: String, phone: String, address: String) {
        val uid = auth.currentUser?.uid ?: return

        val updates = mapOf(
            "fullName" to fullName,
            "phoneNumber" to phone,
            "address" to address
        )

        db.collection("users").document(uid).update(updates)
            .addOnSuccessListener {
                Log.d("AUTH", "Đã lưu thông tin User")
                // Cập nhật lại biến local
                currentUser = currentUser?.copy(
                    fullName = fullName,
                    phoneNumber = phone,
                    address = address
                )
            }
    }

    fun logout() {
        auth.signOut()
        _authState.value = AuthState.LoggedOut
        currentUser = null
    }

    // Hàm reset lỗi (để UI gọi khi người dùng gõ lại)
    fun clearError() {
        if (_authState.value is AuthState.Error) {
            // Không làm gì hoặc set về trạng thái tĩnh,
            // nhưng đơn giản nhất là UI tự quản lý việc ẩn hiện lỗi
        }
    }
}