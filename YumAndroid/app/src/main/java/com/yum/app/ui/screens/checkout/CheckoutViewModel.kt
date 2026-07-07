package com.yum.app.ui.screens.checkout

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.yum.app.data.models.Order
import com.yum.app.data.models.OrderItem
import com.yum.app.data.repository.AuthRepository
import com.yum.app.data.repository.CartRepository
import com.yum.app.data.repository.OrderRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class CheckoutState {
    object Idle : CheckoutState()
    object Loading : CheckoutState()
    data class Success(val orderId: String?) : CheckoutState()
    data class Error(val message: String) : CheckoutState()
}

class CheckoutViewModel : ViewModel() {
    private val orderRepository = OrderRepository()
    private val authRepository = AuthRepository()

    private val _state = MutableStateFlow<CheckoutState>(CheckoutState.Idle)
    val state: StateFlow<CheckoutState> = _state.asStateFlow()

    fun placeOrder(
        customerName: String,
        phone: String,
        whatsapp: String,
        address: String,
        city: String,
        notes: String,
    ) {
        viewModelScope.launch {
            _state.value = CheckoutState.Loading
            val items = CartRepository.items.value.map {
                OrderItem(
                    productId = it.product.id,
                    variantId = it.variant?.id,
                    title = it.product.title,
                    variant = it.variant?.let { v -> v.size ?: v.color ?: v.name },
                    image = it.product.images.firstOrNull(),
                    price = it.unitPrice,
                    quantity = it.quantity,
                )
            }
            val order = Order(
                userId = authRepository.currentUserId,
                customerName = customerName,
                phone = phone,
                whatsapp = whatsapp.ifBlank { null },
                address = address,
                city = city,
                notes = notes.ifBlank { null },
                items = items,
                subtotal = CartRepository.subtotal,
            )
            orderRepository.placeOrder(order)
                .onSuccess {
                    CartRepository.clear()
                    _state.value = CheckoutState.Success(it.id)
                }
                .onFailure { _state.value = CheckoutState.Error(it.message ?: "Something went wrong") }
        }
    }
}
