package ru.ewik100.everfallbot.core.engine

import ru.ewik100.everfallbot.core.model.*

/**
 * Оценка сборки — прозрачная арифметика по весам, которые указал сам игрок.
 * Это не симулятор урона и не утверждение об игровых формулах.
 */
object BuildEngine {
    fun validate(
        build: CharacterBuild,
        heroes: List<HeroDefinition>,
        abilities: List<Ability>,
        equipment: List<EquipmentItem>
    ): List<BuildIssue> = buildList {
        val heroIds = heroes.map { it.id }.toSet()
        if (build.heroId !in heroIds) add(BuildIssue("hero_missing", "Выбранный герой отсутствует в локальном каталоге."))
        val abilityIds = abilities.map { it.id }.toSet()
        (build.abilityIds.toSet() - abilityIds).forEach {
            add(BuildIssue("ability_missing", "Способность $it отсутствует в каталоге."))
        }
        val equipmentById = equipment.associateBy { it.id }
        (build.equipmentIds.toSet() - equipmentById.keys).forEach {
            add(BuildIssue("equipment_missing", "Предмет $it отсутствует в каталоге."))
        }
        val selected = build.equipmentIds.mapNotNull(equipmentById::get)
        selected.filter { it.slot.isBlank() }.forEach {
            add(BuildIssue("slot_empty", "У предмета «${it.name}» не указан слот.", false))
        }
        selected.filter { it.slot.isNotBlank() }.groupBy { it.slot.trim().lowercase() }
            .filterValues { it.size > 1 }.keys.forEach {
                add(BuildIssue("slot_duplicate", "В сборке несколько предметов для слота «$it»."))
            }
        if (build.attributeWeights.values.any { !it.isFinite() || it < 0.0 }) {
            add(BuildIssue("weight_invalid", "Веса характеристик должны быть конечными неотрицательными числами."))
        }
    }

    fun evaluate(
        build: CharacterBuild,
        heroes: List<HeroDefinition>,
        abilities: List<Ability>,
        equipment: List<EquipmentItem>
    ): BuildEvaluation {
        val issues = validate(build, heroes, abilities, equipment)
        val byId = equipment.associateBy { it.id }
        val selected = build.equipmentIds.distinct().mapNotNull(byId::get)
        val score = selected.sumOf { item ->
            item.attributes.entries.sumOf { (attribute, value) ->
                value * (build.attributeWeights[attribute] ?: 0.0)
            }
        }
        val explanations = buildList {
            add("Оценка учитывает только числовые параметры предметов и веса, заданные пользователем.")
            if (build.attributeWeights.isEmpty()) add("Веса характеристик не заданы: числовая оценка равна нулю.")
            else add("Использовано весов характеристик: ${build.attributeWeights.size}.")
            add("Выбрано предметов: ${selected.size}.")
        }
        return BuildEvaluation(build.id, score, selected, issues, explanations)
    }

    /** Подбирает не более одного предмета на слот по пользовательским весам. */
    fun suggestEquipment(
        weights: Map<String, Double>,
        catalogue: List<EquipmentItem>
    ): List<EquipmentItem> = catalogue
        .filter { it.slot.isNotBlank() }
        .groupBy { it.slot.trim().lowercase() }
        .toSortedMap()
        .values.mapNotNull { items ->
            items.maxWithOrNull(compareBy<EquipmentItem> { item ->
                item.attributes.entries.sumOf { (key, value) -> value * (weights[key] ?: 0.0) }
            }.thenBy { it.name.lowercase() })
        }
}
