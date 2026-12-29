package pl.rowerowymistrz.app.ui.home

import pl.rowerowymistrz.app.ui.theme.*

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.util.AtomicFile
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.*
import pl.rowerowymistrz.app.domain.education.Route
import pl.rowerowymistrz.app.domain.progress.*
import pl.rowerowymistrz.app.ui.theme.BrandColors
import java.io.File

internal class LocalName(context: Context) {
    private val file = AtomicFile(File(context.noBackupFilesDir,"nickname"))
    fun read() = try { cleanName(file.readFully().decodeToString()) } catch (_: java.io.IOException) { "" }
    fun write(value: String) {
        if (value.isEmpty()) {
            file.delete()
            check(read().isEmpty())
            return
        }
        check(value == cleanName(value))
        val out = file.startWrite()
        try {
            out.write(value.encodeToByteArray())
            file.finishWrite(out)
        } catch (e: Exception) {
            file.failWrite(out)
            throw e
        }
    }
}

@Composable
internal fun ProfileScreen(progress: LearningProgress, award: Diploma?, back: () -> Unit) {
    BackHandler(onBack = back)
    val context = LocalContext.current
    val store = remember { LocalName(context) }
    var name by remember { mutableStateOf(store.read()) }
    var draft by rememberSaveable { mutableStateOf(name) }
    var message by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()
    val valid = cleanName(draft)
    val certificate = remember(award, name) {
        if (award != null && name.isNotEmpty()) Certificate(context, award, name) else null
    }
    var busy by remember { mutableStateOf(false) }
    fun save(value: String) {
        try {
            store.write(value)
            name = value
            draft = value
            message = if (value.isEmpty()) "Imię usunięte. Postępy zostały." else "Zapisano na tym urządzeniu."
        } catch (_: Exception) { message = "Nie udało się zmienić imienia." }
    }
    val export = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/pdf")) { uri ->
        if (uri != null && certificate != null) scope.launch {
            busy = true
            message = try {
                withContext(Dispatchers.IO) {
                    val bytes = certificate.pdf()
                    checkNotNull(context.contentResolver.openOutputStream(uri,"wt")).use { it.write(bytes) }
                }
                "Zapisano PDF."
            } catch (_: Exception) { "Nie udało się zapisać PDF." }
            finally { busy = false }
        }
    }
    Column(Modifier.fillMaxSize().clayCanvas().safeDrawingPadding().imePadding()
        .verticalScroll(rememberScrollState()).padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        ClayTextButton(back) { Text("← Start") }
        Text(if (award == null) "Mój profil" else "Brawo! Kurs ukończony", fontWeight = FontWeight.Black,
            fontSize = 24.sp, color = BrandColors.Forest)
        if (certificate != null && valid == name) {
            val screen = androidx.compose.ui.platform.LocalConfiguration.current
            val previewWidth = (screen.screenHeightDp.dp - 48.dp).coerceAtLeast(150.dp) * (842f / 595f)
            Canvas(Modifier.align(androidx.compose.ui.Alignment.CenterHorizontally)
                .widthIn(max = previewWidth).fillMaxWidth().aspectRatio(842f/595).testTag("diploma")
                .semantics { contentDescription = "Rowerowy Mistrz, $name. Finał ${award?.stars}/3. ${award?.date}. $NOTICE" }) {
                val c = drawContext.canvas.nativeCanvas
                c.save()
                c.clipRect(0f,0f,size.width,size.height)
                c.scale(size.width/842f,size.height/595f)
                certificate.draw(c)
                c.restore()
            }
            Text("Poproś dorosłego o pomoc. Wybierz pamięć urządzenia lub zaufaną drukarkę. Plik zawiera Twoje imię.")
            Row(Modifier.fillMaxWidth(),horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ClayButton({
                    runCatching { export.launch("Rowerowy-Mistrz.pdf") }
                        .onFailure { message = "Brak systemowego wyboru pliku." }
                },Modifier.weight(1f).testTag("export"),enabled = !busy) { Text("Zapisz PDF") }
                ClayOutlinedButton({
                    scope.launch {
                        busy = true
                        try {
                            val data = withContext(Dispatchers.IO) { certificate.pdf() }
                            val printer = checkNotNull(context.getSystemService(PrintManager::class.java))
                            checkNotNull(printer.print("Rowerowy Mistrz", DiplomaPrint(data),
                                PrintAttributes.Builder().setMediaSize(PrintAttributes.MediaSize.ISO_A4.asLandscape())
                                    .setColorMode(PrintAttributes.COLOR_MODE_COLOR).build()))
                        } catch (_: Exception) { message = "Drukowanie niedostępne. Możesz zapisać PDF." }
                        finally { busy = false }
                    }
                },Modifier.weight(1f).testTag("print"),enabled = !busy) { Text("Drukuj") }
            }
        } else if (award != null) {
            Text("Chcesz dostać certyfikat? Zapisz imię lub pseudonim. Możesz też wrócić później.")
        } else {
            Text("Certyfikat czeka po opanowaniu wszystkich materiałów i zaliczeniu 20 etapów, w tym egzaminu finałowego. Test próbny się nie liczy.",
                Modifier.clay(BrandColors.GreenTint,RoundedCornerShape(16.dp)).padding(14.dp))
            Text("Materiały ${Route.done(progress)}/${Route.total}  •  Etapy ${progress.stageStars.size}/20")
        }
        if (message.isNotEmpty()) Text(message,Modifier.semantics { liveRegion = LiveRegionMode.Polite })
        ClayField(draft, { draft = it.take(36); message = "" }, Modifier.fillMaxWidth().testTag("nickname"),
            enabled = !busy, singleLine = true, label = { Text("Imię lub pseudonim (opcjonalnie)") },
            supportingText = { Text("Bez nazwiska. Do 36 znaków. Tylko na tym urządzeniu.") })
        if (draft.isNotBlank() && valid != draft.trim()) Text("Na certyfikacie: $valid")
        ClayButton({ save(valid) }, Modifier.fillMaxWidth().testTag("saveName"),
            enabled = !busy && valid.isNotEmpty() && valid != name) { Text("Zapisz imię") }
        if (name.isNotEmpty()) ClayTextButton({ save("") },Modifier.testTag("forget"), enabled = !busy) {
            Text("Usuń imię bez utraty postępów")
        }
        Text("Zmiana imienia nie zmienia wyniku ani wcześniej zapisanych plików. Imię usuwa się tutaj, oddzielnie od postępów.")
    }
}

