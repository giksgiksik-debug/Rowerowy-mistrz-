package pl.rowerowymistrz.app.domain.progress

import pl.rowerowymistrz.app.domain.education.GameCourseCatalog
import pl.rowerowymistrz.app.domain.education.StageRules
import pl.rowerowymistrz.app.domain.progress.Part.*

internal enum class Slot(val label: String, val optional: Boolean = false) {
    FRAME("Rama"), WHEELS("Koła"), BARS("Kierownica"), SEAT("Siodełko"),
    PEDALS("Pedały"), PAINT("Kolor"), GUARDS("Błotniki", true), RACK("Bagażnik", true),
    LIGHTS("Lampki", true), BELL("Dzwonek", true), REFLECTORS("Odblaski", true)
}

// Names are persistent keys. Each stage key points to the same record as the course.
internal enum class Part(val slot: Slot, val title: String, val stage: String = "", val chapter: Int = 0) {
    CITY(Slot.FRAME, "Miejska", "stage.1.warnings"),
    CLASSIC(Slot.WHEELS, "Klasyczne", "stage.1.crossings"),
    CRUISE(Slot.BARS, "Miejska", "stage.1.priority"),
    SOFT(Slot.SEAT, "Wygodne", "stage.1.boss_intersections"),
    BASIC(Slot.PEDALS, "Klasyczne", "stage.2.ddr"),
    SILVER(Slot.BELL, "Srebrny", "stage.2.shared_split"),
    ROAD(Slot.FRAME, "Szosowa", "stage.2.routes_r"),
    SPEED(Slot.WHEELS, "Szosowe", "stage.3.prohibitions"),
    DROP(Slot.BARS, "Baranek", "stage.3.orders"),
    SLIM(Slot.SEAT, "Wyścigowe", "stage.3.zones"),
    FENDERS(Slot.GUARDS, "Stalowe", "stage.4.railway"),
    CARRIER(Slot.RACK, "Turystyczny", "stage.4.plates"),
    BEAMS(Slot.LIGHTS, "Przód i tył", "stage.4.boss_bent"),
    MTB(Slot.FRAME, "Górska MTB", "stage.5.equal_pair"),
    TRAIL(Slot.WHEELS, "Terenowe", "stage.5.three_vehicles"),
    FLAT(Slot.BARS, "Prosta", "stage.5.roundabout"),
    AMBER(Slot.REFLECTORS, "Na szprychy", "stage.5.lights_tram"),
    GRIP(Slot.PEDALS, "Platformowe", "stage.6.age_sidewalk"),
    SHORT(Slot.GUARDS, "Sportowe", "stage.6.equipment_helmet"),
    BAG(Slot.RACK, "Z sakwą", "stage.6.final_exam"),
    BMX(Slot.FRAME, "BMX", chapter = 2),
    HIGH(Slot.BARS, "Wysoka BMX", chapter = 2),
    CHOPPER(Slot.FRAME, "Chopper", chapter = 4),
    SWEEP(Slot.BARS, "Jaskółka", chapter = 4),
    FAT(Slot.FRAME, "Fatbike", chapter = 6),
    BALLOON(Slot.WHEELS, "Balonowe", chapter = 6),
    CORAL(Slot.PAINT, "Koral", chapter = 1),
    BLUE(Slot.PAINT, "Ocean", chapter = 2),
    VIOLET(Slot.PAINT, "Jagoda", chapter = 3),
    LIME(Slot.PAINT, "Limonka", chapter = 4),
    RED(Slot.PAINT, "Wiśnia", chapter = 5),
    GOLD(Slot.PAINT, "Złoto", chapter = 6);

    val requirement: String get() = if (chapter > 0) "Ukończ rozdział $chapter"
        else "Ukończ etap ${GameCourseCatalog.allStages.indexOfFirst { it.id == stage } + 1}"

    fun earned(stars: Map<String, Int>): Boolean = if (chapter == 0) (stars[stage] ?: 0) >= 1
        else StageRules.isChapterCompleted(GameCourseCatalog.chapters.first { it.order == chapter }, stars)
}

internal fun Part.restriction(frame: Part?): String? = when {
    this == BALLOON && frame != FAT && frame != MTB -> "Wymaga ramy Fatbike lub MTB"
    slot == Slot.RACK && frame in listOf(BMX, CHOPPER) -> "Rama bez mocowań bagażnika"
    slot == Slot.GUARDS && frame in listOf(BMX, CHOPPER) -> "Rama bez mocowań błotników"
    else -> null
}

internal fun Part.kit() = when (this) {
    CITY -> listOf(CITY, CLASSIC, CRUISE, SOFT)
    ROAD -> listOf(ROAD, SPEED, DROP, SLIM)
    MTB -> listOf(MTB, TRAIL, FLAT, SLIM)
    BMX -> listOf(BMX, TRAIL, HIGH, SLIM)
    CHOPPER -> listOf(CHOPPER, CLASSIC, SWEEP, SOFT)
    FAT -> listOf(FAT, BALLOON, FLAT, SOFT)
    else -> listOf(this)
}

internal class Garage(progress: LearningProgress) {
    val unlocked = Part.entries.filter { it.earned(progress.stageStars) }
    val bike: Map<Slot, Part> = buildMap {
        for (slot in Slot.entries) {
            val options = unlocked.filter { it.slot == slot && it.restriction(get(Slot.FRAME)) == null }
            val part = options.firstOrNull { it.name in progress.bikeParts }
                ?: options.firstOrNull()?.takeUnless { slot.optional || slot == Slot.PAINT }
            if (part != null) put(slot, part)
        }
    }

    fun select(part: Part?): Set<String> {
        val chosen = bike.toMutableMap()
        when {
            part == null -> chosen.remove(Slot.PAINT)
            part !in unlocked || part.restriction(bike[Slot.FRAME]) != null -> Unit
            part.slot.optional && bike[part.slot] == part -> chosen.remove(part.slot)
            else -> {
                part.kit().filter { it in unlocked }.forEach { chosen[it.slot] = it }
                chosen.values.removeAll { it.restriction(chosen[Slot.FRAME]) != null }
            }
        }
        return chosen.values.map { it.name }.toSet()
    }
}
