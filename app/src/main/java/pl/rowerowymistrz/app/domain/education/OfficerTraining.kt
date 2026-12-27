package pl.rowerowymistrz.app.domain.education

// Art. 5 PoRD, §108 and annex 1. Stable IDs are shared across lessons, practice and riding.
enum class OfficerPose(val description: String) {
    FRONT("Policjant stoi przodem, ręce wzdłuż ciała."),
    BACK("Widzisz plecy policjanta."),
    SIDE("Widzisz lewy bok policjanta. Ręce opuszczone."),
    CHANGE("Policjant bokiem unosi prawą rękę nad głowę."),
    ACROSS("Policjant przodem, ramiona w poprzek drogi."),
    PALM("Lewy bok, zgięta lewa ręka, wnętrze dłoni do ciebie."),
    RIGHT("Policjant przodem prowadzi rękę łukiem od swojej prawej do lewej strony."),
    LEFT("Widzisz lewy bok. Prawa ręka w przód, lewa przywołuje cię w lewo.")
}

enum class OfficerCase(
    val key: String, val pose: OfficerPose, val prompt: String, val explanation: String,
    val enter: Boolean = false, val green: Boolean? = null, val priority: Boolean = false
) {
    FACE("front", OfficerPose.FRONT, "Jedziesz prosto. Patrz na barki i ręce. Możesz wjechać?",
        "Policjant stoi przodem. Zatrzymaj się przed skrzyżowaniem i czekaj na otwarcie ruchu."),
    MAIN("back", OfficerPose.BACK, "Masz znak D-1. Czy wolno ci teraz wjechać?",
        "Widzisz plecy. Nie wjeżdżaj. Sygnał policjanta jest ważniejszy niż znak drogi z pierwszeństwem.", priority = true),
    OPEN("side", OfficerPose.SIDE, "Chcesz jechać prosto. Sprawdź obie strony i sygnał.",
        "Bok i opuszczone ręce pozwalają na wjazd. Droga jest wolna. Jedź ostrożnie.", enter = true),
    CHANGING("change", OfficerPose.CHANGE, "Ruch był otwarty. Masz miejsce, by łagodnie zahamować.",
        "Ręka w górze zapowiada zmianę. Możesz spokojnie stanąć przed wjazdem. Nie przyspieszaj."),
    GREEN("green", OfficerPose.ACROSS, "Masz zielone światło. Spójrz na ramiona policjanta.",
        "Ramiona w poprzek drogi zamykają wjazd. Polecenie policjanta jest ważniejsze niż zielone światło.", green = true),
    DIRECT("palm", OfficerPose.PALM, "Policjant stoi bokiem. Zwróć uwagę na dłoń skierowaną do ciebie.",
        "Policjant zatrzymuje cię otwartą dłonią. Ten gest dotyczy ciebie, choć widzisz jego bok."),
    RED("red", OfficerPose.SIDE, "Świeci czerwone. Co mówi postawa policjanta?",
        "Sygnał policjanta ma pierwszeństwo przed czerwonym światłem. Po sprawdzeniu drogi możesz jechać.", true, false);

    fun scenario(): IntersectionScenario {
        val rider = DiagramParticipant("you", ParticipantKind.CYCLIST, CompassDirection.SOUTH, TurnIntent.STRAIGHT, "Ty", true)
        // Cross traffic stays stopped while the officer opens our approach.
        val waiting = when (this) {
            OPEN -> DiagramParticipant("car_west", ParticipantKind.CAR, CompassDirection.WEST, TurnIntent.STRAIGHT, "Auto z lewej")
            RED -> DiagramParticipant("car_east", ParticipantKind.CAR, CompassDirection.EAST, TurnIntent.STRAIGHT, "Auto z prawej")
            else -> null
        }
        val spec = IntersectionDiagramSpec(IntersectionLayout.FOUR_WAY,
            if (priority) PriorityRoadPattern.VERTICAL_MAIN else PriorityRoadPattern.NONE_EQUAL, listOfNotNull(rider, waiting),
            signs = if (priority) CompassDirection.entries.map {
                DiagramSign(it, if (it == CompassDirection.SOUTH || it == CompassDirection.NORTH) "D-1" else "A-7")
            } else emptyList(),
            signals = green?.let { listOf(DiagramSignal(CompassDirection.SOUTH, if (it) "zielone" else "czerwone", it)) }.orEmpty(),
            movementPhases = if (waiting != null) listOf(setOf("you"), setOf(waiting.id)) else emptyList())
        return IntersectionScenario("officer.$key", "Policjant kieruje ruchem", IntersectionCategory.CYCLIST_MANEUVERS,
            prompt, spec, "Co robisz?", listOf(AnswerOption("wait", "Czekam"), AnswerOption("you", "Jadę")),
            setOf(if (enter) "you" else "wait"), listOf(pose.description, explanation), explanation,
            "Art. 5 PoRD, § 108, zał. 1", setOf("police.art5", "police.108", "police.annex"))
    }
}

