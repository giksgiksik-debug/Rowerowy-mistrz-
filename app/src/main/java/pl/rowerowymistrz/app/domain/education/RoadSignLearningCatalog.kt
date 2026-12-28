package pl.rowerowymistrz.app.domain.education

/**
 * Source-linked curriculum for the Polish bicycle-safety and karta rowerowa training course.
 * Sign illustrations are loaded from the verified SVG assets mapped by sign code.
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
    private val trafficLawSource = ContentSource(
        id = "pl-traffic-law-pord",
        title = "Ustawa z dnia 20 czerwca 1997 r. — Prawo o ruchu drogowym (tekst jednolity z późn. zm.)",
        publisher = "Dziennik Ustaw / ELI",
        url = "https://eli.gov.pl/api/acts/DU/1997/98/602/text.html",
        checkedAt = CHECKED_AT
    )
    private val vehicleTechSource = ContentSource(
        id = "pl-vehicle-tech-regulation",
        title = "Rozporządzenie w sprawie warunków technicznych pojazdów oraz zakresu ich niezbędnego wyposażenia (§ 53 — rower)",
        publisher = "Dziennik Ustaw / ELI",
        url = "https://eli.gov.pl/api/acts/DU/2003/32/262/text.html",
        checkedAt = CHECKED_AT
    )
    private val driversActSource = ContentSource(
        id = "pl-drivers-act",
        title = "Ustawa z dnia 5 stycznia 2011 r. o kierujących pojazdami (karta rowerowa)",
        publisher = "Dziennik Ustaw / ELI",
        url = "https://eli.gov.pl/api/acts/DU/2011/30/151/text.html",
        checkedAt = CHECKED_AT
    )
    private val helmetAmendmentSource = ContentSource(
        id = "pl-traffic-law-helmet-2025-1676",
        title = "Ustawa z dnia 17 października 2025 r. o zmianie ustawy — Prawo o ruchu drogowym oraz niektórych innych ustaw (obowiązkowy kask do 16 lat)",
        publisher = "Dziennik Ustaw / ELI",
        url = "https://eli.gov.pl/eli/DU/2025/1676/ogl",
        checkedAt = "2026-12-06"
    )

    val sources = listOf(
        legalSource,
        amendmentSource,
        technicalSource,
        trafficLawSource,
        vehicleTechSource,
        driversActSource,
        helmetAmendmentSource
    )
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
        // A — Znaki ostrzegawcze
        sign("A-1", "niebezpieczny zakręt w prawo", RoadSignCategory.WARNING,
            "Przed tobą ostry lub słabo widoczny zakręt w prawo.", "Zwolnij przed zakrętem, trzymaj się prawej krawędzi i nie ścinaj łuku.", "§ 4"),
        sign("A-2", "niebezpieczny zakręt w lewo", RoadSignCategory.WARNING,
            "Przed tobą ostry lub słabo widoczny zakręt w lewo.", "Zwolnij przed zakrętem i upewnij się, że nie jedziesz środkiem jezdni.", "§ 4"),
        sign("A-3", "niebezpieczne zakręty, pierwszy w prawo", RoadSignCategory.WARNING,
            "Przed tobą co najmniej dwa niebezpieczne zakręty — pierwszy w prawo.", "Zmniejsz prędkość wcześniej i przygotuj się na serię zakrętów.", "§ 4"),
        sign("A-4", "niebezpieczne zakręty, pierwszy w lewo", RoadSignCategory.WARNING,
            "Przed tobą co najmniej dwa niebezpieczne zakręty — pierwszy w lewo.", "Zmniejsz prędkość i kontroluj tor jazdy na obu łukach.", "§ 4"),
        sign("A-5", "skrzyżowanie dróg", RoadSignCategory.WARNING,
            "Przed tobą skrzyżowanie równorzędne — o pierwszeństwie decyduje zasada prawej ręki, jeśli inne znaki nie stanowią inaczej.", "Zwolnij, obserwuj kierunek z prawej strony i ustal pierwszeństwo przed wjazdem.", "§ 5",
            mistake = "Na skrzyżowaniu z A-5 pierwszeństwo ma pojazd nadjeżdżający z prawej strony."),
        sign("A-6a", "skrzyżowanie z drogą podporządkowaną występującą po obu stronach", RoadSignCategory.WARNING,
            "Ostrzega o skrzyżowaniu z drogą podporządkowaną po lewej i prawej stronie.", "Zachowaj czujność — kierujący z dróg podporządkowanych mają obowiązek ustąpić ci pierwszeństwa, ale zawsze sprawdzaj, czy cię widzą.", "§ 5"),
        sign("A-6b", "skrzyżowanie z drogą podporządkowaną występującą po prawej stronie", RoadSignCategory.WARNING,
            "Ostrzega o skrzyżowaniu z drogą podporządkowaną z prawej strony.", "Obserwuj wlot z prawej strony i upewnij się, że kierowca ustępuje ci pierwszeństwa.", "§ 5"),
        sign("A-6c", "skrzyżowanie z drogą podporządkowaną występującą po lewej stronie", RoadSignCategory.WARNING,
            "Ostrzega o skrzyżowaniu z drogą podporządkowaną z lewej strony.", "Obserwuj wlot z lewej strony, szczególnie jeśli zamierzasz skręcać w lewo.", "§ 5"),
        sign("A-7", "ustąp pierwszeństwa", RoadSignCategory.WARNING,
            "Na najbliższym skrzyżowaniu musisz ustąpić pierwszeństwa pojazdom na drodze z pierwszeństwem.", "Zwolnij i w razie potrzeby zatrzymaj się. Wjedź dopiero, gdy możesz zrobić to bezpiecznie.", "§ 5",
            mistake = "Trójkąt A-7 nie oznacza automatycznie STOP — zatrzymujesz się, gdy wymaga tego sytuacja."),
        sign("A-8", "skrzyżowanie o ruchu okrężnym", RoadSignCategory.WARNING,
            "Zbliżasz się do skrzyżowania, na którym ruch odbywa się wokół wyspy lub placu.", "Zwolnij i odczytaj znaki określające pierwszeństwo; obserwuj pojazdy już jadące po rondzie.", "§ 5"),
        sign("A-9", "przejazd kolejowy z zaporami", RoadSignCategory.WARNING,
            "Przed tobą przejazd kolejowy z zaporami lub półzaporami.", "Zwolnij. Nie wjeżdżaj, gdy zapory są opuszczane, opuszczone lub podnoszone.", "§ 6"),
        sign("A-10", "przejazd kolejowy bez zapór", RoadSignCategory.WARNING,
            "Przed tobą przejazd kolejowy bez zapór i półzapór.", "Zwolnij, zatrzymaj się w razie potrzeby i upewnij się, że nie nadjeżdża pociąg.", "§ 6"),
        sign("A-11", "nierówna droga", RoadSignCategory.WARNING,
            "Nawierzchnia przed tobą ma wyboje, koleiny lub uskoki.", "Zwolnij, mocno chwyć kierownicę obiema rękami i omijaj głębokie dziury bez gwałtownych skrętów.", "§ 7"),
        sign("A-11a", "próg zwalniający", RoadSignCategory.WARNING,
            "Na drodze znajduje się próg zwalniający wymuszający wolną jazdę.", "Zwolnij i przejedź przez próg prostopadle, utrzymując równowagę na rowerze.", "§ 7"),
        sign("A-14", "roboty na drodze", RoadSignCategory.WARNING,
            "Przed tobą prowadzone są prace drogowe; możliwy jest zwężony przejazd, piasek lub zmieniona organizacja ruchu.", "Zwolnij, obserwuj tymczasowe znaki i uważaj na luźny żwir oraz pracowników.", "§ 7"),
        sign("A-15", "śliska jezdnia", RoadSignCategory.WARNING,
            "Jezdnia może być śliska, zwłaszcza podczas deszczu, jesienią na liściach lub przy przymrozku.", "Zwolnij, nie hamuj gwałtownie przednim hamulcem i łagodnie wchodź w zakręty.", "§ 7"),
        sign("A-16", "przejście dla pieszych", RoadSignCategory.WARNING,
            "Zbliżasz się do przejścia dla pieszych.", "Zwolnij i obserwuj pieszych; nie jedź przez przejście jak przez przejazd rowerowy.", "§ 8"),
        sign("A-17", "dzieci", RoadSignCategory.WARNING,
            "W pobliżu mogą znajdować się dzieci, np. w okolicy szkoły lub placu zabaw.", "Zwolnij i bądź gotowy do nagłego zatrzymania.", "§ 8"),
        sign("A-21", "tramwaj", RoadSignCategory.WARNING,
            "Przed tobą tory tramwajowe lub przejazd przez torowisko.", "Zwolnij, sprawdź oba kierunki i nie wjeżdżaj na torowisko, jeśli nie możesz go opuścić.", "§ 9–10",
            mistake = "Koło roweru może zaklinować się w szynie tramwajowej — przecinaj tory pod możliwie dużym kątem."),
        sign("A-22", "niebezpieczny zjazd", RoadSignCategory.WARNING,
            "Przed tobą stromy zjazd, na którym rower szybko nabiera prędkości.", "Kontroluj prędkość obydwoma hamulcami zawczasu, zanim zjazd stanie się stromy.", "§ 9"),
        sign("A-23", "stromy podjazd", RoadSignCategory.WARNING,
            "Przed tobą strome wzniesienie.", "Wybierz lżejszy bieg przed podjazdem, aby nie utracić równowagi na środku drogi.", "§ 9"),
        sign("A-24", "rowerzyści", RoadSignCategory.WARNING,
            "W tym miejscu rowerzyści wjeżdżają na jezdnię lub ją przecinają.", "Zachowaj ostrożność i obserwuj innych rowerzystów oraz pojazdy.", "§ 10"),
        sign("A-29", "sygnały świetlne", RoadSignCategory.WARNING,
            "Zbliżasz się do miejsca, w którym ruchem kieruje sygnalizacja świetlna.", "Obserwuj sygnalizator i stosuj się do jego sygnałów.", "§ 11"),
        sign("A-30", "inne niebezpieczeństwo", RoadSignCategory.WARNING,
            "Występuje inne zagrożenie, którego rodzaj może być wyjaśniony tabliczką.", "Odczytaj tabliczkę, zwolnij i dostosuj jazdę do zagrożenia.", "§ 11"),

        // B — Znaki zakazu
        sign("B-1", "zakaz ruchu w obu kierunkach", RoadSignCategory.PROHIBITION,
            "Nie wolno wjeżdżać ani poruszać się tą drogą w żadnym kierunku, z uwzględnieniem wyjątków wskazanych przepisami lub tabliczką.", "Nie wjeżdżaj za znak; poszukaj dozwolonej trasy.", "§ 15–16"),
        sign("B-2", "zakaz wjazdu", RoadSignCategory.PROHIBITION,
            "Nie wolno wjechać na drogę od strony, z której ustawiono znak (chyba że pod znakiem jest np. tabliczka T-22 „Nie dotyczy rowerów”).", "Nie wjeżdżaj z tej strony, chyba że pod znakiem umieszczono wyjątek dla rowerów.", "§ 16"),
        sign("B-9", "zakaz wjazdu rowerów", RoadSignCategory.PROHIBITION,
            "Rowerom nie wolno poruszać się jezdnią i poboczem za tym znakiem.", "Nie wjeżdżaj rowerem; wybierz inną dozwoloną drogę albo zsiądź i prowadź rower jako pieszy.", "§ 18 ust. 10"),
        sign("B-20", "stop", RoadSignCategory.PROHIBITION,
            "Musisz całkowicie się zatrzymać i ustąpić pierwszeństwa.", "Zatrzymaj rower przed linią lub w miejscu zapewniającym widoczność; rusz dopiero, gdy jest bezpiecznie.", "§ 21",
            mistake = "Samo zwolnienie nie wystarcza — znak STOP wymaga całkowitego zatrzymania kół."),
        sign("B-21", "zakaz skręcania w lewo", RoadSignCategory.PROHIBITION,
            "Nie wolno skręcić w lewo; znak zakazuje także zawracania.", "Wybierz dozwolony kierunek jazdy.", "§ 22"),
        sign("B-22", "zakaz skręcania w prawo", RoadSignCategory.PROHIBITION,
            "Nie wolno skręcić w prawo.", "Jedź w dozwolonym kierunku i nie omijaj zakazu chodnikiem.", "§ 22"),
        sign("B-23", "zakaz zawracania", RoadSignCategory.PROHIBITION,
            "Nie wolno zawracać aż do najbliższego skrzyżowania włącznie.", "Jedź dalej lub skręć w dozwolonym kierunku (sam skręt w lewo, jeśli nie jest zakazany, pozostaje dozwolony).", "§ 22"),
        sign("B-31", "pierwszeństwo dla nadjeżdżających z przeciwka", RoadSignCategory.PROHIBITION,
            "Na zwężonym odcinku musisz ustąpić pierwszeństwa pojazdom jadącym z przeciwnego kierunku.", "Nie wjeżdżaj na zwężenie, jeśli zmusiłoby to pojazd z przeciwka do zatrzymania.", "§ 26"),
        sign("B-33", "ograniczenie prędkości (np. 40 km/h)", RoadSignCategory.PROHIBITION,
            "Zabrania przekraczania prędkości określonej liczbą na znaku (dotyczy wszystkich pojazdów, w tym rowerów).", "Dostosuj prędkość tak, aby nie przekroczyć limitu i bezpiecznie hamować.", "§ 27"),
        sign("B-34", "koniec ograniczenia prędkości", RoadSignCategory.PROHIBITION,
            "Oznacza koniec odcinka, na którym obowiązywało ograniczenie prędkości wyrażone znakiem B-33.", "Stosuj ogólne zasady prędkości i ostrożności dla danej drogi.", "§ 27"),
        sign("B-35", "zakaz postoju", RoadSignCategory.PROHIBITION,
            "Zabrania postoju pojazdu ponad 1 minutę po stronie ustawienia znaku.", "Nie zostawiaj pojazdu na dłuższym postoju w miejscu objętym zakazem.", "§ 28",
            priority = SignLearningPriority.EXTENDED),
        sign("B-36", "zakaz zatrzymywania się", RoadSignCategory.PROHIBITION,
            "Zabrania zatrzymania pojazdu nawet na chwilę, jeśli nie wynika to z warunków ruchu.", "Nie zatrzymuj się przy krawędzi jezdni za tym znakiem.", "§ 28",
            priority = SignLearningPriority.EXTENDED),
        sign("B-41", "zakaz ruchu pieszych", RoadSignCategory.PROHIBITION,
            "Zabrania ruchu pieszych po tej stronie drogi, po której ustawiono znak.", "Uważaj — na tym odcinku nie powinno być pieszych, a jeśli zsiądziesz z roweru, stajesz się pieszym i zakaz dotyczy także ciebie.", "§ 30",
            mistake = "Po zejściu z roweru stajesz się pieszym i obowiązuje cię znak B-41."),
        sign("B-43", "strefa ograniczonej prędkości (np. 30 km/h)", RoadSignCategory.PROHIBITION,
            "Wjazd do strefy, w której na wszystkich drogach obowiązuje wskazana maksymalna prędkość (często spotykana przy szkołach).", "Jedź spokojnie, nie przekraczaj limitu i uważaj na pieszych oraz wyjeżdżające auta.", "§ 31"),
        sign("B-44", "koniec strefy ograniczonej prędkości", RoadSignCategory.PROHIBITION,
            "Oznacza wyjazd ze strefy ograniczonej prędkości.", "Obserwuj znaki na dalszej drodze.", "§ 31"),

        // C — Znaki nakazu
        sign("C-1", "nakaz jazdy w prawo przed znakiem", RoadSignCategory.ORDER,
            "Nakazuje skręt w prawo przed znakiem.", "Zasygnalizuj manewr prawą ręką i skręć przed znakiem.", "§ 35"),
        sign("C-2", "nakaz jazdy w prawo za znakiem", RoadSignCategory.ORDER,
            "Nakazuje skręt w prawo na najbliższym skrzyżowaniu za znakiem.", "Zasygnalizuj skręt w prawo i wykonaj go za znakiem.", "§ 35"),
        sign("C-3", "nakaz jazdy w lewo przed znakiem", RoadSignCategory.ORDER,
            "Nakazuje skręt w lewo przed znakiem.", "Upewnij się co do pierwszeństwa, zasygnalizuj lewą ręką i skręć przed znakiem.", "§ 35"),
        sign("C-4", "nakaz jazdy w lewo za znakiem", RoadSignCategory.ORDER,
            "Nakazuje skręt w lewo na najbliższym skrzyżowaniu za znakiem.", "Zbliż się do osi jezdni lub prawej krawędzi zależnie od układu i bezpiecznie skręć w lewo.", "§ 35"),
        sign("C-5", "nakaz jazdy prosto", RoadSignCategory.ORDER,
            "Nakazuje jazdę wyłącznie prosto przez najbliższe skrzyżowanie.", "Nie skręcaj w lewo ani w prawo — jedź prosto.", "§ 35"),
        sign("C-6", "nakaz jazdy prosto lub w prawo", RoadSignCategory.ORDER,
            "Dozwolona jest jazda prosto albo skręt w prawo.", "Nie skręcaj w lewo i nie zawracaj.", "§ 35"),
        sign("C-7", "nakaz jazdy prosto lub w lewo", RoadSignCategory.ORDER,
            "Dozwolona jest jazda prosto albo skręt w lewo.", "Nie skręcaj w prawo.", "§ 35"),
        sign("C-8", "nakaz jazdy w prawo lub w lewo", RoadSignCategory.ORDER,
            "Dozwolony jest wyłącznie skręt w prawo lub w lewo (brak jazdy na wprost).", "Wybierz skręt w prawo albo w lewo.", "§ 35"),
        sign("C-9", "nakaz jazdy z prawej strony znaku", RoadSignCategory.ORDER,
            "Nakazuje omijanie wysepki lub przeszkody po jej prawej stronie.", "Jedź po prawej stronie znaku i wysepki.", "§ 35"),
        sign("C-10", "nakaz jazdy z lewej strony znaku", RoadSignCategory.ORDER,
            "Nakazuje omijanie wysepki lub przeszkody po jej lewej stronie.", "Jedź po lewej stronie znaku.", "§ 35"),
        sign("C-11", "nakaz jazdy z prawej lub lewej strony znaku", RoadSignCategory.ORDER,
            "Dozwolone jest omijanie przeszkody z prawej albo z lewej strony.", "Wybierz bezpieczną stronę omijania zgodnie ze swoim torem jazdy.", "§ 35"),
        sign("C-12", "ruch okrężny", RoadSignCategory.ORDER,
            "Nakazuje jazdę wokół wyspy lub placu w kierunku wskazanym strzałkami.", "Poruszaj się zgodnie z kierunkiem strzałek i stosuj się do znaków pierwszeństwa.", "§ 36"),
        sign("C-13", "droga dla rowerów", RoadSignCategory.ORDER,
            "Oznacza drogę przeznaczoną dla rowerzystów; trzeba z niej korzystać, jeśli jest wyznaczona dla twojego kierunku jazdy.", "Jedź wyznaczoną drogą dla rowerów zgodnie z jej przebiegiem.", "§ 37",
            mistake = "To nie jest tylko sugestia trasy — znak oznacza drogę przeznaczoną dla rowerów."),
        sign("C-13a", "koniec drogi dla rowerów", RoadSignCategory.ORDER,
            "Oznacza koniec drogi dla rowerów.", "Przygotuj się do dalszej jazdy zgodnie z oznakowaniem i przepisami.", "§ 37"),
        sign("C-16", "droga dla pieszych", RoadSignCategory.ORDER,
            "Oznacza drogę przeznaczoną dla pieszych.", "Nie traktuj jej jak drogi dla rowerów; zsiądź i prowadź rower, chyba że inne oznakowanie lub przepisy dopuszczają ruch rowerów.", "§ 39"),
        sign("C-16a", "koniec drogi dla pieszych", RoadSignCategory.ORDER,
            "Oznacza koniec drogi przeznaczonej dla pieszych.", "Sprawdź dalsze oznakowanie i wybierz właściwe miejsce do jazdy.", "§ 39"),
        sign("C-13 + C-16 (układ poziomy)", "droga dla pieszych i rowerów — ruch wspólny", RoadSignCategory.ORDER,
            "Symbole oddzielone poziomą kreską oznaczają wspólną przestrzeń pieszych i rowerzystów.", "Korzystaj z całej szerokości, zachowując szczególną ostrożność i ustępując pieszym.", "§ 40 ust. 1",
            mistake = "Pozioma kreska oznacza wspólną przestrzeń, a nie dwa osobne pasy."),
        sign("C-13 + C-16 (układ pionowy)", "droga dla rowerów i droga dla pieszych — rozdzielone (rower po lewej)", RoadSignCategory.ORDER,
            "Symbole oddzielone pionową kreską oznaczają osobne części drogi dla rowerów i pieszych. Rower jedzie po stronie z symbolem roweru.", "Jedź wyłącznie po stronie z symbolem roweru (tutaj: lewa strona).", "§ 40 ust. 2",
            mistake = "Pionowa kreska oznacza rozdzielenie — nie jedź po stronie z symbolem pieszego."),
        sign("C-13 + C-16 (układ pionowy — piesi po lewej)", "droga dla pieszych i droga dla rowerów — rozdzielone (rower po prawej)", RoadSignCategory.ORDER,
            "Wariant znaku z pionową kreską, w którym część dla pieszych znajduje się po lewej, a droga dla rowerów po prawej stronie.", "Jedź wyłącznie po stronie wskazanej symbolem roweru (tutaj: prawa strona).", "§ 40 ust. 2",
            mistake = "Zawsze sprawdzaj, po której stronie pionowej kreski znajduje się symbol roweru."),

        // D — Znaki informacyjne
        sign("D-1", "droga z pierwszeństwem", RoadSignCategory.INFORMATION,
            "Oznacza początek lub kontynuację drogi z pierwszeństwem.", "Na skrzyżowaniu uwzględnij przebieg drogi z pierwszeństwem i pozostałe znaki.", "§ 43"),
        sign("D-2", "koniec drogi z pierwszeństwem", RoadSignCategory.INFORMATION,
            "Oznacza koniec drogi z pierwszeństwem.", "Przed kolejnym skrzyżowaniem ponownie ustal zasady pierwszeństwa.", "§ 43"),
        sign("D-3", "droga jednokierunkowa", RoadSignCategory.INFORMATION,
            "Na tej drodze lub jezdni ruch odbywa się w jednym kierunku.", "Nie jedź pod prąd; jazda rowerem w przeciwnym kierunku jest możliwa tylko przy odpowiednim oznakowaniu (np. T-22).", "§ 44"),
        sign("D-4a", "droga bez przejazdu", RoadSignCategory.INFORMATION,
            "Droga kończy się bez przejazdu dla ruchu przelotowego.", "Jeśli nie ma dodatkowych informacji o przejeździe dla rowerów, nie zakładaj, że możesz przejechać dalej.", "§ 45"),
        sign("D-4b", "wjazd na drogę bez przejazdu", RoadSignCategory.INFORMATION,
            "Informuje o drodze bez przejazdu, do której wjazd znajduje się w kierunku wskazanym na znaku.", "Zwróć uwagę na przebieg drogi i ewentualne dodatkowe oznaczenia.", "§ 45"),
        sign("D-5", "pierwszeństwo na zwężonym odcinku jezdni", RoadSignCategory.INFORMATION,
            "Informuje, że masz pierwszeństwo przed pojazdami nadjeżdżającymi z przeciwka na zwężonym odcinku.", "Jedź pewnie, ale zachowaj ostrożność i upewnij się, że pojazd z przeciwka ustępuje.", "§ 46"),
        sign("D-6", "przejście dla pieszych", RoadSignCategory.INFORMATION,
            "Oznacza miejsce przeznaczone do przechodzenia pieszych przez jezdnię.", "Przed przejściem dla pieszych zejdź z roweru i przeprowadź go; przejazd rowerowy oznaczono osobnym znakiem.", "§ 47",
            mistake = "D-6 to przejście dla pieszych, nie przejazd rowerowy — przez samo przejście nie wolno przejeżdżać na rowerze."),
        sign("D-6a", "przejazd dla rowerzystów", RoadSignCategory.INFORMATION,
            "Oznacza miejsce przeznaczone do przejeżdżania rowerzystów w poprzek drogi.", "Przejeżdżaj po oznaczonym przejeździe, obserwując pojazdy i sygnały.", "§ 47"),
        sign("D-6b", "przejście dla pieszych i przejazd dla rowerzystów", RoadSignCategory.INFORMATION,
            "Oznacza obok siebie przejście dla pieszych i przejazd rowerowy.", "Wybierz właściwą część: piesi przechodzą, rowerzyści przejeżdżają po swoim przejeździe.", "§ 47"),
        sign("D-18", "parking", RoadSignCategory.INFORMATION,
            "Oznacza miejsce przeznaczone na postój pojazdów (często również z wyznaczonymi stojakami dla rowerów).", "Uważaj na manewrujące i cofające samochody wyjeżdżające z parkingu.", "§ 52",
            priority = SignLearningPriority.EXTENDED),
        sign("D-40", "strefa zamieszkania", RoadSignCategory.INFORMATION,
            "Oznacza wjazd do strefy zamieszkania, w której piesi mają pierwszeństwo przed pojazdami i mogą korzystać z całej szerokości drogi.", "Jedź bardzo ostrożnie, nie przekraczaj 20 km/h i zawsze ustępuj pieszym.", "§ 58",
            mistake = "W strefie zamieszkania maksymalna prędkość to 20 km/h, a pieszy ma pierwszeństwo wszędzie."),
        sign("D-41", "koniec strefy zamieszkania", RoadSignCategory.INFORMATION,
            "Oznacza wyjazd ze strefy zamieszkania.", "Od tego miejsca stosuj zwykłe zasady obowiązujące poza strefą zamieszkania.", "§ 58"),
        sign("D-42", "obszar zabudowany", RoadSignCategory.INFORMATION,
            "Oznacza wjazd na obszar zabudowany.", "Zwracaj uwagę na większy ruch pieszych, skrzyżowania i ograniczenia prędkości.", "§ 58"),
        sign("D-43", "koniec obszaru zabudowanego", RoadSignCategory.INFORMATION,
            "Oznacza wyjazd z obszaru zabudowanego.", "Poza obszarem zabudowanym auta jadą szybciej — zadbaj o widoczność i jedź blisko prawej krawędzi.", "§ 58"),
        sign("D-46", "droga wewnętrzna", RoadSignCategory.INFORMATION,
            "Oznacza początek ogólnodostępnej drogi niepublicznej (np. osiedlowej lub zakładowej).", "Wyjeżdżając z drogi wewnętrznej na drogę publiczną, włączasz się do ruchu i musisz ustąpić pierwszeństwa wszystkim pojazdom oraz pieszym.", "§ 60"),
        sign("D-47", "koniec drogi wewnętrznej", RoadSignCategory.INFORMATION,
            "Oznacza wyjazd z drogi wewnętrznej na drogę publiczną.", "Ustąp pierwszeństwa wszystkim uczestnikom ruchu na drodze publicznej — włączasz się do ruchu!", "§ 60"),
        sign("D-52", "strefa ruchu", RoadSignCategory.INFORMATION,
            "Oznacza wjazd do strefy na drodze wewnętrznej, w której obowiązują wszystkie przepisy ruchu drogowego jak na drodze publicznej.", "Stosuj pełne zasady ruchu drogowego, znaki i pierwszeństwo.", "§ 60a"),
        sign("D-53", "koniec strefy ruchu", RoadSignCategory.INFORMATION,
            "Oznacza wyjazd ze strefy ruchu.", "Uważaj przy wjeździe na kolejną drogę i sprawdzaj oznakowanie.", "§ 60a"),

        // G — Przed przejazdami kolejowymi
        sign("G-1a", "słupek wskaźnikowy z trzema kreskami", RoadSignCategory.RAILWAY_CROSSING,
            "Umieszczany z reguły w odległości ok. 300 m (lub pod znakiem A-9/A-10) przed przejazdem kolejowym.", "Rozpocznij wyhamowywanie i przygotuj się do uważnej obserwacji przejazdu kolejowego.", "§ 78"),
        sign("G-1b", "słupek wskaźnikowy z dwiema kreskami", RoadSignCategory.RAILWAY_CROSSING,
            "Informuje o zbliżaniu się do przejazdu kolejowego (ok. 2/3 odległości od pierwszego słupka).", "Zwolnij jeszcze bardziej i obserwuj sygnalizację lub zapory.", "§ 78"),
        sign("G-1c", "słupek wskaźnikowy z jedną kreską", RoadSignCategory.RAILWAY_CROSSING,
            "Informuje, że przejazd kolejowy znajduje się tuż przed tobą (ok. 1/3 odległości od pierwszego słupka).", "Zachowaj maksymalną czujność i bądź gotowy do zatrzymania przed torami.", "§ 78"),
        sign("G-3", "krzyż św. Andrzeja przed przejazdem jednotorowym", RoadSignCategory.RAILWAY_CROSSING,
            "Oznacza miejsce zatrzymania przed przejazdem kolejowym bez zapór lub półzapór z jednym torem.", "Zatrzymaj się, gdy wymaga tego sytuacja; upewnij się, że z żadnej strony nie jedzie pociąg.", "§ 78"),
        sign("G-4", "krzyż św. Andrzeja przed przejazdem wielotorowym", RoadSignCategory.RAILWAY_CROSSING,
            "Oznacza miejsce zatrzymania przed przejazdem kolejowym bez zapór lub półzapór z więcej niż jednym torem.", "Sprawdź oba kierunki i wszystkie tory; po przejechaniu jednego pociągu upewnij się, że po drugim torze nie jedzie kolejny.", "§ 78"),

        // R — Szlaki rowerowe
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

        // T — Tabliczki
        sign("T-1", "tabliczka wskazująca odległość", RoadSignCategory.SUPPLEMENTARY,
            "Podaje odległość od znaku do miejsca, którego dotyczy ostrzeżenie lub informacja.", "Odczytaj ją razem ze znakiem głównym — sama tabliczka nie określa całej zasady.", "§ 3 ust. 4"),
        sign("T-2", "tabliczka wskazująca długość odcinka drogi", RoadSignCategory.SUPPLEMENTARY,
            "Wskazuje długość odcinka drogi, na którym powtarza się lub występuje niebezpieczeństwo (strzałki po bokach liczby).", "Zachowaj ostrożność przez cały podany odcinek.", "§ 3 ust. 4"),
        sign("T-3", "tabliczka wskazująca koniec odcinka", RoadSignCategory.SUPPLEMENTARY,
            "Umieszczona pod znakiem ostrzegawczym oznacza koniec odcinka wskazanego wcześniej tabliczką T-2.", "Ostrożność nadal jest potrzebna, choć szczególne zagrożenie z poprzedniego znaku się kończy.", "§ 3 ust. 4"),
        sign("T-6a", "tabliczka wskazująca rzeczywisty przebieg drogi z pierwszeństwem", RoadSignCategory.SUPPLEMENTARY,
            "Pokazuje przebieg drogi z pierwszeństwem na skrzyżowaniu (gruba linia to droga z pierwszeństwem).", "Odczytaj grubszy przebieg drogi i ustal, czy droga z pierwszeństwem skręca.", "§ 2 ust. 5; § 43"),
        sign("T-6b", "tabliczka wskazująca układ dróg podporządkowanych", RoadSignCategory.SUPPLEMENTARY,
            "Umieszczona pod znakiem A-7 lub B-20 pokazuje układ drogi z pierwszeństwem (gruba linia) względem wlotu podporządkowanego.", "Sprawdź, z której strony nadjeżdżają pojazdy będące na drodze z pierwszeństwem.", "§ 2 ust. 5; § 5"),
        sign("T-7", "tabliczka wskazująca układ torów i drogi na przejeździe kolejowym", RoadSignCategory.SUPPLEMENTARY,
            "Pokazuje kąt i układ torów oraz drogi na przejeździe kolejowym.", "Przed przejazdem zachowaj szczególną ostrożność; tabliczka nie daje pierwszeństwa.", "§ 6"),
        sign("T-22", "tabliczka wskazująca, że znak nie dotyczy rowerów", RoadSignCategory.SUPPLEMENTARY,
            "Wskazuje, że zakaz lub znak jednokierunkowości (np. B-2 lub D-3) nie dotyczy rowerów jednośladowych — pozwala rowerzyście wjechać np. na kontrapas.", "Upewnij się, że tabliczka znajduje się pod znakiem na twoim wlocie i jedź wyznaczonym pasem lub przy prawej krawędzi.", "§ 16; § 18; § 44",
            mistake = "Bez tabliczki T-22 (albo wyznaczonego pasa rowerowego) nie wolno wjeżdżać pod prąd na ulicę jednokierunkową."),
        sign("T-27", "tabliczka wskazująca przejście szczególnie uczęszczane przez dzieci", RoadSignCategory.SUPPLEMENTARY,
            "Informuje, że z przejścia często korzystają dzieci.", "Zwolnij i uważnie obserwuj otoczenie.", "§ 47"),

        // E & F — Nowelizacja 2026 / rozszerzone
        sign("E-1c", "tablica przeddrogowskazowa na drodze ekspresowej", RoadSignCategory.DIRECTION,
            "Zapowiada wyjazd z drogi ekspresowej (rowerzyści nie poruszają się po drogach ekspresowych, znak poznawany informacyjnie).", "Zapamiętaj, że na drogach ekspresowych obowiązuje zakaz ruchu rowerów.", "§ 62 ust. 2a",
            priority = SignLearningPriority.SPECIALIST),
        sign("F-23", "środkowy pas wielofunkcyjny", RoadSignCategory.SUPPLEMENTARY,
            "Informuje o odcinku z pasem środkowym służącym pojazdom włączającym się do ruchu i zjeżdżającym z drogi; na tym odcinku obowiązuje zakaz wyprzedzania.", "Nie jedź pasem środkowym jak zwykłym pasem ruchu; obserwuj oznakowanie i ruch.", "§ 77a",
            priority = SignLearningPriority.EXTENDED),
        sign("F-24", "zły kierunek", RoadSignCategory.SUPPLEMENTARY,
            "Informuje, że wybrano nieprawidłowy kierunek jazdy.", "Nie kontynuuj jazdy pod prąd; zatrzymaj się w bezpiecznym miejscu i skoryguj trasę zgodnie z przepisami.", "§ 77b",
            priority = SignLearningPriority.EXTENDED)
    )

    val auxiliaryElements: List<AuxiliaryTrafficElement> = listOf(
        AuxiliaryTrafficElement(
            id = "pl.aux.s_1",
            code = "S-1",
            namePl = "sygnalizator ogólny",
            kind = AuxiliaryElementKind.TRAFFIC_SIGNAL,
            explanationPl = "Nadaje sygnały czerwony (stój), czerwony z żółtym (przygotuj się do jazdy), zielony (zezwolenie na wjazd) i żółty (zatrzymaj się, jeśli możesz bezpiecznie).",
            cyclistActionPl = "Zatrzymaj się przed sygnalizatorem lub linią zatrzymania na czerwonym świetle. Zielone światło pozwala jechać, gdy przejazd jest bezpieczny.",
            legalReference = "§ 95",
            sourceIds = setOf(legalSource.id),
            imageAssetKey = RoadSignSvgAssets.auxiliaryPathFor("S-1")
        ),
        AuxiliaryTrafficElement(
            id = "pl.aux.s_2",
            code = "S-2",
            namePl = "sygnalizator z sygnałem dopuszczającym skręcanie w kierunku wskazanym strzałką",
            kind = AuxiliaryElementKind.TRAFFIC_SIGNAL,
            explanationPl = "Zielona strzałka przy czerwonym świetle pozwala skręcić w jej kierunku pod warunkiem wcześniejszego zatrzymania przed sygnalizatorem.",
            cyclistActionPl = "Zatrzymaj rower całkowicie przed linią zatrzymania i ustąp pieszym oraz pojazdom mającym zielone światło, zanim skręcisz.",
            legalReference = "§ 96",
            sourceIds = setOf(legalSource.id),
            imageAssetKey = RoadSignSvgAssets.auxiliaryPathFor("S-2")
        ),
        AuxiliaryTrafficElement(
            id = "pl.aux.s_6",
            code = "S-6",
            namePl = "sygnalizator z sygnałami dla rowerzystów",
            kind = AuxiliaryElementKind.TRAFFIC_SIGNAL,
            explanationPl = "Na przejeździe dla rowerów zielony rower pozwala wjechać, czerwony zabrania wjazdu. Gdy zielony miga, jak najszybciej bezpiecznie opuść przejazd.",
            cyclistActionPl = "Stosuj się do świateł z symbolem roweru, nawet jeśli sygnalizator ogólny S-1 pokazuje inne światło.",
            legalReference = "§ 98 ust. 6",
            sourceIds = setOf(legalSource.id),
            imageAssetKey = RoadSignSvgAssets.auxiliaryPathFor("S-6")
        ),
        AuxiliaryTrafficElement(
            id = "pl.aux.p_10",
            code = "P-10",
            namePl = "przejście dla pieszych (zebra)",
            kind = AuxiliaryElementKind.ROAD_MARKING,
            explanationPl = "Białe pasy to zebra dla pieszych. Zwykle projektuje się ją na szerokość 4–16 m. Na ulicy obok przejazdu rowerowego lub w trudnych warunkach na podporządkowanym wlocie skrzyżowania może mieć 2,5 m.",
            cyclistActionPl = "Zwolnij przed przejściem, ustąp pieszym, a jeśli chcesz przekroczyć jezdnię po przejściu P-10 — zejdź z roweru i przeprowadź go.",
            legalReference = "§ 88 • projektowanie dróg, § 35",
            sourceIds = setOf(legalSource.id),
            imageAssetKey = RoadSignSvgAssets.auxiliaryPathFor("P-10")
        ),
        AuxiliaryTrafficElement(
            id = "pl.aux.p_11",
            code = "P-11",
            namePl = "przejazd dla rowerzystów",
            kind = AuxiliaryElementKind.ROAD_MARKING,
            explanationPl = "Dwa rzędy białych kwadratów wyznaczają przejazd. Czerwień pomaga go zauważyć, ale sama nie daje pierwszeństwa. Projektowana szerokość to co najmniej tyle, ile ma droga przed przejazdem, i minimum 1,8 m dla jednego kierunku lub 3 m dla dwóch.",
            cyclistActionPl = "Przejeżdżaj po wyznaczonym pasie między liniami, zachowując szczególną ostrożność przy wjeździe na jezdnię.",
            legalReference = "§ 88 ust. 2 • projektowanie dróg, § 45",
            sourceIds = setOf(legalSource.id),
            imageAssetKey = RoadSignSvgAssets.auxiliaryPathFor("P-11")
        ),
        AuxiliaryTrafficElement(
            id = "pl.aux.p_13",
            code = "P-13",
            namePl = "linia warunkowego zatrzymania złożona z trójkątów",
            kind = AuxiliaryElementKind.ROAD_MARKING,
            explanationPl = "Wyznacza miejsce zatrzymania rowerzysty lub kierowcy w celu ustąpienia pierwszeństwa (często ze znakiem A-7).",
            cyclistActionPl = "Jeśli musisz ustąpić pierwszeństwa, zatrzymaj się przed tą linią, aby nie wyjeżdżać na drogę z pierwszeństwem.",
            legalReference = "§ 89",
            sourceIds = setOf(legalSource.id),
            imageAssetKey = RoadSignSvgAssets.auxiliaryPathFor("P-13")
        ),
        AuxiliaryTrafficElement(
            id = "pl.aux.p_23",
            code = "P-23",
            namePl = "rower (symbol na nawierzchni)",
            kind = AuxiliaryElementKind.ROAD_MARKING,
            explanationPl = "Biały rower oznacza drogę, pas albo śluzę dla rowerów. Pas biegnie wzdłuż jezdni. Zwykle ma od 1,5 m do mniej niż 2,25 m, wyjątkowo mniej. Osobną drogę rozpoznaj po znakach, nie po czerwonym kolorze.",
            cyclistActionPl = "Poruszaj się częścią oznaczoną symbolem P-23 w kierunku wskazanym ewentualnymi strzałkami.",
            legalReference = "§ 90 • projektowanie dróg, § 42",
            sourceIds = setOf(legalSource.id),
            imageAssetKey = RoadSignSvgAssets.auxiliaryPathFor("P-23")
        )
    )

    val rules: List<RoadRule> = listOf(
        RoadRule(
            id = "pl.rule.age_and_karta_rowerowa",
            titlePl = "Wiek i karta rowerowa",
            explanationPl = "Dziecko w wieku do 10 lat kierujące rowerem jest traktowane jak pieszy i może jechać wyłącznie pod opieką osoby dorosłej. Od ukończenia 10 lat do 18 lat do jazdy rowerem po drodze publicznej, w strefie zamieszkania lub strefie ruchu wymagana jest karta rowerowa (lub prawo jazdy AM, A1, B1 albo T).",
            classification = RuleClassification.LEGAL_REQUIREMENT,
            sourceIds = setOf(trafficLawSource.id, driversActSource.id),
            legalReference = "Art. 2 pkt 18 PoRD; Art. 7 i 87 Ustawy o kierujących pojazdami"
        ),
        RoadRule(
            id = "pl.rule.where_cyclist_rides",
            titlePl = "Gdzie powinien jechać rowerzysta?",
            explanationPl = "Kierujący rowerem ma obowiązek korzystać z drogi dla rowerów, drogi dla pieszych i rowerów lub pasa ruchu dla rowerów, jeśli są wyznaczone dla kierunku, w którym jedzie. Gdy ich brak, jedzie poboczem (jeśli nadaje się do jazdy), a jeśli nie — po jezdni, możliwie blisko prawej krawędzi.",
            classification = RuleClassification.LEGAL_REQUIREMENT,
            sourceIds = setOf(trafficLawSource.id),
            legalReference = "Art. 33 ust. 1 i Art. 16 ust. 5 PoRD"
        ),
        RoadRule(
            id = "pl.rule.sidewalk_exceptions",
            titlePl = "Kiedy wyjątkowo można jechać rowerem po chodniku?",
            explanationPl = "Korzystanie z drogi dla pieszych (chodnika) przez rowerzystę jest wyjątkowo dozwolone tylko w trzech przypadkach: 1) gdy opiekuje się dzieckiem do 10 lat kierującym rowerem; 2) gdy szerokość chodnika wzdłuż drogi z dozwoloną prędkością powyżej 50 km/h wynosi co najmniej 2 m i brak drogi/pasa dla rowerów; 3) gdy warunki pogodowe zagrażają bezpieczeństwu (śnieg, silny wiatr, ulewa, gołoledź, gęsta mgła). Na chodniku trzeba jechać powoli i ustępować pieszym.",
            classification = RuleClassification.LEGAL_REQUIREMENT,
            sourceIds = setOf(trafficLawSource.id),
            legalReference = "Art. 33 ust. 5–6 PoRD"
        ),
        RoadRule(
            id = "pl.rule.mandatory_bike_equipment",
            titlePl = "Obowiązkowe wyposażenie roweru",
            explanationPl = "Każdy rower poruszający się po drodze musi mieć: 1) z przodu — co najmniej jedno światło pozycyjne barwy białej lub żółtej selektywnej; 2) z tyłu — co najmniej jedno światło odblaskowe barwy czerwonej (nie w kształcie trójkąta) oraz jedno światło pozycyjne barwy czerwonej; 3) co najmniej jeden sprawnie działający hamulec; 4) dzwonek lub inny sygnał ostrzegawczy o nieprzeraźliwym dźwięku.",
            classification = RuleClassification.LEGAL_REQUIREMENT,
            sourceIds = setOf(vehicleTechSource.id),
            legalReference = "§ 53 ust. 1 Rozporządzenia w sprawie warunków technicznych pojazdów"
        ),
        RoadRule(
            id = "pl.rule.helmet_safety_recommendation",
            titlePl = "Obowiązkowy kask ochronny do 16 lat i odblaski",
            explanationPl = "Od 3 czerwca 2026 r. kierujący rowerem (a także hulajnogą elektryczną lub UTO), który nie ukończył 16 lat, ma obowiązek używać podczas jazdy kasku ochronnego odpowiadającego właściwym warunkom technicznym. Kask jest też obowiązkowy dla dzieci do 7 lat przewożonych na rowerze (z wyjątkami wynikającymi z konstrukcji fotelika lub przyczepki z pasami). Po ukończeniu 16 lat kask nadal jest mocno zalecany, podobnie jak elementy odblaskowe poprawiające widoczność.",
            classification = RuleClassification.LEGAL_REQUIREMENT,
            sourceIds = setOf(trafficLawSource.id, helmetAmendmentSource.id),
            legalReference = "Art. 33 ust. 1b i ust. 2 PoRD (Dz.U. 2025 poz. 1676, obow. od 3.06.2026 r.)"
        ),
        RoadRule(
            id = "pl.rule.hierarchy_of_control",
            titlePl = "Kto jest najważniejszy na skrzyżowaniu?",
            explanationPl = "Kolejność ważności na drodze: 1) polecenia i sygnały osoby kierującej ruchem (np. policjanta); 2) sygnalizacja świetlna; 3) znaki drogowe; 4) zasady ogólne (np. reguła prawej ręki). Gdy działa sygnalizacja, nie stosujesz znaków pierwszeństwa (D-1, A-7, B-20), chyba że światła są wyłączone albo miga wyłącznie żółte światło.",
            classification = RuleClassification.LEGAL_REQUIREMENT,
            sourceIds = setOf(trafficLawSource.id, legalSource.id),
            legalReference = "Art. 5 PoRD"
        )
    )

    private val signsById = signs.associateBy { it.id }

    private fun question(
        id: String,
        lessonId: String,
        prompt: String,
        options: List<Pair<String, String>>,
        correct: String,
        explanation: String,
        signIds: Set<String>,
        ruleIds: Set<String> = emptySet(),
        displaySignId: String? = null
    ) = TrainingQuestion(
        id = id,
        lessonId = lessonId,
        type = QuestionType.SINGLE_CHOICE,
        promptPl = prompt,
        options = options.map { AnswerOption(it.first, it.second) },
        correctOptionIds = setOf(correct),
        explanationPl = explanation,
        relatedRuleIds = ruleIds,
        relatedSignIds = signIds,
        displaySignId = displaySignId
    )

    private fun multiQuestion(
        id: String,
        lessonId: String,
        prompt: String,
        options: List<Pair<String, String>>,
        correctIds: Set<String>,
        explanation: String,
        signIds: Set<String> = emptySet(),
        ruleIds: Set<String> = emptySet()
    ) = TrainingQuestion(
        id = id,
        lessonId = lessonId,
        type = QuestionType.MULTIPLE_CHOICE,
        promptPl = prompt,
        options = options.map { AnswerOption(it.first, it.second) },
        correctOptionIds = correctIds,
        explanationPl = explanation,
        relatedRuleIds = ruleIds,
        relatedSignIds = signIds
    )

    val lessons: List<Lesson> = listOf(
        Lesson(
            id = "lesson.signs.warning-and-priority",
            area = LearningArea.ROAD_SIGNS,
            titlePl = "Ostrzeżenia i pierwszeństwo",
            summaryPl = "Rozpoznawaj skrzyżowania, przejścia i znaki ustalające pierwszeństwo przejazdu.",
            order = 1,
            sections = listOf(
                LessonSection(
                    id = "lesson.signs.warning.section-1",
                    headingPl = "Znaki ostrzegawcze (rodzina A)",
                    bodyPl = "Żółte trójkąty z czerwoną obwódką zapowiadają zagrożenie przed tobą. Nie wskazują automatycznie, kto ma pierwszeństwo — ostrzegają, żebyś zwolnił i uważnie obserwował drogę.",
                    relatedSignIds = setOf("pl.sign.a_5", "pl.sign.a_7", "pl.sign.a_8", "pl.sign.a_17", "pl.sign.a_24")
                ),
                LessonSection(
                    id = "lesson.signs.warning.section-2",
                    headingPl = "Przejścia dla pieszych i przejazdy rowerowe",
                    bodyPl = "Przejście dla pieszych (D-6) i przejazd dla rowerzystów (D-6a) to różne miejsca. Na zwykłym przejściu dla pieszych musisz zejść z roweru i przeprowadzić go na drugą stronę.",
                    relatedSignIds = setOf("pl.sign.a_16", "pl.sign.d_6", "pl.sign.d_6a", "pl.sign.d_6b")
                ),
                LessonSection(
                    id = "lesson.signs.warning.section-3",
                    headingPl = "STOP, ustąp pierwszeństwa i droga z pierwszeństwem",
                    bodyPl = "B-20 STOP wymaga całkowitego zatrzymania kół. Przy A-7 musisz ustąpić pierwszeństwa i zatrzymujesz się wtedy, gdy jadą inne pojazdy. D-1 oznacza drogę z pierwszeństwem, a D-2 jej koniec.",
                    relatedSignIds = setOf("pl.sign.a_7", "pl.sign.b_20", "pl.sign.d_1", "pl.sign.d_2", "pl.sign.t_6a")
                )
            )
        ),
        Lesson(
            id = "lesson.signs.cycle-infrastructure",
            area = LearningArea.ROAD_SIGNS,
            titlePl = "Drogi i szlaki rowerowe",
            summaryPl = "Odróżniaj drogę dla rowerów, drogę dla pieszych, układy wspólne i szlaki R.",
            order = 2,
            sections = listOf(
                LessonSection(
                    id = "lesson.signs.cycle.section-1",
                    headingPl = "Droga dla rowerów (C-13 i C-13a)",
                    bodyPl = "Niebieski okrągły znak C-13 oznacza obowiązkową drogę dla rowerów — jeśli biegnie w twoim kierunku, musisz z niej korzystać. C-13a oznacza jej koniec.",
                    relatedSignIds = setOf("pl.sign.c_13", "pl.sign.c_13a")
                ),
                LessonSection(
                    id = "lesson.signs.cycle.section-2",
                    headingPl = "Droga wspólna i rozdzielona (C-13 + C-16)",
                    bodyPl = "Pozioma kreska między symbolami roweru i pieszego oznacza wspólną przestrzeń — jedziesz ostrożnie i ustępujesz pieszym. Pionowa kreska rozdziela drogę na dwie części: jedziesz tylko po stronie z symbolem roweru.",
                    relatedSignIds = setOf(
                        "pl.sign.c_13_c_16_uk_ad_poziomy",
                        "pl.sign.c_13_c_16_uk_ad_pionowy",
                        "pl.sign.c_13_c_16_uk_ad_pionowy_piesi_po_lewej",
                        "pl.sign.c_16"
                    )
                ),
                LessonSection(
                    id = "lesson.signs.cycle.section-3",
                    headingPl = "Szlaki rowerowe (R)",
                    bodyPl = "Znaki R pomagają orientować się na wycieczkach i lokalnych trasach rowerowych. Pamiętaj, że nie regulują pierwszeństwa na skrzyżowaniach.",
                    relatedSignIds = setOf("pl.sign.r_1", "pl.sign.r_1a", "pl.sign.r_1b", "pl.sign.r_3", "pl.sign.r_4")
                )
            )
        ),
        Lesson(
            id = "lesson.signs.prohibitions-and-orders",
            area = LearningArea.ROAD_SIGNS,
            titlePl = "Zakazy, nakazy i strefy",
            summaryPl = "Poznaj najważniejsze znaki zakazu B, nakazu kierunku C oraz strefy miejskie D.",
            order = 3,
            sections = listOf(
                LessonSection(
                    id = "lesson.signs.prohibitions.section-1",
                    headingPl = "Zakazy ważne dla rowerzysty",
                    bodyPl = "B-1 zakazuje ruchu w obu kierunkach, B-2 zakazuje wjazdu od strony znaku, a B-9 wprost zakazuje wjazdu rowerów. Znak B-21 zakazuje także zawracania.",
                    relatedSignIds = setOf("pl.sign.b_1", "pl.sign.b_2", "pl.sign.b_9", "pl.sign.b_21", "pl.sign.b_23", "pl.sign.b_41")
                ),
                LessonSection(
                    id = "lesson.signs.prohibitions.section-2",
                    headingPl = "Nakazane kierunki jazdy (C-1 – C-12)",
                    bodyPl = "Niebieskie okrągłe znaki ze strzałkami wskazują jedyne dozwolone kierunki jazdy lub stronę omijania wysepki. Znak C-12 nakazuje ruch okrężny wokół wyspy.",
                    relatedSignIds = setOf("pl.sign.c_2", "pl.sign.c_4", "pl.sign.c_5", "pl.sign.c_9", "pl.sign.c_12")
                ),
                LessonSection(
                    id = "lesson.signs.prohibitions.section-3",
                    headingPl = "Strefa zamieszkania, obszar zabudowany i droga wewnętrzna",
                    bodyPl = "W strefie zamieszkania (D-40) pieszy ma zawsze pierwszeństwo, a prędkość maksymalna to 20 km/h. Wyjeżdżając z drogi wewnętrznej (D-47), włączasz się do ruchu i ustępujesz wszystkim.",
                    relatedSignIds = setOf("pl.sign.d_40", "pl.sign.d_42", "pl.sign.d_47", "pl.sign.d_52", "pl.sign.b_43")
                )
            )
        ),
        Lesson(
            id = "lesson.signs.railway-and-plates",
            area = LearningArea.ROAD_SIGNS,
            titlePl = "Przejazdy kolejowe i tabliczki",
            summaryPl = "Naucz się bezpiecznie pokonywać tory kolejowe oraz odczytywać tabliczki T.",
            order = 4,
            sections = listOf(
                LessonSection(
                    id = "lesson.signs.railway.section-1",
                    headingPl = "Oznakowanie przed przejazdem kolejowym",
                    bodyPl = "Słupki G-1a (3 kreski), G-1b (2 kreski) i G-1c (1 kreska) informują o zbliżaniu się do torów. Krzyż św. Andrzeja (G-3 jeden tor, G-4 wiele torów) wskazuje miejsce zatrzymania przed przejazdem bez zapór.",
                    relatedSignIds = setOf("pl.sign.a_9", "pl.sign.a_10", "pl.sign.g_1a", "pl.sign.g_1b", "pl.sign.g_1c", "pl.sign.g_3", "pl.sign.g_4")
                ),
                LessonSection(
                    id = "lesson.signs.railway.section-2",
                    headingPl = "Tabliczki pod znakami (rodzina T)",
                    bodyPl = "Tabliczki precyzują znak główny: T-1 podaje odległość do zagrożenia, T-6a przebieg drogi z pierwszeństwem, a T-22 oznacza, że zakaz lub jednokierunkowość nie dotyczy rowerów.",
                    relatedSignIds = setOf("pl.sign.t_1", "pl.sign.t_2", "pl.sign.t_6a", "pl.sign.t_7", "pl.sign.t_22", "pl.sign.t_27")
                )
            )
        ),
        Lesson(
            id = "lesson.safety.cyclist-rules-and-bike",
            area = LearningArea.ROAD_SAFETY,
            titlePl = "Zasady jazdy i wyposażenie roweru",
            summaryPl = "Wiek, karta rowerowa, jazda po jezdni i chodniku oraz obowiązkowe wyposażenie.",
            order = 5,
            sections = listOf(
                LessonSection(
                    id = "lesson.safety.section-1",
                    headingPl = "Kto może jeździć po drodze i z kim?",
                    bodyPl = "Dziecko do 10 lat jedzie rowerem pod opieką dorosłego i traktowane jest jak pieszy. Od 10 do 18 lat potrzebujesz karty rowerowej, aby samodzielnie jeździć po drogach publicznych.",
                    relatedRuleIds = setOf("pl.rule.age_and_karta_rowerowa")
                ),
                LessonSection(
                    id = "lesson.safety.section-2",
                    headingPl = "Jezdnia, droga dla rowerów i wyjątki chodnika",
                    bodyPl = "Zawsze wybieraj drogę dla rowerów lub pas rowerowy, gdy są dla twojego kierunku. Jeśli ich nie ma — jedź poboczem lub blisko prawej krawędzi jezdni. Po chodniku jedziesz tylko w ustawowych wyjątkach (opieka nad dzieckiem do 10 lat, zła pogoda albo chodnik >= 2 m przy drodze z limitem > 50 km/h bez drogi rowerowej).",
                    relatedRuleIds = setOf("pl.rule.where_cyclist_rides", "pl.rule.sidewalk_exceptions"),
                    relatedSignIds = setOf("pl.sign.c_13", "pl.sign.d_3")
                ),
                LessonSection(
                    id = "lesson.safety.section-3",
                    headingPl = "Obowiązkowy sprzęt, kask i bezpieczeństwo",
                    bodyPl = "Sprawny rower musi mieć z przodu światło białe lub żółte selektywne, z tyłu czerwone światło i czerwony odblask (inny niż trójkąt), co najmniej jeden sprawny hamulec i dzwonek. Od 3 czerwca 2026 r. każdy kierujący rowerem do ukończenia 16 lat ma też obowiązek jazdy w kasku ochronnym.",
                    relatedRuleIds = setOf("pl.rule.mandatory_bike_equipment", "pl.rule.helmet_safety_recommendation")
                )
            )
        )
    )

    val questions: List<TrainingQuestion> = listOf(
        question("q.sign.a7", "lesson.signs.warning-and-priority", "Co oznacza ten znak?",
            listOf("a" to "Muszę ustąpić pierwszeństwa", "b" to "Muszę zawsze zatrzymać rower", "c" to "Droga jest jednokierunkowa"),
            "a", "Znak A-7 nakazuje ustąpić pierwszeństwa. Zatrzymujesz się wtedy, gdy wymaga tego sytuacja na drodze.",
            setOf("pl.sign.a_7"), displaySignId = "pl.sign.a_7"),
        question("q.sign.stop", "lesson.signs.warning-and-priority", "Co musisz zrobić przed znakiem B-20 STOP?",
            listOf("a" to "Tylko zwolnić", "b" to "Zatrzymać się całkowicie i ustąpić pierwszeństwa", "c" to "Zadzwonić dzwonkiem"),
            "b", "Znak B-20 STOP wymaga całkowitego zatrzymania kół i ustąpienia pierwszeństwa.",
            setOf("pl.sign.b_20"), displaySignId = "pl.sign.b_20"),
        question("q.sign.crossing", "lesson.signs.warning-and-priority", "Który znak oznacza przejazd dla rowerzystów?",
            listOf("a" to "D-6", "b" to "D-6a", "c" to "A-16"),
            "b", "D-6a oznacza miejsce przeznaczone do przejeżdżania rowerzystów w poprzek drogi.",
            setOf("pl.sign.d_6", "pl.sign.d_6a", "pl.sign.a_16")),
        question("q.sign.pedestrian", "lesson.signs.warning-and-priority", "Co oznacza znak D-6?",
            listOf("a" to "Przejście dla pieszych — przed nim należy przeprowadzić rower", "b" to "Przejazd rowerowy", "c" to "Droga dla rowerów"),
            "a", "D-6 oznacza przejście dla pieszych. Przez samo przejście dla pieszych nie przejeżdżamy na rowerze.",
            setOf("pl.sign.d_6"), displaySignId = "pl.sign.d_6"),
        question("q.sign.c13", "lesson.signs.cycle-infrastructure", "Co oznacza ten znak?",
            listOf("a" to "Droga dla pieszych", "b" to "Droga dla rowerów", "c" to "Koniec drogi dla rowerów"),
            "b", "C-13 oznacza drogę dla rowerów; jeśli jest wyznaczona dla twojego kierunku, musisz z niej korzystać.",
            setOf("pl.sign.c_13"), displaySignId = "pl.sign.c_13"),
        question("q.sign.cycle-mixed", "lesson.signs.cycle-infrastructure", "Co oznaczają symbole roweru i pieszego oddzielone poziomą kreską?",
            listOf("a" to "Wspólną drogę dla pieszych i rowerów", "b" to "Dwa osobne, rozdzielone pasy", "c" to "Zakaz ruchu rowerów"),
            "a", "Pozioma kreska oznacza wspólną przestrzeń dla pieszych i rowerzystów, z obowiązkiem zachowania ostrożności i ustępowania pieszym.",
            setOf("pl.sign.c_13_c_16_uk_ad_poziomy"), displaySignId = "pl.sign.c_13_c_16_uk_ad_poziomy"),
        question("q.sign.cycle-split", "lesson.signs.cycle-infrastructure", "Gdzie jedzie rowerzysta przy znaku C-13/C-16 z pionową kreską?",
            listOf("a" to "Po dowolnej stronie drogi", "b" to "Wyłącznie po stronie z symbolem roweru", "c" to "Zawsze po lewej stronie"),
            "b", "Pionowa kreska rozdziela drogę: jedziesz tylko po tej stronie, po której na znaku widnieje symbol roweru.",
            setOf("pl.sign.c_13_c_16_uk_ad_pionowy"), displaySignId = "pl.sign.c_13_c_16_uk_ad_pionowy"),
        question("q.sign.b9", "lesson.signs.prohibitions-and-orders", "Czy można wjechać rowerem za znak B-9?",
            listOf("a" to "Tak, zawsze", "b" to "Nie, znak zakazuje wjazdu rowerów", "c" to "Tylko gdy jedziesz powoli"),
            "b", "B-9 oznacza zakaz wjazdu rowerów na jezdnię i pobocze.",
            setOf("pl.sign.b_9"), displaySignId = "pl.sign.b_9"),
        question("q.sign.railway", "lesson.signs.railway-and-plates", "Co oznacza znak G-4 (podwójny krzyż św. Andrzeja)?",
            listOf("a" to "Przejazd kolejowy wielotorowy bez zapór", "b" to "Przejazd kolejowy z zaporami", "c" to "Skrzyżowanie dróg równorzędnych"),
            "a", "G-4 to krzyż św. Andrzeja przed przejazdem wielotorowym bez zapór lub półzapór.",
            setOf("pl.sign.g_4"), displaySignId = "pl.sign.g_4"),
        question("q.sign.g1a", "lesson.signs.railway-and-plates", "Co oznaczają trzy czerwone kreski na słupku G-1a?",
            listOf("a" to "Trzeci słupek, najbliżej torów", "b" to "Pierwszy słupek przed przejazdem kolejowym (najdalej od torów)", "c" to "Trzy tory kolejowe"),
            "b", "Słupki odliczają zbliżanie do torów w kolejności: 3 kreski (G-1a), 2 kreski (G-1b), 1 kreska (G-1c) tuż przed przejazdem.",
            setOf("pl.sign.g_1a", "pl.sign.g_1b", "pl.sign.g_1c"), displaySignId = "pl.sign.g_1a"),
        question("q.sign.r1", "lesson.signs.cycle-infrastructure", "Czy znak R-1 zastępuje znaki pierwszeństwa na skrzyżowaniach?",
            listOf("a" to "Tak", "b" to "Nie, wskazuje tylko przebieg lokalnego szlaku rowerowego", "c" to "Tylko poza miastem"),
            "b", "R-1 oznacza przebieg lokalnego szlaku rowerowego, ale nie znosi znaków pierwszeństwa ani przepisów ruchu.",
            setOf("pl.sign.r_1"), displaySignId = "pl.sign.r_1"),
        question("q.sign.tram", "lesson.signs.warning-and-priority", "Co powinieneś zrobić, widząc znak A-21 (tramwaj)?",
            listOf("a" to "Przyspieszyć przed torami", "b" to "Zwolnić, obserwować oba kierunki i przecinać szyny pod bezpiecznym kątem", "c" to "Zawsze skręcić w prawo"),
            "b", "A-21 ostrzega o torach tramwajowych. Trzeba zwolnić i uważać, by koło nie wpadło w rowek szyny.",
            setOf("pl.sign.a_21"), displaySignId = "pl.sign.a_21"),
        question("q.sign.b21", "lesson.signs.prohibitions-and-orders", "Czego zabrania znak B-21?",
            listOf("a" to "Skrętu w lewo i zawracania", "b" to "Wyłącznie zawracania", "c" to "Skrętu w prawo"),
            "a", "B-21 zakazuje skręcania w lewo oraz zawracania.",
            setOf("pl.sign.b_21"), displaySignId = "pl.sign.b_21"),
        question("q.sign.b2_t22", "lesson.signs.railway-and-plates", "Widzisz znak B-2 (zakaz wjazdu), a pod nim tabliczkę T-22 „Nie dotyczy” z symbolem roweru. Co to oznacza?",
            listOf("a" to "Rowerzysta też nie może wjechać", "b" to "Zakaz wjazdu nie dotyczy rowerów jednośladowych", "c" to "Można wjechać tylko z wyłączonym światłem"),
            "b", "Tabliczka T-22 pod znakiem B-2 lub D-3 zwalnia rowerzystę z tego zakazu (np. przy wjeździe na kontrapas).",
            setOf("pl.sign.b_2", "pl.sign.t_22"), displaySignId = "pl.sign.t_22"),
        question("q.sign.d40", "lesson.signs.prohibitions-and-orders", "Jakie zasady obowiązują w strefie zamieszkania (znak D-40)?",
            listOf("a" to "Piesi mają pierwszeństwo wszędzie, a prędkość maksymalna to 20 km/h", "b" to "Rowerzyści mają pierwszeństwo przed pieszymi", "c" to "Można jechać do 50 km/h"),
            "a", "W strefie zamieszkania pieszy korzysta z całej szerokości drogi i ma pierwszeństwo przed pojazdami, a limit prędkości to 20 km/h.",
            setOf("pl.sign.d_40"), displaySignId = "pl.sign.d_40"),
        question("q.sign.d47", "lesson.signs.prohibitions-and-orders", "Wyjeżdżasz z drogi wewnętrznej (znak D-47) na ulicę. Kto ma pierwszeństwo?",
            listOf("a" to "Rowerzysta wyjeżdżający z drogi wewnętrznej", "b" to "Wszystkie pojazdy i piesi na drodze publicznej, bo włączasz się do ruchu", "c" to "Tylko pojazdy z prawej strony"),
            "b", "Wyjazd z drogi wewnętrznej na drogę publiczną to włączanie się do ruchu — musisz ustąpić pierwszeństwa wszystkim uczestnikom.",
            setOf("pl.sign.d_47"), displaySignId = "pl.sign.d_47"),
        question("q.sign.c9", "lesson.signs.prohibitions-and-orders", "Co nakazuje ten niebieski znak ze strzałką w dół po prawej stronie?",
            listOf("a" to "Nakaz jazdy z prawej strony znaku (np. ominięcia wysepki)", "b" to "Nakaz skrętu w prawo na skrzyżowaniu", "c" to "Koniec drogi dla rowerów"),
            "a", "C-9 nakazuje omijanie wysepki lub przeszkody po jej prawej stronie.",
            setOf("pl.sign.c_9"), displaySignId = "pl.sign.c_9"),
        question("q.sign.a5", "lesson.signs.warning-and-priority", "Widzisz znak A-5 (skrzyżowanie dróg równorzędnych). Kto ma pierwszeństwo, jeśli nikt nie ma innych znaków?",
            listOf("a" to "Pojazd jadący szybciej", "b" to "Pojazd nadjeżdżający z prawej strony", "c" to "Zawsze samochód przed rowerem"),
            "b", "Na skrzyżowaniu równorzędnym obowiązuje zasada prawej ręki — ustępujesz pojazdom nadjeżdżającym z prawej strony.",
            setOf("pl.sign.a_5"), displaySignId = "pl.sign.a_5"),
        question("q.safety.karta", "lesson.safety.cyclist-rules-and-bike", "Od jakiego wieku i z jakim dokumentem można samodzielnie jeździć rowerem po drodze publicznej?",
            listOf("a" to "Od 7 lat bez żadnego dokumentu", "b" to "Od 10 lat — z kartą rowerową", "c" to "Dopiero od 18 lat"),
            "b", "Osoba w wieku 10–18 lat potrzebuje karty rowerowej (lub odpowiedniego prawa jazdy). Dziecko poniżej 10 lat może jechać tylko pod opieką dorosłego.",
            emptySet(), ruleIds = setOf("pl.rule.age_and_karta_rowerowa")),
        question("q.safety.where_ride", "lesson.safety.cyclist-rules-and-bike", "Obok jezdni biegnie droga dla rowerów (C-13) w twoim kierunku. Gdzie musisz jechać?",
            listOf("a" to "Po drodze dla rowerów", "b" to "Po jezdni obok samochodów", "c" to "Po chodniku dla pieszych"),
            "a", "Jeśli w twoim kierunku wyznaczono drogę dla rowerów lub pas rowerowy, masz obowiązek z nich korzystać.",
            setOf("pl.sign.c_13"), ruleIds = setOf("pl.rule.where_cyclist_rides")),
        question("q.safety.helmet", "lesson.safety.cyclist-rules-and-bike",
            "Kto w Polsce ma obowiązek jazdy rowerem w kasku ochronnym (od 3 czerwca 2026 r.)?",
            listOf(
                "a" to "Każdy kierujący rowerem, który nie ukończył 16 lat",
                "b" to "Tylko osoby dorosłe poza obszarem zabudowanym",
                "c" to "Nikt — kask jest wyłącznie dobrowolny w każdym wieku"
            ),
            "a",
            "Zgodnie z Art. 33 ust. 1b PoRD (Dz.U. 2025 poz. 1676) kierujący rowerem, który nie ukończył 16 lat, musi używać kasku ochronnego. Dla starszych rowerzystów kask nadal jest zalecany dla bezpieczeństwa.",
            emptySet(), ruleIds = setOf("pl.rule.helmet_safety_recommendation")),
        multiQuestion("q.safety.equipment_multi", "lesson.safety.cyclist-rules-and-bike",
            "Zaznacz WSZYSTKIE elementy obowiązkowego wyposażenia roweru na drodze:",
            listOf(
                "a" to "Przednie światło białe lub żółte selektywne",
                "b" to "Tylne światło czerwone oraz czerwony odblask (nie trójkątny)",
                "c" to "Co najmniej jeden sprawny hamulec i dzwonek",
                "d" to "Bagażnik z tyłu i licznik prędkości"
            ),
            setOf("a", "b", "c"),
            "Obowiązkowe wyposażenie to światła (przód białe/żółte selektywne, tył czerwone + odblask), sprawny hamulec i dzwonek. Bagażnik i licznik są opcjonalne.",
            ruleIds = setOf("pl.rule.mandatory_bike_equipment")),
        multiQuestion("q.safety.sidewalk_multi", "lesson.safety.cyclist-rules-and-bike",
            "Kiedy wyjątkowo rowerzysta może jechać po chodniku? (wybierz poprawne odpowiedzi)",
            listOf(
                "a" to "Gdy opiekuje się dzieckiem do 10 lat jadącym na rowerze",
                "b" to "Gdy panują trudne warunki pogodowe (śnieg, ulewa, mgła, gołoledź)",
                "c" to "Gdy chce ominąć czerwone światło na skrzyżowaniu"
            ),
            setOf("a", "b"),
            "Po chodniku można jechać tylko w ustawowych wyjątkach (opieka nad dzieckiem do 10 lat, zła pogoda lub brak drogi rowerowej przy chodniku >= 2 m i limicie > 50 km/h). Omijanie czerwonego światła chodnikiem jest zabronione!",
            ruleIds = setOf("pl.rule.sidewalk_exceptions"))
    )

    val catalog: EducationCatalog = EducationCatalog(
        sources = sources,
        signs = signs,
        rules = rules,
        lessons = lessons,
        questions = questions,
        auxiliaryElements = auxiliaryElements
    )

    fun signById(id: String): RoadSign? = signsById[id]
}
