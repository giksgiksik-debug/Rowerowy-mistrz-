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
import pl.rowerowymistrz.app.ui.garage.GarageScreen
import pl.rowerowymistrz.app.ui.garage.RewardDialog
import pl.rowerowymistrz.app.domain.progress.Part
import pl.rowerowymistrz.app.ui.home.HomeScreen
import pl.rowerowymistrz.app.ui.home.ModuleScreen
import pl.rowerowymistrz.app.ui.home.StudyModule
import pl.rowerowymistrz.app.ui.info.AppInfoScreen
import pl.rowerowymistrz.app.ui.theme.RowerowyMistrzTheme

internal fun needsWelcome(repository: SharedPreferencesProgressRepository, context: android.content.Context) =
    !repository.returning() && pl.rowerowymistrz.app.ui.home.LocalName(context).read().isEmpty()

internal class Shortcuts(val home: () -> Unit, val course: () -> Unit, val base: () -> Unit)
internal val LocalShortcuts = androidx.compose.runtime.staticCompositionLocalOf<Shortcuts> { error("Missing navigation") }

class MainActivity : ComponentActivity() {
    private val store: Store by lazy {
        if (BuildConfig.DEBUG && application is Store) application as Store else PlayStore(this)
    }

    override fun onResume() {
        super.onResume()
        store.refresh()
    }

    override fun onDestroy() {
        store.close()
        super.onDestroy()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        setTheme(R.style.Theme_RowerowyMistrz)
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            RowerowyMistrzTheme {
                LaunchHost(applicationContext, restored = savedInstanceState != null) { progressRepository, firstVisit ->
                val access by store.state.collectAsState()
                var parent by rememberSaveable { mutableStateOf(false) }
                androidx.compose.runtime.CompositionLocalProvider(LocalAccess provides access,
                    LocalParent provides { parent = true }) {
                val screens = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
                if (parent) Parent(store) { parent = false } else screens.SaveableStateProvider("training") {
                val progress by progressRepository.progress.collectAsState()

                var selectedModuleId by rememberSaveable { mutableStateOf<String?>(null) }
                val eligible = remember(progress) {
                    pl.rowerowymistrz.app.domain.progress.Diploma.earned(progress)
                }
                androidx.compose.runtime.LaunchedEffect(eligible) {
                    if (eligible != null && progress.diploma == null) progressRepository.issueDiploma()
                }
                var showProfile by rememberSaveable { mutableStateOf(false) }
                var showInfo by rememberSaveable { mutableStateOf(false) }
                var showGameCourse by rememberSaveable { mutableStateOf(false) }

                var showGarage by rememberSaveable { mutableStateOf(false) }
                var rewards by rememberSaveable { mutableStateOf(arrayListOf<String>()) }

                val selectedModule = StudyModule.entries.firstOrNull {
                    it.id == selectedModuleId
                }

                BackHandler(enabled = showGarage || showInfo || showGameCourse || selectedModule != null) {
                    when {
                        showInfo -> showInfo = false
                        showGameCourse -> showGameCourse = false
                        showGarage -> showGarage = false
                        else -> selectedModuleId = null
                    }
                }

                var welcome by rememberSaveable { mutableStateOf(firstVisit) }
                val routeState = androidx.compose.runtime.saveable.rememberSaveableStateHolder()
                if (!showGameCourse && selectedModule != StudyModule.ROAD_SIGNS) {
                    androidx.compose.runtime.SideEffect { routeState.removeState("route") }
                }
                androidx.compose.runtime.LaunchedEffect(welcome) {
                    if (!welcome) progressRepository.introduced()
                }
                fun home() {
                    selectedModuleId = null
                    showGameCourse = false
                    showGarage = false
                }
                val links = Shortcuts(::home, { home(); showGameCourse = true },
                    { home(); selectedModuleId = StudyModule.ROAD_SIGNS.id })
                androidx.compose.runtime.CompositionLocalProvider(LocalShortcuts provides links) {
                if (welcome) pl.rowerowymistrz.app.ui.home.Welcome {
                    progressRepository.introduced()
                    welcome = false
                } else when {
                    showProfile -> pl.rowerowymistrz.app.ui.home.ProfileScreen(progress, eligible) { showProfile = false }
                    showInfo -> {
                        AppInfoScreen(
                            progress = progress,
                            onResetProgress = { progressRepository.resetProgress() },
                            onBack = { showInfo = false }
                        )
                    }
                    showGameCourse -> routeState.SaveableStateProvider("route") {
                        GameCourseScreen(
                            progress = progress,
                            onMaster = progressRepository::master,
                            save = progressRepository::bookmark,
                            onStudyQuiz = { score, total, right, wrong ->
                                progressRepository.recordQuizResult("signs_quiz", score, total, right, wrong)
                            },
                            onStageCompleted = { stageId, stars ->
                                val before = progressRepository.progress.value.stageStars
                                progressRepository.recordStageResult(stageId, stars)
                                val after = progressRepository.progress.value.stageStars
                                rewards = Part.entries.filter { !it.earned(before) && it.earned(after) }
                                    .mapTo(arrayListOf()) { it.name }
                            },
                            onScenarioCompleted = { progressRepository.markScenarioCompleted(it) },
                            onBack = links.home
                        )
                    }
                    showGarage -> GarageScreen(progress, progressRepository::equip,
                        back = { showGarage = false }, course = { showGameCourse = true })
                    selectedModule == null -> {
                        HomeScreen(
                            progress = progress,
                            onSelectModule = { module -> selectedModuleId = module.id },
                            onOpenGarage = { showGarage = true },
                            onOpenGameCourse = { showGameCourse = true },
                            onOpenProfile = { showProfile = true },
                            onOpenInfo = { showInfo = true }
                        )
                    }
                    else -> {
                        ModuleScreen(
                            module = selectedModule,
                            progress = progress,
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
                if (rewards.isNotEmpty()) {
                    RewardDialog(Part.entries.filter { it.name in rewards }) { rewards = arrayListOf() }
                }
                }
                }
                }
            }
        }
    }
}
