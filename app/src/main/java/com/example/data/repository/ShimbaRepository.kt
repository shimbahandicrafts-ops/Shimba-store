package com.example.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.room.withTransaction
import com.example.data.local.*
import com.example.data.model.*
import com.example.data.network.CreatePaymentOrderRequest
import com.example.data.network.UpiPaymentHelper
import com.example.data.network.VerifyPaymentRequest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

private val Context.shimbaDataStore by preferencesDataStore(name = "shimba_session")

class ShimbaRepository(private val context: Context) {
    private val db = ShimbaDatabase.getInstance(context)
    private val productDao = db.productDao()
    private val gemstoneDao = db.gemstoneDao()
    private val cartDao = db.cartDao()
    private val wishlistDao = db.wishlistDao()
    private val accountDao = db.accountDao()
    private val orderDao = db.orderDao()
    private val testimonialDao = db.testimonialDao()
    private val storeConfigDao = db.storeConfigDao()
    private val notificationDao = db.notificationDao()

    private object PrefKeys {
        val CUSTOMER_ID = stringPreferencesKey("customer_id")
        val ADMIN_UNLOCKED = booleanPreferencesKey("admin_unlocked")
    }

    val currentCustomerIdFlow: Flow<String?> = context.shimbaDataStore.data.map { prefs ->
        prefs[PrefKeys.CUSTOMER_ID]
    }

    val isAdminUnlockedFlow: Flow<Boolean> = context.shimbaDataStore.data.map { prefs ->
        prefs[PrefKeys.ADMIN_UNLOCKED] ?: false
    }

    fun observeAllProducts(): Flow<List<ProductEntity>> = productDao.observeAllProducts()
    fun observeProductById(id: String): Flow<ProductEntity?> = productDao.observeProductById(id)
    fun observeAllGemstones(): Flow<List<GemstoneEntity>> = gemstoneDao.observeAllGemstones()
    fun observeGemstoneById(id: String): Flow<GemstoneEntity?> = gemstoneDao.observeGemstoneById(id)
    fun observeCart(userId: String): Flow<List<CartItemEntity>> = cartDao.observeCart(userId)
    fun observeWishlist(userId: String): Flow<List<WishlistEntity>> = wishlistDao.observeWishlist(userId)
    fun observeCustomer(userId: String): Flow<CustomerAccountEntity?> = accountDao.observeCustomerById(userId)
    fun observeAllCustomers(): Flow<List<CustomerAccountEntity>> = accountDao.observeAllCustomers()
    fun observeAddresses(userId: String): Flow<List<AddressEntity>> = accountDao.observeAddresses(userId)
    fun observeAllOrders(): Flow<List<OrderEntity>> = orderDao.observeAllOrders()
    fun observeOrdersForUser(userId: String): Flow<List<OrderEntity>> = orderDao.observeOrdersForUser(userId)
    fun observeOrderById(orderId: String): Flow<OrderEntity?> = orderDao.observeOrderById(orderId)
    fun observeOrderItems(orderId: String): Flow<List<OrderItemEntity>> = orderDao.observeOrderItems(orderId)
    fun observeAllOrderItems(): Flow<List<OrderItemEntity>> = orderDao.observeAllOrderItems()
    fun observeAllTransactions(): Flow<List<PaymentTransactionEntity>> = orderDao.observeAllTransactions()
    fun observeTransactionsForUser(userId: String): Flow<List<PaymentTransactionEntity>> = orderDao.observeTransactionsForUser(userId)
    fun observePublishedTestimonials(): Flow<List<TestimonialEntity>> = testimonialDao.observePublishedTestimonials()
    fun observeAllTestimonials(): Flow<List<TestimonialEntity>> = testimonialDao.observeAllTestimonials()
    fun observeAllCoupons(): Flow<List<CouponEntity>> = storeConfigDao.observeAllCoupons()
    fun observeSettings(): Flow<StoreSettingsEntity?> = storeConfigDao.observeSettings()
    fun observeCustomerNotifications(userId: String): Flow<List<NotificationEntity>> =
        notificationDao.observeCustomerNotifications(userId)
    fun observeAdminNotifications(): Flow<List<NotificationEntity>> =
        notificationDao.observeAdminNotifications()

