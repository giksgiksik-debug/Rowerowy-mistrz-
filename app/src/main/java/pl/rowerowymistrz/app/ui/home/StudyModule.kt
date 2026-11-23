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
        status = "18 LEKCJI • 230 KART ZNAKÓW I SYGNAŁÓW • TESTY",
        topics = listOf(
            ModuleTopic("Program tematyczny", "18 lekcji: pełny zakres znaków SP Gliwice, manewry, technika jazdy, rower i wyposażenie, pojazdy elektryczne, pierwsza pomoc i bezpieczeństwo."),
            ModuleTopic("Ćwicz rozpoznawanie", "Pytania treningowe obejmują każdy znak z aktualnego katalogu."),
            ModuleTopic("Powtórz najważniejsze", "Wróć do tematów, które warto utrwalić.")
        )
    ),
    INTERSECTIONS(
        id = "intersections",
        title = "Skrzyżowania",
        subtitle = "Ćwicz uważną obserwację i podejmowanie decyzji w ruchu drogowym.",
        emoji = "🚦",
        status = "SCHEMATY • KOLOROWE TRASY • ZNAKI",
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
        status = "TEST TRENINGOWY • 25 PYTAŃ • 35 MIN",
        topics = listOf(
            ModuleTopic("Bez podpowiedzi", "Po każdej odpowiedzi przechodzisz od razu do kolejnego pytania."),
            ModuleTopic("Wynik na końcu", "Zobaczysz liczbę poprawnych odpowiedzi i błędów po zakończeniu testu."),
            ModuleTopic("Omówienie błędów", "Po zakończeniu możesz otworzyć wyjaśnienia tylko tych pytań, w których popełniono błąd.")
        )
    )
}
