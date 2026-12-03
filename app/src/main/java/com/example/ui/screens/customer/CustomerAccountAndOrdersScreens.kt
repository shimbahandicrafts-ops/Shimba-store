package com.example.ui.screens.customer

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentStatus
import com.example.ui.components.ProductShowcaseCard
import com.example.ui.components.ShimbaMediaImage
import com.example.ui.components.formatInr
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun CustomerAccountScreen(
    customer: CustomerAccountEntity?,
    addresses: List<AddressEntity>,
    orders: List<OrderEntity>,
    transactions: List<PaymentTransactionEntity>,
    wishlistProducts: List<ProductEntity>,
    onRegister: (String, String, String, String) -> Unit,
    onLogin: (String, String) -> Unit,
    onLogout: () -> Unit,
    onUpdateProfile: (String, String) -> Unit,
    onSaveAddress: (AddressEntity) -> Unit,
    onDeleteAddress: (String) -> Unit,
    onOrderClick: (String) -> Unit,
    onProductClick: (String) -> Unit,
    onWishlistToggle: (String) -> Unit,
    onQuickAdd: (ProductEntity) -> Unit,
    onOpenTestimonials: () -> Unit,
    onOpenSupport: () -> Unit,
    onOpenAdminPortal: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSection by remember { mutableIntStateOf(0) }
    var showAddAddress by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ShimbaCream)
    ) {
        Surface(color = ShimbaNavy) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = customer?.fullName ?: "Customer Account",
                        style = MaterialTheme.typography.headlineMedium,
                        color = ShimbaGoldLight
                    )
                    Text(
                        text = customer?.email ?: "Sign in or create your Shimba account",
                        style = MaterialTheme.typography.bodySmall,
                        color = ShimbaCream.copy(alpha = 0.85f)
                    )
                }
                OutlinedButton(
                    onClick = onOpenAdminPortal,
                    border = BorderStroke(1.dp, ShimbaGold),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("open_admin_portal_btn")
                ) {
                    Icon(Icons.Filled.AdminPanelSettings, contentDescription = null, tint = ShimbaGoldLight, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Owner Admin", style = MaterialTheme.typography.labelMedium, color = ShimbaGoldLight)
                }
            }
        }

        if (customer == null) {
            CustomerAuthForm(
                onRegister = onRegister,
                onLogin = onLogin,
                onOpenTestimonials = onOpenTestimonials,
                onOpenSupport = onOpenSupport
            )
            return
        }

        val tabs = listOf("Orders (${orders.size})", "Wishlist (${wishlistProducts.size})", "Receipts", "Profile")
        ScrollableTabRow(
            selectedTabIndex = selectedSection,
            containerColor = ShimbaIvory,
            contentColor = ShimbaNavy,
            edgePadding = 12.dp
        ) {
            tabs.forEachIndexed { idx, label ->
                Tab(
                    selected = selectedSection == idx,
                    onClick = { selectedSection = idx },
                    text = { Text(label, style = MaterialTheme.typography.labelLarge) }
                )
            }
        }

        when (selectedSection) {
            0 -> {
                if (orders.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("No orders placed yet. Explore our gemstone & statue collections!", style = MaterialTheme.typography.bodyMedium, color = ShimbaSlate)
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(orders, key = { it.id }) { order ->
                            OrderSummaryCard(order = order, onClick = { onOrderClick(order.id) })
                        }
                    }
                }
            }

            1 -> {
                if (wishlistProducts.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("Your Wishlist is empty. Tap the heart icon on any piece to save it.", style = MaterialTheme.typography.bodyMedium, color = ShimbaSlate)
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(wishlistProducts, key = { it.id }) { prod ->
                            ProductShowcaseCard(
                                product = prod,
                                isWishlisted = true,
                                onProductClick = { onProductClick(prod.id) },
                                onWishlistToggle = { onWishlistToggle(prod.id) },
                                onQuickAdd = { onQuickAdd(prod) }
                            )
                        }
                    }
                }
            }

            2 -> {
                if (transactions.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("Your UPI payment history & receipts will appear here.", style = MaterialTheme.typography.bodyMedium, color = ShimbaSlate)
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(transactions, key = { it.id }) { txn ->
                            TransactionReceiptCard(txn = txn, onClick = { onOrderClick(txn.orderId) })
                        }
                    }
                }
            }

            3 -> {
                var editName by remember(customer.id) { mutableStateOf(customer.fullName) }
                var editPhone by remember(customer.id) { mutableStateOf(customer.phone) }
                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
                            border = BorderStroke(1.dp, ShimbaOutlineSubtle)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text("Personal Details", style = MaterialTheme.typography.titleMedium, color = ShimbaNavy)
                                OutlinedTextField(value = editName, onValueChange = { editName = it }, label = { Text("Full Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = editPhone, onValueChange = { editPhone = it }, label = { Text("Phone Number") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                                OutlinedTextField(value = customer.email, onValueChange = {}, label = { Text("Email") }, enabled = false, singleLine = true, modifier = Modifier.fillMaxWidth())
                                Button(
                                    onClick = { onUpdateProfile(editName, editPhone) },
                                    colors = ButtonDefaults.buttonColors(containerColor = ShimbaNavy),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Update Profile", color = ShimbaGoldLight)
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
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Saved Addresses", style = MaterialTheme.typography.titleMedium, color = ShimbaNavy)
                                    TextButton(onClick = { showAddAddress = true }) {
                                        Text("+ Add New", color = ShimbaGoldDark)
                                    }
                                }
                                if (addresses.isEmpty()) {
                                    Text("No saved delivery addresses yet.", style = MaterialTheme.typography.bodySmall, color = ShimbaSlate)
                                } else {
                                    addresses.forEach { addr ->
                                        Surface(
                                            color = ShimbaIvory,
                                            shape = MaterialTheme.shapes.small,
                                            border = BorderStroke(1.dp, ShimbaOutlineSubtle)
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(10.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.Top
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(addr.label, style = MaterialTheme.typography.titleSmall, color = ShimbaNavy)
                                                    Text(addr.formatted(), style = MaterialTheme.typography.bodySmall, color = ShimbaSlate)
                                                }
                                                IconButton(onClick = { onDeleteAddress(addr.id) }) {
                                                    Icon(Icons.Filled.DeleteOutline, contentDescription = "Delete address", tint = ShimbaCrimson)
                                                }
                                            }
                                        }
                                    }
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
                            Column {
                                ListItem(
                                    headlineContent = { Text("Loved by Our Customers") },
                                    supportingContent = { Text("Read verified customer stories & photos") },
                                    leadingContent = { Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = ShimbaGoldDark) },
                                    modifier = Modifier.clickable(onClick = onOpenTestimonials)
                                )
                                HorizontalDivider(color = ShimbaOutlineSubtle)
                                ListItem(
                                    headlineContent = { Text("Customer Support & Store Policies") },
                                    supportingContent = { Text("WhatsApp Care, FAQs, Shipping & Refunds") },
                                    leadingContent = { Icon(Icons.Filled.SupportAgent, contentDescription = null, tint = ShimbaNavy) },
                                    modifier = Modifier.clickable(onClick = onOpenSupport)
                                )
                            }
                        }
                    }

                    item {
                        OutlinedButton(
                            onClick = onLogout,
                            border = BorderStroke(1.dp, ShimbaCrimson),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Sign Out", color = ShimbaCrimson)
                        }
                    }
                }
            }
        }
    }

    if (showAddAddress && customer != null) {
        AddressEditorDialog(
            userId = customer.id,
            defaultName = customer.fullName,
            defaultPhone = customer.phone,
            onDismiss = { showAddAddress = false },
            onSave = {
                onSaveAddress(it)
                showAddAddress = false
            }
        )
    }
}

