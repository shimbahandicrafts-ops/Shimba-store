package com.example.ui.screens.customer

import android.net.Uri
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.*
import com.example.data.model.UpiAppOption
import com.example.data.network.UpiPaymentHelper
import com.example.ui.components.ShimbaMediaImage
import com.example.ui.components.formatInr
import com.example.ui.theme.*
import com.example.ui.viewmodel.CartLineItem
import com.example.ui.viewmodel.CartSummary
import com.example.ui.viewmodel.UpiCheckoutState
import java.util.UUID

@Composable
fun CartScreen(
    cartSummary: CartSummary,
    isSignedIn: Boolean,
    onUpdateQty: (CartItemEntity, Int) -> Unit,
    onRemoveItem: (String) -> Unit,
    onApplyCoupon: (String) -> Unit,
    onRemoveCoupon: () -> Unit,
    onProductClick: (String) -> Unit,
    onProceedToUpiCheckout: () -> Unit,
    onGoToProfileAuth: () -> Unit,
    modifier: Modifier = Modifier
) {
    var couponInput by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ShimbaCream)
    ) {
        Surface(color = ShimbaNavy) {
            Column(modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)) {
                Text(
                    text = "Shopping Bag (${cartSummary.itemCount})",
                    style = MaterialTheme.typography.headlineMedium,
                    color = ShimbaGoldLight
                )
                if (cartSummary.lines.isNotEmpty() && cartSummary.amountForFreeShipping > 0.0) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Add ${formatInr(cartSummary.amountForFreeShipping)} more for complimentary shipping",
                        style = MaterialTheme.typography.bodySmall,
                        color = ShimbaCream
                    )
                }
            }
        }

        if (!isSignedIn) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.ShoppingBag, contentDescription = null, tint = ShimbaGoldDark, modifier = Modifier.size(56.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Sign in to manage your Shimba Bag", style = MaterialTheme.typography.headlineSmall, color = ShimbaInk)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        "Your cart, saved addresses, and UPI receipts are secured to your customer account.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ShimbaSlate
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = onGoToProfileAuth,
                        colors = ButtonDefaults.buttonColors(containerColor = ShimbaNavy)
                    ) {
                        Text("Sign In / Register", color = ShimbaGoldLight)
                    }
                }
            }
            return
        }

        if (cartSummary.lines.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Filled.ShoppingBag, contentDescription = null, tint = ShimbaGoldDark, modifier = Modifier.size(56.dp))
                    Spacer(modifier = Modifier.height(12.dp))
                    Text("Your Shimba Bag is empty", style = MaterialTheme.typography.headlineSmall, color = ShimbaInk)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Explore natural gemstone bracelets, handmade jewellery & sacred statues.", style = MaterialTheme.typography.bodyMedium, color = ShimbaSlate)
                }
            }
            return
        }

        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(cartSummary.lines, key = { it.cartItem.id }) { line ->
                CartLineCard(
                    line = line,
                    onUpdateQty = { newQty -> onUpdateQty(line.cartItem, newQty) },
                    onRemove = { onRemoveItem(line.cartItem.id) },
                    onClick = { onProductClick(line.product.id) }
                )
            }

            // Coupon Support
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
                    border = BorderStroke(1.dp, ShimbaOutlineSubtle)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Discount Coupon", style = MaterialTheme.typography.titleSmall, color = ShimbaNavy)
                        Spacer(modifier = Modifier.height(8.dp))
                        if (cartSummary.appliedCoupon != null) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${cartSummary.appliedCoupon.code} applied (${cartSummary.appliedCoupon.discountPercent}% OFF)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = ShimbaEmerald
                                )
                                TextButton(onClick = onRemoveCoupon) {
                                    Text("Remove", color = ShimbaCrimson)
                                }
                            }
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedTextField(
                                    value = couponInput,
                                    onValueChange = { couponInput = it },
                                    placeholder = { Text("Try SHIMBA10") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("coupon_input")
                                )
                                Button(
                                    onClick = { onApplyCoupon(couponInput) },
                                    colors = ButtonDefaults.buttonColors(containerColor = ShimbaNavy),
                                    modifier = Modifier.height(52.dp)
                                ) {
                                    Text("Apply", color = ShimbaGoldLight)
                                }
                            }
                        }
                    }
                }
            }

            // Price Breakdown
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
                    border = BorderStroke(1.dp, ShimbaOutline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Order Summary", style = MaterialTheme.typography.titleMedium, color = ShimbaNavy)
                        SummaryRow("Subtotal", formatInr(cartSummary.subtotalInr))
                        if (cartSummary.discountInr > 0.0) {
                            SummaryRow("Coupon Discount", "-${formatInr(cartSummary.discountInr)}", valueColor = ShimbaEmerald)
                        }
                        SummaryRow(
                            "Shipping Charges",
                            if (cartSummary.shippingChargeInr == 0.0) "FREE" else formatInr(cartSummary.shippingChargeInr),
                            valueColor = if (cartSummary.shippingChargeInr == 0.0) ShimbaEmerald else ShimbaInk
                        )
                        HorizontalDivider(color = ShimbaOutlineSubtle)
                        SummaryRow(
                            "Total Payable (UPI Only)",
                            formatInr(cartSummary.totalPayableInr),
                            bold = true
                        )
                    }
                }
            }
        }

        Surface(
            color = ShimbaWhite,
            shadowElevation = 8.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                Button(
                    onClick = onProceedToUpiCheckout,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ShimbaNavy,
                        contentColor = ShimbaGoldLight
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .testTag("proceed_upi_checkout_btn")
                ) {
                    Icon(Icons.Filled.VerifiedUser, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Proceed to UPI Checkout • ${formatInr(cartSummary.totalPayableInr)}")
                }
            }
        }
    }
}

