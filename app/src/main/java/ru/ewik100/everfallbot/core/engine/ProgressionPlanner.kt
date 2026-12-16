package ru.ewik100.everfallbot.core.engine

import ru.ewik100.everfallbot.core.model.EvidenceStatus
import ru.ewik100.everfallbot.core.model.GameObjective
import ru.ewik100.everfallbot.core.model.ObjectiveStatus
import ru.ewik100.everfallbot.core.model.PlanStep
import ru.ewik100.everfallbot.core.model.PlayerProfile

/**
 * Планировщик не содержит выдуманных игровых правил.
 * Он упорядочивает только цели, которые пользователь или проверенная база уже внесли.
 */
object ProgressionPlanner {
    fun buildPlan(
        profile: PlayerProfile,
        objectives: List<GameObjective>
    ): List<PlanStep> {
        val byId = objectives.associateBy { it.id }
        return objectives
            .asSequence()
            .filter { it.status == ObjectiveStatus.AVAILABLE || it.status == ObjectiveStatus.ACTIVE }
            .filter { objective ->
                objective.prerequisites.all { prerequisiteId ->
                    byId[prerequisiteId]?.status == ObjectiveStatus.COMPLETED
                }
            }
            .sortedWith(compareByDescending<GameObjective> { it.status == ObjectiveStatus.ACTIVE }
                .thenByDescending { it.priority }
                .thenBy { it.title.lowercase() })
            .map { objective ->
                val missingHero = profile.heroId.isNullOrBlank() && profile.heroName.isBlank()
                PlanStep(
                    id = "objective-${objective.id}",
                    objectiveId = objective.id,
                    title = objective.title,
                    instruction = when {
                        missingHero -> "Сначала укажи героя в профиле, затем вернись к этой цели."
                        objective.status == ObjectiveStatus.ACTIVE -> "Продолжи текущую задачу и отметь результат после выполнения."
                        else -> "Проверь условия задачи в игре и начни её, если они выполнены."
                    },
                    rationale = objective.description.ifBlank {
                        "Планировщик использует цель из локальной базы. Подробные условия пока не указаны."
                    },
                    priority = objective.priority,
                    evidence = objective.evidence,
                    requiresUserConfirmation = true
                )
            }
            .toList()
    }

    fun validateProfile(profile: PlayerProfile): List<String> = buildList {
        if (profile.id.isBlank()) add("У профиля отсутствует идентификатор.")
        if (profile.displayName.isBlank()) add("Укажи название профиля.")
        if (profile.level != null && profile.level < 1) add("Уровень должен быть положительным числом.")
        if (profile.masteryLevel != null && profile.masteryLevel < 0) add("Уровень мастерства не может быть отрицательным.")
        if (profile.freeAttributePoints < 0) add("Количество свободных очков не может быть отрицательным.")
        if (profile.attributes.any { it.value < 0 }) add("Значения характеристик не могут быть отрицательными.")
    }
}
