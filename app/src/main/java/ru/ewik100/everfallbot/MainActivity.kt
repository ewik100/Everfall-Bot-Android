package ru.ewik100.everfallbot

import android.os.Bundle
import android.content.Context
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.ewik100.everfallbot.data.EvidenceLevel
import ru.ewik100.everfallbot.data.KnowledgeRepository
import ru.ewik100.everfallbot.recommendation.PlayerProfile
import ru.ewik100.everfallbot.recommendation.RecommendationEngine

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            var showWorkspace by remember { mutableStateOf(false) }
            if (showWorkspace) {
                ru.ewik100.everfallbot.ui.workspace.GameWorkspaceScreen { showWorkspace = false }
            } else {
                EverfallBotApp(onOpenWorkspace = { showWorkspace = true })
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EverfallBotApp(onOpenWorkspace: () -> Unit) {
    val context = LocalContext.current
    val preferences = remember(context) {
        context.getSharedPreferences("everfall_player_profile", Context.MODE_PRIVATE)
    }
    var hero by remember { mutableStateOf(preferences.getString("hero", "") ?: "") }
    var levelText by remember { mutableStateOf(preferences.getString("level", "") ?: "") }
    var mode by remember { mutableStateOf(preferences.getString("mode", "") ?: "") }
    var goal by remember { mutableStateOf(preferences.getString("goal", "") ?: "") }
    var attributes by remember { mutableStateOf(preferences.getString("attributes", "") ?: "") }
    var abilities by remember { mutableStateOf(preferences.getString("abilities", "") ?: "") }
    var equipment by remember { mutableStateOf(preferences.getString("equipment", "") ?: "") }
    var activity by remember { mutableStateOf(preferences.getString("activity", "") ?: "") }

    LaunchedEffect(hero, levelText, mode, goal, attributes, abilities, equipment, activity) {
        preferences.edit()
            .putString("hero", hero)
            .putString("level", levelText)
            .putString("mode", mode)
            .putString("goal", goal)
            .putString("attributes", attributes)
            .putString("abilities", abilities)
            .putString("equipment", equipment)
            .putString("activity", activity)
            .apply()
    }
    var showKnowledge by remember { mutableStateOf(false) }
    var knowledgeQuery by remember { mutableStateOf("") }
    val uriHandler = LocalUriHandler.current

    val level = levelText.toIntOrNull()?.takeIf { it > 0 }
    val profile = PlayerProfile(
        heroName = hero.trim(),
        level = level,
        gameMode = mode.trim(),
        currentGoal = goal.trim(),
        attributes = attributes.trim(),
        abilities = abilities.trim(),
        equipment = equipment.trim(),
        activity = activity.trim()
    )
    val recommendations = remember(profile) { RecommendationEngine.build(profile) }

    MaterialTheme(colorScheme = darkColorScheme()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Everfall Bot") },
                    actions = {
                        TextButton(onClick = onOpenWorkspace) { Text("Развитие") }
                        TextButton(onClick = { showKnowledge = !showKnowledge }) {
                            Text(if (showKnowledge) "Профиль" else "База знаний")
                        }
                    }
                )
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (showKnowledge) {
                    item { Text("Справочник Everfall", style = MaterialTheme.typography.headlineSmall) }
                    item {
                        Text("Сведения приведены по источникам и могут относиться к более ранним версиям игры.")
                    }
                    item {
                        OutlinedTextField(
                            knowledgeQuery,
                            { knowledgeQuery = it },
                            label = { Text("Поиск по справочнику") },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    items(KnowledgeRepository.facts.filter {
                        knowledgeQuery.isBlank() ||
                            it.title.contains(knowledgeQuery, ignoreCase = true) ||
                            it.text.contains(knowledgeQuery, ignoreCase = true)
                    }) { fact ->
                        Card {
                            Column(Modifier.padding(14.dp)) {
                                Text(fact.title, style = MaterialTheme.typography.titleMedium)
                                Text(fact.text, modifier = Modifier.padding(top = 6.dp))
                                Text("Источник: ${fact.sourceName}", style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(top = 8.dp))
                                fact.note?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                                TextButton(onClick = { uriHandler.openUri(fact.sourceUrl) }) {
                                    Text("Открыть источник")
                                }
                            }
                        }
                    }
                } else {
                    item {
                        Text("Профиль игрока", style = MaterialTheme.typography.headlineSmall)
                        Text("Заполни известные данные. Неизвестные поля можно оставить пустыми.")
                    }
                    item {
                        OutlinedTextField(hero, { hero = it }, label = { Text("Герой") }, modifier = Modifier.fillMaxWidth())
                    }
                    item {
                        OutlinedTextField(
                            levelText, { levelText = it.filter(Char::isDigit).take(3) },
                            label = { Text("Уровень") }, modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(mode, { mode = it }, label = { Text("Режим игры") }, modifier = Modifier.fillMaxWidth())
                    }
                    item {
                        OutlinedTextField(goal, { goal = it }, label = { Text("Ближайшая цель") }, modifier = Modifier.fillMaxWidth())
                    }
                    item {
                        OutlinedTextField(activity, { activity = it }, label = { Text("Текущая активность / место") }, modifier = Modifier.fillMaxWidth())
                    }
                    item {
                        OutlinedTextField(attributes, { attributes = it }, label = { Text("Характеристики") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                    }
                    item {
                        OutlinedTextField(abilities, { abilities = it }, label = { Text("Способности") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                    }
                    item {
                        OutlinedTextField(equipment, { equipment = it }, label = { Text("Экипировка") }, modifier = Modifier.fillMaxWidth(), minLines = 2)
                    }
                    item { Text("Рекомендации", style = MaterialTheme.typography.headlineSmall) }
                    items(recommendations) { rec ->
                        Card {
                            Column(Modifier.padding(14.dp)) {
                                Text(rec.title, style = MaterialTheme.typography.titleMedium)
                                Text(rec.action, modifier = Modifier.padding(top = 6.dp))
                                Text(rec.reason, modifier = Modifier.padding(top = 6.dp))
                                val label = when (rec.evidence) {
                                    EvidenceLevel.SOURCE_REFERENCE -> "🟢 Есть в источнике · версия требует сверки"
                                    EvidenceLevel.ESTIMATE -> "🟡 Предположение"
                                    EvidenceLevel.UNKNOWN -> "🔴 Недостаточно данных"
                                }
                                Text("$label · ${rec.source}", style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(top = 8.dp))
                            }
                        }
                    }
                    item {
                        Text(
                            "Управление через специальные возможности пока работает только как заготовка наблюдения. Автоматические действия ещё не реализованы.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}