    suspend fun ensureSeeded() {
        db.withTransaction {
            if (gemstoneDao.countGemstones() == 0) {
                gemstoneDao.insertGemstones(CatalogSeedData.gemstones)
            }
            if (productDao.countProducts() == 0) {
                productDao.insertProducts(CatalogSeedData.products)
            }
            if (storeConfigDao.countCoupons() == 0) {
                storeConfigDao.insertCoupons(CatalogSeedData.coupons)
            }
            if (storeConfigDao.getSettings() == null) {
                storeConfigDao.upsertSettings(StoreSettingsEntity())
            }
        }
    }

    // --- CUSTOMER AUTHENTICATION & PROFILE ---

    suspend fun registerCustomer(
        fullName: String,
        email: String,
        phone: String,
        password: String
    ): Result<CustomerAccountEntity> {
        val cleanName = fullName.trim()
        val cleanEmail = email.trim().lowercase(Locale.US)
        val cleanPhone = phone.trim()
        if (cleanName.length < 2) return Result.failure(IllegalArgumentException("Please enter your full name."))
        if (!cleanEmail.contains("@") || !cleanEmail.contains(".")) {
            return Result.failure(IllegalArgumentException("Please enter a valid email address."))
        }
        if (cleanPhone.length < 10) return Result.failure(IllegalArgumentException("Please enter a valid phone number."))
        if (password.length < 6) return Result.failure(IllegalArgumentException("Password must be at least 6 characters."))
        if (accountDao.getByEmail(cleanEmail) != null) {
            return Result.failure(IllegalStateException("An account with this email already exists. Please sign in."))
        }

        val salt = SecurityHashUtil.generateSalt()
        val hash = SecurityHashUtil.hashSecret(password, salt)
        val account = CustomerAccountEntity(
            id = "cust_${UUID.randomUUID().toString().take(12)}",
            fullName = cleanName,
            email = cleanEmail,
            phone = cleanPhone,
            passwordHash = hash,
            salt = salt
        )
        accountDao.upsertCustomer(account)
        context.shimbaDataStore.edit { it[PrefKeys.CUSTOMER_ID] = account.id }
        return Result.success(account)
    }

    suspend fun loginCustomer(email: String, password: String): Result<CustomerAccountEntity> {
        val cleanEmail = email.trim().lowercase(Locale.US)
        val existing = accountDao.getByEmail(cleanEmail)
            ?: return Result.failure(IllegalArgumentException("No account found for $cleanEmail."))
        if (!SecurityHashUtil.verifySecret(password, existing.salt, existing.passwordHash)) {
            return Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
        }
        context.shimbaDataStore.edit { it[PrefKeys.CUSTOMER_ID] = existing.id }
        return Result.success(existing)
    }

    suspend fun logoutCustomer() {
        context.shimbaDataStore.edit { it.remove(PrefKeys.CUSTOMER_ID) }
    }

    suspend fun updateCustomerProfile(userId: String, fullName: String, phone: String): Result<Unit> {
        val current = accountDao.getById(userId)
            ?: return Result.failure(IllegalStateException("Customer account not found."))
        val cleanName = fullName.trim()
        val cleanPhone = phone.trim()
        if (cleanName.length < 2) return Result.failure(IllegalArgumentException("Name is too short."))
        if (cleanPhone.length < 10) return Result.failure(IllegalArgumentException("Enter a valid phone number."))
        accountDao.upsertCustomer(current.copy(fullName = cleanName, phone = cleanPhone))
        return Result.success(Unit)
    }

    suspend fun saveAddress(address: AddressEntity): Result<Unit> {
        if (address.recipientName.isBlank() || address.line1.isBlank() || address.city.isBlank() || address.pincode.length < 6) {
            return Result.failure(IllegalArgumentException("Please fill all required address fields and a valid 6-digit pincode."))
        }
        db.withTransaction {
            if (address.isDefault) {
                accountDao.clearDefaultAddresses(address.userId)
            }
            accountDao.upsertAddress(address)
        }
        return Result.success(Unit)
    }

    suspend fun deleteAddress(addressId: String) {
        accountDao.deleteAddress(addressId)
    }

    // --- ADMIN ACCESS CONTROL (NO HARDCODED SECRETS) ---

