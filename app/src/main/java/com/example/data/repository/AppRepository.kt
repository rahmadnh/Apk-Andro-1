package com.example.data.repository

import android.content.Context
import android.util.Log
import com.example.data.db.AppDatabase
import com.example.data.db.DatabaseSeeder
import com.example.data.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext

class AppRepository(private val context: Context) {
    private val db = AppDatabase.getDatabase(context)

    val userDao = db.userDao()
    val sellerDao = db.sellerDao()
    val categoryDao = db.categoryDao()
    val serviceDao = db.serviceDao()
    val servicePackageDao = db.servicePackageDao()
    val orderDao = db.orderDao()
    val reviewDao = db.reviewDao()
    val wishlistDao = db.wishlistDao()
    val notificationDao = db.notificationDao()
    val messageDao = db.messageDao()
    val activityLogDao = db.activityLogDao()
    val appSettingDao = db.appSettingDao()

    suspend fun seedDatabase() {
        try {
            DatabaseSeeder.seedIfNeeded(db)
        } catch (e: Exception) {
            Log.e("AppRepository", "Error seeding database: ${e.message}", e)
        }
    }

    // --- USER METHODS with Exception Handling ---
    fun getAllUsersFlow(): Flow<List<User>> = userDao.getAllUsers()
        .catch { e ->
            Log.e("AppRepository", "Failed to load users: ${e.message}", e)
            emit(emptyList())
        }
        .flowOn(Dispatchers.IO)

    suspend fun getUserById(id: Int): User? = withContext(Dispatchers.IO) {
        try {
            userDao.getUserById(id)
        } catch (e: Exception) {
            Log.e("AppRepository", "Error fetching user by id $id: ${e.message}", e)
            null
        }
    }

    suspend fun getUserByEmail(email: String): User? = withContext(Dispatchers.IO) {
        try {
            userDao.getUserByEmail(email)
        } catch (e: Exception) {
            Log.e("AppRepository", "Error fetching user by email $email: ${e.message}", e)
            null
        }
    }

    suspend fun insertUser(user: User): Int = withContext(Dispatchers.IO) {
        try {
            userDao.insertUser(user).toInt()
        } catch (e: Exception) {
            Log.e("AppRepository", "Error inserting user: ${e.message}", e)
            -1
        }
    }

    suspend fun updateUser(user: User): Boolean = withContext(Dispatchers.IO) {
        try {
            userDao.updateUser(user)
            true
        } catch (e: Exception) {
            Log.e("AppRepository", "Error updating user: ${e.message}", e)
            false
        }
    }

    // --- SELLER METHODS ---
    fun getAllSellersFlow(): Flow<List<SellerProfile>> = sellerDao.getAllSellers()
        .catch { e ->
            Log.e("AppRepository", "Failed to load seller profiles: ${e.message}", e)
            emit(emptyList())
        }
        .flowOn(Dispatchers.IO)

    suspend fun getSellerProfile(userId: Int): SellerProfile? = withContext(Dispatchers.IO) {
        try {
            sellerDao.getProfileByUserId(userId)
        } catch (e: Exception) {
            Log.e("AppRepository", "Error fetching seller profile $userId: ${e.message}", e)
            null
        }
    }

    suspend fun insertOrUpdateSellerProfile(profile: SellerProfile): Boolean = withContext(Dispatchers.IO) {
        try {
            sellerDao.insertProfile(profile)
            true
        } catch (e: Exception) {
            Log.e("AppRepository", "Error saving seller profile: ${e.message}", e)
            false
        }
    }

    suspend fun updateSellerVerification(userId: Int, isVerified: Boolean): Boolean = withContext(Dispatchers.IO) {
        try {
            sellerDao.updateSellerVerification(userId, isVerified)
            true
        } catch (e: Exception) {
            Log.e("AppRepository", "Error updating seller verification: ${e.message}", e)
            false
        }
    }

    // --- CATEGORY METHODS ---
    val allCategories: Flow<List<Category>> = categoryDao.getAllCategories()
        .catch { e ->
            Log.e("AppRepository", "Failed to load categories: ${e.message}", e)
            emit(emptyList())
        }
        .flowOn(Dispatchers.IO)

    val activeCategories: Flow<List<Category>> = categoryDao.getActiveCategories()
        .catch { e ->
            Log.e("AppRepository", "Failed to load active categories: ${e.message}", e)
            emit(emptyList())
        }
        .flowOn(Dispatchers.IO)

