package pl.rowerowymistrz.app.domain.education

internal object GameCourseChapters {
    val all: List<CourseChapter> = listOf(
        chapter1(),
        chapter2(),
        chapter3(),
        chapter4(),
        chapter5(),
        chapter6()
    )

    private fun chapter1() = CourseChapter(
        id = "chapter.1.start",
        order = 1,
        titlePl = "Pierwsze metry",
        subtitlePl = "Ostrzeżenia, przejścia dla pieszych i znaki pierwszeństwa",
        medalTitlePl = "Odkrywca drogi",
        medalEmoji = "🚧",
        accentKey = ChapterAccent.EMERALD,
        stages = listOf(
            LearningStage(
                id = "stage.1.warnings",
                order = 1,
                titlePl = "Trójkąty ostrzegawcze",
                subtitlePl = "A-5, A-8, A-17 i A-24 — rozpoznawaj zagrożenia wcześniej",
                badgeLabelPl = "ETAP 1",
                estimatedMinutes = 2,
                kind = StageNodeKind.LESSON,
                steps = listOf(
                    StageStep.TheoryCard(
                        id = "s1.t1",
                        signId = "pl.sign.a_5",
                        headingPl = "A-5: Skrzyżowanie dróg",
                        tipPl = "Żółty trójkąt z czerwoną obwódką ostrzega. Przed tobą skrzyżowanie równorzędne — działa zasada prawej ręki.",
                        mistakePl = "Znak A-5 nie daje ci pierwszeństwa! Zawsze patrz na prawą stronę."
                    ),
                    StageStep.TheoryCard(
                        id = "s1.t2",
                        signId = "pl.sign.a_8",
                        headingPl = "A-8: Skrzyżowanie o ruchu okrężnym",
                        tipPl = "Zbliżasz się do ronda. Zwolnij wcześniej i sprawdź znaki pierwszeństwa przed wjazdem.",
                        mistakePl = "Samo A-8 jeszcze nie ustala, kto jedzie pierwszy — szukaj też A-7 i C-12."
                    ),
                    StageStep.TheoryCard(
                        id = "s1.t3",
                        signId = "pl.sign.a_24",
                        headingPl = "A-24: Rowerzyści",
                        tipPl = "W tym miejscu inni rowerzyści mogą wyjeżdżać na jezdnię lub ją przecinać. Zachowaj czujność.",
                        mistakePl = "Uważaj także na A-17 (dzieci) w pobliżu szkół — wtedy zwolnij jeszcze bardziej."
                    ),
                    StageStep.FindSignQuestion(
                        id = "s1.p1",
                        promptPl = "Który znak ostrzega o skrzyżowaniu równorzędnym (zasada prawej ręki)?",
                        optionSignIds = listOf("pl.sign.a_5", "pl.sign.a_8", "pl.sign.a_17", "pl.sign.a_24"),
                        correctSignId = "pl.sign.a_5",
                        explanationPl = "To znak A-5 (krzyżyk w trójkącie). Ostrzega o skrzyżowaniu dróg równorzędnych."
                    ),
                    StageStep.TrueFalseQuestion(
                        id = "s1.p2",
                        promptPl = "Żółty trójkąt z czerwoną obwódką (znak ostrzegawczy A) zawsze oznacza, że masz pierwszeństwo.",
                        statementIsTrue = false,
                        explanationPl = "Fałsz! Znaki ostrzegawcze (A) zapowiadają zagrożenie, żebyś zwolnił i uważał.",
                        displaySignId = "pl.sign.a_5"
                    ),
                    StageStep.FindSignQuestion(
                        id = "s1.c1",
                        promptPl = "Sprawdzian: dotknij znaku, który zapowiada rondo.",
                        optionSignIds = listOf("pl.sign.a_5", "pl.sign.a_8", "pl.sign.a_16", "pl.sign.a_24"),
                        correctSignId = "pl.sign.a_8",
                        explanationPl = "A-8 przedstawia strzałki w kółko i ostrzega o skrzyżowaniu o ruchu okrężnym.",
                        isCheckpoint = true
                    ),
                    StageStep.ChoiceQuestion(
                        id = "s1.c2",
                        promptPl = "Sprawdzian: widzisz znak A-5 i nie ma innych znaków. Komu ustępujesz pierwszeństwa?",
                        options = listOf(
                            AnswerOption("a", "Pojazdowi z prawej strony"),
                            AnswerOption("b", "Nikomu — jadę pierwszy"),
                            AnswerOption("c", "Pojazdowi z lewej strony")
                        ),
                        correctOptionId = "a",
                        explanationPl = "Na skrzyżowaniu równorzędnym obowiązuje zasada prawej ręki.",
                        displaySignId = "pl.sign.a_5",
                        isCheckpoint = true
                    ),
                    StageStep.TrueFalseQuestion(
                        id = "s1.c3",
                        promptPl = "Sprawdzian: ten znak ostrzega o miejscu, w którym mogą pojawiać się dzieci.",
                        statementIsTrue = true,
                        explanationPl = "Tak! To A-17 (dzieci). Zwolnij i bądź gotowy do nagłego zatrzymania.",
                        displaySignId = "pl.sign.a_17",
                        isCheckpoint = true
                    ),
                    StageStep.FindSignQuestion(
                        id = "s1.c4",
                        promptPl = "Sprawdzian: wskaż znak ostrzegający o rowerzystach.",
                        optionSignIds = listOf("pl.sign.a_16", "pl.sign.a_17", "pl.sign.a_24", "pl.sign.a_8"),
                        correctSignId = "pl.sign.a_24",
                        explanationPl = "A-24 to żółty trójkąt z sylwetką roweru.",
                        isCheckpoint = true
                    )
                )
            ),
            LearningStage(
                id = "stage.1.crossings",
                order = 2,
                titlePl = "Przejścia i przejazdy",
                subtitlePl = "D-6, D-6a, D-6b oraz A-16 — gdzie jedziesz, a gdzie prowadzisz rower",
                badgeLabelPl = "ETAP 2",
                estimatedMinutes = 2,
                kind = StageNodeKind.LESSON,
                steps = listOf(
                    StageStep.TheoryCard(
                        id = "s2.t1",
                        signId = "pl.sign.d_6",
                        headingPl = "D-6: Przejście dla pieszych",
                        tipPl = "Niebieski kwadrat z samym pieszym oznacza zebrę. Rowerzysta schodzi z roweru i przeprowadza go.",
                        mistakePl = "Nie przejeżdżaj na siodełku przez zwykłe przejście dla pieszych (D-6)!"
                    ),
                    StageStep.TheoryCard(
                        id = "s2.t2",
                        signId = "pl.sign.d_6a",
                        headingPl = "D-6a: Przejazd dla rowerzystów",
                        tipPl = "Tu widzisz symbol roweru — możesz przejechać przez jezdnię na rowerze, ale najpierw się rozejrzyj.",
                        mistakePl = "D-6a nie zwalnia z patrzenia w lewo i prawo przed wjazdem!"
                    ),
                    StageStep.TheoryCard(
                        id = "s2.t3",
                        signId = "pl.sign.d_6b",
                        headingPl = "D-6b: Przejście i przejazd razem",
                        tipPl = "Wspólne miejsce dla pieszych i rowerzystów. Jedziesz tylko po części rowerowej.",
                        mistakePl = "Nie wjeżdżaj na część z białymi pasami dla pieszych."
                    ),
                    StageStep.TrueFalseQuestion(
                        id = "s2.p1",
                        promptPl = "Możesz przejechać na rowerze przez przejście oznaczone samym znakiem D-6.",
                        statementIsTrue = false,
                        trueLabelPl = "Można",
                        falseLabelPl = "Nie można",
                        explanationPl = "Nie można! Przy D-6 musisz zejść z roweru i go przeprowadzić.",
                        displaySignId = "pl.sign.d_6"
                    ),
                    StageStep.FindSignQuestion(
                        id = "s2.p2",
                        promptPl = "Dotknij znaku, który oznacza miejsce dla samych rowerzystów (przejazd rowerowy).",
                        optionSignIds = listOf("pl.sign.d_6", "pl.sign.d_6a", "pl.sign.d_6b", "pl.sign.a_16"),
                        correctSignId = "pl.sign.d_6a",
                        explanationPl = "D-6a pokazuje tylko symbol roweru w niebieskim kwadracie."
                    ),
                    StageStep.ChoiceQuestion(
                        id = "s2.c1",
                        promptPl = "Sprawdzian: widzisz znak D-6b. Jak postępujesz?",
                        options = listOf(
                            AnswerOption("a", "Jadę po części dla rowerzystów i obserwuję jezdnię"),
                            AnswerOption("b", "Jadę po białych pasach między pieszymi"),
                            AnswerOption("c", "Jadę jak najszybciej bez rozglądania się")
                        ),
                        correctOptionId = "a",
                        explanationPl = "D-6b oznacza przejście dla pieszych obok przejazdu rowerowego — trzymasz się części dla rowerów.",
                        displaySignId = "pl.sign.d_6b",
                        isCheckpoint = true
                    ),
                    StageStep.FindSignQuestion(
                        id = "s2.c2",
                        promptPl = "Sprawdzian: który znak ostrzega z daleka (trójkąt), że przed nim jest przejście dla pieszych?",
                        optionSignIds = listOf("pl.sign.d_6", "pl.sign.a_16", "pl.sign.d_6a", "pl.sign.a_24"),
                        correctSignId = "pl.sign.a_16",
                        explanationPl = "A-16 to trójkąt ostrzegawczy przed przejściem dla pieszych. D-6 stoi dopiero przy samej zebrze.",
                        isCheckpoint = true
                    ),
                    StageStep.TrueFalseQuestion(
                        id = "s2.c3",
                        promptPl = "Sprawdzian: przy znaku D-6a możesz przejechać na rowerze po sprawdzeniu, czy jest bezpiecznie.",
                        statementIsTrue = true,
                        explanationPl = "Prawda! D-6a to przejazd przeznaczony dla rowerzystów.",
                        displaySignId = "pl.sign.d_6a",
                        isCheckpoint = true
                    )
                )
            ),
            LearningStage(
                id = "stage.1.priority",
                order = 3,
                titlePl = "STOP, ustąp i główna",
                subtitlePl = "A-7, B-20 STOP, D-1, D-2 i tabliczka T-6a",
                badgeLabelPl = "ETAP 3",
                estimatedMinutes = 3,
                kind = StageNodeKind.LESSON,
                steps = listOf(
                    StageStep.TheoryCard(
                        id = "s3.t1",
                        signId = "pl.sign.a_7",
                        headingPl = "A-7: Ustąp pierwszeństwa",
                        tipPl = "Odwrócony trójkąt. Zwalniasz i przepuszczasz pojazdy na głównej drodze. Zatrzymujesz się, gdy ktoś jedzie.",
                        mistakePl = "A-7 nie wymaga zawsze pełnego STOP — ale musisz być gotowy zahamować."
                    ),
                    StageStep.TheoryCard(
                        id = "s3.t2",
                        signId = "pl.sign.b_20",
                        headingPl = "B-20: STOP",
                        tipPl = "Czerwony ośmiokąt! Zawsze zatrzymujesz koła do zera — nawet jeśli droga wygląda na pustą.",
                        mistakePl = "Samo zwolnienie przy STOP jest błędem na egzaminie i na drodze."
                    ),
                    StageStep.TheoryCard(
                        id = "s3.t3",
                        signId = "pl.sign.d_1",
                        headingPl = "D-1 i D-2: Droga z pierwszeństwem",
                        tipPl = "Żółty romb (D-1) daje ci pierwszeństwo. Przekreślony romb (D-2) kończy ten przywilej.",
                        mistakePl = "Zawsze patrz, czy pod D-1 nie ma tabliczki T-6a (łamane pierwszeństwo)!"
                    ),
                    StageStep.TrueFalseQuestion(
                        id = "s3.p1",
                        promptPl = "Przy znaku B-20 STOP wystarczy zwolnić, jeśli nie widzisz żadnego samochodu.",
                        statementIsTrue = false,
                        explanationPl = "Fałsz! Znak STOP zawsze wymaga całkowitego zatrzymania kół.",
                        displaySignId = "pl.sign.b_20"
                    ),
                    StageStep.FindSignQuestion(
                        id = "s3.p2",
                        promptPl = "Wskaż znak, który kończy drogę z pierwszeństwem.",
                        optionSignIds = listOf("pl.sign.d_1", "pl.sign.d_2", "pl.sign.a_7", "pl.sign.b_20"),
                        correctSignId = "pl.sign.d_2",
                        explanationPl = "D-2 to żółty romb przekreślony czarnym pasem — koniec drogi z pierwszeństwem."
                    ),
                    StageStep.ChoiceQuestion(
                        id = "s3.c1",
                        promptPl = "Sprawdzian: czym różni się B-20 STOP od trójkąta A-7?",
                        options = listOf(
                            AnswerOption("a", "STOP wymaga zawsze pełnego zatrzymania, a A-7 — wtedy, gdy jadą inne pojazdy"),
                            AnswerOption("b", "Niczym — oba znaczą dokładnie to samo"),
                            AnswerOption("c", "Przy A-7 zatrzymujesz się zawsze, a przy STOP nie musisz")
                        ),
                        correctOptionId = "a",
                        explanationPl = "B-20 = obowiązkowy stop do zera; A-7 = ustąp pierwszeństwa.",
                        displaySignId = "pl.sign.b_20",
                        isCheckpoint = true
                    ),
                    StageStep.FindSignQuestion(
                        id = "s3.c2",
                        promptPl = "Sprawdzian: dotknij znaku „droga z pierwszeństwem”.",
                        optionSignIds = listOf("pl.sign.a_7", "pl.sign.d_1", "pl.sign.d_2", "pl.sign.t_6a"),
                        correctSignId = "pl.sign.d_1",
                        explanationPl = "D-1 to żółty romb bez przekreślenia.",
                        isCheckpoint = true
                    ),
                    StageStep.TrueFalseQuestion(
                        id = "s3.c3",
                        promptPl = "Sprawdzian: tabliczka T-6a pod D-1 pokazuje rzeczywisty przebieg drogi z pierwszeństwem.",
                        statementIsTrue = true,
                        explanationPl = "Prawda! Gruba linia na tabliczce T-6a pokazuje, którędy biegnie główna droga.",
                        displaySignId = "pl.sign.t_6a",
                        isCheckpoint = true
                    ),
                    StageStep.ChoiceQuestion(
                        id = "s3.c4",
                        promptPl = "Sprawdzian: jedziesz drogą z A-7, z głównej nadjeżdża samochód. Co robisz?",
                        options = listOf(
                            AnswerOption("a", "Zwalniam lub zatrzymuję się i przepuszczam samochód"),
                            AnswerOption("b", "Jadę pierwszy, bo jestem na rowerze"),
                            AnswerOption("c", "Przyspieszam, żeby zdążyć przed nim")
                        ),
                        correctOptionId = "a",
                        explanationPl = "Przy A-7 ustępujesz pierwszeństwa wszystkim pojazdom na drodze głównej.",
                        displaySignId = "pl.sign.a_7",
                        isCheckpoint = true
                    )
                )
            ),
            LearningStage(
                id = "stage.1.boss_intersections",
                order = 4,
                titlePl = "Wyzwanie: Pierwsze skrzyżowania",
                subtitlePl = "Żywe mapy: A-7 vs D-1 oraz B-20 STOP",
                badgeLabelPl = "WYZWANIE",
                estimatedMinutes = 3,
                kind = StageNodeKind.BOSS,
                steps = listOf(
                    StageStep.TheoryCard(
                        id = "s4.t1",
                        signId = "pl.sign.b_20",
                        headingPl = "Czas na finał rozdziału!",
                        tipPl = "Na dwóch interaktywnych skrzyżowaniach wskaż prawidłową kolejność. Przy STOP najpierw kliknij linię zatrzymania!",
                        mistakePl = "Dotykaj znaków na mapie, jeśli chcesz sobie przypomnieć ich znaczenie."
                    ),
                    StageStep.IntersectionChallenge(
                        id = "s4.c1",
                        scenarioId = "intersection.priority_a7_vs_d1",
                        promptPl = "Mapa 1/2: Kto przejedzie pierwszy przy znakach D-1 i A-7?",
                        isCheckpoint = true
                    ),
                    StageStep.IntersectionChallenge(
                        id = "s4.c2",
                        scenarioId = "intersection.stop_b20",
                        promptPl = "Mapa 2/2: Przed tobą STOP! Najpierw zatrzymaj rower, a potem wskaż kolejność.",
                        isCheckpoint = true
                    ),
                    StageStep.ChoiceQuestion(
                        id = "s4.c3",
                        promptPl = "Finałowe pytanie: co robisz jako PIERWSZE przed znakiem B-20 STOP?",
                        options = listOf(
                            AnswerOption("a", "Zatrzymuję się całkowicie przed linią zatrzymania"),
                            AnswerOption("b", "Wjeżdżam powoli na środek skrzyżowania"),
                            AnswerOption("c", "Rozpędzam się, żeby szybko przejechać")
                        ),
                        correctOptionId = "a",
                        explanationPl = "Brawo! Zawsze zatrzymujesz koła do zera przed linią i upewniasz się, że droga jest wolna.",
                        displaySignId = "pl.sign.b_20",
                        isCheckpoint = true
                    ),
                    StageStep.TrueFalseQuestion(
                        id = "s4.c4",
                        promptPl = "Finałowe pytanie: pojazd na drodze z D-1 ma pierwszeństwo przed pojazdem z A-7.",
                        statementIsTrue = true,
                        explanationPl = "Zgadza się! D-1 daje pierwszeństwo, a A-7 nakazuje je ustąpić.",
                        displaySignId = "pl.sign.d_1",
                        isCheckpoint = true
                    )
                )
            )
        )
    )

