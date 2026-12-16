package ru.ewik100.everfallbot.core.script

/**
 * Контракт будущей системы расширений.
 * Наличие интерфейса НЕ означает, что Perl уже встроен или исполняется.
 * Runtime должен быть добавлен отдельно после выбора совместимой реализации и аудита безопасности.
 */
data class ScriptManifest(
    val id: String,
    val name: String,
    val version: String,
    val requestedCapabilities: Set<ScriptCapability>
)

enum class ScriptCapability {
    READ_PROFILE,
    READ_KNOWLEDGE,
    READ_OBSERVATIONS,
    WRITE_NOTES,
    CREATE_USER_OBJECTIVES
}

data class ScriptResult(
    val success: Boolean,
    val output: String = "",
    val error: String? = null
)

interface ScriptRuntime {
    val runtimeName: String
    fun validate(source: String): ScriptResult
    fun execute(source: String, grantedCapabilities: Set<ScriptCapability>): ScriptResult
    fun cancel()
}