    suspend fun insertCategory(category: Category): Boolean = withContext(Dispatchers.IO) {
        try {
            categoryDao.insertCategory(category)
            true
        } catch (e: Exception) {
            Log.e("AppRepository", "Error inserting category: ${e.message}", e)
            false
        }
    }

    suspend fun updateCategory(category: Category): Boolean = withContext(Dispatchers.IO) {
        try {
            categoryDao.updateCategory(category)
            true
        } catch (e: Exception) {
            Log.e("AppRepository", "Error updating category: ${e.message}", e)
            false
        }
    }

    suspend fun deleteCategory(category: Category): Boolean = withContext(Dispatchers.IO) {
        try {
            categoryDao.deleteCategory(category)
            true
        } catch (e: Exception) {
            Log.e("AppRepository", "Error deleting category: ${e.message}", e)
            false
        }
    }

    // --- SERVICE METHODS ---
    val allServices: Flow<List<Service>> = serviceDao.getAllServices()
        .catch { e ->
            Log.e("AppRepository", "Failed to load services: ${e.message}", e)
            emit(emptyList())
        }
        .flowOn(Dispatchers.IO)

    val approvedServices: Flow<List<Service>> = serviceDao.getApprovedServices()
        .catch { e ->
            Log.e("AppRepository", "Failed to load approved services: ${e.message}", e)
            emit(emptyList())
        }
        .flowOn(Dispatchers.IO)

    val featuredServices: Flow<List<Service>> = serviceDao.getFeaturedServices()
        .catch { e ->
            Log.e("AppRepository", "Failed to load featured services: ${e.message}", e)
            emit(emptyList())
        }
        .flowOn(Dispatchers.IO)

    suspend fun getServiceById(id: Int): Service? = withContext(Dispatchers.IO) {
        try {
            serviceDao.getServiceById(id)
        } catch (e: Exception) {
            Log.e("AppRepository", "Error fetching service $id: ${e.message}", e)
            null
        }
    }

    fun getServicesByCategoryId(categoryId: Int): Flow<List<Service>> = serviceDao.getServicesByCategoryId(categoryId)
        .catch { e ->
            Log.e("AppRepository", "Error loading services in category $categoryId: ${e.message}", e)
            emit(emptyList())
        }
        .flowOn(Dispatchers.IO)

    fun getServicesBySellerId(sellerId: Int): Flow<List<Service>> = serviceDao.getServicesBySellerId(sellerId)
        .catch { e ->
            Log.e("AppRepository", "Error loading services for seller $sellerId: ${e.message}", e)
            emit(emptyList())
        }
        .flowOn(Dispatchers.IO)

    suspend fun insertService(service: Service): Int = withContext(Dispatchers.IO) {
        try {
            serviceDao.insertService(service).toInt()
        } catch (e: Exception) {
            Log.e("AppRepository", "Error inserting service: ${e.message}", e)
            -1
        }
    }

    suspend fun updateService(service: Service): Boolean = withContext(Dispatchers.IO) {
        try {
            serviceDao.updateService(service)
            true
        } catch (e: Exception) {
            Log.e("AppRepository", "Error updating service: ${e.message}", e)
            false
        }
    }

    suspend fun updateServiceStatus(serviceId: Int, status: String): Boolean = withContext(Dispatchers.IO) {
        try {
            serviceDao.updateServiceStatus(serviceId, status)
            true
        } catch (e: Exception) {
            Log.e("AppRepository", "Error updating service status: ${e.message}", e)
            false
        }
    }

    suspend fun updateServiceFeatured(serviceId: Int, isFeatured: Boolean): Boolean = withContext(Dispatchers.IO) {
        try {
            serviceDao.updateServiceFeatured(serviceId, isFeatured)
            true
        } catch (e: Exception) {
            Log.e("AppRepository", "Error updating service featured status: ${e.message}", e)
            false
        }
    }

    suspend fun deleteService(service: Service): Boolean = withContext(Dispatchers.IO) {
        try {
            servicePackageDao.deletePackagesForService(service.id)
            serviceDao.deleteService(service)
            true
        } catch (e: Exception) {
            Log.e("AppRepository", "Error deleting service: ${e.message}", e)
            false
        }
    }

