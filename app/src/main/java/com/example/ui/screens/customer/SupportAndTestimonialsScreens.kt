package com.example.ui.screens.customer

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.local.NotificationEntity
import com.example.data.local.StoreSettingsEntity
import com.example.data.local.TestimonialEntity
import com.example.ui.components.ShimbaMediaImage
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun TestimonialsScreen(
    testimonials: List<TestimonialEntity>,
    onBack: () -> Unit,
    onRelatedProductClick: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ShimbaCream)
    ) {
        Surface(color = ShimbaNavy) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ShimbaWhite)
                }
                Column {
                    Text(
                        text = stringResource(id = R.string.testimonials_heading),
                        style = MaterialTheme.typography.titleLarge,
                        color = ShimbaGoldLight
                    )
                    Text(
                        text = "Curated & verified exclusively by Shimba Admin",
                        style = MaterialTheme.typography.labelSmall,
                        color = ShimbaCream
                    )
                }
            }
        }

        if (testimonials.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Card(
                    shape = MaterialTheme.shapes.large,
                    colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
                    border = BorderStroke(1.dp, ShimbaOutlineSubtle)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(Icons.Filled.AutoAwesome, contentDescription = null, tint = ShimbaGoldDark, modifier = Modifier.size(48.dp))
                        Spacer(modifier = Modifier.height(10.dp))
                        Text("No Published Testimonials Yet", style = MaterialTheme.typography.headlineSmall, color = ShimbaNavy)
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            "Shimba never publishes fabricated reviews. Real customer photos, unboxing stories, and WhatsApp feedback appear here once verified and published by the store owner.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = ShimbaSlate
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(testimonials, key = { it.id }) { story ->
                    Card(
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = ShimbaWhite),
                        border = BorderStroke(1.dp, if (story.isFeatured) ShimbaGold else ShimbaOutlineSubtle)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (story.imageRef.isNotBlank()) {
                                ShimbaMediaImage(
                                    imageRef = story.imageRef,
                                    contentDescription = "Customer testimonial media",
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .clip(MaterialTheme.shapes.small)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row {
                                    repeat(story.rating.coerceIn(1, 5)) {
                                        Icon(Icons.Filled.Star, contentDescription = null, tint = ShimbaGold, modifier = Modifier.size(16.dp))
                                    }
                                }
                                Surface(color = ShimbaCream, shape = RoundedCornerShape(50)) {
                                    Text(
                                        text = story.mediaType,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ShimbaNavy,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Text("\"${story.caption}\"", style = MaterialTheme.typography.bodyLarge, color = ShimbaInk)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (story.isAnonymous) "Verified Customer (Anonymous)" else story.customerName,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = ShimbaGoldDark
                                )
                                if (story.relatedProductId.isNotBlank()) {
                                    TextButton(onClick = { onRelatedProductClick(story.relatedProductId) }) {
                                        Text(story.relatedProductName.ifBlank { "View Piece" }, color = ShimbaNavy)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CustomerSupportScreen(
    storeSettings: StoreSettingsEntity,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val faqs = listOf(
        "Are Shimba gemstones natural?" to "Yes. Our gemstone bracelets and crystals are crafted from genuine natural mineral beads, hand-selected for natural colour and luster.",
        "Which payment methods are accepted?" to "Shimba accepts UPI payments only—supporting Google Pay, PhonePe, Paytm UPI, BHIM, and all NPCI-enabled UPI apps. Cash on Delivery, cards, and wallets are not offered.",
        "How are spiritual statues crafted?" to "Our brass and stone statues are handmade by traditional Indian artisans using lost-wax casting and hand chiseling.",
        "How long does shipping take?" to "Orders are processed within 24–48 business hours after UPI payment confirmation and dispatched via tracked courier across India."
    )
    var expandedPolicy by remember { mutableStateOf<String?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ShimbaCream)
    ) {
        Surface(color = ShimbaNavy) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ShimbaWhite)
                }
                Text("Customer Support & Policies", style = MaterialTheme.typography.titleLarge, color = ShimbaGoldLight)
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Card(
                    shape = MaterialTheme.shapes.medium,
                    colors = CardDefaults.cardColors(containerColor = ShimbaNavy)
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Shimba Concierge Care", style = MaterialTheme.typography.headlineSmall, color = ShimbaGoldLight)
                        Text("Email: ${storeSettings.supportEmail}", style = MaterialTheme.typography.bodySmall, color = ShimbaCream)
                        Text("WhatsApp: ${storeSettings.whatsappSupportPhone}", style = MaterialTheme.typography.bodySmall, color = ShimbaCream)
                        Spacer(modifier = Modifier.height(4.dp))
                        Button(
                            onClick = {
                                val cleanPhone = storeSettings.whatsappSupportPhone.filter { it.isDigit() }
                                val url = "https://wa.me/$cleanPhone?text=${Uri.encode("Hello Shimba Handicrafts & Jewellery, I need assistance with my order.")}"
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ShimbaGold, contentColor = ShimbaNavy),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Chat on WhatsApp Support")
                        }
                    }
                }
            }

            item {
                Text("Frequently Asked Questions", style = MaterialTheme.typography.headlineSmall, color = ShimbaNavy)
            }

            items(faqs) { (q, a) ->
                var expanded by remember { mutableStateOf(false) }
                Card(
                    modifier = Modifier.clickable { expanded = !expanded },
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
                            Text(q, style = MaterialTheme.typography.titleSmall, color = ShimbaInk, modifier = Modifier.weight(1f))
                            Icon(if (expanded) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore, contentDescription = null)
                        }
                        if (expanded) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(a, style = MaterialTheme.typography.bodySmall, color = ShimbaSlate)
                        }
                    }
                }
            }

            item {
                Text("Brand & Legal Policies", style = MaterialTheme.typography.headlineSmall, color = ShimbaNavy)
            }

            val policies = listOf(
                "About Shimba" to "Shimba Handicrafts & Jewellery — 'Handcrafted by Nature. Made for You.' We celebrate natural gemstones, heirloom handmade jewellery, and sacred artisanal statues crafted with care.",
                "Shipping Policy" to "Standard shipping fee is ₹${storeSettings.shippingFeeInr.toInt()} and complimentary shipping applies on orders of ₹${storeSettings.freeShippingThresholdInr.toInt()} or more. All shipments include courier tracking.",
                "Return & Refund Policy" to "Damaged-in-transit items reported within 48 hours with unboxing details are eligible for replacement or verified UPI refund (reflected as Refund Processed in Order Tracking).",
                "Privacy Policy" to "Customer contact details and delivery addresses are used strictly for order fulfillment and shipping updates. No payment credentials are stored on-device.",
                "Terms & Conditions" to "Spiritual benefits and chakra associations for gemstones are traditional beliefs and not medical claims. All orders require verified UPI payment prior to dispatch."
            )

            items(policies) { (title, body) ->
                Card(
                    modifier = Modifier.clickable { expandedPolicy = if (expandedPolicy == title) null else title },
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
                            Text(title, style = MaterialTheme.typography.titleSmall, color = ShimbaNavy)
                            Icon(
                                if (expandedPolicy == title) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                contentDescription = null
                            )
                        }
                        if (expandedPolicy == title) {
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(body, style = MaterialTheme.typography.bodySmall, color = ShimbaSlate)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun NotificationsScreen(
    notifications: List<NotificationEntity>,
    onBack: () -> Unit,
    onMarkRead: (String) -> Unit
) {
    val context = LocalContext.current
    val df = remember { SimpleDateFormat("dd MMM, hh:mm a", Locale.US) }
    var notifPermGranted by remember {
        mutableStateOf(
            Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED
        )
    }
    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> notifPermGranted = granted }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ShimbaCream)
    ) {
        Surface(color = ShimbaNavy) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ShimbaWhite)
                }
                Text("Notifications & Alerts", style = MaterialTheme.typography.titleLarge, color = ShimbaGoldLight)
            }
        }

        if (!notifPermGranted && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Surface(
                color = ShimbaAmberBg,
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                shape = MaterialTheme.shapes.medium
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        "Enable push alerts for order & shipping updates",
                        style = MaterialTheme.typography.bodySmall,
                        color = ShimbaAmber,
                        modifier = Modifier.weight(1f)
                    )
                    TextButton(onClick = { permLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) }) {
                        Text("Allow", color = ShimbaNavy)
                    }
                }
            }
        }

        if (notifications.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
                Text("You're all caught up! Order confirmations, UPI receipts, new arrivals, and special offers appear here.", style = MaterialTheme.typography.bodyMedium, color = ShimbaSlate)
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(notifications, key = { it.id }) { n ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onMarkRead(n.id) },
                        shape = MaterialTheme.shapes.medium,
                        colors = CardDefaults.cardColors(containerColor = if (n.isRead) ShimbaIvory else ShimbaWhite),
                        border = BorderStroke(1.dp, if (n.isRead) ShimbaOutlineSubtle else ShimbaGold)
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(n.title, style = MaterialTheme.typography.titleSmall, color = ShimbaNavy)
                                if (!n.isRead) {
                                    Badge(containerColor = ShimbaGold) { Text("NEW", color = ShimbaNavy) }
                                }
                            }
                            Text(n.message, style = MaterialTheme.typography.bodySmall, color = ShimbaInk)
                            Text(df.format(Date(n.createdAt)), style = MaterialTheme.typography.labelSmall, color = ShimbaSlate)
                        }
                    }
                }
            }
        }
    }
}
