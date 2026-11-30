package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.PlayCircleOutline
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AddShoppingCart
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.Diamond
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.WorkspacePremium
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.Perfume
import com.example.model.PerfumeCategory
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CormorantFontFamily
import com.example.ui.theme.DamaskRose
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JadeEmerald
import com.example.ui.theme.MajorelleBlue
import com.example.ui.theme.RoyalAmethyst
import com.example.ui.theme.SaffronAmber

fun Modifier.lousinAmbientBackdrop(
    primaryGlow: Color = SaffronAmber,
    secondaryGlow: Color = MajorelleBlue,
    tertiaryGlow: Color = DamaskRose
): Modifier = this.drawBehind {
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(primaryGlow.copy(alpha = 0.14f), Color.Transparent),
            center = Offset(size.width * 0.85f, size.height * 0.08f),
            radius = size.maxDimension * 0.55f
        )
    )
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(secondaryGlow.copy(alpha = 0.11f), Color.Transparent),
            center = Offset(size.width * 0.12f, size.height * 0.24f),
            radius = size.maxDimension * 0.50f
        )
    )
    drawRect(
        brush = Brush.radialGradient(
            colors = listOf(tertiaryGlow.copy(alpha = 0.09f), Color.Transparent),
            center = Offset(size.width * 0.55f, size.height * 0.72f),
            radius = size.maxDimension * 0.55f
        )
    )
}

