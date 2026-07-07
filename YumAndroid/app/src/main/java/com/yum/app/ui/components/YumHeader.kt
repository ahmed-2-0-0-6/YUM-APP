package com.yum.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Menu
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.yum.app.ui.theme.YumAccent
import com.yum.app.ui.theme.YumAccentForeground
import com.yum.app.ui.theme.YumBackground
import com.yum.app.ui.theme.YumBorder

@Composable
fun YumHeader(
    cartCount: Int,
    onMenuClick: () -> Unit,
    onSearchClick: () -> Unit,
    onCartClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(YumBackground)
            .border(BorderStroke(1.dp, YumBorder))
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconButton(onClick = onMenuClick) {
            Icon(Icons.Outlined.Menu, contentDescription = "Menu")
        }

        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            // Round logo, 44dp, 1dp border ring — §5.2. Swap R.drawable.logo for the real asset.
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .border(BorderStroke(1.dp, YumBorder), CircleShape)
                    .background(YumBorder.copy(alpha = 0.3f)),
            )
        }

        IconButton(onClick = onSearchClick) {
            Icon(Icons.Outlined.Search, contentDescription = "Search")
        }

        Box {
            IconButton(onClick = onCartClick) {
                Icon(Icons.Outlined.ShoppingBag, contentDescription = "Cart")
            }
            if (cartCount > 0) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(top = 4.dp, end = 4.dp)
                        .size(16.dp)
                        .clip(CircleShape)
                        .background(YumAccent),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = cartCount.coerceAtMost(9).toString(),
                        color = YumAccentForeground,
                        fontSize = 9.sp,
                    )
                }
            }
        }
    }
}
