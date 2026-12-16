package ru.ewik100.everfallbot.data.local

import android.content.Context
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import ru.ewik100.everfallbot.core.model.*
import ru.ewik100.everfallbot.core.repository.*

/** Локальные хранилища. Данные разделяются по полному ID профиля, а не по потенциально коллидирующему hashCode. */
class LocalGameRepository(context: Context) : ObjectiveRepository, StoryRepository, ProgressionRepository {
    private val prefs = context.applicationContext.getSharedPreferences("everfall_game_data_v1", Context.MODE_PRIVATE)

    override fun getObjectives(profileId: String): List<GameObjective> =
        readArray(key("objectives", profileId)).mapNotNull { runCatching { it.toObjective() }.getOrNull() }
    override fun saveObjective(profileId: String, objective: GameObjective) {
        val values = getObjectives(profileId).filterNot { it.id == objective.id } + objective
        writeArray(key("objectives", profileId), JSONArray().apply { values.forEach { put(it.toJson()) } })
    }
    override fun deleteObjective(profileId: String, objectiveId: String) {
        writeArray(key("objectives", profileId), JSONArray().apply {
            getObjectives(profileId).filterNot { it.id == objectiveId }.forEach { put(it.toJson()) }
        })
    }

    override fun getStoryRecords(profileId: String): List<StoryRecord> =
        readArray(key("story", profileId)).mapNotNull { runCatching { it.toStory() }.getOrNull() }
    override fun saveStoryRecord(record: StoryRecord) {
        val values = getStoryRecords(record.profileId).filterNot { it.id == record.id } + record
        writeArray(key("story", record.profileId), JSONArray().apply { values.forEach { put(it.toJson()) } })
    }
    override fun deleteStoryRecord(profileId: String, recordId: String) {
        writeArray(key("story", profileId), JSONArray().apply {
            getStoryRecords(profileId).filterNot { it.id == recordId }.forEach { put(it.toJson()) }
        })
    }

    override fun getSnapshots(profileId: String, limit: Int): List<ProgressionSnapshot> =
        readArray(key("progress", profileId)).mapNotNull { runCatching { it.toSnapshot() }.getOrNull() }
            .sortedByDescending { it.capturedAtEpochMillis }.take(limit.coerceIn(1, 500))
    override fun saveSnapshot(snapshot: ProgressionSnapshot) {
        val values = getSnapshots(snapshot.profileId, 500).filterNot { it.id == snapshot.id } + snapshot
        writeArray(key("progress", snapshot.profileId), JSONArray().apply {
            values.sortedByDescending { it.capturedAtEpochMillis }.take(500).forEach { put(it.toJson()) }
        })
    }
    override fun deleteSnapshot(profileId: String, snapshotId: String) {
        writeArray(key("progress", profileId), JSONArray().apply {
            getSnapshots(profileId, 500).filterNot { it.id == snapshotId }.forEach { put(it.toJson()) }
        })
    }