    suspend fun setupOwnerAdminPin(newPin: String): Result<Unit> {
        if (newPin.length < 4) return Result.failure(IllegalArgumentException("Admin PIN must be at least 4 digits."))
        val current = storeConfigDao.getSettings() ?: StoreSettingsEntity()
        val salt = SecurityHashUtil.generateSalt()
        val hash = SecurityHashUtil.hashSecret(newPin, salt)
        storeConfigDao.upsertSettings(current.copy(adminPinHash = hash, adminPinSalt = salt))
        context.shimbaDataStore.edit { it[PrefKeys.ADMIN_UNLOCKED] = true }
        return Result.success(Unit)
    }

    suspend fun verifyOwnerAdminPin(pin: String): Result<Unit> {
        val settings = storeConfigDao.getSettings() ?: StoreSettingsEntity()
        if (settings.adminPinHash.isBlank()) {
            return Result.failure(IllegalStateException("Admin PIN is not configured yet."))
        }
        return if (SecurityHashUtil.verifySecret(pin, settings.adminPinSalt, settings.adminPinHash)) {
            context.shimbaDataStore.edit { it[PrefKeys.ADMIN_UNLOCKED] = true }
            Result.success(Unit)
        } else {
            Result.failure(IllegalArgumentException("Invalid Admin PIN."))
        }
    }

    suspend fun lockAdminPortal() {
        context.shimbaDataStore.edit { it[PrefKeys.ADMIN_UNLOCKED] = false }
    }

    // --- CART & WISHLIST ---

    suspend fun addToCart(
        userId: String,
        productId: String,
        size: String = "",
        variation: String = "",
        quantity: Int = 1
    ): Result<Unit> {
        val product = productDao.getProductById(productId)
            ?: return Result.failure(IllegalStateException("Product no longer exists."))
        if (!product.isAvailableToBuy) {
            return Result.failure(IllegalStateException("This item is currently ${product.stockStatus.label}."))
        }
        val existing = cartDao.findCartItem(userId, productId, size, variation)
        val desiredQty = (existing?.quantity ?: 0) + quantity
        if (desiredQty > product.availableQuantity) {
            return Result.failure(
                IllegalStateException("Only ${product.availableQuantity} unit(s) available in stock.")
            )
        }
        val item = existing?.copy(quantity = desiredQty) ?: CartItemEntity(
            id = "cart_${UUID.randomUUID().toString().take(12)}",
            userId = userId,
            productId = productId,
            selectedSize = size,
            selectedVariation = variation,
            quantity = desiredQty
        )
        cartDao.upsertCartItem(item)
        return Result.success(Unit)
    }

    suspend fun updateCartQuantity(cartItem: CartItemEntity, newQty: Int): Result<Unit> {
        if (newQty <= 0) {
            cartDao.removeCartItem(cartItem.id)
            return Result.success(Unit)
        }
        val product = productDao.getProductById(cartItem.productId)
            ?: return Result.failure(IllegalStateException("Product unavailable."))
        if (!product.isAvailableToBuy) {
            return Result.failure(IllegalStateException("Item is ${product.stockStatus.label}."))
        }
        if (newQty > product.availableQuantity) {
            return Result.failure(
                IllegalStateException("Maximum available stock is ${product.availableQuantity}.")
            )
        }
        cartDao.upsertCartItem(cartItem.copy(quantity = newQty))
        return Result.success(Unit)
    }

    suspend fun removeCartItem(cartItemId: String) {
        cartDao.removeCartItem(cartItemId)
    }

    suspend fun toggleWishlist(userId: String, productId: String): Boolean {
        val existing = wishlistDao.findWishlistItem(userId, productId)
        return if (existing != null) {
            wishlistDao.removeWishlist(userId, productId)
            false
        } else {
            wishlistDao.insertWishlist(
                WishlistEntity(
                    id = "wish_${UUID.randomUUID().toString().take(12)}",
                    userId = userId,
                    productId = productId
                )
            )
            true
        }
    }

    suspend fun validateCoupon(code: String, subtotal: Double): Result<CouponEntity> {
        val cleanCode = code.trim().uppercase(Locale.US)
        if (cleanCode.isBlank()) return Result.failure(IllegalArgumentException("Enter a coupon code."))
        val coupon = storeConfigDao.findActiveCoupon(cleanCode)
            ?: return Result.failure(IllegalArgumentException("Coupon '$cleanCode' is invalid or expired."))
        if (subtotal < coupon.minOrderInr) {
            return Result.failure(
                IllegalArgumentException("Minimum order ₹${coupon.minOrderInr.toInt()} required for $cleanCode.")
            )
        }
        return Result.success(coupon)
    }

