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
            signCodes = listOf("D-1", "D-2")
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
            signCodes = listOf("D-6", "D-6a")
        )
    )
}
