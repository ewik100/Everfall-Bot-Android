package ru.ewik100.everfallbot.recommendation

import ru.ewik100.everfallbot.data.EvidenceLevel
import ru.ewik100.everfallbot.data.KnowledgeRepository

data class PlayerProfile(
    val heroName: String = "",
    val level: Int? = null,
    val gameMode: String = "",
    val currentGoal: String = ""
)

data class Recommendation(
    val title: String,
    val action: String,
    val reason: String,
    val evidence: EvidenceLevel,
    val source: String
)

object RecommendationEngine {
    fun build(profile: PlayerProfile): List<Recommendation> {
        val result = mutableListOf<Recommendation>()
        val level = profile.level

        if (level != null && level in 1..5) {
            result += Recommendation(
                title = "Проверь доступные улучшения",
                action = "Открой список способностей и посмотри, какие улучшения доступны на текущем уровне.",
                reason = "В справочнике ультимативная способность описана как открывающаяся на 6-м уровне. Это не означает, что нужно откладывать все остальные улучшения.",
                evidence = EvidenceLevel.VERIFIED_SOURCE,
                source = "Tiflo Games"
            )
        } else if (level != null && level >= 6) {
            result += Recommendation(
                title = "Проверь ультимативную способность",
                action = "Посмотри, открылась ли ультимативная способность, и прочитай её описание в игре.",
                reason = "Справочный материал указывает шестой уровень как порог открытия ультимативной способности.",
                evidence = EvidenceLevel.VERIFIED_SOURCE,
                source = "Tiflo Games"
            )
        }

        if (profile.gameMode.equals("Tactical", ignoreCase = true) ||
            profile.gameMode.equals("Тактический", ignoreCase = true)) {
            result += Recommendation(
                title = "Следи за контролем регионов",
                action = "Проверь текущий вклад команды в Влияние и ближайшие доступные регионы.",
                reason = "Контроль регионов является центральной механикой режима Tactical согласно справочнику.",
                evidence = EvidenceLevel.VERIFIED_SOURCE,
                source = "Tiflo Games"
            )
        }

        if (profile.heroName.isBlank() || level == null || profile.gameMode.isBlank()) {
            result += Recommendation(
                title = "Уточни профиль для точного плана",
                action = "Добавь имя героя, уровень и игровой режим. Пока этих данных недостаточно для обоснованного билда.",
                reason = "Рекомендации по прокачке зависят от героя, уровня и режима.",
                evidence = EvidenceLevel.UNKNOWN,
                source = "Недостаточно данных"
            )
        }

        if (result.isEmpty()) {
            result += Recommendation(
                title = "Собери исходные данные",
                action = "Укажи текущую цель и состояние персонажа: уровень, способности, характеристики и режим.",
                reason = "Бот не будет придумывать предметы, маршруты или игровые механики, которых нет в базе знаний.",
                evidence = EvidenceLevel.UNKNOWN,
                source = "Профиль игрока"
            )
        }
        return result
    }
}