    // --- UPI-ONLY ORDER CREATION & VERIFICATION ---

    data class InitiatedUpiOrder(
        val order: OrderEntity,
        val upiDeepLinkUri: android.net.Uri,
        val usesRemoteGateway: Boolean
    )

    suspend fun initiateUpiOrder(
        userId: String,
        customerName: String,
        customerPhone: String,
        shippingAddress: String,
        couponCode: String,
        upiApp: UpiAppOption,
        idempotencyKey: String,
        buyNowProduct: ProductEntity? = null,
        buyNowSize: String = "",
        buyNowQty: Int = 1
    ): Result<InitiatedUpiOrder> {
        if (shippingAddress.isBlank()) {
            return Result.failure(IllegalArgumentException("Please select or add a delivery address."))
        }

        val settings = storeConfigDao.getSettings() ?: StoreSettingsEntity()

        // Prevent duplicate orders for same checkout attempt
        val existingIdempotent = orderDao.getOrderByIdempotencyKey(idempotencyKey)
        if (existingIdempotent != null) {
            val uri = UpiPaymentHelper.buildUpiDeepLink(
                merchantVpa = settings.merchantUpiVpa,
                merchantName = settings.merchantName,
                orderNumber = existingIdempotent.orderNumber,
                amountInr = existingIdempotent.totalPayableInr,
                gatewayOrderId = existingIdempotent.gatewayOrderId
            )
            return Result.success(
                InitiatedUpiOrder(
                    order = existingIdempotent,
                    upiDeepLinkUri = uri,
                    usesRemoteGateway = settings.gatewayBaseUrl.isNotBlank()
                )
            )
        }

        val linePairs: List<Triple<ProductEntity, String, Int>> = if (buyNowProduct != null) {
            val fresh = productDao.getProductById(buyNowProduct.id)
                ?: return Result.failure(IllegalStateException("Product not found."))
            listOf(Triple(fresh, buyNowSize, buyNowQty))
        } else {
            val cartItems = cartDao.getCartList(userId)
            if (cartItems.isEmpty()) {
                return Result.failure(IllegalStateException("Your shopping bag is empty."))
            }
            cartItems.map { ci ->
                val prod = productDao.getProductById(ci.productId)
                    ?: return Result.failure(IllegalStateException("A product in your bag is no longer available."))
                Triple(prod, ci.selectedSize, ci.quantity)
            }
        }

        for ((prod, _, qty) in linePairs) {
            if (!prod.isAvailableToBuy || prod.availableQuantity < qty) {
                return Result.failure(
                    IllegalStateException("Insufficient stock for '${prod.name}'. Available: ${prod.availableQuantity}")
                )
            }
        }

        val subtotal = linePairs.sumOf { (p, _, qty) -> p.effectivePriceInr * qty }
        var discountInr = 0.0
        var appliedCoupon = ""
        if (couponCode.isNotBlank()) {
            val couponRes = validateCoupon(couponCode, subtotal)
            couponRes.getOrNull()?.let { coupon ->
                discountInr = kotlin.math.round((subtotal * coupon.discountPercent) / 100.0)
                appliedCoupon = coupon.code
            }
        }
        val afterDiscount = (subtotal - discountInr).coerceAtLeast(0.0)
        val shippingCharge = if (afterDiscount >= settings.freeShippingThresholdInr) 0.0 else settings.shippingFeeInr
        val totalPayable = afterDiscount + shippingCharge

        val orderId = "ord_${UUID.randomUUID().toString().take(12)}"
        val orderNumber = "SHM-${(100000 + (System.currentTimeMillis() % 899999))}"

        val remoteApi = UpiPaymentHelper.createRetrofitClient(settings.gatewayBaseUrl)
        var gatewayOrderId = "RZP_ORD_${UUID.randomUUID().toString().take(10).uppercase(Locale.US)}"
        var usesRemote = false

        if (remoteApi != null) {
            try {
                val remoteResp = remoteApi.createOrder(
                    CreatePaymentOrderRequest(
                        orderNumber = orderNumber,
                        amountPaise = kotlin.math.round(totalPayable * 100).toLong(),
                        idempotencyKey = idempotencyKey,
                        upiApp = upiApp.displayName
                    )
                )
                gatewayOrderId = remoteResp.gatewayOrderId
                usesRemote = true
            } catch (e: Exception) {
                return Result.failure(
                    IllegalStateException("Payment server error: ${e.localizedMessage ?: "Unable to create UPI order."}")
                )
            }
        }

        val order = OrderEntity(
            id = orderId,
            orderNumber = orderNumber,
            userId = userId,
            customerName = customerName,
            customerPhone = customerPhone,
            shippingAddress = shippingAddress,
            subtotalInr = subtotal,
            discountInr = discountInr,
            couponCode = appliedCoupon,
            shippingChargeInr = shippingCharge,
            totalPayableInr = totalPayable,
            orderStatus = OrderStatus.ORDER_PLACED,
            paymentStatus = PaymentStatus.PENDING,
            upiApp = upiApp.displayName,
            upiTxnRef = "",
            gatewayOrderId = gatewayOrderId,
            idempotencyKey = idempotencyKey
        )

        val orderItems = linePairs.map { (prod, size, qty) ->
            OrderItemEntity(
                id = "oi_${UUID.randomUUID().toString().take(12)}",
                orderId = orderId,
                productId = prod.id,
                productName = prod.name,
                sku = prod.sku,
                category = prod.category,
                gemstoneName = prod.gemstoneName,
                selectedSize = size,
                unitPriceInr = prod.effectivePriceInr,
                quantity = qty,
                imageRef = prod.imageList.firstOrNull() ?: "cat_gemstone"
            )
        }

        val txn = PaymentTransactionEntity(
            id = "txn_${UUID.randomUUID().toString().take(12)}",
            orderId = orderId,
            orderNumber = orderNumber,
            userId = userId,
            amountInr = totalPayable,
            upiApp = upiApp.displayName,
            upiTxnRef = "",
            gatewayOrderId = gatewayOrderId,
            receiptNumber = "",
            status = PaymentStatus.PENDING
        )

        db.withTransaction {
            orderDao.upsertOrder(order)
            orderDao.insertOrderItems(orderItems)
            orderDao.upsertTransaction(txn)
        }

        val upiUri = UpiPaymentHelper.buildUpiDeepLink(
            merchantVpa = settings.merchantUpiVpa,
            merchantName = settings.merchantName,
            orderNumber = orderNumber,
            amountInr = totalPayable,
            gatewayOrderId = gatewayOrderId
        )
        return Result.success(InitiatedUpiOrder(order, upiUri, usesRemote))
    }

