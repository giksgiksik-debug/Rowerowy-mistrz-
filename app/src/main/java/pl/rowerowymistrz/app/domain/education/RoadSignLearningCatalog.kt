package pl.rowerowymistrz.app.domain.education

/**
 * Source-linked starter curriculum for the Polish bicycle-safety course.
 * Sign illustrations are loaded from the reviewed SVG assets mapped by sign code.
 */
object RoadSignLearningCatalog {
    private const val CHECKED_AT = "2026-11-01"

    private val legalSource = ContentSource(
        id = "pl-road-sign-regulation",
        title = "Rozporządzenie w sprawie znaków i sygnałów drogowych — tekst jednolity Dz.U. 2019 poz. 2310, z późn. zm.",
        publisher = "Dziennik Ustaw / ELI",
        url = "https://eli.gov.pl/api/acts/DU/2019/2310/text.html",
        checkedAt = CHECKED_AT
    )
    private val amendmentSource = ContentSource(
        id = "pl-road-sign-amendment-2026-133",
        title = "Rozporządzenie zmieniające w sprawie znaków i sygnałów drogowych, Dz.U. 2026 poz. 133",
        publisher = "Dziennik Ustaw / ELI",
        url = "https://eli.gov.pl/api/acts/DU/2026/133/text.pdf",
        checkedAt = CHECKED_AT
    )
    private val technicalSource = ContentSource(
        id = "pl-road-sign-technical-amendment-2026-132",
        title = "Zmiana warunków technicznych znaków i sygnałów drogowych, Dz.U. 2026 poz. 132",
        publisher = "Dziennik Ustaw / ELI",
        url = "https://eli.gov.pl/api/acts/DU/2026/132/text.pdf",
        checkedAt = CHECKED_AT
    )

    private val policeCurriculumSource = ContentSource(
        id = "police-malopolska-karta-rowerowa",
        title = "Karta Rowerowa — materiały edukacyjne (9 tematów)",
        publisher = "Komenda Wojewódzka Policji w Krakowie / Małopolska Wojewódzka Rada BRD",
        url = "https://malopolska.policja.gov.pl/krk/dziala/ruch-drogowy/karta-rowero/2330,Karta-Rowerowa-materialy-edukacyjne.html",
        checkedAt = "2026-11-23"
    )
    private val gliwiceScopeSource = ContentSource(
        id = "sp32-gliwice-exam-scope",
        title = "Zakres zagadnień do egzaminu na kartę rowerową",
        publisher = "Szkoła Podstawowa nr 32 w Gliwicach",
        url = "https://www.sp32.zsp9.gliwice.pl/images/dokumenty/karta_rowerowa/zakres_zagadnien_do_egzaminu_na_karte_rowerowa.pdf",
        checkedAt = "2026-11-23"
    )
    private val kartaRegulationSource = ContentSource(
        id = "karta-rowerowa-regulation-2013-512",
        title = "Rozporządzenie w sprawie uzyskiwania karty rowerowej, Dz.U. 2013 poz. 512",
        publisher = "Dziennik Ustaw / ELI",
        url = "https://eli.gov.pl/eli/DU/2013/512/ogl",
        checkedAt = "2026-11-23"
    )

    private val driverActSource = ContentSource(
        id = "drivers-act-consolidated-2025-1226",
        title = "Ustawa o kierujących pojazdami — tekst jednolity Dz.U. 2025 poz. 1226",
        publisher = "Dziennik Ustaw / ELI",
        url = "https://eli.gov.pl/eli/DU/2025/1226/ogl",
        checkedAt = "2026-11-23"
    )
    private val helmetAmendmentSource = ContentSource(
        id = "road-traffic-amendment-2025-1676",
        title = "Ustawa zmieniająca Prawo o ruchu drogowym, Dz.U. 2025 poz. 1676",
        publisher = "Dziennik Ustaw / ELI",
        url = "https://eli.gov.pl/api/acts/DU/2025/1676/text.pdf",
        checkedAt = "2026-11-23"
    )
    private val sources = listOf(legalSource, amendmentSource, technicalSource, policeCurriculumSource, gliwiceScopeSource, kartaRegulationSource, driverActSource, helmetAmendmentSource)
    private val signSources = setOf(legalSource.id, amendmentSource.id, technicalSource.id)

    private fun sign(
        code: String,
        name: String,
        category: RoadSignCategory,
        explanation: String,
        action: String,
        reference: String,
        priority: SignLearningPriority = SignLearningPriority.CORE,
        mistake: String = "Nie ignoruj znaku tylko dlatego, że jedziesz rowerem."
    ) = RoadSign(
        id = "pl.sign.${code.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')}",
        code = code,
        namePl = name,
        category = category,
        explanationPl = explanation,
        sourceIds = signSources,
        priority = priority,
        cyclistActionPl = action,
        commonMistakePl = mistake,
        legalReference = reference,
        reviewStatus = ContentReviewStatus.LEGAL_TEXT_REVIEWED,
        imageAssetKey = RoadSignSvgAssets.pathFor(code)
    )

