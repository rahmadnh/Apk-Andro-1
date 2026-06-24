package com.example.data.dao

import androidx.room.*
import com.example.data.model.*
import kotlinx.coroutines.flow.Flow

@Dao
interface UserDao {
    @Query("SELECT * FROM users ORDER BY createdAt DESC")
    fun getAllUsers(): Flow<List<User>>

    @Query("SELECT * FROM users WHERE id = :id")
    suspend fun getUserById(id: Int): User?

    @Query("SELECT * FROM users WHERE email = :email LIMIT 1")
    suspend fun getUserByEmail(email: String): User?

    @Query("SELECT * FROM users WHERE username = :username LIMIT 1")
    suspend fun getUserByUsername(username: String): User?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUser(user: User): Long

    @Update
    suspend fun updateUser(user: User)

    @Query("UPDATE users SET isActive = :isActive WHERE id = :userId")
    suspend fun updateUserStatus(userId: Int, isActive: Boolean)
}

@Dao
interface SellerDao {
    @Query("SELECT * FROM seller_profiles WHERE userId = :userId")
    suspend fun getProfileByUserId(userId: Int): SellerProfile?

    @Query("SELECT * FROM seller_profiles")
    fun getAllSellers(): Flow<List<SellerProfile>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: SellerProfile)

    @Update
    suspend fun updateProfile(profile: SellerProfile)

    @Query("UPDATE seller_profiles SET isVerified = :isVerified WHERE userId = :userId")
    suspend fun updateSellerVerification(userId: Int, isVerified: Boolean)

    @Query("UPDATE seller_profiles SET ratingAvg = :ratingAvg, totalReviews = :totalReviews WHERE userId = :userId")
    suspend fun updateSellerRating(userId: Int, ratingAvg: Float, totalReviews: Int)

    @Query("UPDATE seller_profiles SET totalOrders = :totalOrders WHERE userId = :userId")
    suspend fun updateSellerOrdersCount(userId: Int, totalOrders: Int)
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM categories ORDER BY sortOrder ASC")
    fun getAllCategories(): Flow<List<Category>>

    @Query("SELECT * FROM categories WHERE isActive = 1 ORDER BY sortOrder ASC")
    fun getActiveCategories(): Flow<List<Category>>

    @Query("SELECT * FROM categories WHERE id = :id")
    suspend fun getCategoryById(id: Int): Category?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCategory(category: Category)

    @Update
    suspend fun updateCategory(category: Category)

    @Delete
    suspend fun deleteCategory(category: Category)
}

@Dao
interface ServiceDao {
    @Query("SELECT * FROM services ORDER BY createdAt DESC")
    fun getAllServices(): Flow<List<Service>>

    @Query("SELECT * FROM services WHERE status = 'approved' ORDER BY createdAt DESC")
    fun getApprovedServices(): Flow<List<Service>>

    @Query("SELECT * FROM services WHERE isFeatured = 1 AND status = 'approved'")
    fun getFeaturedServices(): Flow<List<Service>>

    @Query("SELECT * FROM services WHERE id = :id")
    suspend fun getServiceById(id: Int): Service?

    @Query("SELECT * FROM services WHERE categoryId = :categoryId AND status = 'approved'")
    fun getServicesByCategoryId(categoryId: Int): Flow<List<Service>>

    @Query("SELECT * FROM services WHERE sellerId = :sellerId")
    fun getServicesBySellerId(sellerId: Int): Flow<List<Service>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertService(service: Service): Long

    @Update
    suspend fun updateService(service: Service)

    @Query("UPDATE services SET status = :status WHERE id = :serviceId")
    suspend fun updateServiceStatus(serviceId: Int, status: String)

    @Query("UPDATE services SET isFeatured = :isFeatured WHERE id = :serviceId")
    suspend fun updateServiceFeatured(serviceId: Int, isFeatured: Boolean)

    @Delete
    suspend fun deleteService(service: Service)
}

@Dao
interface ServicePackageDao {
    @Query("SELECT * FROM service_packages WHERE serviceId = :serviceId")
    fun getPackagesForService(serviceId: Int): Flow<List<ServicePackage>>