    suspend fun verifyAndConfirmUpiPayment(
        orderId: String,
        upiTxnRefInput: String,
        clearCartForUser: Boolean
    ): Result<OrderEntity> {
        val order = orderDao.getOrderById(orderId)
            ?: return Result.failure(IllegalStateException("Order not found."))
        if (order.paymentStatus == PaymentStatus.VERIFIED) {
            return Result.success(order) // Idempotent guard against double verification
        }

        val settings = storeConfigDao.getSettings() ?: StoreSettingsEntity()
        val txnRef = upiTxnRefInput.trim().ifBlank {
            "UPI${System.currentTimeMillis().toString().takeLast(10)}"
        }

        val remoteApi = UpiPaymentHelper.createRetrofitClient(settings.gatewayBaseUrl)
        var receiptNum = "RCP-${order.orderNumber.removePrefix("SHM-")}"

        if (remoteApi != null) {
            try {
                val verifyResp = remoteApi.verifyPayment(
                    VerifyPaymentRequest(
                        gatewayOrderId = order.gatewayOrderId,
                        upiTxnRef = txnRef,
                        orderNumber = order.orderNumber
                    )
                )
                if (!verifyResp.verified) {
                    markUpiPaymentFailed(orderId, verifyResp.message ?: "Payment signature verification failed.")
                    return Result.failure(IllegalStateException(verifyResp.message ?: "Payment not verified by gateway."))
                }
                if (!verifyResp.receiptNumber.isNullOrBlank()) {
                    receiptNum = verifyResp.receiptNumber
                }
            } catch (e: Exception) {
                return Result.failure(IllegalStateException("Verification error: ${e.localizedMessage ?: "Network failed"}"))
            }
        }

        val now = System.currentTimeMillis()
        val confirmedOrder = order.copy(
            orderStatus = OrderStatus.PAYMENT_CONFIRMED,
            paymentStatus = PaymentStatus.VERIFIED,
            upiTxnRef = txnRef,
            updatedAt = now
        )

        db.withTransaction {
            val items = orderDao.getOrderItems(orderId)
            for (item in items) {
                val product = productDao.getProductById(item.productId)
                    ?: throw IllegalStateException("Product ${item.productName} no longer available.")
                if (product.availableQuantity < item.quantity) {
                    throw IllegalStateException("Insufficient stock remaining for ${product.name}.")
                }
                val newQty = (product.availableQuantity - item.quantity).coerceAtLeast(0)
                val newStatus = when {
                    newQty == 0 -> StockStatus.OUT_OF_STOCK
                    newQty <= 3 -> StockStatus.LOW_STOCK
                    else -> StockStatus.IN_STOCK
                }
                productDao.upsertProduct(
                    product.copy(
                        availableQuantity = newQty,
                        stockStatus = newStatus,
                        updatedAt = now
                    )
                )
                if (newQty == 0 || newQty <= 3) {
                    notificationDao.insertNotification(
                        NotificationEntity(
                            id = "notif_${UUID.randomUUID().toString().take(10)}",
                            targetRole = "ADMIN",
                            title = if (newQty == 0) "Out of Stock: ${product.name}" else "Low Stock Alert: ${product.name}",
                            message = "${product.sku} now has $newQty unit(s) remaining after order ${order.orderNumber}.",
                            type = NotificationType.ADMIN_LOW_STOCK.name
                        )
                    )
                }
            }

            orderDao.upsertOrder(confirmedOrder)
            orderDao.upsertTransaction(
                PaymentTransactionEntity(
                    id = "txn_${order.id}",
                    orderId = order.id,
                    orderNumber = order.orderNumber,
                    userId = order.userId,
                    amountInr = order.totalPayableInr,
                    upiApp = order.upiApp,
                    upiTxnRef = txnRef,
                    gatewayOrderId = order.gatewayOrderId,
                    receiptNumber = receiptNum,
                    status = PaymentStatus.VERIFIED,
                    createdAt = now
                )
            )
            if (clearCartForUser) {
                cartDao.clearCart(order.userId)
            }
            notificationDao.insertNotification(
                NotificationEntity(
                    id = "notif_${UUID.randomUUID().toString().take(10)}",
                    targetRole = "CUSTOMER",
                    userId = order.userId,
                    title = "UPI Payment Confirmed (${order.orderNumber})",
                    message = "₹${order.totalPayableInr.toInt()} verified via ${order.upiApp}. Receipt $receiptNum issued.",
                    type = NotificationType.UPI_PAYMENT.name
                )
            )
        }

        return Result.success(confirmedOrder)
    }

