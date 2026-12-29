package pl.rowerowymistrz.app.domain.education

import pl.rowerowymistrz.app.domain.progress.LearningProgress

internal data class Gesture(val pose: OfficerPose, val title: String, val body: String, val rule: String)

internal val gestures = listOf(
    Gesture(OfficerPose.FRONT, "Przodem • czekaj",
        "Policjant kieruje ruchem. Patrz na barki i ręce. Kiedy widzisz przód munduru, nie wjeżdżaj. Nawet przy zielonym świetle!",
        "Art. 5 • § 108 ust. 3"),
    Gesture(OfficerPose.BACK, "Tyłem • czekaj",
        "Widzisz plecy? Ten wjazd też jest zamknięty. Znak drogi z pierwszeństwem tego nie zmienia. Na piechotę też nie wchodź na jezdnię.",
        "§ 108 ust. 3"),
    Gesture(OfficerPose.SIDE, "Bokiem • sprawdź drogę",
        "Barki wskazują otwarty kierunek. Jeśli nie ma innego polecenia, możesz wjechać. Przy skręcie uważaj na innych. Nie wjeżdżaj bez miejsca na wyjazd.",
        "Art. 25 ust. 4 • § 108 ust. 2"),
    Gesture(OfficerPose.CHANGE, "Ręka w górze • zmiana",
        "Czekasz? Jeszcze nie ruszaj. Jedziesz? Jeśli możesz bezpiecznie stanąć przed wjazdem, zatrzymaj się. Jesteś bardzo blisko? Nie przyspieszaj ani nie hamuj tak, by spowodować zderzenie. Obserwuj dalsze polecenia.",
        "Art. 19 • § 108 ust. 4 • zał. 1, rys. 4"),
    Gesture(OfficerPose.CHANGE, "Jesteś już na środku?",
        "Jeśli droga jest wolna, spokojnie dokończ przejazd. Gdy policjant wskaże ci miejsce zatrzymania, stań tam. Nie cofaj do linii. W razie zagrożenia unikaj zderzenia.",
        "Art. 3 i 5 • zał. 1, § 3 i § 6"),
    Gesture(OfficerPose.ACROSS, "Ramiona w poprzek • stój",
        "Ręka wyciągnięta poziomo w poprzek twojego kierunku zamyka wjazd. Polecenia osoby uprawnionej do kierowania ruchem są ważniejsze niż światła i znaki.",
        "Art. 5 • § 108 ust. 5"),
    Gesture(OfficerPose.PALM, "Otwarta dłoń do ciebie",
        "Policjant widzi cię ze swojej lewej strony. Zgina lewą rękę i pokazuje ci wnętrze dłoni. Zatrzymaj się, choć widzisz jego bok. Z drugiej strony zatrzymuje prawą ręką.",
        "Zał. 1, § 5 • rys. 7 i 8"),
    Gesture(OfficerPose.LEFT, "Zaproszenie do skrętu",
        "Jesteś po lewej stronie policjanta. Zatrzymał ruch z przeciwka prawą ręką. Lewą przywołuje cię łukiem do prawej dłoni. To polecenie skrętu w lewo przed nim.",
        "Zał. 1, § 8 • rys. 10–11"),
    Gesture(OfficerPose.RIGHT, "Skręt w prawo?",
        "Sam widok przodu policjanta nie pozwala skręcić. Może on osobno otworzyć skręt w prawo ruchem ręki po poziomym łuku od swojej prawej do lewej strony. Czekaj na wyraźny gest do ciebie.",
        "Zał. 1, § 7")
)

internal data class CardTask(
    val id: String, val title: String, val body: String, val source: String,
    val prompt: String, val answer: String, val distractors: List<String>,
    val asset: String? = null, val pose: OfficerPose? = null
) {
    fun learned(p: LearningProgress) = id in p.masteredCards || id in p.learnedSignIds
    val choices get() = (distractors + answer).shuffled(kotlin.random.Random(id.hashCode()))
}

internal data class Stop(val id: String, val chapter: Int, val title: String,
    val cards: List<CardTask> = emptyList(), val lesson: Lesson? = null) {
    val size get() = lesson?.let { 1 } ?: cards.size
    fun count(p: LearningProgress) = if (lesson != null) {
        if (lesson.id in p.completedLessonIds) 1 else 0
    } else cards.count { it.learned(p) }
}

