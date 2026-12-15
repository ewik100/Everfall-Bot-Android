package ru.ewik100.everfallbot.recommendation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.ewik100.everfallbot.data.EvidenceLevel

class RecommendationEngineTest {
    @Test
    fun lowLevelSuggestsCheckingAvailableUpgrades() {
        val result = RecommendationEngine.build(PlayerProfile(level = 4))
        assertTrue(result.any { it.title == "Проверь доступные улучшения" })
    }

    @Test
    fun tacticalModeSuggestsRegionalControl() {
        val result = RecommendationEngine.build(PlayerProfile(gameMode = "Тактический"))
        assertTrue(result.any { it.title == "Проверь задачи команды" })
    }

    @Test
    fun bossAdviceIsClearlyMarkedAsEstimate() {
        val result = RecommendationEngine.build(PlayerProfile(currentGoal = "Победить босса"))
        val boss = result.first { it.title == "Подготовься к встрече с боссом" }
        assertEquals(EvidenceLevel.ESTIMATE, boss.evidence)
        assertTrue(boss.reason.contains("не подтверждённая тактика"))
    }

    @Test
    fun missingAbilityListRequestsProfileData() {
        val result = RecommendationEngine.build(PlayerProfile(heroName = "Тест", level = 8))
        assertTrue(result.any { it.title == "Добавь способности героя" })
    }

    @Test
    fun recommendationsAreSortedByPriority() {
        val result = RecommendationEngine.build(PlayerProfile(currentGoal = "Фарм ресурсов"))
        assertEquals(result.sortedByDescending { it.priority }, result)
    }
}
