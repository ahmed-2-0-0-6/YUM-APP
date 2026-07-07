package com.yum.app.ui.screens.search

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.yum.app.data.models.Product
import com.yum.app.data.repository.CartRepository
import com.yum.app.data.repository.CatalogRepository
import com.yum.app.ui.components.ProductCard
import com.yum.app.ui.theme.YumBackground
import com.yum.app.ui.theme.YumForeground
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SearchScreen(onBack: () -> Unit, onProductClick: (String) -> Unit) {
    val scope = rememberCoroutineScope()
    val repository = remember { CatalogRepository(scope) }
    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<Product>>(emptyList()) }

    LaunchedEffect(query) {
        if (query.isBlank()) {
            results = emptyList()
            return@LaunchedEffect
        }
        delay(300) // debounce
        results = repository.search(query)
    }

    Column(modifier = Modifier.fillMaxSize().background(YumBackground)) {
        Row(verticalAlignment = androidx.compose.ui.Alignment.CenterVertically, modifier = Modifier.padding(8.dp)) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Back") }
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search products") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier.weight(1f).padding(end = 16.dp),
            )
        }

        val rows = results.chunked(2)
        androidx.compose.foundation.lazy.LazyColumn(modifier = Modifier.padding(horizontal = 12.dp)) {
            items(rows.size) { i ->
                val row = rows[i]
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
}
