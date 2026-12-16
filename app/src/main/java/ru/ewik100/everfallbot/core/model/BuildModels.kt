package ru.ewik100.everfallbot.core.model

/** Пользовательский каталог: не содержит заранее придуманных сведений об игре. */
data class CharacterBuild(
    val id: String,
    val profileId: String,
    val name: String,
    val heroId: String,
    val abilityIds: List<String> = emptyList(),
    val equipmentIds: List<String> = emptyList(),
    val attributeWeights: Map<String, Double> = emptyMap(),
    val notes: String = "",
    val evidence: EvidenceStatus = EvidenceStatus.UNKNOWN,
    val updatedAtEpochMillis: Long = System.currentTimeMillis()
)

data class BuildIssue(val code: String, val message: String, val blocking: Boolean = true)
data class BuildEvaluation(
    val buildId: String,
    val score: Double,
    val selectedEquipment: List<EquipmentItem>,
    val issues: List<BuildIssue>,
    val explanation: List<String>
)
