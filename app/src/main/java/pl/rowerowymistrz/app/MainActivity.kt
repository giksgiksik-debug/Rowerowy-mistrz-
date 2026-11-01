package pl.rowerowymistrz.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import pl.rowerowymistrz.app.ui.home.HomeScreen
import pl.rowerowymistrz.app.ui.home.ModuleScreen
import pl.rowerowymistrz.app.ui.home.StudyModule
import pl.rowerowymistrz.app.ui.theme.RowerowyMistrzTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            RowerowyMistrzTheme {
                var selectedModuleId by rememberSaveable { mutableStateOf<String?>(null) }
                val selectedModule = StudyModule.entries.firstOrNull {
                    it.id == selectedModuleId
                }

                BackHandler(enabled = selectedModule != null) {
                    selectedModuleId = null
                }

                if (selectedModule == null) {
                    HomeScreen(
                        onSelectModule = { module -> selectedModuleId = module.id }
                    )
                } else {
                    ModuleScreen(
                        module = selectedModule,
                        onBack = { selectedModuleId = null }
                    )
                }
            }
        }
    }
}