    @Query("SELECT * FROM service_packages WHERE serviceId = :serviceId")
    suspend fun getPackagesForServiceSync(serviceId: Int): List<ServicePackage>

    @Query("SELECT * FROM service_packages WHERE id = :id")
    suspend fun getPackageById(id: Int): ServicePackage?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPackage(pkg: ServicePackage)

    @Update
    suspend fun updatePackage(pkg: ServicePackage)

    @Query("DELETE FROM service_packages WHERE serviceId = :serviceId")
    suspend fun deletePackagesForService(serviceId: Int)
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun getAllOrders(): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE customerId = :customerId ORDER BY createdAt DESC")
    fun getOrdersByCustomerId(customerId: Int): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE sellerId = :sellerId ORDER BY createdAt DESC")
    fun getOrdersBySellerId(sellerId: Int): Flow<List<Order>>

    @Query("SELECT * FROM orders WHERE id = :id")
    suspend fun getOrderById(id: Int): Order?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrder(order: Order): Long

    @Update
    suspend fun updateOrder(order: Order)

    @Query("UPDATE orders SET status = :status, updatedAt = :updatedAt WHERE id = :orderId")
    suspend fun updateOrderStatus(orderId: Int, status: String, updatedAt: Long = System.currentTimeMillis())
}

@Dao
interface ReviewDao {
    @Query("SELECT * FROM reviews ORDER BY createdAt DESC")
    fun getAllReviews(): Flow<List<Review>>

    @Query("SELECT * FROM reviews WHERE serviceId = :serviceId ORDER BY createdAt DESC")
    fun getReviewsForService(serviceId: Int): Flow<List<Review>>

    @Query("SELECT * FROM reviews WHERE sellerId = :sellerId ORDER BY createdAt DESC")
    fun getReviewsForSeller(sellerId: Int): Flow<List<Review>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: Review)

    @Delete
    suspend fun deleteReview(review: Review)
}

@Dao
interface WishlistDao {
    @Query("SELECT * FROM wishlist WHERE userId = :userId")
    fun getWishlistForUser(userId: Int): Flow<List<Wishlist>>

    @Query("SELECT EXISTS(SELECT 1 FROM wishlist WHERE userId = :userId AND serviceId = :serviceId)")
    suspend fun isWishlisted(userId: Int, serviceId: Int): Boolean

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWishlist(wishlist: Wishlist)

    @Query("DELETE FROM wishlist WHERE userId = :userId AND serviceId = :serviceId")
    suspend fun removeWishlist(userId: Int, serviceId: Int)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications WHERE userId = :userId ORDER BY createdAt DESC")
    fun getNotificationsForUser(userId: Int): Flow<List<Notification>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: Notification)

    @Query("UPDATE notifications SET isRead = 1 WHERE userId = :userId")
    suspend fun markAllAsRead(userId: Int)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :notificationId")
    suspend fun markAsRead(notificationId: Int)
}

@Dao
interface MessageDao {
    @Query("SELECT * FROM messages WHERE (senderId = :userId1 AND receiverId = :userId2) OR (senderId = :userId2 AND receiverId = :userId1) ORDER BY createdAt ASC")
    fun getChatMessages(userId1: Int, userId2: Int): Flow<List<Message>>

    @Query("SELECT DISTINCT senderId FROM messages WHERE receiverId = :userId UNION SELECT DISTINCT receiverId FROM messages WHERE senderId = :userId")
    fun getActiveChatPartners(userId: Int): Flow<List<Int>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: Message)
}

@Dao
interface ActivityLogDao {
    @Query("SELECT * FROM activity_logs ORDER BY createdAt DESC LIMIT 100")
    fun getAllLogs(): Flow<List<ActivityLog>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: ActivityLog)
}

@Dao
interface AppSettingDao {
    @Query("SELECT value FROM app_settings WHERE `key` = :key LIMIT 1")
    suspend fun getSetting(key: String): String?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSetting(setting: AppSetting)
}
