package com.example.ui.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.*
import com.example.data.model.MainCategory
import com.example.data.model.OrderStatus
import com.example.data.model.ProductSortOption
import com.example.data.model.UpiAppOption
import com.example.data.repository.ShimbaRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class CartLineItem(
    val cartItem: CartItemEntity,
    val product: ProductEntity
) {
    val lineTotal: Double get() = product.effectivePriceInr * cartItem.quantity
}

data class CartSummary(
    val lines: List<CartLineItem> = emptyList(),
    val subtotalInr: Double = 0.0,
    val discountInr: Double = 0.0,
    val appliedCoupon: CouponEntity? = null,
    val shippingChargeInr: Double = 0.0,
    val totalPayableInr: Double = 0.0,
    val freeShippingThresholdInr: Double = 1999.0
) {
    val itemCount: Int get() = lines.sumOf { it.cartItem.quantity }
    val amountForFreeShipping: Double
        get() = (freeShippingThresholdInr - (subtotalInr - discountInr)).coerceAtLeast(0.0)
}

sealed interface UpiCheckoutState {
    data object Idle : UpiCheckoutState
    data class AwaitingUpiConfirmation(
        val order: OrderEntity,
        val upiDeepLinkUri: Uri,
        val usesRemoteGateway: Boolean,
        val appLaunched: Boolean
    ) : UpiCheckoutState
    data class VerifiedSuccess(val order: OrderEntity) : UpiCheckoutState
    data class Failed(val orderId: String, val reason: String) : UpiCheckoutState
}

