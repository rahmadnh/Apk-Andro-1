package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class User(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val username: String,
    val email: String,
    val passwordHash: String,
    val phone: String,
    val role: String, // "customer", "seller", "admin"
    val avatarUrl: String,
    val isActive: Boolean = true,
    val lastLoginAt: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "seller_profiles")
data class SellerProfile(
    @PrimaryKey val userId: Int,
    val storeName: String,
    val slug: String,
    val logoUrl: String,
    val bannerUrl: String,
    val shortDescription: String,
    val fullDescription: String,
    val ratingAvg: Float = 0.0f,
    val totalReviews: Int = 0,
    val totalOrders: Int = 0,
    val responseTimeText: String = "1 Jam",
    val isVerified: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "categories")
data class Category(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val slug: String,
    val iconName: String, // lucide icon name representation
    val description: String,
    val isActive: Boolean = true,
    val sortOrder: Int = 0
)

@Entity(tableName = "services")
data class Service(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val sellerId: Int,
    val categoryId: Int,
    val title: String,
    val slug: String,
    val shortDescription: String,
    val description: String,
    val thumbnailUrl: String,
    val status: String = "approved", // "pending", "approved", "rejected", "hidden"
    val isFeatured: Boolean = false,
    val averageRating: Float = 0.0f,
    val totalReviews: Int = 0,
    val totalOrders: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "service_packages")
data class ServicePackage(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val serviceId: Int,
    val packageType: String, // "basic", "standard", "premium"
    val name: String,
    val description: String,
    val price: Double,
    val deliveryDays: Int,
    val revisionCount: Int,
    val features: String // Pipe-separated string of features
)

@Entity(tableName = "orders")
data class Order(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orderNumber: String,
    val customerId: Int,
    val sellerId: Int,
    val serviceId: Int,
    val servicePackageId: Int,
    val packageType: String, // "basic", "standard", "premium"
    val status: String, // "pending", "awaiting_confirmation", "in_progress", "revision_requested", "delivered", "completed", "canceled", "disputed"
    val totalAmount: Double,
    val note: String,
    val deadline: Long,
    val briefText: String,
    val briefFileUrl: String = "",
    val deliverableText: String = "",
    val deliverableFileUrl: String = "",
    val revisionCount: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "reviews")
data class Review(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val orderId: Int,
    val serviceId: Int,
    val customerId: Int,
    val sellerId: Int,
    val rating: Int,
    val comment: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "wishlist")
data class Wishlist(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val serviceId: Int
)

@Entity(tableName = "notifications")
data class Notification(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val userId: Int,
    val title: String,
    val message: String,
    val type: String, // "info", "order_status", "chat", "system"
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "messages")
data class Message(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val senderId: Int,
    val receiverId: Int,
    val messageText: String,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "activity_logs")
data class ActivityLog(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val actorName: String,
    val action: String,
    val entityType: String,
    val entityId: Int,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "app_settings")
data class AppSetting(
    @PrimaryKey val key: String,
    val value: String
)