@Composable
private fun CartLineCard(
    line: CartLineItem,
    onUpdateQty: (Int) -> Unit,
    onRemove: () -> Unit,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
        border = BorderStroke(1.dp, ShimbaOutlineSubtle)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ShimbaMediaImage(
                imageRef = line.product.imageList.firstOrNull() ?: "cat_gemstone",
                contentDescription = line.product.name,
                modifier = Modifier
                    .size(84.dp)
                    .clip(MaterialTheme.shapes.small)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(line.product.name, style = MaterialTheme.typography.titleSmall, color = ShimbaInk)
                if (line.cartItem.selectedSize.isNotBlank()) {
                    Text("Size: ${line.cartItem.selectedSize}", style = MaterialTheme.typography.bodySmall, color = ShimbaSlate)
                }
                Text(
                    text = "${formatInr(line.product.effectivePriceInr)} × ${line.cartItem.quantity} = ${formatInr(line.lineTotal)}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = ShimbaNavy
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = { onUpdateQty(line.cartItem.quantity - 1) },
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(Icons.Filled.RemoveCircleOutline, contentDescription = "Decrease")
                        }
                        Text(
                            text = line.cartItem.quantity.toString(),
                            style = MaterialTheme.typography.titleSmall,
                            modifier = Modifier.padding(horizontal = 6.dp)
                        )
                        IconButton(
                            onClick = { onUpdateQty(line.cartItem.quantity + 1) },
                            enabled = line.cartItem.quantity < line.product.availableQuantity,
                            modifier = Modifier.size(34.dp)
                        ) {
                            Icon(Icons.Filled.AddCircleOutline, contentDescription = "Increase")
                        }
                    }
                    IconButton(onClick = onRemove) {
                        Icon(Icons.Filled.DeleteOutline, contentDescription = "Remove item", tint = ShimbaCrimson)
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryRow(
    label: String,
    value: String,
    valueColor: androidx.compose.ui.graphics.Color = ShimbaInk,
    bold: Boolean = false
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = if (bold) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyMedium,
            color = if (bold) ShimbaNavy else ShimbaSlate
        )
        Text(
            text = value,
            style = if (bold) MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold) else MaterialTheme.typography.bodyMedium,
            color = valueColor
        )
    }
}

