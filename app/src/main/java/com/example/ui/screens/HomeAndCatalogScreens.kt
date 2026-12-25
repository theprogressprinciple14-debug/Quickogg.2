package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FoodCategory
import com.example.data.FoodItem
import com.example.data.QuickoggCatalog
import com.example.data.QuickoggPricing
import com.example.data.Restaurant
import com.example.ui.QuickoggUiState
import com.example.ui.QuickoggViewModel
import com.example.ui.components.FoodItemRow
import com.example.ui.components.FoodPhoto
import com.example.ui.components.PillTone
import com.example.ui.components.QuantityStepper
import com.example.ui.components.QuickoggCard
import com.example.ui.components.QuickoggLogoMark
import com.example.ui.components.QuickoggTopBar
import com.example.ui.components.QuickoggWordmarkHeader
import com.example.ui.components.StatusPill
import com.example.ui.components.TripSummaryCard
import com.example.ui.theme.Baloo2FontFamily
import com.example.ui.theme.QgHeroEnd
import com.example.ui.theme.QgHeroStart
import com.example.ui.theme.QgSplashEnd
import com.example.ui.theme.QgSplashMid
import com.example.ui.theme.QuickoggColors

@Composable
fun SplashScreen() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.linearGradient(
                    colors = listOf(QgHeroStart, QgSplashMid, QgSplashEnd),
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.padding(24.dp),
        ) {
            QuickoggLogoMark(size = 96.dp)
            Text(
                text = "Quickogg",
                fontFamily = Baloo2FontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic,
                fontSize = 52.sp,
                color = Color.White,
                letterSpacing = (-1).sp,
            )
            Text(
                text = "Food on Your Journey",
                style = MaterialTheme.typography.titleLarge,
                color = Color.White.copy(alpha = 0.95f),
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                repeat(3) {
                    Box(
                        modifier = Modifier
                            .size(9.dp)
                            .background(Color.White.copy(alpha = 0.8f), CircleShape),
                    )
                }
            }
        }
    }
}

