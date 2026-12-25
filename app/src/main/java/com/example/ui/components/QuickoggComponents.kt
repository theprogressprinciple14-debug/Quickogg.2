package com.example.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.AppScreen
import com.example.data.FoodItem
import com.example.data.PricingBreakdown
import com.example.data.QuickoggPricing
import com.example.data.Restaurant
import com.example.data.TripInfo
import com.example.ui.CartConflict
import com.example.ui.QuickoggViewModel
import com.example.ui.theme.Baloo2FontFamily
import com.example.ui.theme.QuickoggColors

@Composable
fun QuickoggLogoMark(
    size: Dp = 54.dp,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(size * 0.28f),
        color = MaterialTheme.colorScheme.primary,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Column(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .padding(start = size * 0.08f),
                verticalArrangement = Arrangement.spacedBy(size * 0.07f),
            ) {
                Box(
                    Modifier
                        .width(size * 0.16f)
                        .height((size * 0.055f).coerceAtLeast(2.dp))
                        .background(Color.White.copy(alpha = 0.65f), RoundedCornerShape(2.dp)),
                )
                Box(
                    Modifier
                        .width(size * 0.12f)
                        .height((size * 0.055f).coerceAtLeast(2.dp))
                        .background(Color.White.copy(alpha = 0.65f), RoundedCornerShape(2.dp)),
                )
                Box(
                    Modifier
                        .width(size * 0.16f)
                        .height((size * 0.055f).coerceAtLeast(2.dp))
                        .background(Color.White.copy(alpha = 0.65f), RoundedCornerShape(2.dp)),
                )
            }
            Text(
                text = "Q",
                color = Color.White,
                fontFamily = Baloo2FontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontSize = (size.value * 0.62f).sp,
                modifier = Modifier.offset(x = size * 0.06f, y = (-1).dp),
            )
        }
    }
}

@Composable
fun FoodPhoto(
    @DrawableRes imageRes: Int,
    contentDescription: String,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(16.dp),
) {
    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(id = imageRes)
    } else {
        null
    }
    AsyncImage(
        model = imageRes,
        contentDescription = contentDescription,
        placeholder = previewPainter,
        error = previewPainter,
        contentScale = ContentScale.Crop,
        modifier = modifier
            .clip(shape)
            .background(QuickoggColors.current.softGreen),
    )
}

@Composable
fun QuickoggTopBar(
    title: String,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    trailing: @Composable () -> Unit = { Spacer(Modifier.size(48.dp)) },
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            modifier = Modifier
                .size(48.dp)
                .testTag("back_button"),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, QuickoggColors.current.line),
            onClick = onBack,
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
        Text(
            text = title,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(horizontal = 8.dp),
        )
        Box(
            modifier = Modifier.size(48.dp),
            contentAlignment = Alignment.Center,
        ) {
            trailing()
        }
    }
}

@Composable
fun QuickoggCard(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, QuickoggColors.current.line),
        shadowElevation = 2.dp,
    ) {
        Box(modifier = Modifier.padding(14.dp)) {
            content()
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    tone: PillTone = PillTone.GREEN,
    modifier: Modifier = Modifier,
) {
    val colors = QuickoggColors.current
    val (bg, fg) = when (tone) {
        PillTone.GREEN -> colors.softGreen to colors.wordmark
        PillTone.WARN -> colors.warnBg to colors.warnFg
        PillTone.BAD -> colors.badBg to colors.badFg
        PillTone.BLUE -> colors.blueBg to colors.blueFg
    }
    Box(
        modifier = modifier
            .background(bg, RoundedCornerShape(12.dp))
            .padding(horizontal = 10.dp, vertical = 3.dp),
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            color = fg,
            maxLines = 1,
        )
    }
}

enum class PillTone { GREEN, WARN, BAD, BLUE }

