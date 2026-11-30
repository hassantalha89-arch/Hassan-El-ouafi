package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.outlined.AddShoppingCart
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.LocalFlorist
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.Park
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Spa
import androidx.compose.material.icons.outlined.TipsAndUpdates
import androidx.compose.material.icons.outlined.WbSunny
import androidx.compose.material.icons.outlined.Whatshot
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.AiFinderResult
import com.example.data.AiRecommendedPerfume
import com.example.data.QuizIntensityOption
import com.example.data.QuizOccasionOption
import com.example.data.ScentProfileOption
import com.example.model.AgeGroup
import com.example.model.BottleSize
import com.example.model.Perfume
import com.example.ui.LousinUiState
import com.example.ui.PerfumeFinderUiState
import com.example.ui.components.lousinAmbientBackdrop
import com.example.ui.theme.AmberBronze
import com.example.ui.theme.ChampagneGold
import com.example.ui.theme.CoralBloom
import com.example.ui.theme.CormorantFontFamily
import com.example.ui.theme.DamaskRose
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JadeEmerald
import com.example.ui.theme.MajorelleBlue
import com.example.ui.theme.RoyalAmethyst
import com.example.ui.theme.SaffronAmber
import com.example.util.WhatsAppHelper

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PerfumeFinderScreen(
    uiState: LousinUiState,
    onBack: () -> Unit,
    onToggleProfile: (ScentProfileOption) -> Unit,
    onSelectOccasion: (QuizOccasionOption) -> Unit,
    onSelectAgeGroup: (AgeGroup) -> Unit,
    onSelectIntensity: (QuizIntensityOption) -> Unit,
    onPersonalNoteChange: (String) -> Unit,
    onSubmitQuiz: () -> Unit,
    onResetFinder: () -> Unit,
    onViewPerfume: (Perfume) -> Unit,
    onAddToBag: (Perfume) -> Unit,
    onToggleWishlist: (Perfume) -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = onBack,
                            modifier = Modifier.testTag("finder_back_button")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = stringResource(R.string.cd_back)
                            )
                        }
                        Column {
                            Text(
                                text = stringResource(R.string.scent_finder_title),
                                style = MaterialTheme.typography.titleLarge
                            )
                            Text(
                                text = "LOUSIN AI SOMMELIER · ذوق عطري مخصص لك",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontFamily = CormorantFontFamily,
                                    letterSpacing = 1.2.sp
                                ),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    if (uiState.perfumeFinderState !is PerfumeFinderUiState.Idle) {
                        TextButton(onClick = onResetFinder) {
                            Icon(
                                imageVector = Icons.Outlined.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("إعادة")
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        AnimatedContent(
            targetState = uiState.perfumeFinderState,
            modifier = Modifier
                .fillMaxSize()
                .lousinAmbientBackdrop(
                    primaryGlow = RoyalAmethyst,
                    secondaryGlow = MajorelleBlue,
                    tertiaryGlow = DamaskRose
                )
                .padding(innerPadding),
            label = "perfume_finder_state"
        ) { state ->
            when (state) {
                is PerfumeFinderUiState.Idle -> {
                    QuizFormContent(
                        uiState = uiState,
                        onToggleProfile = onToggleProfile,
                        onSelectOccasion = onSelectOccasion,
                        onSelectAgeGroup = onSelectAgeGroup,
                        onSelectIntensity = onSelectIntensity,
                        onPersonalNoteChange = onPersonalNoteChange,
                        onSubmitQuiz = onSubmitQuiz
                    )
                }

                is PerfumeFinderUiState.Loading -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp)
                            .testTag("ai_quiz_loading"),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Surface(
                                color = MaterialTheme.colorScheme.primaryContainer,
                                shape = CircleShape,
                                border = BorderStroke(1.2.dp, MaterialTheme.colorScheme.primary),
                                modifier = Modifier.size(84.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(42.dp),
                                        color = MaterialTheme.colorScheme.primary,
                                        strokeWidth = 3.dp
                                    )
                                }
                            }
                            Text(
                                text = "جاري تحليل ذوقك العطري بالذكاء الاصطناعي...",
                                style = MaterialTheme.typography.headlineSmall,
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = "نطابق اختياراتك من النوتات والمناسبة مع هرم العطور في دار لوسان",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                is PerfumeFinderUiState.Error -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(24.dp)
                            .testTag("ai_quiz_error"),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            shape = MaterialTheme.shapes.large,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.45f)),
                            modifier = Modifier.widthIn(max = 520.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ErrorOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(44.dp)
                                )
                                Text(
                                    text = "تعذر إتمام التحليل الذكي",
                                    style = MaterialTheme.typography.headlineSmall,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = state.message,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = onResetFinder,
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize(),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("تعديل الاختيارات")
                                    }
                                    Button(
                                        onClick = onSubmitQuiz,
                                        modifier = Modifier
                                            .weight(1f)
                                            .minimumInteractiveComponentSize()
                                            .testTag("ai_quiz_retry_button"),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text("إعادة المحاولة")
                                    }
                                }
                            }
                        }
                    }
                }

                is PerfumeFinderUiState.Success -> {
                    AiRecommendationsResultList(
                        result = state.result,
                        wishlistIds = uiState.wishlistIds,
                        onResetFinder = onResetFinder,
                        onViewPerfume = onViewPerfume,
                        onAddToBag = onAddToBag,
                        onToggleWishlist = onToggleWishlist,
                        onAskPriceOnWhatsApp = { perfume ->
                            if (!WhatsAppHelper.orderPerfumeViaWhatsApp(
                                    context = context,
                                    perfume = perfume,
                                    size = BottleSize.ML_100,
                                    quantity = 1,
                                    giftWrap = false,
                                    engravingText = ""
                                )
                            ) {
                                onShowMessage("استفسر عن الثمن عبر واتساب: ${WhatsAppHelper.DISPLAY_PHONE}")
                            }
                        }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuizFormContent(
    uiState: LousinUiState,
    onToggleProfile: (ScentProfileOption) -> Unit,
    onSelectOccasion: (QuizOccasionOption) -> Unit,
    onSelectAgeGroup: (AgeGroup) -> Unit,
    onSelectIntensity: (QuizIntensityOption) -> Unit,
    onPersonalNoteChange: (String) -> Unit,
    onSubmitQuiz: () -> Unit
) {
    val request = uiState.quizRequest
    val quickPrompts = listOf(
        "عطر عود فاخر لحفل زفاف",
        "رائحة منعشة يومية بالحمضيات",
        "عطر لطيف وآمن للأطفال",
        "ورد ناعم ومسك أنيق للعمل"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .navigationBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Intro banner with luminous royal gradient
        Surface(
            color = Color.Transparent,
            shape = MaterialTheme.shapes.medium,
            border = BorderStroke(1.1.dp, ChampagneGold.copy(alpha = 0.7f)),
            modifier = Modifier
                .fillMaxWidth()
                .clip(MaterialTheme.shapes.medium)
                .background(
                    Brush.linearGradient(
                        colors = listOf(MajorelleBlue, RoyalAmethyst, DamaskRose.copy(alpha = 0.88f))
                    )
                )
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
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
                            tint = ChampagneGold
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "اختبار اكتشاف العطر بالذكاء الاصطناعي",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        text = "اختر نوتاتك المفضلة ليقترح عليك Gemini أفضل 3 عطور من دار لوسان (الأثمنة تُقدّم عبر واتساب فقط)",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }
            }
        }

        // Question 1: Scent Profiles (Multi-select)
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "1. ما الطابع العطري الذي يأسرك؟ (يمكنك اختيار أكثر من طابع)",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ScentProfileOption.entries.forEach { profile ->
                    val selected = profile in request.scentProfiles
                    val (icon, profileColor) = when (profile) {
                        ScentProfileOption.FLORAL -> Icons.Outlined.LocalFlorist to DamaskRose
                        ScentProfileOption.WOODY -> Icons.Outlined.Park to AmberBronze
                        ScentProfileOption.CITRUS -> Icons.Outlined.WbSunny to SaffronAmber
                        ScentProfileOption.AMBER_ORIENTAL -> Icons.Outlined.NightsStay to RoyalAmethyst
                        ScentProfileOption.SPICY -> Icons.Outlined.Whatshot to CoralBloom
                        ScentProfileOption.MUSK_LEATHER -> Icons.Outlined.Spa to MajorelleBlue
                        ScentProfileOption.SWEET_VANILLA -> Icons.Outlined.AutoAwesome to JadeEmerald
                    }
                    FilterChip(
                        selected = selected,
                        onClick = { onToggleProfile(profile) },
                        leadingIcon = {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = if (selected) Color.White else profileColor,
                                modifier = Modifier.size(16.dp)
                            )
                        },
                        label = {
                            Text(
                                text = "${profile.labelAr} · ${profile.labelEn}",
                                style = MaterialTheme.typography.labelMedium
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        border = FilterChipDefaults.filterChipBorder(
                            enabled = true,
                            selected = selected,
                            borderColor = profileColor.copy(alpha = 0.45f)
                        ),
                        colors = FilterChipDefaults.filterChipColors(
                            containerColor = profileColor.copy(alpha = 0.08f),
                            selectedContainerColor = profileColor,
                            selectedLabelColor = Color.White,
                            selectedLeadingIconColor = Color.White
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("quiz_profile_${profile.name}")
                    )
                }
            }
        }

        // Question 2: Occasion
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "2. في أي مناسبة سترتدي هذا العطر؟",
                style = MaterialTheme.typography.titleSmall
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuizOccasionOption.entries.forEach { occasion ->
                    val selected = request.occasion == occasion
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectOccasion(occasion) },
                        label = { Text(occasion.labelAr, style = MaterialTheme.typography.labelMedium) },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondary,
                            selectedLabelColor = MaterialTheme.colorScheme.onSecondary
                        ),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("quiz_occasion_${occasion.name}")
                    )
                }
            }
        }

        // Question 3: Age Group & Intensity
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "3. الفئة العمرية المناسبة وقوة الفوحان",
                style = MaterialTheme.typography.titleSmall
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AgeGroup.entries.forEach { age ->
                    val selected = request.ageGroup == age
                    FilterChip(
                        selected = selected,
                        onClick = { onSelectAgeGroup(age) },
                        label = {
                            Text(
                                text = if (age == AgeGroup.ALL) age.labelAr else "${age.labelAr} (${age.rangeAr})",
                                style = MaterialTheme.typography.labelSmall
                            )
                        },
                        shape = RoundedCornerShape(50),
                        modifier = Modifier.testTag("quiz_age_${age.name}")
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                QuizIntensityOption.entries.forEach { intensity ->
                    val selected = request.intensity == intensity
                    Surface(
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(
                            width = if (selected) 1.5.dp else 0.8.dp,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectIntensity(intensity) }
                            .testTag("quiz_intensity_${intensity.name}")
                    ) {
                        Box(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = intensity.labelAr,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // Question 4: Custom note
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(
                text = "4. هل تبحث عن إحساس معين؟ (اختياري)",
                style = MaterialTheme.typography.titleSmall
            )
            OutlinedTextField(
                value = request.personalNote,
                onValueChange = onPersonalNoteChange,
                placeholder = { Text("مثال: أفضل عطر دافئ بلمسة فانيليا وخشب للسهرات...") },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("quiz_personal_note_input")
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickPrompts.forEach { sample ->
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onPersonalNoteChange(sample) }
                    ) {
                        Text(
                            text = sample,
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }
        }

        Button(
            onClick = onSubmitQuiz,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("ai_quiz_submit_button"),
            shape = RoundedCornerShape(16.dp)
        ) {
            Icon(Icons.Outlined.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = "اكتشف عطرك بالذكاء الاصطناعي",
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}

@Composable
private fun AiRecommendationsResultList(
    result: AiFinderResult,
    wishlistIds: Set<String>,
    onResetFinder: () -> Unit,
    onViewPerfume: (Perfume) -> Unit,
    onAddToBag: (Perfume) -> Unit,
    onToggleWishlist: (Perfume) -> Unit,
    onAskPriceOnWhatsApp: (Perfume) -> Unit
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("ai_quiz_results_list"),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Olfactory Persona Header Card
        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.2.dp, ChampagneGold),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(
                                    Color(0xFF281D14),
                                    Color(0xFF17110C)
                                )
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.AutoAwesome,
                                contentDescription = null,
                                tint = ChampagneGold,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "بصمتك العطرية حسب الذكاء الاصطناعي",
                                style = MaterialTheme.typography.labelMedium,
                                color = ChampagneGold
                            )
                        }
                        Text(
                            text = result.olfactoryPersonaAr,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color(0xFFF6EFE6),
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = result.conciergeSummaryAr,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFD8CCC0)
                        )
                    }
                }
            }
        }

        itemsIndexed(result.recommendations, key = { _, item -> item.perfume.id }) { index, rec ->
            AiRecommendationCard(
                rank = index + 1,
                recommendation = rec,
                isWishlisted = rec.perfume.id in wishlistIds,
                onViewPerfume = { onViewPerfume(rec.perfume) },
                onAddToBag = { onAddToBag(rec.perfume) },
                onToggleWishlist = { onToggleWishlist(rec.perfume) },
                onAskPriceOnWhatsApp = { onAskPriceOnWhatsApp(rec.perfume) }
            )
        }

        item {
            OutlinedButton(
                onClick = onResetFinder,
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
                    .testTag("ai_quiz_reset_button"),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Outlined.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.size(8.dp))
                Text("إجراء اختبار ذوق جديد")
            }
            Spacer(modifier = Modifier.navigationBarsPadding())
        }
    }
}

