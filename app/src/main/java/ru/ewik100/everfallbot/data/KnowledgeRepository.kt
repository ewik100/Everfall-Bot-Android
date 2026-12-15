package ru.ewik100.everfallbot.data

enum class EvidenceLevel {
    SOURCE_REFERENCE,
    ESTIMATE,
    UNKNOWN
}

data class KnowledgeFact(
    val title: String,
    val text: String,
    val evidence: EvidenceLevel,
    val sourceName: String,
    val sourceUrl: String,
    val note: String? = null
)

object KnowledgeRepository {
    private const val TIFLO = "https://tiflo-games.ru/everfall/"
    private const val OFFICIAL = "https://kenwell.io/kenwellworlds/everfall"

    val facts = listOf(
        KnowledgeFact(
            title = "Тактический режим",
            text = "В опубликованном руководстве Tactical описан как командный режим 4 на 4 с борьбой за контроль регионов.",
            evidence = EvidenceLevel.SOURCE_REFERENCE,
            sourceName = "Tiflo Games",
            sourceUrl = TIFLO,
            note = "Сведения взяты из опубликованного руководства. Соответствие текущей версии игры отдельно не подтверждено."
        ),
        KnowledgeFact(
            title = "Фазы тактического матча",
            text = "В руководстве указаны фазы Expansion — первые 10 минут; Awakening — с 10-й по 24-ю минуту; Cataclysm — с 24-й минуты.",
            evidence = EvidenceLevel.SOURCE_REFERENCE,
            sourceName = "Tiflo Games",
            sourceUrl = TIFLO,
            note = "Исторические сведения из руководства, не проверенные на актуальном клиенте."
        ),
        KnowledgeFact(
            title = "Открытие Разлома",
            text = "В материале указано, что Разлом открывается при достижении командой 60% Влияния и удержании преимущества 90 секунд.",
            evidence = EvidenceLevel.SOURCE_REFERENCE,
            sourceName = "Tiflo Games",
            sourceUrl = TIFLO,
            note = "Механика может измениться после обновлений."
        ),
        KnowledgeFact(
            title = "Развитие героя",
            text = "В справочнике перечислены четыре характеристики: Сила, Выносливость, Ловкость и Мастерство. Ультимативная способность описана как открывающаяся на шестом уровне.",
            evidence = EvidenceLevel.SOURCE_REFERENCE,
            sourceName = "Tiflo Games",
            sourceUrl = TIFLO,
            note = "Приоритет характеристик и способностей для конкретного героя здесь не установлен."
        ),
        KnowledgeFact(
            title = "Официальное описание игры",
            text = "Официальная страница описывает Everfall как многопользовательскую ролевую игру с героями, экипировкой, талантами и способностями.",
            evidence = EvidenceLevel.SOURCE_REFERENCE,
            sourceName = "Kenwell",
            sourceUrl = OFFICIAL
        )
    )
}