@Composable
fun HomeScreen(
    state: QuickoggUiState,
    viewModel: QuickoggViewModel,
    onOpenCart: () -> Unit,
    onOpenTrip: () -> Unit,
    onOpenCategories: () -> Unit,
    onOpenRestaurants: () -> Unit,
) {
    val tripReady = viewModel.tripReady(state.trip)
    val visibleRestaurants = remember(state.trip, state.nowMillis) { viewModel.visibleRestaurants(state) }
    val visibleFoods = remember(state.trip, state.nowMillis) { viewModel.visibleFoods(state) }
    val popularFoods = remember(visibleFoods) {
        val best = visibleFoods.filter { it.best && it.avail }
        if (best.size >= 4) best else visibleFoods.filter { it.avail }.take(6)
    }
    val q = state.searchQuery.trim().lowercase()
    val matchingRestaurants = remember(q, visibleRestaurants) {
        if (q.isEmpty()) emptyList() else visibleRestaurants.filter {
            it.name.lowercase().contains(q) || it.hindiName.lowercase().contains(q)
        }
    }
    val matchingFoods = remember(q, visibleFoods) {
        if (q.isEmpty()) emptyList() else visibleFoods.filter {
            (it.name + " " + it.hindiName + " " + it.desc + " " + it.cat).lowercase().contains(q)
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 156.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        // Top Location + Cart Row
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(22.dp))
                        .clickable(onClick = onOpenTrip)
                        .padding(horizontal = 4.dp, vertical = 10.dp)
                        .testTag("header_location_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.LocationOn,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp),
                    )
                    Text(
                        text = if (tripReady) state.trip.stop else "Raxaul – Patna",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowDown,
                        contentDescription = "Change stop",
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.size(20.dp),
                    )
                }

                Box {
                    Surface(
                        onClick = onOpenCart,
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, QuickoggColors.current.line),
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("header_cart_button"),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Cart, ${state.cart.itemCount} items",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(22.dp),
                            )
                        }
                    }
                    if (state.cart.itemCount > 0) {
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .background(MaterialTheme.colorScheme.error, CircleShape)
                                .padding(horizontal = 5.dp, vertical = 1.dp),
                        ) {
                            Text(
                                text = "${state.cart.itemCount}",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                            )
                        }
                    }
                }
            }
        }

        // Brand row
        item {
            QuickoggWordmarkHeader()
        }

        // Trip summary card
        item {
            TripSummaryCard(
                trip = state.trip,
                tripReady = tripReady,
                onEditTrip = onOpenTrip,
            )
        }

        // Green Hero Banner with authentic food photo
        item {
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = Color.Transparent,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(colors = listOf(QgHeroStart, QgHeroEnd)),
                            RoundedCornerShape(26.dp),
                        )
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Delicious Food on Your Bus Route!",
                            fontFamily = Baloo2FontFamily,
                            fontWeight = FontWeight.ExtraBold,
                            fontStyle = FontStyle.Italic,
                            fontSize = 24.sp,
                            lineHeight = 27.sp,
                            color = Color.White,
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Fresh • Pure Veg • Cash on Delivery",
                            style = MaterialTheme.typography.labelMedium,
                            color = QuickoggColors.current.sun,
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = { onOpenRestaurants() },
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color.White,
                                contentColor = Color(0xFF0B5D14),
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("hero_order_now"),
                        ) {
                            Text("Order Now", style = MaterialTheme.typography.labelLarge)
                            Spacer(Modifier.width(6.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                    }
                    FoodPhoto(
                        imageRes = R.drawable.img_rest_jaigurudev,
                        contentDescription = "Fresh Indian vegetarian meal spread",
                        shape = RoundedCornerShape(20.dp),
                        modifier = Modifier.size(104.dp),
                    )
                }
            }
        }

        // Search Bar
        item {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, QuickoggColors.current.line),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = QuickoggColors.current.muted,
                        modifier = Modifier.size(20.dp),
                    )
                    Box(modifier = Modifier.weight(1f)) {
                        if (state.searchQuery.isEmpty()) {
                            Text(
                                text = "Search food or restaurant…",
                                style = MaterialTheme.typography.bodyLarge,
                                color = QuickoggColors.current.muted,
                            )
                        }
                        BasicTextField(
                            value = state.searchQuery,
                            onValueChange = viewModel::updateSearchQuery,
                            singleLine = true,
                            textStyle = MaterialTheme.typography.bodyLarge.copy(
                                color = MaterialTheme.colorScheme.onSurface,
                            ),
                            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp)
                                .testTag("home_search_input"),
                        )
                    }
                    Surface(
                        onClick = {},
                        shape = CircleShape,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(48.dp),
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Search,
                                contentDescription = "Search",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }

        if (q.isNotEmpty()) {
            if (matchingRestaurants.isEmpty() && matchingFoods.isEmpty()) {
                item {
                    EmptyNoticeCard(
                        text = "Nothing found for \"${state.searchQuery.trim()}\".",
                        buttonLabel = if (tripReady) "Change trip" else "Set trip",
                        onAction = onOpenTrip,
                    )
                }
            } else {
                items(matchingRestaurants, key = { "sr_${it.id}" }) { rest ->
                    RestaurantListCard(
                        restaurant = rest,
                        itemCount = QuickoggCatalog.FOODS.count { it.rid == rest.id },
                        statusText = if (rest.open) "Open" else "Closed",
                        isErrorTone = !rest.open,
                        onClick = { viewModel.openRestaurant(rest.id) },
                    )
                }
                items(matchingFoods, key = { "sf_${it.id}" }) { food ->
                    val rest = QuickoggCatalog.restaurantById(food.rid)
                    val eligibility = viewModel.checkEligibility(rest, state.trip, state.nowMillis)
                    val canOrder = if (!tripReady) rest?.open == true && food.avail else eligibility.ok && food.avail
                    val label = when {
                        rest?.open == false -> "Closed"
                        !food.avail -> "Sold out"
                        tripReady && !eligibility.ok -> "Unavailable"
                        else -> null
                    }
                    FoodItemRow(
                        food = food,
                        restaurant = rest,
                        qtyInCart = state.cart.lines[food.id] ?: 0,
                        canOrder = canOrder,
                        statusLabel = label,
                        showRestaurantName = true,
                        onOpenDetail = { viewModel.openFoodDetail(food.id) },
                        onAdd = { viewModel.addToCart(food, 1) },
                        onUpdateQty = { viewModel.updateCartQty(food.id, it) },
                    )
                }
            }
        } else {
            // Horizontal Food Categories with real photographs
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(QuickoggCatalog.HOME_CATEGORIES, key = { it.id }) { cat ->
                        CategoryChipTile(
                            category = cat,
                            onClick = { viewModel.openCategory(cat.id) },
                        )
                    }
                }
            }

            // Partner Restaurants section
            item {
                SectionHeader(
                    title = "Our Partner Restaurants",
                    actionText = "View All",
                    onAction = onOpenRestaurants,
                )
            }

            if (visibleRestaurants.isEmpty()) {
                item {
                    EmptyNoticeCard(
                        text = if (tripReady) {
                            "No restaurant can deliver to ${state.trip.stop} before your bus arrives at ${QuickoggViewModel.formatClock(state.trip.arriveAtMillis)}. The bus will not wait."
                        } else {
                            "Choose your bus, delivery stop and arrival time to see restaurants."
                        },
                        buttonLabel = if (tripReady) "Change trip" else "Set my trip",
                        onAction = onOpenTrip,
                    )
                }
            } else {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(visibleRestaurants, key = { it.id }) { rest ->
                            PartnerRestaurantCard(
                                restaurant = rest,
                                tripReady = tripReady,
                                onClick = { viewModel.openRestaurant(rest.id) },
                            )
                        }
                    }
                }
            }

            // Popular Menu section
            if (popularFoods.isNotEmpty()) {
                item {
                    SectionHeader(
                        title = "Popular Menu",
                        actionText = "View All",
                        onAction = onOpenCategories,
                    )
                }
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(popularFoods, key = { "pop_${it.id}" }) { food ->
                            PopularFoodCard(
                                food = food,
                                qtyInCart = state.cart.lines[food.id] ?: 0,
                                onOpenDetail = { viewModel.openFoodDetail(food.id) },
                                onAdd = { viewModel.addToCart(food, 1) },
                                onUpdateQty = { viewModel.updateCartQty(food.id, it) },
                            )
                        }
                    }
                }
            }

            // Bottom promo card
            item {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = QuickoggColors.current.softGreen,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(52.dp)
                                .background(MaterialTheme.colorScheme.primary, CircleShape),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.DirectionsBus,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Order before you board",
                                style = MaterialTheme.typography.titleLarge,
                                color = QuickoggColors.current.wordmark,
                            )
                            Text(
                                text = "Food is ready at your stop. Pay cash when your food arrives (COD only).",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    actionText: String,
    onAction: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
        )
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onAction)
                .padding(horizontal = 8.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = actionText,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
            )
        }
    }
}

