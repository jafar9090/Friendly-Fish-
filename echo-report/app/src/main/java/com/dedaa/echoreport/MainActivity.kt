package com.dedaa.echoreport

import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import com.dedaa.echoreport.ui.EchoViewModel
import com.dedaa.echoreport.ui.screens.ArchiveScreen
import com.dedaa.echoreport.ui.screens.EditorScreen
import com.dedaa.echoreport.ui.screens.LockScreen
import com.dedaa.echoreport.ui.screens.SettingsScreen
import com.dedaa.echoreport.ui.theme.EchoReportTheme

private enum class Screen { EDITOR, LOCK, ARCHIVE, SETTINGS }

class MainActivity : FragmentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            EchoReportTheme {
                // The whole interface is Arabic, so the layout mirrors right to left.
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    EchoApp()
                }
            }
        }
    }
}

@Composable
private fun EchoApp() {
    val vm: EchoViewModel = viewModel()
    var screen by remember { mutableStateOf(Screen.EDITOR) }

    BackHandler(enabled = screen != Screen.EDITOR) { screen = Screen.EDITOR }

    when (screen) {
        Screen.EDITOR -> EditorScreen(
            vm = vm,
            onOpenArchive = {
                screen = if (vm.archiveUnlocked) Screen.ARCHIVE else Screen.LOCK
            },
            onOpenSettings = { screen = Screen.SETTINGS },
        )

        Screen.LOCK -> LockScreen(
            pinManager = vm.pin,
            onUnlocked = {
                vm.archiveUnlocked = true
                screen = Screen.ARCHIVE
            },
            onCancel = { screen = Screen.EDITOR },
        )

        Screen.ARCHIVE -> ArchiveScreen(
            vm = vm,
            onBack = { screen = Screen.EDITOR },
            onOpenReport = { saved ->
                vm.openFromArchive(saved)
                screen = Screen.EDITOR
            },
        )

        Screen.SETTINGS -> SettingsScreen(
            vm = vm,
            onBack = { screen = Screen.EDITOR },
        )
    }
}