@Composable
private fun CustomerAuthForm(
    onRegister: (String, String, String, String) -> Unit,
    onLogin: (String, String) -> Unit,
    onOpenTestimonials: () -> Unit,
    onOpenSupport: () -> Unit
) {
    var isRegisterMode by remember { mutableStateOf(true) }
    var fullName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
                border = BorderStroke(1.dp, ShimbaOutline)
            ) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = isRegisterMode,
                            onClick = { isRegisterMode = true },
                            label = { Text("Register") }
                        )
                        FilterChip(
                            selected = !isRegisterMode,
                            onClick = { isRegisterMode = false },
                            label = { Text("Sign In") }
                        )
                    }
                    Text(
                        text = if (isRegisterMode) "Create Shimba Account" else "Welcome Back",
                        style = MaterialTheme.typography.headlineSmall,
                        color = ShimbaNavy
                    )
                    if (isRegisterMode) {
                        OutlinedTextField(
                            value = fullName,
                            onValueChange = { fullName = it },
                            label = { Text("Full Name") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("auth_name_input")
                        )
                        OutlinedTextField(
                            value = phone,
                            onValueChange = { phone = it },
                            label = { Text("Mobile Number") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth().testTag("auth_phone_input")
                        )
                    }
                    OutlinedTextField(
                        value = email,
                        onValueChange = { email = it },
                        label = { Text("Email Address") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("auth_email_input")
                    )
                    OutlinedTextField(
                        value = password,
                        onValueChange = { password = it },
                        label = { Text("Password (min 6 chars)") },
                        visualTransformation = PasswordVisualTransformation(),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth().testTag("auth_password_input")
                    )
                    Button(
                        onClick = {
                            if (isRegisterMode) onRegister(fullName, email, phone, password)
                            else onLogin(email, password)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ShimbaNavy, contentColor = ShimbaGoldLight),
                        modifier = Modifier.fillMaxWidth().height(50.dp).testTag("auth_submit_btn")
                    ) {
                        Text(if (isRegisterMode) "Create Account" else "Sign In")
                    }
                }
            }
        }

        item {
            Card(
                shape = MaterialTheme.shapes.medium,
                colors = CardDefaults.cardColors(containerColor = ShimbaWhite)
            ) {
                Column {
                    ListItem(
                        headlineContent = { Text("Loved by Our Customers") },
                        leadingContent = { Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = ShimbaGoldDark) },
                        modifier = Modifier.clickable(onClick = onOpenTestimonials)
                    )
                    HorizontalDivider(color = ShimbaOutlineSubtle)
                    ListItem(
                        headlineContent = { Text("Customer Support & Policies") },
                        leadingContent = { Icon(Icons.Filled.SupportAgent, contentDescription = null, tint = ShimbaNavy) },
                        modifier = Modifier.clickable(onClick = onOpenSupport)
                    )
                }
            }
        }
    }
}

