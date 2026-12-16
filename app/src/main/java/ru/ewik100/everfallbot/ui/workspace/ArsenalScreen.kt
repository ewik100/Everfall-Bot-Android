package ru.ewik100.everfallbot.ui.workspace

import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.json.JSONArray
import org.json.JSONObject
import ru.ewik100.everfallbot.core.engine.BuildEngine
import ru.ewik100.everfallbot.core.model.*
import java.util.UUID

private enum class ArsenalKind(val title: String) {
    HERO("Герой"), ABILITY("Способность"), EQUIPMENT("Предмет"), BUILD("Сборка")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ArsenalScreen(profileId: String) {
    val context = LocalContext.current
    val store = remember(context) { ArsenalStore(context) }
    var refresh by remember { mutableIntStateOf(0) }
    var kind by remember { mutableStateOf(ArsenalKind.HERO) }
    var dialog by remember { mutableStateOf(false) }
    var name by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var roleOrSlot by remember { mutableStateOf("") }
    var heroId by remember { mutableStateOf("") }
    var abilityIds by remember { mutableStateOf("") }
    var equipmentIds by remember { mutableStateOf("") }
    var weights by remember { mutableStateOf("Сила=1, Выносливость=1") }
    var evidence by remember { mutableStateOf(EvidenceStatus.UNKNOWN) }

    val heroes = remember(refresh) { store.heroes() }
    val abilities = remember(refresh) { store.abilities() }
    val equipment = remember(refresh) { store.equipment() }
    val builds = remember(refresh, profileId) { store.builds(profileId) }

    LazyColumn(
        Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text("Арсенал и конструктор сборок", style = MaterialTheme.typography.headlineSmall,
                modifier = Modifier.semantics { heading() })
            Text("Каталог создаётся из твоих данных. Бот не добавляет выдуманных героев, способностей и предметов.")
        }
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                ArsenalKind.entries.forEach { option ->
                    FilterChip(selected = kind == option, onClick = { kind = option }, label = { Text(option.title) })
                }
            }
        }
        item {
            Button(onClick = {
                name = ""; description = ""; roleOrSlot = ""; heroId = ""; abilityIds = ""; equipmentIds = ""
                dialog = true
            }, modifier = Modifier.fillMaxWidth()) { Text("Добавить: ${kind.title.lowercase()}") }
        }
        item { Text("Герои · ${heroes.size}", style = MaterialTheme.typography.titleLarge) }
        items(heroes, key = { "hero-${it.id}" }) { hero ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text(hero.name, style = MaterialTheme.typography.titleMedium)
                    Text("ID: ${hero.id} · Роль: ${hero.role.ifBlank { "не указана" }}")
                    Text(hero.description)
                    Text("Достоверность: ${arsenalEvidence(hero.evidence)}")
                    TextButton(onClick = { store.deleteHero(hero.id); refresh++ }) { Text("Удалить") }
                }
            }
        }
        item { Text("Способности · ${abilities.size}", style = MaterialTheme.typography.titleLarge) }
        items(abilities, key = { "ability-${it.id}" }) { ability ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text(ability.name, style = MaterialTheme.typography.titleMedium)
                    Text("ID: ${ability.id} · ${if (ability.isPassive) "Пассивная" else "Активная"}")
                    Text(ability.description)
                    Text("Требуемый уровень: ${ability.levelRequirement ?: "не указан"}")
                    TextButton(onClick = { store.deleteAbility(ability.id); refresh++ }) { Text("Удалить") }
                }
            }
        }
        item { Text("Экипировка · ${equipment.size}", style = MaterialTheme.typography.titleLarge) }
        items(equipment, key = { "equipment-${it.id}" }) { item ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text(item.name, style = MaterialTheme.typography.titleMedium)
                    Text("ID: ${item.id} · Слот: ${item.slot.ifBlank { "не указан" }}")
                    Text(item.attributes.entries.joinToString(" · ") { "${it.key}: ${it.value}" })
                    Text(item.notes)
                    TextButton(onClick = { store.deleteEquipment(item.id); refresh++ }) { Text("Удалить") }
                }
            }
        }
        item { Text("Сохранённые сборки · ${builds.size}", style = MaterialTheme.typography.titleLarge) }
        items(builds, key = { "build-${it.id}" }) { build ->
            val evaluation = remember(build, heroes, abilities, equipment) {
                BuildEngine.evaluate(build, heroes, abilities, equipment)
            }
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text(build.name, style = MaterialTheme.typography.titleMedium)
                    Text("Герой ID: ${build.heroId}")
                    Text("Способности: ${build.abilityIds.size} · предметы: ${build.equipmentIds.size}")
                    Text("Условная оценка: ${"%.2f".format(evaluation.score)}")
                    evaluation.explanation.forEach { Text(it, style = MaterialTheme.typography.bodySmall) }
                    evaluation.issues.forEach { Text("⚠ ${it.message}", color = if (it.blocking) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.tertiary) }
                    TextButton(onClick = {
                        val suggested = BuildEngine.suggestEquipment(build.attributeWeights, equipment)
                        store.saveBuild(build.copy(equipmentIds = suggested.map { it.id }, updatedAtEpochMillis = System.currentTimeMillis()))
                        refresh++
                    }, enabled = build.attributeWeights.isNotEmpty() && equipment.isNotEmpty()) { Text("Подобрать экипировку") }
                    TextButton(onClick = { store.deleteBuild(build.id); refresh++ }) { Text("Удалить сборку") }
                }
            }
        }
        item {
            if (heroes.isEmpty() || abilities.isEmpty() || equipment.isEmpty()) {
                Text("Начни с добавления героя, затем внеси способности и предметы. После этого создай сборку, указав их ID.")
            }
        }
    }

    if (dialog) {
        AlertDialog(
            onDismissRequest = { dialog = false },
            title = { Text("Новая запись · ${kind.title}") },
            text = {
                Column(Modifier.heightIn(max = 500.dp).verticalScroll(rememberScrollState())) {
                    OutlinedTextField(name, { name = it }, label = { Text("Название") }, modifier = Modifier.fillMaxWidth())
                    when (kind) {
                        ArsenalKind.HERO -> {
                            OutlinedTextField(roleOrSlot, { roleOrSlot = it }, label = { Text("Роль (если известна)") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(description, { description = it }, label = { Text("Описание") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                        }
                        ArsenalKind.ABILITY -> {
                            OutlinedTextField(description, { description = it }, label = { Text("Описание способности") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                            OutlinedTextField(roleOrSlot, { roleOrSlot = it.filter(Char::isDigit).take(3) }, label = { Text("Требуемый уровень (необязательно)") }, modifier = Modifier.fillMaxWidth())
                        }
                        ArsenalKind.EQUIPMENT -> {
                            OutlinedTextField(roleOrSlot, { roleOrSlot = it }, label = { Text("Слот") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(description, { description = it }, label = { Text("Параметры: Сила=4, Ловкость=2") }, modifier = Modifier.fillMaxWidth())
                        }
                        ArsenalKind.BUILD -> {
                            OutlinedTextField(heroId, { heroId = it }, label = { Text("ID героя") }, modifier = Modifier.fillMaxWidth())
                            Text("ID героев: ${heroes.joinToString { it.id }.ifBlank { "каталог пуст" }}", style = MaterialTheme.typography.bodySmall)
                            OutlinedTextField(abilityIds, { abilityIds = it }, label = { Text("ID способностей через запятую") }, modifier = Modifier.fillMaxWidth())
                            Text("ID способностей: ${abilities.joinToString { it.id }.ifBlank { "каталог пуст" }}", style = MaterialTheme.typography.bodySmall)
                            OutlinedTextField(equipmentIds, { equipmentIds = it }, label = { Text("ID предметов через запятую") }, modifier = Modifier.fillMaxWidth())
                            Text("ID предметов: ${equipment.joinToString { it.id }.ifBlank { "каталог пуст" }}", style = MaterialTheme.typography.bodySmall)
                            OutlinedTextField(weights, { weights = it }, label = { Text("Веса: Сила=2, Ловкость=1") }, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(description, { description = it }, label = { Text("Заметки к сборке") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                        }
                    }
                    if (kind != ArsenalKind.BUILD) {
                        Text("Достоверность")
                        EvidenceStatus.entries.forEach { status ->
                            Row {
                                RadioButton(evidence == status, { evidence = status })
                                Text(arsenalEvidence(status), modifier = Modifier.padding(top = 12.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.isNotBlank()) {
                        val id = UUID.randomUUID().toString()
                        when (kind) {
                            ArsenalKind.HERO -> store.saveHero(HeroDefinition(id, name.trim(), roleOrSlot.trim(), description.trim(), evidence = evidence))
                            ArsenalKind.ABILITY -> store.saveAbility(Ability(id, name.trim(), description.trim(), roleOrSlot.toIntOrNull(), evidence = evidence))
                            ArsenalKind.EQUIPMENT -> store.saveEquipment(EquipmentItem(id, name.trim(), roleOrSlot.trim(), parseWeights(description), evidence = evidence))
                            ArsenalKind.BUILD -> {
                                val parsedWeights = parseWeights(weights)
                                store.saveBuild(CharacterBuild(
                                    id, profileId, name.trim(), heroId.trim(),
                                    abilityIds.split(",").map { it.trim() }.filter { it.isNotBlank() },
                                    equipmentIds.split(",").map { it.trim() }.filter { it.isNotBlank() },
                                    parsedWeights, description.trim()
                                ))
                            }
                        }
                        refresh++
                        dialog = false
                    }
                }) { Text("Сохранить") }
            },
            dismissButton = { TextButton(onClick = { dialog = false }) { Text("Отмена") } }
        )
    }
}

private fun parseWeights(raw: String): Map<String, Double> = raw.split(",").mapNotNull { part ->
    val pair = part.split("=", limit = 2)
    if (pair.size != 2) null else pair[0].trim().takeIf { it.isNotBlank() }
        ?.let { key -> pair[1].trim().toDoubleOrNull()?.takeIf { it.isFinite() }?.let { key to it } }
}.toMap()

private fun arsenalEvidence(status: EvidenceStatus) = when (status) {
    EvidenceStatus.VERIFIED -> "Подтверждено"
    EvidenceStatus.HISTORICAL -> "Исторический источник"
    EvidenceStatus.HYPOTHESIS -> "Гипотеза"
    EvidenceStatus.UNKNOWN -> "Неизвестно"
}

private class ArsenalStore(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("everfall_arsenal_v1", Context.MODE_PRIVATE)
    private fun array(key: String) = runCatching { JSONArray(prefs.getString(key, "[]") ?: "[]") }.getOrElse { JSONArray() }
    private fun write(key: String, data: JSONArray) { prefs.edit().putString(key, data.toString()).apply() }
    private fun idArray(values: List<JSONObject>) = JSONArray().apply { values.forEach { put(it) } }
    private fun objects(key: String) = buildList {
        val a = array(key); for (i in 0 until a.length()) a.optJSONObject(i)?.let(::add)
    }
    private fun save(key: String, id: String, value: JSONObject) {
        write(key, idArray(objects(key).filterNot { it.optString("id") == id } + value))
    }
    private fun delete(key: String, id: String) { write(key, idArray(objects(key).filterNot { it.optString("id") == id })) }

    fun heroes() = objects("heroes").mapNotNull { runCatching {
        HeroDefinition(it.getString("id"), it.getString("name"), it.optString("role"), it.optString("description"),
            evidence = evidence(it.optString("evidence")))
    }.getOrNull() }
    fun abilities() = objects("abilities").mapNotNull { runCatching {
        Ability(it.getString("id"), it.getString("name"), it.optString("description"),
            if (it.isNull("level")) null else it.optInt("level"), it.optBoolean("passive"),
            evidence = evidence(it.optString("evidence")))
    }.getOrNull() }
    fun equipment() = objects("equipment").mapNotNull { runCatching {
        EquipmentItem(it.getString("id"), it.getString("name"), it.optString("slot"), readWeights(it.optJSONObject("attributes")),
            it.optString("notes"), evidence(it.optString("evidence")))
    }.getOrNull() }
    fun builds(profileId: String) = objects("builds").mapNotNull { runCatching {
        CharacterBuild(it.getString("id"), it.getString("profileId"), it.getString("name"), it.getString("heroId"),
            strings(it.optJSONArray("abilities")), strings(it.optJSONArray("equipment")), readWeights(it.optJSONObject("weights")),
            it.optString("notes"), evidence(it.optString("evidence")), it.optLong("updated"))
    }.getOrNull() }.filter { it.profileId == profileId }

    fun saveHero(hero: HeroDefinition) = save("heroes", hero.id, JSONObject().apply {
        put("id", hero.id); put("name", hero.name); put("role", hero.role); put("description", hero.description); put("evidence", hero.evidence.name)
    })
    fun saveAbility(value: Ability) = save("abilities", value.id, JSONObject().apply {
        put("id", value.id); put("name", value.name); put("description", value.description)
        put("level", value.levelRequirement ?: JSONObject.NULL); put("passive", value.isPassive); put("evidence", value.evidence.name)
    })
    fun saveEquipment(value: EquipmentItem) = save("equipment", value.id, JSONObject().apply {
        put("id", value.id); put("name", value.name); put("slot", value.slot); put("notes", value.notes)
        put("attributes", weightsJson(value.attributes)); put("evidence", value.evidence.name)
    })
    fun saveBuild(value: CharacterBuild) = save("builds", value.id, JSONObject().apply {
        put("id", value.id); put("profileId", value.profileId); put("name", value.name); put("heroId", value.heroId)
        put("abilities", JSONArray(value.abilityIds)); put("equipment", JSONArray(value.equipmentIds))
        put("weights", weightsJson(value.attributeWeights)); put("notes", value.notes); put("evidence", value.evidence.name)
        put("updated", value.updatedAtEpochMillis)
    })
    fun deleteHero(id: String) = delete("heroes", id)
    fun deleteAbility(id: String) = delete("abilities", id)
    fun deleteEquipment(id: String) = delete("equipment", id)
    fun deleteBuild(id: String) = delete("builds", id)

    private fun evidence(value: String) = runCatching { EvidenceStatus.valueOf(value) }.getOrDefault(EvidenceStatus.UNKNOWN)
    private fun strings(a: JSONArray?) = a?.let { buildList { for (i in 0 until it.length()) add(it.optString(i)) } } ?: emptyList()
    private fun readWeights(o: JSONObject?) = buildMap {
        if (o != null) { val keys = o.keys(); while (keys.hasNext()) { val key = keys.next(); val value = o.optDouble(key, Double.NaN); if (value.isFinite()) put(key, value) } }
    }
    private fun weightsJson(values: Map<String, Double>) = JSONObject().apply { values.forEach { (k, v) -> if (v.isFinite()) put(k, v) } }
}
