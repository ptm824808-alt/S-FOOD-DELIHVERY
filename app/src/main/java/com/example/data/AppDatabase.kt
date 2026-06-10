package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [
        UserEntity::class,
        RestaurantEntity::class,
        MenuItemEntity::class,
        OrderEntity::class,
        CouponEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun restaurantDao(): RestaurantDao
    abstract fun menuItemDao(): MenuItemDao
    abstract fun orderDao(): OrderDao
    abstract fun couponDao(): CouponDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "s_food_co_database"
                )
                .addCallback(DatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class DatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    populateDefaultData(database)
                }
            }
        }

        private suspend fun populateDefaultData(db: AppDatabase) {
            val userDao = db.userDao()
            val resDao = db.restaurantDao()
            val menuDao = db.menuItemDao()
            val couponDao = db.couponDao()

            // 1. Populate Default Users (Demos and Testing Role Credentials)
            userDao.insertUser(UserEntity(
                id = 1,
                name = "Amit Sharma (Customer)",
                email = "customer@sfood.com",
                phone = "9876543210",
                role = "CUSTOMER",
                address = "Flat 102, Green Glen Layout, Bangalore",
                walletBalance = 550.00,
                referralCode = "AMITS9876"
            ))

            userDao.insertUser(UserEntity(
                id = 2,
                name = "Chef Rajesh (Restaurant)",
                email = "restaurant@sfood.com",
                phone = "9876123450",
                role = "RESTAURANT",
                address = "12, Saffron Heights, Bangalore",
                walletBalance = 0.00,
                referralCode = "CHEFRA123"
            ))

            userDao.insertUser(UserEntity(
                id = 3,
                name = "Rahul Express (Delivery)",
                email = "delivery@sfood.com",
                phone = "9812345670",
                role = "DELIVERY",
                address = "Delivery Office Main Rd, Bangalore",
                walletBalance = 120.00,
                referralCode = "RAHULDEL9"
            ))

            userDao.insertUser(UserEntity(
                id = 4,
                name = "Super Admin Team",
                email = "admin@sfood.com",
                phone = "9999999999",
                role = "ADMIN",
                address = "HQ S.FOOD AND CO. Block 4, Tech Park",
                walletBalance = 5000.00,
                referralCode = "SFOODHQ"
            ))

            // 2. Populate Premium Restaurants
            val res1Id = resDao.insertRestaurant(RestaurantEntity(
                id = 1,
                name = "Saffron Palace (Indian & Biryani)",
                imageUrl = "https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?w=500&q=80",
                rating = 4.8,
                deliveryTime = 25,
                distance = 1.2,
                deliveryCharges = 20.0,
                promotionalOffer = "50% OFF up to ₹100 | Use: HAINAGOOD",
                FSSAINo = "FSSAI-12224009000181",
                GSTNo = "GSTIN29AABCS8891P1ZX",
                category = "Biryanis"
            ))

            val res2Id = resDao.insertRestaurant(RestaurantEntity(
                id = 2,
                name = "Burger Craft & Co. (American Fast Food)",
                imageUrl = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=500&q=80",
                rating = 4.6,
                deliveryTime = 18,
                distance = 2.4,
                deliveryCharges = 25.0,
                promotionalOffer = "Buy 1 Get 1 on Craft Classic",
                FSSAINo = "FSSAI-12214002000592",
                GSTNo = "GSTIN29AAGBB1201K1ZV",
                category = "Burgers"
            ))

            val res3Id = resDao.insertRestaurant(RestaurantEntity(
                id = 3,
                name = "The Neapolitan Pizzeria",
                imageUrl = "https://images.unsplash.com/photo-1513104890138-7c749659a591?w=500&q=80",
                rating = 4.5,
                deliveryTime = 30,
                distance = 3.5,
                deliveryCharges = 30.0,
                promotionalOffer = "₹100 Flat discount | Use: SFOOD100",
                FSSAINo = "FSSAI-12223004000302",
                GSTNo = "GSTIN29AACKM3342D1ZZ",
                category = "Pizzas"
            ))

            val res4Id = resDao.insertRestaurant(RestaurantEntity(
                id = 4,
                name = "Sweet Tooth Patisserie (Desserts & Cakes)",
                imageUrl = "https://images.unsplash.com/photo-1578985545062-69928b1d9587?w=500&q=80",
                rating = 4.9,
                deliveryTime = 15,
                distance = 0.8,
                deliveryCharges = 15.0,
                promotionalOffer = "Free Cupcake with orders above ₹300",
                FSSAINo = "FSSAI-12224011000673",
                GSTNo = "GSTIN29AAFFS1234F1ZN",
                category = "Desserts"
            ))

            val res5Id = resDao.insertRestaurant(RestaurantEntity(
                id = 5,
                name = "Dragon Wok (Chinese & Noodles)",
                imageUrl = "https://images.unsplash.com/photo-1525755662778-989d0524087e?w=500&q=80",
                rating = 4.4,
                deliveryTime = 22,
                distance = 4.1,
                deliveryCharges = 35.0,
                promotionalOffer = "15% OFF on Golden Wok Bowls",
                FSSAINo = "FSSAI-12223008000495",
                GSTNo = "GSTIN29AAQQD9041M1ZY",
                category = "Chinese"
            ))

            // 3. Populate Menu Items
            db.menuItemDao().insertMenuItems(listOf(
                // Saffron Palace Items
                MenuItemEntity(restaurantId = res1Id, name = "Premium Hyderabadi Chicken Biryani", description = "Slow cooked with fragrant basmati, saffron, and tender chicken chunks served with Raita.", price = 280.0, category = "Biryanis", imageUrl = "https://images.unsplash.com/photo-1563379091339-03b21ab4a4f8?w=500&q=80"),
                MenuItemEntity(restaurantId = res1Id, name = "Nizami Mutton Dum Biryani", description = "Rich layers of slow-braised spices and melt-in-the-mouth mutton pieces infused with spice.", price = 350.0, category = "Biryanis", imageUrl = "https://images.unsplash.com/photo-1633945274405-b6c8069047b0?w=500&q=80"),
                MenuItemEntity(restaurantId = res1Id, name = "Butter Chicken (Boneless)", description = "Smoky tandoori chicken cooked in a smooth, creamy tomato and butter gravy.", price = 310.0, category = "Indian", imageUrl = "https://images.unsplash.com/photo-1603894584373-5ac82b2ae398?w=500&q=80"),
                MenuItemEntity(restaurantId = res1Id, name = "Garlic Butter Naan", description = "Freshly baked clay oven flatbread layered with premium garlic butter.", price = 60.0, category = "Indian", imageUrl = "https://images.unsplash.com/photo-1601050690597-df056fb4ce78?w=500&q=80"),

                // Burger Craft Items
                MenuItemEntity(restaurantId = res2Id, name = "Cheesy Craft Beast Burger", description = "Double smashed beef/chicken patty loaded with vintage cheddar, caramel onions, secret sauce.", price = 220.0, category = "Burgers", imageUrl = "https://images.unsplash.com/photo-1568901346375-23c9450c58cd?w=500&q=80"),
                MenuItemEntity(restaurantId = res2Id, name = "Crunchy Sriracha Crispy Chicken Burger", description = "Panko crust chicken breast tossed in fiery sriracha mayo, crisp iceberg lettuce.", price = 180.0, category = "Burgers", imageUrl = "https://images.unsplash.com/photo-1625813506062-0aeb1d7a094b?w=500&q=80"),
                MenuItemEntity(restaurantId = res2Id, name = "Smoked BBQ Onion Ring Burger", description = "Spiced bean patty with dynamic BBQ infusion, extra cheese, nested fried onion rings.", price = 160.0, category = "Burgers", imageUrl = "https://images.unsplash.com/photo-1586190848861-99aa4a171e90?w=500&q=80"),
                MenuItemEntity(restaurantId = res2Id, name = "Salt & Pepper Loaded Peri-Peri Fries", description = "Golden long potato fries showered in peri peri dust, loaded with cheese dip.", price = 110.0, category = "Burgers", imageUrl = "https://images.unsplash.com/photo-1573080496219-bb080dd4f877?w=500&q=80"),

                // Pizzeria Items
                MenuItemEntity(restaurantId = res3Id, name = "Margherita Speciale Pizza", description = "San Marzano tomatoes, fresh buffalo mozzarella, fresh basil leaves and extra virgin olive oil.", price = 299.0, category = "Pizzas", imageUrl = "https://images.unsplash.com/photo-1604382354936-07c5d9983bd3?w=500&q=80"),
                MenuItemEntity(restaurantId = res3Id, name = "Spiced Smoky Pepperoni Pizza", description = "Loaded mozzarella base, smoked pork/beef sausage pepperoni, fresh jalapenos, honey drizzle.", price = 399.0, category = "Pizzas", imageUrl = "https://images.unsplash.com/photo-1534308983496-4fabb1a015ee?w=500&q=80"),
                MenuItemEntity(restaurantId = res3Id, name = "The Garden Party Pizza", description = "Roasted bell peppers, mushrooms, sweet corn, zucchini, caramelized onions, fresh rocket.", price = 349.0, category = "Pizzas", imageUrl = "https://images.unsplash.com/photo-1571407970349-bc81e7e96d47?w=500&q=80"),

                // Sweet Tooth Patisserie Items
                MenuItemEntity(restaurantId = res4Id, name = "Decadent Red Velvet Molten Cake", description = "Warm sponge with molten white cocoa core, served with fresh strawberry syrup.", price = 150.0, category = "Desserts", imageUrl = "https://images.unsplash.com/photo-1587314168485-3236d6710814?w=500&q=80"),
                MenuItemEntity(restaurantId = res4Id, name = "Dark Chocolate Fudge Pastry", description = "Belgian dark chocolate ganache structured in triple velvety layers.", price = 130.0, category = "Desserts", imageUrl = "https://images.unsplash.com/photo-1578985545062-69928b1d9587?w=500&q=80"),
                MenuItemEntity(restaurantId = res4Id, name = "Tiramisu Deluxe Cup", description = "Italian espresso soaked sponge layers with rich, whipped mascarpone cream and cocoa dust.", price = 170.0, category = "Desserts", imageUrl = "https://images.unsplash.com/photo-1571877227200-a0d98ea607e9?w=500&q=80"),

                // Chinese Items
                MenuItemEntity(restaurantId = res5Id, name = "Schezwan Golden Wok Fried Rice", description = "Stir-fried wok long rice with seasonal veggies and signature red schezwan spices.", price = 190.0, category = "Chinese", imageUrl = "https://images.unsplash.com/photo-1512058564366-18510be2db19?w=500&q=80"),
                MenuItemEntity(restaurantId = res5Id, name = "Hakka Hand-pulled Noodles", description = "Freshly rolled soft noodles tossed with soy sauce, bell peppers, carrots, spring scallions.", price = 180.0, category = "Chinese", imageUrl = "https://images.unsplash.com/photo-1585032226651-759b368d7246?w=500&q=80"),
                MenuItemEntity(restaurantId = res5Id, name = "Chilli Paneer Semi-Dry", description = "Crispy cottage cheese cubes sauteed with onions, capsicum, and thick garlic chilli glaze.", price = 210.0, category = "Chinese", imageUrl = "https://images.unsplash.com/photo-1563245372-f21724e3856d?w=500&q=80")
            ))

            // 4. Populate Default Promo Coupons
            couponDao.insertCoupons(listOf(
                CouponEntity(code = "HAINAGOOD", description = "Get 50% discount on orders above ₹200", discountPercent = 50.0, maxDiscount = 100.0, minOrderAmount = 200.0),
                CouponEntity(code = "SFOOD50", description = "Get 30% discount on any order (Max ₹80)", discountPercent = 30.0, maxDiscount = 80.0, minOrderAmount = 100.0),
                CouponEntity(code = "SFOOD100", description = "Flat ₹100 cash discount on orders above ₹399", discountPercent = 25.0, maxDiscount = 100.0, minOrderAmount = 399.0)
            ))
        }
    }
}
