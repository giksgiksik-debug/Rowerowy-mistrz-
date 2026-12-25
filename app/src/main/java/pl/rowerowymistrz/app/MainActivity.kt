package pl.rowerowymistrz.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import pl.rowerowymistrz.app.domain.progress.SharedPreferencesProgressRepository
import pl.rowerowymistrz.app.ui.course.GameCourseScreen
import pl.rowerowymistrz.app.ui.home.HomeScreen
import pl.rowerowymistrz.app.ui.home.ModuleScreen
import pl.rowerowymistrz.app.ui.home.StudyModule
import pl.rowerowymistrz.app.ui.info.AppInfoScreen
import pl.rowerowymistrz.app.ui.theme.RowerowyMistrzTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            RowerowyMistrzTheme {
                val progressRepository = remember { SharedPreferencesProgressRepository(applicationContext) }
                val progress by progressRepository.progress.collectAsState()

                var selectedModuleId by rememberSaveable { mutableStateOf<String?>(null) }
                var showInfo by rememberSaveable { mutableStateOf(false) }
                var showGameCourse by rememberSaveable { mutableStateOf(false) }

                val selectedModule = StudyModule.entries.firstOrNull {
                    it.id == selectedModuleId
                }

                BackHandler(enabled = showInfo || showGameCourse || selectedModule != null) {
                    when {
                        showInfo -> showInfo = false
                        showGameCourse -> showGameCourse = false
                        else -> selectedModuleId = null
                    }
                }

                when {
                    showInfo -> {
                        AppInfoScreen(
                            progress = progress,
                            onResetProgress = { progressRepository.resetProgress() },
                            onBack = { showInfo = false }
                        )
                    }
                    showGameCourse -> {
                        GameCourseScreen(
                            progress = progress,
                            onStageCompleted = { stageId, stars ->
                                progressRepository.recordStageResult(stageId, stars)
                            },
                            onScenarioCompleted = { progressRepository.markScenarioCompleted(it) },
                            onBack = { showGameCourse = false }
                        )
                    }
                    selectedModule == null -> {
                        HomeScreen(
                            progress = progress,
                            onSelectModule = { module -> selectedModuleId = module.id },
                            onOpenGameCourse = { showGameCourse = true },
                            onOpenInfo = { showInfo = true }
                        )
                    }
                    else -> {
                        ModuleScreen(
                            module = selectedModule,
                            progress = progress,
                            onToggleLessonCompleted = { progressRepository.toggleLessonCompleted(it) },
                            onToggleSignLearned = { progressRepository.toggleSignLearned(it) },
                            onScenarioCompleted = { progressRepository.markScenarioCompleted(it) },
                            onTestCompleted = { modeId, score, total, correctIds, missedIds ->
                                progressRepository.recordQuizResult(
                                    modeId = modeId,
                                    score = score,
                                    total = total,
                                    correctlyAnsweredIds = correctIds,
                                    missedIds = missedIds
                                )
                            },
                            onBack = { selectedModuleId = null }
                        )
                    }
                }
            }
        }
    }
}
