package pl.rowerowymistrz.app.domain.education

enum class IntersectionApproach {
    NORTH, EAST, SOUTH, WEST
}

enum class IntersectionManeuver {
    STRAIGHT, LEFT, RIGHT
}

data class IntersectionParticipant(
    val label: String,
    val icon: String,
    val approach: IntersectionApproach,
    val maneuver: IntersectionManeuver
)

data class IntersectionAnswer(
    val id: String,
    val textPl: String
)

data class IntersectionScenario(
    val id: String,
    val titlePl: String,
    val descriptionPl: String,
    val cyclist: IntersectionParticipant,
    val otherParticipants: List<IntersectionParticipant>,
    val questionPl: String,
    val answers: List<IntersectionAnswer>,
    val correctAnswerId: String,
    val explanationPl: String,
    val legalReference: String,
    val sourceUrl: String,
    val signCodes: List<String> = emptyList()
) {
    init {
        require(id.isNotBlank() && titlePl.isNotBlank() && descriptionPl.isNotBlank())
        require(questionPl.isNotBlank() && explanationPl.isNotBlank())
        require(answers.size >= 2)
        require(answers.map { it.id }.distinct().size == answers.size)
        require(answers.any { it.id == correctAnswerId })
        require(legalReference.isNotBlank())
        require(sourceUrl.startsWith("https://"))
    }
}

object IntersectionLearningCatalog {
    const val ROAD_TRAFFIC_LAW_SOURCE =
        "https://api.sejm.gov.pl/eli/acts/DU/2024/1251/text.html"

