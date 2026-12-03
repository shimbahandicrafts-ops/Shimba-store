package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.data.local.ProductEntity
import com.example.data.network.UpiPaymentHelper
import com.example.ui.screens.admin.AdminPortalScreen
import com.example.ui.screens.customer.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.ShimbaViewModel
import kotlinx.coroutines.delay

object Routes {
    const val HOME = "home"
    const val CATALOG = "catalog"
    const val GEMSTONES = "gemstones"
    const val CART = "cart"
    const val ACCOUNT = "account"
    const val PRODUCT_DETAIL = "product/{productId}"
    const val GEMSTONE_DETAIL = "gemstone/{gemstoneId}"
    const val CHECKOUT = "checkout"
    const val ORDER_DETAIL = "order/{orderId}"
    const val TESTIMONIALS = "testimonials"
    const val SUPPORT = "support"
    const val NOTIFICATIONS = "notifications"
    const val ADMIN = "admin"

    fun product(id: String) = "product/$id"
    fun gemstone(id: String) = "gemstone/$id"
    fun order(id: String) = "order/$id"
}

private data class BottomNavTab(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val navyInt = ShimbaNavy.toArgb()
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(navyInt),
            navigationBarStyle = SystemBarStyle.dark(navyInt)
        )
        setContent {
            ShimbaTheme {
                ShimbaAppRoot()
            }
        }
    }
}

