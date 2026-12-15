package ru.ewik100.everfallbot.data

enum class EvidenceLevel { VERIFIED_SOURCE, ESTIMATE, UNKNOWN }

data class KnowledgeFact(
    val title: String,
    val text: String,
    val evidence: EvidenceLevel,
    val sourceName: String,
    val sourceUrl: String,
    val note: String? = null
)

/**
 * Стартовая локальная база фактов из русскоязычного справочного материала.
 * Сведения о режимах и таймингах могут меняться между версиями игры.
 */
object KnowledgeRepository {
    private const val TIFLO = "https://tiflo-games.ru/everfall/"
    private const val OFFICIAL = "https://kenwell.io/kenwellworlds/everfall"

    val facts = listOf(
        KnowledgeFact(
            title = "Тактический режим",
            text = "Tactical описан как командный режим 4 на 4 с борьбой за контроль регионов.",
            evidence = EvidenceLevel.VERIFIED_SOURCE,
            sourceName = "Tiflo Games",
            sourceUrl = TIFLO,
            note = "Проверяйте соответствие текущей версии игры."
        ),
        KnowledgeFact(
            title = "Фазы тактического матча",
            text = "В справочном материале указаны фазы: Expansion — первые 10 минут; Awakening — с 10-й по 24-ю минуту; Cataclysm — с 24-й минуты.",
            evidence = EvidenceLevel.VERIFIED_SOURCE,
            sourceName = "Tiflo Games",
            sourceUrl = TIFLO,
            note = "Это данные опубликованного руководства, а не проверка текущего матча."
        ),
        KnowledgeFact(
            title = "Открытие Разлома",
            text = "В материале указано: Разлом открывается при достижении командой 60% Влияния и удержании преимущества 90 секунд.",
            evidence = EvidenceLevel.VERIFIED_SOURCE,
            sourceName = "Tiflo Games",
            sourceUrl = TIFLO,
            note = "Механика может быть изменена обновлениями."
        ),
        KnowledgeFact(
            title = "Развитие героя",
            text = "В справочнике перечислены четыре характеристики: Сила, Выносливость, Ловкость и Мастерство. Ультимативная способность описана как открывающаяся на шестом уровне.",
            evidence = EvidenceLevel.VERIFIED_SOURCE,
            sourceName = "Tiflo Games",
            sourceUrl = TIFLO,
            note = "Конкретные приоритеты прокачки зависят от героя и стиля."
        ),
        KnowledgeFact(
            title = "Официальное описание игры",
            text = "Everfall — многопользовательская ролевая игра с несколькими режимами, героями, экипировкой, талантами и способностями.",
            evidence = EvidenceLevel.VERIFIED_SOURCE,
            sourceName = "Kenwell",
            sourceUrl = OFFICIAL
        )
    )
}
