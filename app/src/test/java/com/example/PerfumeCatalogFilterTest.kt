package com.example

import com.example.data.LousinCatalog
import com.example.model.PerfumeCategory
import com.example.ui.LousinUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PerfumeCatalogFilterTest {

    @Test
    fun `every discovery category has curated matching perfumes`() {
        val state = LousinUiState(perfumes = LousinCatalog.perfumes)

        assertEquals(LousinCatalog.perfumes.size, state.countForCategory(PerfumeCategory.ALL))
        assertTrue(state.countForCategory(PerfumeCategory.ORIENTAL) > 0)
        assertTrue(state.countForCategory(PerfumeCategory.FRENCH) > 0)
        assertTrue(state.countForCategory(PerfumeCategory.UNISEX) > 0)
        assertTrue(state.countForCategory(PerfumeCategory.OCCASION) > 0)
    }

    @Test
    fun `oriental and french categories separate heritage oud and french florals`() {
        val oud = LousinCatalog.getById("oud_al_qasr")!!
        val rose = LousinCatalog.getById("rose_de_damas")!!

        assertTrue(PerfumeCategory.ORIENTAL in oud.categories)
        assertTrue(PerfumeCategory.UNISEX in oud.categories)
        assertTrue(PerfumeCategory.OCCASION in oud.categories)

        assertTrue(PerfumeCategory.FRENCH in rose.categories)
        assertTrue(PerfumeCategory.OCCASION in rose.categories)
    }
}
