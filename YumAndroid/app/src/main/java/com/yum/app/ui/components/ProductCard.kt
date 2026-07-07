package com.yum.app.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.yum.app.data.models.Product
import com.yum.app.ui.theme.*

/**
 * §5.1 ProductCard — portrait 3:4 image, no title, price block does the work:
 * strike-through original above, bold cherry-red sale price below, both centered.
 * "-35 QAR" badge top-left. Add-to-cart strip revealed on tap (mobile analogue of :hover).
 */
@Composable
fun ProductCard(
    product: Product,
    onClick: () -> Unit,
    onAddToCart: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(3f / 4f)
                .clip(RoundedCornerShape(4.dp))
                .background(YumSecondary),
        ) {
            AsyncImage(
                model = product.images.firstOrNull(),
                contentDescription = product.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )

            // "-35 QAR" badge, top-left, fixed bg-red-600 per design system
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(YumSaleBadgeRed)
                    .padding(horizontal = 8.dp, vertical = 2.dp),
            ) {
                Text(
                    text = "-35 QAR",
                    color = YumAccentForeground,
                    fontWeight = FontWeight.Bold,
                    fontSize = 10.sp,
                    style = SectionLabelStyle,
                )
            }

            // Add to cart strip — bottom, dark 95% translucent, uppercase wide tracking
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .background(YumForeground.copy(alpha = 0.95f))
                    .clickable { onAddToCart() }
                    .padding(vertical = 10.dp),
            ) {
                Icon(
                    imageVector = Icons.Outlined.ShoppingBag,
                    contentDescription = null,
                    tint = YumBackground,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.width(6.dp))
                Text(text = "ADD TO CART", style = AddToCartStripStyle, color = YumBackground)
            }
        }

        Spacer(Modifier.height(8.dp))

        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "${product.displayCompareAt.toInt()} QAR",
                style = MaterialTheme.typography.bodyMedium,
                textDecoration = TextDecoration.LineThrough,
                color = YumMutedForeground,
                fontSize = 12.sp,
            )
            Text(
                text = "${product.price.toInt()} QAR",
                style = MaterialTheme.typography.titleMedium,
                color = YumAccent,
            )
        }
    }
}
