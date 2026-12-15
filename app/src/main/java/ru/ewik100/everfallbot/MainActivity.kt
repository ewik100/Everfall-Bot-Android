package ru.ewik100.everfallbot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import ru.ewik100.everfallbot.data.EvidenceLevel
import ru.ewik100.everfallbot.data.KnowledgeRepository
import ru.ewik100.everfallbot.recommendation.PlayerProfile
import ru.ewik100.everfallbot.recommendation.RecommendationEngine

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent { EverfallBotApp() }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EverfallBotApp() {
    var hero by remember { mutableStateOf("") }
    var levelText by remember { mutableStateOf("") }
    var mode by remember { mutableStateOf("") }
    var goal by remember { mutableStateOf("") }
    var showKnowledge by remember { mutableStateOf(false) }
    var refresh by remember { mutableIntStateOf(0) }

    val level = levelText.toIntOrNull()?.takeIf { it > 0 }
    val profile = PlayerProfile(hero.trim(), level, mode.trim(), goal.trim())
    val recommendations = remember(profile, refresh) { RecommendationEngine.build(profile) }

    MaterialTheme(colorScheme = darkColorScheme()) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text("Everfall Bot") },
                    actions = {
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
                    items(KnowledgeRepository.facts) { fact ->
                        Card {
                            Column(Modifier.padding(14.dp)) {
                                Text(fact.title, style = MaterialTheme.typography.titleMedium)
                                Text(fact.text, modifier = Modifier.padding(top = 6.dp))
                                Text("Источник: ${fact.sourceName}", style = MaterialTheme.typography.labelMedium,
                                    modifier = Modifier.padding(top = 8.dp))
                                fact.note?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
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
                            levelText, { levelText = it.filter(Char::isDigit).take(2) },
                            label = { Text("Уровень") }, modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        OutlinedTextField(mode, { mode = it }, label = { Text("Режим игры") }, modifier = Modifier.fillMaxWidth())
                    }
                    item {
                        OutlinedTextField(goal, { goal = it }, label = { Text("Текущая цель") }, modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item {
                        Button(onClick = { refresh++ }, modifier = Modifier.fillMaxWidth()) {
                            Text("Составить рекомендации")
                        }
                    }
                    item { Text("Что делать дальше", style = MaterialTheme.typography.headlineSmall) }
                    items(recommendations) { rec ->
                        Card {
                            Column(Modifier.padding(14.dp)) {
                                Text(rec.title, style = MaterialTheme.typography.titleMedium)
                                Text(rec.action, modifier = Modifier.padding(top = 6.dp))
                                Text(rec.reason, modifier = Modifier.padding(top = 6.dp))
                                val label = when (rec.evidence) {
                                    EvidenceLevel.VERIFIED_SOURCE -> "🟢 Подтверждено справочником"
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
                            "Управление через Accessibility пока находится в режиме наблюдения. Автоматические нажатия не включены.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                }
            }
        }
    }
}
