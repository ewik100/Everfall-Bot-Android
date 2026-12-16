package ru.ewik100.everfallbot.core.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import ru.ewik100.everfallbot.core.model.EvidenceStatus
import ru.ewik100.everfallbot.core.model.GameObjective
import ru.ewik100.everfallbot.core.model.ObjectiveStatus
import ru.ewik100.everfallbot.core.model.PlayerProfile

class ProgressionPlannerTest {
    @Test fun prerequisitesMustBeCompleted() {
        val objectives = listOf(
            GameObjective("a", "Первая задача", status = ObjectiveStatus.AVAILABLE),
            GameObjective("b", "Вторая задача", status = ObjectiveStatus.AVAILABLE, prerequisites = setOf("a"))
        )
        val plan = ProgressionPlanner.buildPlan(PlayerProfile("p", "Игрок"), objectives)
        assertEquals(listOf("a"), plan.mapNotNull { it.objectiveId })
    }

    @Test fun activeObjectiveComesBeforeAvailableObjective() {
        val objectives = listOf(
            GameObjective("a", "Доступная", priority = 100, status = ObjectiveStatus.AVAILABLE),
            GameObjective("b", "Активная", priority = 1, status = ObjectiveStatus.ACTIVE)
        )
        val plan = ProgressionPlanner.buildPlan(PlayerProfile("p", "Игрок"), objectives)
        assertEquals("b", plan.first().objectiveId)
    }

    @Test fun profileValidationFindsInvalidValues() {
        val profile = PlayerProfile(
            id = "",
            displayName = "",
            level = 0,
            masteryLevel = -1,
            freeAttributePoints = -2
        )
        assertTrue(ProgressionPlanner.validateProfile(profile).size >= 5)
    }

    @Test fun planPreservesEvidenceAndRequiresConfirmation() {
        val objective = GameObjective(
            "x", "Проверить механику", status = ObjectiveStatus.AVAILABLE,
            evidence = EvidenceStatus.HISTORICAL
        )
        val step = ProgressionPlanner.buildPlan(PlayerProfile("p", "Игрок"), listOf(objective)).single()
        assertEquals(EvidenceStatus.HISTORICAL, step.evidence)
        assertTrue(step.requiresUserConfirmation)
    }
}
