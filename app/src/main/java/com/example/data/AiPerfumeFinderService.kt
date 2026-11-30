package com.example.data

import android.util.Log
import com.example.model.AgeGroup
import com.example.model.Perfume
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.withTimeout
import org.json.JSONObject

private const val TAG = "AiPerfumeFinderService"
private const val PRIMARY_TIMEOUT_MS = 35_000L
private const val FALLBACK_TIMEOUT_MS = 25_000L

enum class ScentProfileOption(val labelAr: String, val labelEn: String) {
    FLORAL("زهري وورد", "Floral"),
    WOODY("خشبي وعود", "Woody & Oud"),
    CITRUS("حمضيات وانتعاش", "Citrus & Fresh"),
    AMBER_ORIENTAL("عنبر وشرقي", "Amber & Oriental"),
    SPICY("توابل وزعفران", "Spicy"),
    MUSK_LEATHER("مسك وجلود", "Musk & Leather"),
    SWEET_VANILLA("فانيليا وحلو", "Sweet & Vanilla")
}

enum class QuizOccasionOption(val labelAr: String, val labelEn: String) {
    DAILY("إطلالة يومية وعمل", "Daily & Work"),
    EVENING("سهرات ومناسبات كبرى", "Evening & Galas"),
    ROMANTIC("لحظات خاصة ورومانسية", "Romantic"),
    SUMMER("أيام الصيف والانتعاش", "Summer & Fresh"),
    GIFT("هدية فاخرة لشخص عزيز", "Luxury Gift")
}

enum class QuizIntensityOption(val labelAr: String, val labelEn: String) {
    SOFT("ناعم ولطيف", "Soft & Subtle"),
    BALANCED("متوازن وأنيق", "Balanced"),
    INTENSE("فواح وثابت جداً", "Bold & Long-Lasting")
}

data class PerfumeFinderRequest(
    val scentProfiles: Set<ScentProfileOption> = setOf(ScentProfileOption.WOODY),
    val occasion: QuizOccasionOption = QuizOccasionOption.EVENING,
    val ageGroup: AgeGroup = AgeGroup.ALL,
    val intensity: QuizIntensityOption = QuizIntensityOption.BALANCED,
    val personalNote: String = ""
)

data class AiRecommendedPerfume(
    val perfume: Perfume,
    val matchPercent: Int,
    val whyItFitsAr: String,
    val wearingTipAr: String
)

data class AiFinderResult(
    val olfactoryPersonaAr: String,
    val conciergeSummaryAr: String,
    val recommendations: List<AiRecommendedPerfume>
)

interface PerfumeFinderAiService {
    suspend fun findRecommendations(request: PerfumeFinderRequest): AiFinderResult
}

class FirebaseAiPerfumeFinderService : PerfumeFinderAiService {

    private val perfumeResponseSchema by lazy {
        val recommendationItemSchema = Schema.obj(
            properties = mapOf(
                "perfumeId" to Schema.enumeration(
                    values = LousinCatalog.perfumes.map { it.id },
                    description = "Exact ID of a matching perfume from the Lousin catalog"
                ),
                "matchPercent" to Schema.integer(
                    description = "Compatibility percentage from 78 to 99"
                ),
                "whyItFitsAr" to Schema.string(
                    description = "Concise 1-2 sentence Arabic explanation connecting user preferences with the perfume notes"
                ),
                "wearingTipAr" to Schema.string(
                    description = "Short practical Arabic tip on occasion, layering, or best time to wear it"
                )
            )
        )

        Schema.obj(
            properties = mapOf(
                "olfactoryPersonaAr" to Schema.string(
                    description = "Poetic Arabic title for the user's fragrance personality (3 to 6 words)"
                ),
                "conciergeSummaryAr" to Schema.string(
                    description = "Warm concise luxury perfumery summary in Arabic (1-2 sentences)"
                ),
                "recommendations" to Schema.array(
                    items = recommendationItemSchema,
                    description = "Top 3 ranked perfume matches from the Lousin catalog, highest match first"
                )
            )
        )
    }

