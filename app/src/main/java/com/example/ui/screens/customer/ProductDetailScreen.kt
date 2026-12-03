package com.example.ui.screens.customer

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.local.ProductEntity
import com.example.ui.components.ProductShowcaseCard
import com.example.ui.components.ShimbaMediaImage
import com.example.ui.components.StockStatusBadge
import com.example.ui.components.formatInr
import com.example.ui.theme.*
import java.util.Locale

@Composable
fun ProductDetailScreen(
    product: ProductEntity?,
    relatedProducts: List<ProductEntity>,
    wishlistIds: Set<String>,
    onBack: () -> Unit,
    onAddToCart: (ProductEntity, String, String, Int) -> Unit,
    onBuyNow: (ProductEntity, String, Int) -> Unit,
    onWishlistToggle: (String) -> Unit,
    onProductClick: (String) -> Unit,
    onOpenGemstoneGuide: ((String) -> Unit)? = null
) {
    if (product == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = ShimbaGold)
        }
        return
    }

    val context = LocalContext.current
    val images = product.imageList.ifEmpty { listOf("cat_gemstone") }
    val pagerState = rememberPagerState(pageCount = { images.size })
    var zoomImageRef by remember { mutableStateOf<String?>(null) }

    val sizes = product.sizeList
    var selectedSize by remember(product.id) { mutableStateOf(sizes.firstOrNull() ?: "") }
    val variations = product.variationList
    var selectedVariation by remember(product.id) { mutableStateOf(variations.firstOrNull() ?: "") }
    var quantity by remember(product.id) { mutableIntStateOf(1) }

    val isWishlisted = wishlistIds.contains(product.id)

    Scaffold(
        containerColor = ShimbaCream,
        bottomBar = {
            Surface(
                color = ShimbaWhite,
                shadowElevation = 10.dp,
                border = BorderStroke(1.dp, ShimbaOutlineSubtle)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    OutlinedButton(
                        onClick = { onAddToCart(product, selectedSize, selectedVariation, quantity) },
                        enabled = product.isAvailableToBuy,
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("detail_add_to_cart_btn")
                    ) {
                        Text(if (product.isAvailableToBuy) "Add to Cart" else product.stockStatus.label)
                    }
                    Button(
                        onClick = { onBuyNow(product, selectedSize, quantity) },
                        enabled = product.isAvailableToBuy,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = ShimbaNavy,
                            contentColor = ShimbaGoldLight
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp)
                            .testTag("detail_buy_now_btn")
                    ) {
                        Text("Buy Now (UPI)")
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            // Multi-Photo Gallery with Zoom trigger
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(310.dp)
                        .background(ShimbaNavy)
                ) {
                    HorizontalPager(state = pagerState, modifier = Modifier.fillMaxSize()) { page ->
                        ShimbaMediaImage(
                            imageRef = images[page],
                            contentDescription = "${product.name} photo ${page + 1}",
                            modifier = Modifier
                                .fillMaxSize()
                                .clickable { zoomImageRef = images[page] }
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .background(ShimbaNavy.copy(alpha = 0.72f), CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back",
                                tint = ShimbaWhite
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            IconButton(
                                onClick = {
                                    val shareText = "${product.name} (${product.sku}) — ${formatInr(product.effectivePriceInr)} at Shimba Handicrafts & Jewellery. Handcrafted by Nature. Made for You."
                                    val intent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareText)
                                    }
                                    context.startActivity(Intent.createChooser(intent, "Share Shimba Creation"))
                                },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .background(ShimbaNavy.copy(alpha = 0.72f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Share,
                                    contentDescription = "Share product",
                                    tint = ShimbaWhite
                                )
                            }
                            IconButton(
                                onClick = { onWishlistToggle(product.id) },
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .background(ShimbaNavy.copy(alpha = 0.72f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Wishlist",
                                    tint = if (isWishlisted) ShimbaCrimson else ShimbaWhite
                                )
                            }
                        }
                    }

                    // Page indicator + Tap to zoom chip
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            color = ShimbaNavy.copy(alpha = 0.78f),
                            shape = RoundedCornerShape(50),
                            modifier = Modifier.clickable { zoomImageRef = images[pagerState.currentPage] }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.ZoomIn,
                                    contentDescription = null,
                                    tint = ShimbaGoldLight,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Tap photo to zoom",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ShimbaWhite
                                )
                            }
                        }
                        if (images.size > 1) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                repeat(images.size) { i ->
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(if (pagerState.currentPage == i) ShimbaGold else ShimbaWhite.copy(alpha = 0.5f))
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Title, SKU, Pricing & Stock
            item {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${product.category.displayName} • ${product.subCategory}",
                            style = MaterialTheme.typography.labelMedium,
                            color = ShimbaGoldDark
                        )
                        StockStatusBadge(product.stockStatus, product.availableQuantity)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = product.name,
                        style = MaterialTheme.typography.headlineLarge,
                        color = ShimbaInk
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "SKU: ${product.sku}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ShimbaSlate
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Star, contentDescription = null, tint = ShimbaGold, modifier = Modifier.size(15.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = String.format(Locale.US, "%.1f", product.rating),
                                style = MaterialTheme.typography.labelMedium,
                                color = ShimbaInk
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = formatInr(product.effectivePriceInr),
                            style = MaterialTheme.typography.displayMedium,
                            color = ShimbaNavy
                        )
                        if (product.discountPercent > 0) {
                            Text(
                                text = formatInr(product.priceInr),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    textDecoration = TextDecoration.LineThrough
                                ),
                                color = ShimbaSlate
                            )
                            Surface(color = ShimbaGoldLight, shape = RoundedCornerShape(50)) {
                                Text(
                                    text = "Save ${product.discountPercent}%",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ShimbaNavy,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = if (product.isAvailableToBuy) {
                            "Available stock: ${product.availableQuantity} unit(s) • UPI Only Checkout"
                        } else {
                            "Currently unavailable for purchase (${product.stockStatus.label})"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = if (product.isAvailableToBuy) ShimbaEmerald else ShimbaCrimson
                    )

                    if (product.gemstoneName.isNotBlank() && onOpenGemstoneGuide != null) {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedButton(
                            onClick = { onOpenGemstoneGuide(product.gemstoneName) },
                            border = BorderStroke(1.dp, ShimbaGoldDark)
                        ) {
                            Icon(Icons.Filled.Diamond, contentDescription = null, tint = ShimbaGoldDark, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Read ${product.gemstoneName} Traditional Guide", color = ShimbaNavy)
                        }
                    }

                    // Size & Variation Selectors
                    if (sizes.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(14.dp))
                        Text("Select Size", style = MaterialTheme.typography.titleSmall, color = ShimbaNavy)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            sizes.forEach { sz ->
                                FilterChip(
                                    selected = selectedSize == sz,
                                    onClick = { selectedSize = sz },
                                    label = { Text(sz) }
                                )
                            }
                        }
                    }

                    if (variations.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("Variation / Finish", style = MaterialTheme.typography.titleSmall, color = ShimbaNavy)
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            variations.forEach { v ->
                                FilterChip(
                                    selected = selectedVariation == v,
                                    onClick = { selectedVariation = v },
                                    label = { Text(v) }
                                )
                            }
                        }
                    }

                    if (product.isAvailableToBuy) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Quantity", style = MaterialTheme.typography.titleSmall, color = ShimbaNavy)
                            Spacer(modifier = Modifier.width(16.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, ShimbaOutline),
                                color = ShimbaWhite
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { if (quantity > 1) quantity-- },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Filled.Remove, contentDescription = "Decrease quantity")
                                    }
                                    Text(
                                        text = quantity.toString(),
                                        style = MaterialTheme.typography.titleMedium,
                                        modifier = Modifier.padding(horizontal = 8.dp)
                                    )
                                    IconButton(
                                        onClick = { if (quantity < product.availableQuantity) quantity++ },
                                        modifier = Modifier.minimumInteractiveComponentSize()
                                    ) {
                                        Icon(Icons.Filled.Add, contentDescription = "Increase quantity")
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Full Description & Statue/Sculpture/Artisan Specs Card
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
                        border = BorderStroke(1.dp, ShimbaOutlineSubtle)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text("Craftsmanship & Details", style = MaterialTheme.typography.headlineSmall, color = ShimbaNavy)
                            Text(product.description, style = MaterialTheme.typography.bodyMedium, color = ShimbaInk)

                            if (product.culturalSignificance.isNotBlank()) {
                                SpecBlock("Cultural & Spiritual Significance", product.culturalSignificance)
                            }
                            if (product.handcraftingProcess.isNotBlank()) {
                                SpecBlock("Handcrafting Process", product.handcraftingProcess)
                            }
                            if (product.artisanInfo.isNotBlank()) {
                                SpecBlock("Artisan Information", product.artisanInfo)
                            }
                            HorizontalDivider(color = ShimbaOutlineSubtle)
                            if (product.material.isNotBlank()) SpecRow("Material", product.material)
                            if (product.colourFinish.isNotBlank()) SpecRow("Colour & Finish", product.colourFinish)
                            if (product.heightCm > 0.0) SpecRow("Height", "${product.heightCm} cm")
                            if (product.widthCm > 0.0) SpecRow("Width", "${product.widthCm} cm")
                            if (product.lengthCm > 0.0) SpecRow("Length", "${product.lengthCm} cm")
                            if (product.weightGrams > 0.0) SpecRow("Weight", "${product.weightGrams.toInt()} g")
                            SpecRow("Product ID", product.id)

                            if (product.careInstructions.isNotBlank()) {
                                HorizontalDivider(color = ShimbaOutlineSubtle)
                                SpecBlock("Care Instructions", product.careInstructions)
                            }
                        }
                    }
                }
            }

            // Related Products
            if (relatedProducts.isNotEmpty()) {
                item {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Related Creations",
                        style = MaterialTheme.typography.headlineSmall,
                        color = ShimbaNavy,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(relatedProducts, key = { it.id }) { rel ->
                            ProductShowcaseCard(
                                product = rel,
                                isWishlisted = wishlistIds.contains(rel.id),
                                onProductClick = { onProductClick(rel.id) },
                                onWishlistToggle = { onWishlistToggle(rel.id) },
                                onQuickAdd = { onAddToCart(rel, rel.sizeList.firstOrNull() ?: "", "", 1) },
                                modifier = Modifier.width(196.dp)
                            )
                        }
                    }
                }
            }
        }
    }

    // Pinch/Pan Interactive Full-Screen Image Zoom Dialog
    if (zoomImageRef != null) {
        var scale by remember { mutableFloatStateOf(1f) }
        var offsetX by remember { mutableFloatStateOf(0f) }
        var offsetY by remember { mutableFloatStateOf(0f) }

        Dialog(
            onDismissRequest = { zoomImageRef = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                ShimbaMediaImage(
                    imageRef = zoomImageRef!!,
                    contentDescription = "Zoomed photograph of ${product.name}",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                scale = (scale * zoom).coerceIn(1f, 4f)
                                if (scale > 1f) {
                                    offsetX += pan.x
                                    offsetY += pan.y
                                } else {
                                    offsetX = 0f
                                    offsetY = 0f
                                }
                            }
                        }
                        .graphicsLayer(
                            scaleX = scale,
                            scaleY = scale,
                            translationX = offsetX,
                            translationY = offsetY
                        )
                )
                IconButton(
                    onClick = { zoomImageRef = null },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .minimumInteractiveComponentSize()
                        .background(ShimbaNavy.copy(alpha = 0.8f), CircleShape)
                ) {
                    Icon(Icons.Filled.Close, contentDescription = "Close zoom", tint = ShimbaWhite)
                }
                Text(
                    text = "Pinch & drag to inspect detail",
                    style = MaterialTheme.typography.labelMedium,
                    color = ShimbaGoldLight,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 28.dp)
                )
            }
        }
    }
}

@Composable
private fun SpecBlock(label: String, value: String) {
    Column {
        Text(label, style = MaterialTheme.typography.labelLarge, color = ShimbaGoldDark)
        Spacer(modifier = Modifier.height(2.dp))
        Text(value, style = MaterialTheme.typography.bodyMedium, color = ShimbaInk)
    }
}

@Composable
private fun SpecRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = ShimbaSlate)
        Text(value, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = ShimbaInk)
    }
}
