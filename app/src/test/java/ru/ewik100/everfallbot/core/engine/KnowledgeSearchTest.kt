package ru.ewik100.everfallbot.core.engine

import org.junit.Assert.assertEquals
import org.junit.Test
import ru.ewik100.everfallbot.core.model.EvidenceStatus
import ru.ewik100.everfallbot.core.model.KnowledgeEntry

class KnowledgeSearchTest {
    private val entries = listOf(
        KnowledgeEntry("a", "Герои", "Таланты", "Описание героя", EvidenceStatus.UNKNOWN, tags = setOf("развитие")),
        KnowledgeEntry("b", "Сюжет", "Глава", "История мира", EvidenceStatus.HISTORICAL, tags = setOf("Sehel"))
    )

    @Test fun searchesTitleAndBody() {
        assertEquals("b", KnowledgeSearch.filter(entries, "история").single().id)
    }

    @Test fun filtersByCategoryAndTag() {
        assertEquals(
            "a",
            KnowledgeSearch.filter(entries, "", category = "герои", includeTags = setOf("РАЗВИТИЕ")).single().id
        )
    }

    @Test fun blankQueryReturnsAllSortedEntries() {
        assertEquals(2, KnowledgeSearch.filter(entries, " ").size)
    }
}
