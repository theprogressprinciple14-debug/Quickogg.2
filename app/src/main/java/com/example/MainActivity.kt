package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppScreen
import com.example.data.QuickoggCatalog
import com.example.ui.QuickoggViewModel
import com.example.ui.components.FloatingCartBar
import com.example.ui.components.QuickoggBottomNav
import com.example.ui.components.SingleRestaurantConflictDialog
import com.example.ui.screens.CartScreen
import com.example.ui.screens.CategoriesScreen
import com.example.ui.screens.CategoryListScreen
import com.example.ui.screens.ConfirmOrderScreen
import com.example.ui.screens.FoodDetailScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OrderDetailsScreen
import com.example.ui.screens.OrdersScreen
import com.example.ui.screens.PaymentScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.RestaurantMenuScreen
import com.example.ui.screens.RestaurantsListScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.TripScreen
import com.example.ui.theme.QuickoggTheme
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            QuickoggTheme {
                QuickoggApp()
            }
        }
    }
}

private val NO_NAV_SCREENS = setOf(
    AppScreen.SPLASH,
    AppScreen.TRIP,
    AppScreen.FOOD_DETAIL,
    AppScreen.CART,
    AppScreen.DETAILS,
    AppScreen.PAYMENT,
    AppScreen.CONFIRM,
)

@Composable
fun QuickoggApp(viewModel: QuickoggViewModel = viewModel()) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val orders by viewModel.orders.collectAsStateWithLifecycle()

    LaunchedEffect(state.toastMessage) {
        if (state.toastMessage != null) {
            delay(2000)
            viewModel.dismissToast()
        }
    }

    if (state.screen != AppScreen.HOME && state.screen != AppScreen.SPLASH) {
        BackHandler {
            viewModel.goBack()
        }
    }

    if (state.screen == AppScreen.SPLASH) {
        SplashScreen()
        return
    }

    val showBottomNav = state.screen !in NO_NAV_SCREENS
    val showCartBar = showBottomNav &&
        state.cart.itemCount > 0 &&
        state.screen != AppScreen.ORDERS &&
        state.screen != AppScreen.PROFILE

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentAlignment = Alignment.TopCenter,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .windowInsetsPadding(WindowInsets.safeDrawing),
        ) {
            when (state.screen) {
                AppScreen.SPLASH -> SplashScreen()
                AppScreen.HOME -> HomeScreen(
                    state = state,
                    viewModel = viewModel,
                    onOpenCart = { viewModel.navigateTo(AppScreen.CART) },
                    onOpenTrip = { viewModel.navigateTo(AppScreen.TRIP) },
                    onOpenCategories = { viewModel.navigateTo(AppScreen.CATEGORIES) },
                    onOpenRestaurants = { viewModel.navigateTo(AppScreen.RESTAURANTS) },
                )
                AppScreen.CATEGORIES -> CategoriesScreen(
                    state = state,
                    viewModel = viewModel,
                    onBack = { viewModel.goBack() },
                )
                AppScreen.CATEGORY_LIST -> CategoryListScreen(
                    state = state,
                    viewModel = viewModel,
                    onBack = { viewModel.goBack() },
                    onOpenTrip = { viewModel.navigateTo(AppScreen.TRIP) },
                )
                AppScreen.RESTAURANTS -> RestaurantsListScreen(
                    state = state,
                    viewModel = viewModel,
                    onBack = { viewModel.goBack() },
                    onOpenTrip = { viewModel.navigateTo(AppScreen.TRIP) },
                )
                AppScreen.RESTAURANT_MENU -> RestaurantMenuScreen(
                    state = state,
                    viewModel = viewModel,
                    onBack = { viewModel.goBack() },
                    onOpenTrip = { viewModel.navigateTo(AppScreen.TRIP) },
                )
                AppScreen.FOOD_DETAIL -> FoodDetailScreen(
                    state = state,
                    viewModel = viewModel,
                    onBack = { viewModel.goBack() },
                )
                AppScreen.TRIP -> TripScreen(
                    state = state,
                    viewModel = viewModel,
                    onBack = { viewModel.goBack() },
                )
                AppScreen.CART -> CartScreen(
                    state = state,
                    viewModel = viewModel,
                    onBack = { viewModel.goBack() },
                    onBrowseFood = { viewModel.selectTab(AppScreen.HOME) },
                    onOpenTrip = { viewModel.navigateTo(AppScreen.TRIP) },
                    onContinueDetails = { viewModel.navigateTo(AppScreen.DETAILS) },
                )
                AppScreen.DETAILS -> OrderDetailsScreen(
                    state = state,
                    viewModel = viewModel,
                    onBack = { viewModel.goBack() },
                    onOpenTrip = { viewModel.navigateTo(AppScreen.TRIP) },
                )
                AppScreen.PAYMENT -> PaymentScreen(
                    state = state,
                    viewModel = viewModel,
                    onBack = { viewModel.goBack() },
                )
                AppScreen.CONFIRM -> ConfirmOrderScreen(
                    order = orders.firstOrNull { it.oid == state.selectedOrderId },
                    state = state,
                    viewModel = viewModel,
                    onBackHome = { viewModel.selectTab(AppScreen.HOME) },
                )
                AppScreen.ORDERS -> OrdersScreen(
                    orders = orders,
                    onOpenOrder = { viewModel.openOrderTracking(it) },
                    onBrowseHome = { viewModel.selectTab(AppScreen.HOME) },
                )
                AppScreen.PROFILE -> ProfileScreen(
                    state = state,
                    viewModel = viewModel,
                )
            }

            if (showCartBar) {
                FloatingCartBar(
                    itemCount = state.cart.itemCount,
                    subtotal = viewModel.cartSubtotal(state.cart),
                    onViewCart = { viewModel.navigateTo(AppScreen.CART) },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                        .padding(start = 16.dp, end = 16.dp, bottom = 84.dp),
                )
            }

            if (showBottomNav) {
                QuickoggBottomNav(
                    currentScreen = state.screen,
                    cartCount = state.cart.itemCount,
                    onSelectTab = { viewModel.selectTab(it) },
                    onOpenCart = { viewModel.navigateTo(AppScreen.CART) },
                    modifier = Modifier.align(Alignment.BottomCenter),
                )
            }

            AnimatedVisibility(
                visible = state.toastMessage != null,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(bottom = 152.dp, start = 24.dp, end = 24.dp),
            ) {
                state.toastMessage?.let { msg ->
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = Color(0xFF10261A),
                        shadowElevation = 6.dp,
                    ) {
                        Text(
                            text = msg,
                            color = Color.White,
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp),
                        )
                    }
                }
            }
        }
    }

    state.cartConflict?.let { conflict ->
        val existingName = QuickoggCatalog.restaurantById(state.cart.restaurantId)?.name ?: "another restaurant"
        SingleRestaurantConflictDialog(
            conflict = conflict,
            existingRestaurantName = existingName,
            onClearAndAdd = { viewModel.resolveConflictClearAndAdd() },
            onKeepCart = { viewModel.dismissConflict() },
        )
    }
}