    private fun chapter2() = CourseChapter(
        id = "chapter.2.bike_paths",
        order = 2,
        titlePl = "Drogi i szlaki rowerowe",
        subtitlePl = "C-13, układy z pieszymi C-13/C-16 oraz szlaki R",
        medalTitlePl = "Znawca ścieżek",
        medalEmoji = "🚴",
        accentKey = ChapterAccent.BLUE,
        stages = listOf(
            LearningStage(
                id = "stage.2.ddr",
                order = 5,
                titlePl = "Droga dla rowerów",
                subtitlePl = "C-13, C-13a i C-16 — obowiązek jazdy po ścieżce",
                badgeLabelPl = "ETAP 5",
                estimatedMinutes = 2,
                kind = StageNodeKind.LESSON,
                steps = listOf(
                    StageStep.TheoryCard(
                        id = "s5.t1",
                        signId = "pl.sign.c_13",
                        headingPl = "C-13: Droga dla rowerów",
                        tipPl = "Niebieskie koło z rowerem to obowiązkowa droga dla rowerów. Gdy biegnie w twoim kierunku — musisz nią jechać.",
                        mistakePl = "Nie wybieraj jezdni obok samochodów, jeśli masz bezpieczną drogę C-13."
                    ),
                    StageStep.TheoryCard(
                        id = "s5.t2",
                        signId = "pl.sign.c_13a",
                        headingPl = "C-13a: Koniec drogi dla rowerów",
                        tipPl = "Przekreślony rower oznacza koniec ścieżki. Przygotuj się na bezpieczne włączenie do ruchu lub zjazd na pobocze.",
                        mistakePl = "Rozglądaj się za innymi pojazdami, zanim zjedziesz ze ścieżki."
                    ),
                    StageStep.TheoryCard(
                        id = "s5.t3",
                        signId = "pl.sign.c_16",
                        headingPl = "C-16: Droga dla pieszych",
                        tipPl = "Ten znak oznacza drogę wyłącznie dla pieszych — rowerzysta nie może tam normalnie jechać.",
                        mistakePl = "Wyjątki jazdy po chodniku poznasz dokładnie w Rozdziale 6!"
                    ),
                    StageStep.FindSignQuestion(
                        id = "s5.p1",
                        promptPl = "Dotknij znaku, który oznacza obowiązkową drogę dla rowerów.",
                        optionSignIds = listOf("pl.sign.c_13", "pl.sign.c_13a", "pl.sign.c_16", "pl.sign.d_6a"),
                        correctSignId = "pl.sign.c_13",
                        explanationPl = "C-13 to okrągły niebieski znak nakazu z symbolem roweru."
                    ),
                    StageStep.ChoiceQuestion(
                        id = "s5.c1",
                        promptPl = "Sprawdzian: obok jezdni biegnie droga dla rowerów (C-13) w twoim kierunku. Gdzie jedziesz?",
                        options = listOf(
                            AnswerOption("a", "Po drodze dla rowerów"),
                            AnswerOption("b", "Środkiem jezdni obok aut"),
                            AnswerOption("c", "Po trawniku")
                        ),
                        correctOptionId = "a",
                        explanationPl = "Gdy droga dla rowerów biegnie w twoim kierunku, musisz z niej korzystać.",
                        displaySignId = "pl.sign.c_13",
                        isCheckpoint = true
                    ),
                    StageStep.FindSignQuestion(
                        id = "s5.c2",
                        promptPl = "Sprawdzian: wskaż znak „koniec drogi dla rowerów”.",
                        optionSignIds = listOf("pl.sign.c_13", "pl.sign.c_13a", "pl.sign.c_16", "pl.sign.r_1a"),
                        correctSignId = "pl.sign.c_13a",
                        explanationPl = "C-13a ma czerwone przekreślenie przez symbol roweru.",
                        isCheckpoint = true
                    ),
                    StageStep.TrueFalseQuestion(
                        id = "s5.c3",
                        promptPl = "Sprawdzian: znak C-16 oznacza drogę wyłącznie dla pieszych.",
                        statementIsTrue = true,
                        explanationPl = "Prawda! Sam znak C-16 to droga dla pieszych, bez ruchu rowerowego.",
                        displaySignId = "pl.sign.c_16",
                        isCheckpoint = true
                    )
                )
            ),
            LearningStage(
                id = "stage.2.shared_split",
                order = 6,
                titlePl = "Wspólna i rozdzielona",
                subtitlePl = "Pozioma czy pionowa kreska na C-13 + C-16?",
                badgeLabelPl = "ETAP 6",
                estimatedMinutes = 2,
                kind = StageNodeKind.LESSON,
                steps = listOf(
                    StageStep.TheoryCard(
                        id = "s6.t1",
                        signId = "pl.sign.c_13_c_16_uk_ad_poziomy",
                        headingPl = "Pozioma kreska = wspólna droga",
                        tipPl = "Rower i pieszy są jeden nad drugim. Cała droga jest wspólna, ale to TY ustępujesz pieszym i jedziesz ostrożnie.",
                        mistakePl = "Nie dzwoń nerwowo, żeby piesi uciekali — zwolnij i omiń ich bezpiecznie."
                    ),
                    StageStep.TheoryCard(
                        id = "s6.t2",
                        signId = "pl.sign.c_13_c_16_uk_ad_pionowy",
                        headingPl = "Pionowa kreska = dwie osobne części",
                        tipPl = "Linia pionowa dzieli drogę na pół. Jedziesz TYLKO po stronie z symbolem roweru (tutaj po lewej).",
                        mistakePl = "Sprawdzaj zawsze, po której stronie jest rower, bo czasem jest po prawej!"
                    ),
                    StageStep.TheoryCard(
                        id = "s6.t3",
                        signId = "pl.sign.c_13_c_16_uk_ad_pionowy_piesi_po_lewej",
                        headingPl = "Pionowa kreska — rower po prawej",
                        tipPl = "Tu piesi są po lewej, a ty jedziesz wyłącznie po prawej części drogi.",
                        mistakePl = "Łatwo pomylić oba warianty — spójrz na znak przed wjazdem."
                    ),
                    StageStep.TrueFalseQuestion(
                        id = "s6.p1",
                        promptPl = "Na drodze wspólnej (pozioma kreska C-13/C-16) pieszy musi ustąpić pędzącemu rowerzyście.",
                        statementIsTrue = false,
                        explanationPl = "Fałsz! Na wspólnej drodze dla pieszych i rowerów zawsze ustępujesz pieszym.",
                        displaySignId = "pl.sign.c_13_c_16_uk_ad_poziomy"
                    ),
                    StageStep.FindSignQuestion(
                        id = "s6.c1",
                        promptPl = "Sprawdzian: wskaż znak drogi WSPÓLNEJ dla pieszych i rowerzystów (pozioma kreska).",
                        optionSignIds = listOf(
                            "pl.sign.c_13_c_16_uk_ad_poziomy",
                            "pl.sign.c_13_c_16_uk_ad_pionowy",
                            "pl.sign.c_13_c_16_uk_ad_pionowy_piesi_po_lewej",
                            "pl.sign.c_13"
                        ),
                        correctSignId = "pl.sign.c_13_c_16_uk_ad_poziomy",
                        explanationPl = "Pozioma kreska = wspólna przestrzeń dla pieszych i rowerzystów.",
                        isCheckpoint = true
                    ),
                    StageStep.ChoiceQuestion(
                        id = "s6.c2",
                        promptPl = "Sprawdzian: po której stronie jedziesz przy tym znaku?",
                        options = listOf(
                            AnswerOption("a", "Wyłącznie po prawej stronie (pod symbolem roweru)"),
                            AnswerOption("b", "Wyłącznie po lewej stronie"),
                            AnswerOption("c", "Po dowolnej stronie, bo to jedna droga")
                        ),
                        correctOptionId = "a",
                        explanationPl = "Pionowa kreska rozdziela drogę: tu symbol roweru jest po prawej stronie.",
                        displaySignId = "pl.sign.c_13_c_16_uk_ad_pionowy_piesi_po_lewej",
                        isCheckpoint = true
                    ),
                    StageStep.TrueFalseQuestion(
                        id = "s6.c3",
                        promptPl = "Sprawdzian: pionowa kreska oznacza, że rowerzyści i piesi mają osobne pasy obok siebie.",
                        statementIsTrue = true,
                        explanationPl = "Prawda! Zawsze sprawdzasz, po której stronie jest rower.",
                        displaySignId = "pl.sign.c_13_c_16_uk_ad_pionowy",
                        isCheckpoint = true
                    )
                )
            ),
            LearningStage(
                id = "stage.2.routes_r",
                order = 7,
                titlePl = "Wyzwanie: Szlaki rowerowe",
                subtitlePl = "R-1, R-1a, R-1b, R-3 i R-4 — turystyka a przepisy",
                badgeLabelPl = "WYZWANIE",
                estimatedMinutes = 2,
                kind = StageNodeKind.BOSS,
                steps = listOf(
                    StageStep.TheoryCard(
                        id = "s7.t1",
                        signId = "pl.sign.r_1",
                        headingPl = "R-1: Szlak rowerowy lokalny",
                        tipPl = "Znaki serii R prowadzą cię po wycieczkowych trasach i pokazują kierunek oraz odległość do miejscowości.",
                        mistakePl = "Szlaki R NIE zastępują znaków pierwszeństwa ani zakazów na skrzyżowaniu!"
                    ),
                    StageStep.TheoryCard(
                        id = "s7.t2",
                        signId = "pl.sign.r_1b",
                        headingPl = "R-1b i R-4: Kierunek trasy",
                        tipPl = "Strzałka na R-1b zapowiada skręt szlaku, a pomarańczowe lub białe tablice R-4 podają dalszy przebieg trasy.",
                        mistakePl = "Przed skrętem zawsze zasygnalizuj manewr wyciągniętą ręką."
                    ),
                    StageStep.ChoiceQuestion(
                        id = "s7.c1",
                        promptPl = "Sprawdzian: czy znak szlaku rowerowego R-1 daje ci pierwszeństwo na skrzyżowaniu?",
                        options = listOf(
                            AnswerOption("a", "Nie — wskazuje tylko przebieg trasy turystycznej"),
                            AnswerOption("b", "Tak, zawsze przed samochodami"),
                            AnswerOption("c", "Tak, ale tylko w weekendy")
                        ),
                        correctOptionId = "a",
                        explanationPl = "Szlaki R służą do orientacji — na skrzyżowaniu nadal działają znaki pierwszeństwa i prawa ręka.",
                        displaySignId = "pl.sign.r_1",
                        isCheckpoint = true
                    ),
                    StageStep.FindSignQuestion(
                        id = "s7.c2",
                        promptPl = "Sprawdzian: wskaż znak oznaczający zmianę kierunku lokalnego szlaku rowerowego.",
                        optionSignIds = listOf("pl.sign.r_1", "pl.sign.r_1a", "pl.sign.r_1b", "pl.sign.c_13"),
                        correctSignId = "pl.sign.r_1b",
                        explanationPl = "R-1b ma dodatkową strzałkę wskazującą skręt szlaku.",
                        isCheckpoint = true
                    ),
                    StageStep.TrueFalseQuestion(
                        id = "s7.c3",
                        promptPl = "Sprawdzian: widząc tabliczkę szlaku R-3, nadal musisz stosować się do znaków A-7 i STOP.",
                        statementIsTrue = true,
                        explanationPl = "Oczywiście! Przepisy ruchu zawsze są ważniejsze od oznaczeń szlaku.",
                        displaySignId = "pl.sign.r_3",
                        isCheckpoint = true
                    )
                )
            )
        )
    )

