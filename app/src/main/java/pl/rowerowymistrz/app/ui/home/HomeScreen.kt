package pl.rowerowymistrz.app.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val CanvasColor = Color(0xFFF5F7F1)
private val InkColor = Color(0xFF1D2B27)
private val MutedColor = Color(0xFF64716A)
private val ForestColor = Color(0xFF205C46)
private val ForestDarkColor = Color(0xFF123B30)
private val YellowColor = Color(0xFFFFD166)
private val GreenTint = Color(0xFFE2F0E6)
private val BlueTint = Color(0xFFE3F2F7)
private val YellowTint = Color(0xFFFFF1C9)

@Composable
fun HomeScreen(onSelectModule: (StudyModule) -> Unit) {
    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasColor)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        val isWide = maxWidth >= 620.dp
        val horizontalPadding = if (isWide) 28.dp else 20.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = horizontalPadding, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Header()

            WelcomeCard(
                modifier = Modifier.fillMaxWidth(),
                onStart = { onSelectModule(StudyModule.ROAD_SIGNS) }
            )

            ProgressCard()

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Wybierz swój trening",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = InkColor
                    )
                    Text(
                        text = "Małe kroki prowadzą do wielkich umiejętności.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MutedColor
                    )
                }

                if (isWide) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ModuleCard(
                            module = StudyModule.ROAD_SIGNS,
                            modifier = Modifier.weight(1f),
                            tint = GreenTint,
                            onClick = onSelectModule
                        )
                        ModuleCard(
                            module = StudyModule.INTERSECTIONS,
                            modifier = Modifier.weight(1f),
                            tint = BlueTint,
                            onClick = onSelectModule
                        )
                        ModuleCard(
                            module = StudyModule.PRACTICE_TEST,
                            modifier = Modifier.weight(1f),
                            tint = YellowTint,
                            onClick = onSelectModule
                        )
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        ModuleCard(
                            module = StudyModule.ROAD_SIGNS,
                            tint = GreenTint,
                            onClick = onSelectModule
                        )
                        ModuleCard(
                            module = StudyModule.INTERSECTIONS,
                            tint = BlueTint,
                            onClick = onSelectModule
                        )
                        ModuleCard(
                            module = StudyModule.PRACTICE_TEST,
                            tint = YellowTint,
                            onClick = onSelectModule
                        )
                    }
                }
            }

            Surface(
                color = Color(0xFFEAF0E9),
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(text = "💡", fontSize = 24.sp)
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Tutaj liczy się nauka",
                            fontWeight = FontWeight.SemiBold,
                            color = InkColor
                        )
                        Text(
                            text = "Ćwicz we własnym tempie. Postępy i zapisy lekcji pojawią się w kolejnych etapach rozwoju aplikacji.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MutedColor
                        )
                    }
                }
            }

            Text(
                text = "WERSJA ROBOCZA • 0.1.0",
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                color = MutedColor,
                style = MaterialTheme.typography.labelSmall,
                textAlign = TextAlign.Center,
                letterSpacing = 1.4.sp
            )
        }
    }
}