@Composable
fun ShimbaAppRoot(
    viewModel: ShimbaViewModel = viewModel()
) {
    val context = LocalContext.current
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    var showSplash by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(900)
        showSplash = false
    }

    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    LaunchedEffect(toastMessage) {
        toastMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessage()
        }
    }

    val visibleProducts by viewModel.customerVisibleProducts.collectAsStateWithLifecycle()
    val allProducts by viewModel.allProducts.collectAsStateWithLifecycle()
    val filteredProducts by viewModel.filteredProducts.collectAsStateWithLifecycle()
    val gemstones by viewModel.gemstones.collectAsStateWithLifecycle()
    val publishedTestimonials by viewModel.publishedTestimonials.collectAsStateWithLifecycle()
    val allTestimonials by viewModel.allTestimonials.collectAsStateWithLifecycle()
    val wishlistIds by viewModel.wishlistIds.collectAsStateWithLifecycle()
    val cartSummary by viewModel.cartSummary.collectAsStateWithLifecycle()
    val currentCustomer by viewModel.currentCustomer.collectAsStateWithLifecycle()
    val addresses by viewModel.addresses.collectAsStateWithLifecycle()
    val customerOrders by viewModel.customerOrders.collectAsStateWithLifecycle()
    val customerTransactions by viewModel.customerTransactions.collectAsStateWithLifecycle()
    val customerNotifications by viewModel.customerNotifications.collectAsStateWithLifecycle()
    val storeSettings by viewModel.storeSettings.collectAsStateWithLifecycle()
    val isAdminUnlocked by viewModel.isAdminUnlocked.collectAsStateWithLifecycle()
    val allOrders by viewModel.allOrders.collectAsStateWithLifecycle()
    val allOrderItems by viewModel.allOrderItems.collectAsStateWithLifecycle()
    val allTransactions by viewModel.allTransactions.collectAsStateWithLifecycle()
    val allCustomers by viewModel.allCustomers.collectAsStateWithLifecycle()
    val allCoupons by viewModel.allCoupons.collectAsStateWithLifecycle()
    val adminNotifications by viewModel.adminNotifications.collectAsStateWithLifecycle()
    val upiCheckoutState by viewModel.upiCheckoutState.collectAsStateWithLifecycle()

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val selectedGemstoneFilter by viewModel.selectedGemstoneFilter.collectAsStateWithLifecycle()
    val maxPriceFilter by viewModel.maxPriceFilter.collectAsStateWithLifecycle()
    val sortOption by viewModel.sortOption.collectAsStateWithLifecycle()

    var pendingBuyNowProduct by remember { mutableStateOf<ProductEntity?>(null) }
    var pendingBuyNowSize by remember { mutableStateOf("") }
    var pendingBuyNowQty by remember { mutableIntStateOf(1) }

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val topLevelTabs = remember {
        listOf(
            BottomNavTab(Routes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
            BottomNavTab(Routes.CATALOG, "Shop", Icons.Filled.Storefront, Icons.Outlined.Storefront),
            BottomNavTab(Routes.GEMSTONES, "Gems", Icons.Filled.Diamond, Icons.Outlined.Diamond),
            BottomNavTab(Routes.CART, "Bag", Icons.Filled.ShoppingBag, Icons.Outlined.ShoppingBag),
            BottomNavTab(Routes.ACCOUNT, "Account", Icons.Filled.Person, Icons.Outlined.Person)
        )
    }
    val showTopLevelNav = currentRoute in topLevelTabs.map { it.route }
    val unreadNotifCount = customerNotifications.count { !it.isRead }
    val wishlistProducts = remember(allProducts, wishlistIds) {
        allProducts.filter { wishlistIds.contains(it.id) }
    }

    fun navigateTopTab(route: String) {
        navController.navigate(route) {
            popUpTo(Routes.HOME) { saveState = true }
            launchSingleTop = true
            restoreState = true
        }
    }

    fun startBuyNow(product: ProductEntity, size: String, qty: Int) {
        if (currentCustomer == null) {
            viewModel.showMessage("Please sign in or register first to place a UPI order.")
            navigateTopTab(Routes.ACCOUNT)
            return
        }
        pendingBuyNowProduct = product
        pendingBuyNowSize = size
        pendingBuyNowQty = qty
        viewModel.resetUpiCheckoutState()
        navController.navigate(Routes.CHECKOUT)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = ShimbaCream,
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (showTopLevelNav && !useNavRail) {
                        NavigationBar(
                            containerColor = ShimbaNavy,
                            contentColor = ShimbaGoldLight,
                            windowInsets = WindowInsets.navigationBars
                        ) {
                            topLevelTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopTab(tab.route) },
                                    icon = {
                                        if (tab.route == Routes.CART && cartSummary.itemCount > 0) {
                                            BadgedBox(
                                                badge = {
                                                    Badge(containerColor = ShimbaGold) {
                                                        Text(cartSummary.itemCount.toString(), color = ShimbaNavy)
                                                    }
                                                }
                                            ) {
                                                Icon(
                                                    imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                    contentDescription = tab.label
                                                )
                                            }
                                        } else {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        }
                                    },
                                    label = { Text(tab.label, style = MaterialTheme.typography.labelSmall) },
                                    colors = NavigationBarItemDefaults.colors(
                                        selectedIconColor = ShimbaNavy,
                                        selectedTextColor = ShimbaGoldLight,
                                        indicatorColor = ShimbaGold,
                                        unselectedIconColor = ShimbaCream.copy(alpha = 0.72f),
                                        unselectedTextColor = ShimbaCream.copy(alpha = 0.72f)
                                    ),
                                    modifier = Modifier.testTag("nav_${tab.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (showTopLevelNav && useNavRail) {
                        NavigationRail(
                            containerColor = ShimbaNavy,
                            contentColor = ShimbaGoldLight
                        ) {
                            Spacer(modifier = Modifier.height(12.dp))
                            topLevelTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    colors = NavigationRailItemDefaults.colors(
                                        selectedIconColor = ShimbaNavy,
                                        selectedTextColor = ShimbaGoldLight,
                                        indicatorColor = ShimbaGold,
                                        unselectedIconColor = ShimbaCream.copy(alpha = 0.72f),
                                        unselectedTextColor = ShimbaCream.copy(alpha = 0.72f)
                                    )
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = Routes.HOME,
                        modifier = Modifier.weight(1f).fillMaxHeight()
                    ) {
                        composable(Routes.HOME) {
                            HomeScreen(
                                products = visibleProducts,
                                gemstones = gemstones,
                                testimonials = publishedTestimonials,
                                wishlistIds = wishlistIds,
                                unreadNotifCount = unreadNotifCount,
                                onCategoryClick = { cat ->
                                    viewModel.clearFilters()
                                    viewModel.setCategoryFilter(cat)
                                    navigateTopTab(Routes.CATALOG)
                                },
                                onExploreAllClick = {
                                    viewModel.clearFilters()
                                    navigateTopTab(Routes.CATALOG)
                                },
                                onGemstoneClick = { gemId ->
                                    navController.navigate(Routes.gemstone(gemId))
                                },
                                onViewAllGemstonesClick = {
                                    navigateTopTab(Routes.GEMSTONES)
                                },
                                onProductClick = { prodId ->
                                    navController.navigate(Routes.product(prodId))
                                },
                                onWishlistToggle = { viewModel.toggleWishlist(it) },
                                onQuickAdd = { prod ->
                                    viewModel.addToCart(prod.id, prod.sizeList.firstOrNull() ?: "", prod.variationList.firstOrNull() ?: "", 1)
                                },
                                onTestimonialsClick = { navController.navigate(Routes.TESTIMONIALS) },
                                onNotificationsClick = { navController.navigate(Routes.NOTIFICATIONS) },
                                onSupportClick = { navController.navigate(Routes.SUPPORT) }
                            )
                        }

                        composable(Routes.CATALOG) {
                            CatalogScreen(
                                products = filteredProducts,
                                gemstones = gemstones,
                                wishlistIds = wishlistIds,
                                searchQuery = searchQuery,
                                selectedCategory = selectedCategory,
                                selectedGemstone = selectedGemstoneFilter,
                                maxPriceFilter = maxPriceFilter,
                                sortOption = sortOption,
                                onSearchChange = viewModel::setSearchQuery,
                                onCategorySelect = viewModel::setCategoryFilter,
                                onGemstoneSelect = viewModel::setGemstoneFilter,
                                onMaxPriceSelect = viewModel::setMaxPriceFilter,
                                onSortSelect = viewModel::setSortOption,
                                onClearFilters = viewModel::clearFilters,
                                onProductClick = { navController.navigate(Routes.product(it)) },
                                onWishlistToggle = { viewModel.toggleWishlist(it) },
                                onQuickAdd = { prod ->
                                    viewModel.addToCart(prod.id, prod.sizeList.firstOrNull() ?: "", prod.variationList.firstOrNull() ?: "", 1)
                                }
                            )
                        }

                        composable(Routes.GEMSTONES) {
                            GemstoneLibraryScreen(
                                gemstones = gemstones,
                                onGemstoneClick = { navController.navigate(Routes.gemstone(it)) }
                            )
                        }

                        composable(Routes.CART) {
                            CartScreen(
                                cartSummary = cartSummary,
                                isSignedIn = currentCustomer != null,
                                onUpdateQty = viewModel::updateCartQuantity,
                                onRemoveItem = viewModel::removeCartItem,
                                onApplyCoupon = viewModel::applyCoupon,
                                onRemoveCoupon = viewModel::removeCoupon,
                                onProductClick = { navController.navigate(Routes.product(it)) },
                                onProceedToUpiCheckout = {
                                    pendingBuyNowProduct = null
                                    viewModel.resetUpiCheckoutState()
                                    navController.navigate(Routes.CHECKOUT)
                                },
                                onGoToProfileAuth = { navigateTopTab(Routes.ACCOUNT) }
                            )
                        }

                        composable(Routes.ACCOUNT) {
                            CustomerAccountScreen(
                                customer = currentCustomer,
                                addresses = addresses,
                                orders = customerOrders,
                                transactions = customerTransactions,
                                wishlistProducts = wishlistProducts,
                                onRegister = { n, e, p, pw -> viewModel.registerCustomer(n, e, p, pw) },
                                onLogin = { e, pw -> viewModel.loginCustomer(e, pw) },
                                onLogout = viewModel::logoutCustomer,
                                onUpdateProfile = viewModel::updateProfile,
                                onSaveAddress = viewModel::saveAddress,
                                onDeleteAddress = viewModel::deleteAddress,
                                onOrderClick = { navController.navigate(Routes.order(it)) },
                                onProductClick = { navController.navigate(Routes.product(it)) },
                                onWishlistToggle = { viewModel.toggleWishlist(it) },
                                onQuickAdd = { prod ->
                                    viewModel.addToCart(prod.id, prod.sizeList.firstOrNull() ?: "", "", 1)
                                },
                                onOpenTestimonials = { navController.navigate(Routes.TESTIMONIALS) },
                                onOpenSupport = { navController.navigate(Routes.SUPPORT) },
                                onOpenAdminPortal = { navController.navigate(Routes.ADMIN) }
                            )
                        }

                        composable(
                            route = Routes.PRODUCT_DETAIL,
                            arguments = listOf(navArgument("productId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val productId = backStackEntry.arguments?.getString("productId") ?: ""
                            val product by viewModel.observeProduct(productId).collectAsStateWithLifecycle(initialValue = null)
                            val related = remember(product, visibleProducts) {
                                product?.let { p ->
                                    visibleProducts.filter { it.id != p.id && it.category == p.category }.take(6)
                                } ?: emptyList()
                            }
                            ProductDetailScreen(
                                product = product,
                                relatedProducts = related,
                                wishlistIds = wishlistIds,
                                onBack = { navController.popBackStack() },
                                onAddToCart = { prod, size, variation, qty ->
                                    viewModel.addToCart(prod.id, size, variation, qty)
                                },
                                onBuyNow = { prod, size, qty -> startBuyNow(prod, size, qty) },
                                onWishlistToggle = { viewModel.toggleWishlist(it) },
                                onProductClick = { navController.navigate(Routes.product(it)) },
                                onOpenGemstoneGuide = product?.gemstoneName?.takeIf { it.isNotBlank() }?.let { gemName ->
                                    {
                                        val gem = gemstones.firstOrNull { it.name.equals(gemName, ignoreCase = true) }
                                        if (gem != null) navController.navigate(Routes.gemstone(gem.id))
                                    }
                                }
                            )
                        }

                        composable(
                            route = Routes.GEMSTONE_DETAIL,
                            arguments = listOf(navArgument("gemstoneId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val gemId = backStackEntry.arguments?.getString("gemstoneId") ?: ""
                            val gemstone by viewModel.observeGemstone(gemId).collectAsStateWithLifecycle(initialValue = null)
                            val matchingProducts = remember(gemstone, visibleProducts) {
                                gemstone?.let { g ->
                                    visibleProducts.filter {
                                        it.gemstoneName.equals(g.name, ignoreCase = true) ||
                                            it.subCategory.equals(g.name, ignoreCase = true)
                                    }
                                } ?: emptyList()
                            }
                            GemstoneDetailScreen(
                                gemstone = gemstone,
                                allGemstones = gemstones,
                                matchingProducts = matchingProducts,
                                wishlistIds = wishlistIds,
                                onBack = { navController.popBackStack() },
                                onProductClick = { navController.navigate(Routes.product(it)) },
                                onRelatedGemstoneClick = { relId -> navController.navigate(Routes.gemstone(relId)) },
                                onAddToCart = { prod, size ->
                                    viewModel.addToCart(prod.id, size, prod.variationList.firstOrNull() ?: "", 1)
                                },
                                onBuyNow = { prod, size -> startBuyNow(prod, size, 1) },
                                onWishlistToggle = { viewModel.toggleWishlist(it) }
                            )
                        }

                        composable(Routes.CHECKOUT) {
                            UpiCheckoutScreen(
                                customer = currentCustomer,
                                addresses = addresses,
                                cartSummary = cartSummary,
                                buyNowProduct = pendingBuyNowProduct,
                                buyNowSize = pendingBuyNowSize,
                                buyNowQty = pendingBuyNowQty,
                                storeSettings = storeSettings,
                                checkoutState = upiCheckoutState,
                                onBack = { navController.popBackStack() },
                                onSaveAddress = viewModel::saveAddress,
                                onInitiateUpi = { addr, upiApp, idem ->
                                    viewModel.startUpiPayment(
                                        address = addr,
                                        upiApp = upiApp,
                                        idempotencyKey = idem,
                                        buyNowProduct = pendingBuyNowProduct,
                                        buyNowSize = pendingBuyNowSize,
                                        buyNowQty = pendingBuyNowQty,
                                        launchUpiAppIntent = { uri, option ->
                                            UpiPaymentHelper.launchUpiApp(context, uri, option)
                                        }
                                    )
                                },
                                onVerifyUpiPayment = viewModel::verifyUpiPayment,
                                onFailUpiPayment = viewModel::failUpiPayment,
                                onViewOrderReceipt = { orderId ->
                                    navController.navigate(Routes.order(orderId)) {
                                        popUpTo(Routes.HOME)
                                    }
                                },
                                onDoneReset = {
                                    pendingBuyNowProduct = null
                                    viewModel.resetUpiCheckoutState()
                                }
                            )
                        }

                        composable(
                            route = Routes.ORDER_DETAIL,
                            arguments = listOf(navArgument("orderId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val orderId = backStackEntry.arguments?.getString("orderId") ?: ""
                            val order by viewModel.observeOrder(orderId).collectAsStateWithLifecycle(initialValue = null)
                            val items by viewModel.observeOrderItems(orderId).collectAsStateWithLifecycle(initialValue = emptyList())
                            OrderDetailScreen(
                                order = order,
                                items = items,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.TESTIMONIALS) {
                            TestimonialsScreen(
                                testimonials = publishedTestimonials,
                                onBack = { navController.popBackStack() },
                                onRelatedProductClick = { navController.navigate(Routes.product(it)) }
                            )
                        }

                        composable(Routes.SUPPORT) {
                            CustomerSupportScreen(
                                storeSettings = storeSettings,
                                onBack = { navController.popBackStack() }
                            )
                        }

                        composable(Routes.NOTIFICATIONS) {
                            NotificationsScreen(
                                notifications = customerNotifications,
                                onBack = { navController.popBackStack() },
                                onMarkRead = viewModel::markNotificationRead
                            )
                        }

                        composable(Routes.ADMIN) {
                            AdminPortalScreen(
                                isUnlocked = isAdminUnlocked,
                                storeSettings = storeSettings,
                                products = allProducts,
                                gemstones = gemstones,
                                orders = allOrders,
                                orderItems = allOrderItems,
                                transactions = allTransactions,
                                customers = allCustomers,
                                testimonials = allTestimonials,
                                coupons = allCoupons,
                                adminNotifications = adminNotifications,
                                onBack = { navController.popBackStack() },
                                onSetupPin = { pin -> viewModel.setupAdminPin(pin) },
                                onUnlockWithPin = { pin -> viewModel.unlockAdmin(pin) },
                                onLockAdmin = viewModel::lockAdmin,
                                onSaveProduct = viewModel::saveProductAsAdmin,
                                onDeleteProduct = viewModel::deleteProductAsAdmin,
                                onSaveGemstone = viewModel::saveGemstoneAsAdmin,
                                onUpdateOrderStatus = viewModel::updateOrderStatusAsAdmin,
                                onSaveTestimonial = viewModel::saveTestimonialAsAdmin,
                                onDeleteTestimonial = viewModel::deleteTestimonialAsAdmin,
                                onSaveCoupon = viewModel::saveCouponAsAdmin,
                                onDeleteCoupon = viewModel::deleteCouponAsAdmin,
                                onSaveSettings = viewModel::saveStoreSettingsAsAdmin,
                                onGenerateCsvReport = viewModel::generateCsvReport
                            )
                        }
                    }
                }
            }
        }

        // Branded Luxury Splash Overlay
        AnimatedVisibility(
            visible = showSplash,
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(listOf(ShimbaNavy, ShimbaNavyElevated))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(32.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.shimba_icon_fg_1796280601143),
                        contentDescription = "Shimba Crest",
                        modifier = Modifier
                            .size(116.dp)
                            .clip(CircleShape)
                            .border(2.dp, ShimbaGold, CircleShape),
                        contentScale = ContentScale.Crop
                    )
                    Spacer(modifier = Modifier.height(18.dp))
                    Text(
                        text = "SHIMBA",
                        style = MaterialTheme.typography.displayLarge.copy(fontWeight = FontWeight.Bold),
                        color = ShimbaGoldLight
                    )
                    Text(
                        text = "Handicrafts & Jewellery",
                        style = MaterialTheme.typography.titleMedium,
                        color = ShimbaCream
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Text(
                        text = "Handcrafted by Nature. Made for You.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = ShimbaGold,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}
