package com.example.util

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.example.model.Perfume

object ShareHelper {
    const val SHARED_APP_URL = "https://wa.me/${WhatsAppHelper.INTL_PHONE}"
    const val CREATOR_NAME = "Hassan El ouafi"

    fun buildStorePromoPost(appUrl: String = SHARED_APP_URL): String {
        return """
            ✨ اكتشفوا متجر لوسان للعطور الفاخرة — LOUSIN ✨
            عطور شرقية وفرنسية لجميع الفئات العمرية (الأطفال، الشباب، الكبار، والكلاسيكية) بالصور والفيديو.
            📍 المحل متواجد في: حي الأحباس، مراكش
            🚚 التوصيل متوفر في جميع مدن المغرب
            📱 لمعرفة الأثمنة والطلب عبر واتساب: ${WhatsAppHelper.DISPLAY_PHONE}
            👤 $CREATOR_NAME
            🔗 تواصل واطلب مباشرة: $appUrl
        """.trimIndent()
    }

    fun shareStore(context: Context): Boolean {
        val text = buildStorePromoPost()
        return launchShareChooser(
            context = context,
            subject = "متجر لوسان للعطور الفاخرة · LOUSIN",
            text = text
        )
    }

    fun sharePerfume(context: Context, perfume: Perfume): Boolean {
        val text = """
            ✨ ${perfume.arabicName} (${perfume.latinName}) من دار LOUSIN ✨
            • الفئة العمرية: ${perfume.ageGroup.labelAr} (${perfume.ageGroup.rangeAr})
            • النوتات: ${(perfume.topNotes + perfume.heartNotes).take(4).joinToString("، ")}
            📍 حي الأحباس، مراكش · توصيل لجميع مدن المغرب
            📱 لمعرفة الثمن والطلب عبر واتساب: ${WhatsAppHelper.DISPLAY_PHONE}
            🔗 تواصل واطلب مباشرة: $SHARED_APP_URL
        """.trimIndent()
        return launchShareChooser(
            context = context,
            subject = "${perfume.arabicName} — LOUSIN",
            text = text
        )
    }

    fun openPlatformForShare(context: Context, packageName: String, fallbackUrl: String): Boolean {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
        return try {
            if (launchIntent != null) {
                launchIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launchIntent)
            } else {
                val webIntent = Intent(Intent.ACTION_VIEW, Uri.parse(fallbackUrl)).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(webIntent)
            }
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun launchShareChooser(context: Context, subject: String, text: String): Boolean {
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(sendIntent, "مشاركة متجر لوسان").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return try {
            context.startActivity(chooser)
            true
        } catch (_: Exception) {
            false
        }
    }
}
