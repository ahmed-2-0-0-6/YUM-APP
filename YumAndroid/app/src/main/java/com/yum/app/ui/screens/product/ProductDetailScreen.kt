package com.yum.app.ui.screens.product

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.yum.app.data.models.Product
import com.yum.app.data.models.ProductVariant
import com.yum.app.data.repository.CartRepository
import com.yum.app.ui.theme.*

@Composable
fun ProductDetailScreen(
    slug: String,
    viewModel: ProductDetailViewModel,
    onBack: () -> Unit,
    onGoToCart: () -> Unit,
) {
    LaunchedEffect(slug) { viewModel.load(slug) }
    val product by viewModel.product.collectAsState()

    Column(modifier = Modifier.fillMaxSize().background(YumBackground)) {
        Row(modifier = Modifier.padding(8.dp)) {
            IconButton(onClick = onBack) { Icon(Icons.Outlined.ArrowBack, contentDescription = "Back") }
        }

        product?.let { p ->
            var selectedVariant by remember(p.id) { mutableStateOf(p.variants.firstOrNull()) }

            Column(modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(3f / 4f)
                        .clip(RoundedCornerShape(4.dp))
                        .background(YumSecondary),
                ) {
                    AsyncImage(
                        model = p.images.firstOrNull(),
                        contentDescription = p.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
                if (p.images.size > 1) {
                    Spacer(Modifier.height(8.dp))
                    LazyRow {
                        items(p.images) { img ->
                            AsyncImage(
                                model = img,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(56.dp)
                                    .padding(2.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(YumSecondary),
                            )
                        }
                    }
                }

                Spacer(Modifier.height(20.dp))
                Text(p.title, style = MaterialTheme.typography.titleLarge, color = YumForeground)
                Spacer(Modifier.height(8.dp))
                p.description?.let {
                    Text(it, style = MaterialTheme.typography.bodyMedium, color = YumMutedForeground)
                    Spacer(Modifier.height(12.dp))
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        "${p.displayCompareAt.toInt()} QAR",
                        style = MaterialTheme.typography.bodyMedium,
                        textDecoration = TextDecoration.LineThrough,
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        "${(selectedVariant?.price ?: p.price).toInt()} QAR",
                        style = MaterialTheme.typography.titleMedium,
                        color = YumAccent,
                    )
                }

                if (p.variants.isNotEmpty()) {
                    Spacer(Modifier.height(16.dp))
                    Text("Variant", style = SectionLabelStyle, color = YumMutedForeground)
                    Spacer(Modifier.height(8.dp))
                    LazyRow {
                        items(p.variants) { variant ->
                            VariantChip(
                                variant = variant,
                                selected = variant.id == selectedVariant?.id,
                                onClick = { selectedVariant = variant },
                            )
                        }
                    }
                }

                p.fabric?.let {
                    Spacer(Modifier.height(12.dp))
                    Text("Fabric: $it", style = MaterialTheme.typography.bodyMedium)
                }

                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = {
                        CartRepository.add(p, selectedVariant)
                        onGoToCart()
                    },
                    modifier = Modifier.fillMaxWidth().height(52.dp),
                    shape = RoundedCornerShape(4.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = YumForeground, contentColor = YumBackground),
                ) {
                    Text("Add to Cart", style = MaterialTheme.typography.labelLarge)
                }

                Spacer(Modifier.height(12.dp))
                Text(
                    "Questions? Message us on WhatsApp",
                    style = MaterialTheme.typography.bodyMedium,
                    color = YumAccent,
                )
                Spacer(Modifier.height(32.dp))
            }
        } ?: Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = YumAccent)
        }
    }
}

@Composable
private fun VariantChip(variant: ProductVariant, selected: Boolean, onClick: () -> Unit) {
    val label = variant.size ?: variant.color ?: variant.name
    Box(
        modifier = Modifier
            .padding(end = 8.dp)
            .clip(RoundedCornerShape(4.dp))
            .background(if (selected) YumForeground else YumBackground)
            .border(androidx.compose.foundation.BorderStroke(1.dp, YumBorder), RoundedCornerShape(4.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 8.dp),
    ) {
        Text(
            text = label,
            color = if (selected) YumBackground else YumForeground,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