class ShimbaViewModel @JvmOverloads constructor(
    application: Application,
    private val repository: ShimbaRepository = ShimbaRepository(application)
) : AndroidViewModel(application) {

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    fun showMessage(msg: String) {
        _toastMessage.value = msg
    }

    fun clearMessage() {
        _toastMessage.value = null
    }

    val currentCustomerId: StateFlow<String?> = repository.currentCustomerIdFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val isAdminUnlocked: StateFlow<Boolean> = repository.isAdminUnlockedFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val storeSettings: StateFlow<StoreSettingsEntity> = repository.observeSettings()
        .map { it ?: StoreSettingsEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StoreSettingsEntity())

    val allProducts: StateFlow<List<ProductEntity>> = repository.observeAllProducts()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customerVisibleProducts: StateFlow<List<ProductEntity>> = combine(
        allProducts,
        storeSettings
    ) { products, settings ->
        if (settings.showOutOfStock) products
        else products.filter { it.availableQuantity > 0 && it.stockStatus.canPurchase() }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val gemstones: StateFlow<List<GemstoneEntity>> = repository.observeAllGemstones()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val publishedTestimonials: StateFlow<List<TestimonialEntity>> = repository.observePublishedTestimonials()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTestimonials: StateFlow<List<TestimonialEntity>> = repository.observeAllTestimonials()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCoupons: StateFlow<List<CouponEntity>> = repository.observeAllCoupons()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allCustomers: StateFlow<List<CustomerAccountEntity>> = repository.observeAllCustomers()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOrders: StateFlow<List<OrderEntity>> = repository.observeAllOrders()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allOrderItems: StateFlow<List<OrderItemEntity>> = repository.observeAllOrderItems()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allTransactions: StateFlow<List<PaymentTransactionEntity>> = repository.observeAllTransactions()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val adminNotifications: StateFlow<List<NotificationEntity>> = repository.observeAdminNotifications()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val currentCustomer: StateFlow<CustomerAccountEntity?> = currentCustomerId
        .flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(null) else repository.observeCustomer(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val addresses: StateFlow<List<AddressEntity>> = currentCustomerId
        .flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList()) else repository.observeAddresses(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val wishlistIds: StateFlow<Set<String>> = currentCustomerId
        .flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList()) else repository.observeWishlist(id)
        }
        .map { list -> list.map { it.productId }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())

    @OptIn(ExperimentalCoroutinesApi::class)
    val customerOrders: StateFlow<List<OrderEntity>> = currentCustomerId
        .flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList()) else repository.observeOrdersForUser(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val customerTransactions: StateFlow<List<PaymentTransactionEntity>> = currentCustomerId
        .flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList()) else repository.observeTransactionsForUser(id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val customerNotifications: StateFlow<List<NotificationEntity>> = currentCustomerId
        .flatMapLatest { id ->
            repository.observeCustomerNotifications(id ?: "")
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- SEARCH & FILTER STATE ---
    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _selectedCategory = MutableStateFlow<MainCategory?>(null)
    val selectedCategory: StateFlow<MainCategory?> = _selectedCategory.asStateFlow()

    private val _selectedGemstoneFilter = MutableStateFlow<String?>(null)
    val selectedGemstoneFilter: StateFlow<String?> = _selectedGemstoneFilter.asStateFlow()

    private val _maxPriceFilter = MutableStateFlow<Double?>(null)
    val maxPriceFilter: StateFlow<Double?> = _maxPriceFilter.asStateFlow()

    private val _sortOption = MutableStateFlow(ProductSortOption.FEATURED)
    val sortOption: StateFlow<ProductSortOption> = _sortOption.asStateFlow()

    fun setSearchQuery(q: String) { _searchQuery.value = q }
    fun setCategoryFilter(cat: MainCategory?) { _selectedCategory.value = cat }
    fun setGemstoneFilter(gem: String?) { _selectedGemstoneFilter.value = gem }
    fun setMaxPriceFilter(maxPrice: Double?) { _maxPriceFilter.value = maxPrice }
    fun setSortOption(sort: ProductSortOption) { _sortOption.value = sort }
    fun clearFilters() {
        _searchQuery.value = ""
        _selectedCategory.value = null
        _selectedGemstoneFilter.value = null
        _maxPriceFilter.value = null
        _sortOption.value = ProductSortOption.FEATURED
    }

    val filteredProducts: StateFlow<List<ProductEntity>> = combine(
        customerVisibleProducts,
        _searchQuery,
        _selectedCategory,
        _selectedGemstoneFilter,
        _maxPriceFilter,
        _sortOption
    ) { args ->
        @Suppress("UNCHECKED_CAST")
        val products = args[0] as List<ProductEntity>
        val q = (args[1] as String).trim().lowercase()
        val cat = args[2] as MainCategory?
        val gem = args[3] as String?
        val maxPrice = args[4] as Double?
        val sort = args[5] as ProductSortOption

        val filtered = products.filter { p ->
            val matchQuery = q.isEmpty() ||
                p.name.lowercase().contains(q) ||
                p.sku.lowercase().contains(q) ||
                p.gemstoneName.lowercase().contains(q) ||
                p.subCategory.lowercase().contains(q) ||
                p.material.lowercase().contains(q) ||
                p.description.lowercase().contains(q)
            val matchCat = cat == null || p.category == cat
            val matchGem = gem == null || p.gemstoneName.equals(gem, ignoreCase = true) ||
                p.subCategory.equals(gem, ignoreCase = true)
            val matchPrice = maxPrice == null || p.effectivePriceInr <= maxPrice
            matchQuery && matchCat && matchGem && matchPrice
        }

        when (sort) {
            ProductSortOption.FEATURED -> filtered.sortedByDescending { it.isFeatured }
            ProductSortOption.PRICE_LOW_HIGH -> filtered.sortedBy { it.effectivePriceInr }
            ProductSortOption.PRICE_HIGH_LOW -> filtered.sortedByDescending { it.effectivePriceInr }
            ProductSortOption.DISCOUNT -> filtered.sortedByDescending { it.discountPercent }
            ProductSortOption.TOP_RATED -> filtered.sortedByDescending { it.rating }
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // --- CART & COUPON ---
    private val _appliedCoupon = MutableStateFlow<CouponEntity?>(null)

    @OptIn(ExperimentalCoroutinesApi::class)
    val cartSummary: StateFlow<CartSummary> = combine(
        currentCustomerId.flatMapLatest { id ->
            if (id.isNullOrBlank()) flowOf(emptyList()) else repository.observeCart(id)
        },
        allProducts,
        _appliedCoupon,
        storeSettings
    ) { cartItems, products, coupon, settings ->
        val prodMap = products.associateBy { it.id }
        val lines = cartItems.mapNotNull { ci ->
            prodMap[ci.productId]?.let { CartLineItem(ci, it) }
        }
        val subtotal = lines.sumOf { it.lineTotal }
        val validCoupon = coupon?.takeIf { it.isActive && subtotal >= it.minOrderInr }
        val discount = if (validCoupon != null) {
            kotlin.math.round((subtotal * validCoupon.discountPercent) / 100.0)
        } else 0.0
        val afterDiscount = (subtotal - discount).coerceAtLeast(0.0)
        val shipping = if (lines.isEmpty() || afterDiscount >= settings.freeShippingThresholdInr) {
            0.0
        } else {
            settings.shippingFeeInr
        }
        CartSummary(
            lines = lines,
            subtotalInr = subtotal,
            discountInr = discount,
            appliedCoupon = validCoupon,
            shippingChargeInr = shipping,
            totalPayableInr = afterDiscount + shipping,
            freeShippingThresholdInr = settings.freeShippingThresholdInr
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), CartSummary())

    fun applyCoupon(code: String) {
        viewModelScope.launch {
            val res = repository.validateCoupon(code, cartSummary.value.subtotalInr)
            res.onSuccess {
                _appliedCoupon.value = it
                showMessage("Coupon ${it.code} applied (${it.discountPercent}% off)")
            }.onFailure {
                showMessage(it.message ?: "Invalid coupon")
            }
        }
    }

    fun removeCoupon() {
        _appliedCoupon.value = null
    }

    // --- DETAIL OBSERVATION ---
    fun observeProduct(id: String): Flow<ProductEntity?> = repository.observeProductById(id)
    fun observeGemstone(id: String): Flow<GemstoneEntity?> = repository.observeGemstoneById(id)
    fun observeOrder(orderId: String): Flow<OrderEntity?> = repository.observeOrderById(orderId)
    fun observeOrderItems(orderId: String): Flow<List<OrderItemEntity>> = repository.observeOrderItems(orderId)

    // --- CUSTOMER ACTIONS ---
    fun addToCart(
        productId: String,
        size: String = "",
        variation: String = "",
        quantity: Int = 1,
        onAdded: () -> Unit = {}
    ) {
        val uid = currentCustomerId.value
        if (uid.isNullOrBlank()) {
            showMessage("Please sign in or register in Profile to add items to your bag.")
            return
        }
        viewModelScope.launch {
            repository.addToCart(uid, productId, size, variation, quantity)
                .onSuccess {
                    showMessage("Added to your Shimba Bag")
                    onAdded()
                }
                .onFailure { showMessage(it.message ?: "Unable to add item") }
        }
    }

    fun updateCartQuantity(item: CartItemEntity, newQty: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(item, newQty)
                .onFailure { showMessage(it.message ?: "Stock limit reached") }
        }
    }

    fun removeCartItem(cartItemId: String) {
        viewModelScope.launch { repository.removeCartItem(cartItemId) }
    }

    fun toggleWishlist(productId: String) {
        val uid = currentCustomerId.value
        if (uid.isNullOrBlank()) {
            showMessage("Please sign in or register to save items to your Wishlist.")
            return
        }
        viewModelScope.launch {
            val added = repository.toggleWishlist(uid, productId)
            showMessage(if (added) "Saved to Wishlist" else "Removed from Wishlist")
        }
    }

    fun registerCustomer(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        onSuccess: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.registerCustomer(fullName, email, phone, password)
                .onSuccess {
                    showMessage("Welcome to Shimba, ${it.fullName}!")
                    onSuccess()
                }
                .onFailure { showMessage(it.message ?: "Registration failed") }
        }
    }

    fun loginCustomer(email: String, password: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.loginCustomer(email, password)
                .onSuccess {
                    showMessage("Welcome back, ${it.fullName}")
                    onSuccess()
                }
                .onFailure { showMessage(it.message ?: "Sign in failed") }
        }
    }

    fun logoutCustomer() {
        viewModelScope.launch {
            repository.logoutCustomer()
            showMessage("Signed out")
        }
    }

    fun updateProfile(fullName: String, phone: String) {
        val uid = currentCustomerId.value ?: return
        viewModelScope.launch {
            repository.updateCustomerProfile(uid, fullName, phone)
                .onSuccess { showMessage("Profile updated") }
                .onFailure { showMessage(it.message ?: "Update failed") }
        }
    }

    fun saveAddress(address: AddressEntity) {
        viewModelScope.launch {
            repository.saveAddress(address)
                .onSuccess { showMessage("Delivery address saved") }
                .onFailure { showMessage(it.message ?: "Invalid address") }
        }
    }

    fun deleteAddress(addressId: String) {
        viewModelScope.launch { repository.deleteAddress(addressId) }
    }

    // --- UPI CHECKOUT STATE MACHINE ---
    private val _upiCheckoutState = MutableStateFlow<UpiCheckoutState>(UpiCheckoutState.Idle)
    val upiCheckoutState: StateFlow<UpiCheckoutState> = _upiCheckoutState.asStateFlow()

    private var activeCheckoutWasBuyNow = false

    fun resetUpiCheckoutState() {
        _upiCheckoutState.value = UpiCheckoutState.Idle
    }

    fun startUpiPayment(
        address: AddressEntity,
        upiApp: UpiAppOption,
        idempotencyKey: String,
        buyNowProduct: ProductEntity? = null,
        buyNowSize: String = "",
        buyNowQty: Int = 1,
        launchUpiAppIntent: (Uri, UpiAppOption) -> Boolean
    ) {
        val customer = currentCustomer.value
        if (customer == null) {
            showMessage("Please sign in to place your order.")
            return
        }
        activeCheckoutWasBuyNow = buyNowProduct != null
        viewModelScope.launch {
            val res = repository.initiateUpiOrder(
                userId = customer.id,
                customerName = customer.fullName,
                customerPhone = customer.phone,
                shippingAddress = address.formatted(),
                couponCode = _appliedCoupon.value?.code ?: "",
                upiApp = upiApp,
                idempotencyKey = idempotencyKey,
                buyNowProduct = buyNowProduct,
                buyNowSize = buyNowSize,
                buyNowQty = buyNowQty
            )
            res.onSuccess { initiated ->
                val launched = launchUpiAppIntent(initiated.upiDeepLinkUri, upiApp)
                _upiCheckoutState.value = UpiCheckoutState.AwaitingUpiConfirmation(
                    order = initiated.order,
                    upiDeepLinkUri = initiated.upiDeepLinkUri,
                    usesRemoteGateway = initiated.usesRemoteGateway,
                    appLaunched = launched
                )
            }.onFailure {
                showMessage(it.message ?: "Unable to start UPI payment")
            }
        }
    }

    fun verifyUpiPayment(orderId: String, upiTxnRef: String) {
        viewModelScope.launch {
            repository.verifyAndConfirmUpiPayment(
                orderId = orderId,
                upiTxnRefInput = upiTxnRef,
                clearCartForUser = !activeCheckoutWasBuyNow
            ).onSuccess { confirmed ->
                if (!activeCheckoutWasBuyNow) _appliedCoupon.value = null
                _upiCheckoutState.value = UpiCheckoutState.VerifiedSuccess(confirmed)
            }.onFailure { err ->
                _upiCheckoutState.value = UpiCheckoutState.Failed(
                    orderId = orderId,
                    reason = err.message ?: "Payment verification failed"
                )
            }
        }
    }

    fun failUpiPayment(orderId: String, reason: String) {
        viewModelScope.launch {
            repository.markUpiPaymentFailed(orderId, reason)
            _upiCheckoutState.value = UpiCheckoutState.Failed(orderId, reason)
        }
    }

    // --- ADMIN ACTIONS ---
    fun setupAdminPin(pin: String, onDone: () -> Unit = {}) {
        viewModelScope.launch {
            repository.setupOwnerAdminPin(pin)
                .onSuccess {
                    showMessage("Owner Admin PIN configured and unlocked")
                    onDone()
                }
                .onFailure { showMessage(it.message ?: "PIN setup failed") }
        }
    }

    fun unlockAdmin(pin: String, onSuccess: () -> Unit = {}) {
        viewModelScope.launch {
            repository.verifyOwnerAdminPin(pin)
                .onSuccess {
                    showMessage("Admin Portal unlocked")
                    onSuccess()
                }
                .onFailure { showMessage(it.message ?: "Invalid PIN") }
        }
    }

    fun lockAdmin() {
        viewModelScope.launch {
            repository.lockAdminPortal()
            showMessage("Admin Portal locked")
        }
    }

    fun saveProductAsAdmin(product: ProductEntity, notifyLaunch: Boolean) {
        viewModelScope.launch {
            repository.upsertProductAsAdmin(product, notifyLaunch)
                .onSuccess { showMessage("Product saved: ${product.name}") }
                .onFailure { showMessage(it.message ?: "Failed to save product") }
        }
    }

    fun deleteProductAsAdmin(productId: String) {
        viewModelScope.launch {
            repository.deleteProductAsAdmin(productId)
                .onSuccess { showMessage("Product deleted") }
                .onFailure { showMessage(it.message ?: "Delete failed") }
        }
    }

    fun saveGemstoneAsAdmin(gemstone: GemstoneEntity) {
        viewModelScope.launch {
            repository.upsertGemstoneAsAdmin(gemstone)
                .onSuccess { showMessage("Gemstone updated: ${gemstone.name}") }
                .onFailure { showMessage(it.message ?: "Failed to update gemstone") }
        }
    }

    fun updateOrderStatusAsAdmin(
        orderId: String,
        newStatus: OrderStatus,
        courierName: String,
        trackingNumber: String
    ) {
        viewModelScope.launch {
            repository.updateOrderStatusAsAdmin(orderId, newStatus, courierName, trackingNumber)
                .onSuccess { showMessage("Order updated to ${newStatus.label}") }
                .onFailure { showMessage(it.message ?: "Order update failed") }
        }
    }

    fun saveTestimonialAsAdmin(testimonial: TestimonialEntity) {
        viewModelScope.launch {
            repository.upsertTestimonialAsAdmin(testimonial)
                .onSuccess { showMessage("Testimonial saved") }
                .onFailure { showMessage(it.message ?: "Failed to save testimonial") }
        }
    }

    fun deleteTestimonialAsAdmin(id: String) {
        viewModelScope.launch {
            repository.deleteTestimonialAsAdmin(id)
                .onSuccess { showMessage("Testimonial deleted") }
                .onFailure { showMessage(it.message ?: "Delete failed") }
        }
    }

    fun saveCouponAsAdmin(coupon: CouponEntity, broadcastOffer: Boolean) {
        viewModelScope.launch {
            repository.upsertCouponAsAdmin(coupon, broadcastOffer)
                .onSuccess { showMessage("Coupon ${coupon.code} saved") }
                .onFailure { showMessage(it.message ?: "Coupon save failed") }
        }
    }

    fun deleteCouponAsAdmin(code: String) {
        viewModelScope.launch {
            repository.deleteCouponAsAdmin(code)
                .onSuccess { showMessage("Coupon removed") }
        }
    }

    fun saveStoreSettingsAsAdmin(settings: StoreSettingsEntity) {
        viewModelScope.launch {
            repository.updateStoreSettingsAsAdmin(settings)
                .onSuccess { showMessage("Store settings updated") }
                .onFailure { showMessage(it.message ?: "Settings update failed") }
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch { repository.markNotificationRead(id) }
    }

    fun generateCsvReport(): String = repository.buildBusinessReportCsv(
        orders = allOrders.value,
        products = allProducts.value,
        orderItems = allOrderItems.value
    )
}