@Composable
fun OrderSummaryCard(order: OrderEntity, onClick: () -> Unit) {
    val df = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US) }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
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
                Text(order.orderNumber, style = MaterialTheme.typography.titleMedium, color = ShimbaNavy)
                Surface(
                    color = if (order.orderStatus == OrderStatus.DELIVERED) ShimbaEmeraldBg else ShimbaCream,
                    shape = RoundedCornerShape(50)
                ) {
                    Text(
                        text = order.orderStatus.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = if (order.orderStatus == OrderStatus.DELIVERED) ShimbaEmerald else ShimbaNavy,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
            Text("Total: ${formatInr(order.totalPayableInr)} • ${order.upiApp}", style = MaterialTheme.typography.bodyMedium, color = ShimbaInk)
            Text("Payment: ${order.paymentStatus.label}", style = MaterialTheme.typography.bodySmall, color = ShimbaSlate)
            Text("Placed: ${df.format(Date(order.createdAt))}", style = MaterialTheme.typography.labelSmall, color = ShimbaSlate)
        }
    }
}

@Composable
private fun TransactionReceiptCard(txn: PaymentTransactionEntity, onClick: () -> Unit) {
    val df = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US) }
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
        border = BorderStroke(1.dp, ShimbaOutlineSubtle)
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text(txn.receiptNumber.ifBlank { txn.orderNumber }, style = MaterialTheme.typography.titleSmall, color = ShimbaNavy)
                Text(formatInr(txn.amountInr), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = ShimbaEmerald)
            }
            Text("Order: ${txn.orderNumber} • ${txn.upiApp}", style = MaterialTheme.typography.bodySmall, color = ShimbaInk)
            Text("Status: ${txn.status.label} • UTR: ${txn.upiTxnRef.ifBlank { "Pending" }}", style = MaterialTheme.typography.labelSmall, color = ShimbaSlate)
            Text(df.format(Date(txn.createdAt)), style = MaterialTheme.typography.labelSmall, color = ShimbaSlate)
        }
    }
}

