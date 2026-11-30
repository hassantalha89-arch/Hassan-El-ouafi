package com.example.data

import com.example.data.local.CartDao
import com.example.data.local.CartItemEntity
import com.example.data.local.OrderDao
import com.example.data.local.OrderEntity
import com.example.data.local.WishlistDao
import com.example.data.local.WishlistEntity
import com.example.model.BottleSize
import com.example.model.Perfume
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class LousinRepository(
    private val cartDao: CartDao,
    private val wishlistDao: WishlistDao,
    private val orderDao: OrderDao,
    private val atelierPreferences: AtelierPreferences
) {
    val allPerfumes: List<Perfume> = LousinCatalog.perfumes

    val cartItems: Flow<List<CartItemEntity>> = cartDao.observeCartItems()

    val wishlistIdsOrdered: Flow<List<String>> = wishlistDao.observeWishlist()
        .map { list -> list.map { it.perfumeId } }

    val wishlistIds: Flow<Set<String>> = wishlistIdsOrdered
        .map { it.toSet() }

    val orders: Flow<List<OrderEntity>> = orderDao.observeOrders()

    val atelierPrefs: Flow<AtelierPrefsState> = atelierPreferences.prefsFlow

    fun getPerfumeById(id: String): Perfume? = LousinCatalog.getById(id)

    suspend fun addToCart(
        perfume: Perfume,
        size: BottleSize,
        quantity: Int,
        giftWrap: Boolean,
        engravingText: String
    ) {
        val cleanEngraving = engravingText.trim()
        val unitPrice = perfume.priceForSize(size)
        val existing = cartDao.findMatchingItem(
            perfumeId = perfume.id,
            sizeMl = size.ml,
            giftWrap = giftWrap,
            engravingText = cleanEngraving
        )
        if (existing != null) {
            cartDao.update(existing.copy(quantity = existing.quantity + quantity))
        } else {
            cartDao.insert(
                CartItemEntity(
                    perfumeId = perfume.id,
                    sizeMl = size.ml,
                    quantity = quantity,
                    giftWrap = giftWrap,
                    engravingText = cleanEngraving,
                    unitPriceMad = unitPrice
                )
            )
        }
    }

    suspend fun updateCartQuantity(item: CartItemEntity, newQuantity: Int) {
        if (newQuantity <= 0) {
            cartDao.deleteById(item.id)
        } else {
            cartDao.update(item.copy(quantity = newQuantity))
        }
    }

    suspend fun removeCartItem(id: Int) {
        cartDao.deleteById(id)
    }

    suspend fun toggleCartItemGiftWrap(item: CartItemEntity) {
        cartDao.update(item.copy(giftWrap = !item.giftWrap))
    }

    suspend fun clearCart() {
        cartDao.clearCart()
    }

    suspend fun toggleWishlist(perfumeId: String): Boolean {
        val currentlySaved = wishlistDao.isSaved(perfumeId)
        return if (currentlySaved) {
            wishlistDao.deleteByPerfumeId(perfumeId)
            false
        } else {
            wishlistDao.insert(WishlistEntity(perfumeId = perfumeId))
            true
        }
    }

    suspend fun clearWishlist() {
        wishlistDao.clearWishlist()
    }

    suspend fun placeOrder(
        customerName: String,
        phone: String,
        city: String,
        address: String,
        paymentMethod: String,
        itemsSummary: String,
        totalMad: Int,
        redeemLoyaltyDiscount: Boolean = false
    ): OrderEntity {
        val suffix = (1000..9999).random()
        val order = OrderEntity(
            orderNumber = "LSN-$suffix",
            customerName = customerName.trim(),
            phone = phone.trim(),
            city = city.trim(),
            address = address.trim(),
            paymentMethod = paymentMethod,
            itemsSummary = itemsSummary,
            totalMad = totalMad,
            status = "قيد التجهيز في الأتيلييه"
        )
        orderDao.insert(order)
        cartDao.clearCart()
        atelierPreferences.saveCustomerProfile(customerName.trim(), phone.trim(), city.trim())
        val spent = if (redeemLoyaltyDiscount) AtelierPrefsState.LOYALTY_TARGET_POINTS else 0
        val earned = (totalMad / 10).coerceAtLeast(1)
        atelierPreferences.updateLoyaltyPointsAfterOrder(spentPoints = spent, earnedPoints = earned)
        return order
    }

    suspend fun setDarkTheme(enabled: Boolean) {
        atelierPreferences.setDarkTheme(enabled)
    }
}