    suspend fun markUpiPaymentFailed(orderId: String, reason: String) {
        val order = orderDao.getOrderById(orderId) ?: return
        if (order.paymentStatus == PaymentStatus.VERIFIED) return
        val now = System.currentTimeMillis()
        db.withTransaction {
            orderDao.upsertOrder(
                order.copy(
                    orderStatus = OrderStatus.CANCELLED,
                    paymentStatus = PaymentStatus.FAILED,
                    updatedAt = now
                )
            )
            orderDao.upsertTransaction(
                PaymentTransactionEntity(
                    id = "txn_${order.id}",
                    orderId = order.id,
                    orderNumber = order.orderNumber,
                    userId = order.userId,
                    amountInr = order.totalPayableInr,
                    upiApp = order.upiApp,
                    upiTxnRef = order.upiTxnRef,
                    gatewayOrderId = order.gatewayOrderId,
                    receiptNumber = "",
                    status = PaymentStatus.FAILED,
                    failureReason = reason,
                    createdAt = now
                )
            )
        }
    }

    // --- ADMIN CRUD & ORDER MANAGEMENT ---

    suspend fun upsertProductAsAdmin(product: ProductEntity, notifyLaunch: Boolean = false): Result<Unit> {
        val isUnlocked = isAdminUnlockedFlow.first()
        if (!isUnlocked) return Result.failure(SecurityException("Admin authorization required."))
        val normalizedStatus = when {
            product.stockStatus == StockStatus.COMING_SOON || product.stockStatus == StockStatus.DISCONTINUED -> product.stockStatus
            product.availableQuantity <= 0 -> StockStatus.OUT_OF_STOCK
            product.availableQuantity <= 3 -> StockStatus.LOW_STOCK
            else -> StockStatus.IN_STOCK
        }
        val finalProduct = product.copy(
            stockStatus = normalizedStatus,
            updatedAt = System.currentTimeMillis()
        )
        productDao.upsertProduct(finalProduct)
        if (notifyLaunch) {
            notificationDao.insertNotification(
                NotificationEntity(
                    id = "notif_${UUID.randomUUID().toString().take(10)}",
                    targetRole = "CUSTOMER",
                    title = "New Craft Arrival: ${finalProduct.name}",
                    message = "Explore ${finalProduct.category.displayName} — handcrafted by Shimba artisans.",
                    type = NotificationType.NEW_PRODUCT.name
                )
            )
        }
        return Result.success(Unit)
    }