    val signs: List<RoadSign> = listOf(
        sign("A-5", "skrzyżowanie dróg", RoadSignCategory.WARNING,
            "Przed tobą skrzyżowanie dróg.", "Zwolnij, obserwuj znaki i innych uczestników; ustal pierwszeństwo przed wjazdem.", "§ 5"),
        sign("A-7", "ustąp pierwszeństwa", RoadSignCategory.WARNING,
            "Na najbliższym skrzyżowaniu musisz ustąpić pierwszeństwa pojazdom na drodze z pierwszeństwem.", "Zwolnij i w razie potrzeby zatrzymaj się. Wjedź dopiero, gdy możesz zrobić to bezpiecznie.", "§ 5",
            mistake = "Trójkąt A-7 nie oznacza automatycznie STOP — zatrzymujesz się, gdy wymaga tego sytuacja."),
        sign("A-8", "skrzyżowanie o ruchu okrężnym", RoadSignCategory.WARNING,
            "Zbliżasz się do skrzyżowania, na którym ruch odbywa się wokół wyspy lub placu.", "Zwolnij i odczytaj znaki określające pierwszeństwo; obserwuj pojazdy już jadące po rondzie.", "§ 5"),
        sign("A-9", "przejazd kolejowy z zaporami", RoadSignCategory.WARNING,
            "Przed tobą przejazd kolejowy z zaporami lub półzaporami.", "Zwolnij. Nie wjeżdżaj, gdy zapory są opuszczane, opuszczone lub podnoszone.", "§ 6"),
        sign("A-10", "przejazd kolejowy bez zapór", RoadSignCategory.WARNING,
            "Przed tobą przejazd kolejowy bez zapór i półzapór.", "Zwolnij, zatrzymaj się w razie potrzeby i upewnij się, że nie nadjeżdża pociąg.", "§ 6"),
        sign("A-16", "przejście dla pieszych", RoadSignCategory.WARNING,
            "Zbliżasz się do przejścia dla pieszych.", "Zwolnij i obserwuj pieszych; nie jedź przez przejście jak przez przejazd rowerowy.", "§ 8"),
        sign("A-17", "dzieci", RoadSignCategory.WARNING,
            "W pobliżu mogą znajdować się dzieci.", "Zwolnij i bądź gotowy do zatrzymania.", "§ 8"),
        sign("A-21", "tramwaj", RoadSignCategory.WARNING,
            "Przed tobą tory tramwajowe lub przejazd przez torowisko.", "Zwolnij, sprawdź oba kierunki i nie wjeżdżaj na torowisko, jeśli nie możesz go opuścić.", "§ 10"),
        sign("A-24", "rowerzyści", RoadSignCategory.WARNING,
            "W tym miejscu rowerzyści wjeżdżają na jezdnię lub ją przecinają.", "Zachowaj ostrożność i obserwuj innych rowerzystów oraz pojazdy.", "§ 10"),
        sign("A-29", "sygnały świetlne", RoadSignCategory.WARNING,
            "Zbliżasz się do miejsca, w którym ruchem kieruje sygnalizacja świetlna.", "Obserwuj sygnalizator i stosuj się do jego sygnałów.", "§ 11"),
        sign("A-30", "inne niebezpieczeństwo", RoadSignCategory.WARNING,
            "Występuje inne zagrożenie, którego rodzaj może być wyjaśniony tabliczką.", "Odczytaj tabliczkę, zwolnij i dostosuj jazdę do zagrożenia.", "§ 11"),
        sign("B-1", "zakaz ruchu w obu kierunkach", RoadSignCategory.PROHIBITION,
            "Nie wolno wjeżdżać ani poruszać się tą drogą w żadnym kierunku, z uwzględnieniem wyjątków wskazanych przepisami lub tabliczką.", "Nie wjeżdżaj za znak; poszukaj dozwolonej trasy.", "§ 15–16"),
        sign("B-2", "zakaz wjazdu", RoadSignCategory.PROHIBITION,
            "Nie wolno wjechać na drogę od strony, z której ustawiono znak.", "Nie wjeżdżaj z tej strony; poszukaj legalnego wjazdu.", "§ 16"),
        sign("B-9", "zakaz wjazdu rowerów", RoadSignCategory.PROHIBITION,
            "Rowerom nie wolno poruszać się jezdnią i poboczem za tym znakiem.", "Nie wjeżdżaj rowerem; wybierz inną dozwoloną drogę.", "§ 18 ust. 10"),
        sign("B-20", "stop", RoadSignCategory.PROHIBITION,
            "Musisz całkowicie się zatrzymać i ustąpić pierwszeństwa.", "Zatrzymaj rower przed linią lub w miejscu zapewniającym widoczność; rusz dopiero, gdy jest bezpiecznie.", "§ 21",
            mistake = "Samo zwolnienie nie wystarcza — znak STOP wymaga zatrzymania."),
        sign("B-21", "zakaz skręcania w lewo", RoadSignCategory.PROHIBITION,
            "Nie wolno skręcić w lewo; znak zakazuje także zawracania.", "Wybierz dozwolony kierunek jazdy.", "§ 22"),
        sign("B-22", "zakaz skręcania w prawo", RoadSignCategory.PROHIBITION,
            "Nie wolno skręcić w prawo.", "Jedź w dozwolonym kierunku i nie omijaj zakazu chodnikiem.", "§ 22"),
        sign("C-12", "ruch okrężny", RoadSignCategory.ORDER,
            "Nakazuje jazdę wokół wyspy lub placu w kierunku wskazanym strzałkami.", "Poruszaj się zgodnie z kierunkiem strzałek i stosuj się do znaków pierwszeństwa.", "§ 36"),
        sign("C-13", "droga dla rowerów", RoadSignCategory.ORDER,
            "Oznacza drogę przeznaczoną dla rowerzystów; trzeba z niej korzystać, jeśli jest wyznaczona dla twojego kierunku jazdy.", "Jedź wyznaczoną drogą dla rowerów zgodnie z jej przebiegiem.", "§ 37",
            mistake = "To nie jest tylko sugestia trasy — znak oznacza drogę przeznaczoną dla rowerów."),
        sign("C-13a", "koniec drogi dla rowerów", RoadSignCategory.ORDER,
            "Oznacza koniec drogi dla rowerów.", "Przygotuj się do dalszej jazdy zgodnie z oznakowaniem i przepisami.", "§ 37"),
        sign("C-16", "droga dla pieszych", RoadSignCategory.ORDER,
            "Oznacza drogę przeznaczoną dla pieszych.", "Nie traktuj jej jak drogi dla rowerów; zsiądź i prowadź rower, chyba że inne oznakowanie dopuszcza ruch rowerów.", "§ 39"),
        sign("C-16a", "koniec drogi dla pieszych", RoadSignCategory.ORDER,
            "Oznacza koniec drogi przeznaczonej dla pieszych.", "Sprawdź dalsze oznakowanie i wybierz właściwe miejsce do jazdy.", "§ 39"),
        sign("C-13 + C-16 (uklad poziomy)", "droga dla pieszych i rowerów — ruch wspólny", RoadSignCategory.ORDER,
            "Symbole oddzielone poziomą kreską oznaczają wspólną przestrzeń pieszych i rowerzystów.", "Korzystaj z całej szerokości, zachowując szczególną ostrożność i pierwszeństwo bezpieczeństwa pieszych.", "§ 40 ust. 1",
            mistake = "Pozioma kreska oznacza wspólną przestrzeń, a nie dwa osobne pasy."),
        sign("C-13 + C-16 (uklad pionowy)", "droga dla rowerów i droga dla pieszych — rozdzielone", RoadSignCategory.ORDER,
            "Symbole oddzielone pionową kreską oznaczają osobne części drogi dla rowerów i pieszych.", "Jedź po stronie przeznaczonej dla rowerów, wskazanej na znaku.", "§ 40 ust. 2",
            mistake = "Pionowa kreska oznacza rozdzielenie przestrzeni — nie jedź po stronie pieszych."),
        sign("D-1", "droga z pierwszeństwem", RoadSignCategory.INFORMATION,
            "Oznacza początek lub kontynuację drogi z pierwszeństwem.", "Na skrzyżowaniu uwzględnij przebieg drogi z pierwszeństwem i pozostałe znaki.", "§ 43"),
        sign("D-2", "koniec drogi z pierwszeństwem", RoadSignCategory.INFORMATION,
            "Oznacza koniec drogi z pierwszeństwem.", "Przed kolejnym skrzyżowaniem ponownie ustal zasady pierwszeństwa.", "§ 43"),
        sign("D-3", "droga jednokierunkowa", RoadSignCategory.INFORMATION,
            "Na tej drodze lub jezdni ruch odbywa się w jednym kierunku.", "Nie jedź pod prąd; wyjątek dla rowerów musi wynikać z odpowiedniego oznakowania.", "§ 44"),
        sign("D-4a", "droga bez przejazdu", RoadSignCategory.INFORMATION,
            "Droga kończy się bez przejazdu dla ruchu przelotowego.", "Jeśli nie ma dodatkowych informacji o przejeździe dla rowerów, nie zakładaj, że możesz przejechać dalej.", "§ 45"),
        sign("D-4b", "wjazd na drogę bez przejazdu", RoadSignCategory.INFORMATION,
            "Informuje o drodze bez przejazdu, do której wjazd znajduje się w kierunku wskazanym na znaku.", "Zwróć uwagę na przebieg drogi i ewentualne dodatkowe oznaczenia.", "§ 45"),
        sign("D-6", "przejście dla pieszych", RoadSignCategory.INFORMATION,
            "Oznacza miejsce przeznaczone do przechodzenia pieszych przez jezdnię.", "Przed przejściem dla pieszych przeprowadź rower; przejazd rowerowy oznaczono osobnym znakiem.", "§ 47",
            mistake = "D-6 to przejście dla pieszych, nie przejazd rowerowy."),
        sign("D-6a", "przejazd dla rowerzystów", RoadSignCategory.INFORMATION,
            "Oznacza miejsce przeznaczone do przejeżdżania rowerzystów w poprzek drogi.", "Przejeżdżaj po oznaczonym przejeździe, obserwując sytuację i sygnały.", "§ 47"),
        sign("D-6b", "przejście dla pieszych i przejazd dla rowerzystów", RoadSignCategory.INFORMATION,
            "Oznacza obok siebie przejście dla pieszych i przejazd rowerowy.", "Wybierz właściwą część: piesi przechodzą, rowerzyści przejeżdżają.", "§ 47"),
        sign("D-40", "strefa zamieszkania", RoadSignCategory.INFORMATION,
            "Oznacza wjazd do strefy zamieszkania.", "Jedź szczególnie ostrożnie i pamiętaj o szczególnych zasadach tej strefy.", "§ 58"),
        sign("D-41", "koniec strefy zamieszkania", RoadSignCategory.INFORMATION,
            "Oznacza wyjazd ze strefy zamieszkania.", "Od tego miejsca stosuj zasady obowiązujące poza strefą zamieszkania.", "§ 58"),
        sign("D-42", "obszar zabudowany", RoadSignCategory.INFORMATION,
            "Oznacza wjazd na obszar zabudowany.", "Zwracaj uwagę na większy ruch pieszych, skrzyżowania i ograniczenia prędkości.", "§ 58"),
        sign("D-43", "koniec obszaru zabudowanego", RoadSignCategory.INFORMATION,
            "Oznacza wyjazd z obszaru zabudowanego.", "Nie zakładaj, że droga stała się bezpieczniejsza — obserwuj oznakowanie i ruch.", "§ 58"),
        sign("G-3", "krzyż św. Andrzeja przed przejazdem jednotorowym", RoadSignCategory.RAILWAY_CROSSING,
            "Oznacza miejsce zatrzymania przed przejazdem kolejowym bez zapór lub półzapór z jednym torem.", "Zatrzymaj się, gdy wymaga tego sytuacja; upewnij się, że przejazd jest bezpieczny.", "§ 78"),
        sign("G-4", "krzyż św. Andrzeja przed przejazdem wielotorowym", RoadSignCategory.RAILWAY_CROSSING,
            "Oznacza miejsce zatrzymania przed przejazdem kolejowym bez zapór lub półzapór z więcej niż jednym torem.", "Sprawdź oba kierunki i wszystkie tory; nie wjeżdżaj, dopóki przejazd nie jest bezpieczny.", "§ 78"),
        sign("R-1", "szlak rowerowy lokalny", RoadSignCategory.BICYCLE_ROUTE,
            "Oznacza przebieg lokalnego szlaku rowerowego.", "Podążaj za oznaczeniem szlaku, ale nadal stosuj się do znaków i zasad ruchu.", "§ 83"),
        sign("R-1a", "początek lub koniec szlaku rowerowego lokalnego", RoadSignCategory.BICYCLE_ROUTE,
            "Informuje o początku albo końcu lokalnego szlaku rowerowego.", "Sprawdź, czy zaczynasz, czy kończysz trasę i obserwuj dalsze oznaczenia.", "§ 83"),
        sign("R-1b", "zmiana kierunku szlaku rowerowego lokalnego", RoadSignCategory.BICYCLE_ROUTE,
            "Wskazuje zmianę kierunku lokalnego szlaku rowerowego.", "Zmień kierunek zgodnie ze strzałką, upewniając się, że manewr jest bezpieczny.", "§ 83"),
        sign("R-3", "tablica szlaku rowerowego lokalnego", RoadSignCategory.BICYCLE_ROUTE,
            "Podaje odległości do głównych miejscowości na lokalnym szlaku rowerowym.", "Odczytaj kierunek i odległości; nie traktuj tablicy jako znaku pierwszeństwa.", "§ 83"),
        sign("R-4", "informacja o szlaku rowerowym", RoadSignCategory.BICYCLE_ROUTE,
            "Wskazuje rodzaj szlaku rowerowego; symbol lub numer identyfikuje trasę.", "Rozpoznaj oznaczenie trasy i zwracaj uwagę na tabliczki o utrudnieniach.", "§ 83"),
        sign("R-4a", "informacja o rzeczywistym przebiegu szlaku rowerowego", RoadSignCategory.BICYCLE_ROUTE,
            "Pokazuje przebieg szlaku na schemacie układu dróg.", "Porównaj schemat ze skrzyżowaniem i wybierz właściwą odnogę.", "§ 83"),
        sign("R-4b", "zmiana kierunku szlaku rowerowego", RoadSignCategory.BICYCLE_ROUTE,
            "Wskazuje zmianę kierunku oznaczonego szlaku rowerowego.", "Skręć zgodnie z przebiegiem szlaku, ale dopiero po upewnieniu się, że manewr jest bezpieczny.", "§ 83"),
        sign("R-4c", "drogowskaz tablicowy szlaku rowerowego", RoadSignCategory.BICYCLE_ROUTE,
            "Kieruje na szlak rowerowy wskazany na tablicy.", "Odczytaj cel i kierunek przed podjęciem manewru.", "§ 83"),
        sign("R-4d", "drogowskaz szlaku rowerowego w kształcie strzały podający odległość", RoadSignCategory.BICYCLE_ROUTE,
            "Pokazuje kierunek szlaku i odległość do celu.", "Podążaj za strzałką, nie tracąc uwagi na sytuację na drodze.", "§ 83"),
        sign("R-4e", "tablica przeddrogowskazowa szlaku rowerowego", RoadSignCategory.BICYCLE_ROUTE,
            "Zapowiada przebieg i kierunek szlaku rowerowego przed skrzyżowaniem.", "Zaplanuj kierunek wcześniej i wykonaj manewr zgodnie z zasadami ruchu.", "§ 83"),
        sign("T-1", "tabliczka wskazująca odległość", RoadSignCategory.SUPPLEMENTARY,
            "Podaje odległość od znaku do miejsca, którego dotyczy ostrzeżenie lub informacja.", "Odczytaj ją razem ze znakiem głównym — sama tabliczka nie określa całej zasady.", "§ 3 ust. 4"),
        sign("T-6a", "tabliczka wskazująca rzeczywisty przebieg drogi z pierwszeństwem", RoadSignCategory.SUPPLEMENTARY,
            "Pokazuje przebieg drogi z pierwszeństwem na skrzyżowaniu.", "Odczytaj grubszy przebieg drogi i ustal, jak skręca droga z pierwszeństwem.", "§ 2 ust. 5; § 43"),
        sign("T-7", "tabliczka wskazująca układ torów i drogi na przejeździe kolejowym", RoadSignCategory.SUPPLEMENTARY,
            "Pokazuje układ torów i drogi na przejeździe kolejowym.", "Przed przejazdem zachowaj szczególną ostrożność; tabliczka nie daje pierwszeństwa.", "§ 6"),
        sign("T-27", "tabliczka wskazująca przejście szczególnie uczęszczane przez dzieci", RoadSignCategory.SUPPLEMENTARY,
            "Informuje, że z przejścia często korzystają dzieci.", "Zwolnij i uważnie obserwuj otoczenie.", "§ 47"),
        sign("E-1c", "tablica przeddrogowskazowa na drodze ekspresowej", RoadSignCategory.DIRECTION,
            "Zapowiada wyjazd z drogi ekspresowej.", "Zaplanuj trasę odpowiednio wcześnie i nie wykonuj gwałtownych manewrów.", "§ 62 ust. 2a",
            priority = SignLearningPriority.SPECIALIST),
        sign("F-23", "środkowy pas wielofunkcyjny", RoadSignCategory.SUPPLEMENTARY,
            "Informuje o odcinku z pasem środkowym służącym pojazdom włączającym się do ruchu i zjeżdżającym z drogi; na tym odcinku obowiązuje zakaz wyprzedzania.", "Nie jedź pasem środkowym jak zwykłym pasem ruchu; obserwuj oznakowanie i ruch.", "§ 77a",
            priority = SignLearningPriority.EXTENDED),
        sign("G-1a", "słupek wskaźnikowy przed przejazdem kolejowym — trzy kreski", RoadSignCategory.RAILWAY_CROSSING,
            "Wskazuje zbliżanie się do przejazdu kolejowego; położenie i układ kresek informują o odległości od przejazdu.", "Zmniejsz prędkość, obserwuj sygnały i nie wjeżdżaj na tory, jeśli nie możesz bezpiecznie ich opuścić.", "§ 79"),
        sign("G-1b", "słupek wskaźnikowy przed przejazdem kolejowym — dwie kreski", RoadSignCategory.RAILWAY_CROSSING,
            "Jest kolejnym słupkiem wskaźnikowym przed przejazdem kolejowym.", "Przygotuj się do zatrzymania i sprawdź, czy przejazd jest bezpieczny.", "§ 79"),
        sign("G-1c", "słupek wskaźnikowy przed przejazdem kolejowym — jedna kreska", RoadSignCategory.RAILWAY_CROSSING,
            "Jest słupkiem wskaźnikowym umieszczanym najbliżej przejazdu kolejowego.", "Zachowaj szczególną ostrożność i stosuj się do sygnałów oraz zapór.", "§ 79"),
        sign("P-10", "przejście dla pieszych", RoadSignCategory.ROAD_MARKING,
            "Oznacza miejsce przeznaczone do przechodzenia pieszych przez jezdnię.", "Nie traktuj P-10 jak przejazdu rowerowego; rower przeprowadź przez przejście, chyba że odrębne oznakowanie stanowi inaczej.", "załącznik nr 2 — oznakowanie poziome"),
        sign("P-11", "przejazd dla rowerzystów", RoadSignCategory.ROAD_MARKING,
            "Oznacza miejsce przeznaczone do przejeżdżania rowerzystów w poprzek jezdni.", "Przed wjazdem obserwuj drogę i sygnalizację; przejeżdżaj po wyznaczonym przejeździe.", "załącznik nr 2 — oznakowanie poziome"),
        sign("P-13", "linia warunkowego zatrzymania złożona z trójkątów", RoadSignCategory.ROAD_MARKING,
            "Wyznacza miejsce zatrzymania w celu ustąpienia pierwszeństwa.", "Zwolnij i ustąp pierwszeństwa; zatrzymaj się, jeśli wymaga tego sytuacja.", "załącznik nr 2 — oznakowanie poziome"),
        sign("P-14", "linia warunkowego zatrzymania złożona z prostokątów", RoadSignCategory.ROAD_MARKING,
            "Wyznacza miejsce zatrzymania na wlotach dróg równorzędnych, przed przejściem dla pieszych, przejazdem kolejowym lub rowerowym, śluzą rowerową albo sygnalizatorem.", "Zatrzymaj rower przed linią, gdy sygnał lub znak nakazuje zatrzymanie.", "załącznik nr 2 — oznakowanie poziome"),
        sign("P-23", "symbol roweru", RoadSignCategory.ROAD_MARKING,
            "Oznacza część drogi przeznaczoną dla ruchu rowerów lub wskazuje tor ruchu rowerowego.", "Korzystaj z oznaczonej infrastruktury zgodnie z pozostałymi znakami i sygnałami.", "załącznik nr 2 — oznakowanie poziome"),
        sign("S-1", "sygnalizator z sygnałami do kierowania ruchem", RoadSignCategory.TRAFFIC_SIGNAL,
            "Nadaje podstawowe sygnały czerwony, żółty i zielony dla kierujących.", "Stosuj się do sygnału przeznaczonego dla twojego kierunku i pasa ruchu.", "załącznik nr 3 — sygnały świetlne"),
        sign("S-2", "sygnalizator z sygnałem warunkowego skrętu", RoadSignCategory.TRAFFIC_SIGNAL,
            "Dodatkowa zielona strzałka zezwala na warunkowy skręt po zatrzymaniu i ustąpieniu pierwszeństwa uczestnikom ruchu, których tor jazdy przecina się z twoim.", "Zatrzymaj się przed sygnalizatorem, sprawdź pieszych i innych uczestników, a następnie skręć tylko wtedy, gdy jest bezpiecznie.", "załącznik nr 3 — sygnały świetlne"),
        sign("S-6", "sygnalizator kierunkowy dla rowerzystów", RoadSignCategory.TRAFFIC_SIGNAL,
            "Przekazuje sygnały przeznaczone dla kierujących rowerami na części drogi dla rowerów.", "Kieruj się sygnałem przeznaczonym dla rowerzystów; nie zastępuj go sygnałem dla innego pasa.", "załącznik nr 3 — sygnały świetlne"),
        sign("F-24", "zły kierunek", RoadSignCategory.SUPPLEMENTARY,
            "Informuje, że wybrano nieprawidłowy kierunek jazdy.", "Nie kontynuuj jazdy pod prąd; zatrzymaj się w bezpiecznym miejscu i skoryguj trasę zgodnie z przepisami.", "§ 77b",
            priority = SignLearningPriority.EXTENDED)
    )

