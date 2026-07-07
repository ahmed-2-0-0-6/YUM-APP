package com.yum.app.data.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Collection(
    val id: String,
    @SerialName("brand_id") val brandId: String? = null,
    val slug: String,
    val title: String,
    val description: String? = null,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("sort_order") val sortOrder: Int = 0,
)

@Serializable
data class ProductVariant(
    val id: String,
    @SerialName("product_id") val productId: String,
    val name: String,
    val size: String? = null,
    val color: String? = null,
    val price: Double? = null,
    val stock: Int = 0,
    @SerialName("sort_order") val sortOrder: Int = 0,
)

@Serializable
data class ProductVideo(
    val id: String,
    @SerialName("product_id") val productId: String,
    @SerialName("video_url") val videoUrl: String,
    @SerialName("video_url_mobile") val videoUrlMobile: String? = null,
    @SerialName("thumbnail_url") val thumbnailUrl: String? = null,
)

@Serializable
data class Product(
    val id: String,
    @SerialName("collection_id") val collectionId: String? = null,
    val slug: String,
    val title: String,
    val description: String? = null,
    val fabric: String? = null,
    val images: List<String> = emptyList(),
    val price: Double,
    @SerialName("compare_at_price") val compareAtPrice: Double? = null,
    val currency: String = "QAR",
    @SerialName("is_published") val isPublished: Boolean = true,
    @SerialName("product_variants") val variants: List<ProductVariant> = emptyList(),
    @SerialName("product_videos") val videos: List<ProductVideo> = emptyList(),
) {
    /** Presentational "-35 QAR" strike-through, same illusion as the web app (§8 of spec). */
    val displayCompareAt: Double
        get() = compareAtPrice ?: (price + 35)
}

@Serializable
data class OrderItem(
    @SerialName("product_id") val productId: String,
    @SerialName("variant_id") val variantId: String? = null,
    val title: String,
    val variant: String? = null,
    val image: String? = null,
    val price: Double,
    val quantity: Int,
)

@Serializable
data class Order(
    val id: String? = null,
    @SerialName("user_id") val userId: String? = null,
    @SerialName("customer_name") val customerName: String,
    val email: String? = null,
    val phone: String,
    val whatsapp: String? = null,
    val address: String,
    val city: String,
    val notes: String? = null,
    val items: List<OrderItem>,
    val subtotal: Double,
    val currency: String = "QAR",
    @SerialName("payment_method") val paymentMethod: String = "cod",
    val status: String = "pending",
    @SerialName("created_at") val createdAt: String? = null,
)

@Serializable
data class Profile(
    val id: String,
    @SerialName("full_name") val fullName: String? = null,
    val phone: String? = null,
    val whatsapp: String? = null,
    val address: String? = null,
    val city: String? = null,
)

/** Local-only cart line item (cart is client-side, per spec §8 — no `carts` table exists). */
data class CartItem(
    val product: Product,
    val variant: ProductVariant?,
    var quantity: Int,
) {
    val unitPrice: Double get() = variant?.price ?: product.price
    val lineTotal: Double get() = unitPrice * quantity
}