@Composable
private fun AiRecommendationCard(
    rank: Int,
    recommendation: AiRecommendedPerfume,
    isWishlisted: Boolean,
    onViewPerfume: () -> Unit,
    onAddToBag: () -> Unit,
    onToggleWishlist: () -> Unit,
    onAskPriceOnWhatsApp: () -> Unit
) {
    val perfume = recommendation.perfume
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(
            width = if (rank == 1) 1.4.dp else 0.8.dp,
            color = if (rank == 1) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("ai_recommendation_card_${perfume.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Surface(
                        color = MaterialTheme.colorScheme.primary,
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = if (rank == 1) "الأنسب لك #1" else "التوصية #$rank",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                    Surface(
                        color = EmeraldSuccess.copy(alpha = 0.14f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Text(
                            text = "${recommendation.matchPercent}% تطابق",
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldSuccess,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                IconButton(
                    onClick = onToggleWishlist,
                    modifier = Modifier.minimumInteractiveComponentSize()
                ) {
                    Icon(
                        imageVector = if (isWishlisted) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                        contentDescription = stringResource(R.string.cd_favorite),
                        tint = if (isWishlisted) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                    painter = painterResource(id = perfume.imageRes),
                    contentDescription = perfume.arabicName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(86.dp)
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
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.2.sp
                        ),
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = perfume.arabicName,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "${perfume.family.labelAr} · ${perfume.ageGroup.labelAr}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = stringResource(R.string.price_via_whatsapp),
                        style = MaterialTheme.typography.labelMedium,
                        color = EmeraldSuccess,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Text(
                text = recommendation.whyItFitsAr,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.TipsAndUpdates,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = recommendation.wearingTipAr,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onViewPerfume,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                ) {
                    Text("التفاصيل", style = MaterialTheme.typography.labelMedium)
                }
                OutlinedButton(
                    onClick = onAddToBag,
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                ) {
                    Icon(Icons.Outlined.AddShoppingCart, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("أضف للحقيبة", style = MaterialTheme.typography.labelMedium)
                }
            }

            OutlinedButton(
                onClick = onAskPriceOnWhatsApp,
                shape = RoundedCornerShape(10.dp),
                border = BorderStroke(1.dp, EmeraldSuccess),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldSuccess),
                modifier = Modifier
                    .fillMaxWidth()
                    .minimumInteractiveComponentSize()
            ) {
                Icon(Icons.Outlined.Chat, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.size(6.dp))
                Text("استفسر عن الثمن في واتساب (${WhatsAppHelper.DISPLAY_PHONE})", style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}