    // --- SERVICE PACKAGE METHODS ---
    fun getPackagesForService(serviceId: Int): Flow<List<ServicePackage>> = servicePackageDao.getPackagesForService(serviceId)
        .catch { e ->
            Log.e("AppRepository", "Error fetching packages for service $serviceId: ${e.message}", e)
            emit(emptyList())
        }
        .flowOn(Dispatchers.IO)

    suspend fun getPackageById(id: Int): ServicePackage? = withContext(Dispatchers.IO) {
        try {
            servicePackageDao.getPackageById(id)
        } catch (e: Exception) {
            Log.e("AppRepository", "Error fetching package $id: ${e.message}", e)
            null
        }
    }

    suspend fun insertPackage(pkg: ServicePackage): Boolean = withContext(Dispatchers.IO) {
        try {
            servicePackageDao.insertPackage(pkg)
            true
        } catch (e: Exception) {
            Log.e("AppRepository", "Error inserting package: ${e.message}", e)
            false
        }
    }

    // --- ORDER METHODS ---
    val allOrders: Flow<List<Order>> = orderDao.getAllOrders()
        .catch { e ->
            Log.e("AppRepository", "Failed to load all orders: ${e.message}", e)
            emit(emptyList())
        }
        .flowOn(Dispatchers.IO)

    fun getOrdersByCustomerId(customerId: Int): Flow<List<Order>> = orderDao.getOrdersByCustomerId(customerId)
        .catch { e ->
            Log.e("AppRepository", "Failed to load customer orders for $customerId: ${e.message}", e)
            emit(emptyList())
        }
        .flowOn(Dispatchers.IO)

    fun getOrdersBySellerId(sellerId: Int): Flow<List<Order>> = orderDao.getOrdersBySellerId(sellerId)
        .catch { e ->
            Log.e("AppRepository", "Failed to load seller orders for $sellerId: ${e.message}", e)
            emit(emptyList())
        }
        .flowOn(Dispatchers.IO)

    suspend fun getOrderById(id: Int): Order? = withContext(Dispatchers.IO) {
        try {
            orderDao.getOrderById(id)
        } catch (e: Exception) {
            Log.e("AppRepository", "Error fetching order $id: ${e.message}", e)
            null
        }
    }

    suspend fun insertOrder(order: Order): Int = withContext(Dispatchers.IO) {
        try {
            orderDao.insertOrder(order).toInt()
        } catch (e: Exception) {
            Log.e("AppRepository", "Error inserting order: ${e.message}", e)
            -1
        }
    }

    suspend fun updateOrder(order: Order): Boolean = withContext(Dispatchers.IO) {
        try {
            orderDao.updateOrder(order)
            true
        } catch (e: Exception) {
            Log.e("AppRepository", "Error updating order: ${e.message}", e)
            false
        }
    }

    suspend fun updateOrderStatus(orderId: Int, status: String): Boolean = withContext(Dispatchers.IO) {
        try {
            orderDao.updateOrderStatus(orderId, status)
            true
        } catch (e: Exception) {
            Log.e("AppRepository", "Error updating order status: ${e.message}", e)
            false
        }
    }

    // --- REVIEWS ---
    val allReviews: Flow<List<Review>> = reviewDao.getAllReviews()
        .catch { e ->
            Log.e("AppRepository", "Failed to load all reviews: ${e.message}", e)
            emit(emptyList())
        }
        .flowOn(Dispatchers.IO)

    fun getReviewsForService(serviceId: Int): Flow<List<Review>> = reviewDao.getReviewsForService(serviceId)
        .catch { e ->
            Log.e("AppRepository", "Error loading reviews for service $serviceId: ${e.message}", e)
            emit(emptyList())
        }
        .flowOn(Dispatchers.IO)

    fun getReviewsForSeller(sellerId: Int): Flow<List<Review>> = reviewDao.getReviewsForSeller(sellerId)
        .catch { e ->
            Log.e("AppRepository", "Error loading reviews for seller $sellerId: ${e.message}", e)
            emit(emptyList())
        }
        .flowOn(Dispatchers.IO)

    suspend fun insertReview(review: Review): Boolean = withContext(Dispatchers.IO) {
        try {
            reviewDao.insertReview(review)
            true
        } catch (e: Exception) {
            Log.e("AppRepository", "Error saving review: ${e.message}", e)
            false
        }
    }

    // --- WISHLIST ---
    fun getWishlistForUser(userId: Int): Flow<List<Wishlist>> = wishlistDao.getWishlistForUser(userId)
        .catch { e ->
            Log.e("AppRepository", "Error loading wishlist for $userId: ${e.message}", e)
            emit(emptyList())
        }
        .flowOn(Dispatchers.IO)

