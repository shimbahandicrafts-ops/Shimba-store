package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ProductDao {
    @Query("SELECT * FROM products ORDER BY isFeatured DESC, updatedAt DESC")
    fun observeAllProducts(): Flow<List<ProductEntity>>

    @Query("SELECT * FROM products WHERE id = :id")
    fun observeProductById(id: String): Flow<ProductEntity?>

    @Query("SELECT * FROM products WHERE id = :id")
    suspend fun getProductById(id: String): ProductEntity?

    @Query("SELECT COUNT(*) FROM products")
    suspend fun countProducts(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProducts(products: List<ProductEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProduct(product: ProductEntity)

    @Query("DELETE FROM products WHERE id = :id")
    suspend fun deleteProduct(id: String)
}

@Dao
interface GemstoneDao {
    @Query("SELECT * FROM gemstones ORDER BY isFeatured DESC, name ASC")
    fun observeAllGemstones(): Flow<List<GemstoneEntity>>

    @Query("SELECT * FROM gemstones WHERE id = :id")
    fun observeGemstoneById(id: String): Flow<GemstoneEntity?>

    @Query("SELECT COUNT(*) FROM gemstones")
    suspend fun countGemstones(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertGemstones(gemstones: List<GemstoneEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGemstone(gemstone: GemstoneEntity)

    @Query("DELETE FROM gemstones WHERE id = :id")
    suspend fun deleteGemstone(id: String)
}

@Dao
interface CartDao {
    @Query("SELECT * FROM cart_items WHERE userId = :userId ORDER BY addedAt DESC")
    fun observeCart(userId: String): Flow<List<CartItemEntity>>

    @Query("SELECT * FROM cart_items WHERE userId = :userId")
    suspend fun getCartList(userId: String): List<CartItemEntity>

    @Query("SELECT * FROM cart_items WHERE userId = :userId AND productId = :productId AND selectedSize = :size AND selectedVariation = :variation LIMIT 1")
    suspend fun findCartItem(userId: String, productId: String, size: String, variation: String): CartItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCartItem(item: CartItemEntity)

    @Query("DELETE FROM cart_items WHERE id = :id")
    suspend fun removeCartItem(id: String)

    @Query("DELETE FROM cart_items WHERE userId = :userId")
    suspend fun clearCart(userId: String)
}

@Dao
interface WishlistDao {
    @Query("SELECT * FROM wishlist_items WHERE userId = :userId ORDER BY addedAt DESC")
    fun observeWishlist(userId: String): Flow<List<WishlistEntity>>

    @Query("SELECT * FROM wishlist_items WHERE userId = :userId AND productId = :productId LIMIT 1")
    suspend fun findWishlistItem(userId: String, productId: String): WishlistEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWishlist(item: WishlistEntity)

    @Query("DELETE FROM wishlist_items WHERE userId = :userId AND productId = :productId")
    suspend fun removeWishlist(userId: String, productId: String)
}

@Dao
interface AccountDao {
    @Query("SELECT * FROM customer_accounts ORDER BY createdAt DESC")
    fun observeAllCustomers(): Flow<List<CustomerAccountEntity>>

    @Query("SELECT * FROM customer_accounts WHERE id = :id LIMIT 1")
    fun observeCustomerById(id: String): Flow<CustomerAccountEntity?>

    @Query("SELECT * FROM customer_accounts WHERE email = :email LIMIT 1")
    suspend fun getByEmail(email: String): CustomerAccountEntity?

    @Query("SELECT * FROM customer_accounts WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): CustomerAccountEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCustomer(account: CustomerAccountEntity)

    @Query("SELECT * FROM addresses WHERE userId = :userId ORDER BY isDefault DESC, id ASC")
    fun observeAddresses(userId: String): Flow<List<AddressEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAddress(address: AddressEntity)

    @Query("UPDATE addresses SET isDefault = 0 WHERE userId = :userId")
    suspend fun clearDefaultAddresses(userId: String)

    @Query("DELETE FROM addresses WHERE id = :id")
    suspend fun deleteAddress(id: String)
}

@Dao
interface OrderDao {
    @Query("SELECT * FROM orders ORDER BY createdAt DESC")
    fun observeAllOrders(): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeOrdersForUser(userId: String): Flow<List<OrderEntity>>

    @Query("SELECT * FROM orders WHERE id = :orderId LIMIT 1")
    fun observeOrderById(orderId: String): Flow<OrderEntity?>

    @Query("SELECT * FROM orders WHERE id = :orderId LIMIT 1")
    suspend fun getOrderById(orderId: String): OrderEntity?

    @Query("SELECT * FROM orders WHERE idempotencyKey = :key LIMIT 1")
    suspend fun getOrderByIdempotencyKey(key: String): OrderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOrder(order: OrderEntity)

    @Query("SELECT * FROM order_items")
    fun observeAllOrderItems(): Flow<List<OrderItemEntity>>

    @Query("SELECT * FROM order_items WHERE orderId = :orderId")
    fun observeOrderItems(orderId: String): Flow<List<OrderItemEntity>>

    @Query("SELECT * FROM order_items WHERE orderId = :orderId")
    suspend fun getOrderItems(orderId: String): List<OrderItemEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrderItems(items: List<OrderItemEntity>)

    @Query("SELECT * FROM payment_transactions ORDER BY createdAt DESC")
    fun observeAllTransactions(): Flow<List<PaymentTransactionEntity>>

    @Query("SELECT * FROM payment_transactions WHERE userId = :userId ORDER BY createdAt DESC")
    fun observeTransactionsForUser(userId: String): Flow<List<PaymentTransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTransaction(txn: PaymentTransactionEntity)
}

@Dao
interface TestimonialDao {
    @Query("SELECT * FROM testimonials WHERE isPublished = 1 ORDER BY isFeatured DESC, displayOrder ASC, createdAt DESC")
    fun observePublishedTestimonials(): Flow<List<TestimonialEntity>>

    @Query("SELECT * FROM testimonials ORDER BY displayOrder ASC, createdAt DESC")
    fun observeAllTestimonials(): Flow<List<TestimonialEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTestimonial(testimonial: TestimonialEntity)

    @Query("DELETE FROM testimonials WHERE id = :id")
    suspend fun deleteTestimonial(id: String)
}

@Dao
interface StoreConfigDao {
    @Query("SELECT * FROM coupons ORDER BY code ASC")
    fun observeAllCoupons(): Flow<List<CouponEntity>>

    @Query("SELECT * FROM coupons WHERE code = :code AND isActive = 1 LIMIT 1")
    suspend fun findActiveCoupon(code: String): CouponEntity?

    @Query("SELECT COUNT(*) FROM coupons")
    suspend fun countCoupons(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCoupons(coupons: List<CouponEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCoupon(coupon: CouponEntity)

    @Query("DELETE FROM coupons WHERE code = :code")
    suspend fun deleteCoupon(code: String)

    @Query("SELECT * FROM store_settings WHERE id = 1 LIMIT 1")
    fun observeSettings(): Flow<StoreSettingsEntity?>

    @Query("SELECT * FROM store_settings WHERE id = 1 LIMIT 1")
    suspend fun getSettings(): StoreSettingsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertSettings(settings: StoreSettingsEntity)
}

@Dao
interface NotificationDao {
    @Query("SELECT * FROM notifications WHERE targetRole = 'CUSTOMER' AND (userId = '' OR userId = :userId) ORDER BY createdAt DESC")
    fun observeCustomerNotifications(userId: String): Flow<List<NotificationEntity>>

    @Query("SELECT * FROM notifications WHERE targetRole = 'ADMIN' ORDER BY createdAt DESC")
    fun observeAdminNotifications(): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markRead(id: String)
}
