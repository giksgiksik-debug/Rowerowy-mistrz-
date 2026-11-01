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
        status = "PIERWSZY MODUŁ",
        topics = listOf(
            ModuleTopic("Poznaj znaki", "Krótkie lekcje z ilustracjami i prostymi objaśnieniami."),
            ModuleTopic("Ćwicz rozpoznawanie", "Dopasuj znak do jego znaczenia i sprawdź odpowiedź."),
            ModuleTopic("Powtórz najważniejsze", "Wróć do tematów, które warto utrwalić.")
        )
    ),
    INTERSECTIONS(
        id = "intersections",
        title = "Skrzyżowania",
        subtitle = "Ćwicz uważną obserwację i podejmowanie decyzji w ruchu drogowym.",
        emoji = "🚦",
        status = "W PRZYGOTOWANIU",
        topics = listOf(
            ModuleTopic("Obserwuj sytuację", "Ucz się analizować znaki, sygnały i uczestników ruchu."),
            ModuleTopic("Ustal kolejność", "Interaktywne scenariusze będą wyjaśniać kolejne kroki."),
            ModuleTopic("Sprawdź wyjaśnienie", "Każda odpowiedź powinna zawierać uzasadnienie.")
        )
    ),
    PRACTICE_TEST(
        id = "practice_test",
        title = "Test próbny",
        subtitle = "Sprawdź wiedzę w treningowej symulacji, bez presji i ocen.",
        emoji = "🧠",
        status = "SYMULACJA TRENINGOWA",
        topics = listOf(
            ModuleTopic("Pytania z wyjaśnieniami", "Po odpowiedzi zobaczysz, czego się nauczyć."),
            ModuleTopic("Przejrzyj pomyłki", "Powtórka pomoże wrócić do trudniejszych tematów."),
            ModuleTopic("Ważna informacja", "To będzie materiał treningowy, a nie oficjalny formularz egzaminu.")
        )
    )
}
