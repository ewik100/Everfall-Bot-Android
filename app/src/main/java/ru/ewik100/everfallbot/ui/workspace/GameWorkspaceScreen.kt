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
import ru.ewik100.everfallbot.core.engine.ProgressionAnalyzer
import ru.ewik100.everfallbot.core.engine.ProgressionPlanner
import ru.ewik100.everfallbot.core.engine.StoryGraph
import ru.ewik100.everfallbot.core.model.*
import ru.ewik100.everfallbot.data.local.LocalGameRepository
import java.util.UUID

private enum class WorkspaceTab(val label: String) {
    OVERVIEW("Обзор"), OBJECTIVES("Цели"), STORY("Сюжет"), PROGRESS("Развитие"), ARSENAL("Арсенал")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GameWorkspaceScreen(onBack: () -> Unit) {
    val context = LocalContext.current
    val repository = remember(context) { LocalGameRepository(context) }
    val prefs = remember(context) { context.getSharedPreferences("everfall_workspace_profile", Context.MODE_PRIVATE) }
    var profileName by remember { mutableStateOf(prefs.getString("name", "Мой профиль") ?: "Мой профиль") }
    var heroName by remember { mutableStateOf(prefs.getString("hero", "") ?: "") }
    var levelText by remember { mutableStateOf(prefs.getString("level", "") ?: "") }
    var strengthText by remember { mutableStateOf(prefs.getString("strength", "") ?: "") }
    var enduranceText by remember { mutableStateOf(prefs.getString("endurance", "") ?: "") }
    var agilityText by remember { mutableStateOf(prefs.getString("agility", "") ?: "") }
    var masteryText by remember { mutableStateOf(prefs.getString("mastery", "") ?: "") }
    var tab by remember { mutableStateOf(WorkspaceTab.OVERVIEW) }
    var refresh by remember { mutableIntStateOf(0) }
    var dialog by remember { mutableStateOf<String?>(null) }
    var titleInput by remember { mutableStateOf("") }
    var bodyInput by remember { mutableStateOf("") }
    var categoryInput by remember { mutableStateOf("") }
    var priorityInput by remember { mutableStateOf("50") }
    var evidenceInput by remember { mutableStateOf(EvidenceStatus.UNKNOWN) }

    val profileId = "default-local-profile"
    val profile = remember(profileName, heroName, levelText, strengthText, enduranceText, agilityText, masteryText) {
        PlayerProfile(
            id = profileId, displayName = profileName, heroName = heroName,
            level = levelText.toIntOrNull(), masteryLevel = masteryText.toIntOrNull(),
            attributes = listOf(
                attr(AttributeKind.STRENGTH, "Сила", strengthText),
                attr(AttributeKind.ENDURANCE, "Выносливость", enduranceText),
                attr(AttributeKind.AGILITY, "Ловкость", agilityText),
                attr(AttributeKind.MASTERY, "Мастерство", masteryText)
            ).filterNotNull()
        )
    }
    val objectives = remember(refresh) { repository.getObjectives(profileId) }
    val story = remember(refresh) { StoryGraph.timeline(repository.getStoryRecords(profileId)) }
    val snapshots = remember(refresh) { repository.getSnapshots(profileId) }

    LaunchedEffect(profileName, heroName, levelText, strengthText, enduranceText, agilityText, masteryText) {
        prefs.edit().putString("name", profileName).putString("hero", heroName).putString("level", levelText)
            .putString("strength", strengthText).putString("endurance", enduranceText)
            .putString("agility", agilityText).putString("mastery", masteryText).apply()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Everfall Bot · Рабочая область") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Назад") } }
            )
        },
        bottomBar = {
            NavigationBar {
                WorkspaceTab.entries.forEach { item ->
                    NavigationBarItem(
                        selected = tab == item,
                        onClick = { tab = item },
                        icon = { Text(when (item) { WorkspaceTab.OVERVIEW -> "⌂"; WorkspaceTab.OBJECTIVES -> "✓"; WorkspaceTab.STORY -> "◷"; WorkspaceTab.PROGRESS -> "↗"; WorkspaceTab.ARSENAL -> "⚙" }) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { padding ->
        Column(Modifier.fillMaxSize().padding(padding)) {
            when (tab) {
                WorkspaceTab.OVERVIEW -> OverviewTab(
                    profileName, { profileName = it }, heroName, { heroName = it },
                    levelText, { levelText = it }, strengthText, { strengthText = it },
                    enduranceText, { enduranceText = it }, agilityText, { agilityText = it },
                    masteryText, { masteryText = it }, objectives.size, story.size, snapshots.size,
                    onCapture = {
                        repository.saveSnapshot(ProgressionSnapshot(
                            id = UUID.randomUUID().toString(), profileId = profileId,
                            capturedAtEpochMillis = System.currentTimeMillis(),
                            level = levelText.toIntOrNull(), masteryLevel = masteryText.toIntOrNull(),
                            attributes = profile.attributes, abilities = emptyList(), equipment = emptyList(),
                            note = "Снимок создан из текущего профиля"
                        ))
                        refresh++
                        tab = WorkspaceTab.PROGRESS
                    }
                )
                WorkspaceTab.OBJECTIVES -> ObjectivesTab(
                    objectives = objectives,
                    onAdd = { dialog = "objective"; titleInput = ""; bodyInput = ""; categoryInput = ""; priorityInput = "50" },
                    onToggle = { objective ->
                        repository.saveObjective(profileId, objective.copy(
                            status = if (objective.status == ObjectiveStatus.COMPLETED) ObjectiveStatus.ACTIVE else ObjectiveStatus.COMPLETED
                        ))
                        refresh++
                    },
                    onDelete = { repository.deleteObjective(profileId, it); refresh++ },
                    profile = profile
                )
                WorkspaceTab.STORY -> StoryTab(
                    records = story,
                    onAdd = { dialog = "story"; titleInput = ""; bodyInput = ""; categoryInput = ""; evidenceInput = EvidenceStatus.UNKNOWN },
                    onDelete = { repository.deleteStoryRecord(profileId, it); refresh++ }
                )
                WorkspaceTab.ARSENAL -> ArsenalScreen(profileId)
                WorkspaceTab.PROGRESS -> ProgressTab(
                    snapshots = snapshots,
                    onCapture = {
                        repository.saveSnapshot(ProgressionSnapshot(
                            UUID.randomUUID().toString(), profileId, System.currentTimeMillis(),
                            levelText.toIntOrNull(), masteryText.toIntOrNull(), profile.attributes,
                            emptyList(), emptyList(), "Ручной снимок"
                        ))
                        refresh++
                    },
                    onDelete = { repository.deleteSnapshot(profileId, it); refresh++ }
                )
            }
        }
    }

    if (dialog != null) {
        AlertDialog(
            onDismissRequest = { dialog = null },
            title = { Text(if (dialog == "objective") "Новая цель" else "Новая сюжетная запись") },
            text = {
                Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState())) {
                    OutlinedTextField(titleInput, { titleInput = it }, label = { Text("Название") }, modifier = Modifier.fillMaxWidth())
                    OutlinedTextField(bodyInput, { bodyInput = it }, label = { Text("Описание / заметка") }, modifier = Modifier.fillMaxWidth(), minLines = 3)
                    if (dialog == "objective") {
                        OutlinedTextField(categoryInput, { categoryInput = it }, label = { Text("Категория") }, modifier = Modifier.fillMaxWidth())
                        OutlinedTextField(priorityInput, { priorityInput = it.filter(Char::isDigit).take(3) }, label = { Text("Приоритет 0–100") }, modifier = Modifier.fillMaxWidth())
                    } else {
                        Text("Достоверность")
                        EvidenceStatus.entries.forEach { value ->
                            Row {
                                RadioButton(evidenceInput == value, { evidenceInput = value })
                                Text(evidenceLabel(value), modifier = Modifier.padding(top = 12.dp))
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (titleInput.isNotBlank()) {
                        if (dialog == "objective") {
                            repository.saveObjective(profileId, GameObjective(
                                UUID.randomUUID().toString(), titleInput.trim(), bodyInput.trim(), categoryInput.trim(),
                                priorityInput.toIntOrNull()?.coerceIn(0, 100) ?: 50,
                                ObjectiveStatus.AVAILABLE, evidence = EvidenceStatus.UNKNOWN
                            ))
                        } else {
                            repository.saveStoryRecord(StoryRecord(
                                UUID.randomUUID().toString(), profileId, StoryRecordType.NOTE,
                                titleInput.trim(), bodyInput.trim(), occurredAtEpochMillis = System.currentTimeMillis(),
                                evidence = evidenceInput
                            ))
                        }
                        refresh++
                        dialog = null
                    }
                }) { Text("Сохранить") }
            },
            dismissButton = { TextButton(onClick = { dialog = null }) { Text("Отмена") } }
        )
    }
}

@Composable
private fun OverviewTab(
    profileName: String, onName: (String) -> Unit, hero: String, onHero: (String) -> Unit,
    level: String, onLevel: (String) -> Unit, strength: String, onStrength: (String) -> Unit,
    endurance: String, onEndurance: (String) -> Unit, agility: String, onAgility: (String) -> Unit,
    mastery: String, onMastery: (String) -> Unit, objectiveCount: Int, storyCount: Int,
    snapshotCount: Int, onCapture: () -> Unit
) {
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Профиль и состояние", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() }) }
        item { OutlinedTextField(profileName, onName, label = { Text("Название профиля") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(hero, onHero, label = { Text("Герой") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(level, { onLevel(it.filter(Char::isDigit).take(3)) }, label = { Text("Уровень") }, modifier = Modifier.fillMaxWidth()) }
        item { Text("Характеристики", style = MaterialTheme.typography.titleLarge) }
        item { OutlinedTextField(strength, { onStrength(it.filter(Char::isDigit).take(5)) }, label = { Text("Сила") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(endurance, { onEndurance(it.filter(Char::isDigit).take(5)) }, label = { Text("Выносливость") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(agility, { onAgility(it.filter(Char::isDigit).take(5)) }, label = { Text("Ловкость") }, modifier = Modifier.fillMaxWidth()) }
        item { OutlinedTextField(mastery, { onMastery(it.filter(Char::isDigit).take(5)) }, label = { Text("Мастерство / уровень мастерства") }, modifier = Modifier.fillMaxWidth()) }
        item {
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Состояние базы", style = MaterialTheme.typography.titleMedium)
                    Text("Целей: $objectiveCount · сюжетных записей: $storyCount · снимков развития: $snapshotCount")
                    Text("Данные сохраняются локально на устройстве.", style = MaterialTheme.typography.bodySmall)
                    Button(onClick = onCapture, modifier = Modifier.fillMaxWidth()) { Text("Сохранить снимок развития") }
                }
            }
        }
        item { Text("Важно: бот хранит твои наблюдения. Он не выводит неизвестные игровые формулы из предположений.", style = MaterialTheme.typography.bodySmall) }
    }
}

@Composable
private fun ObjectivesTab(
    objectives: List<GameObjective>, onAdd: () -> Unit, onToggle: (GameObjective) -> Unit,
    onDelete: (String) -> Unit, profile: PlayerProfile
) {
    val plan = remember(objectives, profile) { ProgressionPlanner.buildPlan(profile, objectives) }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Цели и маршрут развития", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() }) }
        item { Button(onClick = onAdd, modifier = Modifier.fillMaxWidth()) { Text("Добавить цель") } }
        item { Text("Следующие действия: ${plan.size}", style = MaterialTheme.typography.titleMedium) }
        items(plan, key = { it.id }) { step ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text(step.title, style = MaterialTheme.typography.titleMedium)
                    Text(step.instruction)
                    Text(step.rationale, style = MaterialTheme.typography.bodySmall)
                    Text("Достоверность: ${evidenceLabel(step.evidence)}")
                }
            }
        }
        if (objectives.isEmpty()) item { EmptyCard("Пока нет целей. Добавь сюжетную, исследовательскую или тренировочную задачу.") }
        items(objectives, key = { it.id }) { objective ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text(objective.title, style = MaterialTheme.typography.titleMedium)
                    Text(objective.description.ifBlank { "Описание пока не добавлено." })
                    Text("Приоритет: ${objective.priority} · ${objective.status.name}")
                    Row {
                        TextButton(onClick = { onToggle(objective) }) { Text(if (objective.status == ObjectiveStatus.COMPLETED) "Вернуть в работу" else "Отметить выполненной") }
                        TextButton(onClick = { onDelete(objective.id) }) { Text("Удалить") }
                    }
                }
            }
        }
    }
}

@Composable
private fun StoryTab(records: List<StoryRecord>, onAdd: () -> Unit, onDelete: (String) -> Unit) {
    val issues = remember(records) { StoryGraph.validate(records) }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Хронология Sehel", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() }) }
        item { Text("Записывай главы, задания, диалоги, персонажей, места и открытия. Неподтверждённое отмечай как гипотезу.") }
        item { Button(onClick = onAdd, modifier = Modifier.fillMaxWidth()) { Text("Добавить событие или заметку") } }
        items(issues) { issue -> Text(issue, color = MaterialTheme.colorScheme.error) }
        if (records.isEmpty()) item { EmptyCard("Сюжетная хронология пока пуста. Добавленные записи будут храниться отдельно для этого профиля.") }
        items(records, key = { it.id }) { record ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text(record.title, style = MaterialTheme.typography.titleMedium)
                    Text(record.description.ifBlank { "Описание отсутствует." })
                    Text("Тип: ${record.type.name} · Достоверность: ${evidenceLabel(record.evidence)}", style = MaterialTheme.typography.labelMedium)
                    TextButton(onClick = { onDelete(record.id) }) { Text("Удалить запись") }
                }
            }
        }
    }
}

@Composable
private fun ProgressTab(
    snapshots: List<ProgressionSnapshot>, onCapture: () -> Unit, onDelete: (String) -> Unit
) {
    val comparison = remember(snapshots) {
        if (snapshots.size >= 2) runCatching { ProgressionAnalyzer.compare(snapshots[1], snapshots[0]) }.getOrNull() else null
    }
    LazyColumn(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
        item { Text("Развитие героя", style = MaterialTheme.typography.headlineSmall, modifier = Modifier.semantics { heading() }) }
        item { Text("Сохраняй снимки после изменений. Бот покажет разницу, но не будет приписывать характеристикам неподтверждённые эффекты.") }
        item { Button(onClick = onCapture, modifier = Modifier.fillMaxWidth()) { Text("Сохранить текущие характеристики") } }
        comparison?.let { result ->
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(14.dp)) {
                        Text("Сравнение двух последних снимков", style = MaterialTheme.typography.titleMedium)
                        result.levelDelta?.let { Text("Уровень: ${signed(it)}") }
                        result.masteryDelta?.let { Text("Мастерство: ${signed(it)}") }
                        result.attributeChanges.forEach { delta ->
                            Text("${delta.label}: ${delta.before ?: "—"} → ${delta.after ?: "—"} (${delta.delta?.let(::signed) ?: "изменено"})")
                        }
                        result.addedAbilities.forEach { Text("Новая способность: $it") }
                        result.removedAbilities.forEach { Text("Удалена способность: $it") }
                        result.addedEquipment.forEach { Text("Добавлена экипировка: $it") }
                        result.removedEquipment.forEach { Text("Убрана экипировка: $it") }
                    }
                }
            }
        }
        if (snapshots.isEmpty()) item { EmptyCard("История пока пуста. Первый снимок создаётся из профиля на вкладке «Обзор».") }
        items(snapshots, key = { it.id }) { snapshot ->
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(14.dp)) {
                    Text("Снимок · ${java.text.DateFormat.getDateTimeInstance().format(java.util.Date(snapshot.capturedAtEpochMillis))}", style = MaterialTheme.typography.titleSmall)
                    Text("Уровень: ${snapshot.level ?: "—"} · Мастерство: ${snapshot.masteryLevel ?: "—"}")
                    snapshot.attributes.forEach { Text("${it.label}: ${it.value}") }
                    TextButton(onClick = { onDelete(snapshot.id) }) { Text("Удалить снимок") }
                }
            }
        }
    }
}

@Composable
private fun EmptyCard(text: String) {
    Card(Modifier.fillMaxWidth()) { Text(text, Modifier.padding(16.dp), style = MaterialTheme.typography.bodyMedium) }
}
private fun attr(kind: AttributeKind, label: String, value: String): AttributeValue? =
    value.toDoubleOrNull()?.takeIf { it >= 0 }?.let { AttributeValue(kind, label, it) }
private fun evidenceLabel(value: EvidenceStatus) = when (value) {
    EvidenceStatus.VERIFIED -> "Подтверждено"
    EvidenceStatus.HISTORICAL -> "Исторический источник"
    EvidenceStatus.HYPOTHESIS -> "Гипотеза"
    EvidenceStatus.UNKNOWN -> "Неизвестно"
}
private fun signed(value: Int) = if (value > 0) "+$value" else value.toString()
private fun signed(value: Double) = if (value > 0) "+$value" else value.toString()
