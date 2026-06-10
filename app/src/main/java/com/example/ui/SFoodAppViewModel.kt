package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ai.GeminiAssistant
import com.example.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class SFoodAppViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application, viewModelScope)
    private val repository = FoodRepository(database)

    // --- Active User Roles ---
    val currentRole = MutableStateFlow("CUSTOMER") // "CUSTOMER", "RESTAURANT", "DELIVERY", "ADMIN"
    val loggedInUserId = MutableStateFlow<Long>(1) // defaults to Amit (Customer)

    // Observe active user profile dynamically
    val currentUser = loggedInUserId.flatMapLatest { id ->
        repository.getUserByIdFlow(id)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // --- Customer Navigation state ---
    val currentSelectedRestaurantId = MutableStateFlow<Long?>(null)
    val currentSearchQuery = MutableStateFlow("")
    val activeCategory = MutableStateFlow("All")

    // --- Cart Management ---
    // Key: MenuItemEntity (ID), Value: Quantity
    private val _cart = MutableStateFlow<Map<MenuItemEntity, Int>>(emptyMap())
    val cart: StateFlow<Map<MenuItemEntity, Int>> = _cart.asStateFlow()

    val currentCouponCode = MutableStateFlow("")
    val appliedCoupon = MutableStateFlow<CouponEntity?>(null)
    val tipAmount = MutableStateFlow(20.0) // default delivery tip

    // --- Reactive Database Queries ---
    val restaurants = repository.getAllRestaurantsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeSelectedRestaurant = currentSelectedRestaurantId.flatMapLatest { id ->
        flow {
            if (id != null) {
                emit(repository.getRestaurantById(id))
            } else {
                emit(null)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val menuItemsForActiveRestaurant = currentSelectedRestaurantId.flatMapLatest { id ->
        if (id != null) {
            repository.getMenuItemsForRestaurantFlow(id)
        } else {
            flowOf(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val activeCoupons = repository.getActiveCouponsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All Orders for Super Admin
    val allOrders = repository.getAllOrdersFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Filtered orders for active customer
    val customerOrders = loggedInUserId.flatMapLatest { userId ->
        repository.getOrdersForUserFlow(userId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Orders for active restaurant ( राजेश coordinates restaurant ID 1 )
    val restaurantOrders = repository.getOrdersForRestaurantFlow(1)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Orders available or assigned to delivery partner ( Rahul, ID 3 )
    val deliveryOrders = loggedInUserId.flatMapLatest { driverId ->
        repository.getOrdersAvailableOrAssignedToDriverFlow(driverId)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // All registered users for Admin panel
    val allUsersList = repository.getAllUsersFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- Live Event System (Notifications) ---
    private val _notifications = MutableStateFlow<List<String>>(emptyList())
    val notifications: StateFlow<List<String>> = _notifications.asStateFlow()

    // --- AI Chatbot States ---
    val chatInput = MutableStateFlow("")
    val aiChatHistory = MutableStateFlow<List<Pair<String, Boolean>>>(listOf(
        Pair("Hello! I am your S.FOOD AI Dining Pilot. Ask me for recommendations, diet guides, or pairing suggestions! ✨ (Hai Na Good)", false)
    ))
    val isAiLoading = MutableStateFlow(false)

    // --- Simulation Tracking Job map ---
    private val activeSimulations = mutableMapOf<Long, Job>()

    init {
        // Automatically push starter tips
        addNotification("Welcome to S.FOOD AND CO.! Tap any dashboard to explore roles.")
    }

    // --- Role Swapping Operations ---
    fun setRole(role: String) {
        currentRole.value = role
        when (role) {
            "CUSTOMER" -> loggedInUserId.value = 1
            "RESTAURANT" -> loggedInUserId.value = 2
            "DELIVERY" -> loggedInUserId.value = 3
            "ADMIN" -> loggedInUserId.value = 4
        }
        addNotification("Swapped context to $role view.")
    }

    fun addNotification(message: String) {
        _notifications.update { listOf(message) + it.take(8) }
    }

    // --- Cart Actions ---
    fun addToCart(item: MenuItemEntity) {
        _cart.update { current ->
            val count = current[item] ?: 0
            current + (item to (count + 1))
        }
    }

    fun removeFromCart(item: MenuItemEntity) {
        _cart.update { current ->
            val count = current[item] ?: 0
            if (count <= 1) {
                current.filterKeys { it.id != item.id }
            } else {
                current + (item to (count - 1))
            }
        }
    }

    fun clearCart() {
        _cart.value = emptyMap()
        currentCouponCode.value = ""
        appliedCoupon.value = null
    }

    fun applyCoupon(code: String): String {
        var status = "Invalid Coupon Code"
        viewModelScope.launch(Dispatchers.IO) {
            val coupon = repository.getCouponByCode(code.uppercase())
            if (coupon != null && coupon.isActive) {
                val subtotal = getCartSubtotal()
                if (subtotal >= coupon.minOrderAmount) {
                    appliedCoupon.value = coupon
                    currentCouponCode.value = code.uppercase()
                    addNotification("Coupon '${coupon.code}' applied successfully!")
                    status = "Success"
                } else {
                    status = "Minimum order of ₹${coupon.minOrderAmount} required."
                }
            }
        }
        return status
    }

    fun getCartSubtotal(): Double {
        return _cart.value.entries.sumOf { it.key.price * it.value }
    }

    fun getCartDiscount(): Double {
        val coupon = appliedCoupon.value ?: return 0.0
        val subtotal = getCartSubtotal()
        val discount = subtotal * (coupon.discountPercent / 100.0)
        return kotlin.math.min(discount, coupon.maxDiscount)
    }

    fun getCartTotal(): Double {
        val subtotal = getCartSubtotal()
        val delivery = activeSelectedRestaurant.value?.deliveryCharges ?: 0.0
        val discount = getCartDiscount()
        val tip = tipAmount.value
        return kotlin.math.max(subtotal + delivery + tip - discount, 0.0)
    }

    // --- Order Checkout Operations ---
    fun checkoutOrder(notes: String) {
        val customer = currentUser.value ?: return
        val res = activeSelectedRestaurant.value ?: return
        val cartItems = _cart.value
        if (cartItems.isEmpty()) return

        val itemsJsonString = StringBuilder("[")
        cartItems.entries.forEachIndexed { idx, entry ->
            itemsJsonString.append(
                "{\"itemId\":${entry.key.id},\"name\":\"${entry.key.name}\",\"price\":${entry.key.price},\"quantity\":${entry.value}}"
            )
            if (idx < cartItems.size - 1) itemsJsonString.append(",")
        }
        itemsJsonString.append("]")

        val totalAmount = getCartTotal()
        val subtotalAmount = getCartSubtotal()
        val deliveryFee = res.deliveryCharges

        viewModelScope.launch(Dispatchers.IO) {
            // Deduct from wallet if possible
            if (customer.walletBalance >= totalAmount) {
                val updatedCustomer = customer.copy(walletBalance = customer.walletBalance - totalAmount)
                repository.updateUser(updatedCustomer)
                addNotification("Paid ₹${String.format("%.2f", totalAmount)} via Walllet securely!")
            } else {
                addNotification("Paid ₹${String.format("%.2f", totalAmount)} COD / Card Simulation.")
            }

            val order = OrderEntity(
                userId = customer.id,
                restaurantId = res.id,
                status = "PENDING",
                itemsJson = itemsJsonString.toString(),
                totalAmount = totalAmount,
                deliveryFee = deliveryFee,
                tipAmount = tipAmount.value,
                couponCode = currentCouponCode.value,
                deliveryAddress = customer.address,
                notes = notes
            )
            repository.insertOrder(order)
            addNotification("Order submitted successfully to Saffron Restaurant Team!")
            
            // Generate automatic referral incentive chance
            if (subtotalAmount > 300) {
                val reward = 15.00
                val updatedWithReward = customer.copy(walletBalance = customer.walletBalance + reward)
                repository.updateUser(updatedWithReward)
                addNotification("Congratulations! You earned ₹15 Cashback loyalty cashback reward.")
            }

            clearCart()
            currentSelectedRestaurantId.value = null
        }
    }

    // --- Restaurant Order Actions ---
    fun updateOrderStatus(orderId: Long, status: String) {
        viewModelScope.launch(Dispatchers.IO) {
            repository.updateOrderStatus(orderId, status)
            addNotification("Saffron Restaurant marked Order #$orderId as $status!")
        }
    }

    // --- Delivery Partner Order Actions ---
    fun acceptDelivery(orderId: Long) {
        val driver = currentUser.value ?: return
        viewModelScope.launch(Dispatchers.IO) {
            repository.assignDriverToOrder(orderId, driver.id, "PICKED_UP")
            addNotification("Delivery Partner Rahul accepted Delivery #$orderId!")
            simulateLiveGPSDelivery(orderId)
        }
    }

    fun completeDelivery(orderId: Long) {
        viewModelScope.launch(Dispatchers.IO) {
            val order = repository.getOrderById(orderId) ?: return@launch
            val driver = repository.getUserById(3) // Rahul the driver
            val admin = repository.getUserById(4) // Admin HQ

            // Update order status
            repository.updateOrderStatus(orderId, "DELIVERED")

            // 15% system commission model
            val systemCommission = order.totalAmount * 0.15
            val driverEarning = order.deliveryFee + order.tipAmount + 40.0 // Base wage pay

            if (driver != null) {
                repository.updateUser(driver.copy(walletBalance = driver.walletBalance + driverEarning))
                addNotification("Driver Rahul earned ₹$driverEarning for Order #$orderId!")
            }
            if (admin != null) {
                repository.updateUser(admin.copy(walletBalance = admin.walletBalance + systemCommission))
            }
            
            addNotification("Order #$orderId delivered successfully (Hai Na Good)! 🎉")
            activeSimulations[orderId]?.cancel()
            activeSimulations.remove(orderId)
        }
    }

    // --- Live Real-Time GPS simulation ---
    private fun simulateLiveGPSDelivery(orderId: Long) {
        // Cancel if any previous simulation is running on this order
        activeSimulations[orderId]?.cancel()

        activeSimulations[orderId] = viewModelScope.launch(Dispatchers.IO) {
            var progress = 0.0f
            val baseLat = 12.9716f
            val baseLng = 77.5946f

            while (progress < 1.0f) {
                delay(3000)
                progress += 0.2f
                val currentLat = baseLat + (progress * 0.015f)
                val currentLng = baseLng + (progress * 0.012f)
                
                repository.updateOrderDeliveryCoordinates(
                    orderId = orderId,
                    lat = currentLat,
                    lng = currentLng,
                    progress = progress
                )
                
                addNotification("Order #$orderId is on the move! Progress: ${(progress * 100).toInt()}%")
            }
            // Once progress reaches 1.0, wait a few seconds and auto-notified complete
            delay(2000)
            addNotification("Order #$orderId delivery driver is outside the door! Reached delivery address safely.")
        }
    }

    // --- User Management (Block/Verify) ---
    fun toggleUserBlockedStatus(userId: Long, block: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val user = repository.getUserById(userId)
            if (user != null) {
                repository.updateUser(user.copy(isBlocked = block))
                addNotification("Admin ${if (block) "Blocked" else "Unblocked"} User ${user.name}.")
            }
        }
    }

    fun toggleRestaurantBlockedStatus(restaurantId: Long, block: Boolean) {
        viewModelScope.launch(Dispatchers.IO) {
            val res = repository.getRestaurantById(restaurantId)
            if (res != null) {
                repository.updateRestaurant(res.copy(isBlocked = block))
                addNotification("Admin ${if (block) "Blocked" else "Unblocked"} Restaurant ${res.name}.")
            }
        }
    }

    fun addCustomCoupon(code: String, discount: Double, minBuy: Double) {
        viewModelScope.launch(Dispatchers.IO) {
            val coupon = CouponEntity(
                code = code.uppercase(),
                description = "Custom Admin Coupon - Flat $discount% Off",
                discountPercent = discount,
                maxDiscount = 120.0,
                minOrderAmount = minBuy
            )
            repository.insertCoupon(coupon)
            addNotification("Admin configured new Promo Campaign [${code.uppercase()}]!")
        }
    }

    fun setOrderMetricsRating(orderId: Long, rating: Float, review: String) {
        viewModelScope.launch(Dispatchers.IO) {
            val order = repository.getOrderById(orderId)
            if (order != null) {
                repository.updateOrder(order.copy(foodRating = rating, resRating = rating, reviewText = review))
                addNotification("Customer submitted feedback: Speed/Food Rated $rating★")
            }
        }
    }

    // --- AI Chatbot Interface ---
    fun sendChatMessage() {
        val query = chatInput.value
        if (query.isBlank()) return

        aiChatHistory.update { it + Pair(query, true) }
        chatInput.value = ""
        isAiLoading.value = true

        viewModelScope.launch {
            val systemIns = "You are the smart food recommender, ordering pilot, and kitchen dining guide of S.FOOD AND CO. (tagline: Hai Na Good). Recommending deep-flavored Biryanis, juicy burgers, special Pizzas, desserts, or Chinese wok boxes. Be friendly, energetic, and highly specialized."
            val response = GeminiAssistant.generateAIResponse(query, systemIns)
            aiChatHistory.update { it + Pair(response, false) }
            isAiLoading.value = false
        }
    }
}
