package ru.ewik100.everfallbot.core.engine

import org.junit.Assert.*
import org.junit.Test
import ru.ewik100.everfallbot.core.model.*

class ProgressionAnalyzerTest {
    private fun snapshot(id: String, level: Int, strength: Double, abilities: List<Ability> = emptyList()) =
        ProgressionSnapshot(id, "profile", level.toLong(), level, 1,
            listOf(AttributeValue(AttributeKind.STRENGTH, "Сила", strength)),
            abilities, emptyList())

    @Test fun comparesStatsLevelsAndAbilityChanges() {
        val old = snapshot("old", 4, 10.0, listOf(Ability("a", "Удар")))
        val new = snapshot("new", 6, 14.0, listOf(Ability("a", "Удар"), Ability("b", "Защита")))
        val result = ProgressionAnalyzer.compare(old, new)
        assertEquals(2, result.levelDelta)
        assertEquals(4.0, result.attributeChanges.single().delta!!, 0.001)
        assertEquals(listOf("Защита"), result.addedAbilities)
    }

    @Test fun rejectsDifferentProfiles() {
        val a = snapshot("a", 1, 1.0)
        val b = a.copy(id = "b", profileId = "other")
        assertThrows(IllegalArgumentException::class.java) { ProgressionAnalyzer.compare(a, b) }
    }

    @Test fun storyGraphFindsBidirectionalLinksAndValidatesMissingLinks() {
        val a = StoryRecord("a", "p", StoryRecordType.CHAPTER, "Глава", "", relatedRecordIds = setOf("b"))
        val b = StoryRecord("b", "p", StoryRecordType.EVENT, "Событие", "")
        assertEquals(listOf("b"), StoryGraph.related(listOf(a, b), "b").map { it.id })
        assertTrue(StoryGraph.validate(listOf(a)).isNotEmpty())
    }
}
