package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.*
import com.example.data.repository.AppRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed class Screen {
    object Landing : Screen()
    object Marketplace : Screen()
    data class ServiceDetail(val serviceId: Int) : Screen()
    data class Checkout(val serviceId: Int, val packageType: String) : Screen()
    object Login : Screen()
    object Register : Screen()
    object CustomerDashboard : Screen()
    object SellerDashboard : Screen()
    object AdminDashboard : Screen()
    data class Chat(val partnerId: Int) : Screen()
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AppRepository(application)

    // Current logged in user session
    var currentUser by mutableStateOf<User?>(null)
        private set

    // Current active screen for custom stackless/state navigation (prevents backstack leaks)
    var currentScreen by mutableStateOf<Screen>(Screen.Landing)
    private val navigationHistory = mutableListOf<Screen>()

    // Global App Settings
    var defaultCurrency by mutableStateOf("Rp")
    var platformFeePercent by mutableStateOf(10)

    // Reactive Data Streams
    val categories = repository.allCategories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeCategories = repository.activeCategories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val approvedServices = repository.approvedServices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val featuredServices = repository.featuredServices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allServicesAdmin = repository.allServices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allUsersAdmin = repository.getAllUsersFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allSellersAdmin = repository.getAllSellersFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOrdersAdmin = repository.allOrders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allReviewsAdmin = repository.allReviews
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allLogsAdmin = repository.allLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Wishlisted service ids for active user
    private val _userWishlist = MutableStateFlow<Set<Int>>(emptySet())
    val userWishlist: StateFlow<Set<Int>> = _userWishlist.asStateFlow()

    // Notifications for active user
    private val _notifications = MutableStateFlow<List<Notification>>(emptyList())
    val notifications: StateFlow<List<Notification>> = _notifications.asStateFlow()

    // Customer orders
    private val _customerOrders = MutableStateFlow<List<Order>>(emptyList())
    val customerOrders: StateFlow<List<Order>> = _customerOrders.asStateFlow()

    // Seller orders
    private val _sellerOrders = MutableStateFlow<List<Order>>(emptyList())
    val sellerOrders: StateFlow<List<Order>> = _sellerOrders.asStateFlow()

    // Active seller profile if role == "seller"
    var activeSellerProfile by mutableStateOf<SellerProfile?>(null)
        private set

    init {
        viewModelScope.launch {
            // Seed database with mock marketplace items on startup if empty
            repository.seedDatabase()

            // Fetch settings
            defaultCurrency = repository.getSetting("default_currency") ?: "Rp"
            platformFeePercent = (repository.getSetting("platform_fee_percent") ?: "10").toIntOrNull() ?: 10
            
            val maint = (repository.getSetting("maintenance_mode") ?: "false").toBoolean()
            val headline = repository.getSetting("cms_promo_headline") ?: "PROMO SPESIAL MAHASISWA: DISKON 10% JASA PENULISAN MAKALAH & LAPORAN"
            _appSettings.value = AdminSettingsState(maint, platformFeePercent, headline)
        }
    }

    // --- NAVIGATION MANAGEMENT ---
    fun navigateTo(screen: Screen) {
        navigationHistory.add(currentScreen)
        currentScreen = screen
    }

    fun navigateBack() {
        if (navigationHistory.isNotEmpty()) {
            currentScreen = navigationHistory.removeAt(navigationHistory.size - 1)
        } else {
            currentScreen = Screen.Landing
        }
    }

    // --- AUTHENTICATION ---
    fun login(email: String, passwordHash: String, onSuccess: (String) -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val user = repository.getUserByEmail(email)
                if (user == null) {
                    onError("Email tidak terdaftar.")
                    return@launch
                }
                if (!user.isActive) {
                    onError("Akun Anda dinonaktifkan oleh Admin.")
                    return@launch
                }
                if (user.passwordHash != passwordHash) {
                    onError("Password salah.")
                    return@launch
                }

                currentUser = user
                repository.addLog(user.name, "LOGIN_SUCCESS", "User", user.id)

                // Load active user dependencies
                loadUserDependencies(user)

                onSuccess(user.role)
            } catch (e: Exception) {
                Log.e("MainViewModel", "Login error: ${e.message}", e)
                onError("Terjadi kesalahan sistem.")
            }
        }
    }

    fun register(name: String, username: String, email: String, passwordHash: String, phone: String, role: String, storeName: String = "", onSuccess: () -> Unit, onError: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val existingEmail = repository.getUserByEmail(email)
                if (existingEmail != null) {
                    onError("Email sudah terdaftar.")
                    return@launch
                }
                val existingUser = repository.userDao.getUserByUsername(username)
                if (existingUser != null) {
                    onError("Username sudah digunakan.")
                    return@launch
                }

                val newUser = User(
                    name = name,
                    username = username,
                    email = email,
                    passwordHash = passwordHash,
                    phone = phone,
                    role = role,
                    avatarUrl = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?auto=format&fit=crop&w=200&q=80"
                )

                val userId = repository.insertUser(newUser)
                if (userId > 0) {
                    repository.addLog(name, "REGISTER_SUCCESS", "User", userId)

                    if (role == "seller") {
                        val slug = storeName.lowercase().replace(" ", "-")
                        val newProfile = SellerProfile(
                            userId = userId,
                            storeName = storeName,
                            slug = slug,
                            logoUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d?auto=format&fit=crop&w=200&q=80",
                            bannerUrl = "https://images.unsplash.com/photo-1618005182384-a83a8bd57fbe?auto=format&fit=crop&w=800&q=80",
                            shortDescription = "Layanan kreatif baru oleh $storeName",
                            fullDescription = "Kami menyediakan jasa digital berkualitas premium dengan pengerjaan profesional dan cepat.",
                            isVerified = false
                        )
                        repository.insertOrUpdateSellerProfile(newProfile)
                        repository.addLog(name, "CREATE_SELLER_PROFILE", "SellerProfile", userId)
                    }

                    onSuccess()
                } else {
                    onError("Gagal membuat akun.")
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Register error: ${e.message}", e)
                onError("Gagal mendaftarkan akun.")
            }
        }
    }

    fun logout() {
        currentUser?.let {
            viewModelScope.launch {
                repository.addLog(it.name, "LOGOUT", "User", it.id)
            }
        }
        currentUser = null
        activeSellerProfile = null
        _userWishlist.value = emptySet()
        _notifications.value = emptyList()
        _customerOrders.value = emptyList()
        _sellerOrders.value = emptyList()
        currentScreen = Screen.Landing
        navigationHistory.clear()
    }

    private fun loadUserDependencies(user: User) {
        viewModelScope.launch {
            // Load Wishlist
            repository.getWishlistForUser(user.id).collect { list ->
                _userWishlist.value = list.map { it.serviceId }.toSet()
            }
        }
        viewModelScope.launch {
            // Load Notifications
            repository.getNotificationsForUser(user.id).collect { list ->
                _notifications.value = list
            }
        }
        if (user.role == "customer") {
            viewModelScope.launch {
                // Load Customer Orders
                repository.getOrdersByCustomerId(user.id).collect { list ->
                    _customerOrders.value = list
                }
            }
        } else if (user.role == "seller") {
            viewModelScope.launch {
                // Load Seller Profile
                activeSellerProfile = repository.getSellerProfile(user.id)
                // Load Seller Orders
                repository.getOrdersBySellerId(user.id).collect { list ->
                    _sellerOrders.value = list
                }
            }
        }
    }

    // --- WISHLIST MANAGEMENT ---
    fun toggleWishlist(serviceId: Int) {
        val user = currentUser ?: return
        viewModelScope.launch {
            repository.toggleWishlist(user.id, serviceId)
            // Refresh wishlist local set
            repository.getWishlistForUser(user.id).firstOrNull()?.let { list ->
                _userWishlist.value = list.map { it.serviceId }.toSet()
            }
        }
    }

    // --- CHECKOUT / PLACE ORDER ---
    fun placeOrder(serviceId: Int, packageType: String, briefText: String, note: String, deliveryDays: Int, amount: Double, onSuccess: () -> Unit, onError: (String) -> Unit) {
        val user = currentUser
        if (user == null) {
            onError("Anda harus login terlebih dahulu.")
            return
        }
        viewModelScope.launch {
            try {
                val service = repository.getServiceById(serviceId)
                if (service == null) {
                    onError("Layanan tidak ditemukan.")
                    return@launch
                }

                // Query packages sync
                val packages = repository.servicePackageDao.getPackagesForServiceSync(serviceId)
                val selectedPkg = packages.firstOrNull { it.packageType == packageType }
                if (selectedPkg == null) {
                    onError("Paket tidak valid.")
                    return@launch
                }

                val orderNumber = "ORD-${System.currentTimeMillis()}"
                val deadlineTime = System.currentTimeMillis() + (deliveryDays * 86400000L)

                val newOrder = Order(
                    orderNumber = orderNumber,
                    customerId = user.id,
                    sellerId = service.sellerId,
                    serviceId = serviceId,
                    servicePackageId = selectedPkg.id,
                    packageType = packageType,
                    status = "pending",
                    totalAmount = amount,
                    note = note,
                    deadline = deadlineTime,
                    briefText = briefText
                )

                val orderId = repository.insertOrder(newOrder)
                if (orderId > 0) {
                    repository.addLog(user.name, "PLACE_ORDER", "Order", orderId)
                    repository.sendNotification(
                        userId = service.sellerId,
                        title = "Pesanan Baru",
                        message = "Anda menerima pesanan $orderNumber untuk layanan '${service.title}'",
                        type = "order_status"
                    )
                    repository.sendNotification(
                        userId = user.id,
                        title = "Pesanan Dibuat",
                        message = "Pesanan $orderNumber Anda telah berhasil dibuat dan menunggu konfirmasi seller.",
                        type = "order_status"
                    )
                    onSuccess()
                } else {
                    onError("Gagal menempatkan order.")
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Checkout error: ${e.message}", e)
                onError("Terjadi kesalahan transaksi.")
            }
        }
    }

    // --- ORDER FLOW ACTIONS ---
    fun updateOrderStatus(orderId: Int, newStatus: String, textPayload: String = "") {
        viewModelScope.launch {
            try {
                val order = repository.getOrderById(orderId) ?: return@launch
                val result = repository.updateOrderStatus(orderId, newStatus)

                if (result) {
                    repository.addLog(currentUser?.name ?: "System", "UPDATE_ORDER_STATUS_TO_$newStatus", "Order", orderId)

                    // Send Notifications based on status change
                    when (newStatus) {
                        "awaiting_confirmation" -> {
                            repository.sendNotification(order.sellerId, "Pesanan Diupdate", "Pesanan ${order.orderNumber} menunggu konfirmasi Anda.", "order_status")
                        }
                        "in_progress" -> {
                            repository.sendNotification(order.customerId, "Pesanan Diproses", "Pesanan ${order.orderNumber} telah diterima dan sedang dikerjakan oleh Seller.", "order_status")
                        }
                        "delivered" -> {
                            repository.updateOrder(order.copy(status = "delivered", deliverableText = textPayload, updatedAt = System.currentTimeMillis()))
                            repository.sendNotification(order.customerId, "Hasil Pekerjaan Dikirim", "Seller telah mengirimkan hasil pekerjaan untuk ${order.orderNumber}. Silakan review!", "order_status")
                        }
                        "revision_requested" -> {
                            repository.updateOrder(order.copy(status = "revision_requested", note = textPayload, revisionCount = order.revisionCount + 1, updatedAt = System.currentTimeMillis()))
                            repository.sendNotification(order.sellerId, "Revisi Diminta", "Customer meminta revisi untuk pesanan ${order.orderNumber}: '$textPayload'", "order_status")
                        }
                        "completed" -> {
                            repository.sendNotification(order.sellerId, "Pesanan Selesai", "Customer telah menyetujui pekerjaan dan menandai pesanan ${order.orderNumber} selesai.", "order_status")
                            // Update total orders count for seller profile
                            repository.getSellerProfile(order.sellerId)?.let { profile ->
                                repository.sellerDao.updateSellerOrdersCount(order.sellerId, profile.totalOrders + 1)
                            }
                        }
                        "canceled" -> {
                            repository.sendNotification(order.customerId, "Pesanan Dibatalkan", "Pesanan ${order.orderNumber} telah dibatalkan.", "order_status")
                            repository.sendNotification(order.sellerId, "Pesanan Dibatalkan", "Pesanan ${order.orderNumber} telah dibatalkan.", "order_status")
                        }
                    }
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error updating order: ${e.message}", e)
            }
        }
    }

    // --- REVIEWS ---
    fun submitReview(orderId: Int, serviceId: Int, sellerId: Int, rating: Int, comment: String) {
        val user = currentUser ?: return
        viewModelScope.launch {
            try {
                val review = Review(
                    orderId = orderId,
                    serviceId = serviceId,
                    customerId = user.id,
                    sellerId = sellerId,
                    rating = rating,
                    comment = comment
                )
                repository.insertReview(review)
                repository.addLog(user.name, "SUBMIT_REVIEW", "Review", orderId)

                // Re-calculate rating for service
                val serviceReviews = repository.reviewDao.getReviewsForService(serviceId).firstOrNull() ?: emptyList()
                if (serviceReviews.isNotEmpty()) {
                    val avgRating = serviceReviews.map { it.rating }.average().toFloat()
                    val totalReviews = serviceReviews.size
                    repository.getServiceById(serviceId)?.let { service ->
                        repository.updateService(service.copy(averageRating = avgRating, totalReviews = totalReviews))
                    }
                }

                // Re-calculate rating for seller
                val sellerReviews = repository.reviewDao.getReviewsForSeller(sellerId).firstOrNull() ?: emptyList()
                if (sellerReviews.isNotEmpty()) {
                    val avgRating = sellerReviews.map { it.rating }.average().toFloat()
                    val totalReviews = sellerReviews.size
                    repository.sellerDao.updateSellerRating(sellerId, avgRating, totalReviews)
                }

            } catch (e: Exception) {
                Log.e("MainViewModel", "Error submitting review: ${e.message}", e)
            }
        }
    }

    // --- MESSAGING / CHAT ---
    fun getChatMessages(partnerId: Int): Flow<List<Message>> {
        val user = currentUser ?: return flowOf(emptyList())
        return repository.getChatMessages(user.id, partnerId)
    }

    fun sendMessage(partnerId: Int, text: String) {
        val user = currentUser ?: return
        viewModelScope.launch {
            repository.sendMessage(user.id, partnerId, text)
        }
    }

    // --- ADMIN ACTIONS ---
    fun suspendUser(userId: Int, suspend: Boolean) {
        viewModelScope.launch {
            repository.userDao.updateUserStatus(userId, !suspend)
            repository.addLog(currentUser?.name ?: "Admin", if (suspend) "SUSPEND_USER" else "ACTIVATE_USER", "User", userId)
        }
    }

    fun approveSellerVerification(userId: Int, verify: Boolean) {
        viewModelScope.launch {
            repository.updateSellerVerification(userId, verify)
            repository.addLog(currentUser?.name ?: "Admin", if (verify) "APPROVE_SELLER" else "REVOKE_SELLER_VERIFICATION", "SellerProfile", userId)
        }
    }

    fun approveService(serviceId: Int, status: String) {
        viewModelScope.launch {
            repository.updateServiceStatus(serviceId, status)
            repository.addLog(currentUser?.name ?: "Admin", "MODERATE_SERVICE_$status", "Service", serviceId)
        }
    }

    fun setServiceFeatured(serviceId: Int, isFeatured: Boolean) {
        viewModelScope.launch {
            repository.updateServiceFeatured(serviceId, isFeatured)
            repository.addLog(currentUser?.name ?: "Admin", if (isFeatured) "FEATURE_SERVICE" else "UNFEATURE_SERVICE", "Service", serviceId)
        }
    }

    fun createCategory(name: String, slug: String, iconName: String, description: String) {
        viewModelScope.launch {
            val newCategory = Category(
                name = name,
                slug = slug,
                iconName = iconName,
                description = description,
                isActive = true,
                sortOrder = 9
            )
            repository.insertCategory(newCategory)
            repository.addLog(currentUser?.name ?: "Admin", "CREATE_CATEGORY", "Category", 0)
        }
    }

    fun updateSettings(fee: Int, currency: String) {
        viewModelScope.launch {
            repository.saveSetting("platform_fee_percent", fee.toString())
            repository.saveSetting("default_currency", currency)
            platformFeePercent = fee
            defaultCurrency = currency
            repository.addLog(currentUser?.name ?: "Admin", "UPDATE_SETTINGS", "Settings", 0)
        }
    }

    // --- SELLER SERVICES MANAGEMENT ---
    fun createService(title: String, categoryId: Int, shortDesc: String, desc: String, thumbnail: String, basicPrice: Double, stdPrice: Double, premPrice: Double) {
        val user = currentUser ?: return
        viewModelScope.launch {
            try {
                val slug = title.lowercase().replace(" ", "-")
                val serviceId = repository.insertService(
                    Service(
                        sellerId = user.id,
                        categoryId = categoryId,
                        title = title,
                        slug = slug,
                        shortDescription = shortDesc,
                        description = desc,
                        thumbnailUrl = if (thumbnail.isEmpty()) "https://images.unsplash.com/photo-1460925895917-afdab827c52f?auto=format&fit=crop&w=400&q=80" else thumbnail,
                        status = "approved", // auto approved for prototype simplicity
                        isFeatured = false
                    )
                )

                if (serviceId > 0) {
                    // Create packages
                    repository.insertPackage(
                        ServicePackage(
                            serviceId = serviceId,
                            packageType = "basic",
                            name = "Paket Basic / Standard",
                            description = "Pengerjaan standard hemat, revisi terbatas.",
                            price = basicPrice,
                            deliveryDays = 5,
                            revisionCount = 1,
                            features = "Pengerjaan Standard|Waktu 5 Hari|1x Revisi|File Master"
                        )
                    )
                    repository.insertPackage(
                        ServicePackage(
                            serviceId = serviceId,
                            packageType = "standard",
                            name = "Paket Standard Populer",
                            description = "Pengerjaan menengah, revisi lebih banyak, file source.",
                            price = stdPrice,
                            deliveryDays = 3,
                            revisionCount = 3,
                            features = "Pengerjaan Cepat|Waktu 3 Hari|3x Revisi|File Source Editable"
                        )
                    )
                    repository.insertPackage(
                        ServicePackage(
                            serviceId = serviceId,
                            packageType = "premium",
                            name = "Paket Premium Prioritas",
                            description = "Pengerjaan prioritas super cepat, revisi tanpa batas.",
                            price = premPrice,
                            deliveryDays = 1,
                            revisionCount = 99,
                            features = "Prioritas 24 Jam|Unlimited Revisi|Dukungan VIP|File Lengkap"
                        )
                    )
                    repository.addLog(user.name, "CREATE_SERVICE", "Service", serviceId)
                }
            } catch (e: Exception) {
                Log.e("MainViewModel", "Error creating service: ${e.message}", e)
            }
        }
    }

    // --- ADMIN SYSTEM & SETTINGS ADAPTERS ---
    private val _appSettings = MutableStateFlow(AdminSettingsState())
    val appSettings: StateFlow<AdminSettingsState> = _appSettings.asStateFlow()

    fun updateAppSettings(isMaintenance: Boolean, platformFee: Double, cmsHeadline: String) {
        viewModelScope.launch {
            repository.saveSetting("maintenance_mode", isMaintenance.toString())
            repository.saveSetting("platform_fee_percent", platformFee.toInt().toString())
            repository.saveSetting("cms_promo_headline", cmsHeadline)
            
            platformFeePercent = platformFee.toInt()
            _appSettings.value = AdminSettingsState(isMaintenance, platformFee.toInt(), cmsHeadline)
            
            repository.addLog(currentUser?.name ?: "Admin", "UPDATE_SETTINGS", "Settings", 0)
        }
    }

    fun createNewCategory(name: String, iconName: String) {
        createCategory(
            name = name,
            slug = name.lowercase().replace(" ", "-"),
            iconName = iconName,
            description = "Akses cepat jasa kategori $name."
        )
    }

    fun toggleServiceFeatured(serviceId: Int) {
        viewModelScope.launch {
            val service = repository.getServiceById(serviceId)
            if (service != null) {
                setServiceFeatured(serviceId, !service.isFeatured)
            }
        }
    }

    fun toggleUserSuspension(userId: Int) {
        viewModelScope.launch {
            val u = repository.userDao.getUserById(userId)
            if (u != null) {
                suspendUser(userId, u.isActive)
            }
        }
    }

    fun verifySeller(sellerId: Int) {
        approveSellerVerification(sellerId, true)
    }
}

data class AdminSettingsState(
    val isMaintenanceMode: Boolean = false,
    val platformFeePercent: Int = 10,
    val cmsPromoHeadline: String = "PROMO SPESIAL MAHASISWA: DISKON 10% JASA PENULISAN MAKALAH & LAPORAN"
)