@Composable
fun UpiCheckoutScreen(
    customer: CustomerAccountEntity?,
    addresses: List<AddressEntity>,
    cartSummary: CartSummary,
    buyNowProduct: ProductEntity?,
    buyNowSize: String,
    buyNowQty: Int,
    storeSettings: StoreSettingsEntity,
    checkoutState: UpiCheckoutState,
    onBack: () -> Unit,
    onSaveAddress: (AddressEntity) -> Unit,
    onInitiateUpi: (AddressEntity, UpiAppOption, String) -> Unit,
    onVerifyUpiPayment: (String, String) -> Unit,
    onFailUpiPayment: (String, String) -> Unit,
    onViewOrderReceipt: (String) -> Unit,
    onDoneReset: () -> Unit
) {
    val context = LocalContext.current
    var selectedAddressId by remember(addresses) {
        mutableStateOf(addresses.firstOrNull { it.isDefault }?.id ?: addresses.firstOrNull()?.id)
    }
    var selectedUpiApp by remember { mutableStateOf(UpiAppOption.GOOGLE_PAY) }
    var idempotencyKey by remember { mutableStateOf("idem_${UUID.randomUUID().toString().take(12)}") }
    var showAddAddressDialog by remember { mutableStateOf(false) }

    val payableAmount = remember(cartSummary, buyNowProduct, buyNowQty, storeSettings) {
        if (buyNowProduct != null) {
            val sub = buyNowProduct.effectivePriceInr * buyNowQty
            val ship = if (sub >= storeSettings.freeShippingThresholdInr) 0.0 else storeSettings.shippingFeeInr
            sub + ship
        } else {
            cartSummary.totalPayableInr
        }
    }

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
                IconButton(onClick = {
                    onDoneReset()
                    onBack()
                }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ShimbaWhite)
                }
                Column {
                    Text("UPI Secure Checkout", style = MaterialTheme.typography.titleLarge, color = ShimbaGoldLight)
                    Text("No COD • No Cards • Verified UPI Only", style = MaterialTheme.typography.labelSmall, color = ShimbaCream)
                }
            }
        }

        when (checkoutState) {
            is UpiCheckoutState.VerifiedSuccess -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
                        border = BorderStroke(1.5.dp, ShimbaEmerald)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = ShimbaEmerald, modifier = Modifier.size(64.dp))
                            Spacer(modifier = Modifier.height(12.dp))
                            Text("UPI Payment Verified!", style = MaterialTheme.typography.headlineMedium, color = ShimbaNavy)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "Order ${checkoutState.order.orderNumber} is confirmed and inventory has been reserved.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = ShimbaSlate
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("Amount Paid: ${formatInr(checkoutState.order.totalPayableInr)}", style = MaterialTheme.typography.titleMedium, color = ShimbaEmerald)
                            Text("UPI Ref: ${checkoutState.order.upiTxnRef}", style = MaterialTheme.typography.bodySmall, color = ShimbaSlate)
                            Spacer(modifier = Modifier.height(20.dp))
                            Button(
                                onClick = {
                                    val orderId = checkoutState.order.id
                                    onDoneReset()
                                    onViewOrderReceipt(orderId)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ShimbaNavy),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("View Order & Payment Receipt", color = ShimbaGoldLight)
                            }
                        }
                    }
                }
                return
            }

            is UpiCheckoutState.AwaitingUpiConfirmation -> {
                var txnRefInput by remember { mutableStateOf("") }
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    item {
                        Card(
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
                            border = BorderStroke(1.dp, ShimbaGold)
                        ) {
                            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.PendingActions, contentDescription = null, tint = ShimbaAmber)
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Payment Verification Pending", style = MaterialTheme.typography.titleLarge, color = ShimbaNavy)
                                }
                                Text(
                                    text = "Order ${checkoutState.order.orderNumber} • Gateway ID: ${checkoutState.order.gatewayOrderId}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = ShimbaSlate
                                )
                                Text(
                                    text = "Payable: ${formatInr(checkoutState.order.totalPayableInr)} via ${checkoutState.order.upiApp}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = ShimbaNavy
                                )
                                if (!checkoutState.appLaunched) {
                                    Surface(color = ShimbaAmberBg, shape = RoundedCornerShape(10.dp)) {
                                        Text(
                                            text = if (checkoutState.usesRemoteGateway) {
                                                "No UPI app was found on this device. Complete payment via UPI VPA (${storeSettings.merchantUpiVpa}) and enter your UPI Reference ID below for server verification."
                                            } else {
                                                "No UPI app was detected on this device (emulator/test mode) and no merchant gateway URL is configured in Store Settings. You may verify status via gateway check or record a failed attempt."
                                            },
                                            style = MaterialTheme.typography.bodySmall,
                                            color = ShimbaAmber,
                                            modifier = Modifier.padding(10.dp)
                                        )
                                    }
                                } else {
                                    Text(
                                        text = "Complete the payment in your UPI app. Orders are confirmed only after payment verification—never by screenshot alone.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = ShimbaSlate
                                    )
                                }
                                OutlinedTextField(
                                    value = txnRefInput,
                                    onValueChange = { txnRefInput = it },
                                    label = { Text("UPI Transaction / UTR Reference") },
                                    placeholder = { Text("e.g. 432819048122") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = { onFailUpiPayment(checkoutState.order.id, "Cancelled or declined by customer") },
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Text("Payment Failed", color = ShimbaCrimson)
                                    }
                                    Button(
                                        onClick = { onVerifyUpiPayment(checkoutState.order.id, txnRefInput) },
                                        colors = ButtonDefaults.buttonColors(containerColor = ShimbaEmerald),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("verify_upi_payment_btn")
                                    ) {
                                        Text("Verify Payment", color = ShimbaWhite)
                                    }
                                }
                                OutlinedButton(
                                    onClick = {
                                        UpiPaymentHelper.launchUpiApp(context, checkoutState.upiDeepLinkUri, selectedUpiApp)
                                    },
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text("Re-open UPI App")
                                }
                            }
                        }
                    }
                }
                return
            }

            is UpiCheckoutState.Failed -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Card(
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
                        border = BorderStroke(1.5.dp, ShimbaCrimson)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Filled.ErrorOutline, contentDescription = null, tint = ShimbaCrimson, modifier = Modifier.size(56.dp))
                            Spacer(modifier = Modifier.height(10.dp))
                            Text("UPI Payment Failed", style = MaterialTheme.typography.headlineSmall, color = ShimbaCrimson)
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(checkoutState.reason, style = MaterialTheme.typography.bodyMedium, color = ShimbaSlate)
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = {
                                    idempotencyKey = "idem_${UUID.randomUUID().toString().take(12)}"
                                    onDoneReset()
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = ShimbaNavy)
                            ) {
                                Text("Try Again with UPI", color = ShimbaGoldLight)
                            }
                        }
                    }
                }
                return
            }

            UpiCheckoutState.Idle -> Unit
        }

        // Standard Checkout Configuration Form (Idle)
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                Surface(
                    color = ShimbaNavyElevated,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, ShimbaGold.copy(alpha = 0.5f))
                ) {
                    Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Security, contentDescription = null, tint = ShimbaGold)
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(id = R.string.upi_only_notice),
                            style = MaterialTheme.typography.bodySmall,
                            color = ShimbaCream
                        )
                    }
                }
            }

            // Delivery Address Selection
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
                    border = BorderStroke(1.dp, ShimbaOutlineSubtle)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Delivery Address", style = MaterialTheme.typography.titleMedium, color = ShimbaNavy)
                            TextButton(onClick = { showAddAddressDialog = true }) {
                                Text("+ Add Address", color = ShimbaGoldDark)
                            }
                        }
                        if (addresses.isEmpty()) {
                            Text(
                                "No saved address yet. Tap '+ Add Address' to add your delivery location.",
                                style = MaterialTheme.typography.bodySmall,
                                color = ShimbaSlate
                            )
                        } else {
                            addresses.forEach { addr ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { selectedAddressId = addr.id }
                                        .padding(vertical = 6.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    RadioButton(
                                        selected = selectedAddressId == addr.id,
                                        onClick = { selectedAddressId = addr.id }
                                    )
                                    Column {
                                        Text(addr.label, style = MaterialTheme.typography.titleSmall, color = ShimbaNavy)
                                        Text(addr.formatted(), style = MaterialTheme.typography.bodySmall, color = ShimbaSlate)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Supported UPI Apps Only
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
                    border = BorderStroke(1.dp, ShimbaOutlineSubtle)
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text("Select UPI Application", style = MaterialTheme.typography.titleMedium, color = ShimbaNavy)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Merchant VPA: ${storeSettings.merchantUpiVpa}",
                            style = MaterialTheme.typography.labelSmall,
                            color = ShimbaGoldDark
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        UpiAppOption.entries.forEach { option ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectedUpiApp = option }
                                    .padding(vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = selectedUpiApp == option,
                                    onClick = { selectedUpiApp = option }
                                )
                                Column {
                                    Text(option.displayName, style = MaterialTheme.typography.titleSmall, color = ShimbaInk)
                                    Text(option.tagline, style = MaterialTheme.typography.bodySmall, color = ShimbaSlate)
                                }
                            }
                        }
                    }
                }
            }
        }

        val selectedAddress = addresses.firstOrNull { it.id == selectedAddressId }
        Surface(color = ShimbaWhite, shadowElevation = 8.dp) {
            Button(
                onClick = {
                    if (selectedAddress != null) {
                        onInitiateUpi(selectedAddress, selectedUpiApp, idempotencyKey)
                    } else {
                        showAddAddressDialog = true
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = ShimbaNavy, contentColor = ShimbaGoldLight),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(16.dp)
                    .height(52.dp)
                    .testTag("pay_now_upi_btn")
            ) {
                Text("Pay ${formatInr(payableAmount)} via ${selectedUpiApp.displayName}")
            }
        }
    }

    if (showAddAddressDialog && customer != null) {
        AddressEditorDialog(
            userId = customer.id,
            defaultName = customer.fullName,
            defaultPhone = customer.phone,
            onDismiss = { showAddAddressDialog = false },
            onSave = { addr ->
                onSaveAddress(addr)
                selectedAddressId = addr.id
                showAddAddressDialog = false
            }
        )
    }
}