@Composable
fun OrderDetailScreen(
    order: OrderEntity?,
    items: List<OrderItemEntity>,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    if (order == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = ShimbaGold)
        }
        return
    }
    val df = remember { SimpleDateFormat("dd MMM yyyy, hh:mm a", Locale.US) }
    val trackingSteps = listOf(
        OrderStatus.ORDER_PLACED,
        OrderStatus.PAYMENT_CONFIRMED,
        OrderStatus.PROCESSING,
        OrderStatus.SHIPPED,
        OrderStatus.OUT_FOR_DELIVERY,
        OrderStatus.DELIVERED
    )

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
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ShimbaWhite)
                }
                Column {
                    Text("Order ${order.orderNumber}", style = MaterialTheme.typography.titleLarge, color = ShimbaGoldLight)
                    Text(order.orderStatus.label, style = MaterialTheme.typography.labelSmall, color = ShimbaCream)
                }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Order Tracking Timeline
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
                    border = BorderStroke(1.dp, ShimbaOutlineSubtle)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Order Tracking", style = MaterialTheme.typography.titleMedium, color = ShimbaNavy)
                        Spacer(modifier = Modifier.height(10.dp))
                        if (order.orderStatus == OrderStatus.CANCELLED || order.orderStatus == OrderStatus.REFUND_PROCESSED) {
                            Surface(color = ShimbaCrimsonBg, shape = MaterialTheme.shapes.small) {
                                Text(
                                    text = "Order Status: ${order.orderStatus.label} (${order.paymentStatus.label})",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = ShimbaCrimson,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        } else {
                            trackingSteps.forEach { step ->
                                val reached = order.orderStatus.stepIndex >= step.stepIndex
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.padding(vertical = 4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(20.dp)
                                            .clip(CircleShape)
                                            .background(if (reached) ShimbaEmerald else ShimbaOutlineSubtle),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (reached) {
                                            Icon(Icons.Filled.Check, contentDescription = null, tint = ShimbaWhite, modifier = Modifier.size(13.dp))
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = step.label,
                                        style = if (reached) MaterialTheme.typography.titleSmall else MaterialTheme.typography.bodyMedium,
                                        color = if (reached) ShimbaInk else ShimbaSlate
                                    )
                                }
                            }
                        }
                        if (order.courierName.isNotBlank() || order.trackingNumber.isNotBlank()) {
                            Spacer(modifier = Modifier.height(10.dp))
                            HorizontalDivider(color = ShimbaOutlineSubtle)
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Courier: ${order.courierName.ifBlank { "Assigned" }}", style = MaterialTheme.typography.bodySmall, color = ShimbaInk)
                            Text("Tracking No: ${order.trackingNumber.ifBlank { "Pending" }}", style = MaterialTheme.typography.titleSmall, color = ShimbaNavy)
                        }
                    }
                }
            }

            // Items
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
                    border = BorderStroke(1.dp, ShimbaOutlineSubtle)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Items Ordered", style = MaterialTheme.typography.titleMedium, color = ShimbaNavy)
                        items.forEach { item ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                ShimbaMediaImage(
                                    imageRef = item.imageRef,
                                    contentDescription = item.productName,
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(MaterialTheme.shapes.small)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(item.productName, style = MaterialTheme.typography.titleSmall, color = ShimbaInk)
                                    Text(
                                        text = "${item.sku}${if (item.selectedSize.isNotBlank()) " • ${item.selectedSize}" else ""} • Qty ${item.quantity}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ShimbaSlate
                                    )
                                }
                                Text(formatInr(item.unitPriceInr * item.quantity), style = MaterialTheme.typography.titleSmall, color = ShimbaNavy)
                            }
                        }
                    }
                }
            }

            // UPI Payment Receipt
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
                    border = BorderStroke(1.dp, ShimbaGold)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("UPI Payment Receipt", style = MaterialTheme.typography.titleMedium, color = ShimbaNavy)
                            IconButton(onClick = {
                                val receiptText = """
                                    SHIMBA HANDICRAFTS & JEWELLERY
                                    UPI PAYMENT RECEIPT
                                    Order: ${order.orderNumber}
                                    Date: ${df.format(Date(order.createdAt))}
                                    Customer: ${order.customerName}
                                    Subtotal: ${formatInr(order.subtotalInr)}
                                    Discount: ${formatInr(order.discountInr)}
                                    Shipping: ${formatInr(order.shippingChargeInr)}
                                    Total Paid: ${formatInr(order.totalPayableInr)}
                                    UPI App: ${order.upiApp}
                                    Gateway Order ID: ${order.gatewayOrderId}
                                    UPI Txn Ref: ${order.upiTxnRef.ifBlank { "Pending" }}
                                    Status: ${order.paymentStatus.label}
                                """.trimIndent()
                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, receiptText)
                                }
                                context.startActivity(Intent.createChooser(intent, "Share UPI Receipt"))
                            }) {
                                Icon(Icons.Filled.Share, contentDescription = "Share Receipt", tint = ShimbaNavy)
                            }
                        }
                        Text("Payment Status: ${order.paymentStatus.label}", style = MaterialTheme.typography.bodySmall, color = if (order.paymentStatus == PaymentStatus.VERIFIED) ShimbaEmerald else ShimbaAmber)
                        Text("UPI Method: ${order.upiApp}", style = MaterialTheme.typography.bodySmall, color = ShimbaInk)
                        Text("Gateway Order ID: ${order.gatewayOrderId}", style = MaterialTheme.typography.bodySmall, color = ShimbaSlate)
                        if (order.upiTxnRef.isNotBlank()) {
                            Text("UPI Reference: ${order.upiTxnRef}", style = MaterialTheme.typography.bodySmall, color = ShimbaInk)
                        }
                        HorizontalDivider(color = ShimbaOutlineSubtle)
                        Text("Delivery Address:\n${order.shippingAddress}", style = MaterialTheme.typography.bodySmall, color = ShimbaSlate)
                        HorizontalDivider(color = ShimbaOutlineSubtle)
                        Text("Subtotal: ${formatInr(order.subtotalInr)}", style = MaterialTheme.typography.bodySmall)
                        if (order.discountInr > 0.0) Text("Discount (${order.couponCode}): -${formatInr(order.discountInr)}", style = MaterialTheme.typography.bodySmall, color = ShimbaEmerald)
                        Text("Shipping: ${if (order.shippingChargeInr == 0.0) "FREE" else formatInr(order.shippingChargeInr)}", style = MaterialTheme.typography.bodySmall)
                        Text("Total Paid: ${formatInr(order.totalPayableInr)}", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = ShimbaNavy)
                    }
                }
            }
        }
    }
}
