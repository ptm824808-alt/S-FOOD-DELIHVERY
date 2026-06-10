package com.example.data

import androidx.room.*

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val email: String,
    val phone: String,
    val role: String, // "CUSTOMER", "RESTAURANT", "DELIVERY", "ADMIN"
    val address: String,
    val walletBalance: Double = 0.0,
    val referralCode: String = "",
    val isBlocked: Boolean = false,
    val profilePhoto: String = ""
)

@Entity(tableName = "restaurants")
data class RestaurantEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val imageUrl: String,
    val rating: Double,
    val deliveryTime: Int, // minutes
    val distance: Double, // km
    val deliveryCharges: Double,
    val promotionalOffer: String,
    val FSSAINo: String = "",
    val GSTNo: String = "",
    val isVerified: Boolean = true,
    val isBlocked: Boolean = false,
    val category: String = "All"
)

@Entity(tableName = "menu_items")
data class MenuItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val restaurantId: Long,
    val name: String,
    val description: String,
    val price: Double,
    val category: String, // "Burgers", "Pizzas", "Biryanis", "Desserts", "Chinese"
    val imageUrl: String,
    val isAvailable: Boolean = true,
    val hasVariants: Boolean = false,
    val addOnsJson: String = "[]" // JSON string of add-ons
)

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val userId: Long,
    val restaurantId: Long,
    val driverId: Long? = null,
    val status: String, // "PENDING", "ACCEPTED", "PREPARING", "READY", "PICKED_UP", "DELIVERED", "REJECTED"
    val itemsJson: String, // JSON array of items: [{itemId, name, price, quantity}]
    val totalAmount: Double,
    val deliveryFee: Double,
    val tipAmount: Double = 0.0,
    val couponCode: String = "",
    val deliveryAddress: String,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    
    // Live Delivery Tracking Parameters
    val currentLat: Float = 0f,
    val currentLng: Float = 0f,
    val routeProgress: Float = 0.0f, // 0.0 to 1.0 (for simulation screen)

    // Ratings
    val foodRating: Float = 0f,
    val resRating: Float = 0f,
    val driverRating: Float = 0f,
    val reviewText: String = ""
)

@Entity(tableName = "coupons")
data class CouponEntity(
    @PrimaryKey val code: String,
    val description: String,
    val discountPercent: Double,
    val maxDiscount: Double,
    val minOrderAmount: Double,
    val isActive: Boolean = true
)