    private val signsById = signs.associateBy { it.id }

    private fun question(
        id: String,
        lessonId: String,
        prompt: String,
        options: List<Pair<String, String>>,
        correct: String,
        explanation: String,
        signIds: Set<String>
    ) = TrainingQuestion(
        id = id,
        lessonId = lessonId,
        type = QuestionType.SINGLE_CHOICE,
        promptPl = prompt,
        options = options.map { AnswerOption(it.first, it.second) },
        correctOptionIds = setOf(correct),
        explanationPl = explanation,
        relatedSignIds = signIds
    )

    val lessons: List<Lesson> = listOf(
        Lesson(
            id = "lesson.signs.warning-and-priority",
            area = LearningArea.ROAD_SIGNS,
            titlePl = "Ostrzeżenia i pierwszeństwo",
            summaryPl = "Rozpoznawaj skrzyżowania, przejścia i miejsca wymagające szczególnej ostrożności.",
            order = 1,
            sections = listOf(
                LessonSection("lesson.signs.warning.section-1", "Znaki ostrzegawcze", "Trójkątne znaki ostrzegawcze zapowiadają możliwe niebezpieczeństwo. Nie wskazują automatycznie, kto ma pierwszeństwo.", relatedSignIds = setOf("pl.sign.a_5", "pl.sign.a_7", "pl.sign.a_8", "pl.sign.a_17", "pl.sign.a_24")),
                LessonSection("lesson.signs.warning.section-2", "Przejścia i przejazdy", "Przejście dla pieszych i przejazd dla rowerzystów to różne miejsca. Rozpoznaj właściwy znak i zachowaj ostrożność.", relatedSignIds = setOf("pl.sign.a_16", "pl.sign.d_6", "pl.sign.d_6a", "pl.sign.d_6b")),
                LessonSection("lesson.signs.warning.section-3", "STOP i ustąp pierwszeństwa", "STOP wymaga zatrzymania. Przy A-7 trzeba ustąpić pierwszeństwa, a zatrzymanie zależy od sytuacji.", relatedSignIds = setOf("pl.sign.a_7", "pl.sign.b_20", "pl.sign.d_1", "pl.sign.d_2"))
            )
        ),
        Lesson(
            id = "lesson.signs.cycle-infrastructure",
            area = LearningArea.ROAD_SIGNS,
            titlePl = "Drogi i szlaki rowerowe",
            summaryPl = "Odróżniaj drogę dla rowerów, drogę dla pieszych, przejazd rowerowy i oznaczenia szlaków.",
            order = 2,
            sections = listOf(
                LessonSection("lesson.signs.cycle.section-1", "Droga dla rowerów", "Znak C-13 oznacza drogę przeznaczoną dla rowerów. C-13a oznacza jej koniec.", relatedSignIds = setOf("pl.sign.c_13", "pl.sign.c_13a")),
                LessonSection("lesson.signs.cycle.section-2", "Droga wspólna i rozdzielona", "Pozioma kreska oznacza wspólną przestrzeń, pionowa — osobne części dla pieszych i rowerów.", relatedSignIds = setOf("pl.sign.c_13_c_16_uklad_poziomy", "pl.sign.c_13_c_16_uklad_pionowy", "pl.sign.c_16")),
                LessonSection("lesson.signs.cycle.section-3", "Szlaki rowerowe", "Znaki R pomagają odnaleźć trasę. Nie zastępują znaków regulujących pierwszeństwo i sposób jazdy.", relatedSignIds = setOf("pl.sign.r_1", "pl.sign.r_1a", "pl.sign.r_1b", "pl.sign.r_3", "pl.sign.r_4"))
            )
        )

        ,
        Lesson(
            id = "lesson.signals.traffic-lights", area = LearningArea.ROAD_SIGNS,
            titlePl = "Sygnalizacja świetlna", summaryPl = "Poznaj sygnały świetlne i zasady bezpiecznego oczekiwania.", order = 3,
            sections = listOf(
                LessonSection("lesson.signals.section-1", "Kolory sygnałów", "Czerwone światło oznacza zakaz wjazdu za sygnalizator. Zielone zezwala na jazdę, ale nie zwalnia z obserwacji sytuacji.", relatedSignIds = setOf("pl.sign.a_29")),
                LessonSection("lesson.signals.section-2", "Sygnały dla rowerzystów", "Zwracaj uwagę na sygnalizatory przeznaczone dla rowerzystów. Sygnał dla innego pasa lub kierunku może cię nie dotyczyć.", relatedSignIds = setOf("pl.sign.a_29", "pl.sign.d_6a", "pl.sign.s_1", "pl.sign.s_2", "pl.sign.s_6")),
                LessonSection("lesson.signals.section-3", "Bezpieczne ruszanie", "Przed ruszeniem sprawdź, czy skrzyżowanie jest wolne i czy inni uczestnicy nie kończą manewru.")
            )
        ),
        Lesson(
            id = "lesson.priority.rules", area = LearningArea.ROAD_SIGNS,
            titlePl = "Pierwszeństwo przejazdu", summaryPl = "Odczytuj znaki pierwszeństwa i rozpoznawaj skrzyżowania równorzędne.", order = 4,
            sections = listOf(
                LessonSection("lesson.priority.section-1", "Droga z pierwszeństwem", "D-1 wskazuje drogę z pierwszeństwem, a D-2 informuje o jej końcu. Sprawdzaj również tabliczki pokazujące przebieg drogi.", relatedSignIds = setOf("pl.sign.d_1", "pl.sign.d_2", "pl.sign.t_6a")),
                LessonSection("lesson.priority.section-2", "Ustąp i STOP", "A-7 nakazuje ustąpić pierwszeństwa. B-20 wymaga całkowitego zatrzymania przed dalszą jazdą.", relatedSignIds = setOf("pl.sign.a_7", "pl.sign.b_20")),
                LessonSection("lesson.priority.section-3", "Zasada prawej strony", "Na skrzyżowaniu równorzędnym stosuje się zasadę prawej strony. Obserwuj również pojazdy skręcające i nie wjeżdżaj bez upewnienia się, że możesz przejechać bezpiecznie.")
            )
        ),
        Lesson(
            id = "lesson.turns.and-signals", area = LearningArea.ROAD_SIGNS,
            titlePl = "Skręcanie i sygnalizowanie", summaryPl = "Przygotuj się do manewru i odpowiednio wcześnie sygnalizuj zamiar.", order = 5,
            sections = listOf(
                LessonSection("lesson.turns.section-1", "Obserwacja przed manewrem", "Sprawdź sytuację za sobą i obok siebie. Upewnij się, że możesz zmienić kierunek bez zagrożenia."),
                LessonSection("lesson.turns.section-2", "Sygnalizowanie zamiaru", "Zamiar skrętu lub zmiany pasa sygnalizuj wyraźnie i odpowiednio wcześnie. Sygnał nie daje pierwszeństwa."),
                LessonSection("lesson.turns.section-3", "Skręt w lewo", "Oceń ruch z przeciwka, położenie innych uczestników i oznakowanie. Nie przecinaj toru jazdy pojazdu, któremu musisz ustąpić.")
            )
        ),
        Lesson(
            id = "lesson.crossings.and-pedestrians", area = LearningArea.ROAD_SIGNS,
            titlePl = "Przejścia dla pieszych i przejazdy rowerowe", summaryPl = "Rozróżniaj przejście, przejazd rowerowy i przestrzeń wspólną.", order = 6,
            sections = listOf(
                LessonSection("lesson.crossings.section-1", "Przejście dla pieszych", "Przejście jest przeznaczone dla pieszych. Nie traktuj go jak przejazdu rowerowego.", relatedSignIds = setOf("pl.sign.a_16", "pl.sign.d_6")),
                LessonSection("lesson.crossings.section-2", "Przejazd rowerowy", "Przejazd rowerowy jest oznaczony odrębnymi znakami. Przed wjazdem obserwuj drogę i sygnalizację.", relatedSignIds = setOf("pl.sign.d_6a", "pl.sign.d_6b")),
                LessonSection("lesson.crossings.section-3", "Skręt pojazdu a rowerzysta", "Kierujący pojazdem skręcający w drogę poprzeczną ma obowiązek ustąpić rowerzyście jadącemu na wprost po części drogi, którą zamierza opuścić.")
            )
        ),
        Lesson(
            id = "lesson.railway-safety", area = LearningArea.ROAD_SIGNS,
            titlePl = "Przejazdy kolejowe i tramwaje", summaryPl = "Rozpoznawaj zagrożenia na torach i zasady bezpiecznego przejazdu.", order = 7,
            sections = listOf(
                LessonSection("lesson.railway.section-1", "Ostrzeżenie o przejeździe", "A-9 i A-10 ostrzegają o przejeździe kolejowym. Zwolnij i upewnij się, że przejazd jest wolny.", relatedSignIds = setOf("pl.sign.a_9", "pl.sign.a_10", "pl.sign.g_1a", "pl.sign.g_1b", "pl.sign.g_1c")),
                LessonSection("lesson.railway.section-2", "Krzyż św. Andrzeja", "G-3 i G-4 wskazują przejazd jedno- lub wielotorowy. Sprawdź wszystkie tory.", relatedSignIds = setOf("pl.sign.g_3", "pl.sign.g_4")),
                LessonSection("lesson.railway.section-3", "Torowisko tramwajowe", "Przy torowisku zachowaj szczególną ostrożność. Tory mogą być śliskie, a tramwaj ma ograniczoną możliwość nagłego zatrzymania.", relatedSignIds = setOf("pl.sign.a_21"))
            )
        ),
        Lesson(
            id = "lesson.prohibitions.and-restrictions", area = LearningArea.ROAD_SIGNS,
            titlePl = "Zakazy i ograniczenia", summaryPl = "Rozpoznawaj zakazy wjazdu, kierunku jazdy i ograniczenia dla rowerów.", order = 8,
            sections = listOf(
                LessonSection("lesson.prohibitions.section-1", "Zakaz wjazdu i ruchu", "B-1 i B-2 oznaczają zakazy, których nie wolno ignorować ani omijać przez chodnik.", relatedSignIds = setOf("pl.sign.b_1", "pl.sign.b_2")),
                LessonSection("lesson.prohibitions.section-2", "Zakazy dotyczące rowerów", "B-9 zakazuje wjazdu rowerów. Wybierz trasę zgodną z oznakowaniem.", relatedSignIds = setOf("pl.sign.b_9")),
                LessonSection("lesson.prohibitions.section-3", "Zakazy skrętu", "B-21 i B-22 zakazują określonych kierunków jazdy. Zaplanuj manewr wcześniej.", relatedSignIds = setOf("pl.sign.b_21", "pl.sign.b_22"))
            )
        ),
        Lesson(
            id = "lesson.safe-riding-and-visibility", area = LearningArea.ROAD_SIGNS,
            titlePl = "Widoczność i bezpieczna jazda", summaryPl = "Zadbaj o widoczność, przewidywanie zagrożeń i sprawność roweru.", order = 9,
            sections = listOf(
                LessonSection("lesson.safe-riding.section-1", "Bądź widoczny", "Używaj sprawnego oświetlenia po zmroku i w warunkach ograniczonej widoczności. Elementy odblaskowe pomagają innym wcześniej zauważyć rowerzystę."),
                LessonSection("lesson.safe-riding.section-2", "Przewiduj zagrożenia", "Obserwuj otoczenie, zachowuj odstęp od zaparkowanych samochodów i bądź przygotowany na nagłe otwarcie drzwi."),
                LessonSection("lesson.safe-riding.section-3", "Kontrola roweru", "Przed jazdą sprawdź hamulce, ogumienie, kierownicę, łańcuch i oświetlenie.")
            )
        ),
        Lesson(
            id = "lesson.road-markings-and-cycle-routes", area = LearningArea.ROAD_SIGNS,
            titlePl = "Oznakowanie poziome i trasy rowerowe", summaryPl = "Czytaj linie, strzałki, pasy rowerowe i oznaczenia szlaków.", order = 10,
            sections = listOf(
                LessonSection("lesson.markings.section-1", "Przejścia i przejazdy", "P-10 oznacza przejście dla pieszych, a P-11 przejazd dla rowerzystów. To dwa różne miejsca i nie wolno ich mylić.", relatedSignIds = setOf("pl.sign.p_10", "pl.sign.p_11")),
                LessonSection("lesson.markings.section-2", "Linie zatrzymania i symbol roweru", "P-13 wskazuje miejsce zatrzymania w celu ustąpienia pierwszeństwa wynikającego z A-7. P-14 wyznacza miejsce zatrzymania w określonych sytuacjach, a P-23 oznacza infrastrukturę lub tor ruchu rowerowego.", relatedSignIds = setOf("pl.sign.p_13", "pl.sign.p_14", "pl.sign.p_23", "pl.sign.c_13", "pl.sign.c_13a")),
                LessonSection("lesson.markings.section-3", "Szlaki rowerowe", "Znaki R pomagają odnaleźć przebieg szlaku, ale nie zastępują znaków pierwszeństwa ani sygnalizacji.", relatedSignIds = setOf("pl.sign.r_1", "pl.sign.r_4", "pl.sign.r_4a", "pl.sign.r_4b"))
            )
        ),
        Lesson(
            id = "lesson.bicycle-construction-and-check",
            area = LearningArea.ROAD_SAFETY,
            titlePl = "Budowa i kontrola roweru",
            summaryPl = "Poznaj podzespoły roweru i naucz się sprawdzać je przed jazdą.",
            order = 11,
            sections = listOf(
                LessonSection("lesson.bicycle-check.section-1", "Najważniejsze części", "Rozpoznaj ramę, kierownicę, siodełko, koła, opony, pedały, łańcuch, napęd i hamulce. Wiesz wtedy, które elementy sprawdzić przed wyjazdem."),
                LessonSection("lesson.bicycle-check.section-2", "Kontrola przed jazdą", "Sprawdź działanie przedniego i tylnego hamulca, ciśnienie i stan opon, mocowanie kół, kierownicy i siodełka oraz pracę łańcucha. Nie jedź rowerem z usterką zagrażającą bezpieczeństwu."),
                LessonSection("lesson.bicycle-check.section-3", "Technika jazdy", "Ćwicz bezpieczne wsiadanie, ruszanie, jazdę po prostej i łuku, hamowanie oraz zatrzymywanie. Ćwiczenia z jazdą jedną ręką wykonuj wyłącznie w bezpiecznym miejscu.")
            )
        ),
        Lesson(
            id = "lesson.bicycle-equipment",
            area = LearningArea.ROAD_SAFETY,
            titlePl = "Obowiązkowe wyposażenie roweru",
            summaryPl = "Odróżniaj wymagane elementy wyposażenia od zalecanych środków ochrony.",
            order = 12,
            sections = listOf(
                LessonSection("lesson.bicycle-equipment.section-1", "Oświetlenie i odblaski", "Poznaj wymagania dotyczące przedniego światła, tylnego światła i elementów odblaskowych. Sprawdź, czy oświetlenie jest sprawne i widoczne."),
                LessonSection("lesson.bicycle-equipment.section-2", "Hamulce i sygnał dźwiękowy", "Rower musi mieć sprawny hamulec oraz wymagany sygnał ostrzegawczy o nieprzeraźliwym dźwięku. Nie zastępuj dzwonka krzykiem ani samym światłem."),
                LessonSection("lesson.bicycle-equipment.section-3", "Obowiązek a zalecenie", "W aplikacji rozróżniamy wyposażenie wymagane przepisami od dodatkowych zaleceń bezpieczeństwa, takich jak kask, rękawice, kamizelka odblaskowa i ochraniacze. Nie przedstawiaj zalecenia jako obowiązku prawnego.")
            )
        ),
        Lesson(
            id = "lesson.electric-mobility",
            area = LearningArea.ROAD_SAFETY,
            titlePl = "Rower elektryczny, hulajnoga i UTO",
            summaryPl = "Rozróżniaj rower ze wspomaganiem elektrycznym, hulajnogę elektryczną, UTO i UWR.",
            order = 13,
            sections = listOf(
                LessonSection("lesson.electric-mobility.section-1", "Rower ze wspomaganiem elektrycznym", "Rower elektryczny może być traktowany jak rower tylko wtedy, gdy spełnia ustawową definicję roweru, w tym warunki dotyczące mocy, napięcia i sposobu działania wspomagania. Sama obecność silnika nie wystarcza."),
                LessonSection("lesson.electric-mobility.section-2", "Hulajnoga elektryczna i UTO", "Hulajnoga elektryczna oraz urządzenie transportu osobistego to odrębne kategorie. Dla każdej kategorii sprawdzaj osobno wiek, uprawnienia, dozwolone miejsca ruchu, prędkość i obowiązki wobec pieszych."),
                LessonSection("lesson.electric-mobility.section-3", "UWR i aktualność przepisów", "Urządzenia wspomagające ruch, takie jak rolki czy deskorolka, nie są tym samym co UTO. Materiały szkolne z 2021 r. traktuj jako pomoc dydaktyczną, a limity prawne zawsze weryfikuj w aktualnej ustawie.")
            )
        ),
        Lesson(
            id = "lesson.first-aid",
            area = LearningArea.ROAD_SAFETY,
            titlePl = "Pierwsza pomoc po wypadku",
            summaryPl = "Naucz się zabezpieczać miejsce zdarzenia, wzywać pomoc i reagować na typowe urazy.",
            order = 14,
            sections = listOf(
                LessonSection("lesson.first-aid.section-1", "Bezpieczeństwo i wezwanie pomocy", "Zadbaj najpierw o bezpieczeństwo własne i innych. Wezwij pomoc pod numerem 112; podaj dokładne miejsce, rodzaj zdarzenia, liczbę poszkodowanych i ich stan. Nie kończ połączenia, dopóki dyspozytor nie zakończy rozmowy."),
                LessonSection("lesson.first-aid.section-2", "Osoba przytomna i nieprzytomna", "Sprawdź reakcję i oddech. Jeśli osoba nie reaguje i nie oddycha prawidłowo, rozpocznij resuscytację i użyj AED, jeśli jest dostępne, kierując się instrukcjami dyspozytora. Jeśli oddycha, monitoruj stan i nie przemieszczaj bez potrzeby."),
                LessonSection("lesson.first-aid.section-3", "Krwawienia, oparzenia i urazy", "Uciśnij miejsce krwawienia czystym opatrunkiem. Oparzenie chłodź chłodną bieżącą wodą. Przy podejrzeniu złamania lub urazu kręgosłupa ogranicz ruch i wezwij pomoc. Nie nastawiaj kończyn i nie podawaj leków poszkodowanemu.")
            )
        ),
        Lesson(
            id = "lesson.permissions-and-road-users",
            area = LearningArea.ROAD_SAFETY,
            titlePl = "Uprawnienia i uczestnicy ruchu",
            summaryPl = "Poznaj warunki uzyskania karty i obowiązki różnych uczestników ruchu.",
            order = 15,
            sections = listOf(
                LessonSection("lesson.permissions.section-1", "Wiek i uprawnienia", "Rowerem po drodze publicznej można kierować od 10 lat. Hulajnogą elektryczną i UTO — od 13 lat; wyjątek dotyczy dziecka poniżej 10 lat w strefie zamieszkania pod opieką osoby dorosłej. Osoby poniżej 18 lat potrzebują karty rowerowej albo odpowiedniego prawa jazdy. Podstawa: art. 7 i 8 ustawy o kierujących pojazdami."),
                LessonSection("lesson.permissions.section-2", "Kask ochronny", "Od 3 czerwca 2026 r. osoba poniżej 16 lat kierująca rowerem, hulajnogą elektryczną lub UTO ma obowiązek używać kasku ochronnego spełniającego wymagania techniczne. Dla starszych osób kask pozostaje zalecanym środkiem ochrony."),
                LessonSection("lesson.permissions.section-3", "Egzamin i praktyka", "Przygotowanie obejmuje wiedzę o ruchu drogowym, pierwszą pomoc, wiedzę techniczną i praktyczną jazdę. Trening aplikacji wspiera naukę, ale nie zastępuje egzaminu praktycznego. Wiek i obowiązek kasku zweryfikowano według tekstów ustaw opublikowanych w Dzienniku Ustaw.")
            )
        )
    )
    private val authoredQuestions: List<TrainingQuestion> = listOf(
        question("q.sign.a7", "lesson.signs.warning-and-priority", "Co oznacza znak A-7?", listOf("a" to "Muszę ustąpić pierwszeństwa", "b" to "Muszę zawsze zatrzymać rower", "c" to "Droga jest jednokierunkowa"), "a", "A-7 nakazuje ustąpić pierwszeństwa. Zatrzymujesz się, jeśli wymaga tego sytuacja.", setOf("pl.sign.a_7")),
        question("q.sign.stop", "lesson.signs.warning-and-priority", "Co musisz zrobić przed znakiem B-20 STOP?", listOf("a" to "Tylko zwolnić", "b" to "Zatrzymać się i ustąpić pierwszeństwa", "c" to "Zadzwonić dzwonkiem"), "b", "STOP wymaga całkowitego zatrzymania i ustąpienia pierwszeństwa.", setOf("pl.sign.b_20")),
        question("q.sign.crossing", "lesson.signs.warning-and-priority", "Który znak oznacza przejazd dla rowerzystów?", listOf("a" to "D-6", "b" to "D-6a", "c" to "A-16"), "b", "D-6a oznacza miejsce przeznaczone do przejeżdżania rowerzystów w poprzek drogi.", setOf("pl.sign.d_6", "pl.sign.d_6a", "pl.sign.a_16")),
        question("q.sign.pedestrian", "lesson.signs.warning-and-priority", "Co oznacza znak D-6?", listOf("a" to "Przejście dla pieszych", "b" to "Przejazd rowerowy", "c" to "Droga dla rowerów"), "a", "D-6 oznacza przejście dla pieszych. Nie jest to przejazd rowerowy.", setOf("pl.sign.d_6")),
        question("q.sign.c13", "lesson.signs.cycle-infrastructure", "Co oznacza znak C-13?", listOf("a" to "Droga dla pieszych", "b" to "Droga dla rowerów", "c" to "Koniec drogi"), "b", "C-13 oznacza drogę dla rowerów; jeśli jest wyznaczona dla twojego kierunku, trzeba z niej korzystać.", setOf("pl.sign.c_13")),
        question("q.sign.cycle-mixed", "lesson.signs.cycle-infrastructure", "Co oznaczają symbole C-13 i C-16 oddzielone poziomą kreską?", listOf("a" to "Wspólną drogę pieszych i rowerów", "b" to "Dwa osobne pasy", "c" to "Zakaz ruchu rowerów"), "a", "Pozioma kreska oznacza wspólną przestrzeń dla pieszych i rowerów.", setOf("pl.sign.c_13_c_16_uklad_poziomy")),
        question("q.sign.b9", "lesson.signs.cycle-infrastructure", "Czy można wjechać rowerem za znak B-9?", listOf("a" to "Tak, zawsze", "b" to "Nie, znak zakazuje ruchu rowerów", "c" to "Tylko chodnikiem"), "b", "B-9 oznacza zakaz ruchu rowerów na jezdni i poboczu.", setOf("pl.sign.b_9")),
        question("q.sign.railway", "lesson.signs.warning-and-priority", "Co oznacza G-4?", listOf("a" to "Przejazd kolejowy wielotorowy", "b" to "Przejazd kolejowy z zaporami", "c" to "Przejście dla pieszych"), "a", "G-4 to krzyż św. Andrzeja przed przejazdem wielotorowym bez zapór lub półzapór.", setOf("pl.sign.g_4")),
        question("q.sign.r1", "lesson.signs.cycle-infrastructure", "Czy znak R-1 zastępuje znaki pierwszeństwa?", listOf("a" to "Tak", "b" to "Nie, wskazuje przebieg lokalnego szlaku", "c" to "Tylko na skrzyżowaniach"), "b", "R-1 oznacza przebieg lokalnego szlaku rowerowego, ale nie znosi innych zasad ruchu.", setOf("pl.sign.r_1")),
        question("q.sign.tram", "lesson.signs.warning-and-priority", "Co powinieneś zrobić, widząc A-21?", listOf("a" to "Przyspieszyć przed torami", "b" to "Zwolnić i sprawdzić, czy przejazd jest bezpieczny", "c" to "Zawsze skręcić w prawo"), "b", "A-21 ostrzega o torach tramwajowych lub przejeździe przez torowisko.", setOf("pl.sign.a_21")),
        question("q.sign.b21", "lesson.signs.warning-and-priority", "Co zabrania znak B-21?", listOf("a" to "Skrętu w lewo i zawracania", "b" to "Wyłącznie zawracania", "c" to "Skrętu w prawo"), "a", "B-21 zakazuje skręcania w lewo i zawracania.", setOf("pl.sign.b_21")),
        question("q.bicycle.check", "lesson.bicycle-construction-and-check", "Co należy sprawdzić przed rozpoczęciem jazdy?", listOf("a" to "Tylko kolor ramy", "b" to "Hamulce, opony, koła i kierownicę", "c" to "Wyłącznie dzwonek"), "b", "Przed jazdą sprawdź sprawność hamulców, opon, mocowania kół i kierownicy."),
        question("q.bicycle.equipment", "lesson.bicycle-equipment", "Które stwierdzenie jest prawidłowe?", listOf("a" to "Kask jest tym samym co obowiązkowe oświetlenie", "b" to "Trzeba odróżnić wymagane wyposażenie roweru od zalecanej ochrony osobistej", "c" to "Sprawne hamulce są opcjonalne"), "b", "Wymagane wyposażenie techniczne i zalecane środki ochrony osobistej to dwie różne kategorie."),
        question("q.electric.mobility", "lesson.electric-mobility", "Czy hulajnoga elektryczna i rower ze wspomaganiem elektrycznym to ta sama kategoria?", listOf("a" to "Tak, zawsze", "b" to "Nie, to odrębne kategorie prawne", "c" to "Tak, jeśli mają dwa koła"), "b", "Rower ze wspomaganiem, hulajnoga elektryczna i UTO mają odrębne definicje i zasady."),
        question("q.first.aid", "lesson.first-aid", "Jaki numer alarmowy należy wybrać w sytuacji zagrożenia życia w Polsce?", listOf("a" to "112", "b" to "118", "c" to "9977"), "a", "Numer 112 służy do zgłaszania sytuacji alarmowych w całej Unii Europejskiej."),
        question("q.permissions", "lesson.permissions-and-road-users", "Od jakiego wieku można kierować hulajnogą elektryczną lub UTO na drodze?", listOf("a" to "Od 10 lat", "b" to "Od 13 lat, z ustawowym wyjątkiem dla dziecka do 10 lat w strefie zamieszkania pod opieką dorosłego", "c" to "Od 16 lat"), "b", "Art. 8 ust. 1 pkt 10a określa wiek 13 lat; art. 33d przewiduje wyjątek dla dziecka do 10 lat w strefie zamieszkania pod opieką osoby dorosłej."),
        question("q.permissions", "lesson.permissions-and-road-users", "Kto ma obowiązek używania kasku podczas jazdy rowerem, hulajnogą elektryczną lub UTO?", listOf("a" to "Każda osoba bez wyjątku", "b" to "Osoba, która nie ukończyła 16 lat", "c" to "Wyłącznie dzieci do 10 lat"), "b", "Od 3 czerwca 2026 r. obowiązek dotyczy osób poniżej 16 lat.")
    )