@Composable
fun TripSummaryCard(
    trip: TripInfo,
    tripReady: Boolean,
    onEditTrip: () -> Unit,
    modifier: Modifier = Modifier,
) {
    QuickoggCard(modifier = modifier) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 10.dp),
            ) {
                if (tripReady) {
                    Text(
                        text = "Deliver at ${trip.stop}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "${trip.busName} · arrives ${QuickoggViewModel.formatClock(trip.arriveAtMillis)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = QuickoggColors.current.muted,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else {
                    Text(
                        text = "Where should we deliver?",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Text(
                        text = "Route: Raxaul → Patna",
                        style = MaterialTheme.typography.bodySmall,
                        color = QuickoggColors.current.muted,
                    )
                }
            }
            Button(
                onClick = onEditTrip,
                shape = RoundedCornerShape(22.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier
                    .height(48.dp)
                    .testTag("trip_action_button"),
            ) {
                Text(
                    text = if (tripReady) "Change" else "Set trip",
                    style = MaterialTheme.typography.labelLarge,
                )
            }
        }
    }
}

@Composable
fun QuantityStepper(
    qty: Int,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .background(QuickoggColors.current.softGreen, RoundedCornerShape(24.dp))
            .padding(horizontal = 2.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(
            onClick = onDecrease,
            modifier = Modifier.testTag("stepper_decrease"),
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(MaterialTheme.colorScheme.surface, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Remove,
                    contentDescription = "Decrease quantity",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
        Text(
            text = "$qty",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(horizontal = 4.dp),
        )
        IconButton(
            onClick = onIncrease,
            modifier = Modifier.testTag("stepper_increase"),
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .background(MaterialTheme.colorScheme.surface, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "Increase quantity",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
fun FoodItemRow(
    food: FoodItem,
    restaurant: Restaurant?,
    qtyInCart: Int,
    canOrder: Boolean,
    statusLabel: String?,
    showRestaurantName: Boolean,
    onOpenDetail: () -> Unit,
    onAdd: () -> Unit,
    onUpdateQty: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, QuickoggColors.current.line),
        shadowElevation = 2.dp,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier
                    .weight(1f)
                    .clickable(onClick = onOpenDetail)
                    .testTag("food_row_${food.id}"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                FoodPhoto(
                    imageRes = food.imageRes,
                    contentDescription = food.name,
                    modifier = Modifier.size(72.dp),
                    shape = RoundedCornerShape(16.dp),
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = food.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    if (food.hindiName.isNotBlank()) {
                        Text(
                            text = food.hindiName,
                            style = MaterialTheme.typography.labelSmall,
                            color = QuickoggColors.current.wordmark,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Text(
                        text = if (showRestaurantName && restaurant != null) restaurant.name else food.desc,
                        style = MaterialTheme.typography.bodySmall,
                        color = QuickoggColors.current.muted,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 2.dp),
                    ) {
                        Text(
                            text = QuickoggPricing.formatRupees(food.price),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (food.unitLabel.isNotBlank()) {
                            Text(
                                text = "/ ${food.unitLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = QuickoggColors.current.muted,
                            )
                        }
                    }
                    if (food.manualCheckNote != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.padding(top = 2.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Default.WarningAmber,
                                contentDescription = "Needs manual verification",
                                tint = QuickoggColors.current.warnFg,
                                modifier = Modifier.size(14.dp),
                            )
                            Text(
                                text = "Verify menu text",
                                style = MaterialTheme.typography.labelSmall,
                                color = QuickoggColors.current.warnFg,
                            )
                        }
                    }
                }
            }

            if (!canOrder && statusLabel != null) {
                StatusPill(text = statusLabel, tone = PillTone.BAD)
            } else if (qtyInCart > 0) {
                QuantityStepper(
                    qty = qtyInCart,
                    onDecrease = { onUpdateQty(qtyInCart - 1) },
                    onIncrease = { onUpdateQty(qtyInCart + 1) },
                )
            } else {
                Button(
                    onClick = onAdd,
                    shape = RoundedCornerShape(22.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("add_food_${food.id}"),
                ) {
                    Text(
                        text = "Add +",
                        style = MaterialTheme.typography.labelLarge,
                    )
                }
            }
        }
    }
}

@Composable
fun PricingBreakdownCard(
    pricing: PricingBreakdown,
    modifier: Modifier = Modifier,
) {
    QuickoggCard(modifier = modifier) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "Bill Details (Transparent Pricing)",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            PriceRow("Food Subtotal", QuickoggPricing.formatRupees(pricing.subtotal))
            PriceRow(
                label = if (pricing.subtotal <= QuickoggPricing.PLATFORM_FEE_THRESHOLD) {
                    "Platform Fee (up to ₹100)"
                } else {
                    "Platform Fee (above ₹100)"
                },
                value = QuickoggPricing.formatRupees(pricing.platformFee),
            )
            PriceRow("Delivery Charge (Bus Stop)", QuickoggPricing.formatRupees(pricing.deliveryCharge))
            HorizontalDivider(color = QuickoggColors.current.line)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(QuickoggColors.current.softGreen, RoundedCornerShape(14.dp))
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = "Final Total",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
                Text(
                    text = QuickoggPricing.formatRupees(pricing.finalTotal),
                    style = MaterialTheme.typography.headlineSmall,
                    color = QuickoggColors.current.wordmark,
                )
            }
            Text(
                text = "No hidden charges. Pay cash only on delivery (COD).",
                style = MaterialTheme.typography.labelSmall,
                color = QuickoggColors.current.muted,
            )
        }
    }
}

@Composable
private fun PriceRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
fun FloatingCartBar(
    itemCount: Int,
    subtotal: Int,
    onViewCart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onViewCart,
        shape = RoundedCornerShape(26.dp),
        color = QuickoggColors.current.wordmark,
        shadowElevation = 6.dp,
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .testTag("floating_cart_bar"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "$itemCount ${if (itemCount == 1) "item" else "items"}  |  ${QuickoggPricing.formatRupees(subtotal)}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.surface,
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Text(
                    text = "View cart",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.surface,
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.size(18.dp),
                )
            }
        }
    }
}

@Composable
fun QuickoggBottomNav(
    currentScreen: AppScreen,
    cartCount: Int,
    onSelectTab: (AppScreen) -> Unit,
    onOpenCart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.navigationBars)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(10.dp, RoundedCornerShape(30.dp)),
            shape = RoundedCornerShape(30.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, QuickoggColors.current.line),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                NavTabItem(
                    label = "Home",
                    icon = Icons.Default.Home,
                    selected = currentScreen == AppScreen.HOME,
                    onClick = { onSelectTab(AppScreen.HOME) },
                    testTag = "nav_home",
                    modifier = Modifier.weight(1f),
                )
                NavTabItem(
                    label = "Orders",
                    icon = Icons.Default.ReceiptLong,
                    selected = currentScreen == AppScreen.ORDERS,
                    onClick = { onSelectTab(AppScreen.ORDERS) },
                    testTag = "nav_orders",
                    modifier = Modifier.weight(1f),
                )
                NavTabItem(
                    label = "Profile",
                    icon = Icons.Default.Person,
                    selected = currentScreen == AppScreen.PROFILE,
                    onClick = { onSelectTab(AppScreen.PROFILE) },
                    testTag = "nav_profile",
                    modifier = Modifier.weight(1f),
                )
                Surface(
                    onClick = onOpenCart,
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .weight(1.15f)
                        .height(52.dp)
                        .testTag("nav_cart"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Default.ShoppingCart,
                                contentDescription = "Cart",
                                tint = MaterialTheme.colorScheme.onPrimary,
                                modifier = Modifier.size(20.dp),
                            )
                            Text(
                                text = "Cart",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimary,
                            )
                        }
                        if (cartCount > 0) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(top = 4.dp, end = 12.dp)
                                    .background(MaterialTheme.colorScheme.error, CircleShape)
                                    .border(1.5.dp, MaterialTheme.colorScheme.surface, CircleShape)
                                    .padding(horizontal = 5.dp, vertical = 1.dp),
                            ) {
                                Text(
                                    text = "$cartCount",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NavTabItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val tint = if (selected) MaterialTheme.colorScheme.primary else QuickoggColors.current.muted
    Column(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(22.dp),
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = tint,
        )
    }
}

@Composable
fun SingleRestaurantConflictDialog(
    conflict: CartConflict,
    existingRestaurantName: String,
    onClearAndAdd: () -> Unit,
    onKeepCart: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onKeepCart,
        title = {
            Text(
                text = "Start a new cart?",
                style = MaterialTheme.typography.headlineSmall,
            )
        },
        text = {
            Text(
                text = "Your cart has items from $existingRestaurantName. One order can contain food from one restaurant only.",
                style = MaterialTheme.typography.bodyMedium,
            )
        },
        confirmButton = {
            Button(
                onClick = onClearAndAdd,
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                modifier = Modifier.testTag("conflict_clear_add"),
            ) {
                Text("Clear cart and add")
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onKeepCart,
                modifier = Modifier.testTag("conflict_keep_cart"),
            ) {
                Text("Keep my cart")
            }
        },
    )
}

@Composable
fun QuickoggWordmarkHeader(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        QuickoggLogoMark(size = 56.dp)
        Column {
            Text(
                text = "Quickogg",
                fontFamily = Baloo2FontFamily,
                fontWeight = FontWeight.ExtraBold,
                fontStyle = FontStyle.Italic,
                fontSize = 36.sp,
                lineHeight = 36.sp,
                letterSpacing = (-1).sp,
                color = QuickoggColors.current.wordmark,
            )
            Text(
                text = "Order • Travel • Enjoy",
                style = MaterialTheme.typography.labelMedium,
                color = QuickoggColors.current.muted,
            )
        }
    }
}
