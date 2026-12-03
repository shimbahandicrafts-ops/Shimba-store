package com.example.ui.screens.admin

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentStatus
import com.example.data.model.StockStatus
import com.example.ui.components.StockStatusBadge
import com.example.ui.components.formatInr
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

@Composable
fun AdminPortalScreen(
    isUnlocked: Boolean,
    storeSettings: StoreSettingsEntity,
    products: List<ProductEntity>,
    gemstones: List<GemstoneEntity>,
    orders: List<OrderEntity>,
    orderItems: List<OrderItemEntity>,
    transactions: List<PaymentTransactionEntity>,
    customers: List<CustomerAccountEntity>,
    testimonials: List<TestimonialEntity>,
    coupons: List<CouponEntity>,
    adminNotifications: List<NotificationEntity>,
    onBack: () -> Unit,
    onSetupPin: (String) -> Unit,
    onUnlockWithPin: (String) -> Unit,
    onLockAdmin: () -> Unit,
    onSaveProduct: (ProductEntity, Boolean) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onSaveGemstone: (GemstoneEntity) -> Unit,
    onUpdateOrderStatus: (String, OrderStatus, String, String) -> Unit,
    onSaveTestimonial: (TestimonialEntity) -> Unit,
    onDeleteTestimonial: (String) -> Unit,
    onSaveCoupon: (CouponEntity, Boolean) -> Unit,
    onDeleteCoupon: (String) -> Unit,
    onSaveSettings: (StoreSettingsEntity) -> Unit,
    onGenerateCsvReport: () -> String
) {
    val context = LocalContext.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var editingProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var creatingNewProduct by remember { mutableStateOf(false) }
    var editingGemstone by remember { mutableStateOf<GemstoneEntity?>(null) }
    var editingOrder by remember { mutableStateOf<OrderEntity?>(null) }
    var editingTestimonial by remember { mutableStateOf<TestimonialEntity?>(null) }
    var creatingNewTestimonial by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ShimbaCream)
    ) {
        Surface(color = ShimbaNavy) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ShimbaWhite)
                    }
                    Column {
                        Text("Shimba Owner Console", style = MaterialTheme.typography.titleLarge, color = ShimbaGoldLight)
                        Text("Store, Inventory, UPI & Testimonials", style = MaterialTheme.typography.labelSmall, color = ShimbaCream)
                    }
                }
                if (isUnlocked) {
                    TextButton(onClick = onLockAdmin) {
                        Icon(Icons.Filled.Lock, contentDescription = null, tint = ShimbaGold, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Lock", color = ShimbaGoldLight)
                    }
                }
            }
        }

        if (!isUnlocked) {
            AdminPinGate(
                isPinConfigured = storeSettings.adminPinHash.isNotBlank(),
                onSetupPin = onSetupPin,
                onUnlockWithPin = onUnlockWithPin
            )
            return
        }

        val tabs = listOf("Dashboard", "Inventory", "Gemstones", "Orders", "Stories", "Reports")
        ScrollableTabRow(
            selectedTabIndex = selectedTab,
            containerColor = ShimbaIvory,
            contentColor = ShimbaNavy,
            edgePadding = 10.dp
        ) {
            tabs.forEachIndexed { idx, title ->
                Tab(
                    selected = selectedTab == idx,
                    onClick = { selectedTab = idx },
                    text = { Text(title, style = MaterialTheme.typography.labelLarge) },
                    modifier = Modifier.testTag("admin_tab_$idx")
                )
            }
        }

        when (selectedTab) {
            0 -> AdminDashboardTab(
                products = products,
                orders = orders,
                customers = customers,
                storeSettings = storeSettings,
                adminNotifications = adminNotifications,
                onToggleShowOutOfStock = { show -> onSaveSettings(storeSettings.copy(showOutOfStock = show)) },
                onQuickEditProduct = { editingProduct = it },
                onGoToInventory = { selectedTab = 1 },
                onGoToOrders = { selectedTab = 3 }
            )

            1 -> AdminInventoryTab(
                products = products,
                onAddProduct = { creatingNewProduct = true },
                onEditProduct = { editingProduct = it },
                onDeleteProduct = onDeleteProduct,
                onRestock = { p, addQty ->
                    onSaveProduct(p.copy(availableQuantity = p.availableQuantity + addQty, stockStatus = StockStatus.IN_STOCK), false)
                }
            )

            2 -> AdminGemstonesTab(
                gemstones = gemstones,
                onEditGemstone = { editingGemstone = it }
            )

            3 -> AdminOrdersAndShippingTab(
                orders = orders,
                coupons = coupons,
                storeSettings = storeSettings,
                onEditOrder = { editingOrder = it },
                onSaveCoupon = onSaveCoupon,
                onDeleteCoupon = onDeleteCoupon,
                onSaveSettings = onSaveSettings
            )

            4 -> AdminTestimonialsTab(
                testimonials = testimonials,
                onAdd = { creatingNewTestimonial = true },
                onEdit = { editingTestimonial = it },
                onTogglePublish = { t ->
                    onSaveTestimonial(t.copy(isPublished = !t.isPublished))
                },
                onDelete = onDeleteTestimonial
            )

            5 -> AdminReportsAndCustomersTab(
                orders = orders,
                orderItems = orderItems,
                products = products,
                transactions = transactions,
                customers = customers,
                onExportCsv = {
                    val csv = onGenerateCsvReport()
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/csv"
                        putExtra(Intent.EXTRA_SUBJECT, "Shimba Business Report")
                        putExtra(Intent.EXTRA_TEXT, csv)
                    }
                    context.startActivity(Intent.createChooser(intent, "Share Business Report"))
                }
            )
        }
    }

    if (creatingNewProduct || editingProduct != null) {
        AdminProductEditorDialog(
            existing = editingProduct,
            onDismiss = {
                creatingNewProduct = false
                editingProduct = null
            },
            onSave = { product, notify ->
                onSaveProduct(product, notify)
                creatingNewProduct = false
                editingProduct = null
            }
        )
    }

    if (editingGemstone != null) {
        AdminGemstoneEditorDialog(
            gemstone = editingGemstone!!,
            onDismiss = { editingGemstone = null },
            onSave = { updated ->
                onSaveGemstone(updated)
                editingGemstone = null
            }
        )
    }

    if (editingOrder != null) {
        AdminOrderStatusDialog(
            order = editingOrder!!,
            onDismiss = { editingOrder = null },
            onSave = { status, courier, tracking ->
                onUpdateOrderStatus(editingOrder!!.id, status, courier, tracking)
                editingOrder = null
            }
        )
    }

    if (creatingNewTestimonial || editingTestimonial != null) {
        AdminTestimonialEditorDialog(
            existing = editingTestimonial,
            products = products,
            onDismiss = {
                creatingNewTestimonial = false
                editingTestimonial = null
            },
            onSave = { t ->
                onSaveTestimonial(t)
                creatingNewTestimonial = false
                editingTestimonial = null
            }
        )
    }
}

