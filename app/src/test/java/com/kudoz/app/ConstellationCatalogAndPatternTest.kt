package com.kudoz.app

import com.kudoz.app.data.model.ConstellationCatalog
import com.kudoz.app.ui.components.ConstellationPatternCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ConstellationCatalogAndPatternTest {

    @Test
    fun hasAll88ConstellationsWithValidPatterns() {
        assertEquals(88, ConstellationCatalog.all88.size)
        val distinctIds = ConstellationCatalog.all88.map { it.id }.toSet()
        assertEquals(88, distinctIds.size)

        ConstellationCatalog.all88.forEach { constellation ->
            val pattern = ConstellationPatternCatalog.patternFor(constellation)
            assertTrue("Expected >= 4 stars for ${constellation.id}", pattern.stars.size >= 4)
            assertTrue("Expected non-empty edges for ${constellation.id}", pattern.edges.isNotEmpty())
            assertTrue("Expected alpha star in ${constellation.id}", pattern.stars.any { it.isAlpha })
            pattern.edges.forEach { (u, v) ->
                assertTrue("Edge start out of bounds in ${constellation.id}", u in pattern.stars.indices)
                assertTrue("Edge end out of bounds in ${constellation.id}", v in pattern.stars.indices)
            }
        }
    }
}
