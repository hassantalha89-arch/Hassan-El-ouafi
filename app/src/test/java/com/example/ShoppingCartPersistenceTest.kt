package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AtelierPreferences
import com.example.data.LousinCatalog
import com.example.data.LousinRepository
import com.example.data.local.LousinDatabase
import com.example.model.BottleSize
import com.example.ui.CartLineDisplay
import com.example.util.WhatsAppHelper
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ShoppingCartPersistenceTest {

    private lateinit var database: LousinDatabase
    private lateinit var repository: LousinRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, LousinDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = LousinRepository(
            cartDao = database.cartDao(),
            wishlistDao = database.wishlistDao(),
            orderDao = database.orderDao(),
            atelierPreferences = AtelierPreferences(context)
        )
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun `adding identical perfume increments quantity and persists across queries`() = runTest {
        val oud = LousinCatalog.getById("oud_al_qasr")!!

        repository.addToCart(
            perfume = oud,
            size = BottleSize.ML_100,
            quantity = 1,
            giftWrap = true,
            engravingText = "Lousin"
        )
        repository.addToCart(
            perfume = oud,
            size = BottleSize.ML_100,
            quantity = 2,
            giftWrap = true,
            engravingText = "Lousin"
        )

        val items = repository.cartItems.first()
        assertEquals(1, items.size)
        assertEquals(3, items.first().quantity)
        assertEquals(100, items.first().sizeMl)
        assertTrue(items.first().giftWrap)
        assertEquals("Lousin", items.first().engravingText)
    }

    @Test
    fun `cart persists distinct configurations and formats WhatsApp summary`() = runTest {
        val oud = LousinCatalog.getById("oud_al_qasr")!!
        val kids = LousinCatalog.getById("petit_nuage")!!

        repository.addToCart(oud, BottleSize.ML_100, quantity = 1, giftWrap = false, engravingText = "")
        repository.addToCart(kids, BottleSize.ML_50, quantity = 2, giftWrap = true, engravingText = "Adam")

        // Recreate repository instance against the same DB to verify persistence
        val context = ApplicationProvider.getApplicationContext<Context>()
        val reopenedRepo = LousinRepository(
            cartDao = database.cartDao(),
            wishlistDao = database.wishlistDao(),
            orderDao = database.orderDao(),
            atelierPreferences = AtelierPreferences(context)
        )

        val persisted = reopenedRepo.cartItems.first()
        assertEquals(2, persisted.size)

        val lines = persisted.map { entity ->
            CartLineDisplay(entity = entity, perfume = LousinCatalog.getById(entity.perfumeId)!!)
        }
        val total = lines.sumOf { it.lineSubtotalMad }

        val whatsAppMessage = WhatsAppHelper.formatBagOrderMessage(
            cartLines = lines,
            totalMad = total,
            customerName = "حسن",
            city = "مراكش",
            promoCode = "LOUSIN10"
        )

        assertTrue(whatsAppMessage.contains("عود القصر الملكي"))
        assertTrue(whatsAppMessage.contains("سحابة صغيرة للأطفال"))
        assertTrue(whatsAppMessage.contains("نقش: Adam"))
        assertTrue(whatsAppMessage.contains("مراكش"))
        assertTrue(whatsAppMessage.contains("LOUSIN10"))
    }

    @Test
    fun `clearCart removes all persisted items`() = runTest {
        val rose = LousinCatalog.getById("rose_de_damas")!!
        repository.addToCart(rose, BottleSize.ML_100, quantity = 1, giftWrap = false, engravingText = "")
        assertEquals(1, repository.cartItems.first().size)

        repository.clearCart()
        assertTrue(repository.cartItems.first().isEmpty())
    }
}
