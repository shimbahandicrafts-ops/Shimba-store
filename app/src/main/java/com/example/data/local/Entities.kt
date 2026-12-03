package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.model.MainCategory
import com.example.data.model.OrderStatus
import com.example.data.model.PaymentStatus
import com.example.data.model.StockStatus

@Entity(tableName = "products")
data class ProductEntity(
    @PrimaryKey val id: String,
    val sku: String,
    val name: String,
    val category: MainCategory,
    val subCategory: String,
    val gemstoneName: String = "",
    val description: String,
    val culturalSignificance: String = "",
    val handcraftingProcess: String = "",
    val artisanInfo: String = "",
    val material: String = "",
    val colourFinish: String = "",
    val heightCm: Double = 0.0,
    val widthCm: Double = 0.0,
    val lengthCm: Double = 0.0,
    val weightGrams: Double = 0.0,
    val priceInr: Double,
    val discountPriceInr: Double? = null,
    val availableQuantity: Int,
    val stockStatus: StockStatus,
    val sizesCsv: String = "",
    val variationsCsv: String = "",
    val careInstructions: String = "",
    val imageRefsCsv: String = "cat_gemstone",
    val rating: Double = 4.9,
    val reviewCount: Int = 0,
    val isFeatured: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    val effectivePriceInr: Double
        get() = if (discountPriceInr != null && discountPriceInr > 0.0 && discountPriceInr < priceInr) {
            discountPriceInr
        } else {
            priceInr
        }

    val discountPercent: Int
        get() = if (discountPriceInr != null && discountPriceInr > 0.0 && discountPriceInr < priceInr && priceInr > 0.0) {
            (((priceInr - discountPriceInr) / priceInr) * 100).toInt()
        } else 0

    val imageList: List<String>
        get() = imageRefsCsv.split("|").map { it.trim() }.filter { it.isNotEmpty() }

    val sizeList: List<String>
        get() = sizesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    val variationList: List<String>
        get() = variationsCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }

    val isAvailableToBuy: Boolean
        get() = availableQuantity > 0 && stockStatus.canPurchase()
}

@Entity(tableName = "gemstones")
data class GemstoneEntity(
    @PrimaryKey val id: String,
    val name: String,
    val commonName: String,
    val imageRef: String,
    val introduction: String,
    val detailedDescription: String,
    val traditionalBenefits: String,
    val chakraInfo: String,
    val spiritualSignificance: String,
    val traditionalUses: String,
    val howToWear: String,
    val howToUse: String,
    val cleaningAndCare: String,
    val relatedGemstonesCsv: String = "",
    val isFeatured: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
) {
    val relatedGemstoneList: List<String>
        get() = relatedGemstonesCsv.split(",").map { it.trim() }.filter { it.isNotEmpty() }
}

@Entity(tableName = "cart_items")
data class CartItemEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val productId: String,
    val selectedSize: String = "",
    val selectedVariation: String = "",
    val quantity: Int = 1,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "wishlist_items")
data class WishlistEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val productId: String,
    val addedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "customer_accounts")
data class CustomerAccountEntity(
    @PrimaryKey val id: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val passwordHash: String,
    val salt: String,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "addresses")
data class AddressEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val label: String,
    val recipientName: String,
    val phone: String,
    val line1: String,
    val line2: String = "",
    val city: String,
    val state: String,
    val pincode: String,
    val isDefault: Boolean = false
) {
    fun formatted(): String = buildString {
        append(recipientName).append(" (").append(phone).append(")\n")
        append(line1)
        if (line2.isNotBlank()) append(", ").append(line2)
        append("\n").append(city).append(", ").append(state).append(" - ").append(pincode)
    }
}

@Entity(tableName = "orders")
data class OrderEntity(
    @PrimaryKey val id: String,
    val orderNumber: String,
    val userId: String,
    val customerName: String,
    val customerPhone: String,
    val shippingAddress: String,
    val subtotalInr: Double,
    val discountInr: Double,
    val couponCode: String = "",
    val shippingChargeInr: Double,
    val totalPayableInr: Double,
    val orderStatus: OrderStatus,
    val paymentStatus: PaymentStatus,
    val upiApp: String,
    val upiTxnRef: String = "",
    val gatewayOrderId: String,
    val idempotencyKey: String,
    val courierName: String = "",
    val trackingNumber: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "order_items")
data class OrderItemEntity(
    @PrimaryKey val id: String,
    val orderId: String,
    val productId: String,
    val productName: String,
    val sku: String,
    val category: MainCategory,
    val gemstoneName: String = "",
    val selectedSize: String = "",
    val unitPriceInr: Double,
    val quantity: Int,
    val imageRef: String
)

@Entity(tableName = "payment_transactions")
data class PaymentTransactionEntity(
    @PrimaryKey val id: String,
    val orderId: String,
    val orderNumber: String,
    val userId: String,
    val amountInr: Double,
    val upiApp: String,
    val upiTxnRef: String,
    val gatewayOrderId: String,
    val receiptNumber: String,
    val status: PaymentStatus,
    val failureReason: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "testimonials")
data class TestimonialEntity(
    @PrimaryKey val id: String,
    val customerName: String,
    val isAnonymous: Boolean = false,
    val caption: String,
    val rating: Int = 5,
    val relatedProductId: String = "",
    val relatedProductName: String = "",
    val imageRef: String = "",
    val mediaType: String = "PHOTO",
    val isFeatured: Boolean = false,
    val isPublished: Boolean = false,
    val displayOrder: Int = 0,
    val permissionConfirmed: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "coupons")
data class CouponEntity(
    @PrimaryKey val code: String,
    val discountPercent: Int,
    val minOrderInr: Double = 0.0,
    val isActive: Boolean = true,
    val description: String = ""
)

@Entity(tableName = "store_settings")
data class StoreSettingsEntity(
    @PrimaryKey val id: Int = 1,
    val shippingFeeInr: Double = 99.0,
    val freeShippingThresholdInr: Double = 1999.0,
    val showOutOfStock: Boolean = true,
    val merchantUpiVpa: String = "shimbacrafts@okaxis",
    val merchantName: String = "Shimba Handicrafts & Jewellery",
    val whatsappSupportPhone: String = "+919876543210",
    val supportEmail: String = "support@shimbacrafts.com",
    val gatewayBaseUrl: String = "",
    val adminPinHash: String = "",
    val adminPinSalt: String = ""
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val targetRole: String,
    val userId: String = "",
    val title: String,
    val message: String,
    val type: String,
    val isRead: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
