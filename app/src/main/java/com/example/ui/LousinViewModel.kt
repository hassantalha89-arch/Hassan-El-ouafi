package com.example.ui

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.AiFinderResult
import com.example.data.AtelierPrefsState
import com.example.data.FirebaseAiPerfumeFinderService
import com.example.data.LousinCatalog
import com.example.data.LousinRepository
import com.example.data.PerfumeFinderAiService
import com.example.data.PerfumeFinderRequest
import com.example.data.QuizIntensityOption
import com.example.data.QuizOccasionOption
import com.example.data.ScentProfileOption
import com.example.data.local.CartItemEntity
import com.example.data.local.OrderEntity
import com.example.model.AgeGroup
import com.example.model.BottleSize
import com.example.model.FragranceFamily
import com.example.model.Perfume
import com.example.model.PerfumeCategory
import com.example.model.SortOption
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CartLineDisplay(
    val entity: CartItemEntity,
    val perfume: Perfume
) {
    val lineSubtotalMad: Int
        get() = (entity.unitPriceMad * entity.quantity) + if (entity.giftWrap) 50 * entity.quantity else 0
}

enum class SnackbarActionType(val label: String) {
    VIEW_CART("عرض الحقيبة"),
    VIEW_WISHLIST("عرض المفضلة")
}

data class LousinUiEvent(
    val message: String,
    val actionType: SnackbarActionType? = null
)

sealed interface PerfumeFinderUiState {
    data object Idle : PerfumeFinderUiState
    data object Loading : PerfumeFinderUiState
    data class Success(val result: AiFinderResult) : PerfumeFinderUiState
    data class Error(val message: String) : PerfumeFinderUiState
}

data class LousinUiState(
    val perfumes: List<Perfume> = LousinCatalog.perfumes,
    val filteredPerfumes: List<Perfume> = LousinCatalog.perfumes,
    val searchQuery: String = "",
    val selectedCategory: PerfumeCategory = PerfumeCategory.ALL,
    val selectedFamily: FragranceFamily = FragranceFamily.ALL,
    val selectedAgeGroup: AgeGroup = AgeGroup.ALL,
    val sortOption: SortOption = SortOption.FEATURED,
    val orderedWishlistIds: List<String> = emptyList(),
    val wishlistIds: Set<String> = emptySet(),
    val cartLines: List<CartLineDisplay> = emptyList(),
    val orders: List<OrderEntity> = emptyList(),
    val promoCodeInput: String = "",
    val appliedPromoCode: String? = null,
    val loyaltyPoints: Int = AtelierPrefsState.DEFAULT_WELCOME_POINTS,
    val loyaltyDiscountApplied: Boolean = false,
    val isDarkTheme: Boolean = false,
    val savedCustomerName: String = "",
    val savedCustomerPhone: String = "",
    val savedCustomerCity: String = "مراكش",
    val lastPlacedOrder: OrderEntity? = null,
    val quizRequest: PerfumeFinderRequest = PerfumeFinderRequest(),
    val perfumeFinderState: PerfumeFinderUiState = PerfumeFinderUiState.Idle
) {
    val cartCount: Int get() = cartLines.sumOf { it.entity.quantity }

    val subtotalMad: Int get() = cartLines.sumOf { it.lineSubtotalMad }

    val loyaltyTargetPoints: Int get() = AtelierPrefsState.LOYALTY_TARGET_POINTS

    val canRedeemLoyaltyDiscount: Boolean get() = loyaltyPoints >= loyaltyTargetPoints

    val pointsRemainingForDiscount: Int
        get() = (loyaltyTargetPoints - loyaltyPoints).coerceAtLeast(0)

    val loyaltyProgress: Float
        get() = (loyaltyPoints.toFloat() / loyaltyTargetPoints.toFloat()).coerceIn(0f, 1f)

    val discountMad: Int
        get() = when {
            loyaltyDiscountApplied && canRedeemLoyaltyDiscount -> (subtotalMad * 0.15).toInt()
            appliedPromoCode == "LOUSIN10" -> (subtotalMad * 0.10).toInt()
            else -> 0
        }

    val discountedSubtotalMad: Int get() = (subtotalMad - discountMad).coerceAtLeast(0)

    val estimatedBagPoints: Int get() = if (cartLines.isEmpty()) 0 else (discountedSubtotalMad / 10).coerceAtLeast(1)

    val shippingThresholdMad: Int get() = 1200

    val shippingMad: Int
        get() = if (cartLines.isEmpty() || discountedSubtotalMad >= shippingThresholdMad) 0 else 45

    val totalMad: Int get() = discountedSubtotalMad + shippingMad

    val freeShippingProgress: Float
        get() = (discountedSubtotalMad.toFloat() / shippingThresholdMad.toFloat()).coerceIn(0f, 1f)

    val wishlistPerfumes: List<Perfume>
        get() = orderedWishlistIds.mapNotNull { id -> perfumes.firstOrNull { it.id == id } }

    fun countForCategory(category: PerfumeCategory): Int {
        return if (category == PerfumeCategory.ALL) perfumes.size
        else perfumes.count { category in it.categories }
    }
}

