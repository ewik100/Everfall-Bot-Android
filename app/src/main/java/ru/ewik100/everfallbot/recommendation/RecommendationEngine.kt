package ru.ewik100.everfallbot.recommendation

import ru.ewik100.everfallbot.data.EvidenceLevel

data class PlayerProfile(
    val heroName: String = "",
    val level: Int? = null,
    val gameMode: String = "",
    val currentGoal: String = "",
    val attributes: String = "",
    val abilities: String = "",
    val equipment: String = "",
    val activity: String = ""
)

data class Recommendation(
    val title: String,
    val action: String,
    val reason: String,
    val evidence: EvidenceLevel,
    val source: String,
    val priority: Int = 50
)

object RecommendationEngine {
    fun build(profile: PlayerProfile): List<Recommendation> {
        val result = mutableListOf<Recommendation>()
        val level = profile.level

        if (level != null && level in 1..5) {
            result += Recommendation(
                title = "Проверь доступные улучшения",
                action = "Открой список способностей и проверь, какие улучшения доступны на текущем уровне.",
                reason = "В опубликованном руководстве ультимативная способность указана как открывающаяся на 6-м уровне. Это не задаёт обязательный порядок остальных улучшений.",
                evidence = EvidenceLevel.SOURCE_REFERENCE,
                source = "Tiflo Games · требуется сверка с версией игры",
                priority = 90
            )
        } else if (level != null && level >= 6) {
            result += Recommendation(
                title = "Проверь ультимативную способность",
                action = "Посмотри, доступна ли ультимативная способность, и сверь её описание с текущей версией игры.",
                reason = "В опубликованном справочнике указан порог открытия на шестом уровне.",
                evidence = EvidenceLevel.SOURCE_REFERENCE,
                source = "Tiflo Games · требуется сверка с версией игры",
                priority = 90
            )
        }

        val mode = profile.gameMode.trim()
        if (mode.equals("Tactical", true) || mode.equals("Тактический", true)) {
            result += Recommendation(
                title = "Проверь задачи команды",
                action = "Оцени контроль регионов и текущий вклад команды в Влияние.",
                reason = "В справочном материале контроль регионов описан как центральная задача режима Tactical.",
                evidence = EvidenceLevel.SOURCE_REFERENCE,
                source = "Tiflo Games · требуется сверка с версией игры",
                priority = 85
            )
        }

        if (profile.abilities.isBlank()) {
            result += Recommendation(
                title = "Добавь способности героя",
                action = "Впиши названия открытых активных и пассивных способностей.",
                reason = "Без списка способностей бот не сможет сравнить варианты развития и объяснить синергию.",
                evidence = EvidenceLevel.UNKNOWN,
                source = "Нужны данные профиля",
                priority = 80
            )
        }

        if (profile.attributes.isBlank()) {
            result += Recommendation(
                title = "Заполни характеристики",
                action = "Добавь текущие значения Силы, Выносливости, Ловкости и Мастерства, если они отображаются в игре.",
                reason = "Названия четырёх характеристик приведены в справочном материале, но приоритет распределения очков зависит от героя и актуальных механик.",
                evidence = EvidenceLevel.SOURCE_REFERENCE,
                source = "Tiflo Games · требуется сверка с версией игры",
                priority = 75
            )
        }

        if (profile.equipment.isBlank()) {
            result += Recommendation(
                title = "Добавь экипировку",
                action = "Запиши надетые предметы и их основные параметры либо укажи, что экипировка пока неизвестна.",
                reason = "Без экипировки нельзя обоснованно оценить текущую сборку персонажа.",
                evidence = EvidenceLevel.UNKNOWN,
                source = "Нужны данные профиля",
                priority = 60
            )
        }

        val goal = profile.currentGoal.lowercase()
        if (goal.contains("босс")) {
            result += Recommendation(
                title = "Подготовься к встрече с боссом",
                action = "Перед боем проверь запас здоровья, доступные способности и описание босса. Неизвестные механики сначала изучи в игре.",
                reason = "Это общий подготовительный чек-лист, а не подтверждённая тактика против конкретного босса.",
                evidence = EvidenceLevel.ESTIMATE,
                source = "Общая рекомендация",
                priority = 70
            )
        } else if (goal.contains("фарм") || goal.contains("ресурс")) {
            result += Recommendation(
                title = "Уточни нужную награду",
                action = "Выбери в игре активность, где прямо указана нужная награда, и проверь её требования перед началом.",
                reason = "В текущей базе нет достаточно проверенных данных о конкретных маршрутах и местах добычи.",
                evidence = EvidenceLevel.ESTIMATE,
                source = "Предположение · нет проверенной карты добычи",
                priority = 70
            )
        }

        if (profile.activity.isBlank()) {
            result += Recommendation(
                title = "Укажи текущую активность",
                action = "Напиши, где находишься или чем занимаешься: исследование, матч, добыча ресурсов или подготовка к боссу.",
                reason = "Это поможет выбирать следующий шаг с учётом текущей ситуации, а не давать универсальный совет.",
                evidence = EvidenceLevel.UNKNOWN,
                source = "Нужны данные профиля",
                priority = 45
            )
        }

        if (profile.heroName.isBlank() || level == null || mode.isBlank()) {
            result += Recommendation(
                title = "Заполни основные данные",
                action = "Добавь героя, уровень и игровой режим. Остальные поля можно заполнить позже.",
                reason = "Эти данные нужны для более точного плана развития.",
                evidence = EvidenceLevel.UNKNOWN,
                source = "Нужны данные профиля",
                priority = 100
            )
        }

        if (result.isEmpty()) {
            result += Recommendation(
                title = "Профиль заполнен",
                action = "Укажи ближайшую цель — бот составит последовательность следующих шагов на основе доступной базы.",
                reason = "Если конкретной игровой механики нет в источниках, бот обозначит совет как предположение.",
                evidence = EvidenceLevel.ESTIMATE,
                source = "Планировщик",
                priority = 50
            )
        }

        return result.sortedByDescending { it.priority }
    }
}
