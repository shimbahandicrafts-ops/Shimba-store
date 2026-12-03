package com.example.ui.screens.admin

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Download
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.data.model.MainCategory
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentStatus
import com.example.data.model.StockStatus
import com.example.ui.components.formatInr
import com.example.ui.theme.*
import java.util.Calendar
import java.util.UUID

@Composable
fun AdminProductEditorDialog(
    existing: ProductEntity?,
    onDismiss: () -> Unit,
    onSave: (ProductEntity, Boolean) -> Unit
) {
    val context = LocalContext.current
    var sku by remember { mutableStateOf(existing?.sku ?: "SHM-NEW-${(100..999).random()}") }
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var category by remember { mutableStateOf(existing?.category ?: MainCategory.GEMSTONE_JEWELLERY) }
    var subCategory by remember { mutableStateOf(existing?.subCategory ?: category.subCategories.first()) }
    var gemstoneName by remember { mutableStateOf(existing?.gemstoneName ?: "") }
    var description by remember { mutableStateOf(existing?.description ?: "") }
    var culturalSig by remember { mutableStateOf(existing?.culturalSignificance ?: "") }
    var handcrafting by remember { mutableStateOf(existing?.handcraftingProcess ?: "") }
    var artisanInfo by remember { mutableStateOf(existing?.artisanInfo ?: "") }
    var material by remember { mutableStateOf(existing?.material ?: "") }
    var colourFinish by remember { mutableStateOf(existing?.colourFinish ?: "") }
    var heightCm by remember { mutableStateOf(if ((existing?.heightCm ?: 0.0) > 0) existing!!.heightCm.toString() else "") }
    var widthCm by remember { mutableStateOf(if ((existing?.widthCm ?: 0.0) > 0) existing!!.widthCm.toString() else "") }
    var lengthCm by remember { mutableStateOf(if ((existing?.lengthCm ?: 0.0) > 0) existing!!.lengthCm.toString() else "") }
    var weightGrams by remember { mutableStateOf(if ((existing?.weightGrams ?: 0.0) > 0) existing!!.weightGrams.toString() else "") }
    var price by remember { mutableStateOf(existing?.priceInr?.toInt()?.toString() ?: "1499") }
    var discountPrice by remember { mutableStateOf(existing?.discountPriceInr?.toInt()?.toString() ?: "") }
    var qty by remember { mutableStateOf(existing?.availableQuantity?.toString() ?: "10") }
    var stockStatus by remember { mutableStateOf(existing?.stockStatus ?: StockStatus.IN_STOCK) }
    var sizesCsv by remember { mutableStateOf(existing?.sizesCsv ?: "") }
    var variationsCsv by remember { mutableStateOf(existing?.variationsCsv ?: "") }
    var care by remember { mutableStateOf(existing?.careInstructions ?: "") }
    var imageRefs by remember { mutableStateOf(existing?.imageRefsCsv ?: "cat_gemstone") }
    var isFeatured by remember { mutableStateOf(existing?.isFeatured ?: false) }
    var notifyLaunch by remember { mutableStateOf(existing == null) }

    val multiPhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 5)
    ) { uris ->
        if (uris.isNotEmpty()) {
            uris.forEach { uri ->
                runCatching {
                    context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            }
            imageRefs = uris.joinToString("|") { it.toString() }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Add New Product" else "Edit Product") },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 460.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Product Name*") }, singleLine = true)
                OutlinedTextField(value = sku, onValueChange = { sku = it }, label = { Text("SKU*") }, singleLine = true)

                Text("Category", style = MaterialTheme.typography.labelMedium)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MainCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = {
                                category = cat
                                subCategory = cat.subCategories.first()
                            },
                            label = { Text(cat.shortName) }
                        )
                    }
                }
                OutlinedTextField(value = subCategory, onValueChange = { subCategory = it }, label = { Text("Subcategory") }, singleLine = true)
                if (category == MainCategory.GEMSTONE_JEWELLERY) {
                    OutlinedTextField(value = gemstoneName, onValueChange = { gemstoneName = it }, label = { Text("Gemstone (e.g. Pyrite)") }, singleLine = true)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = price, onValueChange = { price = it }, label = { Text("Price ₹*") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = discountPrice, onValueChange = { discountPrice = it }, label = { Text("Offer ₹") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = qty, onValueChange = { qty = it }, label = { Text("Stock*") }, singleLine = true, modifier = Modifier.weight(0.8f))
                }
                Text("Stock Status", style = MaterialTheme.typography.labelMedium)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    StockStatus.entries.forEach { st ->
                        FilterChip(selected = stockStatus == st, onClick = { stockStatus = st }, label = { Text(st.label) })
                    }
                }
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Description") }, minLines = 2)
                OutlinedTextField(value = culturalSig, onValueChange = { culturalSig = it }, label = { Text("Cultural / Religious Significance") })
                OutlinedTextField(value = handcrafting, onValueChange = { handcrafting = it }, label = { Text("Handcrafting Process") })
                OutlinedTextField(value = artisanInfo, onValueChange = { artisanInfo = it }, label = { Text("Artisan Info") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = material, onValueChange = { material = it }, label = { Text("Material") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = colourFinish, onValueChange = { colourFinish = it }, label = { Text("Colour/Finish") }, modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    OutlinedTextField(value = heightCm, onValueChange = { heightCm = it }, label = { Text("H (cm)") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = widthCm, onValueChange = { widthCm = it }, label = { Text("W (cm)") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = lengthCm, onValueChange = { lengthCm = it }, label = { Text("L (cm)") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = weightGrams, onValueChange = { weightGrams = it }, label = { Text("Wt (g)") }, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = sizesCsv, onValueChange = { sizesCsv = it }, label = { Text("Sizes (comma-separated)") })
                OutlinedTextField(value = variationsCsv, onValueChange = { variationsCsv = it }, label = { Text("Variations (comma-separated)") })
                OutlinedTextField(value = care, onValueChange = { care = it }, label = { Text("Care Instructions") })

                OutlinedButton(
                    onClick = {
                        multiPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Pick Product Photos (${imageRefs.split("|").size})")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isFeatured, onCheckedChange = { isFeatured = it })
                    Text("Featured on Home")
                }
                if (existing == null) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = notifyLaunch, onCheckedChange = { notifyLaunch = it })
                        Text("Send New Launch Notification")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val pVal = price.toDoubleOrNull() ?: 999.0
                    val dVal = discountPrice.toDoubleOrNull()
                    val qVal = qty.toIntOrNull()?.coerceAtLeast(0) ?: 0
                    val entity = ProductEntity(
                        id = existing?.id ?: "prod_${UUID.randomUUID().toString().take(10)}",
                        sku = sku.trim(),
                        name = name.trim().ifBlank { "Shimba Handcrafted Piece" },
                        category = category,
                        subCategory = subCategory.trim(),
                        gemstoneName = gemstoneName.trim(),
                        description = description.trim(),
                        culturalSignificance = culturalSig.trim(),
                        handcraftingProcess = handcrafting.trim(),
                        artisanInfo = artisanInfo.trim(),
                        material = material.trim(),
                        colourFinish = colourFinish.trim(),
                        heightCm = heightCm.toDoubleOrNull() ?: 0.0,
                        widthCm = widthCm.toDoubleOrNull() ?: 0.0,
                        lengthCm = lengthCm.toDoubleOrNull() ?: 0.0,
                        weightGrams = weightGrams.toDoubleOrNull() ?: 0.0,
                        priceInr = pVal,
                        discountPriceInr = dVal,
                        availableQuantity = qVal,
                        stockStatus = stockStatus,
                        sizesCsv = sizesCsv.trim(),
                        variationsCsv = variationsCsv.trim(),
                        careInstructions = care.trim(),
                        imageRefsCsv = imageRefs.ifBlank { "cat_gemstone" },
                        rating = existing?.rating ?: 5.0,
                        reviewCount = existing?.reviewCount ?: 0,
                        isFeatured = isFeatured,
                        createdAt = existing?.createdAt ?: System.currentTimeMillis()
                    )
                    onSave(entity, notifyLaunch)
                },
                colors = ButtonDefaults.buttonColors(containerColor = ShimbaNavy)
            ) {
                Text("Save Product", color = ShimbaGoldLight)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun AdminGemstoneEditorDialog(
    gemstone: GemstoneEntity,
    onDismiss: () -> Unit,
    onSave: (GemstoneEntity) -> Unit
) {
    var commonName by remember { mutableStateOf(gemstone.commonName) }
    var intro by remember { mutableStateOf(gemstone.introduction) }
    var description by remember { mutableStateOf(gemstone.detailedDescription) }
    var benefits by remember { mutableStateOf(gemstone.traditionalBenefits) }
    var chakra by remember { mutableStateOf(gemstone.chakraInfo) }
    var significance by remember { mutableStateOf(gemstone.spiritualSignificance) }
    var uses by remember { mutableStateOf(gemstone.traditionalUses) }
    var howToWear by remember { mutableStateOf(gemstone.howToWear) }
    var howToUse by remember { mutableStateOf(gemstone.howToUse) }
    var care by remember { mutableStateOf(gemstone.cleaningAndCare) }
    var related by remember { mutableStateOf(gemstone.relatedGemstonesCsv) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit ${gemstone.name}") },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 440.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = commonName, onValueChange = { commonName = it }, label = { Text("Common Name") })
                OutlinedTextField(value = chakra, onValueChange = { chakra = it }, label = { Text("Chakra Information") })
                OutlinedTextField(value = intro, onValueChange = { intro = it }, label = { Text("Introduction") }, minLines = 2)
                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text("Detailed Description") }, minLines = 2)
                OutlinedTextField(value = benefits, onValueChange = { benefits = it }, label = { Text("Traditional Benefits") }, minLines = 2)
                OutlinedTextField(value = significance, onValueChange = { significance = it }, label = { Text("Spiritual Significance") }, minLines = 2)
                OutlinedTextField(value = uses, onValueChange = { uses = it }, label = { Text("Traditional Uses") })
                OutlinedTextField(value = howToWear, onValueChange = { howToWear = it }, label = { Text("How to Wear") })
                OutlinedTextField(value = howToUse, onValueChange = { howToUse = it }, label = { Text("How to Use") })
                OutlinedTextField(value = care, onValueChange = { care = it }, label = { Text("Cleaning & Care") })
                OutlinedTextField(value = related, onValueChange = { related = it }, label = { Text("Related Gemstones (comma-separated)") })
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        gemstone.copy(
                            commonName = commonName.trim(),
                            introduction = intro.trim(),
                            detailedDescription = description.trim(),
                            traditionalBenefits = benefits.trim(),
                            chakraInfo = chakra.trim(),
                            spiritualSignificance = significance.trim(),
                            traditionalUses = uses.trim(),
                            howToWear = howToWear.trim(),
                            howToUse = howToUse.trim(),
                            cleaningAndCare = care.trim(),
                            relatedGemstonesCsv = related.trim()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = ShimbaNavy)
            ) {
                Text("Save Gemstone", color = ShimbaGoldLight)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun AdminOrderStatusDialog(
    order: OrderEntity,
    onDismiss: () -> Unit,
    onSave: (OrderStatus, String, String) -> Unit
) {
    var status by remember { mutableStateOf(order.orderStatus) }
    var courier by remember { mutableStateOf(order.courierName) }
    var tracking by remember { mutableStateOf(order.trackingNumber) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Update ${order.orderNumber}") },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text("Select Order Status", style = MaterialTheme.typography.labelMedium)
                OrderStatus.entries.forEach { st ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        RadioButton(selected = status == st, onClick = { status = st })
                        Text(st.label, style = MaterialTheme.typography.bodyMedium)
                    }
                }
                OutlinedTextField(value = courier, onValueChange = { courier = it }, label = { Text("Courier Partner (e.g. BlueDart)") }, singleLine = true)
                OutlinedTextField(value = tracking, onValueChange = { tracking = it }, label = { Text("Tracking Number") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(status, courier, tracking) },
                colors = ButtonDefaults.buttonColors(containerColor = ShimbaNavy)
            ) {
                Text("Update Order", color = ShimbaGoldLight)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun AdminTestimonialEditorDialog(
    existing: TestimonialEntity?,
    products: List<ProductEntity>,
    onDismiss: () -> Unit,
    onSave: (TestimonialEntity) -> Unit
) {
    val context = LocalContext.current
    var customerName by remember { mutableStateOf(existing?.customerName ?: "") }
    var isAnonymous by remember { mutableStateOf(existing?.isAnonymous ?: false) }
    var caption by remember { mutableStateOf(existing?.caption ?: "") }
    var rating by remember { mutableIntStateOf(existing?.rating ?: 5) }
    var mediaType by remember { mutableStateOf(existing?.mediaType ?: "PHOTO") }
    var imageRef by remember { mutableStateOf(existing?.imageRef ?: "") }
    var relatedProductId by remember { mutableStateOf(existing?.relatedProductId ?: "") }
    var relatedProductName by remember { mutableStateOf(existing?.relatedProductName ?: "") }
    var displayOrder by remember { mutableStateOf((existing?.displayOrder ?: 1).toString()) }
    var isFeatured by remember { mutableStateOf(existing?.isFeatured ?: false) }
    var isPublished by remember { mutableStateOf(existing?.isPublished ?: false) }
    var permissionConfirmed by remember { mutableStateOf(existing?.permissionConfirmed ?: false) }

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            imageRef = uri.toString()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (existing == null) "Upload Customer Testimonial" else "Edit Testimonial") },
        text = {
            Column(
                modifier = Modifier.heightIn(max = 460.dp).verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(value = customerName, onValueChange = { customerName = it }, label = { Text("Customer Name") }, enabled = !isAnonymous, singleLine = true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isAnonymous, onCheckedChange = { isAnonymous = it })
                    Text("Display as Anonymous Buyer")
                }
                OutlinedTextField(value = caption, onValueChange = { caption = it }, label = { Text("Testimonial Caption*") }, minLines = 2)
                Text("Media Type", style = MaterialTheme.typography.labelMedium)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("PHOTO", "WHATSAPP_REVIEW", "UNBOXING", "VIDEO").forEach { mt ->
                        FilterChip(selected = mediaType == mt, onClick = { mediaType = mt }, label = { Text(mt) })
                    }
                }
                OutlinedButton(
                    onClick = {
                        photoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (imageRef.isBlank()) "Pick Photo / WhatsApp Screenshot" else "Photo Selected ✓")
                }
                Text("Star Rating: $rating ★", style = MaterialTheme.typography.labelMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (1..5).forEach { r ->
                        FilterChip(selected = rating == r, onClick = { rating = r }, label = { Text("$r★") })
                    }
                }
                Text("Related Product", style = MaterialTheme.typography.labelMedium)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    products.take(8).forEach { p ->
                        FilterChip(
                            selected = relatedProductId == p.id,
                            onClick = {
                                relatedProductId = p.id
                                relatedProductName = p.name
                            },
                            label = { Text(p.name.take(18)) }
                        )
                    }
                }
                OutlinedTextField(value = displayOrder, onValueChange = { displayOrder = it }, label = { Text("Display Order") }, singleLine = true)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isFeatured, onCheckedChange = { isFeatured = it })
                    Text("Featured Story")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = permissionConfirmed, onCheckedChange = { permissionConfirmed = it })
                    Text("Customer permission obtained for name/photo/message", style = MaterialTheme.typography.bodySmall)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = isPublished, onCheckedChange = { isPublished = it })
                    Text("Publish to Customers")
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        TestimonialEntity(
                            id = existing?.id ?: "test_${UUID.randomUUID().toString().take(10)}",
                            customerName = if (isAnonymous) "Anonymous" else customerName.trim().ifBlank { "Customer" },
                            isAnonymous = isAnonymous,
                            caption = caption.trim(),
                            rating = rating,
                            relatedProductId = relatedProductId,
                            relatedProductName = relatedProductName,
                            imageRef = imageRef,
                            mediaType = mediaType,
                            isFeatured = isFeatured,
                            isPublished = isPublished,
                            displayOrder = displayOrder.toIntOrNull() ?: 1,
                            permissionConfirmed = permissionConfirmed,
                            createdAt = existing?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = ShimbaNavy)
            ) {
                Text("Save Testimonial", color = ShimbaGoldLight)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun AdminReportsAndCustomersTab(
    orders: List<OrderEntity>,
    orderItems: List<OrderItemEntity>,
    products: List<ProductEntity>,
    transactions: List<PaymentTransactionEntity>,
    customers: List<CustomerAccountEntity>,
    onExportCsv: () -> Unit
) {
    val now = System.currentTimeMillis()
    val oneDayMs = 86_400_000L
    val verifiedOrders = orders.filter { it.paymentStatus == PaymentStatus.VERIFIED }
    val dailySales = verifiedOrders.filter { now - it.createdAt <= oneDayMs }.sumOf { it.totalPayableInr }
    val weeklySales = verifiedOrders.filter { now - it.createdAt <= 7 * oneDayMs }.sumOf { it.totalPayableInr }
    val monthlySales = verifiedOrders.filter { now - it.createdAt <= 30 * oneDayMs }.sumOf { it.totalPayableInr }
    val totalRevenue = verifiedOrders.sumOf { it.totalPayableInr }

    val bestProducts = orderItems.groupBy { it.productName }
        .mapValues { (_, list) -> list.sumOf { it.quantity } to list.sumOf { it.unitPriceInr * it.quantity } }
        .entries.sortedByDescending { it.value.first }

    val bestGemstones = orderItems.filter { it.gemstoneName.isNotBlank() }
        .groupBy { it.gemstoneName }
        .mapValues { (_, list) -> list.sumOf { it.quantity } }
        .entries.sortedByDescending { it.value }

    // 7-day daily chart buckets
    val dailyBuckets = remember(verifiedOrders) {
        val cal = Calendar.getInstance()
        (6 downTo 0).map { daysAgo ->
            val targetCal = (cal.clone() as Calendar).apply { add(Calendar.DAY_OF_YEAR, -daysAgo) }
            val dayOfYear = targetCal.get(Calendar.DAY_OF_YEAR)
            val year = targetCal.get(Calendar.YEAR)
            val sum = verifiedOrders.filter { o ->
                val c = Calendar.getInstance().apply { timeInMillis = o.createdAt }
                c.get(Calendar.DAY_OF_YEAR) == dayOfYear && c.get(Calendar.YEAR) == year
            }.sumOf { it.totalPayableInr }
            sum.toFloat()
        }
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Button(
                onClick = onExportCsv,
                colors = ButtonDefaults.buttonColors(containerColor = ShimbaNavy, contentColor = ShimbaGoldLight),
                modifier = Modifier.fillMaxWidth().height(48.dp)
            ) {
                Icon(Icons.Filled.Download, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Export & Share Full CSV Report")
            }
        }

        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
                border = BorderStroke(1.dp, ShimbaOutlineSubtle)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Sales & Revenue Summary", style = MaterialTheme.typography.titleMedium, color = ShimbaNavy)
                    ReportMetricRow("Daily Sales (24h)", formatInr(dailySales))
                    ReportMetricRow("Weekly Sales (7d)", formatInr(weeklySales))
                    ReportMetricRow("Monthly Sales (30d)", formatInr(monthlySales))
                    HorizontalDivider(color = ShimbaOutlineSubtle)
                    ReportMetricRow("Total Lifetime Revenue", formatInr(totalRevenue), bold = true)
                    ReportMetricRow("Inventory Retail Value", formatInr(products.sumOf { it.effectivePriceInr * it.availableQuantity }))
                }
            }
        }

        // 7-Day Revenue Bar Chart via Compose Canvas
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
                border = BorderStroke(1.dp, ShimbaOutlineSubtle)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("7-Day UPI Revenue Trend", style = MaterialTheme.typography.titleMedium, color = ShimbaNavy)
                    Spacer(modifier = Modifier.height(12.dp))
                    val maxVal = (dailyBuckets.maxOrNull() ?: 1f).coerceAtLeast(1f)
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                    ) {
                        val barWidth = size.width / (dailyBuckets.size * 2f)
                        dailyBuckets.forEachIndexed { index, v ->
                            val ratio = (v / maxVal).coerceIn(0f, 1f)
                            val barHeight = (size.height - 16f) * ratio.coerceAtLeast(0.05f)
                            val x = barWidth * (index * 2f + 0.5f)
                            val y = size.height - barHeight
                            drawRoundRect(
                                color = if (v > 0f) ShimbaGold else ShimbaOutlineSubtle,
                                topLeft = Offset(x, y),
                                size = Size(barWidth, barHeight),
                                cornerRadius = CornerRadius(10f, 10f)
                            )
                        }
                    }
                    Text("Last 7 days • Verified UPI sales", style = MaterialTheme.typography.labelSmall, color = ShimbaSlate)
                }
            }
        }

        if (bestProducts.isNotEmpty()) {
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
                    border = BorderStroke(1.dp, ShimbaOutlineSubtle)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Best-Selling Products", style = MaterialTheme.typography.titleMedium, color = ShimbaNavy)
                        bestProducts.take(5).forEach { (name, stats) ->
                            ReportMetricRow("$name (${stats.first} sold)", formatInr(stats.second))
                        }
                    }
                }
            }
        }

        if (bestGemstones.isNotEmpty()) {
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
                    border = BorderStroke(1.dp, ShimbaOutlineSubtle)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("Best-Selling Gemstones", style = MaterialTheme.typography.titleMedium, color = ShimbaNavy)
                        bestGemstones.take(5).forEach { (gem, units) ->
                            ReportMetricRow(gem, "$units unit(s)")
                        }
                    }
                }
            }
        }

        item {
            Text("Registered Customers (${customers.size}) & UPI Transactions (${transactions.size})", style = MaterialTheme.typography.titleMedium, color = ShimbaNavy)
        }
        items(customers, key = { it.id }) { c ->
            val custOrders = orders.filter { it.userId == c.id }
            val custSpent = custOrders.filter { it.paymentStatus == PaymentStatus.VERIFIED }.sumOf { it.totalPayableInr }
            Card(
                shape = MaterialTheme.shapes.small,
                colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
                border = BorderStroke(1.dp, ShimbaOutlineSubtle)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(c.fullName, style = MaterialTheme.typography.titleSmall, color = ShimbaNavy)
                        Text("${c.email} • ${c.phone}", style = MaterialTheme.typography.bodySmall, color = ShimbaSlate)
                    }
                    Text("${custOrders.size} orders • ${formatInr(custSpent)}", style = MaterialTheme.typography.labelMedium, color = ShimbaEmerald)
                }
            }
        }
    }
}

@Composable
private fun ReportMetricRow(label: String, value: String, bold: Boolean = false) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = if (bold) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodySmall, color = ShimbaSlate)
        Text(value, style = if (bold) MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold) else MaterialTheme.typography.bodySmall, color = ShimbaNavy)
    }
}