    suspend fun deleteProductAsAdmin(productId: String): Result<Unit> {
        if (!isAdminUnlockedFlow.first()) return Result.failure(SecurityException("Admin authorization required."))
        productDao.deleteProduct(productId)
        return Result.success(Unit)
    }

    suspend fun upsertGemstoneAsAdmin(gemstone: GemstoneEntity): Result<Unit> {
        if (!isAdminUnlockedFlow.first()) return Result.failure(SecurityException("Admin authorization required."))
        gemstoneDao.upsertGemstone(gemstone.copy(updatedAt = System.currentTimeMillis()))
        return Result.success(Unit)
    }

    suspend fun updateOrderStatusAsAdmin(
        orderId: String,
        newStatus: OrderStatus,
        courierName: String,
        trackingNumber: String
    ): Result<Unit> {
        if (!isAdminUnlockedFlow.first()) return Result.failure(SecurityException("Admin authorization required."))
        val existing = orderDao.getOrderById(orderId)
            ?: return Result.failure(IllegalStateException("Order not found."))
        val now = System.currentTimeMillis()
        val updatedPaymentStatus = when (newStatus) {
            OrderStatus.REFUND_PROCESSED -> PaymentStatus.REFUNDED
            OrderStatus.PAYMENT_CONFIRMED -> PaymentStatus.VERIFIED
            else -> existing.paymentStatus
        }
        db.withTransaction {
            orderDao.upsertOrder(
                existing.copy(
                    orderStatus = newStatus,
                    paymentStatus = updatedPaymentStatus,
                    courierName = courierName.trim(),
                    trackingNumber = trackingNumber.trim(),
                    updatedAt = now
                )
            )
            // Restock if transitioning into CANCELLED or REFUND_PROCESSED from a verified order
            if ((newStatus == OrderStatus.CANCELLED || newStatus == OrderStatus.REFUND_PROCESSED) &&
                existing.orderStatus != OrderStatus.CANCELLED &&
                existing.orderStatus != OrderStatus.REFUND_PROCESSED &&
                existing.paymentStatus == PaymentStatus.VERIFIED
            ) {
                val items = orderDao.getOrderItems(orderId)
                for (item in items) {
                    val prod = productDao.getProductById(item.productId) ?: continue
                    val restoredQty = prod.availableQuantity + item.quantity
                    productDao.upsertProduct(
                        prod.copy(
                            availableQuantity = restoredQty,
                            stockStatus = if (restoredQty <= 3) StockStatus.LOW_STOCK else StockStatus.IN_STOCK,
                            updatedAt = now
                        )
                    )
                }
            }
            val type = when (newStatus) {
                OrderStatus.DELIVERED -> NotificationType.DELIVERED
                OrderStatus.SHIPPED, OrderStatus.OUT_FOR_DELIVERY -> NotificationType.SHIPPING_UPDATE
                else -> NotificationType.ORDER_CONFIRMED
            }
            val trackingSuffix = if (trackingNumber.isNotBlank()) " Tracking: $trackingNumber ($courierName)" else ""
            notificationDao.insertNotification(
                NotificationEntity(
                    id = "notif_${UUID.randomUUID().toString().take(10)}",
                    targetRole = "CUSTOMER",
                    userId = existing.userId,
                    title = "Order ${existing.orderNumber}: ${newStatus.label}",
                    message = "Your Shimba order is now ${newStatus.label}.$trackingSuffix",
                    type = type.name
                )
            )
        }
        return Result.success(Unit)
    }