internal data class Reading(
    val id: String, val title: String, val body: String, val source: String,
    val illustration: CardTask? = null, val context: String = ""
)

internal fun CardTask.reading() = Reading(id, title, body, source, this)

internal object Route {
    private val catalog = RoadSignLearningCatalog
    private fun sign(s: RoadSign): CardTask {
        val others = catalog.signs.filter { it.namePl != s.namePl }
            .shuffled(kotlin.random.Random(s.id.hashCode()))
            .sortedBy { when {
                it.category == s.category -> 0
                it.category == RoadSignCategory.INFORMATION -> 1
                else -> 2
            } }.map { it.namePl }.distinct().take(2)
        return CardTask(s.id, "${s.code} • ${s.namePl}", s.explanationPl + "\n\n" + s.cyclistActionPl,
            s.legalReference, "Co przedstawia ten znak?", s.namePl, others, s.imageAssetKey)
    }

    private val signals = catalog.auxiliaryElements.map { item ->
        val others = catalog.auxiliaryElements.filter { it.kind == item.kind && it.id != item.id }.take(2)
        CardTask(item.id, "${item.code} • ${item.namePl}", item.explanationPl + "\n\n" + item.cyclistActionPl,
            item.legalReference, "Co widzisz na ilustracji?", item.namePl, others.map { it.namePl }, item.imageAssetKey)
    }

    val hands = listOf("lewo", "prawo").map { direction ->
        val left = direction == "lewo"
        CardTask(if (left) "hand.left" else "hand.right", "Skręt w $direction",
            "Przy skręcie lub zmianie pasa spójrz za siebie. Na rowerze bez kierunkowskazów wcześnie i wyraźnie wyciągnij " +
                (if (left) "lewą" else "prawą") + " rękę. Sprawdź drogę jeszcze raz, ustąp, gdy trzeba. Po manewrze przestań sygnalizować. Gest nie daje pierwszeństwa.",
            "Art. 22 ust. 5 i 5a PoRD", "Jedziesz za tym rowerzystą. Dokąd chce skręcić?",
            "W $direction", listOf(if (left) "W prawo" else "W lewo", "Nie sygnalizuje skrętu"))
    }

    private val police = gestures.mapIndexed { i, g ->
        val key = listOf("front","back","side","change","inside","across","palm","left","right")[i]
        val action = listOf("Czekam przed wjazdem", "Czekam mimo znaku D-1", "Sprawdzam, czy mogę bezpiecznie wjechać",
            "Zatrzymuję się przed wjazdem", "Ostrożnie opuszczam skrzyżowanie", "Czekam mimo zielonego",
            "Zatrzymuję się", "Skręcam w lewo przed policjantem", "Skręcam w prawo na polecenie")[i]
        val prompt = listOf("Świeci zielone. Co robisz?", "Masz pierwszeństwo według znaku D-1. Co robisz?",
            "Droga na wprost jest wolna. Co robisz?", "Ruch był otwarty. Masz miejsce, by łagodnie zahamować. Co robisz?",
            "Jesteś już na środku. Wyjazd wolny, nikt cię nie zatrzymuje. Co robisz?",
            "Świeci zielone. Co robisz?", "Policjant pokazuje ci wnętrze dłoni. Co robisz?",
            "Policjant przywołuje cię lewą ręką. Dokąd jedziesz?", "Policjant wyraźnie wskazuje ci skręt. W którą stronę?")[i]
        val wrong = when (i) {
            2 -> listOf("Czekam na gwizdek", "Muszę skręcić")
            4 -> listOf("Cofam do linii", "Zostaję na środku")
            7 -> listOf("Skręcam w prawo", "Jadę prosto")
            8 -> listOf("Skręcam w lewo", "Jadę prosto")
            else -> listOf("Jadę dalej bez zatrzymania", "Przyspieszam przed wjazdem")
        }
        CardTask("gesture.$key", g.title, g.body, g.rule, prompt, action, wrong, pose = g.pose)
    }

