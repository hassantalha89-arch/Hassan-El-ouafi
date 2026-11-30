package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AiFinderResult
import com.example.data.AiRecommendedPerfume
import com.example.data.AtelierPreferences
import com.example.data.FirebaseAiPerfumeFinderService
import com.example.data.LousinCatalog
import com.example.data.LousinRepository
import com.example.data.PerfumeFinderAiService
import com.example.data.PerfumeFinderRequest
import com.example.data.QuizIntensityOption
import com.example.data.QuizOccasionOption
import com.example.data.ScentProfileOption
import com.example.data.local.LousinDatabase
import com.example.model.AgeGroup
import com.example.ui.LousinUiState
import com.example.ui.LousinViewModel
import com.example.ui.PerfumeFinderUiState
import com.example.ui.screens.PerfumeFinderScreen
import com.example.ui.theme.LousinTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import kotlinx.coroutines.withTimeout
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class AiPerfumeFinderTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var database: LousinDatabase
    private lateinit var repository: LousinRepository

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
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
        Dispatchers.resetMain()
    }

    @Test
    fun `prompt builder includes selected scent profiles and WhatsApp-only price rule`() {
        val service = FirebaseAiPerfumeFinderService()
        val request = PerfumeFinderRequest(
            scentProfiles = setOf(ScentProfileOption.FLORAL, ScentProfileOption.CITRUS),
            occasion = QuizOccasionOption.SUMMER,
            ageGroup = AgeGroup.YOUTH,
            intensity = QuizIntensityOption.SOFT,
            personalNote = "أحب زهر البرتقال"
        )

        val prompt = service.buildPrompt(request)
        assertTrue(prompt.contains("زهري وورد"))
        assertTrue(prompt.contains("حمضيات وانتعاش"))
        assertTrue(prompt.contains("أحب زهر البرتقال"))
        assertTrue(prompt.contains("الواتساب"))
        assertTrue(prompt.contains("neroli_atlas"))
    }

    @Test
    fun `structured JSON parser maps catalog perfumes and deduplicates IDs`() {
        val service = FirebaseAiPerfumeFinderService()
        val json = """
            {
              "olfactoryPersonaAr": "عاشق العود والورود الملكية",
              "conciergeSummaryAr": "ذوقك يجمع بين الفخامة الشرقية ونعومة الأزهار.",
              "recommendations": [
                {
                  "perfumeId": "oud_al_qasr",
                  "matchPercent": 97,
                  "whyItFitsAr": "يبرز العود الكمبودي مع الورد الطائفي.",
                  "wearingTipAr": "مثالي للأمسيات الرسمية."
                },
                {
                  "perfumeId": "oud_al_qasr",
                  "matchPercent": 95,
                  "whyItFitsAr": "مكرر يجب تجاهله",
                  "wearingTipAr": ""
                },
                {
                  "perfumeId": "rose_de_damas",
                  "matchPercent": 91,
                  "whyItFitsAr": "باقة ورد دمشقي ناعمة ومشرقة.",
                  "wearingTipAr": "مناسب لكل الأوقات."
                }
              ]
            }
        """.trimIndent()

        val parsed = service.parseAiResponse(json)
        assertEquals("عاشق العود والورود الملكية", parsed.olfactoryPersonaAr)
        assertEquals(2, parsed.recommendations.size)
        assertEquals("oud_al_qasr", parsed.recommendations[0].perfume.id)
        assertEquals(97, parsed.recommendations[0].matchPercent)
        assertEquals("rose_de_damas", parsed.recommendations[1].perfume.id)
    }

    @Test
    fun `viewModel updates quiz selections and surfaces success and error states`() = runTest(testDispatcher) {
        var shouldFail = false
        val fakeService = object : PerfumeFinderAiService {
            override suspend fun findRecommendations(request: PerfumeFinderRequest): AiFinderResult {
                if (shouldFail) {
                    throw IllegalStateException("فشل مؤقت في الشبكة")
                }
                val match = LousinCatalog.getById("rose_de_damas")!!
                return AiFinderResult(
                    olfactoryPersonaAr = "أناقة الأزهار الفرنسية",
                    conciergeSummaryAr = "اختيارات مصممة حسب ذوقك.",
                    recommendations = listOf(
                        AiRecommendedPerfume(
                            perfume = match,
                            matchPercent = 96,
                            whyItFitsAr = "يتطابق مع حبك للورد والمسك.",
                            wearingTipAr = "مثالي للربيع والمناسبات."
                        )
                    )
                )
            }
        }

        val viewModel = LousinViewModel(repository, fakeService)
        viewModel.toggleQuizScentProfile(ScentProfileOption.FLORAL)
        viewModel.selectQuizOccasion(QuizOccasionOption.ROMANTIC)
        viewModel.selectQuizIntensity(QuizIntensityOption.BALANCED)
        viewModel.submitPerfumeFinderQuiz()
        advanceUntilIdle()

        val successState = viewModel.uiState.first { it.perfumeFinderState is PerfumeFinderUiState.Success }
        val successResult = (successState.perfumeFinderState as PerfumeFinderUiState.Success).result
        assertEquals("أناقة الأزهار الفرنسية", successResult.olfactoryPersonaAr)
        assertEquals("rose_de_damas", successResult.recommendations.first().perfume.id)

        shouldFail = true
        viewModel.submitPerfumeFinderQuiz()
        advanceUntilIdle()

        val errorState = viewModel.uiState.first { it.perfumeFinderState is PerfumeFinderUiState.Error }
        assertEquals("فشل مؤقت في الشبكة", (errorState.perfumeFinderState as PerfumeFinderUiState.Error).message)
    }

    @Test
    fun `perfume finder screen renders quiz profiles and submits`() {
        var submitted = false
        var floralToggled = false

        composeRule.setContent {
            LousinTheme {
                PerfumeFinderScreen(
                    uiState = LousinUiState(),
                    onBack = {},
                    onToggleProfile = { if (it == ScentProfileOption.FLORAL) floralToggled = true },
                    onSelectOccasion = {},
                    onSelectAgeGroup = {},
                    onSelectIntensity = {},
                    onPersonalNoteChange = {},
                    onSubmitQuiz = { submitted = true },
                    onResetFinder = {},
                    onViewPerfume = {},
                    onAddToBag = {},
                    onToggleWishlist = {},
                    onShowMessage = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("quiz_profile_FLORAL").assertIsDisplayed().performClick()
        assertTrue(floralToggled)

        composeRule.onNodeWithTag("ai_quiz_submit_button")
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        assertTrue(submitted)
    }

    @Test
    fun `perfume finder screen renders AI recommendations without MAD prices`() {
        val perfume = LousinCatalog.getById("oud_al_qasr")!!
        val uiState = LousinUiState(
            perfumeFinderState = PerfumeFinderUiState.Success(
                AiFinderResult(
                    olfactoryPersonaAr = "فخامة الشرق والعود",
                    conciergeSummaryAr = "توليفة ملكية تلائم ذوقك.",
                    recommendations = listOf(
                        AiRecommendedPerfume(
                            perfume = perfume,
                            matchPercent = 98,
                            whyItFitsAr = "عود كمبودي معتق مع الزعفران.",
                            wearingTipAr = "مناسب للسهرات."
                        )
                    )
                )
            )
        )

        composeRule.setContent {
            LousinTheme {
                PerfumeFinderScreen(
                    uiState = uiState,
                    onBack = {},
                    onToggleProfile = {},
                    onSelectOccasion = {},
                    onSelectAgeGroup = {},
                    onSelectIntensity = {},
                    onPersonalNoteChange = {},
                    onSubmitQuiz = {},
                    onResetFinder = {},
                    onViewPerfume = {},
                    onAddToBag = {},
                    onToggleWishlist = {},
                    onShowMessage = {}
                )
            }
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithText("فخامة الشرق والعود").assertIsDisplayed()
        composeRule.onNodeWithTag("ai_recommendation_card_oud_al_qasr").assertIsDisplayed()
        composeRule.onNodeWithText("98% تطابق").assertIsDisplayed()
        composeRule.onNodeWithText("الثمن عبر واتساب").assertIsDisplayed()
    }

    @Test
    fun `viewModel surfaces timeout message when AI finder times out`() = runTest(testDispatcher) {
        val timeoutService = object : PerfumeFinderAiService {
            override suspend fun findRecommendations(request: PerfumeFinderRequest): AiFinderResult {
                withTimeout(1L) {
                    delay(1_000L)
                }
                error("unreachable")
            }
        }

        val viewModel = LousinViewModel(repository, timeoutService)
        viewModel.submitPerfumeFinderQuiz()
        advanceUntilIdle()

        val errorState = viewModel.uiState.first { it.perfumeFinderState is PerfumeFinderUiState.Error }
        val message = (errorState.perfumeFinderState as PerfumeFinderUiState.Error).message
        assertTrue(message.contains("استغرق تحليل الذكاء الاصطناعي وقتاً أطول"))
    }

    @Test
    fun `resetPerfumeFinder cancels in-flight request and returns to Idle`() = runTest(testDispatcher) {
        val started = kotlinx.coroutines.CompletableDeferred<Unit>()
        var cancelled = false
        val slowService = object : PerfumeFinderAiService {
            override suspend fun findRecommendations(request: PerfumeFinderRequest): AiFinderResult {
                started.complete(Unit)
                try {
                    kotlinx.coroutines.awaitCancellation()
                } catch (e: kotlinx.coroutines.CancellationException) {
                    cancelled = true
                    throw e
                }
            }
        }

        val viewModel = LousinViewModel(repository, slowService)
        viewModel.submitPerfumeFinderQuiz()
        testDispatcher.scheduler.runCurrent()
        started.await()

        viewModel.resetPerfumeFinder()
        advanceUntilIdle()

        assertTrue(cancelled)
        val idleState = viewModel.uiState.first { it.perfumeFinderState == PerfumeFinderUiState.Idle }
        assertEquals(PerfumeFinderUiState.Idle, idleState.perfumeFinderState)
    }
}
