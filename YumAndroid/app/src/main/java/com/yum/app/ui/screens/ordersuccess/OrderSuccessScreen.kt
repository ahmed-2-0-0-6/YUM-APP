package com.yum.app.ui.screens.ordersuccess

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yum.app.ui.theme.YumAccent
import com.yum.app.ui.theme.YumBackground
import com.yum.app.ui.theme.YumForeground
import com.yum.app.ui.theme.YumMutedForeground

@Composable
fun OrderSuccessScreen(orderId: String?, onContinueShopping: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().background(YumBackground).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text("Thank you.", style = MaterialTheme.typography.displayLarge, color = YumForeground)
        Spacer(Modifier.height(12.dp))
        Text(
            "Your order has been placed. We'll message you on WhatsApp to confirm details.",
            style = MaterialTheme.typography.bodyMedium,
            color = YumMutedForeground,
        )
        orderId?.let {
            Spacer(Modifier.height(8.dp))
            Text("Order #${it.take(8)}", color = YumAccent)
        }
        Spacer(Modifier.height(24.dp))
        TextButton(onClick = onContinueShopping) {
            Text("Continue shopping", color = YumForeground)
        }
    }
}