    private fun chapter3() = CourseChapter(
        id = "chapter.3.city_rules",
        order = 3,
        titlePl = "Zakazy, nakazy i strefy",
        subtitlePl = "Znaki B, C oraz strefy miejskie D-40, D-42 i D-47",
        medalTitlePl = "Mistrz miasta",
        medalEmoji = "🏙️",
        accentKey = ChapterAccent.CORAL,
        stages = listOf(
            LearningStage(
                id = "stage.3.prohibitions",
                order = 8,
                titlePl = "Zakazy ważne dla rowerzysty",
                subtitlePl = "B-1, B-2, B-9, B-21 i B-23 — gdzie wjazd jest zabroniony",
                badgeLabelPl = "ETAP 8",
                estimatedMinutes = 3,
                kind = StageNodeKind.LESSON,
                steps = listOf(
                    StageStep.TheoryCard(
                        id = "s8.t1",
                        signId = "pl.sign.b_9",
                        headingPl = "B-9: Zakaz wjazdu rowerów",
                        tipPl = "Białe koło z czerwoną ramką i rowerem w środku zakazuje wjazdu rowerów na jezdnię i pobocze.",
                        mistakePl = "Nie wjeżdżaj za B-9 nawet wtedy, gdy jedziesz bardzo wolno!"
                    ),
                    StageStep.TheoryCard(
                        id = "s8.t2",
                        signId = "pl.sign.b_2",
                        headingPl = "B-1 i B-2: Zakaz ruchu / wjazdu",
                        tipPl = "B-2 (czerwone koło z białym paskiem) zakazuje wjazdu od tej strony. Puste białe koło (B-1) zakazuje ruchu w obu kierunkach.",
                        mistakePl = "Szukaj pod B-2 tabliczki T-22 — czasem zwalnia ona rowery!"
                    ),
                    StageStep.TheoryCard(
                        id = "s8.t3",
                        signId = "pl.sign.b_21",
                        headingPl = "B-21: Zakaz skrętu w lewo",
                        tipPl = "Przekreślona strzałka w lewo zakazuje skręcania w lewo oraz zawracania na tym skrzyżowaniu.",
                        mistakePl = "Wiele osób zapomina, że B-21 zabrania także zawracania!"
                    ),
                    StageStep.FindSignQuestion(
                        id = "s8.p1",
                        promptPl = "Dotknij znaku, który wprost zakazuje wjazdu rowerów.",
                        optionSignIds = listOf("pl.sign.b_1", "pl.sign.b_2", "pl.sign.b_9", "pl.sign.b_41"),
                        correctSignId = "pl.sign.b_9",
                        explanationPl = "B-9 przedstawia rower w czerwonej obwódce — zakaz wjazdu rowerów."
                    ),
                    StageStep.TrueFalseQuestion(
                        id = "s8.c1",
                        promptPl = "Sprawdzian: znak B-21 zabrania wyłącznie skrętu w lewo — zawracać można.",
                        statementIsTrue = false,
                        explanationPl = "Fałsz! B-21 zakazuje zarówno skrętu w lewo, jak i zawracania.",
                        displaySignId = "pl.sign.b_21",
                        isCheckpoint = true
                    ),
                    StageStep.FindSignQuestion(
                        id = "s8.c2",
                        promptPl = "Sprawdzian: który znak to „zakaz wjazdu” (czerwone koło z białą belką)?",
                        optionSignIds = listOf("pl.sign.b_1", "pl.sign.b_2", "pl.sign.b_23", "pl.sign.b_9"),
                        correctSignId = "pl.sign.b_2",
                        explanationPl = "B-2 zabrania wjazdu od strony znaku (często stoi na końcu drogi jednokierunkowej).",
                        isCheckpoint = true
                    ),
                    StageStep.ChoiceQuestion(
                        id = "s8.c3",
                        promptPl = "Sprawdzian: widzisz znak B-9 bez żadnej dodatkowej tabliczki. Co robisz?",
                        options = listOf(
                            AnswerOption("a", "Nie wjeżdżam rowerem za znak — wybieram inną drogę"),
                            AnswerOption("b", "Jadę powoli przy krawędzi"),
                            AnswerOption("c", "Jadę dalej, bo zakaz dotyczy tylko samochodów")
                        ),
                        correctOptionId = "a",
                        explanationPl = "B-9 dotyczy właśnie rowerów! Musisz ominąć ten odcinek.",
                        displaySignId = "pl.sign.b_9",
                        isCheckpoint = true
                    )
                )
            ),
            LearningStage(
                id = "stage.3.orders",
                order = 9,
                titlePl = "Nakazane kierunki jazdy",
                subtitlePl = "C-2, C-5, C-9 i C-12 — niebieskie strzałki",
                badgeLabelPl = "ETAP 9",
                estimatedMinutes = 2,
                kind = StageNodeKind.LESSON,
                steps = listOf(
                    StageStep.TheoryCard(
                        id = "s9.t1",
                        signId = "pl.sign.c_5",
                        headingPl = "C-2 i C-5: Nakaz kierunku",
                        tipPl = "Niebieskie okrągłe znaki ze strzałką pokazują JEDYNY dozwolony kierunek jazdy (np. C-5 prosto, C-2 w prawo za znakiem).",
                        mistakePl = "Nie lekceważ strzałek — obowiązują też rowerzystę na jezdni."
                    ),
                    StageStep.TheoryCard(
                        id = "s9.t2",
                        signId = "pl.sign.c_9",
                        headingPl = "C-9: Ominięcie przeszkody z prawej",
                        tipPl = "Strzałka skierowana ukośnie w dół w prawo nakazuje ominąć wysepkę lub słupek po prawej stronie.",
                        mistakePl = "Nie myl C-9 ze zwykłym skrętem w prawo na skrzyżowaniu!"
                    ),
                    StageStep.TheoryCard(
                        id = "s9.t3",
                        signId = "pl.sign.c_12",
                        headingPl = "C-12: Ruch okrężny",
                        tipPl = "Wokół wyspy ronda jedziemy zawsze przeciwnie do ruchu wskazówek zegara (w prawo wokół wyspy).",
                        mistakePl = "C-12 prawie zawsze łączy się ze znakiem A-7 (ustąp pierwszeństwa)."
                    ),
                    StageStep.FindSignQuestion(
                        id = "s9.c1",
                        promptPl = "Sprawdzian: wskaż znak „ruch okrężny” (rondo).",
                        optionSignIds = listOf("pl.sign.c_5", "pl.sign.c_9", "pl.sign.c_12", "pl.sign.a_8"),
                        correctSignId = "pl.sign.c_12",
                        explanationPl = "C-12 to niebieskie koło z trzema białymi strzałkami krążącymi wokół wyspy.",
                        isCheckpoint = true
                    ),
                    StageStep.ChoiceQuestion(
                        id = "s9.c2",
                        promptPl = "Sprawdzian: co nakazuje znak C-9 (strzałka ukośnie w dół w prawo)?",
                        options = listOf(
                            AnswerOption("a", "Ominięcie wysepki lub przeszkody po prawej stronie znaku"),
                            AnswerOption("b", "Skręt w prawo na najbliższym skrzyżowaniu"),
                            AnswerOption("c", "Zatrzymanie się przy krawężniku")
                        ),
                        correctOptionId = "a",
                        explanationPl = "C-9 wskazuje stronę omijania przeszkody po prawej.",
                        displaySignId = "pl.sign.c_9",
                        isCheckpoint = true
                    ),
                    StageStep.TrueFalseQuestion(
                        id = "s9.c3",
                        promptPl = "Sprawdzian: na znaku C-5 (strzałka prosto) możesz skręcić w lewo, jeśli nikt nie jedzie.",
                        statementIsTrue = false,
                        explanationPl = "Fałsz! C-5 nakazuje jazdę wyłącznie prosto.",
                        displaySignId = "pl.sign.c_5",
                        isCheckpoint = true
                    )
                )
            ),
            LearningStage(
                id = "stage.3.zones",
                order = 10,
                titlePl = "Wyzwanie: Strefy miejskie",
                subtitlePl = "D-40, D-42, D-47 i B-43 — piesi i włączanie się do ruchu",
                badgeLabelPl = "WYZWANIE",
                estimatedMinutes = 3,
                kind = StageNodeKind.BOSS,
                steps = listOf(
                    StageStep.TheoryCard(
                        id = "s10.t1",
                        signId = "pl.sign.d_40",
                        headingPl = "D-40: Strefa zamieszkania",
                        tipPl = "Limit prędkości to 20 km/h! Pieszy może iść całą szerokością drogi i ma pierwszeństwo przed wszystkimi pojazdami.",
                        mistakePl = "Wyjeżdżając ze strefy zamieszkania (D-41), włączasz się do ruchu i ustępujesz wszystkim."
                    ),
                    StageStep.TheoryCard(
                        id = "s10.t2",
                        signId = "pl.sign.d_47",
                        headingPl = "D-47: Koniec drogi wewnętrznej",
                        tipPl = "Wyjazd z drogi wewnętrznej (np. osiedla czy parkingu) to włączanie się do ruchu — ustępujesz wszystkim pojazdom i pieszym.",
                        mistakePl = "Zasada prawej ręki nie działa, gdy wyjeżdżasz z D-47 na drogę publiczną!"
                    ),
                    StageStep.ChoiceQuestion(
                        id = "s10.c1",
                        promptPl = "Sprawdzian: jaka prędkość maksymalna obowiązuje w strefie zamieszkania (D-40)?",
                        options = listOf(
                            AnswerOption("a", "20 km/h — i pieszy ma zawsze pierwszeństwo"),
                            AnswerOption("b", "30 km/h"),
                            AnswerOption("c", "50 km/h")
                        ),
                        correctOptionId = "a",
                        explanationPl = "W strefie zamieszkania maksymalna prędkość to 20 km/h, a pieszy ma bezwzględne pierwszeństwo.",
                        displaySignId = "pl.sign.d_40",
                        isCheckpoint = true
                    ),
                    StageStep.ChoiceQuestion(
                        id = "s10.c2",
                        promptPl = "Sprawdzian: wyjeżdżasz z drogi wewnętrznej (znak D-47). Kto ma pierwszeństwo?",
                        options = listOf(
                            AnswerOption("a", "Wszystkie pojazdy i piesi na drodze publicznej"),
                            AnswerOption("b", "Ty, jeśli nadjeżdżasz z prawej strony"),
                            AnswerOption("c", "Zawsze rowerzysta")
                        ),
                        correctOptionId = "a",
                        explanationPl = "Włączając się do ruchu z drogi wewnętrznej, ustępujesz wszystkim uczestnikom.",
                        displaySignId = "pl.sign.d_47",
                        isCheckpoint = true
                    ),
                    StageStep.FindSignQuestion(
                        id = "s10.c3",
                        promptPl = "Sprawdzian: dotknij znaku „obszar zabudowany”.",
                        optionSignIds = listOf("pl.sign.d_40", "pl.sign.d_42", "pl.sign.d_47", "pl.sign.b_43"),
                        correctSignId = "pl.sign.d_42",
                        explanationPl = "D-42 to biała tablica z czarną sylwetką budynków.",
                        isCheckpoint = true
                    ),
                    StageStep.TrueFalseQuestion(
                        id = "s10.c4",
                        promptPl = "Sprawdzian: znak B-43 wyznacza strefę ograniczonej prędkości (np. do 30 km/h).",
                        statementIsTrue = true,
                        explanationPl = "Prawda! Ograniczenie działa aż do przekreślonego znaku B-44.",
                        displaySignId = "pl.sign.b_43",
                        isCheckpoint = true
                    )
                )
            )
        )
    )

