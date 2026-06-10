package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.CouponEntity
import com.example.data.MenuItemEntity
import com.example.data.OrderEntity
import com.example.data.RestaurantEntity
import com.example.data.UserEntity
import com.example.ui.theme.*
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SFoodApp(viewModel: SFoodAppViewModel) {
    val currentRole by viewModel.currentRole.collectAsState()
    val currentUser by viewModel.currentUser.collectAsState()
    val notifications by viewModel.notifications.collectAsState()
    val activeOrders by viewModel.allOrders.collectAsState()

    val scope = rememberCoroutineScope()
    var showNotificationDrawer by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = DarkBackground,
                    titleContentColor = PrimarySaffron
                ),
                title = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Bespoke Editorial Brand Badge
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .background(PrimarySaffron, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "S.",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleLarge,
                                fontFamily = FontFamily.Serif
                            )
                        }
                        Column {
                            Text(
                                "S.FOOD AND CO.",
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleLarge,
                                fontFamily = FontFamily.SansSerif,
                                color = PrimarySaffron,
                                letterSpacing = 1.sp
                            )
                            Text(
                                "Hai Na Good • Role: $currentRole",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                        }
                    }
                },
                actions = {
                    // Latest alert indicator
                    IconButton(
                        onClick = { showNotificationDrawer = !showNotificationDrawer },
                        modifier = Modifier.testTag("notification_toggle_btn")
                    ) {
                        BadgedBox(
                            badge = {
                                if (notifications.isNotEmpty()) {
                                    Badge(containerColor = TomatoRed) { Text(notifications.size.toString()) }
                                }
                            }
                        ) {
                            Icon(
                                Icons.Default.Notifications,
                                contentDescription = "Alerts",
                                tint = TextCream
                            )
                        }
                    }
                }
            )
        },
        bottomBar = {
            // Elegant Multi-Role Navigation Pill Dock to test full ecosystem
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(WindowInsets.navigationBars),
                color = DarkBackground,
                tonalElevation = 8.dp
            ) {
                Column {
                    Divider(color = BorderGrey, thickness = 1.dp)
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp, horizontal = 12.dp)
                            .testTag("role_selection_row"),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        item {
                            RoleNavigationPill(
                                label = "Customer App",
                                icon = Icons.Default.ShoppingBag,
                                isActive = currentRole == "CUSTOMER",
                                tag = "role_customer_tab",
                                onClick = { viewModel.setRole("CUSTOMER") }
                            )
                        }
                        item {
                            RoleNavigationPill(
                                label = "Restaurant",
                                icon = Icons.Default.Restaurant,
                                isActive = currentRole == "RESTAURANT",
                                tag = "role_restaurant_tab",
                                onClick = { viewModel.setRole("RESTAURANT") }
                            )
                        }
                        item {
                            RoleNavigationPill(
                                label = "Delivery Partner",
                                icon = Icons.Default.DeliveryDining,
                                isActive = currentRole == "DELIVERY",
                                tag = "role_delivery_tab",
                                onClick = { viewModel.setRole("DELIVERY") }
                            )
                        }
                        item {
                            RoleNavigationPill(
                                label = "Super Admin",
                                icon = Icons.Default.Security,
                                isActive = currentRole == "ADMIN",
                                tag = "role_admin_tab",
                                onClick = { viewModel.setRole("ADMIN") }
                            )
                        }
                    }
                }
            }
        },
        containerColor = DarkBackground
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Latest Alert ticker at top
                if (notifications.isNotEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.horizontalGradient(listOf(SecondarySlate, DarkBackground)))
                            .padding(vertical = 6.dp, horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.FlashOn,
                            contentDescription = "Notification",
                            tint = PrimarySaffron,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = notifications.first(),
                            style = MaterialTheme.typography.bodySmall,
                            color = TextCream,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                // Dynamic Role Selector Panel Routing
                AnimatedContent(
                    targetState = currentRole,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(220))
                    }
                ) { role ->
                    when (role) {
                        "CUSTOMER" -> CustomerPlatform(viewModel)
                        "RESTAURANT" -> RestaurantPartnerDashboard(viewModel)
                        "DELIVERY" -> DeliveryPartnerDashboard(viewModel)
                        "ADMIN" -> SuperAdminDashboard(viewModel)
                        else -> CustomerPlatform(viewModel)
                    }
                }
            }

            // Notification History overlay drawer
            if (showNotificationDrawer) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .fillMaxHeight()
                        .align(Alignment.CenterEnd),
                    color = DarkSurface,
                    tonalElevation = 16.dp,
                    border = BorderStroke(1.dp, BorderGrey)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("System Events Log", fontWeight = FontWeight.Bold, color = PrimarySaffron, fontSize = 16.sp)
                            IconButton(onClick = { showNotificationDrawer = false }) {
                                Icon(Icons.Default.Close, contentDescription = "Close", tint = TextCream)
                            }
                        }
                        Divider(color = BorderGrey, thickness = 1.dp, modifier = Modifier.padding(vertical = 8.dp))
                        if (notifications.isEmpty()) {
                            Text("No recent alerts.", color = TextMuted, modifier = Modifier.padding(8.dp))
                        } else {
                            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(notifications) { note ->
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = SecondarySlate),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(note, color = TextCream, fontSize = 12.sp, modifier = Modifier.padding(12.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Dynamic Interactive Screens ---

@Composable
fun CustomerPlatform(viewModel: SFoodAppViewModel) {
    val selectedResId by viewModel.currentSelectedRestaurantId.collectAsState()
    val activeRes by viewModel.activeSelectedRestaurant.collectAsState()

    AnimatedContent(targetState = selectedResId) { resId ->
        if (resId == null) {
            CustomerHomeScreen(viewModel)
        } else {
            CustomerRestaurantScreen(viewModel, activeRes)
        }
    }
}

@Composable
fun CustomerHomeScreen(viewModel: SFoodAppViewModel) {
    val search by viewModel.currentSearchQuery.collectAsState()
    val activeCat by viewModel.activeCategory.collectAsState()
    val restaurants by viewModel.restaurants.collectAsState()
    val user by viewModel.currentUser.collectAsState()
    
    var showChatDialog by remember { mutableStateOf(false) }

    val categories = listOf("All", "Burgers", "Pizzas", "Biryanis", "Desserts", "Chinese")

    Box(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Promo Welcome card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = BorderStroke(1.dp, BorderGrey)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Welcome back,",
                                    color = TextMuted,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = user?.name ?: "Amit Sharma",
                                    color = TextCream,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            // Loyalty cash balance display
                            Card(
                                colors = CardDefaults.cardColors(containerColor = SecondarySlate),
                                border = BorderStroke(1.dp, BorderGrey)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.AccountBalanceWallet, contentDescription = "Wallet", tint = PrimarySaffron, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("₹${String.format("%.2f", user?.walletBalance ?: 550.00)}", color = TextCream, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }

            // Hero Search Bar
            item {
                OutlinedTextField(
                    value = search,
                    onValueChange = { viewModel.currentSearchQuery.value = it },
                    placeholder = { Text("Search dishes, cuisines, or restaurants...", color = TextMuted) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("customer_search_input"),
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = PrimarySaffron) },
                    trailingIcon = {
                        if (search.isNotEmpty()) {
                            IconButton(onClick = { viewModel.currentSearchQuery.value = "" }) {
                                Icon(Icons.Default.Clear, contentDescription = "Clear", tint = TextCream)
                            }
                        }
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextCream,
                        unfocusedTextColor = TextCream,
                        focusedBorderColor = PrimarySaffron,
                        unfocusedBorderColor = BorderGrey,
                        focusedContainerColor = DarkSurface,
                        unfocusedContainerColor = DarkSurface
                    ),
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp)
                )
            }

            // Categories LazyRow
            item {
                Column {
                    Text(
                        "Popular Categories",
                        fontWeight = FontWeight.Bold,
                        color = TextCream,
                        fontSize = 16.sp,
                        modifier = Modifier.padding(bottom = 8.dp)
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        items(categories) { cat ->
                            val isSelected = activeCat == cat
                            FilterChip(
                                selected = isSelected,
                                onClick = { viewModel.activeCategory.value = cat },
                                label = { Text(cat) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimarySaffron,
                                    selectedLabelColor = Color.Black,
                                    containerColor = SecondarySlate,
                                    labelColor = TextCream
                                )
                            )
                        }
                    }
                }
            }

            // Highlight Coupon Promo list
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = SecondarySlate),
                    border = BorderStroke(1.dp, BorderGrey)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocalActivity, contentDescription = "Coupons", tint = PrimarySaffron)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Featured Promo Codes", fontWeight = FontWeight.Bold, color = TextCream, fontSize = 14.sp)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.horizontalScroll(rememberScrollState())
                        ) {
                            CouponPromoBadge("HAINAGOOD", "50% OFF (Try this!)")
                            CouponPromoBadge("SFOOD50", "30% OFF")
                            CouponPromoBadge("SFOOD100", "Flat ₹100")
                        }
                    }
                }
            }

            // Restaurants list display
            item {
                Text(
                    "Restaurants Nearby (Within Delivery Radius)",
                    fontWeight = FontWeight.Bold,
                    color = TextCream,
                    fontSize = 16.sp
                )
            }

            // Filter logic
            val filteredList = restaurants.filter { res ->
                val matchesSearch = res.name.contains(search, ignoreCase = true) || res.category.contains(search, ignoreCase = true)
                val matchesCat = activeCat == "All" || res.category.lowercase() == activeCat.lowercase() || res.name.contains(activeCat, ignoreCase = true)
                matchesSearch && matchesCat
            }

            if (filteredList.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Default.ErrorOutline, contentDescription = "Empty", tint = TextMuted, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("No active restaurants match criteria currently.", color = TextMuted)
                    }
                }
            } else {
                items(filteredList) { res ->
                    RestaurantCardItem(res, onClick = {
                        if (!res.isBlocked) {
                            viewModel.currentSelectedRestaurantId.value = res.id
                        } else {
                            viewModel.addNotification("This restaurant is currently blocked by Admin due to verification audits!")
                        }
                    })
                }
            }

            // Current Active Orders status tracker section
            item {
                ActiveOrdersTrackerSection(viewModel)
            }
        }

        // Animated AI Chatbot FAB
        FloatingActionButton(
            onClick = { showChatDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
                .testTag("ai_chatbot_fab"),
            containerColor = PrimarySaffron,
            contentColor = Color.Black
        ) {
            Row(modifier = Modifier.padding(horizontal = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.AutoAwesome, contentDescription = "AI Recommender")
                Spacer(modifier = Modifier.width(4.dp))
                Text("AI Pilot", fontWeight = FontWeight.Bold, fontSize = 12.sp)
            }
        }

        // Overlay AI chatbot dialog
        if (showChatDialog) {
            AIChatDialog(viewModel, onClose = { showChatDialog = false })
        }
    }
}