@Composable
fun LousinCategoryNavigationBar(
    selectedCategory: PerfumeCategory,
    countForCategory: (PerfumeCategory) -> Int,
    onSelectCategory: (PerfumeCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier.fillMaxWidth()
    ) {
        LazyRow(
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(PerfumeCategory.entries, key = { it.name }) { category ->
                val selected = selectedCategory == category
                val (icon, categoryAccent) = when (category) {
                    PerfumeCategory.ALL -> Icons.Outlined.Spa to MaterialTheme.colorScheme.primary
                    PerfumeCategory.ORIENTAL -> Icons.Outlined.NightsStay to SaffronAmber
                    PerfumeCategory.FRENCH -> Icons.Outlined.Diamond to MajorelleBlue
                    PerfumeCategory.UNISEX -> Icons.Outlined.Groups to JadeEmerald
                    PerfumeCategory.OCCASION -> Icons.Outlined.Celebration to DamaskRose
                }
                val count = countForCategory(category)

                Surface(
                    color = if (selected) categoryAccent else categoryAccent.copy(alpha = 0.07f),
                    contentColor = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                    shape = RoundedCornerShape(14.dp),
                    border = if (selected) null else BorderStroke(0.7.dp, categoryAccent.copy(alpha = 0.30f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onSelectCategory(category) }
                        .testTag("category_tab_${category.name}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (selected) Color.White else categoryAccent,
                            modifier = Modifier.size(16.dp)
                        )
                        Column {
                            Text(
                                text = category.labelAr,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                            )
                            Text(
                                text = "${category.labelEn} ($count)",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = CormorantFontFamily,
                                    fontSize = 11.sp
                                ),
                                color = if (selected) {
                                    Color.White.copy(alpha = 0.90f)
                                } else {
                                    categoryAccent
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LousinPerfumeCard(
    perfume: Perfume,
    isWishlisted: Boolean,
    onCardClick: () -> Unit,
    onWishlistClick: () -> Unit,
    onQuickAddClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val auraColor = Color(perfume.auraColorHex)
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onCardClick)
            .testTag("perfume_card_${perfume.id}"),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        border = BorderStroke(1.dp, auraColor.copy(alpha = 0.45f))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.95f)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                auraColor.copy(alpha = 0.22f),
                                MaterialTheme.colorScheme.surfaceContainer
                            )
                        )
                    )
            ) {
                Image(
                    painter = painterResource(id = perfume.imageRes),
                    contentDescription = perfume.arabicName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.24f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.40f)
                                )
                            )
                        )
                )

                // Top age group badge & wishlist heart
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                    ) {
                        Text(
                            text = perfume.ageGroup.labelAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }

                    Surface(
                        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                        shape = CircleShape
                    ) {
                        IconButton(
                            onClick = onWishlistClick,
                            modifier = Modifier
                                .size(38.dp)
                                .minimumInteractiveComponentSize()
                                .testTag("wishlist_btn_${perfume.id}")
                        ) {
                            Icon(
                                imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = stringResource(R.string.cd_favorite),
                                tint = if (isWishlisted) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Bottom concentration & video indicator pill
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .fillMaxWidth()
                        .padding(8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = Color.Black.copy(alpha = 0.62f),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Text(
                            text = perfume.ageGroup.rangeAr,
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFF5E6C8),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }

                    Surface(
                        color = Color.Black.copy(alpha = 0.62f),
                        shape = CircleShape
                    ) {
                        Icon(
                            imageVector = Icons.Filled.PlayCircleOutline,
                            contentDescription = "يحتوي على فيديو",
                            tint = Color(0xFFF5E6C8),
                            modifier = Modifier
                                .padding(4.dp)
                                .size(16.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = perfume.latinName,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontFamily = CormorantFontFamily,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.4.sp,
                        fontSize = 12.sp
                    ),
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = perfume.arabicName,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = perfume.subtitleAr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = stringResource(R.string.price_via_whatsapp),
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold
                            ),
                            color = EmeraldSuccess
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Star,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "${perfume.rating} · 100 مل",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    Surface(
                        color = Color.Transparent,
                        contentColor = Color.White,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(auraColor, MaterialTheme.colorScheme.primary)
                                )
                            )
                            .clickable(onClick = onQuickAddClick)
                            .testTag("quick_add_${perfume.id}")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AddShoppingCart,
                                contentDescription = stringResource(R.string.add_to_bag),
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun OlfactoryPerformanceMeter(
    label: String,
    valueLabel: String,
    score: Float,
    modifier: Modifier = Modifier
) {
    val animatedProgress by animateFloatAsState(
        targetValue = score.coerceIn(0f, 1f),
        animationSpec = spring(dampingRatio = 0.8f, stiffness = 260f),
        label = "olfactory_meter"
    )
    val trackColor = MaterialTheme.colorScheme.outlineVariant
    val activeColor = MaterialTheme.colorScheme.primary

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
        ) {
            drawRoundRect(
                color = trackColor,
                topLeft = Offset.Zero,
                size = size,
                cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
            )
            drawRoundRect(
                brush = Brush.horizontalGradient(
                    colors = listOf(activeColor, DamaskRose, ChampagneGold)
                ),
                topLeft = Offset.Zero,
                size = Size(width = size.width * animatedProgress, height = size.height),
                cornerRadius = CornerRadius(size.height / 2f, size.height / 2f)
            )
        }
    }
}

@Composable
fun ScentFinderContent(
    onFindMatch: (moodIndex: Int, occasionIndex: Int) -> Perfume,
    onViewPerfume: (Perfume) -> Unit,
    onAddToBag: (Perfume) -> Unit
) {
    var selectedMood by remember { mutableIntStateOf(0) }
    var selectedOccasion by remember { mutableIntStateOf(0) }
    val matchedPerfume = remember(selectedMood, selectedOccasion) {
        onFindMatch(selectedMood, selectedOccasion)
    }

    val moods = listOf(
        "عود عميق وملكي",
        "عنبر دافئ وتوابل",
        "ورد ناعم ومسك",
        "جلد داكن أو انتعاش"
    )
    val occasions = listOf(
        "سهرات ومناسبات كبرى",
        "إطلالة يومية راقية"
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.AutoAwesome,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Text(
                text = stringResource(R.string.scent_finder_title),
                style = MaterialTheme.typography.headlineSmall
            )
        }

        Text(
            text = "1. ما الطابع العطري الأقرب لشخصيتك؟",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            moods.chunked(2).forEachIndexed { rowIdx, pair ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pair.forEachIndexed { colIdx, label ->
                        val index = rowIdx * 2 + colIdx
                        val selected = selectedMood == index
                        OutlinedButton(
                            onClick = { selectedMood = index },
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize(),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                width = if (selected) 1.5.dp else 1.dp,
                                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                            ),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                contentColor = MaterialTheme.colorScheme.onSurface
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }

        Text(
            text = "2. متى تفضّل ارتداء هذا العطر؟",
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            occasions.forEachIndexed { index, label ->
                val selected = selectedOccasion == index
                OutlinedButton(
                    onClick = { selectedOccasion = index },
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(
                        width = if (selected) 1.5.dp else 1.dp,
                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                    ),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                        contentColor = MaterialTheme.colorScheme.onSurface
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                ) {
                    Text(
                        text = label,
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = matchedPerfume.imageRes),
                    contentDescription = matchedPerfume.arabicName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(84.dp)
                        .clip(RoundedCornerShape(12.dp))
                )
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "التوصية المثالية لك (${matchedPerfume.ageGroup.labelAr})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = matchedPerfume.arabicName,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${matchedPerfume.latinName} · ${stringResource(R.string.price_via_whatsapp)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        Button(
                            onClick = { onViewPerfume(matchedPerfume) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text("التفاصيل", style = MaterialTheme.typography.labelMedium)
                        }
                        OutlinedButton(
                            onClick = { onAddToBag(matchedPerfume) },
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Text("أضف للحقيبة", style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun LousinLoyaltyProgressCard(
    currentPoints: Int,
    targetPoints: Int,
    pendingBagPoints: Int = 0,
    isDiscountApplied: Boolean = false,
    compact: Boolean = false,
    onRedeemClick: (() -> Unit)? = null,
    onCardClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val safeTarget = targetPoints.coerceAtLeast(1)
    val canRedeem = currentPoints >= safeTarget
    val remainingPoints = (safeTarget - currentPoints).coerceAtLeast(0)
    val rawProgress = (currentPoints.toFloat() / safeTarget.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = rawProgress,
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 240f),
        label = "loyalty_progress_animation"
    )

    val primaryColor = MaterialTheme.colorScheme.primary
    val accentColor = if (canRedeem) EmeraldSuccess else ChampagneGold
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHigh
    val borderColor = if (canRedeem) {
        EmeraldSuccess.copy(alpha = 0.55f)
    } else {
        primaryColor.copy(alpha = 0.40f)
    }

    Surface(
        color = Color.Transparent,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(1.1.dp, borderColor),
        modifier = modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(
                Brush.linearGradient(
                    colors = listOf(
                        MaterialTheme.colorScheme.surfaceContainerLow,
                        RoyalAmethyst.copy(alpha = 0.08f),
                        ChampagneGold.copy(alpha = 0.14f)
                    )
                )
            )
            .let { base ->
                if (onCardClick != null) base.clickable(onClick = onCardClick) else base
            }
            .testTag("loyalty_progress_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = if (compact) 12.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        color = if (canRedeem) EmeraldSuccess.copy(alpha = 0.14f) else MaterialTheme.colorScheme.primaryContainer,
                        shape = CircleShape,
                        modifier = Modifier.size(if (compact) 34.dp else 38.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (canRedeem) Icons.Filled.CheckCircle else Icons.Outlined.WorkspacePremium,
                                contentDescription = stringResource(R.string.cd_loyalty_badge),
                                tint = if (canRedeem) EmeraldSuccess else primaryColor,
                                modifier = Modifier.size(if (compact) 18.dp else 20.dp)
                            )
                        }
                    }

                    Column {
                        Text(
                            text = "نقاط ولاء دار لوسان",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (!compact) {
                            Text(
                                text = "LOUSIN PRIVÉ · خصم 15% عند $safeTarget نقطة",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = CormorantFontFamily,
                                    letterSpacing = 0.8.sp
                                ),
                                color = primaryColor
                            )
                        }
                    }
                }

                Surface(
                    color = if (canRedeem) EmeraldSuccess.copy(alpha = 0.15f) else MaterialTheme.colorScheme.primaryContainer,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(
                        0.6.dp,
                        if (canRedeem) EmeraldSuccess.copy(alpha = 0.45f) else primaryColor.copy(alpha = 0.4f)
                    )
                ) {
                    Text(
                        text = "$currentPoints / $safeTarget نقطة",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (canRedeem) EmeraldSuccess else MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Custom Canvas Golden Loyalty Progress Track
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (compact) 9.dp else 11.dp)
                    .testTag("loyalty_progress_bar")
            ) {
                val radius = CornerRadius(size.height / 2f, size.height / 2f)
                drawRoundRect(
                    color = trackColor,
                    topLeft = Offset.Zero,
                    size = size,
                    cornerRadius = radius
                )

                val fillWidth = (size.width * animatedProgress).coerceAtLeast(
                    if (animatedProgress > 0f) size.height else 0f
                )
                if (fillWidth > 0f) {
                    drawRoundRect(
                        brush = Brush.horizontalGradient(
                            colors = if (canRedeem) {
                                listOf(EmeraldSuccess, accentColor)
                            } else {
                                listOf(primaryColor, accentColor)
                            }
                        ),
                        topLeft = Offset.Zero,
                        size = Size(width = fillWidth, height = size.height),
                        cornerRadius = radius
                    )
                }

                // Subtle 50% milestone marker
                val midX = size.width * 0.5f
                drawCircle(
                    color = Color.White.copy(alpha = 0.55f),
                    radius = size.height * 0.18f,
                    center = Offset(midX, size.height / 2f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (canRedeem) {
                        "مبروك! خصم الولاء 15% متاح الآن لطلبك القادم"
                    } else {
                        "يتبقى $remainingPoints نقطة للحصول على خصم 15% على طلبك القادم"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (canRedeem) EmeraldSuccess else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (canRedeem) FontWeight.SemiBold else FontWeight.Normal,
                    modifier = Modifier.weight(1f)
                )

                if (compact && onCardClick != null) {
                    Text(
                        text = "${(rawProgress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = if (canRedeem) EmeraldSuccess else primaryColor,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
            }

            if (!compact && pendingBagPoints > 0) {
                Text(
                    text = "+$pendingBagPoints نقطة ستُضاف لرصيدك عند إتمام هذا الطلب",
                    style = MaterialTheme.typography.labelSmall,
                    color = primaryColor
                )
            }

            if (!compact && onRedeemClick != null && canRedeem) {
                Button(
                    onClick = onRedeemClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isDiscountApplied) EmeraldSuccess else primaryColor,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .minimumInteractiveComponentSize()
                        .testTag("loyalty_redeem_button")
                ) {
                    Icon(
                        imageVector = if (isDiscountApplied) Icons.Filled.CheckCircle else Icons.Outlined.WorkspacePremium,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text(
                        text = if (isDiscountApplied) {
                            "تم تطبيق خصم الولاء (-15%) · اضغط للإلغاء"
                        } else {
                            "استبدل $safeTarget نقطة واحصل على خصم 15%"
                        },
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}