    private fun chapter4() = CourseChapter(
        id = "chapter.4.rail_plates",
        order = 4,
        titlePl = "Kolej i tabliczki",
        subtitlePl = "Słupki G, krzyże św. Andrzeja oraz ważne tabliczki T",
        medalTitlePl = "Bystry obserwator",
        medalEmoji = "🚆",
        accentKey = ChapterAccent.VIOLET,
        stages = listOf(
            LearningStage(
                id = "stage.4.railway",
                order = 11,
                titlePl = "Przejazdy kolejowe",
                subtitlePl = "A-9, A-10, słupki G-1a–c oraz krzyże G-3 i G-4",
                badgeLabelPl = "ETAP 11",
                estimatedMinutes = 2,
                kind = StageNodeKind.LESSON,
                steps = listOf(
                    StageStep.TheoryCard(
                        id = "s11.t1",
                        signId = "pl.sign.g_1a",
                        headingPl = "Słupki G-1a, G-1b i G-1c",
                        tipPl = "Odliczają odległość do torów: 3 kreski (G-1a) najdalej, 2 kreski (G-1b) w środku, 1 kreska (G-1c) tuż przed przejazdem.",
                        mistakePl = "Nie myl liczby kresek z liczbą torów!"
                    ),
                    StageStep.TheoryCard(
                        id = "s11.t2",
                        signId = "pl.sign.g_4",
                        headingPl = "Krzyż św. Andrzeja (G-3 i G-4)",
                        tipPl = "Pojedynczy krzyż G-3 oznacza 1 tor bez zapór. Podwójny krzyż G-4 oznacza 2 lub więcej torów — po przejeździe pierwszego pociągu upewnij się, czy nie jedzie drugi!",
                        mistakePl = "Nigdy nie omijaj opuszczających się zapór (A-9)."
                    ),
                    StageStep.FindSignQuestion(
                        id = "s11.c1",
                        promptPl = "Sprawdzian: wskaż znak oznaczający przejazd wielotorowy bez zapór.",
                        optionSignIds = listOf("pl.sign.g_3", "pl.sign.g_4", "pl.sign.g_1a", "pl.sign.a_9"),
                        correctSignId = "pl.sign.g_4",
                        explanationPl = "G-4 to podwójny krzyż św. Andrzeja (więcej niż jeden tor).",
                        isCheckpoint = true
                    ),
                    StageStep.ChoiceQuestion(
                        id = "s11.c2",
                        promptPl = "Sprawdzian: co oznaczają TRZY czerwone kreski na słupku G-1a?",
                        options = listOf(
                            AnswerOption("a", "Pierwszy słupek przed przejazdem (najdalej od torów)"),
                            AnswerOption("b", "Trzy tory kolejowe"),
                            AnswerOption("c", "Słupek najbliżej torów")
                        ),
                        correctOptionId = "a",
                        explanationPl = "Słupki odliczają: 3 kreski → 2 kreski → 1 kreska tuż przed torami.",
                        displaySignId = "pl.sign.g_1a",
                        isCheckpoint = true
                    ),
                    StageStep.TrueFalseQuestion(
                        id = "s11.c3",
                        promptPl = "Sprawdzian: przed przejazdem z zaporami (A-9) można wjechać, gdy zapory dopiero zaczynają się opuszczać.",
                        statementIsTrue = false,
                        explanationPl = "Fałsz! Nie wolno wjeżdżać, gdy zapory są opuszczane, opuszczone albo podnoszone.",
                        displaySignId = "pl.sign.a_9",
                        isCheckpoint = true
                    )
                )
            ),
            LearningStage(
                id = "stage.4.plates",
                order = 12,
                titlePl = "Tabliczki pod znakami",
                subtitlePl = "T-1, T-6a, T-22 i T-27 — małe znaki, wielkie znaczenie",
                badgeLabelPl = "ETAP 12",
                estimatedMinutes = 2,
                kind = StageNodeKind.LESSON,
                steps = listOf(
                    StageStep.TheoryCard(
                        id = "s12.t1",
                        signId = "pl.sign.t_22",
                        headingPl = "T-22: Nie dotyczy rowerów",
                        tipPl = "Biała tabliczka z rowerem pod znakiem B-2 (zakaz wjazdu) lub D-3 zwalnia rowerzystów jednośladowych z zakazu — np. przy kontrapasie.",
                        mistakePl = "Bez T-22 wjazd pod prąd w ulicę jednokierunkową jest zabroniony!"
                    ),
                    StageStep.TheoryCard(
                        id = "s12.t2",
                        signId = "pl.sign.t_6a",
                        headingPl = "T-6a: Łamane pierwszeństwo",
                        tipPl = "Gruba linia pokazuje drogę z pierwszeństwem, a cienkie linie — drogi podporządkowane.",
                        mistakePl = "Zawsze sprawdzaj, czy gruba linia skręca!"
                    ),
                    StageStep.ChoiceQuestion(
                        id = "s12.c1",
                        promptPl = "Sprawdzian: pod znakiem B-2 wisi tabliczka T-22 z rowerem. Czy możesz wjechać rowerem?",
                        options = listOf(
                            AnswerOption("a", "Tak — zakaz wjazdu nie dotyczy rowerów"),
                            AnswerOption("b", "Nie — nadal nie wolno"),
                            AnswerOption("c", "Tylko prowadząc rower pieszo")
                        ),
                        correctOptionId = "a",
                        explanationPl = "T-22 oznacza „nie dotyczy rowerów jednośladowych”.",
                        displaySignId = "pl.sign.t_22",
                        isCheckpoint = true
                    ),
                    StageStep.FindSignQuestion(
                        id = "s12.c2",
                        promptPl = "Sprawdzian: dotknij tabliczki „przejście szczególnie uczęszczane przez dzieci”.",
                        optionSignIds = listOf("pl.sign.t_1", "pl.sign.t_6a", "pl.sign.t_22", "pl.sign.t_27"),
                        correctSignId = "pl.sign.t_27",
                        explanationPl = "T-27 (żółta tabliczka „Agatka”) ostrzega o dzieciach przy przejściu.",
                        isCheckpoint = true
                    ),
                    StageStep.TrueFalseQuestion(
                        id = "s12.c3",
                        promptPl = "Sprawdzian: tabliczka T-1 podaje odległość do miejsca niebezpiecznego lub początku zakazu.",
                        statementIsTrue = true,
                        explanationPl = "Prawda! Dzięki niej wiesz, ile metrów zostało do zagrożenia.",
                        displaySignId = "pl.sign.t_1",
                        isCheckpoint = true
                    )
                )
            ),
            LearningStage(
                id = "stage.4.boss_bent",
                order = 13,
                titlePl = "Wyzwanie: Łamane pierwszeństwo",
                subtitlePl = "Rozwiąż prawdziwe skrzyżowanie z tabliczką T-6a",
                badgeLabelPl = "WYZWANIE",
                estimatedMinutes = 3,
                kind = StageNodeKind.BOSS,
                steps = listOf(
                    StageStep.TheoryCard(
                        id = "s13.t1",
                        signId = "pl.sign.t_6a",
                        headingPl = "Finał rozdziału z T-6a!",
                        tipPl = "Sprawdź przebieg grubej linii na mapie. Pojazdy na głównej drodze jadą przed tymi z dróg podporządkowanych.",
                        mistakePl = "Dotknij tabliczki T-6a na mapie, jeśli potrzebujesz podpowiedzi."
                    ),
                    StageStep.IntersectionChallenge(
                        id = "s13.c1",
                        scenarioId = "intersection.bent_priority_t6a",
                        promptPl = "Mapa: droga z pierwszeństwem skręca (T-6a). Ustal kolejność przejazdu!",
                        isCheckpoint = true
                    ),
                    StageStep.ChoiceQuestion(
                        id = "s13.c2",
                        promptPl = "Sprawdzian: co oznacza gruba linia na tabliczce T-6a?",
                        options = listOf(
                            AnswerOption("a", "Przebieg drogi z pierwszeństwem"),
                            AnswerOption("b", "Ścieżkę rowerową"),
                            AnswerOption("c", "Zakaz wjazdu")
                        ),
                        correctOptionId = "a",
                        explanationPl = "Gruba kreska to główna droga, a cienkie — drogi podporządkowane.",
                        displaySignId = "pl.sign.t_6a",
                        isCheckpoint = true
                    )
                )
            )
        )
    )

