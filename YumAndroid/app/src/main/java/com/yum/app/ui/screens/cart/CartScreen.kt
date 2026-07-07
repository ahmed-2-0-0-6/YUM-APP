package com.yum.app.ui.screens.cart

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Remove
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.yum.app.data.models.CartItem
import com.yum.app.data.repository.CartRepository
import com.yum.app.ui.theme.*

@Composable
fun CartScreen(onBack: () -> Unit, onCheckout: () -> Unit) {
    val items by CartRepository.items.collectAsState()

    Column(modifier = Modifier.fillMaxSize().background(YumBackground)) {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(16.dp)) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Back") }
            Text("Your Cart", style = MaterialTheme.typography.headlineMedium, color = YumForeground)
        }

        if (items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Your cart is empty.", style = MaterialTheme.typography.bodyMedium)
            }
            return@Column
        }

        LazyColumn(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
            items(items) { item -> CartLineItem(item) }
        }

        val subtotal = CartRepository.subtotal
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(YumBackground)
                .padding(16.dp),
        ) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Subtotal", style = MaterialTheme.typography.bodyMedium)
                Text("${subtotal.toInt()} QAR", style = MaterialTheme.typography.titleMedium, color = YumAccent)
            }
            Spacer(Modifier.height(12.dp))
            Button(
                onClick = onCheckout,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = RoundedCornerShape(4.dp),
                colors = ButtonDefaults.buttonColors(containerColor = YumForeground, contentColor = YumBackground),
            ) {
                Text("Checkout", style = MaterialTheme.typography.labelLarge)
            }
        }
    }
}

@Composable
private fun CartLineItem(item: CartItem) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AsyncImage(
            model = item.product.images.firstOrNull(),
            contentDescription = item.product.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(YumSecondary),
        )
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(item.product.title, style = MaterialTheme.typography.bodyMedium, color = YumForeground, maxLines = 2)
            item.variant?.let {
                Text(it.size ?: it.color ?: it.name, style = MaterialTheme.typography.bodyMedium)
            }
            Spacer(Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = { CartRepository.updateQuantity(item.product, item.variant, item.quantity - 1) },
                    modifier = Modifier.size(28.dp),
                ) { Icon(Icons.Outlined.Remove, contentDescription = "Decrease", modifier = Modifier.size(16.dp)) }
                Text("${item.quantity}", modifier = Modifier.padding(horizontal = 8.dp))
                IconButton(
                    onClick = { CartRepository.updateQuantity(item.product, item.variant, item.quantity + 1) },
                    modifier = Modifier.size(28.dp),
                ) { Icon(Icons.Outlined.Add, contentDescription = "Increase", modifier = Modifier.size(16.dp)) }
            }
        }
        Text("${item.lineTotal.toInt()} QAR", style = MaterialTheme.typography.titleMedium, color = YumAccent)
    }
}