    private fun signCoverageQuestions(): List<TrainingQuestion> {
        val alreadyCovered = authoredQuestions.flatMap { it.relatedSignIds }.toSet()
        return signs.filterNot { it.id in alreadyCovered }.mapIndexed { index, sign ->
            val sameCategory = signs.filter {
                it.id != sign.id && it.category == sign.category && it.namePl != sign.namePl
            }
            val distractorPool = (sameCategory + signs.filter {
                it.id != sign.id && it.category != sign.category && it.namePl != sign.namePl
            }).distinctBy { it.namePl }
            val distractors = distractorPool.take(2)
            require(distractors.size == 2) { "Not enough distinct distractors for ${sign.code}" }

            val rawOptions = listOf("correct" to sign.namePl) +
                distractors.mapIndexed { optionIndex, distractor ->
                    "wrong_${optionIndex + 1}" to distractor.namePl
                }
            val rotation = index % rawOptions.size
            val options = rawOptions.drop(rotation) + rawOptions.take(rotation)
            val lessonId = when (sign.category) {
                RoadSignCategory.ROAD_MARKING -> "lesson.road-markings-and-cycle-routes"
                RoadSignCategory.TRAFFIC_SIGNAL -> "lesson.signals.traffic-lights"
                RoadSignCategory.BICYCLE_ROUTE,
                RoadSignCategory.ORDER,
                RoadSignCategory.SUPPLEMENTARY -> "lesson.signs.cycle-infrastructure"
                else -> "lesson.signs.warning-and-priority"
            }

            TrainingQuestion(
                id = "q.sign.coverage.${sign.id.substringAfterLast('.')}",
                lessonId = lessonId,
                type = QuestionType.SINGLE_CHOICE,
                promptPl = "Co oznacza znak ${sign.code}?",
                options = options.map { AnswerOption(it.first, it.second) },
                correctOptionIds = setOf("correct"),
                explanationPl = "${sign.code} — ${sign.namePl}. ${sign.explanationPl} Działanie rowerzysty: ${sign.cyclistActionPl}",
                relatedSignIds = setOf(sign.id)
            )
        }
    }

    /** At least one recognition question is generated for every catalog sign. */
    val questions: List<TrainingQuestion> = authoredQuestions + signCoverageQuestions()

    val catalog: EducationCatalog = EducationCatalog(
        sources = sources,
        signs = signs,
        lessons = lessons,
        questions = questions
    )

    fun signById(id: String): RoadSign? = signsById[id]
}