    private fun key(type: String, profileId: String): String {
        val encoded = Base64.encodeToString(profileId.toByteArray(Charsets.UTF_8), Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
        return "${type}_$encoded"
    }
    private fun readArray(key: String) = runCatching { JSONArray(prefs.getString(key, "[]") ?: "[]") }.getOrElse { JSONArray() }
    private fun writeArray(key: String, value: JSONArray) { prefs.edit().putString(key, value.toString()).apply() }
}

private fun GameObjective.toJson() = JSONObject().apply {
    put("id", id); put("title", title); put("description", description); put("category", category)
    put("priority", priority); put("status", status.name); put("prerequisites", JSONArray(prerequisites.toList()))
    put("evidence", evidence.name); put("source", source?.toJson())
}
private fun JSONObject.toObjective() = GameObjective(
    id = getString("id"), title = getString("title"), description = optString("description"),
    category = optString("category"), priority = optInt("priority", 50),
    status = enumValueOfOr(ObjectiveStatus.UNKNOWN, optString("status")),
    prerequisites = optJSONArray("prerequisites").toStringSet(),
    evidence = enumValueOfOr(EvidenceStatus.UNKNOWN, optString("evidence")),
    source = optJSONObject("source")?.toSource()
)
private fun StoryRecord.toJson() = JSONObject().apply {
    put("id", id); put("profileId", profileId); put("type", type.name); put("title", title)
    put("description", description); put("orderIndex", orderIndex ?: JSONObject.NULL)
    put("occurredAt", occurredAtEpochMillis ?: JSONObject.NULL); put("evidence", evidence.name)
    put("source", source?.toJson()); put("related", JSONArray(relatedRecordIds.toList()))
}
private fun JSONObject.toStory() = StoryRecord(
    id = getString("id"), profileId = getString("profileId"),
    type = enumValueOfOr(StoryRecordType.NOTE, optString("type")), title = getString("title"),
    description = optString("description"),
    orderIndex = if (isNull("orderIndex")) null else optLong("orderIndex"),
    occurredAtEpochMillis = if (isNull("occurredAt")) null else optLong("occurredAt"),
    evidence = enumValueOfOr(EvidenceStatus.UNKNOWN, optString("evidence")),
    source = optJSONObject("source")?.toSource(), relatedRecordIds = optJSONArray("related").toStringSet()
)
private fun ProgressionSnapshot.toJson() = JSONObject().apply {
    put("id", id); put("profileId", profileId); put("capturedAt", capturedAtEpochMillis)
    put("level", level ?: JSONObject.NULL); put("mastery", masteryLevel ?: JSONObject.NULL)
    put("attributes", JSONArray().apply { attributes.forEach { put(it.toJson()) } })
    put("abilities", JSONArray().apply { abilities.forEach { put(it.toJson()) } })
    put("equipment", JSONArray().apply { equipment.forEach { put(it.toJson()) } }); put("note", note)
}
private fun JSONObject.toSnapshot() = ProgressionSnapshot(
    id = getString("id"), profileId = getString("profileId"), capturedAtEpochMillis = optLong("capturedAt"),
    level = if (isNull("level")) null else optInt("level"),
    masteryLevel = if (isNull("mastery")) null else optInt("mastery"),
    attributes = optJSONArray("attributes").toListSafe { it.toAttribute() },
    abilities = optJSONArray("abilities").toListSafe { it.toAbility() },
    equipment = optJSONArray("equipment").toListSafe { it.toEquipment() }, note = optString("note")
)
private fun AttributeValue.toJson() = JSONObject().apply {
    put("kind", kind.name); put("label", label); put("value", value); put("evidence", evidence.name)
}
private fun JSONObject.toAttribute() = AttributeValue(
    enumValueOfOr(AttributeKind.OTHER, optString("kind")), optString("label"), optDouble("value"),
    enumValueOfOr(EvidenceStatus.UNKNOWN, optString("evidence"))
)
private fun Ability.toJson() = JSONObject().apply {
    put("id", id); put("name", name); put("description", description); put("level", levelRequirement ?: JSONObject.NULL)
    put("passive", isPassive); put("source", source?.toJson()); put("evidence", evidence.name)
}
private fun JSONObject.toAbility() = Ability(
    getString("id"), getString("name"), optString("description"),
    if (isNull("level")) null else optInt("level"), optBoolean("passive"),
    optJSONObject("source")?.toSource(), enumValueOfOr(EvidenceStatus.UNKNOWN, optString("evidence"))
)
private fun EquipmentItem.toJson() = JSONObject().apply {
    put("id", id); put("name", name); put("slot", slot); put("notes", notes); put("evidence", evidence.name)
    put("attributes", JSONObject().apply { this@toJson.attributes.forEach { (k, v) -> put(k, v) } })
}
private fun JSONObject.toEquipment(): EquipmentItem {
    val attrs = mutableMapOf<String, Double>()
    optJSONObject("attributes")?.let { obj ->
        val keys = obj.keys()
        while (keys.hasNext()) { val key = keys.next(); attrs[key] = obj.optDouble(key) }
    }
    return EquipmentItem(getString("id"), getString("name"), optString("slot"), attrs, optString("notes"),
        enumValueOfOr(EvidenceStatus.UNKNOWN, optString("evidence")))
}
private fun SourceReference.toJson() = JSONObject().apply {
    put("title", title); put("uri", uri); put("accessedAt", accessedAt ?: JSONObject.NULL)
}
private fun JSONObject.toSource() = SourceReference(
    optString("title"), optString("uri"), if (isNull("accessedAt")) null else optString("accessedAt")
)
private fun JSONArray?.toStringSet(): Set<String> = this?.let { array ->
    buildSet { for (i in 0 until array.length()) add(array.optString(i)) }
} ?: emptySet()
private fun <T> JSONArray?.toListSafe(mapper: (JSONObject) -> T): List<T> {
    if (this == null) return emptyList()
    return buildList { for (i in 0 until length()) optJSONObject(i)?.let { obj -> runCatching { add(mapper(obj)) } } }
}
private inline fun <reified T : Enum<T>> enumValueOfOr(fallback: T, value: String): T =
    runCatching { enumValueOf<T>(value) }.getOrDefault(fallback)
