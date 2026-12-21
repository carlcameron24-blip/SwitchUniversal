package com.example

import com.example.switchuniversal.data.repository.BrandFilmRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class BrandFilmTest {

    @Test
    fun `brand film contains 10 scenes totaling between 90 and 120 seconds`() {
        val scenes = BrandFilmRepository.scenes
        assertEquals(10, scenes.size)
        val total = BrandFilmRepository.totalDurationSec
        assertTrue("Expected 90..120s runtime, got $total", total in 90..120)
        assertEquals(105, total)
    }

    @Test
    fun `scene 4 lists all 8 group entities and scene 8 lists all 5 official O principles`() {
        val scene4 = BrandFilmRepository.scenes[3]
        assertEquals(8, scene4.highlights.size)
        assertTrue(scene4.highlights.any { it.title.contains("AETHER-NeT SUPER") })

        val scene8 = BrandFilmRepository.scenes[7]
        assertEquals(5, scene8.highlights.size)
        assertTrue(scene8.highlights[0].title.contains("OWN OUR TECHNOLOGY"))
        assertTrue(scene8.highlights[4].title.contains("OWN OUR INDEPENDENCE"))
    }

    @Test
    fun `finale displays exact Switch Universal copyright`() {
        val finale = BrandFilmRepository.scenes.last()
        assertTrue(finale.isFinale)
        assertEquals("© 2026 Switch Universal Connect Integrated (Pty) Ltd", BrandFilmRepository.COPYRIGHT_LINE)
    }
}
