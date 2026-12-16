package ru.ewik100.everfallbot.core.observation

import ru.ewik100.everfallbot.core.model.GameSignal
import ru.ewik100.everfallbot.core.model.GameSignalType
import java.util.Locale

/**
 * Нормализует текст, который Android реально предоставил AccessibilityService.
 * Здесь намеренно нет чтения памяти чужого процесса, обхода защиты или управления боем.
 */
data class SignalRule(
    val id: String,
    val phrases: Set<String>,
    val signalType: GameSignalType,
    val confidence: Float,
    val description: String
)

class ObservationPipeline(private val rules: List<SignalRule>) {
    fun analyze(
        packageName: String,
        visibleTexts: List<String>,
        capturedAtEpochMillis: Long
    ): List<GameSignal> {
        if (packageName.isBlank()) return emptyList()
        val normalized = visibleTexts
            .map { it.trim().lowercase(Locale.ROOT) }
            .filter { it.isNotBlank() }
        if (normalized.isEmpty()) return emptyList()

        return rules.mapNotNull { rule ->
            val matched = rule.phrases.any { phrase ->
                val needle = phrase.trim().lowercase(Locale.ROOT)
                needle.isNotEmpty() && normalized.any { it.contains(needle) }
            }
            if (!matched) null else GameSignal(
                id = "${rule.id}-$capturedAtEpochMillis",
                type = rule.signalType,
                packageName = packageName,
                text = visibleTexts.joinToString(" · ").take(2_000),
                capturedAtEpochMillis = capturedAtEpochMillis,
                confidence = rule.confidence.coerceIn(0f, 1f),
                sourceDescription = rule.description
            )
        }
    }
}