@Composable
fun CouponPromoBadge(code: String, discount: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = DarkBackground),
        border = BorderStroke(1.dp, PrimarySaffron.copy(alpha = 0.5f))
    ) {
        Column(modifier = Modifier.padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Text(code, fontWeight = FontWeight.Bold, color = PrimarySaffron, fontSize = 12.sp)
            Text(discount, color = TextCream, fontSize = 10.sp)
        }
    }
}

@Composable
fun RestaurantCardItem(res: RestaurantEntity, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("restaurant_card_${res.id}"),
        colors = CardDefaults.cardColors(containerColor = DarkSurface),
        border = BorderStroke(1.dp, BorderGrey)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(res.imageUrl)
                        .crossfade(true)
                        .build(),
                    contentDescription = res.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                
                // Block status check
                if (res.isBlocked) {
                    Box(modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.7f)), contentAlignment = Alignment.Center) {
                        Text("TEMPORARILY SUSPENDED", color = TomatoRed, fontWeight = FontWeight.Bold)
                    }
                }

                // Ribbon Offer Badge
                if (res.promotionalOffer.isNotEmpty() && !res.isBlocked) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = TomatoRed),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp),
                        shape = RoundedCornerShape(4.dp)
                    ) {
                        Text(
                            text = res.promotionalOffer,
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = res.name,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Bold,
                        color = TextCream,
                        fontSize = 15.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Default.Star, contentDescription = "Stars", tint = StarGold, modifier = Modifier.size(16.dp))
                        Text(res.rating.toString(), color = TextCream, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Icon(Icons.Default.DirectionsBike, contentDescription = "Bike", tint = PrimarySaffron, modifier = Modifier.size(14.dp))
                        Text("₹${res.deliveryCharges} Delivery", color = TextMuted, fontSize = 11.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Icon(Icons.Default.Schedule, contentDescription = "Time", tint = SuccessGreen, modifier = Modifier.size(14.dp))
                        Text("${res.deliveryTime} mins", color = TextMuted, fontSize = 11.sp)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Icon(Icons.Default.Navigation, contentDescription = "Distance", tint = TextMuted, modifier = Modifier.size(14.dp))
                        Text("${res.distance} km away", color = TextMuted, fontSize = 11.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun CustomerRestaurantScreen(viewModel: SFoodAppViewModel, res: RestaurantEntity?) {
    if (res == null) return

    val menuItems by viewModel.menuItemsForActiveRestaurant.collectAsState()
    val cart by viewModel.cart.collectAsState()

    var checkoutDrawerOpen by remember { mutableStateOf(false) }

    Column(modifier = Modifier.fillMaxSize()) {
        // Sticky Restaurant Header Info
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = DarkSurface),
            shape = RoundedCornerShape(0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.currentSelectedRestaurantId.value = null }) {
                    Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = PrimarySaffron)
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(res.name, fontWeight = FontWeight.Bold, color = TextCream, fontSize = 17.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("Verified FSSAI: ${res.FSSAINo}", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
            }
        }

        // Menu Listing
        Box(modifier = Modifier.weight(1f)) {
            if (menuItems.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = PrimarySaffron)
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Chef's Crafted Menu", fontWeight = FontWeight.Bold, color = TextCream, fontSize = 16.sp)
                    }

                    items(menuItems) { dish ->
                        MenuProductCard(dish, cartCount = cart[dish] ?: 0, onAdd = { viewModel.addToCart(dish) }, onRemove = { viewModel.removeFromCart(dish) })
                    }
                }
            }

            // Slide up checkout drawer overlay if checkout clicked
            if (checkoutDrawerOpen) {
                CheckoutDrawerDialog(viewModel, onDismiss = { checkoutDrawerOpen = false })
            }
        }

        // Stick bottom Cart volume banner
        if (cart.isNotEmpty() && !checkoutDrawerOpen) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = PrimarySaffron,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("${cart.values.sum()} items added", fontWeight = FontWeight.Bold, color = Color.Black, fontSize = 14.sp)
                        Text("Subtotal: ₹${viewModel.getCartSubtotal()}", color = Color.Black.copy(alpha = 0.8f), fontSize = 12.sp)
                    }
                    Button(
                        onClick = { checkoutDrawerOpen = true },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Black),
                        modifier = Modifier.testTag("checkout_start_button")
                    ) {
                        Text("Proceed to checkout", color = PrimarySaffron, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(Icons.Default.ArrowForward, contentDescription = "Checkout", tint = PrimarySaffron, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun MenuProductCard(dish: MenuItemEntity, cartCount: Int, onAdd: () -> Unit, onRemove: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("menu_dish_card_${dish.id}"),
        colors = CardDefaults.cardColors(containerColor = SecondarySlate),
        border = BorderStroke(1.dp, BorderGrey)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.FiberManualRecord,
                        contentDescription = "Veg/Non-Veg icon decoration",
                        tint = if (dish.category == "Desserts" || dish.name.contains("Garden", true)) SuccessGreen else TomatoRed,
                        modifier = Modifier.size(12.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(dish.name, fontWeight = FontWeight.Bold, color = TextCream, fontSize = 14.sp)
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(dish.description, style = MaterialTheme.typography.bodySmall, color = TextMuted, maxLines = 2, overflow = TextOverflow.Ellipsis)
                Spacer(modifier = Modifier.height(8.dp))
                Text("₹${dish.price}", fontWeight = FontWeight.Bold, color = PrimarySaffron, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Add/Remove Controls Box with Image
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Card(
                    modifier = Modifier.size(64.dp),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(LocalContext.current)
                            .data(dish.imageUrl)
                            .crossfade(true)
                            .build(),
                        contentDescription = dish.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                if (cartCount == 0) {
                    OutlinedButton(
                        onClick = onAdd,
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = PrimarySaffron),
                        border = BorderStroke(1.dp, PrimarySaffron),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .height(32.dp)
                            .testTag("add_item_btn_${dish.id}"),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp)
                    ) {
                        Text("ADD", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = PrimarySaffron)
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .background(PrimarySaffron, RoundedCornerShape(8.dp))
                            .height(32.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onRemove, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Remove, contentDescription = "Less", tint = Color.Black, modifier = Modifier.size(12.dp))
                        }
                        Text(cartCount.toString(), color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 12.sp, modifier = Modifier.padding(horizontal = 4.dp))
                        IconButton(onClick = onAdd, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.Add, contentDescription = "More", tint = Color.Black, modifier = Modifier.size(12.dp))
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ActiveOrdersTrackerSection(viewModel: SFoodAppViewModel) {
    val orders by viewModel.customerOrders.collectAsState()
    
    val activeList = orders.filter { it.status != "DELIVERED" && it.status != "REJECTED" }

    if (activeList.isNotEmpty()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 16.dp, bottom = 8.dp)
                .testTag("active_order_tracker_section"),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Active Orders Real-Time Journey", fontWeight = FontWeight.Bold, color = TextCream, fontSize = 16.sp)
            activeList.forEach { order ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = BorderStroke(1.dp, PrimarySaffron)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Order ID: #${order.id}", fontWeight = FontWeight.Bold, color = TextCream, fontSize = 13.sp)
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = when (order.status) {
                                        "PENDING" -> SecondaryLight
                                        "ACCEPTED", "PREPARING" -> SaffronDark
                                        "READY" -> SuccessGreen
                                        else -> PrimarySaffron
                                    }
                                )
                            ) {
                                Text(
                                    order.status,
                                    color = Color.Black,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // Stepper timeline
                        Spacer(modifier = Modifier.height(12.dp))
                        OrderStatusStepper(order.status)

                        // If active transit, display the custom animated canvas GPS route drawer!
                        if (order.status == "PICKED_UP") {
                            Spacer(modifier = Modifier.height(14.dp))
                            Text("🚴 Live Delivery Tracker", fontWeight = FontWeight.Bold, color = PrimarySaffron, fontSize = 12.sp)
                            Spacer(modifier = Modifier.height(6.dp))
                            LiveSimulatedMapCanvas(progress = order.routeProgress)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OrderStatusStepper(status: String) {
    val stages = listOf("PENDING", "PREPARING", "READY", "PICKED_UP")
    val currentIndex = stages.indexOf(status.uppercase())

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        stages.forEachIndexed { index, stageName ->
            val isActive = index <= currentIndex
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .size(24.dp)
                        .background(
                            color = if (isActive) PrimarySaffron else BorderGrey,
                            shape = CircleShape
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (index < currentIndex) {
                        Icon(Icons.Default.Check, contentDescription = "Done", tint = Color.Black, modifier = Modifier.size(12.dp))
                    } else {
                        Text((index + 1).toString(), color = Color.Black, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = when (stageName) {
                        "PENDING" -> "Submitted"
                        "PREPARING" -> "Kitchen"
                        "READY" -> "Ready"
                        "PICKED_UP" -> "Transit"
                        else -> stageName
                    },
                    color = if (isActive) TextCream else TextMuted,
                    fontSize = 9.sp,
                    maxLines = 1
                )
            }
            if (index < stages.size - 1) {
                Divider(
                    color = if (index < currentIndex) PrimarySaffron else BorderGrey,
                    thickness = 2.dp,
                    modifier = Modifier.weight(0.5f).padding(bottom = 12.dp)
                )
            }
        }
    }
}

@Composable
fun LiveSimulatedMapCanvas(progress: Float) {
    // Canvas custom layout
    Canvas(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .background(SecondarySlate, RoundedCornerShape(8.dp))
    ) {
        val width = size.width
        val height = size.height

        // Saffron Restaurant Pin position
        val startX = 40f
        val startY = height / 2

        // Customer Home Pin position
        val endX = width - 40f
        val endY = height / 2

        // Draw dotted path line
        val pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)
        drawLine(
            color = BorderGrey,
            start = Offset(startX, startY),
            end = Offset(endX, endY),
            strokeWidth = 4f,
            pathEffect = pathEffect
        )

        // Draw completed route path
        drawLine(
            color = PrimarySaffron,
            start = Offset(startX, startY),
            end = Offset(startX + (endX - startX) * progress, startY),
            strokeWidth = 6f
        )

        // Draw Restaurant Station Outline
        drawCircle(
            color = SaffronDark,
            radius = 16f,
            center = Offset(startX, startY)
        )
        drawCircle(
            color = Color.Black,
            radius = 6f,
            center = Offset(startX, startY)
        )

        // Draw Customer Station Outline
        drawCircle(
            color = SuccessGreen,
            radius = 16f,
            center = Offset(endX, endY)
        )
        drawCircle(
            color = Color.Black,
            radius = 6f,
            center = Offset(endX, endY)
        )

        // Draw animated driver bicycle position along progress path
        val riderX = startX + (endX - startX) * progress
        drawCircle(
            color = PrimarySaffron,
            radius = 18f,
            center = Offset(riderX, startY)
        )
        drawCircle(
            color = Color.Black,
            radius = 14f,
            center = Offset(riderX, startY)
        )
    }
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text("🍳 Saffron Kitchen", color = TextMuted, fontSize = 9.sp)
        Text("${(progress * 100).toInt()}% delivered", color = PrimarySaffron, fontWeight = FontWeight.Bold, fontSize = 9.sp)
        Text("🏡 Your Address", color = TextMuted, fontSize = 9.sp)
    }
}

@Composable
fun AIChatDialog(viewModel: SFoodAppViewModel, onClose: () -> Unit) {
    val chatInput by viewModel.chatInput.collectAsState()
    val chatHistory by viewModel.aiChatHistory.collectAsState()
    val loading by viewModel.isAiLoading.collectAsState()

    AlertDialog(
        onDismissRequest = onClose,
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.85f),
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        containerColor = DarkSurface,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.AutoAwesome, tint = PrimarySaffron, contentDescription = "AI")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("S.FOOD AI Assistant Pilot", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = TextCream)
                }
                IconButton(onClick = onClose) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextCream)
                }
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxSize()) {
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .background(DarkBackground, RoundedCornerShape(8.dp))
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(chatHistory) { msg ->
                        val isUser = msg.second
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = if (isUser) Arrangement.End else Arrangement.Start
                        ) {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isUser) PrimarySaffron else SecondaryLight
                                ),
                                border = BorderStroke(1.dp, if (isUser) PrimarySaffron else BorderGrey),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(
                                    text = msg.first,
                                    color = if (isUser) HighContrastWhite else TextCream,
                                    fontSize = 12.sp,
                                    modifier = Modifier.padding(10.dp)
                                )
                            }
                        }
                    }

                    if (loading) {
                        item {
                            Row(modifier = Modifier.fillMaxWidth().padding(8.dp), horizontalArrangement = Arrangement.Start) {
                                CircularProgressIndicator(color = PrimarySaffron, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Curating dining recommendations...", color = TextMuted, fontSize = 11.sp)
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedTextField(
                        value = chatInput,
                        onValueChange = { viewModel.chatInput.value = it },
                        placeholder = { Text("Ask for health diet suggestions...", color = TextMuted, fontSize = 11.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("ai_chat_text_input"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextCream,
                            unfocusedTextColor = TextCream,
                            focusedBorderColor = PrimarySaffron,
                            unfocusedBorderColor = BorderGrey,
                            focusedContainerColor = DarkBackground,
                            unfocusedContainerColor = DarkBackground
                        ),
                        maxLines = 2,
                        shape = RoundedCornerShape(8.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    IconButton(
                        onClick = { viewModel.sendChatMessage() },
                        enabled = chatInput.isNotBlank(),
                        modifier = Modifier
                            .background(if (chatInput.isNotBlank()) PrimarySaffron else BorderGrey, CircleShape)
                            .testTag("submit_ai_chat_btn")
                    ) {
                        Icon(Icons.Default.Send, contentDescription = "Send", tint = Color.Black)
                    }
                }
            }
        },
        confirmButton = {}
    )
}

@Composable
fun CheckoutDrawerDialog(viewModel: SFoodAppViewModel, onDismiss: () -> Unit) {
    val total = viewModel.getCartTotal()
    val subtotal = viewModel.getCartSubtotal()
    val deliveryFee = viewModel.activeSelectedRestaurant.value?.deliveryCharges ?: 0.0
    val discount = viewModel.getCartDiscount()
    val couponCode = viewModel.currentCouponCode.collectAsState().value
    val tip = viewModel.tipAmount.collectAsState().value
    val profile by viewModel.currentUser.collectAsState()

    var customNote by remember { mutableStateOf("") }
    var promoInput by remember { mutableStateOf("") }
    var couponStatusMsg by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier
            .fillMaxWidth()
            .fillMaxHeight(0.85f),
        properties = androidx.compose.ui.window.DialogProperties(usePlatformDefaultWidth = false),
        containerColor = DarkSurface,
        title = {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Confirm Cart Checkout", fontWeight = FontWeight.Bold, color = PrimarySaffron, fontSize = 16.sp)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = TextCream)
                }
            }
        },
        text = {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Address Box
                item {
                    Text("Delivery Destination", fontWeight = FontWeight.Bold, color = TextCream, fontSize = 13.sp)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkSurface),
                        border = BorderStroke(1.dp, BorderGrey)
                    ) {
                        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.LocationOn, tint = TomatoRed, contentDescription = "Pin")
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                profile?.address ?: "Flat 102, Green Glen Layout, Bangalore",
                                color = TextCream,
                                fontSize = 12.sp,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                // Coupon field
                item {
                    Text("Have a Promotional Code?", fontWeight = FontWeight.Bold, color = TextCream, fontSize = 13.sp)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = promoInput,
                            onValueChange = { promoInput = it },
                            placeholder = { Text("Enter Coupon (e.g. HAINAGOOD)", color = TextMuted, fontSize = 11.sp) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("coupon_input_field"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextCream,
                                unfocusedTextColor = TextCream,
                                focusedBorderColor = PrimarySaffron,
                                unfocusedBorderColor = BorderGrey,
                                focusedContainerColor = DarkBackground,
                                unfocusedContainerColor = DarkBackground
                            ),
                            singleLine = true,
                            shape = RoundedCornerShape(8.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Button(
                            onClick = {
                                val res = viewModel.applyCoupon(promoInput)
                                if (res == "Success") {
                                    couponStatusMsg = "✅ Applied code!"
                                } else {
                                    couponStatusMsg = "❌ $res"
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimarySaffron),
                            modifier = Modifier.testTag("apply_coupon_btn")
                        ) {
                            Text("Apply", color = HighContrastWhite, fontWeight = FontWeight.Bold)
                        }
                    }
                    if (couponStatusMsg.isNotEmpty()) {
                        Text(couponStatusMsg, color = if (couponStatusMsg.startsWith("✅")) SuccessGreen else TomatoRed, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                }

                // Delivery Tip Selector
                item {
                    Text("Add Delivery Partner Support Tip", fontWeight = FontWeight.Bold, color = TextCream, fontSize = 13.sp)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(10.0, 20.0, 30.0, 50.0).forEach { amount ->
                            FilterChip(
                                selected = tip == amount,
                                onClick = { viewModel.tipAmount.value = amount },
                                label = { Text("₹${amount.toInt()}") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = PrimarySaffron,
                                    selectedLabelColor = HighContrastWhite,
                                    containerColor = SecondaryLight,
                                    labelColor = TextCream
                                )
                            )
                        }
                    }
                }

                // Delivery Notes
                item {
                    Text("Delivery Instructions / Notes", fontWeight = FontWeight.Bold, color = TextCream, fontSize = 13.sp)
                    OutlinedTextField(
                        value = customNote,
                        onValueChange = { customNote = it },
                        placeholder = { Text("Leave with guard / Ring bell once...", color = TextMuted) },
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedTextColor = TextCream,
                            unfocusedTextColor = TextCream,
                            focusedBorderColor = PrimarySaffron,
                            unfocusedBorderColor = BorderGrey,
                            focusedContainerColor = DarkBackground,
                            unfocusedContainerColor = DarkBackground
                        ),
                        singleLine = true,
                        shape = RoundedCornerShape(8.dp)
                    )
                }

                // Pricing Summary
                item {
                    Text("Billing Summary", fontWeight = FontWeight.Bold, color = TextCream, fontSize = 13.sp)
                    Card(
                        colors = CardDefaults.cardColors(containerColor = DarkSurface),
                        border = BorderStroke(1.dp, BorderGrey)
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Subtotal Items Base", color = TextMuted, fontSize = 12.sp)
                                Text("₹$subtotal", color = TextCream, fontSize = 12.sp)
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Delivery Courier Charges", color = TextMuted, fontSize = 12.sp)
                                Text("₹$deliveryFee", color = TextCream, fontSize = 12.sp)
                            }
                            if (discount > 0.0) {
                                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("Campaign Coupon Promo Discount ($couponCode)", color = SuccessGreen, fontSize = 12.sp)
                                    Text("-₹$discount", color = SuccessGreen, fontSize = 12.sp)
                                }
                            }
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Courier Rider Tip", color = TextMuted, fontSize = 12.sp)
                                Text("₹$tip", color = TextCream, fontSize = 12.sp)
                            }
                            Divider(color = BorderGrey, modifier = Modifier.padding(vertical = 4.dp))
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Total Amount Payable", fontWeight = FontWeight.Bold, color = PrimarySaffron, fontSize = 14.sp)
                                Text("₹${String.format("%.2f", total)}", fontWeight = FontWeight.Bold, color = PrimarySaffron, fontSize = 14.sp)
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    viewModel.checkoutOrder(customNote)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("confirm_and_pay_btn")
            ) {
                Text("Confirm & Pay ₹${String.format("%.2f", total)} Securely", color = Color.White, fontWeight = FontWeight.Bold)
            }
        }
    )
}