    private val priority = catalog.rules.single { it.id.endsWith("hierarchy_of_control") }.let {
        CardTask(it.id, it.titlePl, it.explanationPl, it.legalReference, "Kogo słuchasz, gdy światła mówią coś innego?",
            "Osoby kierującej ruchem", listOf("Zawsze patrzę tylko na światła", "Kierowcy największego auta"))
    }

    private val safety = listOf(
        CardTask("safety.card", "Moja karta rowerowa",
            "Masz co najmniej 10 lat? W szkole podstawowej pokaż, że znasz zasady i umiesz jeździć. Potrzebujesz pisemnej zgody rodzica lub opiekuna. Kartę wydaje bezpłatnie dyrektor szkoły. Gra nie zastępuje zajęć ani sprawdzianu jazdy.",
            "Ustawa o kierujących pojazdami, art. 8 i 17", "Czy wystarczy ukończyć grę?", "Nie, trzeba też pokazać umiejętności w praktyce", listOf("Tak, wystarczy wynik z gry", "Tak, jeśli mam już 10 lat")),
        CardTask("aid.safe", "Najpierw bezpieczeństwo",
            "Zatrzymaj się w bezpiecznym miejscu. Nie wbiegaj między auta. Zawołaj dorosłego. Jeśli ktoś jest ranny, wezwij pomoc.",
            "Ministerstwo Zdrowia • pierwsza pomoc", "Widzisz upadek na ruchliwej jezdni. Co najpierw?", "Zadbam o własne bezpieczeństwo", listOf("Wbiegnę na jezdnię", "Najpierw podniosę rower")),
        CardTask("aid.call", "Dzwonię pod 112",
            "Podaj miejsce, co się stało, ile osób potrzebuje pomocy i w jakim są stanie. Włącz głośnik, odpowiadaj na pytania i wykonuj polecenia. Nie rozłączaj się bez zgody dyspozytora.",
            "Ministerstwo Zdrowia • 112 lub 999", "Co powiesz, żeby pomoc mogła cię znaleźć?", "Nazwę ulicy i numer domu lub punkt orientacyjny", listOf("Kolor roweru", "Tylko swoje imię")),
        CardTask("aid.breath", "Gdy dorosły nie reaguje",
            "Gdy jest bezpiecznie, zawołaj pomoc i dzwoń pod 112 na głośniku. Sprawdź oddech z dyspozytorem. Jeśli dorosły nie oddycha prawidłowo, zacznij uciskać środek klatki piersiowej zgodnie z instrukcjami. Poproś kogoś o AED i słuchaj poleceń urządzenia.",
            "Ministerstwo Zdrowia • pierwsza pomoc", "Dorosły nie reaguje i nie oddycha prawidłowo. Jesteś już na linii 112. Co robisz?", "Zaczynam uciski według wskazówek", listOf("Podaję wodę", "Czekam bez działania"))
    )

    // Keys are the permanent stage IDs. A topic can have several short decks.
    private val byStage = linkedMapOf(
        "stage.1.warnings" to "A-1 A-2 A-3 A-4 A-11 A-11a A-14 A-15 A-22 A-23 A-30",
        "stage.1.crossings" to "A-16 A-17 A-24 D-6 D-6a D-6b",
        "stage.1.priority" to "A-7 B-20 D-1 D-2 D-5 B-31",
        "stage.1.boss_intersections" to "A-6a A-6b A-6c",
        "stage.2.ddr" to "C-13 C-13a F-23 F-24",
        "stage.2.shared_split" to "C-16 C-16a",
        "stage.2.routes_r" to "R-1 R-1a R-1b R-3 R-4 R-4a R-4b R-4c R-4d R-4e E-1c",
        "stage.3.prohibitions" to "B-1 B-2 B-9 B-21 B-22 B-23 B-33 B-34 B-35 B-36 B-41",
        "stage.3.orders" to "C-1 C-2 C-3 C-4 C-5 C-6 C-7 C-8 C-9 C-10 C-11 D-3 D-4a D-4b",
        "stage.3.zones" to "B-43 B-44 D-18 D-40 D-41 D-42 D-43 D-46 D-47 D-52 D-53",
        "stage.4.railway" to "A-9 A-10 G-1a G-1b G-1c G-3 G-4 T-7",
        "stage.4.plates" to "T-1 T-2 T-3 T-22 T-27",
        "stage.4.boss_bent" to "T-6a T-6b",
        "stage.5.equal_pair" to "A-5",
        "stage.5.three_vehicles" to "",
        "stage.5.roundabout" to "A-8 C-12",
        "stage.5.lights_tram" to "A-21 A-29",
        "stage.6.age_sidewalk" to "",
        "stage.6.equipment_helmet" to "",
        "stage.6.final_exam" to ""
    )