internal object OfficerTraining {
    val sources = linkedMapOf(
        "police.art5" to ("Prawo o ruchu drogowym, art. 3, 5, 19 i 25" to "https://api.sejm.gov.pl/eli/acts/DU/2024/1251/text.html"),
        "police.108" to ("Znaki i sygnały drogowe, § 108" to "https://eli.gov.pl/api/acts/DU/2019/2310/text.html"),
        "police.annex" to ("Kierowanie ruchem, zał. 1, §§ 3, 5–9" to "https://eli.gov.pl/api/acts/DU/2023/1101/text.pdf"),
        "police.examples" to ("Ilustracje i przykłady KMP Suwałki" to "https://suwalki.policja.gov.pl/po3/informacje/aktualnosci/103893%2CPolicjant-kieruje-ruchem-czy-znasz-te-sygnaly.html")
    )

    private fun question(id: String, pose: OfficerPose, prompt: String, answer: String,
                         other: String, last: String, why: String) = PracticeQuestion(
        "q.officer.$id", LearningArea.INTERSECTIONS, QuestionType.SINGLE_CHOICE, prompt,
        listOf(AnswerOption("a", answer), AnswerOption("b", other), AnswerOption("c", last)),
        setOf("a"), why, officer = pose)

    val questions = listOf(
        question("front", OfficerPose.FRONT, "Zbliżasz się do policjanta. Co robisz?",
            "Zatrzymuję się przed skrzyżowaniem.", "Jadę, bo ręce są opuszczone.", "Mogę skręcić w prawo.",
            OfficerCase.FACE.explanation),
        question("back", OfficerPose.BACK, "Masz D-1, a policjant stoi jak na rysunku. Czy wjedziesz?",
            "Nie, czekam na zmianę sygnału.", "Tak, znak D-1 wystarcza.", "Tak, gdy nie widzę samochodów.",
            OfficerCase.MAIN.explanation),
        question("side", OfficerPose.SIDE, "Droga na wprost jest wolna. Co oznacza ta postawa?",
            "Mogę ostrożnie wjechać.", "Muszę czekać na gwizdek.", "Muszę zawrócić.", OfficerCase.OPEN.explanation),
        question("change", OfficerPose.CHANGE, "Czekasz na otwarcie ruchu. Co oznacza ręka nad głową?",
            "Nadchodzi zmiana. Nadal czekam.", "Już wolno ruszać.", "Mogę wjechać tylko w prawo.",
            "Ręka w górze zapowiada zmianę. Poczekaj na wyraźne otwarcie ruchu."),
        question("inside", OfficerPose.CHANGE, "Jesteś już na środku. Wyjazd wolny, nikt cię nie zatrzymuje. Co robisz?",
            "Ostrożnie opuszczam skrzyżowanie.", "Cofam do linii.", "Zostaję na środku aż do zmiany.",
            "Nie blokuj środka. Dokończ przejazd, chyba że kierujący ruchem poleci ci się zatrzymać lub pojawi się zagrożenie."),
        question("green", OfficerPose.ACROSS, "Świeci zielone. Który sygnał jest teraz ważniejszy?",
            "Sygnał policjanta. Czekam.", "Zielone światło. Jadę.", "Oba są nieważne.", OfficerCase.GREEN.explanation),
        question("palm", OfficerPose.PALM, "Wnętrze dłoni jest skierowane do ciebie. Co robisz?",
            "Zatrzymuję się.", "Przyspieszam.", "Omijam policjanta.", OfficerCase.DIRECT.explanation),
        question("safe", OfficerPose.SIDE, "Policjant otwiera ruch, ale auto blokuje wyjazd. Co robisz?",
            "Czekam, aż będzie miejsce.", "Wjeżdżam na środek.", "Przeciskam się między pojazdami.",
            "Sygnał zezwala na wjazd, ale nie wolno wjeżdżać bez miejsca na kontynuowanie jazdy.")
    )
}