@Composable
private fun AdminPinGate(
    isPinConfigured: Boolean,
    onSetupPin: (String) -> Unit,
    onUnlockWithPin: (String) -> Unit
) {
    var pinInput by remember { mutableStateOf("") }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Card(
            shape = MaterialTheme.shapes.large,
            colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
            border = BorderStroke(1.5.dp, ShimbaGold)
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = ShimbaNavy, modifier = Modifier.size(48.dp))
                Text(
                    text = if (isPinConfigured) "Owner Admin Verification" else "First-Run Owner PIN Setup",
                    style = MaterialTheme.typography.headlineSmall,
                    color = ShimbaNavy
                )
                Text(
                    text = if (isPinConfigured) {
                        "Enter your Owner Admin PIN to manage inventory, orders, UPI settings, and testimonials."
                    } else {
                        "Create a private Owner Admin PIN (minimum 4 digits) to protect your Shimba store controls."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = ShimbaSlate
                )
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = { pinInput = it },
                    label = { Text("Owner PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("admin_pin_input")
                )
                Button(
                    onClick = {
                        if (isPinConfigured) onUnlockWithPin(pinInput) else onSetupPin(pinInput)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ShimbaNavy, contentColor = ShimbaGoldLight),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_pin_submit_btn")
                ) {
                    Text(if (isPinConfigured) "Unlock Console" else "Set Owner PIN & Enter")
                }
            }
        }
    }
}

