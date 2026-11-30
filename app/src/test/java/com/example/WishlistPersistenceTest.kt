package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.AtelierPreferences
import com.example.data.LousinCatalog
import com.example.data.LousinRepository
import com.example.data.local.LousinDatabase
import com.example.ui.LousinUiState
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WishlistPersistenceTest {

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
    fun `toggleWishlist saves and removes favorite perfumes locally`() = runTest {
        val added = repository.toggleWishlist("oud_al_qasr")
        assertTrue(added)
        assertTrue("oud_al_qasr" in repository.wishlistIds.first())

        val removed = repository.toggleWishlist("oud_al_qasr")
        assertFalse(removed)
        assertFalse("oud_al_qasr" in repository.wishlistIds.first())
    }

    @Test
    fun `wishlist preserves saved items and clearWishlist empties list`() = runTest {
        repository.toggleWishlist("oud_al_qasr")
        repository.toggleWishlist("rose_de_damas")

        val context = ApplicationProvider.getApplicationContext<Context>()
        val reopenedRepo = LousinRepository(
            cartDao = database.cartDao(),
            wishlistDao = database.wishlistDao(),
            orderDao = database.orderDao(),
            atelierPreferences = AtelierPreferences(context)
        )

        val orderedIds = reopenedRepo.wishlistIdsOrdered.first()
        assertEquals(2, orderedIds.size)
        val state = LousinUiState(
            perfumes = LousinCatalog.perfumes,
            orderedWishlistIds = orderedIds,
            wishlistIds = orderedIds.toSet()
        )
        assertEquals(2, state.wishlistPerfumes.size)

        reopenedRepo.clearWishlist()
        assertTrue(reopenedRepo.wishlistIds.first().isEmpty())
    }
}