@Composable
private fun CategoryChipTile(
    category: FoodCategory,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = QuickoggColors.current.softGreen,
        modifier = Modifier
            .width(92.dp)
            .testTag("cat_tile_${category.id}"),
    ) {
        Column(
            modifier = Modifier.padding(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            FoodPhoto(
                imageRes = category.imageRes,
                contentDescription = category.label,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
            )
            Text(
                text = category.label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun PartnerRestaurantCard(
    restaurant: Restaurant,
    tripReady: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, QuickoggColors.current.line),
        shadowElevation = 2.dp,
        modifier = Modifier
            .width(210.dp)
            .testTag("partner_rest_${restaurant.id}"),
    ) {
        Column {
            FoodPhoto(
                imageRes = restaurant.imageRes,
                contentDescription = restaurant.name,
                shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(112.dp),
            )
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = restaurant.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = null,
                            tint = QuickoggColors.current.amber,
                            modifier = Modifier.size(15.dp),
                        )
                        Text(
                            text = restaurant.rating,
                            style = MaterialTheme.typography.labelMedium,
                            color = QuickoggColors.current.amber,
                        )
                    }
                    StatusPill(
                        text = when {
                            !restaurant.open -> "Closed"
                            restaurant.isSample -> "Sample"
                            tripReady -> "Open"
                            else -> restaurant.loc
                        },
                        tone = if (!restaurant.open) PillTone.BAD else if (restaurant.isSample) PillTone.WARN else PillTone.GREEN,
                    )
                }
            }
        }
    }
}