    private fun chapter5() = CourseChapter(
        id = "chapter.5.intersections_master",
        order = 5,
        titlePl = "Mistrz skrzyżowań",
        subtitlePl = "Zasada prawej ręki, 3 pojazdy, rondo, światła S-2 i tramwaj",
        medalTitlePl = "Król skrzyżowań",
        medalEmoji = "🚦",
        accentKey = ChapterAccent.MAGENTA,
        stages = listOf(
            LearningStage(
                id = "stage.5.equal_pair",
                order = 14,
                titlePl = "Zasada prawej ręki",
                subtitlePl = "Dwa skrzyżowania równorzędne — kiedy ustępujesz?",
                badgeLabelPl = "ETAP 14",
                estimatedMinutes = 3,
                kind = StageNodeKind.LESSON,
                steps = listOf(
                    StageStep.TheoryCard(
                        id = "s14.t1",
                        signId = "pl.sign.a_5",
                        headingPl = "Patrz zawsze w swoją prawą stronę!",
                        tipPl = "Gdy nie ma znaków pierwszeństwa ani świateł, ustępujesz pojazdowi nadjeżdżającemu z prawej strony.",
                        mistakePl = "Prawa strona to prawa strona KIERUJĄCEGO, a nie zawsze prawa strona ekranu!"
                    ),
                    StageStep.IntersectionChallenge(
                        id = "s14.c1",
                        scenarioId = "intersection.equal_right_hand",
                        promptPl = "Mapa 1/2: Kto ma wolną prawą stronę?",
                        isCheckpoint = true
                    ),
                    StageStep.IntersectionChallenge(
                        id = "s14.c2",
                        scenarioId = "intersection.equal_free_right",
                        promptPl = "Mapa 2/2: Sprawdź, czy teraz twoja prawa strona jest wolna!",
                        isCheckpoint = true
                    )
                )
            ),
            LearningStage(
                id = "stage.5.three_vehicles",
                order = 15,
                titlePl = "Trzy pojazdy na skrzyżowaniu",
                subtitlePl = "Ustal kolejność 1. → 2. → 3. na trudniejszych mapach",
                badgeLabelPl = "ETAP 15",
                estimatedMinutes = 4,
                kind = StageNodeKind.LESSON,
                steps = listOf(
                    StageStep.TheoryCard(
                        id = "s15.t1",
                        signId = "pl.sign.d_1",
                        headingPl = "Krok po kroku: 1., potem 2., potem 3.",
                        tipPl = "Najpierw szuka się pojazdu na głównej drodze lub z wolną prawą stroną. Gdy on przejedzie, droga otwiera się dla kolejnego!",
                        mistakePl = "Skorzystaj z przycisku „Podświetl drogę”, jeśli się wahasz."
                    ),
                    StageStep.IntersectionChallenge(
                        id = "s15.c1",
                        scenarioId = "intersection.equal_three_vehicles",
                        promptPl = "Mapa 1/2: Równorzędne z trzema pojazdami — wskaż 1., 2. i 3.!",
                        isCheckpoint = true
                    ),
                    StageStep.IntersectionChallenge(
                        id = "s15.c2",
                        scenarioId = "intersection.priority_three_vehicles",
                        promptPl = "Mapa 2/2: Znaki D-1 i A-7 z trzema pojazdami!",
                        isCheckpoint = true
                    )
                )
            ),
            LearningStage(
                id = "stage.5.roundabout",
                order = 16,
                titlePl = "Rondo bez tajemnic",
                subtitlePl = "C-12 + A-7 — ustąp jadącym wokół wyspy",
                badgeLabelPl = "ETAP 16",
                estimatedMinutes = 3,
                kind = StageNodeKind.LESSON,
                steps = listOf(
                    StageStep.TheoryCard(
                        id = "s16.t1",
                        signId = "pl.sign.c_12",
                        headingPl = "Rondo z C-12 i A-7",
                        tipPl = "Gdy przed wjazdem stoi trójkąt A-7, ustępujesz pojazdom już jadącym po rondzie.",
                        mistakePl = "Zasygnalizuj zjazd z ronda, gdy opuszczasz wyspę!"
                    ),
                    StageStep.IntersectionChallenge(
                        id = "s16.c1",
                        scenarioId = "intersection.roundabout_c12_a7",
                        promptPl = "Mapa: Rondo ze znakami C-12 i A-7. Kto jedzie pierwszy?",
                        isCheckpoint = true
                    ),
                    StageStep.TrueFalseQuestion(
                        id = "s16.c2",
                        promptPl = "Sprawdzian: gdy przed rondem widzisz C-12 i A-7, ustępujesz pojazdom jadącym już wokół wyspy.",
                        statementIsTrue = true,
                        explanationPl = "Prawda! Wjeżdżasz dopiero wtedy, gdy możesz bezpiecznie dołączyć.",
                        displaySignId = "pl.sign.a_7",
                        isCheckpoint = true
                    )
                )
            ),
            LearningStage(
                id = "stage.5.lights_tram",
                order = 17,
                titlePl = "Wyzwanie: Światła i tramwaj",
                subtitlePl = "Zielona strzałka S-2 oraz tramwaj i skręt w lewo",
                badgeLabelPl = "WYZWANIE",
                estimatedMinutes = 4,
                kind = StageNodeKind.BOSS,
                steps = listOf(
                    StageStep.TheoryCard(
                        id = "s17.t1",
                        signId = "pl.sign.a_21",
                        headingPl = "Uwaga na światła i tramwaj!",
                        tipPl = "Przy zielonej strzałce S-2 zawsze najpierw się zatrzymujesz (jak przy STOP) i ustępujesz pieszym oraz pojazdom. Na skrzyżowaniu z tramwajem często to on ma pierwszeństwo!",
                        mistakePl = "Przecinaj szyny tramwajowe pod bezpiecznym kątem, żeby koło nie wpadło w rowek."
                    ),
                    StageStep.IntersectionChallenge(
                        id = "s17.c1",
                        scenarioId = "intersection.traffic_lights_s2",
                        promptPl = "Mapa 1/2: Zielona strzałka warunkowa S-2 — pamiętaj o STOP!",
                        isCheckpoint = true
                    ),
                    StageStep.IntersectionChallenge(
                        id = "s17.c2",
                        scenarioId = "intersection.tram_and_left_turn",
                        promptPl = "Mapa 2/2: Tramwaj i skręt w lewo — kto pierwszy?",
                        isCheckpoint = true
                    ),
                    StageStep.TrueFalseQuestion(
                        id = "s17.c3",
                        promptPl = "Sprawdzian: przy zielonej strzałce S-2 można przejechać bez zatrzymania.",
                        statementIsTrue = false,
                        explanationPl = "Fałsz! Warunkowa zielona strzałka S-2 wymaga zatrzymania przed sygnalizatorem i ustąpienia pierwszeństwa.",
                        displaySignId = "pl.sign.a_29",
                        isCheckpoint = true
                    )
                )
            )
        )
    )

