package com.example.ui.screens.customer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.GemstoneEntity
import com.example.data.local.ProductEntity
import com.example.data.local.TestimonialEntity
import com.example.data.model.MainCategory
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun HomeScreen(
    products: List<ProductEntity>,
    gemstones: List<GemstoneEntity>,
    testimonials: List<TestimonialEntity>,
    wishlistIds: Set<String>,
    unreadNotifCount: Int,
    onCategoryClick: (MainCategory) -> Unit,
    onExploreAllClick: () -> Unit,
    onGemstoneClick: (String) -> Unit,
    onViewAllGemstonesClick: () -> Unit,
    onProductClick: (String) -> Unit,
    onWishlistToggle: (String) -> Unit,
    onQuickAdd: (ProductEntity) -> Unit,
    onTestimonialsClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onSupportClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val featuredProducts = products.filter { it.isFeatured }.ifEmpty { products.take(6) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ShimbaCream),
        contentPadding = PaddingValues(bottom = 28.dp)
    ) {
        // Luxury Navy Top Brand Header
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(listOf(ShimbaNavy, ShimbaNavyElevated))
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ShimbaBrandCrest(modifier = Modifier.weight(1f))
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = onNotificationsClick,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("home_notifications_btn")
                        ) {
                            BadgedBox(
                                badge = {
                                    if (unreadNotifCount > 0) {
                                        Badge(containerColor = ShimbaGold) {
                                            Text(
                                                text = unreadNotifCount.toString(),
                                                color = ShimbaNavy
                                            )
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Notifications,
                                    contentDescription = "Notifications",
                                    tint = ShimbaGoldLight
                                )
                            }
                        }
                        IconButton(
                            onClick = onSupportClick,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("home_support_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.SupportAgent,
                                contentDescription = "Customer Support & Policies",
                                tint = ShimbaGoldLight
                            )
                        }
                    }
                }
            }
        }

        // Hero Editorial Showcase Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .height(230.dp)
                    .clip(MaterialTheme.shapes.large)
                    .border(1.dp, ShimbaGold.copy(alpha = 0.5f), MaterialTheme.shapes.large)
                    .clickable(onClick = onExploreAllClick)
                    .testTag("home_hero_banner")
            ) {
                ShimbaMediaImage(
                    imageRef = "hero_shimba",
                    contentDescription = "Shimba Handicrafts & Jewellery Showcase",
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    ShimbaNavy.copy(alpha = 0.92f),
                                    ShimbaNavy.copy(alpha = 0.58f),
                                    Color.Transparent
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(20.dp)
                        .fillMaxWidth(0.78f)
                ) {
                    Surface(
                        color = ShimbaGold.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, ShimbaGold),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "UPI-PROTECTED LUXURY BOUTIQUE",
                            style = MaterialTheme.typography.labelSmall,
                            color = ShimbaGoldLight,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Handcrafted by Nature.\nMade for You.",
                        style = MaterialTheme.typography.displayMedium,
                        color = ShimbaWhite
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Authentic gemstones, artisan jewellery & sacred brass statues.",
                        style = MaterialTheme.typography.bodySmall,
                        color = ShimbaCream.copy(alpha = 0.9f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onExploreAllClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ShimbaGold,
                            contentColor = ShimbaNavy
                        ),
                        shape = RoundedCornerShape(50),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text("Explore Collection", style = MaterialTheme.typography.labelLarge)
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // 4 Main Shopping Categories
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                LuxurySectionHeader(
                    title = "Shop by Category",
                    subtitle = "Four curated worlds of natural stone & artisan craft",
                    actionLabel = "All Items",
                    onActionClick = onExploreAllClick
                )
                Spacer(modifier = Modifier.height(12.dp))
                val categories = MainCategory.entries
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    for (rowIndex in categories.indices step 2) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CategoryHighlightTile(
                                category = categories[rowIndex],
                                onClick = { onCategoryClick(categories[rowIndex]) },
                                modifier = Modifier.weight(1f)
                            )
                            if (rowIndex + 1 < categories.size) {
                                CategoryHighlightTile(
                                    category = categories[rowIndex + 1],
                                    onClick = { onCategoryClick(categories[rowIndex + 1]) },
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        // Gemstone Information Library Carousel
        item {
            Spacer(modifier = Modifier.height(22.dp))
            LuxurySectionHeader(
                title = "Gemstone Information Library",
                subtitle = "Explore origins, chakras, care & shop matching pieces",
                actionLabel = "Explore All",
                onActionClick = onViewAllGemstonesClick,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(gemstones, key = { it.id }) { gem ->
                    Card(
                        modifier = Modifier
                            .width(176.dp)
                            .clickable { onGemstoneClick(gem.id) }
                            .testTag("home_gem_${gem.id}"),
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = ShimbaNavy),
                        border = BorderStroke(1.dp, ShimbaGold.copy(alpha = 0.45f))
                    ) {
                        Column {
                            ShimbaMediaImage(
                                imageRef = gem.imageRef,
                                contentDescription = gem.name,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(104.dp)
                            )
                            Column(modifier = Modifier.padding(12.dp)) {
                                Text(
                                    text = gem.name,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ShimbaGoldLight,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = gem.chakraInfo,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ShimbaCream.copy(alpha = 0.8f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Read Guide & Shop →",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = ShimbaGold
                                )
                            }
                        }
                    }
                }
            }
        }

        // Featured Creations
        item {
            Spacer(modifier = Modifier.height(24.dp))
            LuxurySectionHeader(
                title = "Signature Creations",
                subtitle = "Hand-selected crystals, heritage jewellery & idols",
                actionLabel = "Browse Shop",
                onActionClick = onExploreAllClick,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
            Spacer(modifier = Modifier.height(12.dp))
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(featuredProducts, key = { it.id }) { product ->
                    ProductShowcaseCard(
                        product = product,
                        isWishlisted = wishlistIds.contains(product.id),
                        onProductClick = { onProductClick(product.id) },
                        onWishlistToggle = { onWishlistToggle(product.id) },
                        onQuickAdd = { onQuickAdd(product) },
                        modifier = Modifier.width(210.dp)
                    )
                }
            }
        }

        // Loved by Our Customers – Real Stories, Real Smiles (Admin-only published stories)
        item {
            Spacer(modifier = Modifier.height(24.dp))
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                LuxurySectionHeader(
                    title = "Loved by Our Customers",
                    subtitle = "Real Stories, Real Smiles — Verified by Shimba Admin",
                    actionLabel = "View All",
                    onActionClick = onTestimonialsClick
                )
                Spacer(modifier = Modifier.height(12.dp))
                if (testimonials.isEmpty()) {
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
                        border = BorderStroke(1.dp, ShimbaOutlineSubtle)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = ShimbaCream,
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = ShimbaGoldDark
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Authentic Customer Stories",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ShimbaInk
                                )
                                Text(
                                    text = "Only verified customer stories published by the Shimba Admin with permission appear here.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ShimbaSlate
                                )
                            }
                        }
                    }
                } else {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(testimonials.take(5), key = { it.id }) { story ->
                            Card(
                                modifier = Modifier
                                    .width(250.dp)
                                    .clickable(onClick = onTestimonialsClick),
                                shape = MaterialTheme.shapes.medium,
                                colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
                                border = BorderStroke(1.dp, ShimbaOutlineSubtle)
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    if (story.imageRef.isNotBlank()) {
                                        ShimbaMediaImage(
                                            imageRef = story.imageRef,
                                            contentDescription = "Customer story",
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(120.dp)
                                                .clip(MaterialTheme.shapes.small)
                                        )
                                        Spacer(modifier = Modifier.height(8.dp))
                                    }
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        repeat(story.rating.coerceIn(1, 5)) {
                                            Icon(
                                                imageVector = Icons.Filled.Star,
                                                contentDescription = null,
                                                tint = ShimbaGold,
                                                modifier = Modifier.size(14.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = "\"${story.caption}\"",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = ShimbaInk,
                                        maxLines = 3,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = if (story.isAnonymous) "— Verified Buyer" else "— ${story.customerName}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = ShimbaGoldDark
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Brand Footer Banner
        item {
            Spacer(modifier = Modifier.height(24.dp))
            Surface(
                color = ShimbaNavy,
                shape = MaterialTheme.shapes.medium,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "SHIMBA – Handcrafted by Nature. Made for You.",
                        style = MaterialTheme.typography.titleMedium,
                        color = ShimbaGoldLight
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "100% UPI-Protected Payments • Genuine Natural Stones • Direct Artisan Care",
                        style = MaterialTheme.typography.bodySmall,
                        color = ShimbaCream.copy(alpha = 0.85f)
                    )
                }
            }
        }
    }
}

@Composable
private fun CategoryHighlightTile(
    category: MainCategory,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val imgRef = when (category) {
        MainCategory.GEMSTONE_JEWELLERY -> "cat_gemstone"
        MainCategory.HANDMADE_JEWELLERY -> "cat_handmade"
        MainCategory.SPIRITUAL_STATUES -> "cat_statues"
        MainCategory.HANDMADE_SCULPTURES -> "hero_shimba"
    }
    Card(
        modifier = modifier
            .height(148.dp)
            .clickable(onClick = onClick)
            .testTag("category_tile_${category.name}"),
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.dp, ShimbaGold.copy(alpha = 0.35f))
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            ShimbaMediaImage(
                imageRef = imgRef,
                contentDescription = category.displayName,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                ShimbaNavy.copy(alpha = 0.15f),
                                ShimbaNavy.copy(alpha = 0.88f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(12.dp)
            ) {
                Text(
                    text = category.displayName,
                    style = MaterialTheme.typography.titleMedium,
                    color = ShimbaWhite,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = category.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = ShimbaGoldLight,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
