package pl.rowerowymistrz.app

import pl.rowerowymistrz.app.ui.theme.*

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.BackHandler
import pl.rowerowymistrz.app.ui.theme.BrandColors
import kotlin.random.Random

@Composable
internal fun Parent(store: Store, dismiss: () -> Unit) {
    var adult by rememberSaveable { mutableStateOf(false) }
    var a by rememberSaveable { mutableIntStateOf(Random.nextInt(21,50)) }
    val b = rememberSaveable { Random.nextInt(12,20) }
    var answer by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf(false) }
    val access by store.state.collectAsState()
    BackHandler(onBack = dismiss)
    Box(Modifier.fillMaxSize().clayCanvas().safeDrawingPadding().padding(12.dp),contentAlignment = androidx.compose.ui.Alignment.Center) {
        ClaySurface(shape = RoundedCornerShape(24.dp),color = BrandColors.Canvas) {
            Column(Modifier.widthIn(max = 480.dp).fillMaxWidth().imePadding().verticalScroll(rememberScrollState()).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ClayTextButton(dismiss) { Text("← Wróć") }
                Text(if (adult) "Rowerowy Mistrz Premium" else "Strefa rodzica",
                    fontSize = 21.sp,fontWeight = FontWeight.Black,color = BrandColors.Forest)
                if (!adult) {
                    Text("Przekaż urządzenie rodzicowi lub opiekunowi. Możesz też wrócić i uczyć się dalej.")
                    Text("Dla dorosłego: ile to $a × $b?",Modifier.testTag("challenge"))
                    ClayField(answer,{ answer = it.filter(Char::isDigit).take(4) },
                        Modifier.fillMaxWidth().testTag("gateAnswer"),singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        label = { Text("Wynik") })
                    if (error) Text("Nieprawidłowy wynik. Poproś dorosłego.")
                    ClayButton({
                        if (answer.toIntOrNull() == a*b) {
                            adult = true
                            store.refresh()
                        } else {
                            error = true
                            a = if (a == 49) 21 else a + 1
                            answer = ""
                        }
                    },Modifier.fillMaxWidth().testTag("adult"),enabled = answer.isNotBlank()) { Text("Jestem opiekunem") }
                } else {
                    Text("Bezpłatnie: cały rozdział 1 i ${Access.available} ze ${Access.total} pozycji bazy. Skrzyżowania, test próbny i garaż pozostają dostępne.")
                    Text("Premium odblokowuje rozdziały 2–6 oraz całą bazę na stałe. Bez abonamentu i reklam. Imię z profilu nie jest przekazywane do sklepu.")
                    Text(access.message, fontWeight = FontWeight.Bold)
                    if (access.price != null && !access.premium) {
                        ClayButton(store::buy,Modifier.fillMaxWidth().testTag("buy")) {
                            Text("Kup jednorazowo • ${access.price}")
                        }
                    }
                    ClayOutlinedButton(store::refresh,Modifier.fillMaxWidth().testTag("restore")) { Text("Przywróć zakup") }
                }
            }
        }
    }
}