private data class FilterState(
    val searchQuery: String = "",
    val selectedCategory: PerfumeCategory = PerfumeCategory.ALL,
    val selectedFamily: FragranceFamily = FragranceFamily.ALL,
    val selectedAgeGroup: AgeGroup = AgeGroup.ALL,
    val sortOption: SortOption = SortOption.FEATURED,
    val promoCodeInput: String = "",
    val appliedPromoCode: String? = null,
    val loyaltyDiscountApplied: Boolean = false,
    val lastPlacedOrder: OrderEntity? = null,
    val quizRequest: PerfumeFinderRequest = PerfumeFinderRequest(),
    val perfumeFinderState: PerfumeFinderUiState = PerfumeFinderUiState.Idle
)

private const val TAG = "LousinViewModel"

class LousinViewModel(
    private val repository: LousinRepository,
    private val perfumeFinderService: PerfumeFinderAiService = FirebaseAiPerfumeFinderService()
) : ViewModel() {

    private val filterState = MutableStateFlow(FilterState())
    private var perfumeFinderJob: Job? = null

    private val _events = MutableSharedFlow<LousinUiEvent>()
    val events: SharedFlow<LousinUiEvent> = _events.asSharedFlow()

    val uiState: StateFlow<LousinUiState> = combine(
        filterState,
        repository.wishlistIdsOrdered,
        repository.cartItems,
        repository.orders,
        repository.atelierPrefs
    ) { filter, orderedWishlist, cartEntities, orders, prefs ->
        val filtered = repository.allPerfumes
            .filter { perfume ->
                val matchesCategory = filter.selectedCategory == PerfumeCategory.ALL ||
                    filter.selectedCategory in perfume.categories
                val matchesFamily = filter.selectedFamily == FragranceFamily.ALL ||
                    perfume.family == filter.selectedFamily
                val matchesAge = filter.selectedAgeGroup == AgeGroup.ALL ||
                    perfume.ageGroup == filter.selectedAgeGroup
                val q = filter.searchQuery.trim()
                val matchesQuery = q.isEmpty() ||
                    perfume.arabicName.contains(q, ignoreCase = true) ||
                    perfume.latinName.contains(q, ignoreCase = true) ||
                    perfume.subtitleAr.contains(q, ignoreCase = true) ||
                    perfume.ageGroup.labelAr.contains(q, ignoreCase = true) ||
                    perfume.categories.any {
                        it.labelAr.contains(q, ignoreCase = true) ||
                            it.labelEn.contains(q, ignoreCase = true)
                    } ||
                    perfume.topNotes.any { it.contains(q, ignoreCase = true) } ||
                    perfume.heartNotes.any { it.contains(q, ignoreCase = true) } ||
                    perfume.baseNotes.any { it.contains(q, ignoreCase = true) }
                matchesCategory && matchesFamily && matchesAge && matchesQuery
            }
            .let { list ->
                when (filter.sortOption) {
                    SortOption.FEATURED -> list.sortedByDescending { it.isFeatured }
                    SortOption.TOP_RATED -> list.sortedByDescending { it.rating }
                    SortOption.PRICE_LOW_TO_HIGH -> list.sortedBy { it.basePriceMad }
                    SortOption.PRICE_HIGH_TO_LOW -> list.sortedByDescending { it.basePriceMad }
                }
            }

        val cartDisplays = cartEntities.mapNotNull { entity ->
            repository.getPerfumeById(entity.perfumeId)?.let { perfume ->
                CartLineDisplay(entity = entity, perfume = perfume)
            }
        }

        LousinUiState(
            perfumes = repository.allPerfumes,
            filteredPerfumes = filtered,
            searchQuery = filter.searchQuery,
            selectedCategory = filter.selectedCategory,
            selectedFamily = filter.selectedFamily,
            selectedAgeGroup = filter.selectedAgeGroup,
            sortOption = filter.sortOption,
            orderedWishlistIds = orderedWishlist,
            wishlistIds = orderedWishlist.toSet(),
            cartLines = cartDisplays,
            orders = orders,
            promoCodeInput = filter.promoCodeInput,
            appliedPromoCode = filter.appliedPromoCode,
            loyaltyPoints = prefs.loyaltyPoints,
            loyaltyDiscountApplied = filter.loyaltyDiscountApplied && prefs.loyaltyPoints >= AtelierPrefsState.LOYALTY_TARGET_POINTS,
            isDarkTheme = prefs.isDarkTheme,
            savedCustomerName = prefs.savedName,
            savedCustomerPhone = prefs.savedPhone,
            savedCustomerCity = prefs.savedCity,
            lastPlacedOrder = filter.lastPlacedOrder,
            quizRequest = filter.quizRequest,
            perfumeFinderState = filter.perfumeFinderState
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = LousinUiState()
    )

    fun updateSearchQuery(query: String) {
        filterState.value = filterState.value.copy(searchQuery = query)
    }

    fun selectCategory(category: PerfumeCategory) {
        filterState.value = filterState.value.copy(selectedCategory = category)
    }

    fun selectFamily(family: FragranceFamily) {
        filterState.value = filterState.value.copy(selectedFamily = family)
    }

    fun selectAgeGroup(ageGroup: AgeGroup) {
        filterState.value = filterState.value.copy(selectedAgeGroup = ageGroup)
    }

    fun resetFilters() {
        filterState.value = filterState.value.copy(
            searchQuery = "",
            selectedCategory = PerfumeCategory.ALL,
            selectedFamily = FragranceFamily.ALL,
            selectedAgeGroup = AgeGroup.ALL
        )
    }

    fun selectSortOption(option: SortOption) {
        filterState.value = filterState.value.copy(sortOption = option)
    }

    fun toggleWishlist(perfume: Perfume) {
        viewModelScope.launch {
            val saved = repository.toggleWishlist(perfume.id)
            _events.emit(
                LousinUiEvent(
                    message = if (saved) "تم حفظ ${perfume.arabicName} في المفضلة"
                    else "تمت إزالة ${perfume.arabicName} من المفضلة",
                    actionType = if (saved) SnackbarActionType.VIEW_WISHLIST else null
                )
            )
        }
    }

    fun clearWishlist() {
        viewModelScope.launch {
            repository.clearWishlist()
            _events.emit(LousinUiEvent("تم مسح قائمة المفضلة"))
        }
    }

    fun addAllWishlistToCart() {
        val items = uiState.value.wishlistPerfumes
        if (items.isEmpty()) return
        viewModelScope.launch {
            items.forEach { perfume ->
                repository.addToCart(
                    perfume = perfume,
                    size = BottleSize.ML_100,
                    quantity = 1,
                    giftWrap = false,
                    engravingText = ""
                )
            }
            _events.emit(
                LousinUiEvent(
                    message = "تمت إضافة ${items.size} عطور من المفضلة إلى الحقيبة",
                    actionType = SnackbarActionType.VIEW_CART
                )
            )
        }
    }

    fun addToCart(
        perfume: Perfume,
        size: BottleSize = BottleSize.ML_100,
        quantity: Int = 1,
        giftWrap: Boolean = false,
        engravingText: String = ""
    ) {
        viewModelScope.launch {
            repository.addToCart(
                perfume = perfume,
                size = size,
                quantity = quantity,
                giftWrap = giftWrap,
                engravingText = engravingText
            )
            _events.emit(
                LousinUiEvent(
                    message = "تمت إضافة ${perfume.arabicName} (${size.label}) إلى الحقيبة",
                    actionType = SnackbarActionType.VIEW_CART
                )
            )
        }
    }

    fun updateCartQuantity(item: CartItemEntity, delta: Int) {
        viewModelScope.launch {
            repository.updateCartQuantity(item, item.quantity + delta)
        }
    }

    fun toggleCartItemGiftWrap(item: CartItemEntity) {
        viewModelScope.launch {
            repository.toggleCartItemGiftWrap(item)
        }
    }

    fun removeCartItem(item: CartItemEntity) {
        viewModelScope.launch {
            repository.removeCartItem(item.id)
            _events.emit(LousinUiEvent("تم حذف العطر من الحقيبة"))
        }
    }

    fun clearCart() {
        viewModelScope.launch {
            repository.clearCart()
            filterState.value = filterState.value.copy(appliedPromoCode = null, promoCodeInput = "")
            _events.emit(LousinUiEvent("تم إفراغ حقيبة التسوق"))
        }
    }

    fun updatePromoCodeInput(input: String) {
        filterState.value = filterState.value.copy(promoCodeInput = input)
    }

    fun applyPromoCode() {
        val code = filterState.value.promoCodeInput.trim().uppercase()
        viewModelScope.launch {
            if (code == "LOUSIN10") {
                filterState.value = filterState.value.copy(
                    appliedPromoCode = "LOUSIN10",
                    promoCodeInput = "LOUSIN10"
                )
                _events.emit(LousinUiEvent("تم تفعيل رمز الامتياز LOUSIN10 (خصم 10%)"))
            } else {
                _events.emit(LousinUiEvent("الرمز غير صالح — جرّب LOUSIN10 للحصول على خصم 10%"))
            }
        }
    }

    fun clearPromoCode() {
        filterState.value = filterState.value.copy(appliedPromoCode = null, promoCodeInput = "")
    }

    fun toggleLoyaltyDiscount() {
        val current = uiState.value
        viewModelScope.launch {
            if (!current.canRedeemLoyaltyDiscount) {
                _events.emit(
                    LousinUiEvent(
                        "يتبقى ${current.pointsRemainingForDiscount} نقطة لتفعيل خصم الولاء 15%"
                    )
                )
                return@launch
            }
            val next = !filterState.value.loyaltyDiscountApplied
            filterState.value = filterState.value.copy(loyaltyDiscountApplied = next)
            _events.emit(
                LousinUiEvent(
                    if (next) "تم تفعيل خصم الولاء 15% (-200 نقطة عند التأكيد)"
                    else "تم إلغاء تطبيق خصم الولاء"
                )
            )
        }
    }

    fun placeOrder(
        customerName: String,
        phone: String,
        city: String,
        address: String,
        paymentMethod: String
    ) {
        val snapshot = uiState.value
        if (snapshot.cartLines.isEmpty()) return

        val summary = snapshot.cartLines.joinToString(" • ") { line ->
            val giftNote = if (line.entity.giftWrap) " [تغليف هدية]" else ""
            val engraveNote = if (line.entity.engravingText.isNotBlank()) " [نقش: ${line.entity.engravingText}]" else ""
            "${line.perfume.arabicName} (${line.entity.sizeMl}مل × ${line.entity.quantity})$giftNote$engraveNote"
        }

        val redeem = snapshot.loyaltyDiscountApplied && snapshot.canRedeemLoyaltyDiscount
        val earned = snapshot.estimatedBagPoints

        viewModelScope.launch {
            val createdOrder = repository.placeOrder(
                customerName = customerName,
                phone = phone,
                city = city,
                address = address,
                paymentMethod = paymentMethod,
                itemsSummary = summary,
                totalMad = snapshot.totalMad,
                redeemLoyaltyDiscount = redeem
            )
            filterState.value = filterState.value.copy(
                appliedPromoCode = null,
                promoCodeInput = "",
                loyaltyDiscountApplied = false,
                lastPlacedOrder = createdOrder
            )
            _events.emit(LousinUiEvent("تم تأكيد طلبك ${createdOrder.orderNumber} (+$earned نقطة ولاء)"))
        }
    }

    fun dismissLastPlacedOrder() {
        filterState.value = filterState.value.copy(lastPlacedOrder = null)
    }

    fun toggleDarkTheme() {
        viewModelScope.launch {
            repository.setDarkTheme(!uiState.value.isDarkTheme)
        }
    }

    fun getPerfumeById(id: String): Perfume? = repository.getPerfumeById(id)

    fun toggleQuizScentProfile(profile: ScentProfileOption) {
        val current = filterState.value.quizRequest.scentProfiles
        val next = if (profile in current) {
            if (current.size > 1) current - profile else current
        } else {
            current + profile
        }
        filterState.value = filterState.value.copy(
            quizRequest = filterState.value.quizRequest.copy(scentProfiles = next)
        )
    }

    fun selectQuizOccasion(occasion: QuizOccasionOption) {
        filterState.value = filterState.value.copy(
            quizRequest = filterState.value.quizRequest.copy(occasion = occasion)
        )
    }

    fun selectQuizAgeGroup(ageGroup: AgeGroup) {
        filterState.value = filterState.value.copy(
            quizRequest = filterState.value.quizRequest.copy(ageGroup = ageGroup)
        )
    }

    fun selectQuizIntensity(intensity: QuizIntensityOption) {
        filterState.value = filterState.value.copy(
            quizRequest = filterState.value.quizRequest.copy(intensity = intensity)
        )
    }

    fun updateQuizPersonalNote(note: String) {
        filterState.value = filterState.value.copy(
            quizRequest = filterState.value.quizRequest.copy(personalNote = note)
        )
    }

    fun resetPerfumeFinder() {
        perfumeFinderJob?.cancel()
        perfumeFinderJob = null
        filterState.value = filterState.value.copy(
            perfumeFinderState = PerfumeFinderUiState.Idle
        )
    }

    fun submitPerfumeFinderQuiz() {
        val requestSnapshot = filterState.value.quizRequest
        perfumeFinderJob?.cancel()
        perfumeFinderJob = viewModelScope.launch {
            filterState.value = filterState.value.copy(
                perfumeFinderState = PerfumeFinderUiState.Loading
            )
            try {
                val result = perfumeFinderService.findRecommendations(requestSnapshot)
                filterState.value = filterState.value.copy(
                    perfumeFinderState = PerfumeFinderUiState.Success(result)
                )
            } catch (e: TimeoutCancellationException) {
                Log.e(TAG, "AI Perfume Finder timed out", e)
                filterState.value = filterState.value.copy(
                    perfumeFinderState = PerfumeFinderUiState.Error(
                        "استغرق تحليل الذكاء الاصطناعي وقتاً أطول من المعتاد. يرجى المحاولة مرة أخرى."
                    )
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(TAG, "AI Perfume Finder generation failed", e)
                filterState.value = filterState.value.copy(
                    perfumeFinderState = PerfumeFinderUiState.Error(
                        e.localizedMessage ?: "تعذر الاتصال بخبير العطور الذكي. يرجى المحاولة مجدداً."
                    )
                )
            }
        }
    }

    fun matchPerfumeForQuiz(moodIndex: Int, occasionIndex: Int): Perfume {
        val targetId = when (moodIndex) {
            0 -> if (occasionIndex == 0) "oud_al_qasr" else "bois_doree"
            1 -> if (occasionIndex == 0) "ambre_velours" else "safran_imperial"
            2 -> if (occasionIndex == 0) "rose_de_damas" else "musc_blanc"
            else -> if (occasionIndex == 0) "cuir_noir" else "neroli_atlas"
        }
        return repository.getPerfumeById(targetId) ?: repository.allPerfumes.first()
    }

    class Factory(
        private val repository: LousinRepository,
        private val perfumeFinderService: PerfumeFinderAiService = FirebaseAiPerfumeFinderService()
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return LousinViewModel(repository, perfumeFinderService) as T
        }
    }
}