@Composable
fun AddressEditorDialog(
    userId: String,
    defaultName: String,
    defaultPhone: String,
    onDismiss: () -> Unit,
    onSave: (AddressEntity) -> Unit
) {
    var label by remember { mutableStateOf("Home") }
    var recipient by remember { mutableStateOf(defaultName) }
    var phone by remember { mutableStateOf(defaultPhone) }
    var line1 by remember { mutableStateOf("") }
    var line2 by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var state by remember { mutableStateOf("") }
    var pincode by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Delivery Address", style = MaterialTheme.typography.titleLarge) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = label, onValueChange = { label = it }, label = { Text("Label (Home/Office)") }, singleLine = true)
                OutlinedTextField(value = recipient, onValueChange = { recipient = it }, label = { Text("Recipient Name") }, singleLine = true)
                OutlinedTextField(value = phone, onValueChange = { phone = it }, label = { Text("Phone Number") }, singleLine = true)
                OutlinedTextField(value = line1, onValueChange = { line1 = it }, label = { Text("Street / House No.") }, singleLine = true)
                OutlinedTextField(value = line2, onValueChange = { line2 = it }, label = { Text("Landmark (Optional)") }, singleLine = true)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = city, onValueChange = { city = it }, label = { Text("City") }, singleLine = true, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = state, onValueChange = { state = it }, label = { Text("State") }, singleLine = true, modifier = Modifier.weight(1f))
                }
                OutlinedTextField(value = pincode, onValueChange = { pincode = it }, label = { Text("6-Digit Pincode") }, singleLine = true)
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onSave(
                        AddressEntity(
                            id = "addr_${UUID.randomUUID().toString().take(10)}",
                            userId = userId,
                            label = label.ifBlank { "Home" },
                            recipientName = recipient,
                            phone = phone,
                            line1 = line1,
                            line2 = line2,
                            city = city,
                            state = state,
                            pincode = pincode,
                            isDefault = true
                        )
                    )
                },
                colors = ButtonDefaults.buttonColors(containerColor = ShimbaNavy)
            ) {
                Text("Save Address", color = ShimbaGoldLight)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
