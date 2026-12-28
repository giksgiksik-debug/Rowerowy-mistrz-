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
        title = "Baza znaków i sygnałów",
        subtitle = "Znaki, światła i gesty w jednym miejscu.",
        emoji = "🛑",
        status = "BAZA",
        topics = listOf(
            ModuleTopic("Znaki", "Szukaj po kodzie, nazwie lub kategorii."),
            ModuleTopic("Sygnały", "Światła i znaki poziome."),
            ModuleTopic("Gesty", "Policjant i rowerzysta.")
        )
    ),
    INTERSECTIONS(
        id = "intersections",
        title = "Skrzyżowania",
        subtitle = "Ćwicz regułę prawej ręki, znaki pierwszeństwa, ronda i światła.",
        emoji = "🚦",
        status = "SCENARIUSZE RUCHU",
        topics = listOf(
            ModuleTopic("Obserwuj sytuację", "Rozejrzyj się z siodełka roweru. Sprawdź znaki i kierunki jazdy."),
            ModuleTopic("Ustal kolejność", "Podejmuj decyzje w realistycznych sytuacjach rowerzysty."),
            ModuleTopic("Sprawdź wyjaśnienie", "Każda odpowiedź zawiera analizę krok po kroku.")
        )
    ),
    PRACTICE_TEST(
        id = "practice_test",
        title = "Test próbny",
        subtitle = "Sprawdź wiedzę w treningowej symulacji, bez presji i ocen.",
        emoji = "🧠",
        status = "SYMULACJA TRENINGOWA",
        topics = listOf(
            ModuleTopic("Pytania z wyjaśnieniami", "Po odpowiedzi zobaczysz uzasadnienie i podstawę prawną."),
            ModuleTopic("Przejrzyj pomyłki", "Tryb powtórki zbiera pytania, w których zdarzyły się błędy."),
            ModuleTopic("Ważna informacja", "To jest materiał treningowy, a nie oficjalny formularz egzaminu.")
        )
    )
}
