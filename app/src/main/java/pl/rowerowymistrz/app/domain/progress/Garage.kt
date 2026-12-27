package pl.rowerowymistrz.app.domain.progress

import pl.rowerowymistrz.app.domain.education.GameCourseCatalog
import pl.rowerowymistrz.app.domain.education.StageRules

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
    MTB(Slot.FRAME, "Górska", "stage.5.equal_pair"),
    TRAIL(Slot.WHEELS, "Terenowe", "stage.5.three_vehicles"),
    FLAT(Slot.BARS, "Prosta", "stage.5.roundabout"),
    AMBER(Slot.REFLECTORS, "Na szprychy", "stage.5.lights_tram"),
    GRIP(Slot.PEDALS, "Platformowe", "stage.6.age_sidewalk"),
    SHORT(Slot.GUARDS, "Sportowe", "stage.6.equipment_helmet"),
    BAG(Slot.RACK, "Z sakwą", "stage.6.final_exam"),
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

internal class Garage(progress: LearningProgress) {
    val unlocked = Part.entries.filter { it.earned(progress.stageStars) }
    val bike = Slot.entries.mapNotNull { slot ->
        val options = unlocked.filter { it.slot == slot }
        options.firstOrNull { it.name in progress.bikeParts }
            ?: options.firstOrNull()?.takeUnless { slot.optional || slot == Slot.PAINT }
    }.associateBy { it.slot }

    fun select(part: Part?): Set<String> {
        val chosen = bike.toMutableMap()
        when {
            part == null -> chosen.remove(Slot.PAINT)
            part !in unlocked -> return bike.values.map { it.name }.toSet()
            part.slot.optional && bike[part.slot] == part -> chosen.remove(part.slot)
            else -> chosen[part.slot] = part
        }
        return chosen.values.map { it.name }.toSet()
    }
}
