package com.example.data.model

enum class MainCategory(
    val displayName: String,
    val shortName: String,
    val subtitle: String,
    val subCategories: List<String>
) {
    GEMSTONE_JEWELLERY(
        displayName = "Gemstone Jewellery",
        shortName = "Gemstones",
        subtitle = "Natural crystal bracelets & sacred stones",
        subCategories = listOf(
            "Pyrite",
            "Tiger Eye",
            "Amethyst",
            "Black Lava Stone",
            "Lapis Lazuli",
            "Green Aventurine",
            "Rose Quartz",
            "Natural Crystal Bracelets",
            "Other Gemstone Jewellery"
        )
    ),
    HANDMADE_JEWELLERY(
        displayName = "Handmade Jewellery",
        shortName = "Handmade",
        subtitle = "Artisan necklaces, earrings & heirlooms",
        subCategories = listOf(
            "Handmade Bracelets",
            "Handmade Necklaces",
            "Earrings",
            "Traditional Jewellery",
            "Handcrafted Accessories"
        )
    ),
    SPIRITUAL_STATUES(
        displayName = "Spiritual Statues",
        shortName = "Statues",
        subtitle = "Sacred Buddha & Ganesha artistry",
        subCategories = listOf(
            "Reclining Buddha Statues",
            "Meditating Buddha Statues",
            "Lord Ganesha Statues",
            "Other Spiritual Statues"
        )
    ),
    HANDMADE_SCULPTURES(
        displayName = "Handmade Sculptures",
        shortName = "Sculptures",
        subtitle = "Carved decorative & artistic figures",
        subCategories = listOf(
            "Traditional Carved Sculptures",
            "Handmade Decorative Sculptures",
            "Artistic Figures",
            "Other Handcrafted Sculptures"
        )
    )
}

enum class StockStatus(val label: String) {
    IN_STOCK("In Stock"),
    LOW_STOCK("Low Stock"),
    OUT_OF_STOCK("Out of Stock"),
    COMING_SOON("Coming Soon"),
    DISCONTINUED("Discontinued");

    fun canPurchase(): Boolean = this == IN_STOCK || this == LOW_STOCK
}

enum class OrderStatus(val label: String, val stepIndex: Int) {
    ORDER_PLACED("Order Placed", 0),
    PAYMENT_CONFIRMED("Payment Confirmed", 1),
    PROCESSING("Processing", 2),
    SHIPPED("Shipped", 3),
    OUT_FOR_DELIVERY("Out for Delivery", 4),
    DELIVERED("Delivered", 5),
    CANCELLED("Cancelled", -1),
    REFUND_PROCESSED("Refund Processed", -2)
}

enum class PaymentStatus(val label: String) {
    PENDING("Pending Verification"),
    VERIFIED("Verified Paid"),
    FAILED("Payment Failed"),
    REFUNDED("Refunded")
}

enum class UpiAppOption(
    val displayName: String,
    val packageName: String?,
    val tagline: String
) {
    GOOGLE_PAY("Google Pay", "com.google.android.apps.nbu.paisa.user", "Instant UPI via GPay"),
    PHONEPE("PhonePe", "com.phonepe.app", "Fast UPI via PhonePe"),
    PAYTM("Paytm UPI", "net.one97.paytm", "Pay via Paytm UPI"),
    BHIM("BHIM UPI", "in.org.npci.upiapp", "Official NPCI BHIM app"),
    OTHER_UPI("Other UPI App", null, "Any installed UPI app")
}

enum class ProductSortOption(val label: String) {
    FEATURED("Featured"),
    PRICE_LOW_HIGH("Price: Low to High"),
    PRICE_HIGH_LOW("Price: High to Low"),
    DISCOUNT("Highest Discount"),
    TOP_RATED("Top Rated")
}

enum class NotificationType(val label: String) {
    ORDER_CONFIRMED("Order Confirmed"),
    UPI_PAYMENT("UPI Payment Confirmed"),
    SHIPPING_UPDATE("Shipping Update"),
    DELIVERED("Delivered"),
    NEW_PRODUCT("New Arrival"),
    SPECIAL_OFFER("Special Offer"),
    ADMIN_LOW_STOCK("Inventory Alert")
}