    val modules = byStage.mapValues { (id, codes) ->
        val n = id.split('.')[1].toInt()
        buildList<Stop> {
            fun deck(key: String, title: String, items: List<CardTask>) {
                add(Stop(key, n, title, items))
            }
            val lessonNo = listOf("warnings", "ddr", "prohibitions", "railway", "age_sidewalk")
                .indexOf(id.substringAfterLast('.')) + 1
            if (lessonNo > 0) {
                val lesson = catalog.lessons.single { it.order == lessonNo }
                add(Stop(lesson.id, n, lesson.titlePl, lesson = lesson))
            }
            val signs = catalog.signs.filter {
                it.code in codes.split(' ') || (id.endsWith(".shared_split") && it.code.startsWith("C-13 +"))
            }
            signs.chunked(5).forEach { batch ->
                val label = batch.map { it.code.substringBefore(" +") }.distinct().joinToString(" • ")
                deck("pack." + batch.first().id, label, batch.map(::sign))
            }
            when (id.substringAfterLast('.')) {
                "crossings" -> deck("markings", "Zebra i przejazd", signals.filter { it.codeIs("p_10","p_11") })
                "priority" -> deck("line", "Gdzie się zatrzymać?", signals.filter { it.codeIs("p_13") })
                "ddr" -> deck("lane", "Pas dla rowerów", signals.filter { it.codeIs("p_23") })
                "orders" -> deck("hands", "Skręty • gesty rowerzysty", hands)
                "equal_pair" -> deck("officer", "Policjant • postawy", police.take(3) + priority)
                "three_vehicles" -> deck("orders", "Policjant • polecenia", police.subList(3,7))
                "lights_tram" -> {
                    deck("lights", "Światła", signals.filter { it.id.startsWith("pl.aux.s") })
                    deck("change", "Policjant • skręty", police.drop(7))
                }
                "age_sidewalk" -> deck("card", "Moja karta", safety.take(1))
                "equipment_helmet" -> deck("safety", "Pierwsza pomoc", safety.drop(1))
            }
        }
    }
    private fun CardTask.codeIs(vararg codes: String) = id.substringAfterLast('.') in codes
    val stops = modules.values.flatten()
    private val byId by lazy { stops.flatMap { it.cards }.associateBy { it.id } }

    // Keep section IDs on the first page so bookmarks from #190 still work.
    fun pages(lesson: Lesson): List<Reading> = buildList {
        val seen = mutableSetOf<String>()
        lesson.sections.forEachIndexed { index, section ->
            val intro = listOfNotNull(lesson.summaryPl.takeIf { index == 0 },
                section.headingPl, section.bodyPl).joinToString("\n\n")
            val signs = section.relatedSignIds.filter { seen.add(it) }.map { byId.getValue(it) }
            if (signs.isEmpty()) {
                add(Reading(section.id, section.headingPl, section.bodyPl, "",
                    context = if (index == 0) lesson.summaryPl else ""))
            }
            signs.forEachIndexed { i, sign ->
                add(if (i == 0) sign.reading().copy(id = section.id, context = intro) else sign.reading())
            }
            section.relatedRuleIds.filter { seen.add(it) }.forEach { id ->
                val rule = catalog.rules.single { it.id == id }
                val kind = if (rule.classification == RuleClassification.LEGAL_REQUIREMENT)
                    "Obowiązek" else "Zalecenie"
                add(Reading(id, rule.titlePl, rule.explanationPl, "$kind • ${rule.legalReference}"))
            }
        }
    }

    fun next(p: LearningProgress) = stops.firstOrNull { it.count(p) < it.size }
    val total = stops.sumOf { it.size }
    fun done(p: LearningProgress) = stops.sumOf { it.count(p) }
}
