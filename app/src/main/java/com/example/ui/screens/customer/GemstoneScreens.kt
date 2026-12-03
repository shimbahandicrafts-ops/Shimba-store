package com.example.ui.screens.customer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.GemstoneEntity
import com.example.data.local.ProductEntity
import com.example.ui.components.ShimbaMediaImage
import com.example.ui.components.StockStatusBadge
import com.example.ui.components.formatInr
import com.example.ui.theme.*

@Composable
fun GemstoneLibraryScreen(
    gemstones: List<GemstoneEntity>,
    onGemstoneClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var search by remember { mutableStateOf("") }
    val filtered = remember(gemstones, search) {
        val q = search.trim().lowercase()
        if (q.isEmpty()) gemstones
        else gemstones.filter {
            it.name.lowercase().contains(q) ||
                it.commonName.lowercase().contains(q) ||
                it.chakraInfo.lowercase().contains(q) ||
                it.traditionalBenefits.lowercase().contains(q)
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(ShimbaCream),
        contentPadding = PaddingValues(bottom = 24.dp)
    ) {
        item {
            Surface(color = ShimbaNavy) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Gemstone Information Library",
                        style = MaterialTheme.typography.headlineLarge,
                        color = ShimbaGoldLight
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Traditional wisdom, chakra guidance, care & direct bracelet shopping",
                        style = MaterialTheme.typography.bodySmall,
                        color = ShimbaCream.copy(alpha = 0.85f)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = search,
                        onValueChange = { search = it },
                        placeholder = { Text("Search Pyrite, Tiger Eye, Chakra...") },
                        leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedContainerColor = ShimbaWhite,
                            unfocusedContainerColor = ShimbaWhite
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("gemstone_search_input")
                    )
                }
            }
        }

        items(filtered, key = { it.id }) { gem ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp)
                    .clickable { onGemstoneClick(gem.id) }
                    .testTag("gem_list_card_${gem.id}"),
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
                border = BorderStroke(1.dp, ShimbaOutlineSubtle)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ShimbaMediaImage(
                        imageRef = gem.imageRef,
                        contentDescription = gem.name,
                        modifier = Modifier
                            .size(92.dp)
                            .clip(MaterialTheme.shapes.small)
                    )
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = gem.name,
                            style = MaterialTheme.typography.titleLarge,
                            color = ShimbaNavy
                        )
                        Text(
                            text = gem.commonName,
                            style = MaterialTheme.typography.labelMedium,
                            color = ShimbaGoldDark
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = gem.introduction,
                            style = MaterialTheme.typography.bodySmall,
                            color = ShimbaSlate,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            color = ShimbaCream,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = gem.chakraInfo,
                                style = MaterialTheme.typography.labelSmall,
                                color = ShimbaNavy,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Filled.ChevronRight,
                        contentDescription = "Open ${gem.name}",
                        tint = ShimbaGoldDark
                    )
                }
            }
        }
    }
}

