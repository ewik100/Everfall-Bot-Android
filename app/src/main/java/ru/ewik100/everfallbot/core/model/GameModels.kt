package ru.ewik100.everfallbot.core.model

/**
 * Общие доменные модели Everfall Bot.
 * Эти типы не зависят от Android UI, OCR или конкретного способа получения игровых данных.
 */

enum class EvidenceStatus { VERIFIED, HISTORICAL, HYPOTHESIS, UNKNOWN }

data class SourceReference(
    val title: String,
    val uri: String,
    val accessedAt: String? = null
)

data class KnowledgeEntry(
    val id: String,
    val category: String,
    val title: String,
    val body: String,
    val evidence: EvidenceStatus,
    val sources: List<SourceReference> = emptyList(),
    val gameVersion: String? = null,
    val tags: Set<String> = emptySet()
)

enum class AttributeKind { STRENGTH, ENDURANCE, AGILITY, MASTERY, OTHER }

data class AttributeValue(
    val kind: AttributeKind,
    val label: String,
    val value: Double,
    val evidence: EvidenceStatus = EvidenceStatus.UNKNOWN
)

data class Ability(
    val id: String,
    val name: String,
    val description: String = "",
    val levelRequirement: Int? = null,
    val isPassive: Boolean = false,
    val source: SourceReference? = null,
    val evidence: EvidenceStatus = EvidenceStatus.UNKNOWN
)

data class EquipmentItem(
    val id: String,
    val name: String,
    val slot: String = "",
    val attributes: Map<String, Double> = emptyMap(),
    val notes: String = "",
    val evidence: EvidenceStatus = EvidenceStatus.UNKNOWN
)

data class HeroDefinition(
    val id: String,
    val name: String,
    val role: String = "",
    val description: String = "",
    val abilities: List<Ability> = emptyList(),
    val attributes: List<AttributeValue> = emptyList(),
    val evidence: EvidenceStatus = EvidenceStatus.UNKNOWN,
    val sources: List<SourceReference> = emptyList()
)

data class PlayerProfile(
    val id: String,
    val displayName: String,
    val heroId: String? = null,
    val heroName: String = "",
    val level: Int? = null,
    val masteryLevel: Int? = null,
    val gameMode: String = "",
    val attributes: List<AttributeValue> = emptyList(),
    val abilities: List<Ability> = emptyList(),
    val equipment: List<EquipmentItem> = emptyList(),
    val freeAttributePoints: Int = 0,
    val currentGoalId: String? = null,
    val notes: String = "",
    val updatedAtEpochMillis: Long = System.currentTimeMillis()
)

data class ProgressionSnapshot(
    val id: String,
    val profileId: String,
    val capturedAtEpochMillis: Long,
    val level: Int?,
    val masteryLevel: Int?,
    val attributes: List<AttributeValue>,
    val abilities: List<Ability>,
    val equipment: List<EquipmentItem>,
    val note: String = ""
)

enum class StoryRecordType { CHAPTER, QUEST, DIALOGUE, CHARACTER, LOCATION, EVENT, DISCOVERY, NOTE }

data class StoryRecord(
    val id: String,
    val profileId: String,
    val type: StoryRecordType,
    val title: String,
    val description: String,
    val orderIndex: Long? = null,
    val occurredAtEpochMillis: Long? = null,
    val evidence: EvidenceStatus = EvidenceStatus.UNKNOWN,
    val source: SourceReference? = null,
    val relatedRecordIds: Set<String> = emptySet()
)

enum class ObjectiveStatus { AVAILABLE, ACTIVE, COMPLETED, BLOCKED, UNKNOWN }

data class GameObjective(
    val id: String,
    val title: String,
    val description: String = "",
    val category: String = "",
    val priority: Int = 50,
    val status: ObjectiveStatus = ObjectiveStatus.UNKNOWN,
    val prerequisites: Set<String> = emptySet(),
    val evidence: EvidenceStatus = EvidenceStatus.UNKNOWN,
    val source: SourceReference? = null
)

enum class GameSignalType { TEXT_OBSERVED, SCREEN_CHANGED, MATCH_STARTED, MATCH_ENDED, OBJECTIVE_HINT, UNKNOWN }

data class GameSignal(
    val id: String,
    val type: GameSignalType,
    val packageName: String,
    val text: String,
    val capturedAtEpochMillis: Long,
    val confidence: Float,
    val sourceDescription: String
)

data class ObservationSnapshot(
    val targetPackage: String?,
    val observedText: List<String>,
    val signals: List<GameSignal>,
    val capturedAtEpochMillis: Long,
    val isPaused: Boolean = false
)

data class PlanStep(
    val id: String,
    val objectiveId: String?,
    val title: String,
    val instruction: String,
    val rationale: String,
    val priority: Int,
    val evidence: EvidenceStatus,
    val requiresUserConfirmation: Boolean = true
)
