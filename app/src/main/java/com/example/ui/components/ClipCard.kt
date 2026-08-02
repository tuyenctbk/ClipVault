package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Code
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.IntegrationInstructions
import androidx.compose.material.icons.filled.Launch
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.outlined.PushPin
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.ClipItem
import com.example.ui.theme.AmberPin
import com.example.ui.theme.CardBackground
import com.example.ui.theme.CardBorder
import com.example.ui.theme.CodeTypography
import com.example.ui.theme.CoralRed
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.NeonMint
import com.example.ui.theme.OledBlack
import com.example.ui.theme.TagCodeColor
import com.example.ui.theme.TagColorColor
import com.example.ui.theme.TagEmailColor
import com.example.ui.theme.TagJsonColor
import com.example.ui.theme.TagLinkColor
import com.example.ui.theme.TagPhoneColor
import com.example.ui.theme.TagTextColor
import com.example.ui.theme.TagImageColor
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.ClipCategory
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import com.example.util.ClipClassifier
import com.example.util.ClipboardHelper
import kotlinx.coroutines.delay

@Composable
fun ClipCard(
    clip: ClipItem,
    onCopy: () -> Unit,
    onTogglePin: () -> Unit,
    onDelete: () -> Unit,
    onSmartAction: () -> Unit,
    onCardClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var copiedRecently by remember { mutableStateOf(false) }

    LaunchedEffect(copiedRecently) {
        if (copiedRecently) {
            delay(1500)
            copiedRecently = false
        }
    }

    val categoryEnum = try {
        ClipCategory.valueOf(clip.category)
    } catch (e: Exception) {
        ClipCategory.TEXT
    }

    val categoryColor = getCategoryAccentColor(categoryEnum)
    val parsedColor = if (categoryEnum == ClipCategory.COLOR) ClipClassifier.parseColor(clip.content) else null

    val cardBorderColor by animateColorAsState(
        targetValue = if (clip.isPinned) ElectricCyan.copy(alpha = 0.3f) else CardBorder,
        label = "BorderColor"
    )

    Card(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp)
            .border(1.dp, cardBorderColor, RoundedCornerShape(24.dp))
            .clickable { onCardClick() }
            .testTag("clip_card_${clip.id}"),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = CardBackground)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            // Header Row: Category Tag, Source App, Pin Icon
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Tag Badge
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(categoryColor.copy(alpha = 0.15f))
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = categoryEnum.label.uppercase(),
                            color = categoryColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    }

                    if (clip.isSensitive) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(CoralRed.copy(alpha = 0.15f))
                                .padding(horizontal = 6.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text = "SENSITIVE",
                                color = CoralRed,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    if (clip.sourceApp.isNotBlank()) {
                        Text(
                            text = "via ${clip.sourceApp}",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    IconButton(
                        onClick = {
                            onCopy()
                            copiedRecently = true
                        },
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("copy_icon_button_${clip.id}")
                    ) {
                        Icon(
                            imageVector = if (copiedRecently) Icons.Default.Check else Icons.Default.ContentCopy,
                            contentDescription = "Copy to Clipboard",
                            tint = if (copiedRecently) NeonMint else TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    IconButton(
                        onClick = onTogglePin,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("pin_button_${clip.id}")
                    ) {
                        Icon(
                            imageVector = if (clip.isPinned) Icons.Filled.PushPin else Icons.Outlined.PushPin,
                            contentDescription = if (clip.isPinned) "Unpin" else "Pin",
                            tint = if (clip.isPinned) AmberPin else TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Label if exists
            if (clip.label.isNotBlank()) {
                Text(
                    text = clip.label,
                    color = TextPrimary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            // Content Area with Category Specific Styling
            when (categoryEnum) {
                ClipCategory.COLOR -> {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.padding(vertical = 4.dp)
                    ) {
                        if (parsedColor != null) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(parsedColor)
                                    .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape)
                            )
                        }
                        Text(
                            text = clip.content,
                            color = TextPrimary,
                            style = CodeTypography,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                ClipCategory.CODE, ClipCategory.JSON -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF080808))
                            .border(1.dp, CardBorder, RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = clip.content,
                            color = ElectricCyan,
                            style = CodeTypography,
                            maxLines = 4,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                ClipCategory.LINK -> {
                    Text(
                        text = clip.content,
                        color = TagLinkColor,
                        fontSize = 14.sp,
                        textDecoration = TextDecoration.Underline,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
                ClipCategory.IMAGE -> {
                    val bitmap = remember(clip.content) {
                        try {
                            android.graphics.BitmapFactory.decodeFile(clip.content)
                        } catch (e: Exception) {
                            null
                        }
                    }
                    if (bitmap != null) {
                        androidx.compose.foundation.Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "Shared Image",
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .border(1.dp, CardBorder, RoundedCornerShape(16.dp)),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Text(
                            text = "[Image File Missing or Unreadable]",
                            color = CoralRed,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                else -> {
                    Text(
                        text = clip.content,
                        color = TextPrimary,
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(vertical = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Footer Metadata & Action Buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Word / Char count info
                val wordCount = ClipClassifier.getWordCount(clip.content)
                val charCount = ClipClassifier.getCharCount(clip.content)
                Text(
                    text = "$charCount chars • $wordCount words",
                    color = TextSecondary,
                    fontSize = 11.sp
                )

                // Action Buttons Row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // Smart Action Button
                    val smartIcon = getSmartActionIcon(categoryEnum)
                    if (smartIcon != null) {
                        IconButton(
                            onClick = onSmartAction,
                            modifier = Modifier
                                .size(32.dp)
                                .testTag("smart_action_${clip.id}")
                        ) {
                            Icon(
                                imageVector = smartIcon,
                                contentDescription = "Action",
                                tint = categoryColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    // Share Button
                    IconButton(
                        onClick = {
                            if (categoryEnum == ClipCategory.IMAGE) {
                                ClipboardHelper.shareImage(context, clip.content)
                            } else {
                                ClipboardHelper.shareText(context, clip.content)
                            }
                        },
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("share_button_${clip.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    // Delete Button
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier
                            .size(32.dp)
                            .testTag("delete_button_${clip.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Delete",
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(4.dp))

                    // One-Tap Copy Primary Action
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (copiedRecently) NeonMint else ElectricCyan)
                            .clickable {
                                onCopy()
                                copiedRecently = true
                            }
                            .padding(horizontal = 10.dp, vertical = 6.dp)
                            .testTag("copy_button_${clip.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (copiedRecently) Icons.Default.Check else Icons.Default.ContentCopy,
                                contentDescription = "Copy",
                                tint = OledBlack,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = if (copiedRecently) "Copied" else "Copy",
                                color = OledBlack,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun getCategoryAccentColor(category: ClipCategory): Color {
    return when (category) {
        ClipCategory.LINK -> TagLinkColor
        ClipCategory.COLOR -> TagColorColor
        ClipCategory.CODE -> TagCodeColor
        ClipCategory.EMAIL -> TagEmailColor
        ClipCategory.PHONE -> TagPhoneColor
        ClipCategory.JSON -> TagJsonColor
        ClipCategory.IMAGE -> TagImageColor
        else -> TagTextColor
    }
}

private fun getSmartActionIcon(category: ClipCategory) = when (category) {
    ClipCategory.LINK -> Icons.Default.OpenInNew
    ClipCategory.EMAIL -> Icons.Default.Email
    ClipCategory.PHONE -> Icons.Default.Phone
    ClipCategory.COLOR -> Icons.Default.ColorLens
    ClipCategory.CODE, ClipCategory.JSON -> Icons.Default.Code
    ClipCategory.IMAGE -> Icons.Default.Launch
    else -> null
}
