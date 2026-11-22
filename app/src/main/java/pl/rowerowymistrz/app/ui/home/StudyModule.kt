package pl.rowerowymistrz.app.ui.home

data class ModuleTopic(
    val title: String,
    val description: String
)

enum class StudyModule(
    val id: String,
    val title: String,
    val subtitle: String,
    val emoji: String,
    val status: String,
    val topics: List<ModuleTopic>
) {
    ROAD_SIGNS(
        id = "road_signs",
        title = "Znaki drogowe",
        subtitle = "Poznaj znaki, które pomagają bezpiecznie poruszać się po drodze.",
        emoji = "🛑",
        status = "KATALOG + TESTY • 55 ZNAKÓW",
        topics = listOf(
            ModuleTopic("Poznaj znaki", "Krótkie lekcje z ilustracjami i prostymi objaśnieniami."),
            ModuleTopic("Ćwicz rozpoznawanie", "Pytania treningowe obejmują każdy znak z aktualnego katalogu."),
            ModuleTopic("Powtórz najważniejsze", "Wróć do tematów, które warto utrwalić.")
        )
    ),
    INTERSECTIONS(
        id = "intersections",
        title = "Skrzyżowania",
        subtitle = "Ćwicz uważną obserwację i podejmowanie decyzji w ruchu drogowym.",
        emoji = "🚦",
        status = "TRENING • 3 SCENARIUSZE",
        topics = listOf(
            ModuleTopic("Obserwuj sytuację", "Analizuj położenie rowerzysty, samochodów i pieszych na skrzyżowaniu."),
            ModuleTopic("Ustal kolejność", "Ćwicz zasadę prawej ręki oraz pierwszeństwo przy skręcie."),
            ModuleTopic("Sprawdź wyjaśnienie", "Po odpowiedzi zobaczysz uzasadnienie i podstawę prawną.")
        )
    ),
    PRACTICE_TEST(
        id = "practice_test",
        title = "Test próbny",
        subtitle = "Sprawdź wiedzę w treningowej symulacji, bez presji i ocen.",
        emoji = "🧠",
        status = "TEST TRENINGOWY • 20 PYTAŃ",
        topics = listOf(
            ModuleTopic("Pytania z wyjaśnieniami", "W одном тесте mieszają się pytania o znaki i skrzyżowania."),
            ModuleTopic("Losowy zestaw", "Każda sesja losuje nową próbkę z całej dostępnej puli pytań."),
            ModuleTopic("Ważna informacja", "To będzie materiał treningowy, a nie oficjalny formularz egzaminu.")
        )
    )
}
