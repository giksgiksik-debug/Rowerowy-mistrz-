package pl.rowerowymistrz.app.ui.officer

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import pl.rowerowymistrz.app.domain.education.OfficerPose
import pl.rowerowymistrz.app.domain.education.OfficerTraining
import pl.rowerowymistrz.app.ui.theme.BrandColors

private data class Page(val pose: OfficerPose, val title: String, val body: String, val rule: String)

private val pages = listOf(
    Page(OfficerPose.FRONT, "Przodem • czekaj",
        "Policjant kieruje ruchem. Patrz na barki i ręce. Kiedy widzisz przód munduru, nie wjeżdżaj. Nawet przy zielonym świetle!",
        "Art. 5 • § 108 ust. 3"),
    Page(OfficerPose.BACK, "Tyłem • czekaj",
        "Widzisz plecy? Ten wjazd też jest zamknięty. Znak drogi z pierwszeństwem tego nie zmienia. Na piechotę też nie wchodź na jezdnię.",
        "§ 108 ust. 3"),
    Page(OfficerPose.SIDE, "Bokiem • sprawdź drogę",
        "Barki wskazują otwarty kierunek. Jeśli nie ma innego polecenia, możesz wjechać. Przy skręcie uważaj na innych. Nie wjeżdżaj bez miejsca na wyjazd.",
        "Art. 25 ust. 4 • § 108 ust. 2"),
    Page(OfficerPose.CHANGE, "Ręka w górze • zmiana",
        "Czekasz? Jeszcze nie ruszaj. Jedziesz? Jeśli możesz bezpiecznie stanąć przed wjazdem, zatrzymaj się. Jesteś bardzo blisko? Nie przyspieszaj ani nie hamuj tak, by spowodować zderzenie. Obserwuj dalsze polecenia.",
        "Art. 19 • § 108 ust. 4 • zał. 1, rys. 4"),
    Page(OfficerPose.CHANGE, "Jesteś już na środku?",
        "Jeśli droga jest wolna, spokojnie dokończ przejazd. Gdy policjant wskaże ci miejsce zatrzymania, stań tam. Nie cofaj do linii. W razie zagrożenia unikaj zderzenia.",
        "Art. 3 i 5 • zał. 1, § 3 i § 6"),
    Page(OfficerPose.ACROSS, "Ramiona w poprzek • stój",
        "Ręka wyciągnięta poziomo w poprzek twojego kierunku zamyka wjazd. Polecenia osoby uprawnionej do kierowania ruchem są ważniejsze niż światła i znaki.",
        "Art. 5 • § 108 ust. 5"),
    Page(OfficerPose.PALM, "Otwarta dłoń do ciebie",
        "Policjant widzi cię ze swojej lewej strony. Zgina lewą rękę i pokazuje ci wnętrze dłoni. Zatrzymaj się, choć widzisz jego bok. Z drugiej strony zatrzymuje prawą ręką.",
        "Zał. 1, § 5 • rys. 7 i 8"),
    Page(OfficerPose.LEFT, "Zaproszenie do skrętu",
        "Jesteś po lewej stronie policjanta. Zatrzymał ruch z przeciwka prawą ręką. Lewą przywołuje cię łukiem do prawej dłoni. To polecenie skrętu w lewo przed nim.",
        "Zał. 1, § 8 • rys. 10–11"),
    Page(OfficerPose.RIGHT, "Skręt w prawo?",
        "Sam widok przodu policjanta nie pozwala skręcić. Może on osobno otworzyć skręt w prawo ruchem ręki po poziomym łuku od swojej prawej do lewej strony. Czekaj na wyraźny gest do ciebie.",
        "Zał. 1, § 7")
)

@Composable
internal fun OfficerLesson() {
    var index by rememberSaveable { mutableIntStateOf(0) }
    val page = pages[index]
    val uri = LocalUriHandler.current
    val hand = remember { Animatable(0f) }
    val turning = page.pose == OfficerPose.LEFT || page.pose == OfficerPose.RIGHT
    LaunchedEffect(index) {
        if (turning) repeat(3) {
            hand.snapTo(0f)
            hand.animateTo(1f, tween(1250))
            kotlinx.coroutines.delay(600)
        }
    }
    Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        BoxWithConstraints(Modifier.weight(1f).fillMaxWidth()) {
            val wide = maxWidth > 455.dp && maxWidth > maxHeight
            val picture: @Composable (Modifier) -> Unit = {
                OfficerPicture(page.pose, it, if (turning) hand.value else 0f)
            }
            val lesson: @Composable () -> Unit = {
                Text(page.title, style = MaterialTheme.typography.titleLarge, color = BrandColors.Ink, fontWeight = FontWeight.Bold)
                Text(page.body, style = MaterialTheme.typography.bodyLarge, color = BrandColors.Ink)
                Text(page.rule, style = MaterialTheme.typography.labelMedium, color = BrandColors.Forest)
                if (turning) Text("Obserwuj ruch ręki, nie tylko końcową pozycję.", color = BrandColors.MutedInk)
                if (index == pages.lastIndex) {
                    Text("Źródła • otwierają się w przeglądarce", fontWeight = FontWeight.Bold)
                    OfficerTraining.sources.values.forEach { (name, url) ->
                        TextButton(onClick = { uri.openUri(url) }) { Text(name) }
                    }
                }
            }
            Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                if (wide) picture(Modifier.fillMaxWidth(.39f).fillMaxHeight())
                key(index) {
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (!wide) picture(Modifier.fillMaxWidth().height(205.dp))
                        lesson()
                    }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween) {
            OutlinedButton({ index-- }, enabled = index > 0) { Text("Wstecz") }
            Text("${index+1} / ${pages.size}")
            Button({ index = (index+1) % pages.size }, Modifier.testTag("poseNext"),
                colors = ButtonDefaults.buttonColors(containerColor = BrandColors.Forest)) {
                Text(if (index == pages.lastIndex) "Powtórz" else "Dalej")
            }
        }
    }
}
