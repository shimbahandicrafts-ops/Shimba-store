package com.example.ui.components

import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.ProductEntity
import com.example.data.model.StockStatus
import com.example.ui.theme.*
import java.text.NumberFormat
import java.util.Locale

fun formatInr(amount: Double): String {
    val nf = NumberFormat.getNumberInstance(Locale("en", "IN"))
    nf.maximumFractionDigits = 0
    return "₹${nf.format(kotlin.math.round(amount).toLong())}"
}

fun resolveBundledDrawable(imageRef: String): Int? = when (imageRef.trim()) {
    "hero_shimba" -> R.drawable.img_hero_shimba_1796280603224
    "cat_gemstone" -> R.drawable.img_cat_gemstone_1796280604469
    "cat_handmade" -> R.drawable.img_cat_handmade_1796280603532
    "cat_statues" -> R.drawable.img_cat_statues_1796280604405
    "logo_shimba" -> R.drawable.shimba_icon_fg_1796280601143
    else -> null
}

@Composable
fun ShimbaMediaImage(
    imageRef: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val bundled = resolveBundledDrawable(imageRef)
    if (bundled != null) {
        Image(
            painter = painterResource(id = bundled),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    } else if (imageRef.isNotBlank()) {
        AsyncImage(
            model = Uri.parse(imageRef),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale,
            placeholder = painterResource(id = R.drawable.img_cat_gemstone_1796280604469),
            error = painterResource(id = R.drawable.img_cat_gemstone_1796280604469)
        )
    } else {
        Image(
            painter = painterResource(id = R.drawable.img_cat_gemstone_1796280604469),
            contentDescription = contentDescription,
            modifier = modifier,
            contentScale = contentScale
        )
    }
}

@Composable
fun ShimbaBrandCrest(modifier: Modifier = Modifier) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
    ) {
        Image(
            painter = painterResource(id = R.drawable.shimba_icon_fg_1796280601143),
            contentDescription = "Shimba Handicrafts & Jewellery Crest",
            modifier = Modifier
                .size(38.dp)
                .clip(CircleShape)
                .border(1.5.dp, ShimbaGold, CircleShape),
            contentScale = ContentScale.Crop
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = "SHIMBA",
                style = MaterialTheme.typography.titleLarge.copy(
                    color = ShimbaGoldLight,
                    fontWeight = FontWeight.Bold
                )
            )
            Text(
                text = "Handcrafted by Nature. Made for You.",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = ShimbaCream.copy(alpha = 0.85f)
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun StockStatusBadge(status: StockStatus, quantity: Int, modifier: Modifier = Modifier) {
    val (bg, fg, label) = when (status) {
        StockStatus.IN_STOCK -> Triple(ShimbaEmeraldBg, ShimbaEmerald, "In Stock")
        StockStatus.LOW_STOCK -> Triple(ShimbaAmberBg, ShimbaAmber, "Only $quantity left")
        StockStatus.OUT_OF_STOCK -> Triple(ShimbaCrimsonBg, ShimbaCrimson, "Out of Stock")
        StockStatus.COMING_SOON -> Triple(ShimbaCream, ShimbaNavy, "Coming Soon")
        StockStatus.DISCONTINUED -> Triple(ShimbaOutlineSubtle, ShimbaSlate, "Discontinued")
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        modifier = modifier
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
            color = fg,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun LuxurySectionHeader(
    title: String,
    subtitle: String? = null,
    actionLabel: String? = null,
    onActionClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Bottom
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = ShimbaInk
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = ShimbaSlate
                )
            }
        }
        if (actionLabel != null && onActionClick != null) {
            TextButton(
                onClick = onActionClick,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text(
                    text = actionLabel,
                    style = MaterialTheme.typography.labelLarge,
                    color = ShimbaGoldDark
                )
            }
        }
    }
}

@Composable
fun ProductShowcaseCard(
    product: ProductEntity,
    isWishlisted: Boolean,
    onProductClick: () -> Unit,
    onWishlistToggle: () -> Unit,
    onQuickAdd: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("product_card_${product.id}")
            .clickable(onClick = onProductClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
        border = BorderStroke(1.dp, ShimbaOutlineSubtle),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(168.dp)
            ) {
                ShimbaMediaImage(
                    imageRef = product.imageList.firstOrNull() ?: "cat_gemstone",
                    contentDescription = product.name,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = 0.22f))
                            )
                        )
                )
                if (product.discountPercent > 0) {
                    Surface(
                        color = ShimbaNavy,
                        shape = RoundedCornerShape(50),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(10.dp)
                    ) {
                        Text(
                            text = "${product.discountPercent}% OFF",
                            style = MaterialTheme.typography.labelSmall,
                            color = ShimbaGoldLight,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                IconButton(
                    onClick = onWishlistToggle,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("wishlist_btn_${product.id}")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = ShimbaWhite.copy(alpha = 0.9f),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = if (isWishlisted) "Remove from wishlist" else "Save to wishlist",
                                tint = if (isWishlisted) ShimbaCrimson else ShimbaNavy,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                StockStatusBadge(
                    status = product.stockStatus,
                    quantity = product.availableQuantity,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(10.dp)
                )
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = product.subCategory.uppercase(),
                    style = MaterialTheme.typography.labelSmall,
                    color = ShimbaGoldDark,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = product.name,
                    style = MaterialTheme.typography.titleMedium,
                    color = ShimbaInk,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = formatInr(product.effectivePriceInr),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = ShimbaNavy
                    )
                    if (product.discountPercent > 0) {
                        Text(
                            text = formatInr(product.priceInr),
                            style = MaterialTheme.typography.bodySmall.copy(
                                textDecoration = TextDecoration.LineThrough
                            ),
                            color = ShimbaSlate
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Filled.Star,
                            contentDescription = "Rating",
                            tint = ShimbaGold,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = String.format(Locale.US, "%.1f", product.rating),
                            style = MaterialTheme.typography.labelSmall,
                            color = ShimbaSlate
                        )
                    }
                    FilledTonalButton(
                        onClick = onQuickAdd,
                        enabled = product.isAvailableToBuy,
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        colors = ButtonDefaults.filledTonalButtonColors(
                            containerColor = ShimbaNavy,
                            contentColor = ShimbaGoldLight,
                            disabledContainerColor = ShimbaOutlineSubtle,
                            disabledContentColor = ShimbaSlate
                        ),
                        modifier = Modifier
                            .heightIn(min = 36.dp)
                            .testTag("quick_add_${product.id}")
                    ) {
                        Text(
                            text = if (product.isAvailableToBuy) "Add to Bag" else "Unavailable",
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }
        }
    }
}
