package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import com.example.data.model.MainCategory
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentStatus
import com.example.data.model.StockStatus

class ShimbaTypeConverters {
    @TypeConverter
    fun fromMainCategory(value: MainCategory): String = value.name

    @TypeConverter
    fun toMainCategory(value: String): MainCategory =
        MainCategory.entries.firstOrNull { it.name == value } ?: MainCategory.GEMSTONE_JEWELLERY

    @TypeConverter
    fun fromStockStatus(value: StockStatus): String = value.name

    @TypeConverter
    fun toStockStatus(value: String): StockStatus =
        StockStatus.entries.firstOrNull { it.name == value } ?: StockStatus.IN_STOCK

    @TypeConverter
    fun fromOrderStatus(value: OrderStatus): String = value.name

    @TypeConverter
    fun toOrderStatus(value: String): OrderStatus =
        OrderStatus.entries.firstOrNull { it.name == value } ?: OrderStatus.ORDER_PLACED

    @TypeConverter
    fun fromPaymentStatus(value: PaymentStatus): String = value.name

    @TypeConverter
    fun toPaymentStatus(value: String): PaymentStatus =
        PaymentStatus.entries.firstOrNull { it.name == value } ?: PaymentStatus.PENDING
}

@Database(
    entities = [
        ProductEntity::class,
        GemstoneEntity::class,
        CartItemEntity::class,
        WishlistEntity::class,
        CustomerAccountEntity::class,
        AddressEntity::class,
        OrderEntity::class,
        OrderItemEntity::class,
        PaymentTransactionEntity::class,
        TestimonialEntity::class,
        CouponEntity::class,
        StoreSettingsEntity::class,
        NotificationEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(ShimbaTypeConverters::class)
abstract class ShimbaDatabase : RoomDatabase() {
    abstract fun productDao(): ProductDao
    abstract fun gemstoneDao(): GemstoneDao
    abstract fun cartDao(): CartDao
    abstract fun wishlistDao(): WishlistDao
    abstract fun accountDao(): AccountDao
    abstract fun orderDao(): OrderDao
    abstract fun testimonialDao(): TestimonialDao
    abstract fun storeConfigDao(): StoreConfigDao
    abstract fun notificationDao(): NotificationDao

    companion object {
        @Volatile
        private var INSTANCE: ShimbaDatabase? = null

        fun getInstance(context: Context): ShimbaDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    ShimbaDatabase::class.java,
                    "shimba_store.db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}
