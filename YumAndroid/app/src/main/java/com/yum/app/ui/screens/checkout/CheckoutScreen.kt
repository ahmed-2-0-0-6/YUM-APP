package com.yum.app.ui.screens.checkout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yum.app.ui.screens.checkout.CheckoutState
import com.yum.app.ui.theme.YumAccent
import com.yum.app.ui.theme.YumBackground
import com.yum.app.ui.theme.YumForeground

@Composable
fun CheckoutScreen(
    viewModel: CheckoutViewModel,
    onOrderPlaced: (String?) -> Unit,
) {
    var name by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var whatsapp by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var city by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    val state by viewModel.state.collectAsState()

    LaunchedEffect(state) {
        if (state is CheckoutState.Success) onOrderPlaced((state as CheckoutState.Success).orderId)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(YumBackground)
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
    ) {
        Text("Checkout", style = MaterialTheme.typography.headlineMedium, color = YumForeground)
        Spacer(Modifier.height(16.dp))

        FieldLabel("Full name")
        OutlinedTextField(value = name, onValueChange = { name = it }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))

        FieldLabel("Phone")
        OutlinedTextField(value = phone, onValueChange = { phone = it }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))

        FieldLabel("WhatsApp (optional)")
        OutlinedTextField(value = whatsapp, onValueChange = { whatsapp = it }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))

        FieldLabel("Address")
        OutlinedTextField(value = address, onValueChange = { address = it }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))

        FieldLabel("City")
        OutlinedTextField(value = city, onValueChange = { city = it }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(12.dp))

        FieldLabel("Notes (optional)")
        OutlinedTextField(value = notes, onValueChange = { notes = it }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.height(8.dp))

        Text(
            "Payment: Cash on Delivery. We'll message you on WhatsApp to confirm.",
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(Modifier.height(20.dp))

        if (state is CheckoutState.Error) {
            Text((state as CheckoutState.Error).message, color = YumAccent)
            Spacer(Modifier.height(8.dp))
        }

        Button(
            onClick = { viewModel.placeOrder(name, phone, whatsapp, address, city, notes) },
            enabled = state !is CheckoutState.Loading && name.isNotBlank() && phone.isNotBlank() && address.isNotBlank() && city.isNotBlank(),
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(4.dp),
            colors = ButtonDefaults.buttonColors(containerColor = YumForeground, contentColor = YumBackground),
        ) {
            if (state is CheckoutState.Loading) {
                CircularProgressIndicator(modifier = Modifier.size(20.dp), color = YumBackground)
            } else {
                Text("Place order", style = MaterialTheme.typography.labelLarge)
            }
        }
        Spacer(Modifier.height(32.dp))
    }
}

@Composable
private fun FieldLabel(text: String) {
    Text(text.uppercase(), style = com.yum.app.ui.theme.SectionLabelStyle, color = com.yum.app.ui.theme.YumMutedForeground)
    Spacer(Modifier.height(4.dp))
}