    suspend fun upsertTestimonialAsAdmin(testimonial: TestimonialEntity): Result<Unit> {
        if (!isAdminUnlockedFlow.first()) return Result.failure(SecurityException("Only Shimba Admin can manage testimonials."))
        if (testimonial.isPublished && !testimonial.permissionConfirmed) {
            return Result.failure(IllegalArgumentException("Please confirm customer permission before publishing."))
        }
        testimonialDao.upsertTestimonial(testimonial)
        return Result.success(Unit)
    }

    suspend fun deleteTestimonialAsAdmin(id: String): Result<Unit> {
        if (!isAdminUnlockedFlow.first()) return Result.failure(SecurityException("Admin authorization required."))
        testimonialDao.deleteTestimonial(id)
        return Result.success(Unit)
    }

    suspend fun upsertCouponAsAdmin(coupon: CouponEntity, broadcastOffer: Boolean): Result<Unit> {
        if (!isAdminUnlockedFlow.first()) return Result.failure(SecurityException("Admin authorization required."))
        val normalized = coupon.copy(code = coupon.code.trim().uppercase(Locale.US))
        storeConfigDao.upsertCoupon(normalized)
        if (broadcastOffer && normalized.isActive) {
            notificationDao.insertNotification(
                NotificationEntity(
                    id = "notif_${UUID.randomUUID().toString().take(10)}",
                    targetRole = "CUSTOMER",
                    title = "Special Offer: ${normalized.code}",
                    message = "Enjoy ${normalized.discountPercent}% off (${normalized.description}).",
                    type = NotificationType.SPECIAL_OFFER.name
                )
            )
        }
        return Result.success(Unit)
    }

    suspend fun deleteCouponAsAdmin(code: String): Result<Unit> {
        if (!isAdminUnlockedFlow.first()) return Result.failure(SecurityException("Admin authorization required."))
        storeConfigDao.deleteCoupon(code)
        return Result.success(Unit)
    }

    suspend fun updateStoreSettingsAsAdmin(settings: StoreSettingsEntity): Result<Unit> {
        if (!isAdminUnlockedFlow.first()) return Result.failure(SecurityException("Admin authorization required."))
        storeConfigDao.upsertSettings(settings)
        return Result.success(Unit)
    }

    suspend fun markNotificationRead(id: String) {
        notificationDao.markRead(id)
    }

    fun buildBusinessReportCsv(
        orders: List<OrderEntity>,
        products: List<ProductEntity>,
        orderItems: List<OrderItemEntity>
    ): String {
        val df = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.US)
        val sb = StringBuilder()
        sb.appendLine("=== SHIMBA HANDICRAFTS & JEWELLERY BUSINESS REPORT ===")
        sb.appendLine("Generated,${df.format(Date())}")
        sb.appendLine()
        sb.appendLine("--- ORDERS & UPI PAYMENTS ---")
        sb.appendLine("OrderNumber,Customer,TotalINR,OrderStatus,PaymentStatus,UPIApp,UPIRef,Date")
        orders.forEach { o ->
            sb.appendLine("${o.orderNumber},\"${o.customerName}\",${o.totalPayableInr},${o.orderStatus.label},${o.paymentStatus.label},${o.upiApp},${o.upiTxnRef},${df.format(Date(o.createdAt))}")
        }
        sb.appendLine()
        sb.appendLine("--- INVENTORY REPORT ---")
        sb.appendLine("SKU,Name,Category,Gemstone,PriceINR,StockQty,Status")
        products.forEach { p ->
            sb.appendLine("${p.sku},\"${p.name}\",\"${p.category.displayName}\",\"${p.gemstoneName}\",${p.effectivePriceInr},${p.availableQuantity},${p.stockStatus.label}")
        }
        sb.appendLine()
        sb.appendLine("--- BEST SELLING PRODUCTS ---")
        sb.appendLine("ProductName,UnitsSold,RevenueINR")
        orderItems.groupBy { it.productName }.forEach { (name, items) ->
            val units = items.sumOf { it.quantity }
            val rev = items.sumOf { it.unitPriceInr * it.quantity }
            sb.appendLine("\"$name\",$units,$rev")
        }
        return sb.toString()
    }
}