@Composable
private fun Header() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(ForestColor),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "🚲", fontSize = 25.sp)
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = "ROWEROWY",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 2.sp,
                color = MutedColor
            )
            Text(
                text = "MISTRZ",
                fontSize = 21.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.sp,
                color = InkColor
            )
        }

        Surface(color = Color.White, shape = RoundedCornerShape(50)) {
            Text(
                text = "START",
                modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                color = ForestColor,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
private fun WelcomeCard(
    modifier: Modifier = Modifier,
    onStart: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(28.dp))
            .background(ForestDarkColor)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 16.dp, end = 20.dp)
                .size(118.dp)
                .clip(CircleShape)
                .background(Color(0xFF255340))
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 44.dp, end = 48.dp)
                .size(60.dp)
                .clip(CircleShape)
                .background(Color(0xFF32654D))
        )

        Column(
            modifier = Modifier.padding(22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Surface(color = Color(0xFF2E5A46), shape = RoundedCornerShape(50)) {
                Text(
                    text = "🚴  TWOJA PRZYGODA ZACZYNA SIĘ TUTAJ",
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                    color = Color(0xFFD7F0DE),
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }

            Text(
                text = "Każda trasa\nzaczyna się od wiedzy.",
                modifier = Modifier.fillMaxWidth(0.88f),
                color = Color.White,
                fontSize = 30.sp,
                lineHeight = 35.sp,
                fontWeight = FontWeight.ExtraBold
            )

            Text(
                text = "Ucz się zasad ruchu drogowego, ćwicz spryt i przygotuj się do bezpiecznej jazdy na rowerze.",
                modifier = Modifier.fillMaxWidth(0.92f),
                color = Color(0xFFE0EBE3),
                style = MaterialTheme.typography.bodyMedium,
                lineHeight = 22.sp
            )

            Spacer(modifier = Modifier.height(2.dp))

            Button(
                onClick = onStart,
                colors = ButtonDefaults.buttonColors(
                    containerColor = YellowColor,
                    contentColor = InkColor
                ),
                shape = RoundedCornerShape(15.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Zacznij od znaków",
                    modifier = Modifier.padding(vertical = 5.dp),
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(text = "→", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun ProgressCard() {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color.White),
        shape = RoundedCornerShape(22.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .clip(RoundedCornerShape(17.dp))
                    .background(YellowTint),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "🧭", fontSize = 27.sp)
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "Twoja droga do karty",
                    color = InkColor,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Pierwsze lekcje czekają na Ciebie",
                    color = MutedColor,
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Surface(color = GreenTint, shape = RoundedCornerShape(10.dp)) {
                Text(
                    text = "START",
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                    color = ForestColor,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.5.sp
                )
            }
        }
    }
}

@Composable
private fun ModuleCard(
    module: StudyModule,
    modifier: Modifier = Modifier,
    tint: Color,
    onClick: (StudyModule) -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(role = Role.Button, onClickLabel = "Otwórz moduł") { onClick(module) },
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(17.dp))
                        .background(tint),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = module.emoji, fontSize = 27.sp)
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(text = "↗", color = MutedColor, fontSize = 22.sp)
            }

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text(
                    text = module.title,
                    color = InkColor,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = module.subtitle,
                    color = MutedColor,
                    style = MaterialTheme.typography.bodySmall,
                    lineHeight = 18.sp
                )
            }

            Text(
                text = when (module) {
                    StudyModule.ROAD_SIGNS -> "ZACZNIJ NAUKĘ"
                    StudyModule.INTERSECTIONS -> "POZNAJ MODUŁ"
                    StudyModule.PRACTICE_TEST -> "ZOBACZ TRENING"
                },
                color = ForestColor,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.7.sp
            )
        }
    }
}

@Composable
fun ModuleScreen(
    module: StudyModule,
    onBack: () -> Unit
) {
    when (module) {
        StudyModule.ROAD_SIGNS -> {
            RoadSignLearningScreen(onBack = onBack)
            return
        }
        StudyModule.INTERSECTIONS -> {
            IntersectionsScreen(onBack = onBack)
            return
        }
        StudyModule.PRACTICE_TEST -> {
            PracticeTestScreen(onBack = onBack)
            return
        }
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .background(CanvasColor)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        val horizontalPadding = if (maxWidth >= 620.dp) 32.dp else 20.dp

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = horizontalPadding, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Button(
                onClick = onBack,
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White,
                    contentColor = ForestColor
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text(text = "←  Wróć do startu", fontWeight = FontWeight.SemiBold)
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(RoundedCornerShape(22.dp))
                        .background(
                            when (module) {
                                StudyModule.ROAD_SIGNS -> GreenTint
                                StudyModule.INTERSECTIONS -> BlueTint
                                StudyModule.PRACTICE_TEST -> YellowTint
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = module.emoji, fontSize = 38.sp)
                }

                Text(
                    text = module.title,
                    color = InkColor,
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = module.subtitle,
                    color = MutedColor,
                    style = MaterialTheme.typography.bodyLarge,
                    lineHeight = 24.sp
                )
            }

            Surface(
                color = ForestDarkColor,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = module.status,
                        color = YellowColor,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                    Text(
                        text = if (module == StudyModule.ROAD_SIGNS) {
                            "Zbuduj pewność krok po kroku."
                        } else {
                            "Pracujemy nad tym modułem."
                        },
                        color = Color.White,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (module == StudyModule.ROAD_SIGNS) {
                            "To początek ścieżki nauki. Kolejne ekrany dodamy po sprawdzeniu treści i źródeł."
                        } else {
                            "Ten ekran pokazuje plan nauki. Pełne ćwiczenia pojawią się w kolejnych etapach."
                        },
                        color = Color(0xFFE0EBE3),
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 22.sp
                    )
                }
            }

            Text(
                text = "Co znajdziesz w module",
                color = InkColor,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            module.topics.forEachIndexed { index, topic ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color.White),
                    shape = RoundedCornerShape(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(GreenTint),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = (index + 1).toString(),
                                color = ForestColor,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(
                                text = topic.title,
                                color = InkColor,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = topic.description,
                                color = MutedColor,
                                style = MaterialTheme.typography.bodyMedium,
                                lineHeight = 21.sp
                            )
                        }
                    }
                }
            }

            Text(
                text = "Treści edukacyjne zostaną zweryfikowane przed dodaniem konkretnych pytań i odpowiedzi.",
                color = MutedColor,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(bottom = 12.dp)
            )
        }
    }
}
