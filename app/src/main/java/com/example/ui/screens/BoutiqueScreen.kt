package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Sort
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.DarkMode
import androidx.compose.material.icons.outlined.Fullscreen
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.model.AgeGroup
import com.example.model.FragranceFamily
import com.example.model.Perfume
import com.example.model.PerfumeCategory
import com.example.model.SortOption
import com.example.ui.LousinUiState
import com.example.ui.components.LousinCategoryNavigationBar
import com.example.ui.components.LousinLoyaltyProgressCard
import com.example.ui.components.LousinPerfumeCard
import com.example.ui.components.LousinVideoPlayer
import com.example.ui.components.ScentFinderContent
import com.example.ui.components.lousinAmbientBackdrop
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CormorantFontFamily
import com.example.ui.theme.DamaskRose
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JadeEmerald
import com.example.ui.theme.MajorelleBlue
import com.example.ui.theme.RoyalAmethyst
import com.example.ui.theme.SaffronAmber
import com.example.ui.theme.TealLagoon
import com.example.util.WhatsAppHelper
import kotlinx.coroutines.launch

private data class VideoReelItem(
    val title: String,
    val subtitle: String,
    val videoRes: Int,
    val linkedPerfumeId: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BoutiqueScreen(
    uiState: LousinUiState,
    onSearchQueryChange: (String) -> Unit,
    onSelectCategory: (PerfumeCategory) -> Unit,
    onSelectFamily: (FragranceFamily) -> Unit,
    onSelectAgeGroup: (AgeGroup) -> Unit,
    onResetFilters: () -> Unit,
    onSelectSort: (SortOption) -> Unit,
    onToggleTheme: () -> Unit,
    onPerfumeClick: (Perfume) -> Unit,
    onToggleWishlist: (Perfume) -> Unit,
    onQuickAdd: (Perfume) -> Unit,
    onMatchQuiz: (Int, Int) -> Perfume,
    onShowMessage: (String) -> Unit,
    onOpenLoyalty: () -> Unit = {},
    onOpenAiFinder: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showSortMenu by remember { mutableStateOf(false) }
    var showScentFinder by remember { mutableStateOf(false) }
    var expandedReel by remember { mutableStateOf<VideoReelItem?>(null) }
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    val videoReels = remember {
        listOf(
            VideoReelItem(
                title = "فيلم دار لوسان · الأحباس",
                subtitle = "جولة في تشكيلة العطور الفاخرة",
                videoRes = R.raw.vid_lousin_campaign,
                linkedPerfumeId = "oud_al_qasr"
            ),
            VideoReelItem(
                title = "مجموعة العود والجلود (+45 سنة)",
                subtitle = "عود القصر الملكي · الثمن عبر واتساب",
                videoRes = R.raw.vid_lousin_oud,
                linkedPerfumeId = "oud_al_qasr"
            ),
            VideoReelItem(
                title = "مجموعة الورود والأطفال والشباب",
                subtitle = "ورد دمشق & سحابة صغيرة",
                videoRes = R.raw.vid_lousin_floral,
                linkedPerfumeId = "rose_de_damas"
            ),
            VideoReelItem(
                title = "مجموعة العنبر والتوابل",
                subtitle = "عنبر فيلور · الثمن عبر واتساب",
                videoRes = R.raw.vid_lousin_reserve,
                linkedPerfumeId = "ambre_velours"
            )
        )
    }

    val bestSellers = remember(uiState.perfumes) {
        uiState.perfumes.filter { it.isBestSeller }
    }

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .lousinAmbientBackdrop(
                primaryGlow = SaffronAmber,
                secondaryGlow = MajorelleBlue,
                tertiaryGlow = DamaskRose
            )
    ) {
        val columns = when {
            maxWidth >= 840.dp -> 3
            else -> 2
        }
        val rows = remember(uiState.filteredPerfumes, columns) {
            uiState.filteredPerfumes.chunked(columns)
        }

        LazyColumn(
            state = listState,
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Top Brand Header + Crest Logo
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary),
                            modifier = Modifier.size(44.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_lousin_logo),
                                contentDescription = stringResource(R.string.brand_wordmark),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.brand_wordmark),
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontFamily = CormorantFontFamily,
                                    letterSpacing = 5.sp,
                                    fontSize = 28.sp
                                ),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "دار لوسان للعطور · حي الأحباس، مراكش",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Box {
                            IconButton(
                                onClick = { showSortMenu = true },
                                modifier = Modifier.testTag("sort_button")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.Sort,
                                    contentDescription = "ترتيب العطور"
                                )
                            }
                            DropdownMenu(
                                expanded = showSortMenu,
                                onDismissRequest = { showSortMenu = false }
                            ) {
                                listOf(SortOption.FEATURED, SortOption.TOP_RATED).forEach { option ->
                                    DropdownMenuItem(
                                        text = {
                                            Text(
                                                text = option.labelAr,
                                                fontWeight = if (option == uiState.sortOption) FontWeight.Bold else FontWeight.Normal,
                                                color = if (option == uiState.sortOption) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                                            )
                                        },
                                        onClick = {
                                            onSelectSort(option)
                                            showSortMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        IconButton(
                            onClick = onToggleTheme,
                            modifier = Modifier.testTag("theme_toggle_button")
                        ) {
                            Icon(
                                imageVector = if (uiState.isDarkTheme) Icons.Outlined.LightMode else Icons.Outlined.DarkMode,
                                contentDescription = stringResource(R.string.cd_theme_toggle)
                            )
                        }
                    }
                }
            }

            // 2. Habous Store + Morocco Delivery + WhatsApp 0603860939 Strip
            item {
                Surface(
                    color = Color.Transparent,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.dp, EmeraldSuccess.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    JadeEmerald.copy(alpha = 0.16f),
                                    TealLagoon.copy(alpha = 0.12f),
                                    ChampagneGold.copy(alpha = 0.10f)
                                )
                            )
                        )
                        .clickable {
                            if (!WhatsAppHelper.openGeneralChat(context)) {
                                onShowMessage("واتساب لوسان: ${WhatsAppHelper.DISPLAY_PHONE}")
                            }
                        }
                        .testTag("whatsapp_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.LocationOn,
                                contentDescription = null,
                                tint = EmeraldSuccess,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = "المحل في الأحباس · توصيل لجميع مدن المغرب",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "واتساب الطلب المباشر: ${WhatsAppHelper.DISPLAY_PHONE}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = EmeraldSuccess,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                        Surface(
                            color = EmeraldSuccess,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Chat,
                                    contentDescription = "واتساب",
                                    tint = Color.White,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "واتساب",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }

            // 3. Search Bar
            item {
                OutlinedTextField(
                    value = uiState.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                        Text(
                            text = stringResource(R.string.search_placeholder),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Outlined.Search,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary
                        )
                    },
                    trailingIcon = {
                        if (uiState.searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Outlined.Close,
                                    contentDescription = "مسح البحث"
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .testTag("search_input")
                )
            }

            // 3b. Primary Category Navigation Bar (Oriental / French / Unisex / Occasion)
            item {
                LousinCategoryNavigationBar(
                    selectedCategory = uiState.selectedCategory,
                    countForCategory = uiState::countForCategory,
                    onSelectCategory = onSelectCategory,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            // 4. Editorial Hero Banner with Golden Border Glow
            item {
                AnimatedVisibility(
                    visible = uiState.searchQuery.isBlank() &&
                        uiState.selectedCategory == PerfumeCategory.ALL &&
                        uiState.selectedFamily == FragranceFamily.ALL &&
                        uiState.selectedAgeGroup == AgeGroup.ALL
                ) {
                    Surface(
                        shape = MaterialTheme.shapes.large,
                        border = BorderStroke(
                            1.2.dp,
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFFDAB162),
                                    Color(0xFF7D4F24),
                                    Color(0xFFDAB162)
                                )
                            )
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp)
                            .height(215.dp)
                            .clip(MaterialTheme.shapes.large)
                            .clickable {
                                uiState.perfumes.firstOrNull { it.isFeatured }?.let(onPerfumeClick)
                            }
                            .testTag("hero_banner_card")
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                painter = painterResource(id = R.drawable.img_hero_lousin),
                                contentDescription = stringResource(R.string.cd_hero_banner),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.horizontalGradient(
                                            colors = listOf(
                                                Color.Black.copy(alpha = 0.78f),
                                                Color.Black.copy(alpha = 0.35f),
                                                Color.Transparent
                                            )
                                        )
                                    )
                            )
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(20.dp),
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Surface(
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.94f),
                                    shape = RoundedCornerShape(50)
                                ) {
                                    Text(
                                        text = stringResource(R.string.hero_badge),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                    )
                                }

                                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                                    Text(
                                        text = stringResource(R.string.hero_title),
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = Color.White
                                    )
                                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                        Button(
                                            onClick = {
                                                coroutineScope.launch {
                                                    listState.animateScrollToItem(7)
                                                }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFFF6EFE6),
                                                contentColor = Color(0xFF1A1410)
                                            ),
                                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                                            modifier = Modifier.testTag("hero_explore_button")
                                        ) {
                                            Text(
                                                text = stringResource(R.string.hero_cta),
                                                style = MaterialTheme.typography.labelLarge
                                            )
                                        }
                                        Surface(
                                            color = Color.Black.copy(alpha = 0.52f),
                                            shape = RoundedCornerShape(12.dp),
                                            border = BorderStroke(0.8.dp, Color(0xFFDAB162)),
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { expandedReel = videoReels.first() }
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.Videocam,
                                                    contentDescription = null,
                                                    tint = Color(0xFFDAB162),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = "فيلم الدار",
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 5. Morocco Bestsellers Editorial Spotlight
            item {
                AnimatedVisibility(visible = uiState.searchQuery.isBlank()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "الأكثر طلباً في المغرب",
                                style = MaterialTheme.typography.headlineSmall
                            )
                            Text(
                                text = "ثبات +12 ساعة",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(bestSellers, key = { "spotlight_${it.id}" }) { perfume ->
                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    shape = MaterialTheme.shapes.medium,
                                    border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f)),
                                    modifier = Modifier
                                        .width(260.dp)
                                        .clip(MaterialTheme.shapes.medium)
                                        .clickable { onPerfumeClick(perfume) }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(10.dp),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Image(
                                            painter = painterResource(id = perfume.imageRes),
                                            contentDescription = perfume.arabicName,
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier
                                                .size(74.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                        )
                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Text(
                                                text = perfume.latinName,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontFamily = CormorantFontFamily,
                                                    fontWeight = FontWeight.Bold
                                                ),
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Text(
                                                text = perfume.arabicName,
                                                style = MaterialTheme.typography.titleSmall,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = "${perfume.ageGroup.labelAr} · الثمن عبر واتساب",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = EmeraldSuccess,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Star,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                                Text(
                                                    text = "${perfume.rating} (${perfume.reviewCount})",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 6. Lousin Videos Carousel with Fullscreen Expand
            item {
                AnimatedVisibility(visible = uiState.searchQuery.isBlank()) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Videocam,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "فيديوهات عطور لوسان",
                                    style = MaterialTheme.typography.headlineSmall
                                )
                            }
                            Text(
                                text = "اضغط للتكبير أو التشغيل",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 20.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(videoReels) { reel ->
                                Surface(
                                    shape = MaterialTheme.shapes.medium,
                                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                                    border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier.width(235.dp)
                                ) {
                                    Column {
                                        Box {
                                            LousinVideoPlayer(
                                                videoRes = reel.videoRes,
                                                autoPlay = true,
                                                label = "فيديو",
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(145.dp)
                                                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                                            )
                                            Surface(
                                                color = Color.Black.copy(alpha = 0.55f),
                                                shape = CircleShape,
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(8.dp)
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .clickable { expandedReel = reel }
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.Fullscreen,
                                                        contentDescription = "تكبير الفيديو",
                                                        tint = Color.White,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clickable {
                                                    uiState.perfumes.firstOrNull { it.id == reel.linkedPerfumeId }
                                                        ?.let(onPerfumeClick)
                                                }
                                                .padding(12.dp),
                                            verticalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Text(
                                                text = reel.title,
                                                style = MaterialTheme.typography.titleSmall,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = reel.subtitle,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.primary,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // 7. Personal AI Scent Finder Strip — Vibrant Royal Jewel Card
            item {
                Surface(
                    color = Color.Transparent,
                    shape = MaterialTheme.shapes.medium,
                    border = BorderStroke(1.2.dp, ChampagneGold.copy(alpha = 0.75f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp)
                        .clip(MaterialTheme.shapes.medium)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    MajorelleBlue,
                                    RoyalAmethyst,
                                    DamaskRose.copy(alpha = 0.90f)
                                )
                            )
                        )
                        .clickable { onOpenAiFinder() }
                        .testTag("scent_finder_banner")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Surface(
                                color = ChampagneGold.copy(alpha = 0.22f),
                                shape = CircleShape,
                                border = BorderStroke(1.dp, ChampagneGold),
                                modifier = Modifier.size(44.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.AutoAwesome,
                                        contentDescription = null,
                                        tint = ChampagneGold,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = stringResource(R.string.scent_finder_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                                Text(
                                    text = stringResource(R.string.scent_finder_subtitle),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = Color.White.copy(alpha = 0.88f)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            color = ChampagneGold,
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.scent_finder_cta),
                                style = MaterialTheme.typography.labelMedium,
                                color = Color(0xFF1A120E),
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // 7b. Lousin Privé Loyalty Points Progress Strip
            item {
                LousinLoyaltyProgressCard(
                    currentPoints = uiState.loyaltyPoints,
                    targetPoints = uiState.loyaltyTargetPoints,
                    compact = true,
                    onCardClick = onOpenLoyalty,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }

            // 8. Age Group Filter Chips
            item {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "تصفح حسب الفئة العمرية",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(AgeGroup.entries) { ageGroup ->
                            val selected = uiState.selectedAgeGroup == ageGroup
                            FilterChip(
                                selected = selected,
                                onClick = { onSelectAgeGroup(ageGroup) },
                                label = {
                                    Text(
                                        text = if (ageGroup == AgeGroup.ALL) ageGroup.labelAr else "${ageGroup.labelAr} (${ageGroup.rangeAr})",
                                        style = MaterialTheme.typography.labelMedium
                                    )
                                },
                                shape = RoundedCornerShape(50),
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondary,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                                ),
                                modifier = Modifier.testTag("age_chip_${ageGroup.name}")
                            )
                        }
                    }
                }
            }

            // 9. Fragrance Family Filter Chips
            item {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(FragranceFamily.entries) { family ->
                        val selected = uiState.selectedFamily == family
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectFamily(family) },
                            label = {
                                Text(
                                    text = family.labelAr,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            },
                            shape = RoundedCornerShape(50),
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primary,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary
                            ),
                            modifier = Modifier.testTag("family_chip_${family.name}")
                        )
                    }
                }
            }

            // Section Title
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val activeTitle = buildList {
                        if (uiState.selectedCategory != PerfumeCategory.ALL) {
                            add("${uiState.selectedCategory.labelAr} (${uiState.selectedCategory.labelEn})")
                        }
                        if (uiState.selectedAgeGroup != AgeGroup.ALL) add(uiState.selectedAgeGroup.labelAr)
                        if (uiState.selectedFamily != FragranceFamily.ALL) add(uiState.selectedFamily.labelAr)
                    }.joinToString(" · ").ifEmpty { "كتالوج العطور بالأسماء والفئات" }

                    Text(
                        text = activeTitle,
                        style = MaterialTheme.typography.headlineSmall
                    )
                    Text(
                        text = "${uiState.filteredPerfumes.size} عطور",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // 10. Perfume Grid
            if (rows.isEmpty()) {
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 40.dp, horizontal = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(
                            text = "لم نعثر على عطر يطابق اختيارك",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "جرّب تعديل الفئة أو البحث باسم العطر",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Button(
                            onClick = onResetFilters,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("إظهار جميع العطور")
                        }
                    }
                }
            } else {
                items(rows) { rowPerfumes ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowPerfumes.forEach { perfume ->
                            LousinPerfumeCard(
                                perfume = perfume,
                                isWishlisted = perfume.id in uiState.wishlistIds,
                                onCardClick = { onPerfumeClick(perfume) },
                                onWishlistClick = { onToggleWishlist(perfume) },
                                onQuickAddClick = { onQuickAdd(perfume) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (rowPerfumes.size < columns) {
                            repeat(columns - rowPerfumes.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }
    }

    if (showScentFinder) {
        ModalBottomSheet(
            onDismissRequest = { showScentFinder = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            ScentFinderContent(
                onFindMatch = onMatchQuiz,
                onViewPerfume = {
                    showScentFinder = false
                    onPerfumeClick(it)
                },
                onAddToBag = {
                    onQuickAdd(it)
                    showScentFinder = false
                }
            )
        }
    }

    expandedReel?.let { reel ->
        Dialog(
            onDismissRequest = { expandedReel = null },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            Surface(
                color = Color(0xFF100C09),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, Color(0xFFDAB162)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = reel.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                text = reel.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFDAB162)
                            )
                        }
                        IconButton(onClick = { expandedReel = null }) {
                            Icon(Icons.Filled.Close, contentDescription = "إغلاق", tint = Color.White)
                        }
                    }

                    LousinVideoPlayer(
                        videoRes = reel.videoRes,
                        autoPlay = true,
                        label = "عرض لوسان",
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(1f)
                            .clip(RoundedCornerShape(16.dp))
                    )

                    Button(
                        onClick = {
                            val target = uiState.perfumes.firstOrNull { it.id == reel.linkedPerfumeId }
                            expandedReel = null
                            if (target != null) onPerfumeClick(target)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("اكتشف تفاصيل العطر")
                    }
                }
            }
        }
    }
}