@Composable
fun GemstoneDetailScreen(
    gemstone: GemstoneEntity?,
    allGemstones: List<GemstoneEntity>,
    matchingProducts: List<ProductEntity>,
    wishlistIds: Set<String>,
    onBack: () -> Unit,
    onProductClick: (String) -> Unit,
    onRelatedGemstoneClick: (String) -> Unit,
    onAddToCart: (ProductEntity, String) -> Unit,
    onBuyNow: (ProductEntity, String) -> Unit,
    onWishlistToggle: (String) -> Unit
) {
    if (gemstone == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = ShimbaGold)
        }
        return
    }

    val relatedEntities = remember(gemstone, allGemstones) {
        gemstone.relatedGemstoneList.mapNotNull { relName ->
            allGemstones.firstOrNull { it.name.equals(relName, ignoreCase = true) }
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ShimbaCream),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        // 1-3: Hero Photograph + Gemstone Name + Common Name
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
            ) {
                ShimbaMediaImage(
                    imageRef = gemstone.imageRef,
                    contentDescription = gemstone.name,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(
                                    ShimbaNavy.copy(alpha = 0.45f),
                                    Color.Transparent,
                                    ShimbaNavy.copy(alpha = 0.92f)
                                )
                            )
                        )
                )
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .padding(12.dp)
                        .minimumInteractiveComponentSize()
                        .background(ShimbaNavy.copy(alpha = 0.65f), RoundedCornerShape(50))
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = ShimbaWhite
                    )
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(18.dp)
                ) {
                    Surface(
                        color = ShimbaGold,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = gemstone.chakraInfo,
                            style = MaterialTheme.typography.labelSmall,
                            color = ShimbaNavy,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = gemstone.name,
                        style = MaterialTheme.typography.displayMedium,
                        color = ShimbaWhite
                    )
                    Text(
                        text = "Commonly known as: ${gemstone.commonName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ShimbaGoldLight
                    )
                }
            }
        }

        // 4-12: Full Traditional Knowledge Cards
        item {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                GemstoneInfoBlock(
                    icon = Icons.Filled.AutoAwesome,
                    title = "Introduction",
                    body = gemstone.introduction
                )
                GemstoneInfoBlock(
                    icon = Icons.Filled.MenuBook,
                    title = "Detailed Description",
                    body = gemstone.detailedDescription
                )
                GemstoneInfoBlock(
                    icon = Icons.Filled.Favorite,
                    title = "Traditional Benefits & Associations",
                    body = gemstone.traditionalBenefits
                )
                GemstoneInfoBlock(
                    icon = Icons.Filled.Brightness7,
                    title = "Chakra Information",
                    body = gemstone.chakraInfo
                )
                GemstoneInfoBlock(
                    icon = Icons.Filled.Spa,
                    title = "Spiritual Significance",
                    body = gemstone.spiritualSignificance
                )
                GemstoneInfoBlock(
                    icon = Icons.Filled.Style,
                    title = "Traditional Uses",
                    body = gemstone.traditionalUses
                )
                GemstoneInfoBlock(
                    icon = Icons.Filled.CheckCircle,
                    title = "How to Wear",
                    body = gemstone.howToWear
                )
                GemstoneInfoBlock(
                    icon = Icons.Filled.WbSunny,
                    title = "How to Use",
                    body = gemstone.howToUse
                )
                GemstoneInfoBlock(
                    icon = Icons.Filled.CleanHands,
                    title = "Cleaning & Care Instructions",
                    body = gemstone.cleaningAndCare
                )

                // Mandatory Traditional Beliefs Disclaimer
                Surface(
                    color = ShimbaNavyElevated,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, ShimbaGold.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.Top
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Info,
                            contentDescription = "Disclaimer",
                            tint = ShimbaGold,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(id = R.string.gemstone_disclaimer),
                            style = MaterialTheme.typography.bodySmall,
                            color = ShimbaCream
                        )
                    }
                }
            }
        }

        // 13: Direct Shopping on Gemstone Page (All matching products with bracelet size, Add to Cart, Buy Now, Wishlist)
        item {
            Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                Text(
                    text = "Shop ${gemstone.name} Jewellery",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ShimbaNavy
                )
                Text(
                    text = "Select your bracelet size and order directly with UPI",
                    style = MaterialTheme.typography.bodySmall,
                    color = ShimbaSlate
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        if (matchingProducts.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    colors = CardDefaults.cardColors(containerColor = ShimbaWhite)
                ) {
                    Text(
                        text = "New ${gemstone.name} pieces are currently being crafted by our artisans.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ShimbaSlate,
                        modifier = Modifier.padding(16.dp)
                    )
                }
            }
        } else {
            items(matchingProducts, key = { it.id }) { prod ->
                DirectGemstoneProductCard(
                    product = prod,
                    isWishlisted = wishlistIds.contains(prod.id),
                    onProductClick = { onProductClick(prod.id) },
                    onWishlistToggle = { onWishlistToggle(prod.id) },
                    onAddToCart = { size -> onAddToCart(prod, size) },
                    onBuyNow = { size -> onBuyNow(prod, size) }
                )
            }
        }

        // 14: Related Gemstones
        if (relatedEntities.isNotEmpty()) {
            item {
                Spacer(modifier = Modifier.height(18.dp))
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    Text(
                        text = "Related Gemstones",
                        style = MaterialTheme.typography.headlineSmall,
                        color = ShimbaNavy
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        relatedEntities.forEach { rel ->
                            AssistChip(
                                onClick = { onRelatedGemstoneClick(rel.id) },
                                label = { Text("${rel.name} • ${rel.chakraInfo.substringBefore(" Chakra")}") },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.Diamond,
                                        contentDescription = null,
                                        tint = ShimbaGoldDark,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GemstoneInfoBlock(
    icon: ImageVector,
    title: String,
    body: String
) {
    Card(
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
        border = BorderStroke(1.dp, ShimbaOutlineSubtle)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = ShimbaGoldDark,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = ShimbaNavy
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = ShimbaInk
            )
        }
    }
}

@Composable
private fun DirectGemstoneProductCard(
    product: ProductEntity,
    isWishlisted: Boolean,
    onProductClick: () -> Unit,
    onWishlistToggle: () -> Unit,
    onAddToCart: (String) -> Unit,
    onBuyNow: (String) -> Unit
) {
    val sizes = product.sizeList.ifEmpty { listOf("6.5 in", "7.0 in", "7.5 in", "8.0 in") }
    var selectedSize by remember(product.id) { mutableStateOf(sizes.first()) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .clickable(onClick = onProductClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
        border = BorderStroke(1.dp, ShimbaOutline)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                ShimbaMediaImage(
                    imageRef = product.imageList.firstOrNull() ?: "cat_gemstone",
                    contentDescription = product.name,
                    modifier = Modifier
                        .size(92.dp)
                        .clip(MaterialTheme.shapes.small)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        StockStatusBadge(product.stockStatus, product.availableQuantity)
                        IconButton(
                            onClick = onWishlistToggle,
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(
                                imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                contentDescription = "Wishlist",
                                tint = if (isWishlisted) ShimbaCrimson else ShimbaNavy
                            )
                        }
                    }
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = ShimbaInk
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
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
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text("Bracelet Size:", style = MaterialTheme.typography.labelMedium, color = ShimbaSlate)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                sizes.forEach { size ->
                    FilterChip(
                        selected = selectedSize == size,
                        onClick = { selectedSize = size },
                        label = { Text(size) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { onAddToCart(selectedSize) },
                    enabled = product.isAvailableToBuy,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (product.isAvailableToBuy) "Add to Cart" else "Out of Stock")
                }
                Button(
                    onClick = { onBuyNow(selectedSize) },
                    enabled = product.isAvailableToBuy,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ShimbaNavy,
                        contentColor = ShimbaGoldLight
                    ),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Buy Now")
                }
            }
        }
    }
}