// --- 2. Restaurant Partner View ---
@Composable
fun RestaurantPartnerDashboard(viewModel: SFoodAppViewModel) {
    val orders by viewModel.restaurantOrders.collectAsState()
    val menuItems by viewModel.menuItemsForActiveRestaurant.collectAsState()

    var showAddDishDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Analytics Box
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = BorderStroke(1.dp, BorderGrey)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Saffron Palace Partner Dashboard (RAJESH)", fontWeight = FontWeight.Bold, color = PrimarySaffron, fontSize = 16.sp)
                    Text("Role Credentials Online • FSSAI Certified", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    Spacer(modifier = Modifier.height(14.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Total Sales Revenue", color = TextMuted, fontSize = 11.sp)
                            Text("₹${String.format("%.2f", orders.filter { it.status == "DELIVERED" }.sumOf { it.totalAmount })}", fontWeight = FontWeight.Bold, color = SuccessGreen, fontSize = 20.sp)
                        }
                        Column {
                            Text("Completed Orders", color = TextMuted, fontSize = 11.sp)
                            Text("${orders.filter { it.status == "DELIVERED" }.size}", fontWeight = FontWeight.Bold, color = TextCream, fontSize = 20.sp)
                        }
                        Column {
                            Text("Commission Ratio", color = TextMuted, fontSize = 11.sp)
                            Text("15% standard", fontWeight = FontWeight.Bold, color = PrimarySaffron, fontSize = 14.sp)
                        }
                    }
                }
            }
        }

        // Fast Custom Revenue Bar Chart drawing inside restaurant dashboard!
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = BorderStroke(1.dp, BorderGrey),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Weekly Sales Velocity (Simulated)", fontWeight = FontWeight.Bold, color = TextCream, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        listOf(
                            "Mon" to 0.4f, "Tue" to 0.6f, "Wed" to 0.5f,
                            "Thu" to 0.9f, "Fri" to 0.8f, "Sat" to 0.95f, "Sun" to 0.7f
                        ).forEach { pair ->
                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(0.6f)
                                        .fillMaxHeight(pair.second)
                                        .background(PrimarySaffron, RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(pair.first, color = TextMuted, fontSize = 9.sp)
                            }
                        }
                    }
                }
            }
        }

        // Active pending incoming orders panel
        item {
            Text("Pending Incoming Customer Orders", fontWeight = FontWeight.Bold, color = TextCream, fontSize = 15.sp)
        }

        val incomingList = orders.filter { it.status == "PENDING" || it.status == "ACCEPTED" || it.status == "PREPARING" || it.status == "READY" }
        if (incomingList.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = BorderStroke(1.dp, BorderGrey)
                ) {
                    Text("No pending active restaurant kitchen orders currently.", color = TextMuted, modifier = Modifier.padding(16.dp), textAlign = TextAlign.Center)
                }
            }
        } else {
            items(incomingList) { order ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = BorderStroke(1.dp, BorderGrey)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Order ID: #${order.id}", fontWeight = FontWeight.Bold, color = TextCream, fontSize = 14.sp)
                            Text("Status: ${order.status}", color = PrimarySaffron, fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Address: ${order.deliveryAddress}", color = TextMuted, fontSize = 12.sp)
                        
                        // Parse JSON items summary to show chef
                        Spacer(modifier = Modifier.height(4.dp))
                        val parsedItemsText = parseJsonOrderItems(order.itemsJson)
                        Text("Items: $parsedItemsText", color = TextCream, fontSize = 13.sp, fontWeight = FontWeight.Medium)

                        if (order.notes.isNotEmpty()) {
                            Text("Note: ${order.notes}", color = StarGold, fontSize = 11.sp, style = MaterialTheme.typography.bodySmall)
                        }

                        Spacer(modifier = Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            when (order.status) {
                                "PENDING" -> {
                                    Button(
                                        onClick = { viewModel.updateOrderStatus(order.id, "ACCEPTED") },
                                        colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                                        modifier = Modifier.weight(1f).testTag("accept_order_${order.id}")
                                    ) {
                                        Text("ACCEPT", color = Color.White)
                                    }
                                    Button(
                                        onClick = { viewModel.updateOrderStatus(order.id, "REJECTED") },
                                        colors = ButtonDefaults.buttonColors(containerColor = TomatoRed),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("REJECT", color = Color.White)
                                    }
                                }
                                "ACCEPTED" -> {
                                    Button(
                                        onClick = { viewModel.updateOrderStatus(order.id, "PREPARING") },
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimarySaffron),
                                        modifier = Modifier.fillMaxWidth().testTag("preparing_order_${order.id}")
                                    ) {
                                        Text("START PREPARING", color = Color.Black)
                                    }
                                }
                                "PREPARING" -> {
                                    Button(
                                        onClick = { viewModel.updateOrderStatus(order.id, "READY") },
                                        colors = ButtonDefaults.buttonColors(containerColor = PrimarySaffron),
                                        modifier = Modifier.fillMaxWidth().testTag("ready_order_${order.id}")
                                    ) {
                                        Text("MARK AS READY FOR PICKUP", color = Color.Black)
                                    }
                                }
                                "READY" -> {
                                    Text("Waiting for delivery partner pick up...", color = TextMuted, fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// --- Helper JSON parser ---
fun parseJsonOrderItems(jsonStr: String): String {
    return try {
        val array = JSONArray(jsonStr)
        val sb = StringBuilder()
        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            sb.append("${obj.getInt("quantity")}x ${obj.getString("name")}")
            if (i < array.length() - 1) sb.append(", ")
        }
        sb.toString()
    } catch (e: Exception) {
        "Menu items parsing exception"
    }
}

// --- 3. Delivery Partner View ---
@Composable
fun DeliveryPartnerDashboard(viewModel: SFoodAppViewModel) {
    val orders by viewModel.deliveryOrders.collectAsState()
    val driverProfile by viewModel.currentUser.collectAsState()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Driver Profile detail Block
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = BorderStroke(1.dp, BorderGrey)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Deliver Courier Partner Portal (RAHUL)", fontWeight = FontWeight.Bold, color = PrimarySaffron, fontSize = 16.sp)
                    Text("Identity Verified • Active Vehicle: E-Bike Express", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text("Your Total Wallet Earnings", color = TextMuted, fontSize = 11.sp)
                            Text("₹${String.format("%.2f", driverProfile?.walletBalance ?: 120.00)}", fontWeight = FontWeight.Bold, color = SuccessGreen, fontSize = 20.sp)
                        }
                        Column {
                            Text("Rating Performance", color = TextMuted, fontSize = 11.sp)
                            Text("4.9 ★", fontWeight = FontWeight.Bold, color = StarGold, fontSize = 18.sp)
                        }
                    }
                }
            }
        }

        // Active Deliveries assigned to me
        val myActiveList = orders.filter { it.status == "PICKED_UP" }
        if (myActiveList.isNotEmpty()) {
            item {
                Text("Your Active Transit Orders", fontWeight = FontWeight.Bold, color = SuccessGreen, fontSize = 15.sp)
            }
            items(myActiveList) { order ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = BorderStroke(1.dp, SuccessGreen)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Active Order: #${order.id}", fontWeight = FontWeight.Bold, color = TextCream)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Destination: ${order.deliveryAddress}", color = TextMuted, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Total Collectable amount: ₹${order.totalAmount}", color = PrimarySaffron, fontWeight = FontWeight.Bold)

                        Spacer(modifier = Modifier.height(12.dp))
                        OrderStatusStepper(order.status)

                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { viewModel.completeDelivery(order.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = SuccessGreen),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("complete_delivery_${order.id}")
                        ) {
                            Text("MARK AS DELIVERED (ARRIVED)", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        
                        Spacer(modifier = Modifier.height(8.dp))
                        Text("Real-Time GPS navigation simulation is actively broadcasting location data...", color = TextMuted, fontSize = 10.sp, textAlign = TextAlign.Center)
                    }
                }
            }
        }

        // Available orders for pick up
        item {
            Text("Ready Pickups Available Nearby", fontWeight = FontWeight.Bold, color = TextCream, fontSize = 15.sp)
        }

        val availablePickups = orders.filter { it.status == "READY" }
        if (availablePickups.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = BorderStroke(1.dp, BorderGrey)
                ) {
                    Text("No ready food packages at restaurants yet currently. Sit tight or refresh!", color = TextMuted, modifier = Modifier.padding(16.dp), textAlign = TextAlign.Center)
                }
            }
        } else {
            items(availablePickups) { order ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = BorderStroke(1.dp, BorderGrey)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Ready Order: #${order.id}", fontWeight = FontWeight.Bold, color = TextCream)
                            Text("Fare: ₹${order.deliveryFee + 40.0}", color = SuccessGreen, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Pick Up Kitchen Location: Restaurant Station 1", color = TextMuted, fontSize = 11.sp)
                        Text("Delivery Destination: ${order.deliveryAddress}", color = TextMuted, fontSize = 11.sp)
                        Spacer(modifier = Modifier.height(10.dp))
                        Button(
                            onClick = { viewModel.acceptDelivery(order.id) },
                            colors = ButtonDefaults.buttonColors(containerColor = PrimarySaffron),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("accept_delivery_btn_${order.id}")
                        ) {
                            Text("ACCEPT PICKUP & START GPS JOURNEY", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// --- 4. Super Admin Panel ---
@Composable
fun SuperAdminDashboard(viewModel: SFoodAppViewModel) {
    val orders by viewModel.allOrders.collectAsState()
    val usersList by viewModel.allUsersList.collectAsState()
    val restaurants by viewModel.restaurants.collectAsState()

    var promoCodeInput by remember { mutableStateOf("") }
    var discPercentInput by remember { mutableStateOf("40") }
    var minBuyInput by remember { mutableStateOf("150") }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text("S.FOOD PLATFORM MASTER ADMIN PANEL", fontWeight = FontWeight.Bold, color = PrimarySaffron, fontSize = 16.sp)
            Text("Root Security & Commissions Management Console", style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }

        // Metrics Grid Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Volume card
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = BorderStroke(1.dp, BorderGrey),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("System Vol.", color = TextMuted, fontSize = 11.sp)
                        Text("₹${String.format("%.2f", orders.sumOf { it.totalAmount })}", fontWeight = FontWeight.Bold, color = TextCream, fontSize = 15.sp)
                    }
                }
                
                // Comm card
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = BorderStroke(1.dp, BorderGrey),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Commission Share", color = TextMuted, fontSize = 11.sp)
                        Text("₹${String.format("%.2f", orders.filter { it.status == "DELIVERED" }.sumOf { it.totalAmount * 0.15 })}", fontWeight = FontWeight.Bold, color = SuccessGreen, fontSize = 15.sp)
                    }
                }

                // Count card
                Card(
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = BorderStroke(1.dp, BorderGrey),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text("Count Orders", color = TextMuted, fontSize = 11.sp)
                        Text("${orders.size} Submits", fontWeight = FontWeight.Bold, color = PrimarySaffron, fontSize = 15.sp)
                    }
                }
            }
        }

        // Manage Promo Campaigns Coupon builder
        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = BorderStroke(1.dp, BorderGrey),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Configure Marketing Coupon Campaign", fontWeight = FontWeight.Bold, color = TextCream, fontSize = 13.sp)
                    
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = promoCodeInput,
                            onValueChange = { promoCodeInput = it },
                            placeholder = { Text("CODE (e.g. MEGA60)") },
                            modifier = Modifier.weight(1.5f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextCream, unfocusedTextColor = TextCream,
                                focusedContainerColor = DarkBackground, unfocusedContainerColor = DarkBackground, focusedBorderColor = PrimarySaffron
                            ),
                            singleLine = true
                        )
                        OutlinedTextField(
                            value = discPercentInput,
                            onValueChange = { discPercentInput = it },
                            placeholder = { Text("Disc %") },
                            modifier = Modifier.weight(1f),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = TextCream, unfocusedTextColor = TextCream,
                                focusedContainerColor = DarkBackground, unfocusedContainerColor = DarkBackground, focusedBorderColor = PrimarySaffron
                            ),
                            singleLine = true
                        )
                    }
                    Button(
                        onClick = {
                            if (promoCodeInput.isNotBlank()) {
                                viewModel.addCustomCoupon(
                                    code = promoCodeInput,
                                    discount = discPercentInput.toDoubleOrNull() ?: 40.0,
                                    minBuy = minBuyInput.toDoubleOrNull() ?: 150.0
                                )
                                promoCodeInput = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = PrimarySaffron),
                        modifier = Modifier.fillMaxWidth().testTag("add_campaign_coupon")
                    ) {
                        Text("LAUNCH PROMO CODE CAMPAIGN", color = Color.Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Fraud Audit: Block/Unblock users list
        item {
            Text("Fraud Control: System Platform Accounts", fontWeight = FontWeight.Bold, color = TextCream, fontSize = 14.sp)
        }

        if (usersList.isEmpty()) {
            item { Text("No accounts registered.", color = TextMuted) }
        } else {
            items(usersList) { account ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DarkSurface),
                    border = BorderStroke(1.dp, BorderGrey)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(account.name, fontWeight = FontWeight.Bold, color = TextCream, fontSize = 13.sp)
                            Text("Email: ${account.email} | Role: ${account.role}", color = TextMuted, fontSize = 11.sp)
                        }
                        Button(
                            onClick = { viewModel.toggleUserBlockedStatus(account.id, !account.isBlocked) },
                            colors = ButtonDefaults.buttonColors(containerColor = if (account.isBlocked) SuccessGreen else TomatoRed),
                            modifier = Modifier.testTag("block_user_btn_${account.id}"),
                            contentPadding = PaddingValues(horizontal = 12.dp)
                        ) {
                            Text(if (account.isBlocked) "RESTORE" else "BLOCK USER", fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // Fraud Audit: Verify/Block Restaurants
        item {
            Text("Audit Audit: Connected Partner Restaurants", fontWeight = FontWeight.Bold, color = TextCream, fontSize = 14.sp)
        }

        items(restaurants) { res ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = DarkSurface),
                border = BorderStroke(1.dp, BorderGrey)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(res.name, fontWeight = FontWeight.Bold, color = TextCream, fontSize = 13.sp)
                        Text("FSSAI Verification Certified", color = SuccessGreen, fontSize = 11.sp)
                    }
                    Button(
                        onClick = { viewModel.toggleRestaurantBlockedStatus(res.id, !res.isBlocked) },
                        colors = ButtonDefaults.buttonColors(containerColor = if (res.isBlocked) SuccessGreen else TomatoRed)
                    ) {
                        Text(if (res.isBlocked) "UNSUSPEND" else "SUSPEND RESTAURANT", fontSize = 10.sp)
                    }
                }
            }
        }
    }
}

// --- Dynamic Nav Elements ---
@Composable
fun RoleNavigationPill(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isActive: Boolean,
    tag: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag(tag)
            .padding(horizontal = 4.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isActive) PrimarySaffron else SecondaryLight
        ),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, if (isActive) PrimarySaffron else BorderGrey)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                icon,
                contentDescription = label,
                tint = if (isActive) HighContrastWhite else TextMuted,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                color = if (isActive) HighContrastWhite else TextCream,
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )
        }
    }
}