@Composable
private fun PopularFoodCard(
    food: FoodItem,
    qtyInCart: Int,
    onOpenDetail: () -> Unit,
    onAdd: () -> Unit,
    onUpdateQty: (Int) -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, QuickoggColors.current.line),
        shadowElevation = 2.dp,
        modifier = Modifier.width(168.dp),
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onOpenDetail),
            ) {
                FoodPhoto(
                    imageRes = food.imageRes,
                    contentDescription = food.name,
                    shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(104.dp),
                )
                if (food.best) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .background(
                                MaterialTheme.colorScheme.primary,
                                RoundedCornerShape(bottomStart = 12.dp),
                            )
                            .padding(horizontal = 8.dp, vertical = 3.dp),
                    ) {
                        Text(
                            text = "Popular",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = food.name,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = QuickoggPricing.formatRupees(food.price),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    if (qtyInCart > 0) {
                        QuantityStepper(
                            qty = qtyInCart,
                            onDecrease = { onUpdateQty(qtyInCart - 1) },
                            onIncrease = { onUpdateQty(qtyInCart + 1) },
                        )
                    } else {
                        Button(
                            onClick = onAdd,
                            shape = RoundedCornerShape(20.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            modifier = Modifier.height(48.dp),
                        ) {
                            Text("Add +", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoriesScreen(
    state: QuickoggUiState,
    viewModel: QuickoggViewModel,
    onBack: () -> Unit,
) {
    val visibleFoods = remember(state.trip, state.nowMillis) { viewModel.visibleFoods(state) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        QuickoggTopBar(title = "Food Categories", onBack = onBack)
        Spacer(Modifier.height(8.dp))
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(bottom = 140.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(QuickoggCatalog.HOME_CATEGORIES, key = { it.id }) { cat ->
                val count = visibleFoods.count { it.cat == cat.id }
                Surface(
                    onClick = { viewModel.openCategory(cat.id) },
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, QuickoggColors.current.line),
                    shadowElevation = 2.dp,
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        FoodPhoto(
                            imageRes = cat.imageRes,
                            contentDescription = cat.label,
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(4f / 3f),
                        )
                        Text(
                            text = cat.label,
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center,
                        )
                        if (cat.hindiLabel.isNotBlank()) {
                            Text(
                                text = cat.hindiLabel,
                                style = MaterialTheme.typography.labelSmall,
                                color = QuickoggColors.current.wordmark,
                            )
                        }
                        Text(
                            text = "$count ${if (count == 1) "item" else "items"}",
                            style = MaterialTheme.typography.bodySmall,
                            color = QuickoggColors.current.muted,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryListScreen(
    state: QuickoggUiState,
    viewModel: QuickoggViewModel,
    onBack: () -> Unit,
    onOpenTrip: () -> Unit,
) {
    val category = state.selectedCategory ?: "Fast Food"
    val tripReady = viewModel.tripReady(state.trip)
    val foods = remember(category, state.trip, state.nowMillis) {
        viewModel.visibleFoods(state).filter { it.cat == category }
    }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        QuickoggTopBar(title = category, onBack = onBack)
        LazyColumn(
            contentPadding = PaddingValues(top = 8.dp, bottom = 156.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (foods.isEmpty()) {
                item {
                    EmptyNoticeCard(
                        text = if (tripReady) "No items in $category for your stop right now." else "No items found in $category.",
                        buttonLabel = if (tripReady) "Change trip" else "Set trip",
                        onAction = onOpenTrip,
                    )
                }
            } else {
                items(foods, key = { it.id }) { food ->
                    val rest = QuickoggCatalog.restaurantById(food.rid)
                    val eligibility = viewModel.checkEligibility(rest, state.trip, state.nowMillis)
                    val canOrder = if (!tripReady) rest?.open == true && food.avail else eligibility.ok && food.avail
                    val label = when {
                        rest?.open == false -> "Closed"
                        !food.avail -> "Sold out"
                        tripReady && !eligibility.ok -> "Unavailable"
                        else -> null
                    }
                    FoodItemRow(
                        food = food,
                        restaurant = rest,
                        qtyInCart = state.cart.lines[food.id] ?: 0,
                        canOrder = canOrder,
                        statusLabel = label,
                        showRestaurantName = true,
                        onOpenDetail = { viewModel.openFoodDetail(food.id) },
                        onAdd = { viewModel.addToCart(food, 1) },
                        onUpdateQty = { viewModel.updateCartQty(food.id, it) },
                    )
                }
            }
        }
    }
}

@Composable
fun RestaurantsListScreen(
    state: QuickoggUiState,
    viewModel: QuickoggViewModel,
    onBack: () -> Unit,
    onOpenTrip: () -> Unit,
) {
    val tripReady = viewModel.tripReady(state.trip)
    val restaurants = remember(state.trip, state.nowMillis) { viewModel.visibleRestaurants(state) }
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        QuickoggTopBar(title = "Restaurants", onBack = onBack)
        LazyColumn(
            contentPadding = PaddingValues(top = 8.dp, bottom = 156.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                TripSummaryCard(
                    trip = state.trip,
                    tripReady = tripReady,
                    onEditTrip = onOpenTrip,
                )
            }
            if (restaurants.isEmpty()) {
                item {
                    EmptyNoticeCard(
                        text = if (tripReady) {
                            "No restaurant can serve ${state.trip.stop} before ${QuickoggViewModel.formatClock(state.trip.arriveAtMillis)}."
                        } else {
                            "Set your trip to filter restaurants by delivery stop and time."
                        },
                        buttonLabel = if (tripReady) "Change trip" else "Set trip",
                        onAction = onOpenTrip,
                    )
                }
            } else {
                items(restaurants, key = { it.id }) { rest ->
                    val count = QuickoggCatalog.FOODS.count { it.rid == rest.id }
                    RestaurantListCard(
                        restaurant = rest,
                        itemCount = count,
                        statusText = when {
                            !rest.open -> "Closed"
                            rest.isSample -> "Sample"
                            else -> "Open"
                        },
                        isErrorTone = !rest.open,
                        onClick = { viewModel.openRestaurant(rest.id) },
                    )
                }
            }
        }
    }
}

@Composable
private fun RestaurantListCard(
    restaurant: Restaurant,
    itemCount: Int,
    statusText: String,
    isErrorTone: Boolean,
    onClick: () -> Unit,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, QuickoggColors.current.line),
        shadowElevation = 2.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("rest_card_${restaurant.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FoodPhoto(
                imageRes = restaurant.imageRes,
                contentDescription = restaurant.name,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.size(86.dp),
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(
                    text = restaurant.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                if (restaurant.hindiName.isNotBlank()) {
                    Text(
                        text = restaurant.hindiName,
                        style = MaterialTheme.typography.labelSmall,
                        color = QuickoggColors.current.wordmark,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    StatusPill(
                        text = statusText,
                        tone = if (isErrorTone) PillTone.BAD else if (restaurant.isSample) PillTone.WARN else PillTone.GREEN,
                    )
                    Text(
                        text = "$itemCount items",
                        style = MaterialTheme.typography.bodySmall,
                        color = QuickoggColors.current.muted,
                    )
                }
                if (restaurant.isPureVeg) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Default.Verified,
                            contentDescription = "Pure Veg",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp),
                        )
                        Text(
                            text = "Pure Vegetarian • ${restaurant.loc}",
                            style = MaterialTheme.typography.labelSmall,
                            color = QuickoggColors.current.muted,
                        )
                    }
                }
            }
            Text(
                text = "Menu",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Composable
fun RestaurantMenuScreen(
    state: QuickoggUiState,
    viewModel: QuickoggViewModel,
    onBack: () -> Unit,
    onOpenTrip: () -> Unit,
) {
    val restaurant = QuickoggCatalog.restaurantById(state.selectedRestaurantId)
    if (restaurant == null) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            QuickoggTopBar(title = "Restaurant", onBack = onBack)
            EmptyNoticeCard("Restaurant not found.", "Back Home", onBack)
        }
        return
    }

    val tripReady = viewModel.tripReady(state.trip)
    val eligibility = viewModel.checkEligibility(restaurant, state.trip, state.nowMillis)
    val allItems = remember(restaurant.id) {
        QuickoggCatalog.FOODS.filter { it.rid == restaurant.id }
    }
    val availableCats = remember(allItems) {
        val present = allItems.map { it.cat }.toSet()
        listOf("All") + QuickoggCatalog.MENU_CATEGORIES.filter { it in present }
    }
    val filteredItems = remember(allItems, state.selectedMenuCategory) {
        if (state.selectedMenuCategory == "All") allItems else allItems.filter { it.cat == state.selectedMenuCategory }
    }
    val groupedByCategory = remember(filteredItems) {
        val orderMap = QuickoggCatalog.MENU_CATEGORIES.withIndex().associate { it.value to it.index }
        filteredItems
            .groupBy { it.cat }
            .toSortedMap(compareBy { orderMap[it] ?: 99 })
    }
    val flaggedCount = remember(allItems) { allItems.count { it.manualCheckNote != null } }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        QuickoggTopBar(title = "Menu", onBack = onBack)
        LazyColumn(
            contentPadding = PaddingValues(top = 6.dp, bottom = 156.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item {
                FoodPhoto(
                    imageRes = restaurant.imageRes,
                    contentDescription = restaurant.name,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 9f),
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = restaurant.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    if (restaurant.hindiName.isNotBlank()) {
                        Text(
                            text = restaurant.hindiName,
                            style = MaterialTheme.typography.titleMedium,
                            color = QuickoggColors.current.wordmark,
                        )
                    }
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 2.dp),
                    ) {
                        StatusPill(
                            text = if (restaurant.open) "Open now" else "Closed",
                            tone = if (restaurant.open) PillTone.GREEN else PillTone.BAD,
                        )
                        if (restaurant.isPureVeg) {
                            StatusPill(text = "Pure Veg", tone = PillTone.GREEN)
                        }
                        if (restaurant.isSample) {
                            StatusPill(text = "Sample", tone = PillTone.WARN)
                        }
                    }
                    if (restaurant.stopNote.isNotBlank()) {
                        Text(
                            text = restaurant.stopNote,
                            style = MaterialTheme.typography.bodySmall,
                            color = QuickoggColors.current.muted,
                        )
                    }
                }
            }

            if (tripReady && !eligibility.ok) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = QuickoggColors.current.warnBg,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                text = eligibility.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = QuickoggColors.current.warnFg,
                            )
                            Spacer(Modifier.height(6.dp))
                            Button(onClick = onOpenTrip, modifier = Modifier.height(48.dp)) {
                                Text("Change Trip")
                            }
                        }
                    }
                }
            }

            if (flaggedCount > 0) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = QuickoggColors.current.warnBg,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.WarningAmber,
                                contentDescription = null,
                                tint = QuickoggColors.current.warnFg,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "$flaggedCount item${if (flaggedCount > 1) "s" else ""} from the printed menu image had small spelling typos/tight text and are flagged for manual verification inside item details.",
                                style = MaterialTheme.typography.bodySmall,
                                color = QuickoggColors.current.warnFg,
                            )
                        }
                    }
                }
            }

            // Category Filter Chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(availableCats, key = { it }) { cat ->
                        val selected = state.selectedMenuCategory == cat
                        FilterChip(
                            selected = selected,
                            onClick = { viewModel.selectMenuCategory(cat) },
                            label = {
                                Text(
                                    text = cat,
                                    style = MaterialTheme.typography.labelLarge,
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                            ),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("menu_chip_$cat"),
                        )
                    }
                }
            }

            groupedByCategory.forEach { (categoryName, itemsInCat) ->
                item(key = "hdr_$categoryName") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = categoryName,
                            style = MaterialTheme.typography.headlineSmall,
                            color = QuickoggColors.current.wordmark,
                        )
                        Text(
                            text = "${itemsInCat.size} items",
                            style = MaterialTheme.typography.labelMedium,
                            color = QuickoggColors.current.muted,
                        )
                    }
                }
                items(itemsInCat, key = { it.id }) { food ->
                    val canOrder = if (!tripReady) restaurant.open && food.avail else eligibility.ok && food.avail
                    val label = when {
                        !restaurant.open -> "Closed"
                        !food.avail -> "Sold out"
                        tripReady && !eligibility.ok -> "Unavailable"
                        else -> null
                    }
                    FoodItemRow(
                        food = food,
                        restaurant = restaurant,
                        qtyInCart = state.cart.lines[food.id] ?: 0,
                        canOrder = canOrder,
                        statusLabel = label,
                        showRestaurantName = false,
                        onOpenDetail = { viewModel.openFoodDetail(food.id) },
                        onAdd = { viewModel.addToCart(food, 1) },
                        onUpdateQty = { viewModel.updateCartQty(food.id, it) },
                    )
                }
            }
        }
    }
}

