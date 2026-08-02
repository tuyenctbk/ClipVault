package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.IntegrationInstructions
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.ShortText
import androidx.compose.material.icons.filled.ViewList
import androidx.compose.material.icons.filled.Image
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CardBackground
import com.example.ui.theme.CardBorder
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.OledBlack
import com.example.ui.theme.ButtonContentColor
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun CategoryChipGroup(
    selectedCategory: com.example.util.ClipCategory,
    onCategorySelected: (com.example.util.ClipCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    val categories = com.example.util.ClipCategory.values()

    LazyRow(
        modifier = modifier.testTag("category_chip_row"),
        contentPadding = PaddingValues(horizontal = 16.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(categories) { category ->
            val isSelected = category == selectedCategory
            val icon = getCategoryIcon(category)

            val backgroundColor = if (isSelected) ElectricCyan else CardBackground
            val contentColor = if (isSelected) ButtonContentColor else TextSecondary
            val borderColor = if (isSelected) ElectricCyan else CardBorder

            Box(
                modifier = Modifier
                    .clip(androidx.compose.foundation.shape.CircleShape)
                    .background(backgroundColor)
                    .border(1.dp, borderColor, androidx.compose.foundation.shape.CircleShape)
                    .clickable { onCategorySelected(category) }
                    .padding(horizontal = 18.dp, vertical = 8.dp)
                    .testTag("chip_${category.name.lowercase()}"),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (icon != null) {
                        Icon(
                            imageVector = icon,
                            contentDescription = category.label,
                            tint = contentColor,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = category.label,
                        color = contentColor,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                    )
                }
            }
        }
    }
}

fun getCategoryIcon(category: com.example.util.ClipCategory): ImageVector? {
    return when (category) {
        com.example.util.ClipCategory.ALL -> Icons.Default.ViewList
        com.example.util.ClipCategory.PINNED -> Icons.Default.PushPin
        com.example.util.ClipCategory.LINK -> Icons.Default.Link
        com.example.util.ClipCategory.COLOR -> Icons.Default.ColorLens
        com.example.util.ClipCategory.CODE -> Icons.Default.Code
        com.example.util.ClipCategory.EMAIL -> Icons.Default.Email
        com.example.util.ClipCategory.PHONE -> Icons.Default.Phone
        com.example.util.ClipCategory.JSON -> Icons.Default.IntegrationInstructions
        com.example.util.ClipCategory.TEXT -> Icons.Default.ShortText
        com.example.util.ClipCategory.IMAGE -> Icons.Default.Image
    }
}
