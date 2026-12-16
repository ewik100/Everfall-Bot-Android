package ru.ewik100.everfallbot.core.engine

import ru.ewik100.everfallbot.core.model.KnowledgeEntry

object KnowledgeSearch {
    fun filter(
        entries: List<KnowledgeEntry>,
        query: String,
        category: String? = null,
        includeTags: Set<String> = emptySet()
    ): List<KnowledgeEntry> {
        val normalizedQuery = query.trim().lowercase()
        val normalizedCategory = category?.trim()?.lowercase()?.takeIf { it.isNotEmpty() }
        return entries.filter { entry ->
            val categoryMatches = normalizedCategory == null ||
                entry.category.trim().lowercase() == normalizedCategory
            val queryMatches = normalizedQuery.isEmpty() ||
                entry.title.contains(normalizedQuery, ignoreCase = true) ||
                entry.body.contains(normalizedQuery, ignoreCase = true) ||
                entry.tags.any { it.contains(normalizedQuery, ignoreCase = true) }
            val tagsMatch = includeTags.isEmpty() ||
                entry.tags.any { tag -> includeTags.any { it.equals(tag, ignoreCase = true) } }
            categoryMatches && queryMatches && tagsMatch
        }.sortedWith(compareBy<KnowledgeEntry> { it.category }.thenBy { it.title })
    }
}