    private fun chapter6() = CourseChapter(
        id = "chapter.6.final",
        order = 6,
        titlePl = "Karta rowerowa — finał",
        subtitlePl = "Wiek, chodnik, obowiązkowy sprzęt, kask i test finałowy",
        medalTitlePl = "Rowerowy Mistrz",
        medalEmoji = "🏆",
        accentKey = ChapterAccent.GOLD,
        stages = listOf(
            LearningStage(
                id = "stage.6.age_sidewalk",
                order = 18,
                titlePl = "Wiek, jezdnia i chodnik",
                subtitlePl = "Karta rowerowa od 10 lat i wyjątki jazdy po chodniku",
                badgeLabelPl = "ETAP 18",
                estimatedMinutes = 2,
                kind = StageNodeKind.LESSON,
                steps = listOf(
                    StageStep.TheoryCard(
                        id = "s18.t1",
                        signId = "pl.sign.c_13",
                        headingPl = "Kto potrzebuje karty rowerowej?",
                        tipPl = "Dziecko do 10 lat jedzie tylko pod opieką dorosłego. Od 10 do 18 lat potrzebujesz karty rowerowej, aby samodzielnie jeździć po drogach publicznych.",
                        mistakePl = "Po chodniku wolno jechać tylko w wyjątkach: opieka nad dzieckiem do 10 lat, zła pogoda lub brak DDR przy chodniku ≥ 2 m i limicie > 50 km/h."
                    ),
                    StageStep.ChoiceQuestion(
                        id = "s18.c1",
                        promptPl = "Sprawdzian: od jakiego wieku można samodzielnie jeździć rowerem z kartą rowerową?",
                        options = listOf(
                            AnswerOption("a", "Od 10 lat"),
                            AnswerOption("b", "Od 7 lat bez dokumentu"),
                            AnswerOption("c", "Dopiero od 18 lat")
                        ),
                        correctOptionId = "a",
                        explanationPl = "Osoby w wieku 10–18 lat potrzebują karty rowerowej.",
                        isCheckpoint = true
                    ),
                    StageStep.TrueFalseQuestion(
                        id = "s18.c2",
                        promptPl = "Sprawdzian: możesz wjechać na chodnik, żeby ominąć czerwone światło.",
                        statementIsTrue = false,
                        explanationPl = "Fałsz! Omijanie czerwonego światła po chodniku jest surowo zabronione.",
                        isCheckpoint = true
                    ),
                    StageStep.TrueFalseQuestion(
                        id = "s18.c3",
                        promptPl = "Sprawdzian: podczas ulewy, gęstej mgły lub śnieżycy wyjątkowo możesz jechać ostrożnie po chodniku.",
                        statementIsTrue = true,
                        explanationPl = "Prawda! Złe warunki pogodowe to jeden z ustawowych wyjątków.",
                        isCheckpoint = true
                    )
                )
            ),
            LearningStage(
                id = "stage.6.equipment_helmet",
                order = 19,
                titlePl = "Sprzęt roweru i kask",
                subtitlePl = "Światła, hamulec, dzwonek oraz prawo o kasku od 2026 r.",
                badgeLabelPl = "ETAP 19",
                estimatedMinutes = 2,
                kind = StageNodeKind.LESSON,
                steps = listOf(
                    StageStep.TheoryCard(
                        id = "s19.t1",
                        signId = "pl.sign.a_24",
                        headingPl = "Obowiązkowe wyposażenie i kask",
                        tipPl = "Rower musi mieć: z przodu białe lub żółte selektywne światło, z tyłu czerwone światło + czerwony odblask (nie trójkąt!), sprawny hamulec i dzwonek. Od 3 czerwca 2026 r. osoby do 16 lat muszą też jeździć w kasku!",
                        mistakePl = "Licznik i bagażnik są fajne, ale nie są obowiązkowe."
                    ),
                    StageStep.ChoiceQuestion(
                        id = "s19.c1",
                        promptPl = "Sprawdzian: kto w Polsce ma obowiązek jazdy w kasku ochronnym (od 3 czerwca 2026 r.)?",
                        options = listOf(
                            AnswerOption("a", "Każdy kierujący rowerem, który nie ukończył 16 lat"),
                            AnswerOption("b", "Tylko dorośli poza miastem"),
                            AnswerOption("c", "Nikt — kask jest wyłącznie dobrowolny")
                        ),
                        correctOptionId = "a",
                        explanationPl = "Zgodnie z Dz.U. 2025 poz. 1676 (Art. 33 ust. 1b PoRD) dzieci i młodzież do 16 lat muszą używać kasku.",
                        isCheckpoint = true
                    ),
                    StageStep.ChoiceQuestion(
                        id = "s19.c2",
                        promptPl = "Sprawdzian: który zestaw zawiera WYŁĄCZNIE obowiązkowe wyposażenie roweru?",
                        options = listOf(
                            AnswerOption("a", "Światła (przód/tył), czerwony odblask, hamulec i dzwonek"),
                            AnswerOption("b", "Bagażnik, licznik i lusterko"),
                            AnswerOption("c", "Tylko dzwonek i stopka")
                        ),
                        correctOptionId = "a",
                        explanationPl = "Taki rower jest sprawny i gotowy do bezpiecznej jazdy po drodze!",
                        isCheckpoint = true
                    ),
                    StageStep.TrueFalseQuestion(
                        id = "s19.c3",
                        promptPl = "Sprawdzian: tylny czerwony odblask roweru powinien mieć kształt trójkąta.",
                        statementIsTrue = false,
                        explanationPl = "Fałsz! Tylny odblask roweru musi mieć kształt INNY niż trójkąt (trójkąt jest dla przyczep).",
                        isCheckpoint = true
                    )
                )
            ),
            LearningStage(
                id = "stage.6.final_exam",
                order = 20,
                titlePl = "Finał: Rowerowy Mistrz!",
                subtitlePl = "6 szybkich pytań ze wszystkich rozdziałów kursu",
                badgeLabelPl = "FINAŁ",
                estimatedMinutes = 3,
                kind = StageNodeKind.BOSS,
                steps = listOf(
                    StageStep.TheoryCard(
                        id = "s20.t1",
                        signId = "pl.sign.d_1",
                        headingPl = "Ostatni przystanek przed medalem!",
                        tipPl = "Pokaż wszystko, czego się nauczyłeś w 6 rozdziałach. Powodzenia, przyszły Rowerowy Mistrzu!",
                        mistakePl = "Czytaj uważnie pytania — nie śpiesz się."
                    ),
                    StageStep.FindSignQuestion(
                        id = "s20.c1",
                        promptPl = "Finał 1/6: wskaż znak zakazu wjazdu rowerów.",
                        optionSignIds = listOf("pl.sign.b_9", "pl.sign.c_13", "pl.sign.a_24", "pl.sign.b_2"),
                        correctSignId = "pl.sign.b_9",
                        explanationPl = "B-9 zakazuje wjazdu rowerów.",
                        isCheckpoint = true
                    ),
                    StageStep.ChoiceQuestion(
                        id = "s20.c2",
                        promptPl = "Finał 2/6: co robisz przy zwykłym przejściu dla pieszych (D-6)?",
                        options = listOf(
                            AnswerOption("a", "Schodzę z roweru i przeprowadzam go"),
                            AnswerOption("b", "Przejeżdżam szybko między pieszymi"),
                            AnswerOption("c", "Jadę, jeśli nie ma aut")
                        ),
                        correctOptionId = "a",
                        explanationPl = "Przez samo przejście dla pieszych (D-6) przeprowadzasz rower.",
                        displaySignId = "pl.sign.d_6",
                        isCheckpoint = true
                    ),
                    StageStep.TrueFalseQuestion(
                        id = "s20.c3",
                        promptPl = "Finał 3/6: w strefie zamieszkania (D-40) limit prędkości to 20 km/h, a pieszy ma pierwszeństwo.",
                        statementIsTrue = true,
                        explanationPl = "Prawda! W D-40 pieszy może korzystać z całej szerokości drogi.",
                        displaySignId = "pl.sign.d_40",
                        isCheckpoint = true
                    ),
                    StageStep.FindSignQuestion(
                        id = "s20.c4",
                        promptPl = "Finał 4/6: dotknij tabliczki „nie dotyczy rowerów” (T-22).",
                        optionSignIds = listOf("pl.sign.t_1", "pl.sign.t_6a", "pl.sign.t_22", "pl.sign.t_27"),
                        correctSignId = "pl.sign.t_22",
                        explanationPl = "T-22 zwalnia rowery jednośladowe spod zakazu.",
                        isCheckpoint = true
                    ),
                    StageStep.ChoiceQuestion(
                        id = "s20.c5",
                        promptPl = "Finał 5/6: jedziesz bez znaków na skrzyżowaniu równorzędnym (A-5). Komu ustępujesz?",
                        options = listOf(
                            AnswerOption("a", "Pojazdowi z prawej strony"),
                            AnswerOption("b", "Pojazdowi z lewej strony"),
                            AnswerOption("c", "Nikomu")
                        ),
                        correctOptionId = "a",
                        explanationPl = "Zawsze obowiązuje zasada prawej ręki!",
                        displaySignId = "pl.sign.a_5",
                        isCheckpoint = true
                    ),
                    StageStep.TrueFalseQuestion(
                        id = "s20.c6",
                        promptPl = "Finał 6/6: przed znakiem B-20 STOP wystarczy zwolnić, jeśli nic nie jedzie.",
                        statementIsTrue = false,
                        explanationPl = "Fałsz! STOP wymaga zawsze całkowitego zatrzymania kół.",
                        displaySignId = "pl.sign.b_20",
                        isCheckpoint = true
                    )
                )
            )
        )
    )
}
