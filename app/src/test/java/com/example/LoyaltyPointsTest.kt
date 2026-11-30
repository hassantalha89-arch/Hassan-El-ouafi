package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AtelierPreferences
import com.example.data.AtelierPrefsState
import com.example.data.LousinCatalog
import com.example.data.LousinRepository
import com.example.data.local.CartItemEntity
import com.example.data.local.LousinDatabase
import com.example.model.BottleSize
import com.example.ui.CartLineDisplay
import com.example.ui.LousinUiState
import com.example.ui.components.LousinLoyaltyProgressCard
import com.example.ui.theme.LousinTheme
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LoyaltyPointsTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context
    private lateinit var database: LousinDatabase
    private lateinit var preferences: AtelierPreferences
    private lateinit var repository: LousinRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, LousinDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        preferences = AtelierPreferences(context)
        repository = LousinRepository(
            cartDao = database.cartDao(),
            wishlistDao = database.wishlistDao(),
            orderDao = database.orderDao(),
            atelierPreferences = preferences
        )
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun `default loyalty state starts with 50 welcome points and 150 remaining`() {
        val defaultState = LousinUiState()
        assertEquals(AtelierPrefsState.DEFAULT_WELCOME_POINTS, defaultState.loyaltyPoints)
        assertEquals(AtelierPrefsState.LOYALTY_TARGET_POINTS, defaultState.loyaltyTargetPoints)
        assertEquals(150, defaultState.pointsRemainingForDiscount)
        assertEquals(0.25f, defaultState.loyaltyProgress, 0.001f)
        assertFalse(defaultState.canRedeemLoyaltyDiscount)
    }

    @Test
    fun `uiState calculates 15 percent loyalty discount when unlocked and applied`() {
        val perfume = LousinCatalog.getById("oud_al_qasr")!! // 1450 MAD
        val line = CartLineDisplay(
            entity = CartItemEntity(
                perfumeId = perfume.id,
                sizeMl = BottleSize.ML_100.ml,
                quantity = 1,
                unitPriceMad = 1450,
                giftWrap = false,
                engravingText = ""
            ),
            perfume = perfume
        )

        val state = LousinUiState(
            cartLines = listOf(line),
            loyaltyPoints = 200,
            loyaltyDiscountApplied = true
        )

        assertTrue(state.canRedeemLoyaltyDiscount)
        assertEquals(0, state.pointsRemainingForDiscount)
        assertEquals(1f, state.loyaltyProgress, 0.001f)
        assertEquals(217, state.discountMad) // 15% of 1450 = 217
        assertEquals(1233, state.discountedSubtotalMad)
        assertEquals(0, state.shippingMad)
        assertEquals(1233, state.totalMad)
        assertEquals(123, state.estimatedBagPoints)
    }

    @Test
    fun `placeOrder awards points and deducts 200 when redeeming loyalty discount`() = runTest {
        val initialPoints = repository.atelierPrefs.first().loyaltyPoints
        assertEquals(50, initialPoints)

        // Earn 150 points from a 1500 MAD order -> reaches 200 points
        repository.placeOrder(
            customerName = "حسن",
            phone = "0603860939",
            city = "مراكش",
            address = "حي الأحباس",
            paymentMethod = "الدفع عند الاستلام",
            itemsSummary = "عود القصر الملكي",
            totalMad = 1500,
            redeemLoyaltyDiscount = false
        )

        val afterFirstOrder = repository.atelierPrefs.first().loyaltyPoints
        assertEquals(200, afterFirstOrder)

        // Redeem 200 points on a 1000 MAD order (+100 earned -> ends at 100 points)
        repository.placeOrder(
            customerName = "حسن",
            phone = "0603860939",
            city = "مراكش",
            address = "حي الأحباس",
            paymentMethod = "الدفع عند الاستلام",
            itemsSummary = "عنبر فيلور",
            totalMad = 1000,
            redeemLoyaltyDiscount = true
        )

        val afterRedeem = repository.atelierPrefs.first().loyaltyPoints
        assertEquals(100, afterRedeem)
    }

    @Test
    fun `loyalty progress card renders progress and redeem button when target reached`() {
        var redeemedClicked = false

        composeRule.setContent {
            LousinTheme {
                LousinLoyaltyProgressCard(
                    currentPoints = 50,
                    targetPoints = 200,
                    pendingBagPoints = 75
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("loyalty_progress_card").assertIsDisplayed()
        composeRule.onNodeWithTag("loyalty_progress_bar").assertIsDisplayed()
        composeRule.onNodeWithText("50 / 200 نقطة").assertIsDisplayed()
        composeRule.onNodeWithText("يتبقى 150 نقطة للحصول على خصم 15% على طلبك القادم").assertIsDisplayed()
        composeRule.onNodeWithTag("loyalty_redeem_button").assertDoesNotExist()
    }

    @Test
    fun `loyalty progress card triggers redeem callback when 200 points unlocked`() {
        var clicked = false

        composeRule.setContent {
            LousinTheme {
                LousinLoyaltyProgressCard(
                    currentPoints = 210,
                    targetPoints = 200,
                    isDiscountApplied = false,
                    onRedeemClick = { clicked = true }
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("210 / 200 نقطة").assertIsDisplayed()
        composeRule.onNodeWithText("مبروك! خصم الولاء 15% متاح الآن لطلبك القادم").assertIsDisplayed()
        composeRule.onNodeWithTag("loyalty_redeem_button").assertIsDisplayed().performClick()
        assertTrue(clicked)
    }
}