@Composable
private fun AdminDashboardTab(
    products: List<ProductEntity>,
    orders: List<OrderEntity>,
    customers: List<CustomerAccountEntity>,
    storeSettings: StoreSettingsEntity,
    adminNotifications: List<NotificationEntity>,
    onToggleShowOutOfStock: (Boolean) -> Unit,
    onQuickEditProduct: (ProductEntity) -> Unit,
    onGoToInventory: () -> Unit,
    onGoToOrders: () -> Unit
) {
    val verifiedRevenue = orders
        .filter { it.paymentStatus == PaymentStatus.VERIFIED }
        .sumOf { it.totalPayableInr }
    val pendingOrders = orders.count {
        it.orderStatus != OrderStatus.DELIVERED &&
            it.orderStatus != OrderStatus.CANCELLED &&
            it.orderStatus != OrderStatus.REFUND_PROCESSED
    }
    val completedOrders = orders.count { it.orderStatus == OrderStatus.DELIVERED }
    val inStock = products.count { it.stockStatus == StockStatus.IN_STOCK }
    val lowStock = products.count { it.stockStatus == StockStatus.LOW_STOCK }
    val outOfStock = products.count { it.stockStatus == StockStatus.OUT_OF_STOCK }
    val alertProducts = products.filter {
        it.stockStatus == StockStatus.LOW_STOCK || it.stockStatus == StockStatus.OUT_OF_STOCK
    }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text("Store KPIs", style = MaterialTheme.typography.headlineSmall, color = ShimbaNavy)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard("Total Revenue", formatInr(verifiedRevenue), ShimbaEmerald, Modifier.weight(1f))
                KpiCard("Total Orders", orders.size.toString(), ShimbaNavy, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard("Pending Orders", pendingOrders.toString(), ShimbaAmber, Modifier.weight(1f))
                KpiCard("Delivered", completedOrders.toString(), ShimbaEmerald, Modifier.weight(1f))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                KpiCard("Customers", customers.size.toString(), ShimbaNavy, Modifier.weight(1f))
                KpiCard("Total Products", products.size.toString(), ShimbaGoldDark, Modifier.weight(1f))
            }
        }

        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
                border = BorderStroke(1.dp, ShimbaOutlineSubtle)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Inventory Snapshot", style = MaterialTheme.typography.titleMedium, color = ShimbaNavy)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("In Stock: $inStock", style = MaterialTheme.typography.bodyMedium, color = ShimbaEmerald)
                        Text("Low Stock: $lowStock", style = MaterialTheme.typography.bodyMedium, color = ShimbaAmber)
                        Text("Out of Stock: $outOfStock", style = MaterialTheme.typography.bodyMedium, color = ShimbaCrimson)
                    }
                    HorizontalDivider(color = ShimbaOutlineSubtle)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Show Out-of-Stock to Customers", style = MaterialTheme.typography.titleSmall, color = ShimbaInk)
                            Text("Keep sold-out creations visible with Buy Now disabled", style = MaterialTheme.typography.bodySmall, color = ShimbaSlate)
                        }
                        Switch(
                            checked = storeSettings.showOutOfStock,
                            onCheckedChange = onToggleShowOutOfStock
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedButton(onClick = onGoToInventory, modifier = Modifier.weight(1f)) {
                            Text("Manage Inventory")
                        }
                        Button(
                            onClick = onGoToOrders,
                            colors = ButtonDefaults.buttonColors(containerColor = ShimbaNavy),
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Manage Orders", color = ShimbaGoldLight)
                        }
                    }
                }
            }
        }

        if (alertProducts.isNotEmpty()) {
            item {
                Text("Stock Alerts (${alertProducts.size})", style = MaterialTheme.typography.titleMedium, color = ShimbaCrimson)
            }
            items(alertProducts, key = { it.id }) { prod ->
                Card(
                    modifier = Modifier.clickable { onQuickEditProduct(prod) },
                    shape = MaterialTheme.shapes.small,
                    colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
                    border = BorderStroke(1.dp, ShimbaAmber)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(prod.name, style = MaterialTheme.typography.titleSmall, color = ShimbaInk)
                            Text("${prod.sku} • Qty: ${prod.availableQuantity}", style = MaterialTheme.typography.bodySmall, color = ShimbaSlate)
                        }
                        StockStatusBadge(prod.stockStatus, prod.availableQuantity)
                    }
                }
            }
        }

        if (adminNotifications.isNotEmpty()) {
            item {
                Text("Recent Admin Alerts", style = MaterialTheme.typography.titleMedium, color = ShimbaNavy)
            }
            items(adminNotifications.take(5), key = { it.id }) { n ->
                Surface(color = ShimbaAmberBg, shape = MaterialTheme.shapes.small) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                        Text(n.title, style = MaterialTheme.typography.titleSmall, color = ShimbaAmber)
                        Text(n.message, style = MaterialTheme.typography.bodySmall, color = ShimbaInk)
                    }
                }
            }
        }
    }
}

