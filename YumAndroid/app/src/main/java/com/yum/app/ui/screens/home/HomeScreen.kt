package com.yum.app.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.item
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.yum.app.data.models.Collection
import com.yum.app.data.repository.CartRepository
import com.yum.app.ui.components.ProductCard
import com.yum.app.ui.components.YumHeader
import com.yum.app.ui.theme.*

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onCollectionClick: (Collection) -> Unit,
    onProductClick: (String) -> Unit,
    onCartClick: () -> Unit,
    onSearchClick: () -> Unit,
    onMenuClick: () -> Unit,
) {
    val collections by viewModel.collections.collectAsState()
    val products by viewModel.products.collectAsState()
    val cartItems by CartRepository.items.collectAsState()

    Column(modifier = Modifier.fillMaxSize().background(YumBackground)) {
        YumHeader(
            cartCount = cartItems.sumOf { it.quantity },
            onMenuClick = onMenuClick,
            onSearchClick = onSearchClick,
            onCartClick = onCartClick,
        )

        LazyColumn(modifier = Modifier.fillMaxSize()) {
            item { Hero() }
            item { UspStrip() }
            item {
                Text(
                    text = "Shop by Category",
                    style = MaterialTheme.typography.headlineMedium,
                    color = YumForeground,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 24.dp),
                )
            }
            item {
                CategoryGrid(collections = collections, onClick = onCollectionClick)
            }
            item {
                Text(
                    text = "All Products",
                    style = MaterialTheme.typography.headlineMedium,
                    color = YumForeground,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 24.dp),
                )
            }
            item {
                // Nested grid inside LazyColumn — height derived from item count, 2 cols on mobile.
                ProductGridStatic(
                    products = products,
                    onProductClick = onProductClick,
                )
            }
            item { Spacer(Modifier.height(32.dp)) }
        }
    }
}

@Composable
private fun Hero() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(YumSecondary)
            .padding(24.dp),
    ) {
        Text(
            text = "FESTIVE EDIT",
            style = EyebrowStyle,
            color = YumAccent,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Timeless silhouettes,\ncrafted with care.",
            style = MaterialTheme.typography.displayLarge,
            color = YumForeground,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = "Considered Eastern-wear, made to last beyond a season.",
            style = MaterialTheme.typography.bodyMedium,
        )
        Spacer(Modifier.height(20.dp))
        Row {
            Button(
                onClick = { },
                shape = RoundedCornerShape(4.dp),
                colors = ButtonDefaults.buttonColors(containerColor = YumForeground, contentColor = YumBackground),
            ) {
                Text("Shop Kaftans", style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.width(12.dp))
            OutlinedButton(
                onClick = { },
                shape = RoundedCornerShape(4.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, YumForeground),
            ) {
                Text("Explore", color = YumForeground, style = MaterialTheme.typography.labelLarge)
            }
        }
        Spacer(Modifier.height(20.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(4f / 5f)
                .clip(RoundedCornerShape(4.dp))
                .background(YumBorder.copy(alpha = 0.3f)),
        )
    }
}

@Composable
private fun UspStrip() {
    val items = listOf("Curated Edit", "WhatsApp Support", "Bank Transfer", "Qatar & Beyond")
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .border(
                androidx.compose.foundation.BorderStroke(1.dp, YumBorder),
            )
            .padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
    ) {
        items.forEach {
            Text(
                text = it.uppercase(),
                style = SectionLabelStyle,
                color = YumMutedForeground,
                modifier = Modifier.weight(1f),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                fontSize = 10.sp,
            )
        }
    }
}

@Composable
private fun CategoryGrid(collections: List<Collection>, onClick: (Collection) -> Unit) {
    // 2 cols mobile per §5.5. Height grows with rows; simple flow layout for a LazyColumn item.
    val rows = collections.chunked(2)
    Column(modifier = Modifier.padding(horizontal = 16.dp)) {
        rows.forEach { row ->
            Row(modifier = Modifier.fillMaxWidth()) {
                row.forEach { collection ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(4.dp)
                            .aspectRatio(3f / 4f)
                            .clip(RoundedCornerShape(4.dp))
                            .background(YumSecondary),
                        contentAlignment = Alignment.BottomStart,
                    ) {
                        AsyncImage(
                            model = collection.imageUrl,
                            contentDescription = collection.title,
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().clickable(onClick = { onClick(collection) }),
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(YumForeground.copy(alpha = 0.55f))
                                .padding(10.dp),
                        ) {
                            Text(
                                text = collection.title,
                                style = MaterialTheme.typography.titleLarge,
                                color = YumBackground,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                    }
                }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
    }
}

@Composable
private fun ProductGridStatic(
    products: List<com.yum.app.data.models.Product>,
    onProductClick: (String) -> Unit,
) {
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