@Composable
internal fun Welcome(done: () -> Unit) {
    val context = LocalContext.current
    var draft by rememberSaveable { mutableStateOf("") }
    var failed by rememberSaveable { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val name = cleanName(draft)
    BoxWithConstraints(Modifier.fillMaxSize().clayCanvas().safeDrawingPadding().imePadding(),
        contentAlignment = androidx.compose.ui.Alignment.Center) {
        val compact = maxHeight < 450.dp
        val radius = androidx.compose.foundation.shape.RoundedCornerShape(24.dp)
        Column(Modifier.widthIn(max = 530.dp).verticalScroll(rememberScrollState()).padding(14.dp)
            .clay(androidx.compose.ui.graphics.Color.White, radius).padding(if (compact) 10.dp else 18.dp),
            verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 16.dp)) {
            Row(Modifier.fillMaxWidth().clip(radius).background(BrandColors.ForestDark),
                verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
                Text("Cześć!\nRuszamy w trasę?", Modifier.weight(1f).padding(14.dp),
                    color = androidx.compose.ui.graphics.Color.White,
                    fontWeight = FontWeight.Black, fontSize = if (compact) 19.sp else 23.sp)
                Image(androidx.compose.ui.res.painterResource(pl.rowerowymistrz.app.R.drawable.hero_cyclist_3d),
                    null, Modifier.fillMaxWidth(if (compact) .32f else .49f)
                        .height(if (compact) 80.dp else 158.dp).clip(radius).background(androidx.compose.ui.graphics.Color(0xff18A08E)))
            }
            Text("Jak mamy się do Ciebie zwracać?", fontWeight = FontWeight.Bold)
            ClayField(draft, { draft = it.take(36); failed = false }, Modifier.fillMaxWidth().testTag("firstName"),
                enabled = !busy, label = { Text("Imię lub pseudonim (opcjonalnie)") },
                supportingText = { Text("Bez nazwiska. Tylko na tym urządzeniu. Zmienisz w profilu.") })
            if (failed) Text("Nie udało się zapisać. Spróbuj ponownie lub pomiń.")
            else if (draft.isNotBlank() && name.isEmpty()) Text("Wpisz literę lub cyfrę albo pomiń.")
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                ClayOutlinedButton(done, Modifier.testTag("skipIntro"), enabled = !busy) { Text("Pomiń") }
                ClayButton({
                    if (name.isEmpty()) done() else {
                        busy = true
                        scope.launch {
                            failed = withContext(Dispatchers.IO) { runCatching { LocalName(context).write(name) }.isFailure }
                            busy = false
                            if (!failed) done()
                        }
                    }
                }, Modifier.weight(1f).testTag("begin"), enabled = !busy && (draft.isBlank() || name.isNotEmpty())) {
                    Text("Zaczynamy")
                }
            }
        }
    }
}