@Composable
private fun KpiCard(label: String, value: String, accent: androidx.compose.ui.graphics.Color, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
        border = BorderStroke(1.dp, ShimbaOutlineSubtle)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = ShimbaSlate)
            Spacer(modifier = Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = accent)
        }
    }
}

@Composable
private fun AdminInventoryTab(
    products: List<ProductEntity>,
    onAddProduct: () -> Unit,
    onEditProduct: (ProductEntity) -> Unit,
    onDeleteProduct: (String) -> Unit,
    onRestock: (ProductEntity, Int) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Button(
                onClick = onAddProduct,
                colors = ButtonDefaults.buttonColors(containerColor = ShimbaNavy, contentColor = ShimbaGoldLight),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_add_product_btn")
            ) {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Add New Product / Statue / Sculpture")
            }
        }

        items(products, key = { it.id }) { prod ->
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
                border = BorderStroke(1.dp, ShimbaOutlineSubtle)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(prod.name, style = MaterialTheme.typography.titleMedium, color = ShimbaNavy)
                            Text("${prod.sku} • ${prod.category.displayName}", style = MaterialTheme.typography.bodySmall, color = ShimbaSlate)
                        }
                        StockStatusBadge(prod.stockStatus, prod.availableQuantity)
                    }
                    Text(
                        text = "Price: ${formatInr(prod.effectivePriceInr)} (MRP ${formatInr(prod.priceInr)}) • Stock: ${prod.availableQuantity}",
                        style = MaterialTheme.typography.bodySmall,
                        color = ShimbaInk
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onEditProduct(prod) }, modifier = Modifier.weight(1f)) {
                            Text("Edit")
                        }
                        OutlinedButton(onClick = { onRestock(prod, 5) }, modifier = Modifier.weight(1f)) {
                            Text("+5 Restock")
                        }
                        IconButton(onClick = { onDeleteProduct(prod.id) }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete product", tint = ShimbaCrimson)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminGemstonesTab(
    gemstones: List<GemstoneEntity>,
    onEditGemstone: (GemstoneEntity) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(gemstones, key = { it.id }) { gem ->
            Card(
                modifier = Modifier.fillMaxWidth().clickable { onEditGemstone(gem) },
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
                border = BorderStroke(1.dp, ShimbaOutlineSubtle)
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(gem.name, style = MaterialTheme.typography.titleMedium, color = ShimbaNavy)
                        Text(gem.commonName, style = MaterialTheme.typography.bodySmall, color = ShimbaGoldDark)
                        Text(gem.chakraInfo, style = MaterialTheme.typography.labelSmall, color = ShimbaSlate)
                    }
                    OutlinedButton(onClick = { onEditGemstone(gem) }) {
                        Text("Edit Info")
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminOrdersAndShippingTab(
    orders: List<OrderEntity>,
    coupons: List<CouponEntity>,
    storeSettings: StoreSettingsEntity,
    onEditOrder: (OrderEntity) -> Unit,
    onSaveCoupon: (CouponEntity, Boolean) -> Unit,
    onDeleteCoupon: (String) -> Unit,
    onSaveSettings: (StoreSettingsEntity) -> Unit
) {
    var shippingFee by remember(storeSettings) { mutableStateOf(storeSettings.shippingFeeInr.toInt().toString()) }
    var freeThreshold by remember(storeSettings) { mutableStateOf(storeSettings.freeShippingThresholdInr.toInt().toString()) }
    var merchantVpa by remember(storeSettings) { mutableStateOf(storeSettings.merchantUpiVpa) }
    var whatsappPhone by remember(storeSettings) { mutableStateOf(storeSettings.whatsappSupportPhone) }
    var gatewayUrl by remember(storeSettings) { mutableStateOf(storeSettings.gatewayBaseUrl) }

    var newCouponCode by remember { mutableStateOf("") }
    var newCouponPct by remember { mutableStateOf("10") }
    var newCouponMin by remember { mutableStateOf("999") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
                border = BorderStroke(1.dp, ShimbaOutlineSubtle)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Shipping, UPI & Gateway Config", style = MaterialTheme.typography.titleMedium, color = ShimbaNavy)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = shippingFee, onValueChange = { shippingFee = it }, label = { Text("Shipping Fee ₹") }, singleLine = true, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = freeThreshold, onValueChange = { freeThreshold = it }, label = { Text("Free Ship Min ₹") }, singleLine = true, modifier = Modifier.weight(1f))
                    }
                    OutlinedTextField(value = merchantVpa, onValueChange = { merchantVpa = it }, label = { Text("Merchant UPI VPA") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = whatsappPhone, onValueChange = { whatsappPhone = it }, label = { Text("WhatsApp Support Phone") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(value = gatewayUrl, onValueChange = { gatewayUrl = it }, label = { Text("Razorpay / Merchant Backend URL (Optional)") }, placeholder = { Text("https://api.yourdomain.com") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    Button(
                        onClick = {
                            onSaveSettings(
                                storeSettings.copy(
                                    shippingFeeInr = shippingFee.toDoubleOrNull() ?: storeSettings.shippingFeeInr,
                                    freeShippingThresholdInr = freeThreshold.toDoubleOrNull() ?: storeSettings.freeShippingThresholdInr,
                                    merchantUpiVpa = merchantVpa.trim(),
                                    whatsappSupportPhone = whatsappPhone.trim(),
                                    gatewayBaseUrl = gatewayUrl.trim()
                                )
                            )
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ShimbaNavy),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Save Store & UPI Config", color = ShimbaGoldLight)
                    }
                }
            }
        }

        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
                border = BorderStroke(1.dp, ShimbaOutlineSubtle)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Discount Coupons", style = MaterialTheme.typography.titleMedium, color = ShimbaNavy)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedTextField(value = newCouponCode, onValueChange = { newCouponCode = it }, label = { Text("Code") }, singleLine = true, modifier = Modifier.weight(1.3f))
                        OutlinedTextField(value = newCouponPct, onValueChange = { newCouponPct = it }, label = { Text("% Off") }, singleLine = true, modifier = Modifier.weight(0.8f))
                        OutlinedTextField(value = newCouponMin, onValueChange = { newCouponMin = it }, label = { Text("Min ₹") }, singleLine = true, modifier = Modifier.weight(0.9f))
                    }
                    Button(
                        onClick = {
                            if (newCouponCode.isNotBlank()) {
                                val pct = newCouponPct.toIntOrNull()?.coerceIn(1, 80) ?: 10
                                val min = newCouponMin.toDoubleOrNull() ?: 0.0
                                onSaveCoupon(
                                    CouponEntity(
                                        code = newCouponCode.trim().uppercase(Locale.US),
                                        discountPercent = pct,
                                        minOrderInr = min,
                                        isActive = true,
                                        description = "$pct% off orders above ₹${min.toInt()}"
                                    ),
                                    true
                                )
                                newCouponCode = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ShimbaGold, contentColor = ShimbaNavy),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Add & Broadcast Coupon")
                    }
                    coupons.forEach { c ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("${c.code} (${c.discountPercent}% off min ₹${c.minOrderInr.toInt()})", style = MaterialTheme.typography.bodySmall)
                            IconButton(onClick = { onDeleteCoupon(c.code) }) {
                                Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete coupon", tint = ShimbaCrimson)
                            }
                        }
                    }
                }
            }
        }

        item {
            Text("Customer Orders (${orders.size})", style = MaterialTheme.typography.titleMedium, color = ShimbaNavy)
        }

        if (orders.isEmpty()) {
            item {
                Text("No customer orders yet.", style = MaterialTheme.typography.bodyMedium, color = ShimbaSlate)
            }
        } else {
            items(orders, key = { it.id }) { order ->
                Card(
                    modifier = Modifier.fillMaxWidth().clickable { onEditOrder(order) },
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
                    border = BorderStroke(1.dp, ShimbaOutlineSubtle)
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("${order.orderNumber} • ${order.customerName}", style = MaterialTheme.typography.titleSmall, color = ShimbaNavy)
                            Text(formatInr(order.totalPayableInr), style = MaterialTheme.typography.titleSmall, color = ShimbaEmerald)
                        }
                        Text("Status: ${order.orderStatus.label} • Payment: ${order.paymentStatus.label}", style = MaterialTheme.typography.bodySmall, color = ShimbaInk)
                        if (order.trackingNumber.isNotBlank()) {
                            Text("Courier: ${order.courierName} (${order.trackingNumber})", style = MaterialTheme.typography.labelSmall, color = ShimbaGoldDark)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminTestimonialsTab(
    testimonials: List<TestimonialEntity>,
    onAdd: () -> Unit,
    onEdit: (TestimonialEntity) -> Unit,
    onTogglePublish: (TestimonialEntity) -> Unit,
    onDelete: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(color = ShimbaNavyElevated, shape = MaterialTheme.shapes.medium) {
                Text(
                    text = "Admin-Only Testimonial Studio: Customers cannot upload reviews. Always verify customer consent before publishing photos, names, or WhatsApp screenshots.",
                    style = MaterialTheme.typography.bodySmall,
                    color = ShimbaCream,
                    modifier = Modifier.padding(12.dp)
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Button(
                onClick = onAdd,
                colors = ButtonDefaults.buttonColors(containerColor = ShimbaNavy, contentColor = ShimbaGoldLight),
                modifier = Modifier.fillMaxWidth().height(48.dp).testTag("admin_add_testimonial_btn")
            ) {
                Icon(Icons.Filled.AddPhotoAlternate, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Upload Customer Testimonial")
            }
        }

        items(testimonials, key = { it.id }) { t ->
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
                border = BorderStroke(1.dp, if (t.isPublished) ShimbaEmerald else ShimbaOutlineSubtle)
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = if (t.isAnonymous) "Anonymous Buyer" else t.customerName,
                            style = MaterialTheme.typography.titleSmall,
                            color = ShimbaNavy
                        )
                        Surface(
                            color = if (t.isPublished) ShimbaEmeraldBg else ShimbaAmberBg,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = if (t.isPublished) "Published" else "Draft",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (t.isPublished) ShimbaEmerald else ShimbaAmber,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text("\"${t.caption}\"", style = MaterialTheme.typography.bodySmall, color = ShimbaInk)
                    Text("${t.rating}★ • ${t.mediaType} • Order #${t.displayOrder}", style = MaterialTheme.typography.labelSmall, color = ShimbaSlate)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(onClick = { onEdit(t) }, modifier = Modifier.weight(1f)) { Text("Edit") }
                        OutlinedButton(onClick = { onTogglePublish(t) }, modifier = Modifier.weight(1f)) {
                            Text(if (t.isPublished) "Unpublish" else "Publish")
                        }
                        IconButton(onClick = { onDelete(t.id) }) {
                            Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete", tint = ShimbaCrimson)
                        }
                    }
                }
            }
        }
    }
}
