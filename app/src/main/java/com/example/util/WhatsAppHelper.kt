package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.model.BottleSize
import com.example.model.Perfume
import com.example.ui.CartLineDisplay

object WhatsAppHelper {
    const val DISPLAY_PHONE = "0603860939"
    const val INTL_PHONE = "212603860939"

    fun openGeneralChat(context: Context): Boolean {
        val message = "السلام عليكم متجر Lousin، أود الاستفسار عن أثمنة وتشكيلة العطور الفاخرة."
        return launchWhatsApp(context, message)
    }

    fun buildPerfumeInquiryMessage(
        perfume: Perfume,
        size: BottleSize = BottleSize.ML_100,
        quantity: Int = 1,
        giftWrap: Boolean = false,
        engravingText: String = ""
    ): String {
        val giftText = if (giftWrap) "\n• تغليف هدية مخملي: نعم" else ""
        val engraveText = if (engravingText.isNotBlank()) "\n• نقش مخصص: $engravingText" else ""
        return """
            السلام عليكم متجر Lousin، أود الاستفسار عن هذا العطر وطلب معرفة تفاصيله عبر واتساب:
            • العطر: ${perfume.arabicName} (${perfume.latinName})
            • الفئة العمرية: ${perfume.ageGroup.labelAr} (${perfume.ageGroup.rangeAr})
            • الحجم: ${size.label}
            • الكمية: $quantity$giftText$engraveText
            • الفرع: حي الأحباس، مراكش — التوصيل لجميع مدن المغرب.
        """.trimIndent()
    }

    fun handleWhatsAppInquiry(
        context: Context,
        perfume: Perfume,
        size: BottleSize = BottleSize.ML_100,
        quantity: Int = 1,
        giftWrap: Boolean = false,
        engravingText: String = ""
    ): Boolean {
        val message = buildPerfumeInquiryMessage(
            perfume = perfume,
            size = size,
            quantity = quantity,
            giftWrap = giftWrap,
            engravingText = engravingText
        )
        return launchWhatsApp(context, message)
    }

    fun orderPerfumeViaWhatsApp(
        context: Context,
        perfume: Perfume,
        size: BottleSize,
        quantity: Int,
        giftWrap: Boolean,
        engravingText: String
    ): Boolean = handleWhatsAppInquiry(
        context = context,
        perfume = perfume,
        size = size,
        quantity = quantity,
        giftWrap = giftWrap,
        engravingText = engravingText
    )

    fun formatBagOrderMessage(
        cartLines: List<CartLineDisplay>,
        totalMad: Int = 0,
        customerName: String = "",
        city: String = "",
        promoCode: String? = null
    ): String {
        val itemsText = cartLines.joinToString("\n") { line ->
            val gift = if (line.entity.giftWrap) " + تغليف هدية" else ""
            val engrave = if (line.entity.engravingText.isNotBlank()) " + نقش: ${line.entity.engravingText}" else ""
            "- ${line.perfume.arabicName} (${line.perfume.latinName}) | ${line.entity.sizeMl}مل × ${line.entity.quantity}$gift$engrave"
        }
        val customerHeader = buildString {
            if (customerName.isNotBlank()) append("الاسم: $customerName\n")
            if (city.isNotBlank()) append("المدينة: $city\n")
        }
        val promoLine = if (!promoCode.isNullOrBlank()) "\nكود الامتياز: $promoCode" else ""
        return buildString {
            append("السلام عليكم متجر Lousin، أود معرفة الأثمنة وتأكيد طلبي عبر واتساب:\n")
            if (customerHeader.isNotBlank()) {
                append(customerHeader)
                append("\n")
            }
            append("تفاصيل العطور المختارة:\n")
            append(itemsText)
            append(promoLine)
            append("\n\nأرجو موافاتي بالأثمنة النهائية وتفاصيل التوصيل.")
        }
    }

    fun sendBagOrderViaWhatsApp(
        context: Context,
        cartLines: List<CartLineDisplay>,
        totalMad: Int = 0,
        customerName: String,
        city: String,
        promoCode: String? = null
    ): Boolean {
        val message = formatBagOrderMessage(
            cartLines = cartLines,
            totalMad = totalMad,
            customerName = customerName,
            city = city,
            promoCode = promoCode
        )
        return launchWhatsApp(context, message)
    }

    fun sendWishlistInquiryViaWhatsApp(
        context: Context,
        perfumes: List<Perfume>
    ): Boolean {
        val listText = perfumes.joinToString("\n") {
            "- ${it.arabicName} (${it.latinName})"
        }
        val message = """
            السلام عليكم متجر Lousin، هذه قائمة العطور المفضلة لدي وأود الاستفسار عن أثمنتها:
            $listText
        """.trimIndent()
        return launchWhatsApp(context, message)
    }

    fun buildWhatsAppIntent(message: String): Intent {
        val encoded = Uri.encode(message)
        val uri = Uri.parse("https://wa.me/$INTL_PHONE?text=$encoded")
        return Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    private fun launchWhatsApp(context: Context, message: String): Boolean {
        val intent = buildWhatsAppIntent(message)
        return try {
            context.startActivity(intent)
            true
        } catch (_: Exception) {
            false
        }
    }
}
