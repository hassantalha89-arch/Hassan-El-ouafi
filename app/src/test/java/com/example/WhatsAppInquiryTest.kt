package com.example

import android.app.Application
import android.content.Intent
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.LousinCatalog
import com.example.model.BottleSize
import com.example.ui.screens.PerfumeDetailScreen
import com.example.ui.theme.LousinTheme
import com.example.util.WhatsAppHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WhatsAppInquiryTest {

    @get:Rule
    val composeRule = createComposeRule()

    @Test
    fun `buildPerfumeInquiryMessage excludes price information and formats template`() {
        val oud = LousinCatalog.getById("oud_al_qasr")!!
        val message = WhatsAppHelper.buildPerfumeInquiryMessage(
            perfume = oud,
            size = BottleSize.ML_200,
            quantity = 2,
            giftWrap = true,
            engravingText = "Hassan"
        )

        assertTrue(message.contains(oud.arabicName))
        assertTrue(message.contains(oud.latinName))
        assertTrue(message.contains(BottleSize.ML_200.label))
        assertTrue(message.contains("Hassan"))
        assertFalse(message.contains("د.م."))
        assertFalse(message.contains("MAD"))
        assertFalse(message.contains(oud.basePriceMad.toString()))
        assertFalse(message.contains(oud.priceForSize(BottleSize.ML_200).toString()))
    }

    @Test
    fun `buildWhatsAppIntent targets Lousin WhatsApp number without price`() {
        val rose = LousinCatalog.getById("rose_de_damas")!!
        val msg = WhatsAppHelper.buildPerfumeInquiryMessage(rose)
        val intent = WhatsAppHelper.buildWhatsAppIntent(msg)

        assertEquals(Intent.ACTION_VIEW, intent.action)
        val dataString = intent.dataString.orEmpty()
        assertTrue(dataString.startsWith("https://wa.me/${WhatsAppHelper.INTL_PHONE}?text="))
        assertFalse(dataString.contains(rose.basePriceMad.toString()))
    }

    @Test
    fun `detail screen WhatsApp FAB launches Intent with price-excluded message`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val oud = LousinCatalog.getById("oud_al_qasr")!!

        composeRule.setContent {
            LousinTheme {
                PerfumeDetailScreen(
                    perfume = oud,
                    isWishlisted = false,
                    cartCount = 0,
                    onBack = {},
                    onOpenBag = {},
                    onToggleWishlist = {},
                    onAddToBag = { _, _, _, _ -> },
                    onShowMessage = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("detail_whatsapp_fab")
            .assertIsDisplayed()
            .performClick()

        val startedIntent = Shadows.shadowOf(app).nextStartedActivity
        assertNotNull(startedIntent)
        assertEquals(Intent.ACTION_VIEW, startedIntent.action)
        val uriText = startedIntent.data?.getQueryParameter("text").orEmpty()
        assertTrue(uriText.contains(oud.arabicName))
        assertFalse(uriText.contains("د.م."))
        assertFalse(uriText.contains(oud.basePriceMad.toString()))
    }
}
