package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddShoppingCart
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.Perfume
import com.example.ui.LousinUiState
import com.example.ui.components.LousinPerfumeCard
import com.example.ui.components.lousinAmbientBackdrop
import com.example.ui.theme.DamaskRose
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.MajorelleBlue
import com.example.ui.theme.SaffronAmber
import com.example.util.WhatsAppHelper

@Composable
fun WishlistScreen(
    uiState: LousinUiState,
    onPerfumeClick: (Perfume) -> Unit,
    onToggleWishlist: (Perfume) -> Unit,
    onQuickAdd: (Perfume) -> Unit,
    onAddAllToBag: () -> Unit,
    onClearWishlist: () -> Unit,
    onExploreBoutique: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val wishlist = uiState.wishlistPerfumes

    Column(
        modifier = modifier
            .fillMaxSize()
            .lousinAmbientBackdrop(
                primaryGlow = DamaskRose,
                secondaryGlow = SaffronAmber,
                tertiaryGlow = MajorelleBlue
            )
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.nav_wishlist),
                    style = MaterialTheme.typography.displaySmall
                )
                Text(
                    text = "${wishlist.size} عطور محفوظة للرجوع إليها لاحقاً",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (wishlist.isNotEmpty()) {
                TextButton(
                    onClick = onClearWishlist,
                    modifier = Modifier.testTag("clear_wishlist_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteSweep,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("مسح", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        if (wishlist.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        color = DamaskRose.copy(alpha = 0.14f),
                        shape = CircleShape,
                        border = BorderStroke(1.2.dp, DamaskRose.copy(alpha = 0.45f)),
                        modifier = Modifier.size(82.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.FavoriteBorder,
                                contentDescription = null,
                                tint = DamaskRose,
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                    Text(
                        text = stringResource(R.string.empty_wishlist_title),
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(R.string.empty_wishlist_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Button(
                        onClick = onExploreBoutique,
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("استكشف عطور لوسان")
                    }
                }
            }
        } else {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val columns = if (maxWidth >= 840.dp) 3 else 2
                val rows = remember(wishlist, columns) { wishlist.chunked(columns) }

                LazyColumn(
                    contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Quick Actions Banner for Saved Perfumes
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = onAddAllToBag,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("wishlist_add_all_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.AddShoppingCart,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("أضف الكل للحقيبة", style = MaterialTheme.typography.labelMedium)
                            }

                            OutlinedButton(
                                onClick = {
                                    if (!WhatsAppHelper.sendWishlistInquiryViaWhatsApp(context, wishlist)) {
                                        onShowMessage("واتساب لوسان: ${WhatsAppHelper.DISPLAY_PHONE}")
                                    }
                                },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, EmeraldSuccess),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldSuccess),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("wishlist_whatsapp_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Chat,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("استشارة واتساب", style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }

                    items(rows) { rowPerfumes ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rowPerfumes.forEach { perfume ->
                                LousinPerfumeCard(
                                    perfume = perfume,
                                    isWishlisted = true,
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
    }
}
