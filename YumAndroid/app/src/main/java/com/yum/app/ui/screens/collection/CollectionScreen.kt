package com.yum.app.ui.screens.collection

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.item
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.yum.app.data.repository.CartRepository
import com.yum.app.ui.components.ProductCard
import com.yum.app.ui.theme.YumBackground
import com.yum.app.ui.theme.YumForeground
import com.yum.app.ui.theme.YumMutedForeground

@Composable
fun CollectionScreen(
    collectionId: String,
    title: String,
    description: String?,
    viewModel: CollectionViewModel,
    onProductClick: (String) -> Unit,
    onBack: () -> Unit,
) {
    LaunchedEffect(collectionId) { viewModel.load(collectionId) }
    val products by viewModel.products.collectAsState()

    Column(modifier = Modifier.fillMaxSize().background(YumBackground)) {
        Row(
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically,
            modifier = Modifier.padding(16.dp),
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.Outlined.ArrowBack, contentDescription = "Back")
            }
        }
        LazyColumn(modifier = Modifier.fillMaxWidth()) {
            item {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    Text(title, style = MaterialTheme.typography.headlineMedium, color = YumForeground)
                    if (!description.isNullOrBlank()) {
                        Spacer(Modifier.height(8.dp))
                        Text(description, style = MaterialTheme.typography.bodyMedium, color = YumMutedForeground)
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
            item {
                val rows = products.chunked(2)
                Column(modifier = Modifier.padding(horizontal = 16.dp)) {
                    rows.forEach { row ->
                        Row(modifier = Modifier.fillMaxWidth()) {
                            row.forEach { product ->
                                ProductCard(
                                    product = product,
                                    onClick = { onProductClick(product.slug) },
                                    onAddToCart = { CartRepository.add(product, product.variants.firstOrNull()) },
                                    modifier = Modifier.weight(1f).padding(4.dp),
                                )
                            }
                            if (row.size == 1) Spacer(Modifier.weight(1f))
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(32.dp)) }
        }
    }
}
