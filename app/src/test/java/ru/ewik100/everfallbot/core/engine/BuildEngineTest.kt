package ru.ewik100.everfallbot.core.engine

import org.junit.Assert.*
import org.junit.Test
import ru.ewik100.everfallbot.core.model.*

class BuildEngineTest {
    private val hero = HeroDefinition("h1", "Мой герой")
    @Test fun flagsDuplicateSlotsAndMissingHero() {
        val build = CharacterBuild("b", "p", "Тест", "missing", equipmentIds = listOf("e1", "e2"))
        val gear = listOf(EquipmentItem("e1", "A", "голова"), EquipmentItem("e2", "B", "голова"))
        val issues = BuildEngine.validate(build, listOf(hero), emptyList(), gear)
        assertTrue(issues.any { it.code == "hero_missing" })
        assertTrue(issues.any { it.code == "slot_duplicate" })
    }
    @Test fun evaluatesOnlyUserProvidedWeights() {
        val gear = listOf(EquipmentItem("e", "Предмет", "руки", mapOf("Сила" to 4.0, "Ловкость" to 8.0)))
        val build = CharacterBuild("b", "p", "Тест", "h1", equipmentIds = listOf("e"), attributeWeights = mapOf("Сила" to 2.0))
        val result = BuildEngine.evaluate(build, listOf(hero), emptyList(), gear)
        assertEquals(8.0, result.score, 0.001)
        assertTrue(result.issues.isEmpty())
    }
    @Test fun suggestsOneBestItemPerSlot() {
        val gear = listOf(
            EquipmentItem("a", "Слабый", "руки", mapOf("Сила" to 2.0)),
            EquipmentItem("b", "Сильный", "руки", mapOf("Сила" to 5.0)),
            EquipmentItem("c", "Шлем", "голова", mapOf("Сила" to 3.0))
        )
        val result = BuildEngine.suggestEquipment(mapOf("Сила" to 1.0), gear)
        assertEquals(setOf("b", "c"), result.map { it.id }.toSet())
    }
}
