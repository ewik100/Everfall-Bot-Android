package ru.ewik100.everfallbot.core.repository

import ru.ewik100.everfallbot.core.model.GameObjective
import ru.ewik100.everfallbot.core.model.HeroDefinition
import ru.ewik100.everfallbot.core.model.KnowledgeEntry
import ru.ewik100.everfallbot.core.model.PlayerProfile
import ru.ewik100.everfallbot.core.model.ProgressionSnapshot
import ru.ewik100.everfallbot.core.model.StoryRecord

/**
 * Контракты хранилищ. UI и бизнес-логика зависят от интерфейсов,
 * а не от SharedPreferences, файловой системы или будущей Room-базы.
 */
interface ProfileRepository {
    fun getAll(): List<PlayerProfile>
    fun getById(id: String): PlayerProfile?
    fun save(profile: PlayerProfile)
    fun delete(id: String)
}

interface KnowledgeRepositoryContract {
    fun getAll(): List<KnowledgeEntry>
    fun search(query: String, category: String? = null): List<KnowledgeEntry>
    fun getById(id: String): KnowledgeEntry?
}

interface HeroRepository {
    fun getAll(): List<HeroDefinition>
    fun getById(id: String): HeroDefinition?
    fun search(query: String): List<HeroDefinition>
}

interface ObjectiveRepository {
    fun getAll(profileId: String): List<GameObjective>
    fun save(profileId: String, objective: GameObjective)
    fun delete(profileId: String, objectiveId: String)
}

interface StoryRepository {
    fun getAll(profileId: String): List<StoryRecord>
    fun save(record: StoryRecord)
    fun delete(profileId: String, recordId: String)
}

interface ProgressionRepository {
    fun getSnapshots(profileId: String, limit: Int = 100): List<ProgressionSnapshot>
    fun save(snapshot: ProgressionSnapshot)
    fun delete(profileId: String, snapshotId: String)
}

/** Минимальный key-value порт для локальных адаптеров и тестовых хранилищ. */
interface KeyValueStore {
    fun getString(key: String, defaultValue: String? = null): String?
    fun putString(key: String, value: String)
    fun remove(key: String)
}
