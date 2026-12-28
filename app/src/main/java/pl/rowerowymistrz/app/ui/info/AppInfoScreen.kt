package pl.rowerowymistrz.app.ui.info

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import pl.rowerowymistrz.app.BuildConfig
import pl.rowerowymistrz.app.domain.education.RoadSignLearningCatalog
import pl.rowerowymistrz.app.domain.progress.LearningProgress
import pl.rowerowymistrz.app.ui.components.InfoBlockCard
import pl.rowerowymistrz.app.ui.components.ModuleTopBar
import pl.rowerowymistrz.app.ui.theme.BrandColors

@Composable
fun AppInfoScreen(
    progress: LearningProgress,
    onResetProgress: () -> Unit,
    onBack: () -> Unit
) {
    var showResetDialog by remember { mutableStateOf(false) }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            title = { Text("Wyzerować postępy nauki?") },
            text = {
                Text("Usunie to zapisane na tym urządzeniu ukończone lekcje, poznane znaki, scenariusze skrzyżowań, historię testów, wyniki trasy i rower wraz z częściami.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onResetProgress()
                        showResetDialog = false
                    }
                ) {
                    Text("Tak, wyzeruj", color = BrandColors.ErrorInk, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetDialog = false }) {
                    Text("Anuluj")
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BrandColors.Canvas)
            .windowInsetsPadding(WindowInsets.safeDrawing)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        ModuleTopBar(
            title = "O aplikacji i źródła",
            backLabel = "← Start",
            badgeText = "v${BuildConfig.VERSION_NAME}",
            badgeBg = BrandColors.SoftCardBg,
            badgeFg = BrandColors.Forest,
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InfoBlockCard(
                title = "Przeznaczenie edukacyjne",
                body = "Rowerowy Mistrz pomaga dzieciom w wieku 9–12 lat przygotować się do karty rowerowej. Testy w aplikacji są symulacjami treningowymi — oficjalną formę egzaminu w szkole podstawowej określa dyrektor szkoły."
            )

            InfoBlockCard(
                title = "Prywatność i działanie offline",
                body = "Nauka działa offline, bez reklam i rejestracji. Postępy i opcjonalne imię lub pseudonim są zapisane na tym urządzeniu. Imię możesz usunąć w profilu, niezależnie od postępów. Przy zapisie PDF lub drukowaniu imię trafia do wybranego pliku lub usługi. Usunięcie imienia nie usuwa tych kopii. Google Play obsługuje płatność rodzica i sprawdzanie dostępu Premium. Potwierdzenie zakupu przechowujemy lokalnie do pracy offline. Nie wysyłamy do sklepu imienia ani wyników. Linki do źródeł otwierają przeglądarkę."
            )

            Card(
                colors = CardDefaults.cardColors(containerColor = BrandColors.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Zweryfikowane źródła prawne",
                        color = BrandColors.Forest,
                        style = MaterialTheme.typography.titleMedium
                    )
                    RoadSignLearningCatalog.sources.forEach { source ->
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "• ${source.title}",
                                color = BrandColors.Ink,
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "${source.publisher} • stan na: ${source.checkedAt}\n${source.url}",
                                color = BrandColors.MutedInk,
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
            }

            Card(
                colors = CardDefaults.cardColors(containerColor = BrandColors.White),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Źródła i licencje grafik znaków (SVG)",
                        color = BrandColors.Forest,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = "Większość ilustracji znaków pochodzi z Wikimedia Commons (Public Domain / CC0). Wybrane pliki są objęte licencjami Creative Commons:",
                        color = BrandColors.Ink,
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "• CC BY-SA 2.5 (C-1, C-3, C-5, C-6, C-7, C-9, C-10): autorzy m.in. odder, Patrol110 — https://creativecommons.org/licenses/by-sa/2.5/",
                        color = BrandColors.MutedInk,
                        style = MaterialTheme.typography.labelSmall
                    )
                    Text(
                        text = "• CC BY-SA 3.0 (R-4–R-4e, P-10, P-13): współtwórcy Wikimedia Commons (m.in. Blackfish, Felix.leg) — https://creativecommons.org/licenses/by-sa/3.0/",
                        color = BrandColors.MutedInk,
                        style = MaterialTheme.typography.labelSmall
                    )
                    Text(
                        text = "Pełna lista plików znajduje się w dokumentacji repozytorium (docs/ROAD_SIGN_LICENSES.csv).",
                        color = BrandColors.MutedInk,
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }

            if (progress.hasAnyActivity) {
                OutlinedButton(
                    onClick = { showResetDialog = true },
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandColors.ErrorInk),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .sizeIn(minHeight = 48.dp)
                ) {
                    Text("Wyzeruj zapisane postępy", fontWeight = FontWeight.SemiBold)
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
        }
    }
}