    suspend fun isWishlisted(userId: Int, serviceId: Int): Boolean = withContext(Dispatchers.IO) {
        try {
            wishlistDao.isWishlisted(userId, serviceId)
        } catch (e: Exception) {
            Log.e("AppRepository", "Error checking wishlist: ${e.message}", e)
            false
        }
    }

    suspend fun toggleWishlist(userId: Int, serviceId: Int): Boolean = withContext(Dispatchers.IO) {
        try {
            if (wishlistDao.isWishlisted(userId, serviceId)) {
                wishlistDao.removeWishlist(userId, serviceId)
            } else {
                wishlistDao.insertWishlist(Wishlist(userId = userId, serviceId = serviceId))
            }
            true
        } catch (e: Exception) {
            Log.e("AppRepository", "Error toggling wishlist: ${e.message}", e)
            false
        }
    }

    // --- NOTIFICATIONS ---
    fun getNotificationsForUser(userId: Int): Flow<List<Notification>> = notificationDao.getNotificationsForUser(userId)
        .catch { e ->
            Log.e("AppRepository", "Error loading notifications for $userId: ${e.message}", e)
            emit(emptyList())
        }
        .flowOn(Dispatchers.IO)

    suspend fun sendNotification(userId: Int, title: String, message: String, type: String = "info"): Boolean = withContext(Dispatchers.IO) {
        try {
            notificationDao.insertNotification(Notification(userId = userId, title = title, message = message, type = type))
            true
        } catch (e: Exception) {
            Log.e("AppRepository", "Error sending notification: ${e.message}", e)
            false
        }
    }

    suspend fun markNotificationsAsRead(userId: Int): Boolean = withContext(Dispatchers.IO) {
        try {
            notificationDao.markAllAsRead(userId)
            true
        } catch (e: Exception) {
            Log.e("AppRepository", "Error marking notifications as read: ${e.message}", e)
            false
        }
    }

    // --- MESSAGES ---
    fun getChatMessages(userId1: Int, userId2: Int): Flow<List<Message>> = messageDao.getChatMessages(userId1, userId2)
        .catch { e ->
            Log.e("AppRepository", "Error fetching chat messages: ${e.message}", e)
            emit(emptyList())
        }
        .flowOn(Dispatchers.IO)

    fun getActiveChatPartners(userId: Int): Flow<List<Int>> = messageDao.getActiveChatPartners(userId)
        .catch { e ->
            Log.e("AppRepository", "Error loading chat partners: ${e.message}", e)
            emit(emptyList())
        }
        .flowOn(Dispatchers.IO)

    suspend fun sendMessage(senderId: Int, receiverId: Int, text: String): Boolean = withContext(Dispatchers.IO) {
        try {
            messageDao.insertMessage(Message(senderId = senderId, receiverId = receiverId, messageText = text))
            true
        } catch (e: Exception) {
            Log.e("AppRepository", "Error sending message: ${e.message}", e)
            false
        }
    }

    // --- ACTIVITY LOGS ---
    val allLogs: Flow<List<ActivityLog>> = activityLogDao.getAllLogs()
        .catch { e ->
            Log.e("AppRepository", "Error loading activity logs: ${e.message}", e)
            emit(emptyList())
        }
        .flowOn(Dispatchers.IO)

    suspend fun addLog(actorName: String, action: String, entityType: String, entityId: Int): Boolean = withContext(Dispatchers.IO) {
        try {
            activityLogDao.insertLog(ActivityLog(actorName = actorName, action = action, entityType = entityType, entityId = entityId))
            true
        } catch (e: Exception) {
            Log.e("AppRepository", "Error adding log: ${e.message}", e)
            false
        }
    }

    // --- SETTINGS ---
    suspend fun getSetting(key: String): String? = withContext(Dispatchers.IO) {
        try {
            appSettingDao.getSetting(key)
        } catch (e: Exception) {
            Log.e("AppRepository", "Error fetching setting: ${e.message}", e)
            null
        }
    }

    suspend fun saveSetting(key: String, value: String): Boolean = withContext(Dispatchers.IO) {
        try {
            appSettingDao.insertSetting(AppSetting(key, value))
            true
        } catch (e: Exception) {
            Log.e("AppRepository", "Error saving setting: ${e.message}", e)
            false
        }
    }
}