@Composable
fun FoodDetailScreen(
    state: QuickoggUiState,
    viewModel: QuickoggViewModel,
    onBack: () -> Unit,
) {
    val food = QuickoggCatalog.foodById(state.selectedFoodId)
    if (food == null) {
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
            QuickoggTopBar(title = "Food Details", onBack = onBack)
            EmptyNoticeCard("Item not found.", "Back", onBack)
        }
        return
    }
    val rest = QuickoggCatalog.restaurantById(food.rid)
    val tripReady = viewModel.tripReady(state.trip)
    val eligibility = viewModel.checkEligibility(rest, state.trip, state.nowMillis)
    val canOrder = if (!tripReady) rest?.open == true && food.avail else eligibility.ok && food.avail

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp),
    ) {
        QuickoggTopBar(title = "Food Details", onBack = onBack)
        LazyColumn(
            contentPadding = PaddingValues(top = 8.dp, bottom = 120.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                FoodPhoto(
                    imageRes = food.imageRes,
                    contentDescription = food.name,
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(4f / 3f),
                )
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = food.name,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                    )
                    if (food.hindiName.isNotBlank()) {
                        Text(
                            text = food.hindiName,
                            style = MaterialTheme.typography.titleMedium,
                            color = QuickoggColors.current.wordmark,
                        )
                    }
                    if (rest != null) {
                        Text(
                            text = "from ${rest.name} • ${food.cat}",
                            style = MaterialTheme.typography.bodySmall,
                            color = QuickoggColors.current.muted,
                        )
                    }
                }
            }
            item {
                Text(
                    text = food.desc,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
            if (food.manualCheckNote != null) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = QuickoggColors.current.warnBg,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(12.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.WarningAmber,
                                contentDescription = null,
                                tint = QuickoggColors.current.warnFg,
                            )
                            Text(
                                text = food.manualCheckNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = QuickoggColors.current.warnFg,
                            )
                        }
                    }
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = QuickoggPricing.formatRupees(food.price),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                        )
                        if (food.unitLabel.isNotBlank()) {
                            Text(
                                text = food.unitLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = QuickoggColors.current.muted,
                            )
                        }
                    }
                    if (canOrder) {
                        QuantityStepper(
                            qty = state.detailQty,
                            onDecrease = { viewModel.setDetailQty(state.detailQty - 1) },
                            onIncrease = { viewModel.setDetailQty(state.detailQty + 1) },
                        )
                    } else {
                        StatusPill(text = "Unavailable", tone = PillTone.BAD)
                    }
                }
            }
            if (tripReady && !eligibility.ok) {
                item {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = QuickoggColors.current.warnBg,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = eligibility.message,
                            style = MaterialTheme.typography.bodySmall,
                            color = QuickoggColors.current.warnFg,
                            modifier = Modifier.padding(12.dp),
                        )
                    }
                }
            }
            item {
                Button(
                    onClick = {
                        if (viewModel.addToCart(food, state.detailQty)) {
                            onBack()
                        }
                    },
                    enabled = canOrder,
                    shape = RoundedCornerShape(26.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("detail_add_to_cart"),
                ) {
                    Text(
                        text = "Add to Cart · ${QuickoggPricing.formatRupees(food.price * state.detailQty)}",
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyNoticeCard(
    text: String,
    buttonLabel: String,
    onAction: () -> Unit,
) {
    QuickoggCard {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Icon(
                imageVector = Icons.Default.Restaurant,
                contentDescription = null,
                tint = QuickoggColors.current.muted,
                modifier = Modifier.size(40.dp),
            )
            Text(
                text = text,
                style = MaterialTheme.typography.bodyMedium,
                color = QuickoggColors.current.muted,
                textAlign = TextAlign.Center,
            )
            Button(
                onClick = onAction,
                shape = RoundedCornerShape(22.dp),
                modifier = Modifier.height(48.dp),
            ) {
                Text(buttonLabel, style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}
