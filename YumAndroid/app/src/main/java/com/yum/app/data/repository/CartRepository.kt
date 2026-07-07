package com.yum.app.data.repository

import com.yum.app.data.models.CartItem
import com.yum.app.data.models.Product
import com.yum.app.data.models.ProductVariant
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Cart is intentionally client-side and in-memory (per spec §8: "no `carts` table exists").
 * Kept as an app-scoped singleton so it survives navigation; simple to later back with
 * DataStore for cross-launch persistence if desired.
 */
object CartRepository {
    private val _items = MutableStateFlow<List<CartItem>>(emptyList())
    val items: StateFlow<List<CartItem>> = _items.asStateFlow()

    val subtotal: Double get() = _items.value.sumOf { it.lineTotal }
    val itemCount: Int get() = _items.value.sumOf { it.quantity }

    fun add(product: Product, variant: ProductVariant?, quantity: Int = 1) {
        val current = _items.value.toMutableList()
        val idx = current.indexOfFirst { it.product.id == product.id && it.variant?.id == variant?.id }
        if (idx >= 0) {
            current[idx] = current[idx].copy(quantity = current[idx].quantity + quantity)
        } else {
            current.add(CartItem(product, variant, quantity))
        }
        _items.value = current
    }

    fun updateQuantity(product: Product, variant: ProductVariant?, quantity: Int) {
        if (quantity <= 0) {
            remove(product, variant)
            return
        }
        _items.value = _items.value.map {
            if (it.product.id == product.id && it.variant?.id == variant?.id) it.copy(quantity = quantity) else it
        }
    }

    fun remove(product: Product, variant: ProductVariant?) {
        _items.value = _items.value.filterNot { it.product.id == product.id && it.variant?.id == variant?.id }
    }

    fun clear() {
        _items.value = emptyList()
    }
}
