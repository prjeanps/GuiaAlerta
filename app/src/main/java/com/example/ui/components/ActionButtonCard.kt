package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ActionButtonCard(
    shortcutLabel: String,
    title: String,
    subtitle: String,
    badgeText: String,
    icon: ImageVector,
    gradientColors: List<Color>,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    isRecording: Boolean = false,
    audioAmplitude: Float = 0f,
    buttonSize: String = "grid", // "grid", "compact", "standard", "large"
    buttonModel: String = "gradient", // "gradient", "high_contrast", "soft_card", "bordered"
    buttonShape: String = "rounded" // "rounded", "pill", "square"
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (isRecording) 1.15f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    // Corner shape calculation
    val cornerRadius = when (buttonShape) {
        "pill" -> 32.dp
        "square" -> 10.dp
        else -> 20.dp
    }
    val cardShape = RoundedCornerShape(cornerRadius)

    val primaryAccent = gradientColors.firstOrNull() ?: Color(0xFF2563EB)
    val secondaryAccent = gradientColors.getOrNull(1) ?: primaryAccent

    // Border & Background style configurations
    val cardBorder = when (buttonModel) {
        "high_contrast" -> BorderStroke(3.dp, primaryAccent)
        "bordered" -> BorderStroke(2.5.dp, Brush.linearGradient(gradientColors))
        "soft_card" -> BorderStroke(1.5.dp, primaryAccent.copy(alpha = 0.3f))
        else -> null
    }

    val isGrid = buttonSize == "grid"

    if (isGrid) {
        // Grid 2x2 Layout
        val gridHeight = 155.dp
        val iconBoxSize = 44.dp
        val iconVectorSize = 26.dp
        val titleFontSize = 15.sp
        val subtitleFontSize = 10.sp

        Card(
            modifier = modifier
                .fillMaxWidth()
                .height(gridHeight)
                .clip(cardShape)
                .clickable(onClick = onClick)
                .testTag(testTag),
            shape = cardShape,
            border = cardBorder,
            elevation = CardDefaults.cardElevation(
                defaultElevation = if (isRecording) 10.dp else if (buttonModel == "soft_card") 3.dp else 5.dp
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        when (buttonModel) {
                            "gradient" -> Modifier.background(Brush.verticalGradient(gradientColors))
                            "high_contrast" -> Modifier.background(Color(0xFF0F172A))
                            "soft_card" -> Modifier.background(Color.White)
                            "bordered" -> Modifier.background(Color(0xFF1E293B))
                            else -> Modifier.background(Brush.verticalGradient(gradientColors))
                        }
                    )
                    .padding(13.dp)
            ) {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Top Row: Icon + Badge / Shortcut
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(iconBoxSize)
                                .clip(RoundedCornerShape(if (buttonShape == "pill") 22.dp else if (buttonShape == "square") 8.dp else 14.dp))
                                .background(
                                    when {
                                        isRecording -> Color.Red.copy(alpha = 0.9f)
                                        buttonModel == "soft_card" -> primaryAccent.copy(alpha = 0.15f)
                                        buttonModel == "high_contrast" -> primaryAccent
                                        buttonModel == "bordered" -> primaryAccent.copy(alpha = 0.35f)
                                        else -> Color.White.copy(alpha = 0.25f)
                                    }
                                )
                                .scale(if (isRecording) pulseScale else 1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = title,
                                tint = when {
                                    buttonModel == "soft_card" && !isRecording -> primaryAccent
                                    else -> Color.White
                                },
                                modifier = Modifier.size(iconVectorSize)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    when {
                                        isRecording -> Color(0xFFDC2626)
                                        buttonModel == "soft_card" -> primaryAccent.copy(alpha = 0.12f)
                                        buttonModel == "high_contrast" -> primaryAccent
                                        else -> Color.White.copy(alpha = 0.22f)
                                    }
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (isRecording) "GRAVANDO" else badgeText,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = when {
                                    buttonModel == "soft_card" && !isRecording -> primaryAccent
                                    else -> Color.White
                                },
                                maxLines = 1
                            )
                        }
                    }

                    // Bottom: Shortcut label + Title + Subtitle
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            if (isRecording) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .clip(CircleShape)
                                        .background(Color.Red)
                                )
                            }
                            Text(
                                text = shortcutLabel.uppercase(),
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = when {
                                    isRecording -> Color(0xFFFFCCCC)
                                    buttonModel == "soft_card" -> primaryAccent
                                    buttonModel == "high_contrast" -> primaryAccent
                                    else -> Color.White.copy(alpha = 0.85f)
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Text(
                            text = title,
                            fontSize = titleFontSize,
                            fontWeight = FontWeight.Black,
                            color = when {
                                buttonModel == "soft_card" -> Color(0xFF0F172A)
                                else -> Color.White
                            },
                            lineHeight = 18.sp,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        if (isRecording) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                val baseHeights = listOf(4, 8, 14, 8, 16, 10, 6)
                                baseHeights.forEach { baseH ->
                                    val dynamicHeight = (baseH * (0.5f + audioAmplitude * 1.5f)).coerceIn(3f, 18f).dp
                                    Box(
                                        modifier = Modifier
                                            .width(3.dp)
                                            .height(dynamicHeight)
                                            .clip(RoundedCornerShape(2.dp))
                                            .background(
                                                if (buttonModel == "soft_card") primaryAccent else Color.White.copy(alpha = 0.9f)
                                            )
                                    )
                                }
                            }
                        } else {
                            Text(
                                text = subtitle,
                                fontSize = subtitleFontSize,
                                fontWeight = FontWeight.Medium,
                                color = when {
                                    buttonModel == "soft_card" -> Color(0xFF475569)
                                    buttonModel == "high_contrast" -> Color(0xFFE2E8F0)
                                    else -> Color.White.copy(alpha = 0.85f)
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    } else {
        // List Layout (compact, standard, or large)
        val minHeight = when (buttonSize) {
            "compact" -> 78.dp
            "large" -> 132.dp
            else -> 92.dp
        }
        val iconBoxSize = when (buttonSize) {
            "compact" -> 40.dp
            "large" -> 60.dp
            else -> 48.dp
        }
        val iconVecSize = when (buttonSize) {
            "compact" -> 22.dp
            "large" -> 34.dp
            else -> 28.dp
        }
        val titleSize = when (buttonSize) {
            "compact" -> 14.5.sp
            "large" -> 21.sp
            else -> 17.sp
        }
        val subtitleSize = when (buttonSize) {
            "compact" -> 10.5.sp
            "large" -> 13.5.sp
            else -> 11.5.sp
        }
        val padding = when (buttonSize) {
            "compact" -> 10.dp
            "large" -> 18.dp
            else -> 14.dp
        }

        Card(
            modifier = modifier
                .fillMaxWidth()
                .heightIn(min = minHeight)
                .clip(cardShape)
                .clickable(onClick = onClick)
                .testTag(testTag),
            shape = cardShape,
            border = cardBorder,
            elevation = CardDefaults.cardElevation(
                defaultElevation = if (isRecording) 10.dp else if (buttonModel == "soft_card") 3.dp else 5.dp
            )
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .then(
                        when (buttonModel) {
                            "gradient" -> Modifier.background(Brush.horizontalGradient(gradientColors))
                            "high_contrast" -> Modifier.background(Color(0xFF0F172A))
                            "soft_card" -> Modifier.background(Color.White)
                            "bordered" -> Modifier.background(Color(0xFF1E293B))
                            else -> Modifier.background(Brush.horizontalGradient(gradientColors))
                        }
                    )
                    .padding(padding)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(if (buttonSize == "compact") 10.dp else 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(iconBoxSize)
                                .clip(RoundedCornerShape(if (buttonShape == "pill") 22.dp else if (buttonShape == "square") 8.dp else 16.dp))
                                .background(
                                    when {
                                        isRecording -> Color.Red.copy(alpha = 0.85f)
                                        buttonModel == "soft_card" -> primaryAccent.copy(alpha = 0.15f)
                                        buttonModel == "high_contrast" -> primaryAccent
                                        buttonModel == "bordered" -> primaryAccent.copy(alpha = 0.35f)
                                        else -> Color.White.copy(alpha = 0.22f)
                                    }
                                )
                                .scale(if (isRecording) pulseScale else 1f),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = title,
                                tint = when {
                                    buttonModel == "soft_card" && !isRecording -> primaryAccent
                                    else -> Color.White
                                },
                                modifier = Modifier.size(iconVecSize)
                            )
                        }

                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (isRecording) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .clip(CircleShape)
                                            .background(Color.Red)
                                    )
                                }
                                Text(
                                    text = shortcutLabel.uppercase(),
                                    fontSize = if (buttonSize == "large") 11.sp else 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = when {
                                        isRecording -> Color(0xFFFFCCCC)
                                        buttonModel == "soft_card" -> primaryAccent
                                        buttonModel == "high_contrast" -> primaryAccent
                                        else -> Color.White.copy(alpha = 0.85f)
                                    },
                                    letterSpacing = 0.8.sp
                                )
                            }

                            Text(
                                text = title,
                                fontSize = titleSize,
                                fontWeight = FontWeight.Black,
                                color = when {
                                    buttonModel == "soft_card" -> Color(0xFF0F172A)
                                    else -> Color.White
                                }
                            )

                            Text(
                                text = subtitle,
                                fontSize = subtitleSize,
                                fontWeight = FontWeight.Medium,
                                color = when {
                                    buttonModel == "soft_card" -> Color(0xFF475569)
                                    buttonModel == "high_contrast" -> Color(0xFFE2E8F0)
                                    else -> Color.White.copy(alpha = 0.9f)
                                },
                                maxLines = if (buttonSize == "large") 2 else 1,
                                overflow = TextOverflow.Ellipsis
                            )

                            if (isRecording) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                                    modifier = Modifier.padding(top = 2.dp)
                                ) {
                                    val baseHeights = listOf(6, 12, 18, 10, 22, 14, 8, 16, 20, 10, 6)
                                    baseHeights.forEach { baseH ->
                                        val dynamicHeight = (baseH * (0.4f + audioAmplitude * 1.6f)).coerceIn(4f, 26f).dp
                                        Box(
                                            modifier = Modifier
                                                .width(4.dp)
                                                .height(dynamicHeight)
                                                .clip(RoundedCornerShape(2.dp))
                                                .background(
                                                    if (buttonModel == "soft_card") primaryAccent else Color.White.copy(alpha = 0.85f)
                                                )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .padding(start = 8.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                when {
                                    isRecording -> Color(0xFFDC2626)
                                    buttonModel == "soft_card" -> primaryAccent.copy(alpha = 0.12f)
                                    buttonModel == "high_contrast" -> primaryAccent
                                    else -> Color.White.copy(alpha = 0.2f)
                                }
                            )
                            .padding(
                                horizontal = if (buttonSize == "compact") 8.dp else 10.dp,
                                vertical = if (buttonSize == "compact") 4.dp else 6.dp
                            )
                    ) {
                        Text(
                            text = badgeText,
                            fontSize = if (buttonSize == "large") 12.sp else 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = when {
                                buttonModel == "soft_card" && !isRecording -> primaryAccent
                                else -> Color.White
                            }
                        )
                    }
                }
            }
        }
    }
}

