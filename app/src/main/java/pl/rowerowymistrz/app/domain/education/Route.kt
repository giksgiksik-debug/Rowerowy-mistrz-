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
            "Spójrz za siebie. Na rowerze bez kierunkowskazów wcześnie i wyraźnie wyciągnij " +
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

    private fun chapter(code: String) = when {
        code in setOf("A-9","A-10") || code.first() in "GT" -> 4
        code in setOf("A-8","A-21","A-29","C-12") -> 5
        code.startsWith("C-13") || code.startsWith("C-16") || code.first() in "REF" -> 2
        code.first() == 'A' || code in setOf("B-20","D-1","D-2","D-6","D-6a","D-6b") -> 1
        else -> 3
    }

    val stops = buildList<Stop> {
        for (n in 1..6) {
            catalog.lessons.filter { (if (it.order == 5) 6 else it.order) == n }.forEach {
                add(Stop(it.id, n, it.titlePl, lesson = it))
            }
            catalog.signs.filter { chapter(it.code) == n }.groupBy { it.category }.forEach { (category, group) ->
                group.chunked(5).forEach { batch ->
                    val codes = batch.map { it.code.substringBefore(" +") }.distinct()
                    val label = if (codes.size <= 2) codes.joinToString(" • ") else "${codes.first()} … ${codes.last()}"
                    add(Stop("pack." + batch.first().id, n, category.labelPl.substringBefore(" (") + " • " + label, batch.map(::sign)))
                }
            }
            when (n) {
                1 -> add(Stop("markings", n, "Na jezdni • znaki poziome", signals.filter { it.id.startsWith("pl.aux.p") }))
                2 -> add(Stop("hands", n, "Skręty • gesty rowerzysty", hands))
                5 -> {
                    add(Stop("lights", n, "Światła i pierwszeństwo", signals.filter { it.id.startsWith("pl.aux.s") } + priority))
                    add(Stop("officer", n, "Policjant • postawy", police.take(5)))
                    add(Stop("orders", n, "Policjant • polecenia", police.drop(5)))
                }
                6 -> add(Stop("safety", n, "Karta i pierwsza pomoc", safety))
            }
        }
    }
    fun next(p: LearningProgress) = stops.firstOrNull { it.count(p) < it.size }
    val total = stops.sumOf { it.size }
    fun done(p: LearningProgress) = stops.sumOf { it.count(p) }
}
