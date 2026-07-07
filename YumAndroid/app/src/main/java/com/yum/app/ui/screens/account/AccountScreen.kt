package com.yum.app.ui.screens.account

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import com.yum.app.data.models.Order
import com.yum.app.data.repository.AuthRepository
import com.yum.app.data.repository.OrderRepository
import com.yum.app.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun AccountScreen(onSignOut: () -> Unit) {
    val authRepository = remember { AuthRepository() }
    val orderRepository = remember { OrderRepository() }
    val scope = rememberCoroutineScope()

    var orders by remember { mutableStateOf<List<Order>>(emptyList()) }

    LaunchedEffect(Unit) {
        orders = orderRepository.myOrders()
    }

    Column(modifier = Modifier.fillMaxSize().background(YumBackground).padding(16.dp)) {
        Text("Account", style = MaterialTheme.typography.headlineMedium, color = YumForeground)
        Spacer(Modifier.height(4.dp))
        Text(authRepository.currentUserEmail ?: "Guest", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(20.dp))

        Text("My Orders", style = SectionLabelStyle, color = YumMutedForeground)
        Spacer(Modifier.height(8.dp))

        if (orders.isEmpty()) {
            Text("No orders yet.", style = MaterialTheme.typography.bodyMedium)
        } else {
            LazyColumn(modifier = Modifier.weight(1f)) {
                items(orders) { order -> OrderRow(order) }
            }
        }

        Spacer(Modifier.height(16.dp))
        OutlinedButton(
            onClick = {
                scope.launch {
                    authRepository.signOut()
                    onSignOut()
                }
            },
            shape = RoundedCornerShape(4.dp),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text("Sign out", color = YumForeground)
        }
    }
}

@Composable
private fun OrderRow(order: Order) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column {
            Text("Order #${order.id?.take(8) ?: "-"}", style = MaterialTheme.typography.bodyMedium, color = YumForeground)
            Text("${order.subtotal.toInt()} QAR", style = MaterialTheme.typography.bodyMedium)
        }
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .background(YumAccent.copy(alpha = 0.12f))
                .padding(horizontal = 10.dp, vertical = 4.dp),
        ) {
            Text(order.status.uppercase(), color = YumAccent, style = SectionLabelStyle)
        }
    }
}
