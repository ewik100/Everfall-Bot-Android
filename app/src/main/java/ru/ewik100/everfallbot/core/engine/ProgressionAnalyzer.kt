package ru.ewik100.everfallbot.core.engine

import ru.ewik100.everfallbot.core.model.*

data class AttributeDelta(val label: String, val before: Double?, val after: Double?, val delta: Double?)
data class SnapshotComparison(
    val olderSnapshotId: String,
    val newerSnapshotId: String,
    val attributeChanges: List<AttributeDelta>,
    val levelDelta: Int?,
    val masteryDelta: Int?,
    val addedAbilities: List<String>,
    val removedAbilities: List<String>,
    val addedEquipment: List<String>,
    val removedEquipment: List<String>
)

object ProgressionAnalyzer {
    fun compare(older: ProgressionSnapshot, newer: ProgressionSnapshot): SnapshotComparison {
        require(older.profileId == newer.profileId) { "Нельзя сравнивать снимки разных профилей." }
        val oldAttributes = older.attributes.associateBy { it.kind to it.label }
        val newAttributes = newer.attributes.associateBy { it.kind to it.label }
        val attributeChanges = (oldAttributes.keys + newAttributes.keys).distinct().map { key ->
            val before = oldAttributes[key]?.value
            val after = newAttributes[key]?.value
            AttributeDelta(key.second, before, after, if (before != null && after != null) after - before else null)
        }.filter { it.before != it.after }.sortedBy { it.label }
        val oldAbilities = older.abilities.map { it.id to it.name }.toMap()
        val newAbilities = newer.abilities.map { it.id to it.name }.toMap()
        val oldEquipment = older.equipment.map { it.id to it.name }.toMap()
        val newEquipment = newer.equipment.map { it.id to it.name }.toMap()
        return SnapshotComparison(
            older.id, newer.id, attributeChanges,
            if (older.level != null && newer.level != null) newer.level - older.level else null,
            if (older.masteryLevel != null && newer.masteryLevel != null) newer.masteryLevel - older.masteryLevel else null,
            (newAbilities.keys - oldAbilities.keys).map { newAbilities.getValue(it) },
            (oldAbilities.keys - newAbilities.keys).map { oldAbilities.getValue(it) },
            (newEquipment.keys - oldEquipment.keys).map { newEquipment.getValue(it) },
            (oldEquipment.keys - newEquipment.keys).map { oldEquipment.getValue(it) }
        )
    }
}

object StoryGraph {
    /** Группирует сюжетные записи в устойчивую хронологию; неизвестные даты остаются в конце. */
    fun timeline(records: List<StoryRecord>): List<StoryRecord> =
        records.sortedWith(compareBy<StoryRecord> { it.orderIndex == null && it.occurredAtEpochMillis == null }
            .thenBy { it.orderIndex ?: it.occurredAtEpochMillis ?: Long.MAX_VALUE }
            .thenBy { it.title.lowercase() })

    fun related(records: List<StoryRecord>, recordId: String): List<StoryRecord> {
        val selected = records.firstOrNull { it.id == recordId } ?: return emptyList()
        val linkedIds = selected.relatedRecordIds + records.filter { recordId in it.relatedRecordIds }.map { it.id }
        return records.filter { it.id in linkedIds }
    }

    fun validate(records: List<StoryRecord>): List<String> = buildList {
        val ids = records.map { it.id }
        if (ids.size != ids.distinct().size) add("Обнаружены повторяющиеся идентификаторы сюжетных записей.")
        val known = ids.toSet()
        records.forEach { record ->
            val missing = record.relatedRecordIds - known
            if (missing.isNotEmpty()) add("Запись «${record.title}» ссылается на отсутствующие записи: ${missing.joinToString()}.")
        }
    }
}