    val scenarios: List<IntersectionScenario> = listOf(
        IntersectionScenario(
            id = "intersection.right-hand-rule.cyclist-yields",
            titlePl = "Zasada prawej ręki",
            descriptionPl = "Równorzędne skrzyżowanie bez znaków i sygnalizacji. Rowerzysta jedzie prosto, a samochód nadjeżdża z jego prawej strony.",
            cyclist = IntersectionParticipant(
                label = "Ty — jedziesz prosto",
                icon = "🚲",
                approach = IntersectionApproach.SOUTH,
                maneuver = IntersectionManeuver.STRAIGHT
            ),
            otherParticipants = listOf(
                IntersectionParticipant(
                    label = "Samochód — jedzie prosto",
                    icon = "🚗",
                    approach = IntersectionApproach.EAST,
                    maneuver = IntersectionManeuver.STRAIGHT
                )
            ),
            questionPl = "Kto powinien przejechać pierwszy?",
            answers = listOf(
                IntersectionAnswer("cyclist", "Rowerzysta"),
                IntersectionAnswer("car", "Samochód nadjeżdżający z prawej"),
                IntersectionAnswer("together", "Obaj jednocześnie")
            ),
            correctAnswerId = "car",
            explanationPl = "Na skrzyżowaniu równorzędnym ustępujesz pojazdowi nadjeżdżającemu z prawej strony. Samochód znajduje się po twojej prawej, więc przepuszczasz go przed wjazdem.",
            legalReference = "Prawo o ruchu drogowym, art. 25 ust. 1",
            sourceUrl = ROAD_TRAFFIC_LAW_SOURCE,
        ),
        IntersectionScenario(
            id = "intersection.left-turn.yields-oncoming",
            titlePl = "Skręt w lewo",
            descriptionPl = "Rowerzysta skręca w lewo, a z przeciwka nadjeżdża samochód jadący prosto.",
            cyclist = IntersectionParticipant(
                label = "Ty — skręcasz w lewo",
                icon = "🚲",
                approach = IntersectionApproach.SOUTH,
                maneuver = IntersectionManeuver.LEFT
            ),
            otherParticipants = listOf(
                IntersectionParticipant(
                    label = "Samochód — jedzie prosto",
                    icon = "🚗",
                    approach = IntersectionApproach.NORTH,
                    maneuver = IntersectionManeuver.STRAIGHT
                )
            ),
            questionPl = "Jak powinien postąpić rowerzysta?",
            answers = listOf(
                IntersectionAnswer("go-first", "Skręcić przed samochodem"),
                IntersectionAnswer("yield", "Ustąpić samochodowi jadącemu z przeciwka"),
                IntersectionAnswer("signal", "Zatrąbić i rozpocząć skręt")
            ),
            correctAnswerId = "yield",
            explanationPl = "Kierujący skręcający w lewo ustępuje pojazdowi z przeciwka jadącemu na wprost. Poczekaj, aż przejazd będzie bezpieczny.",
            legalReference = "Prawo o ruchu drogowym, art. 25 ust. 1",
            sourceUrl = ROAD_TRAFFIC_LAW_SOURCE,
            signCodes = emptyList()
        ),
        IntersectionScenario(
            id = "intersection.right-turn.pedestrian-crossing",
            titlePl = "Skręt a pieszy na przejściu",
            descriptionPl = "Rowerzysta skręca w drogę poprzeczną. Przez jezdnię tej drogi przechodzi pieszy na przejściu.",
            cyclist = IntersectionParticipant(
                label = "Ty — skręcasz w prawo",
                icon = "🚲",
                approach = IntersectionApproach.SOUTH,
                maneuver = IntersectionManeuver.RIGHT
            ),
            otherParticipants = listOf(
                IntersectionParticipant(
                    label = "Pieszy — przechodzi przez drogę, w którą skręcasz",
                    icon = "🚶",
                    approach = IntersectionApproach.EAST,
                    maneuver = IntersectionManeuver.STRAIGHT
                )
            ),
            questionPl = "Czy możesz skręcić przed pieszym?",
            answers = listOf(
                IntersectionAnswer("yes", "Tak, jeśli zdążysz szybko przejechać"),
                IntersectionAnswer("no", "Nie. Musisz ustąpić pierwszeństwa pieszemu"),
                IntersectionAnswer("horn", "Tak, po ostrzeżeniu dzwonkiem")
            ),
            correctAnswerId = "no",
            explanationPl = "Kierujący pojazdem skręcający w drogę poprzeczną ustępuje pierwszeństwa pieszemu przechodzącemu przez jezdnię drogi, w którą wjeżdża. Poczekaj, aż pieszy bezpiecznie przejdzie.",
            legalReference = "Prawo o ruchu drogowym, art. 26 ust. 2",
            sourceUrl = ROAD_TRAFFIC_LAW_SOURCE,
            signCodes = listOf("D-6")
        ),

        IntersectionScenario(
            id = "intersection.roundabout.priority-sign",
            titlePl = "Rondo ze znakiem A-7",
            descriptionPl = "Rowerzysta dojeżdża do ronda, przed wjazdem stoi znak A-7. Po rondzie porusza się samochód.",
            cyclist = IntersectionParticipant("Ty — dojeżdżasz do ronda", "🚲", IntersectionApproach.SOUTH, IntersectionManeuver.STRAIGHT),
            otherParticipants = listOf(IntersectionParticipant("Samochód — jedzie po rondzie", "🚗", IntersectionApproach.WEST, IntersectionManeuver.STRAIGHT)),
            questionPl = "Kto ma pierwszeństwo?",
            answers = listOf(IntersectionAnswer("cyclist", "Rowerzysta wjeżdżający na rondo"), IntersectionAnswer("car", "Samochód już jadący po rondzie"), IntersectionAnswer("together", "Obaj jednocześnie")),
            correctAnswerId = "car",
            explanationPl = "Znak A-7 nakazuje ustąpić pierwszeństwa. Rowerzysta wjeżdżający na rondo musi ustąpić pojazdowi poruszającemu się po drodze z pierwszeństwem.",
            legalReference = "Prawo o ruchu drogowym, art. 5; znak A-7 — rozporządzenie w sprawie znaków i sygnałów drogowych",
            sourceUrl = ROAD_TRAFFIC_LAW_SOURCE,
            signCodes = listOf("A-7", "A-8")
        ),
        IntersectionScenario(
            id = "intersection.traffic-light.red",
            titlePl = "Skrzyżowanie z sygnalizacją",
            descriptionPl = "Rowerzysta dojeżdża do sygnalizatora S-1, na którym świeci się czerwone światło. Droga poprzeczna jest wolna.",
            cyclist = IntersectionParticipant("Ty — dojeżdżasz do sygnalizatora", "🚲", IntersectionApproach.SOUTH, IntersectionManeuver.STRAIGHT),
            otherParticipants = emptyList(),
            questionPl = "Czy możesz wjechać na skrzyżowanie, jeśli droga poprzeczna jest pusta?",
            answers = listOf(IntersectionAnswer("yes", "Tak, jeśli nikogo nie ma"), IntersectionAnswer("no", "Nie, czerwony sygnał zabrania wjazdu"), IntersectionAnswer("slow", "Tak, ale bardzo powoli")),
            correctAnswerId = "no",
            explanationPl = "Czerwony sygnał oznacza zakaz wjazdu za sygnalizator. Brak innych pojazdów nie zmienia znaczenia sygnału.",
            legalReference = "Prawo o ruchu drogowym, art. 5; rozporządzenie w sprawie znaków i sygnałów drogowych — sygnały świetlne",
            sourceUrl = ROAD_TRAFFIC_LAW_SOURCE,
            signCodes = listOf("S-1")
        ),
        IntersectionScenario(
            id = "intersection.traffic-controller",
            titlePl = "Polecenia osoby kierującej ruchem",
            descriptionPl = "Na skrzyżowaniu ruchem kieruje uprawniona osoba. Jej polecenie jest sprzeczne z sygnałem świetlnym.",
            cyclist = IntersectionParticipant("Ty — podjeżdżasz do skrzyżowania", "🚲", IntersectionApproach.SOUTH, IntersectionManeuver.STRAIGHT),
            otherParticipants = emptyList(),
            questionPl = "Do czego powinieneś się zastosować?",
            answers = listOf(IntersectionAnswer("lights", "Do sygnalizatora świetlnego"), IntersectionAnswer("controller", "Do polecenia osoby kierującej ruchem"), IntersectionAnswer("signs", "Do znaku pionowego niezależnie od polecenia")),
            correctAnswerId = "controller",
            explanationPl = "Polecenia i sygnały osoby uprawnionej do kierowania ruchem mają pierwszeństwo przed sygnałami świetlnymi i znakami drogowymi.",
            legalReference = "Prawo o ruchu drogowym, art. 5 ust. 2",
            sourceUrl = ROAD_TRAFFIC_LAW_SOURCE
        ),
        IntersectionScenario(
            id = "intersection.tram-priority",
            titlePl = "Skrzyżowanie z tramwajem",
            descriptionPl = "Rowerzysta dojeżdża do skrzyżowania równorzędnego. Z lewej strony nadjeżdża tramwaj, a z prawej samochód.",
            cyclist = IntersectionParticipant("Ty — jedziesz prosto", "🚲", IntersectionApproach.SOUTH, IntersectionManeuver.STRAIGHT),
            otherParticipants = listOf(
                IntersectionParticipant("Tramwaj — nadjeżdża z lewej", "🚋", IntersectionApproach.WEST, IntersectionManeuver.STRAIGHT),
                IntersectionParticipant("Samochód — nadjeżdża z prawej", "🚗", IntersectionApproach.EAST, IntersectionManeuver.STRAIGHT)
            ),
            questionPl = "Komu musisz ustąpić pierwszeństwa?",
            answers = listOf(IntersectionAnswer("tram", "Wyłącznie tramwajowi"), IntersectionAnswer("car", "Wyłącznie samochodowi z prawej"), IntersectionAnswer("both", "Tramwajowi i samochodowi z prawej")),
            correctAnswerId = "both",
            explanationPl = "Na skrzyżowaniu równorzędnym tramwaj ma pierwszeństwo przed innymi pojazdami niezależnie od strony, z której nadjeżdża. Dodatkowo samochód nadjeżdżający z prawej ma pierwszeństwo przed rowerzystą.",
            legalReference = "Prawo o ruchu drogowym, art. 25 ust. 1 i 2",
            sourceUrl = ROAD_TRAFFIC_LAW_SOURCE,
            signCodes = listOf("A-21")
        ),
        IntersectionScenario(
            id = "intersection.emergency-vehicle",
            titlePl = "Pojazd uprzywilejowany",
            descriptionPl = "Rowerzysta jedzie drogą, a z tyłu zbliża się pojazd uprzywilejowany z włączonymi sygnałami świetlnymi i dźwiękowymi.",
            cyclist = IntersectionParticipant("Ty — jedziesz rowerem", "🚲", IntersectionApproach.SOUTH, IntersectionManeuver.STRAIGHT),
            otherParticipants = listOf(IntersectionParticipant("Pojazd uprzywilejowany", "🚑", IntersectionApproach.NORTH, IntersectionManeuver.STRAIGHT)),
            questionPl = "Jak powinieneś się zachować?",
            answers = listOf(IntersectionAnswer("continue", "Kontynuować jazdę bez zmian"), IntersectionAnswer("yield", "Ułatwić przejazd i w razie potrzeby bezpiecznie się zatrzymać"), IntersectionAnswer("race", "Przyspieszyć, aby nie blokować drogi")),
            correctAnswerId = "yield",
            explanationPl = "Uczestnik ruchu ma obowiązek ułatwić przejazd pojazdu uprzywilejowanego, w szczególności przez niezwłoczne usunięcie się z jego drogi, a w razie potrzeby zatrzymanie się.",
            legalReference = "Prawo o ruchu drogowym, art. 9",
            sourceUrl = ROAD_TRAFFIC_LAW_SOURCE
        )
    )
}