    private val primaryModel: GenerativeModel by lazy {
        val config = generationConfig {
            responseMimeType = "application/json"
            responseSchema = perfumeResponseSchema
            maxOutputTokens = 1024
            thinkingConfig = thinkingConfig {
                thinkingLevel = ThinkingLevel.LOW
            }
        }

        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = config
        )
    }

    private val fastFallbackModel: GenerativeModel by lazy {
        val config = generationConfig {
            responseMimeType = "application/json"
            responseSchema = perfumeResponseSchema
            maxOutputTokens = 1024
            thinkingConfig = thinkingConfig {
                thinkingLevel = ThinkingLevel.MINIMAL
            }
        }

        Firebase.ai(backend = GenerativeBackend.googleAI()).generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = config
        )
    }

    override suspend fun findRecommendations(request: PerfumeFinderRequest): AiFinderResult {
        val prompt = buildPrompt(request)
        val rawJson = try {
            streamRecommendationJson(primaryModel, prompt, PRIMARY_TIMEOUT_MS)
        } catch (e: TimeoutCancellationException) {
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; retrying with gemini-3.5-flash-lite", e)
            streamRecommendationJson(fastFallbackModel, prompt, FALLBACK_TIMEOUT_MS)
        }
        return parseAiResponse(rawJson)
    }

    private suspend fun streamRecommendationJson(
        model: GenerativeModel,
        prompt: String,
        timeoutMs: Long
    ): String {
        val accumulated = StringBuilder()
        withTimeout(timeoutMs) {
            model.generateContentStream(prompt).collect { chunk ->
                chunk.text?.let { accumulated.append(it) }
            }
        }
        val result = accumulated.toString()
        if (result.isBlank()) {
            throw IllegalStateException("لم يُرجع الذكاء الاصطناعي أي توصية. يرجى المحاولة مجدداً.")
        }
        return result
    }

    internal fun buildPrompt(request: PerfumeFinderRequest): String {
        val catalogDescription = LousinCatalog.perfumes.joinToString("\n") { p ->
            "- id=${p.id} | nameAr=${p.arabicName} | nameEn=${p.latinName} | " +
                "family=${p.family.labelAr} | categories=${p.categories.joinToString(",") { it.labelEn }} | " +
                "ageGroup=${p.ageGroup.labelAr} (${p.ageGroup.rangeAr}) | " +
                "top=${p.topNotes.joinToString("، ")} | heart=${p.heartNotes.joinToString("، ")} | " +
                "base=${p.baseNotes.joinToString("، ")} | longevity=${(p.longevityScore * 100).toInt()}% | " +
                "sillage=${(p.sillageScore * 100).toInt()}% | season=${p.seasonTag}"
        }

        val profilesText = request.scentProfiles.joinToString("، ") { "${it.labelAr} (${it.labelEn})" }
        val customNote = request.personalNote.trim().ifEmpty { "لا توجد ملاحظات إضافية" }

        return """
            أنت خبير العطور الرئيسي في دار "لوسان" (LOUSIN) الفاخرة بحي الأحباس في مراكش.
            مهمتك تحليل تفضيلات العميل بدقة واقتراح أفضل 3 عطور من كتالوج دار لوسان فقط.

            قواعد صارمة:
            1. التزم فقط بمعرفات العطور (perfumeId) الموجودة في الكتالوج أدناه، ولا تخترع أسماء خارج الكتالوج.
            2. اكتب جميع النصوص العربية بأسلوب راقٍ ومباشر ومختصر (جملة إلى جملتين لكل حقل).
            3. ممنوع تماماً ذكر أي أسعار أو أثمنة أو عملات (مثل د.م. أو درهم) لأن الأسعار تُقدّم حصرياً عبر الواتساب.
            4. إذا اختار العميل فئة الأطفال (KIDS)، أعطِ الأولوية للعطور الخالية من الكحول المناسبة للأطفال.
            5. رتّب التوصيات الثلاث من الأعلى تطابقاً إلى الأقل مع نسب تطابق منطقية (78..99).

            تفضيلات العميل في الاختبار:
            - الطابع العطري المفضل: $profilesText
            - المناسبة والوقت: ${request.occasion.labelAr} (${request.occasion.labelEn})
            - الفئة العمرية المستهدفة: ${request.ageGroup.labelAr} (${request.ageGroup.rangeAr})
            - قوة الفوحان والثبات المطلوبة: ${request.intensity.labelAr} (${request.intensity.labelEn})
            - ملاحظات العميل الخاصة: $customNote

            كتالوج عطور دار لوسان:
            $catalogDescription
        """.trimIndent()
    }

    internal fun parseAiResponse(jsonString: String): AiFinderResult {
        val root = JSONObject(jsonString)
        val persona = root.optString("olfactoryPersonaAr").ifBlank { "ذوق عطري متفرّد من دار لوسان" }
        val summary = root.optString("conciergeSummaryAr").ifBlank {
            "بناءً على اختياراتك العطرية، انتقينا لك هذه التوليفات الفاخرة من دار لوسان."
        }
        val array = root.getJSONArray("recommendations")
        val seenIds = mutableSetOf<String>()
        val items = mutableListOf<AiRecommendedPerfume>()

        for (i in 0 until array.length()) {
            val obj = array.getJSONObject(i)
            val id = obj.optString("perfumeId")
            val perfume = LousinCatalog.getById(id) ?: continue
            if (!seenIds.add(perfume.id)) continue
            val matchPercent = obj.optInt("matchPercent", 90).coerceIn(70, 99)
            val why = obj.optString("whyItFitsAr").ifBlank { perfume.storyArabic }
            val tip = obj.optString("wearingTipAr").ifBlank { perfume.seasonTag }
            items.add(
                AiRecommendedPerfume(
                    perfume = perfume,
                    matchPercent = matchPercent,
                    whyItFitsAr = why,
                    wearingTipAr = tip
                )
            )
        }

        if (items.isEmpty()) {
            throw IllegalStateException("تعذر مطابقة التوصيات مع كتالوج العطور. يرجى المحاولة مرة أخرى.")
        }

        return AiFinderResult(
            olfactoryPersonaAr = persona,
            conciergeSummaryAr = summary,
            recommendations = items.take(3)
        )
    }
}
