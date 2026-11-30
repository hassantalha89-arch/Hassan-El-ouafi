package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.outlined.CardGiftcard
import androidx.compose.material.icons.outlined.Chat
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.LocalShipping
import androidx.compose.material.icons.outlined.ShoppingBag
import androidx.compose.material.icons.outlined.Storefront
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.CartItemEntity
import com.example.ui.CartLineDisplay
import com.example.ui.LousinUiState
import com.example.ui.components.LousinLoyaltyProgressCard
import com.example.ui.components.lousinAmbientBackdrop
import com.example.ui.theme.DamaskRose
import com.example.ui.theme.EmeraldSuccess
import com.example.ui.theme.JadeEmerald
import com.example.ui.theme.MajorelleBlue
import com.example.ui.theme.SaffronAmber
import com.example.util.WhatsAppHelper

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BagScreen(
    uiState: LousinUiState,
    onUpdateQuantity: (CartItemEntity, Int) -> Unit,
    onToggleGiftWrap: (CartItemEntity) -> Unit,
    onRemoveItem: (CartItemEntity) -> Unit,
    onClearCart: () -> Unit,
    onPromoInputChange: (String) -> Unit,
    onApplyPromo: () -> Unit,
    onClearPromo: () -> Unit,
    onToggleLoyaltyDiscount: () -> Unit = {},
    onPlaceOrder: (name: String, phone: String, city: String, address: String, paymentMethod: String) -> Unit,
    onDismissOrderSuccess: () -> Unit,
    onExploreBoutique: () -> Unit,
    onViewOrders: () -> Unit,
    onShowMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showCheckoutSheet by remember { mutableStateOf(false) }
    var showWhatsAppPreview by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .lousinAmbientBackdrop(
                primaryGlow = JadeEmerald,
                secondaryGlow = SaffronAmber,
                tertiaryGlow = MajorelleBlue
            )
            .statusBarsPadding()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.nav_bag),
                    style = MaterialTheme.typography.displaySmall
                )
                Text(
                    text = "${uiState.cartCount} منتجات · التوصيل لكل المغرب أو الاستلام من الأحباس مراكش",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (uiState.cartLines.isNotEmpty()) {
                TextButton(
                    onClick = onClearCart,
                    modifier = Modifier.testTag("clear_cart_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.DeleteSweep,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.size(4.dp))
                    Text("إفراغ", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        if (uiState.cartLines.isEmpty()) {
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
                        color = MaterialTheme.colorScheme.primaryContainer,
                        shape = CircleShape,
                        modifier = Modifier.size(76.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Outlined.ShoppingBag,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                    Text(
                        text = stringResource(R.string.empty_bag_title),
                        style = MaterialTheme.typography.headlineSmall,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = stringResource(R.string.empty_bag_subtitle),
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
            val previewMessage = remember(
                uiState.cartLines,
                uiState.totalMad,
                uiState.savedCustomerName,
                uiState.savedCustomerCity,
                uiState.appliedPromoCode
            ) {
                WhatsAppHelper.formatBagOrderMessage(
                    cartLines = uiState.cartLines,
                    totalMad = uiState.totalMad,
                    customerName = uiState.savedCustomerName,
                    city = uiState.savedCustomerCity,
                    promoCode = uiState.appliedPromoCode
                )
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Morocco Delivery & WhatsApp Pricing Notice Banner
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            val shippingProgress = (uiState.cartCount.toFloat() / 2f).coerceIn(0f, 1f)
                            val freeByCount = uiState.cartCount >= 2
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.LocalShipping,
                                    contentDescription = null,
                                    tint = if (freeByCount) EmeraldSuccess else MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = if (freeByCount) {
                                        "تهانينا! توصيل مجاني لجميع مدن المغرب (الأثمنة عبر واتساب)"
                                    } else {
                                        "أضف عطراً آخر للحصول على توصيل مجاني في المغرب كامل"
                                    },
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                            LinearProgressIndicator(
                                progress = { shippingProgress },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(50)),
                                color = if (freeByCount) EmeraldSuccess else MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }

                // Persistent Cart Items
                items(uiState.cartLines, key = { it.entity.id }) { line ->
                    BagItemRow(
                        line = line,
                        onDecrease = { onUpdateQuantity(line.entity, -1) },
                        onIncrease = { onUpdateQuantity(line.entity, +1) },
                        onToggleGiftWrap = { onToggleGiftWrap(line.entity) },
                        onRemove = { onRemoveItem(line.entity) }
                    )
                }

                // Promo Code Box
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "رمز الامتياز (جرّب: LOUSIN10)",
                                style = MaterialTheme.typography.titleSmall
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = uiState.promoCodeInput,
                                    onValueChange = onPromoInputChange,
                                    placeholder = { Text("LOUSIN10") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("promo_input")
                                )
                                if (uiState.appliedPromoCode != null) {
                                    OutlinedButton(onClick = onClearPromo) {
                                        Text("إلغاء")
                                    }
                                } else {
                                    Button(
                                        onClick = onApplyPromo,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.height(50.dp)
                                    ) {
                                        Text("تطبيق")
                                    }
                                }
                            }
                        }
                    }
                }

                // Loyalty Point Progress Card & Redeem Toggle
                item {
                    LousinLoyaltyProgressCard(
                        currentPoints = uiState.loyaltyPoints,
                        targetPoints = uiState.loyaltyTargetPoints,
                        pendingBagPoints = uiState.estimatedBagPoints,
                        isDiscountApplied = uiState.loyaltyDiscountApplied,
                        onRedeemClick = onToggleLoyaltyDiscount
                    )
                }

                // WhatsApp Order Preview Card before sending
                item {
                    Surface(
                        color = EmeraldSuccess.copy(alpha = 0.08f),
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(0.8.dp, EmeraldSuccess.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .clickable { showWhatsAppPreview = !showWhatsAppPreview }
                            .testTag("whatsapp_preview_card")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Chat,
                                        contentDescription = null,
                                        tint = EmeraldSuccess,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "معاينة رسالة الطلب لواتساب (${WhatsAppHelper.DISPLAY_PHONE})",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = EmeraldSuccess
                                    )
                                }
                                Icon(
                                    imageVector = if (showWhatsAppPreview) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
                                    contentDescription = null,
                                    tint = EmeraldSuccess
                                )
                            }
                            AnimatedVisibility(visible = showWhatsAppPreview) {
                                Text(
                                    text = previewMessage,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }

                // Summary & Checkout CTAs
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            SummaryPriceRow("عدد العطور المختارة", "${uiState.cartCount} قطع")
                            if (uiState.loyaltyDiscountApplied && uiState.canRedeemLoyaltyDiscount) {
                                SummaryPriceRow("امتياز الولاء المفعل", "خصم 15% عند التأكيد", highlight = true)
                            } else if (uiState.appliedPromoCode == "LOUSIN10") {
                                SummaryPriceRow("رمز LOUSIN10 المفعل", "خصم 10% عبر واتساب", highlight = true)
                            }
                            SummaryPriceRow(
                                "التوصيل في المغرب",
                                if (uiState.cartCount >= 2) "مجاني" else "حسب المدينة"
                            )
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("معرفة الأثمنة", style = MaterialTheme.typography.titleMedium)
                                Text(
                                    text = "عبر واتساب (${WhatsAppHelper.DISPLAY_PHONE})",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = EmeraldSuccess
                                )
                            }

                            Spacer(modifier = Modifier.height(4.dp))

                            Button(
                                onClick = { showCheckoutSheet = true },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .testTag("checkout_button"),
                                shape = RoundedCornerShape(14.dp)
                            ) {
                                Text("إتمام الطلب واختيار المدينة", style = MaterialTheme.typography.labelLarge)
                            }

                            OutlinedButton(
                                onClick = {
                                    if (!WhatsAppHelper.sendBagOrderViaWhatsApp(
                                            context = context,
                                            cartLines = uiState.cartLines,
                                            totalMad = uiState.totalMad,
                                            customerName = uiState.savedCustomerName,
                                            city = uiState.savedCustomerCity,
                                            promoCode = uiState.appliedPromoCode
                                        )
                                    ) {
                                        onShowMessage("تواصل معنا عبر واتساب: ${WhatsAppHelper.DISPLAY_PHONE}")
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("bag_whatsapp_button"),
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, EmeraldSuccess),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldSuccess)
                            ) {
                                Icon(Icons.Outlined.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.size(8.dp))
                                Text(
                                    text = "إرسال الطلب عبر واتساب (${WhatsAppHelper.DISPLAY_PHONE})",
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCheckoutSheet) {
        ModalBottomSheet(
            onDismissRequest = { showCheckoutSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            CheckoutSheetContent(
                uiState = uiState,
                onConfirmInApp = { name, phone, city, address, payment ->
                    showCheckoutSheet = false
                    onPlaceOrder(name, phone, city, address, payment)
                },
                onConfirmViaWhatsApp = { name, city ->
                    showCheckoutSheet = false
                    if (!WhatsAppHelper.sendBagOrderViaWhatsApp(
                            context = context,
                            cartLines = uiState.cartLines,
                            totalMad = uiState.totalMad,
                            customerName = name,
                            city = city,
                            promoCode = uiState.appliedPromoCode
                        )
                    ) {
                        onShowMessage("تواصل عبر واتساب: ${WhatsAppHelper.DISPLAY_PHONE}")
                    }
                }
            )
        }
    }

    uiState.lastPlacedOrder?.let { order ->
        AlertDialog(
            onDismissRequest = onDismissOrderSuccess,
            icon = {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = null,
                    tint = EmeraldSuccess,
                    modifier = Modifier.size(44.dp)
                )
            },
            title = {
                Text("تم تسجيل طلبك بنجاح", style = MaterialTheme.typography.headlineSmall)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("رقم الطلب: ${order.orderNumber}", fontWeight = FontWeight.Bold)
                    Text("المدينة: ${order.city}")
                    Text("الأثمنة: يتم تأكيدها مباشرة عبر واتساب (${WhatsAppHelper.DISPLAY_PHONE})")
                    Text(
                        text = "شكراً لاختيارك دار لوسان للعطور — حي الأحباس، مراكش.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDismissOrderSuccess()
                        onViewOrders()
                    }
                ) {
                    Text("متابعة طلباتي")
                }
            },
            dismissButton = {
                TextButton(onClick = onDismissOrderSuccess) {
                    Text("إغلاق")
                }
            }
        )
    }
}

@Composable
private fun BagItemRow(
    line: CartLineDisplay,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    onToggleGiftWrap: () -> Unit,
    onRemove: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = MaterialTheme.shapes.medium,
        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = line.perfume.imageRes),
                contentDescription = line.perfume.arabicName,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(84.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = line.perfume.arabicName,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.weight(1f)
                    )
                    IconButton(onClick = onRemove, modifier = Modifier.size(32.dp)) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteOutline,
                            contentDescription = "حذف",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Text(
                    text = "${line.perfume.latinName} · ${line.entity.sizeMl} مل · ${line.perfume.ageGroup.labelAr}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Quick Gift Wrap Toggle inside Bag
                Surface(
                    color = if (line.entity.giftWrap) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onToggleGiftWrap)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.CardGiftcard,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = if (line.entity.giftWrap) "تغليف هدية مخملي ✓" else "أضف تغليف هدية مخملي",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                if (line.entity.engravingText.isNotBlank()) {
                    Text(
                        text = "نقش مخصص: ${line.entity.engravingText}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.price_via_whatsapp),
                        style = MaterialTheme.typography.labelLarge,
                        color = EmeraldSuccess
                    )

                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(0.75.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = onDecrease, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Filled.Remove, contentDescription = "إنقاص", modifier = Modifier.size(16.dp))
                            }
                            Text(
                                text = "${line.entity.quantity}",
                                style = MaterialTheme.typography.labelLarge,
                                modifier = Modifier.padding(horizontal = 6.dp)
                            )
                            IconButton(onClick = onIncrease, modifier = Modifier.size(34.dp)) {
                                Icon(Icons.Filled.Add, contentDescription = "زيادة", modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryPriceRow(label: String, value: String, highlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium,
            color = if (highlight) EmeraldSuccess else MaterialTheme.colorScheme.onSurface
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CheckoutSheetContent(
    uiState: LousinUiState,
    onConfirmInApp: (String, String, String, String, String) -> Unit,
    onConfirmViaWhatsApp: (String, String) -> Unit
) {
    val moroccanCities = listOf(
        "مراكش", "الدار البيضاء", "الرباط", "طنجة", "فاس", "أكادير", "مكناس", "وجدة", "تطوان", "القنيطرة"
    )
    var name by remember { mutableStateOf(uiState.savedCustomerName) }
    var phone by remember { mutableStateOf(uiState.savedCustomerPhone) }
    var pickupAtHabous by remember { mutableStateOf(false) }
    var city by remember { mutableStateOf(uiState.savedCustomerCity.ifBlank { "مراكش" }) }
    var address by remember { mutableStateOf("") }
    var paymentMethod by remember { mutableStateOf("الدفع عند الاستلام") }

    val canSubmit = name.isNotBlank() && phone.isNotBlank() && (pickupAtHabous || address.isNotBlank())

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .widthIn(max = 600.dp)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "إتمام طلبك من دار لوسان",
            style = MaterialTheme.typography.headlineSmall
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = if (!pickupAtHabous) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    1.dp,
                    if (!pickupAtHabous) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { pickupAtHabous = false }
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Outlined.LocalShipping, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text("توصيل لكل المغرب", style = MaterialTheme.typography.labelMedium)
                }
            }

            Surface(
                color = if (pickupAtHabous) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(
                    1.dp,
                    if (pickupAtHabous) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable {
                        pickupAtHabous = true
                        city = "مراكش - حي الأحباس"
                    }
            ) {
                Row(
                    modifier = Modifier.padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(Icons.Outlined.Storefront, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text("استلام من الأحباس", style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("الاسم الكامل") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("رقم الهاتف / واتساب") },
            placeholder = { Text("06XXXXXXXX") },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth()
        )

        if (!pickupAtHabous) {
            Text(
                text = "اختر المدينة (التوصيل متاح في جميع مدن المغرب)",
                style = MaterialTheme.typography.labelLarge
            )
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                moroccanCities.forEach { c ->
                    FilterChip(
                        selected = city == c,
                        onClick = { city = c },
                        label = { Text(c, style = MaterialTheme.typography.labelSmall) }
                    )
                }
            }
            OutlinedTextField(
                value = address,
                onValueChange = { address = it },
                label = { Text("العنوان التفصيلي للتوصيل") },
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "عنوان المحل: دار لوسان للعطور، حي الأحباس، مراكش. أوقات العمل: 10:00 صباحاً - 9:00 مساءً.",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("الدفع عند الاستلام", "البطاقة البنكية").forEach { method ->
                FilterChip(
                    selected = paymentMethod == method,
                    onClick = { paymentMethod = method },
                    label = { Text(method) },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        Button(
            onClick = {
                onConfirmInApp(
                    name,
                    phone,
                    city,
                    if (pickupAtHabous) "استلام من محل حي الأحباس، مراكش" else address,
                    paymentMethod
                )
            },
            enabled = canSubmit,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            Text("تأكيد الطلب ومعرفة الثمن على واتساب")
        }

        OutlinedButton(
            onClick = { onConfirmViaWhatsApp(name, city) },
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
            shape = RoundedCornerShape(14.dp),
            border = BorderStroke(1.dp, EmeraldSuccess),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldSuccess)
        ) {
            Icon(Icons.Outlined.Chat, contentDescription = null, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.size(6.dp))
            Text("إرسال مباشرة إلى واتساب ${WhatsAppHelper.DISPLAY_PHONE}")
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}
