package com.example.data

import kotlinx.coroutines.flow.Flow

class FoodRepository(private val db: AppDatabase) {
    private val userDao = db.userDao()
    private val resDao = db.restaurantDao()
    private val menuDao = db.menuItemDao()
    private val orderDao = db.orderDao()
    private val couponDao = db.couponDao()

    // --- User Operations ---
    suspend fun getUserByEmail(email: String): UserEntity? = userDao.getUserByEmail(email)
    fun getUserByIdFlow(id: Long): Flow<UserEntity?> = userDao.getUserByIdFlow(id)
    suspend fun getUserById(id: Long): UserEntity? = userDao.getUserById(id)
    suspend fun insertUser(user: UserEntity): Long = userDao.insertUser(user)
    suspend fun updateUser(user: UserEntity) = userDao.updateUser(user)
    fun getAllUsersFlow(): Flow<List<UserEntity>> = userDao.getAllUsersFlow()

    // --- Restaurant Operations ---
    fun getAllRestaurantsFlow(): Flow<List<RestaurantEntity>> = resDao.getAllRestaurantsFlow()
    suspend fun getRestaurantById(id: Long): RestaurantEntity? = resDao.getRestaurantById(id)
    suspend fun insertRestaurant(restaurant: RestaurantEntity): Long = resDao.insertRestaurant(restaurant)
    suspend fun updateRestaurant(restaurant: RestaurantEntity) = resDao.updateRestaurant(restaurant)

    // --- Menu Item Operations ---
    fun getMenuItemsForRestaurantFlow(restaurantId: Long): Flow<List<MenuItemEntity>> = menuDao.getMenuItemsForRestaurantFlow(restaurantId)
    suspend fun getMenuItemsForRestaurant(restaurantId: Long): List<MenuItemEntity> = menuDao.getMenuItemsForRestaurant(restaurantId)
    suspend fun insertMenuItem(item: MenuItemEntity): Long = menuDao.insertMenuItem(item)
    suspend fun deleteMenuItem(item: MenuItemEntity) = menuDao.deleteMenuItem(item)
    suspend fun updateMenuItem(item: MenuItemEntity) = menuDao.updateMenuItem(item)

    // --- Order Operations ---
    fun getAllOrdersFlow(): Flow<List<OrderEntity>> = orderDao.getAllOrdersFlow()
    fun getOrdersForUserFlow(userId: Long): Flow<List<OrderEntity>> = orderDao.getOrdersForUserFlow(userId)
    fun getOrdersForRestaurantFlow(restaurantId: Long): Flow<List<OrderEntity>> = orderDao.getOrdersForRestaurantFlow(restaurantId)
    fun getOrdersAvailableOrAssignedToDriverFlow(driverId: Long): Flow<List<OrderEntity>> = orderDao.getOrdersAvailableOrAssignedToDriverFlow(driverId)
    suspend fun getOrderById(id: Long): OrderEntity? = orderDao.getOrderById(id)
    fun getOrderByIdFlow(id: Long): Flow<OrderEntity?> = orderDao.getOrderByIdFlow(id)
    suspend fun insertOrder(order: OrderEntity): Long = orderDao.insertOrder(order)
    suspend fun updateOrder(order: OrderEntity) = orderDao.updateOrder(order)
    suspend fun updateOrderStatus(orderId: Long, status: String) = orderDao.updateOrderStatus(orderId, status)
    suspend fun assignDriverToOrder(orderId: Long, driverId: Long, status: String) = orderDao.assignDriverToOrder(orderId, driverId, status)
    suspend fun updateOrderDeliveryCoordinates(orderId: Long, lat: Float, lng: Float, progress: Float) = orderDao.updateOrderDeliveryCoordinates(orderId, lat, lng, progress)

    // --- Coupon Operations ---
    fun getActiveCouponsFlow(): Flow<List<CouponEntity>> = couponDao.getActiveCouponsFlow()
    suspend fun getCouponByCode(code: String): CouponEntity? = couponDao.getCouponByCode(code)
    suspend fun insertCoupon(coupon: CouponEntity) = couponDao.insertCoupon(coupon)
}
