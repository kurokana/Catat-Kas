package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.local.ThemeMode
import com.example.ui.CatatKasRoot
import com.example.ui.CatatKasViewModel
import com.example.ui.theme.CatatKasTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val app = application as CatatKasApp

    setContent {
      val vm: CatatKasViewModel = viewModel(
        factory = CatatKasViewModel.Factory(app.container),
      )
      val uiState by vm.uiState.collectAsStateWithLifecycle()
      val useDark = when (uiState.preferences.themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
      }

      CatatKasTheme(darkTheme = useDark) {
        CatatKasRoot(viewModel = vm)
      }
    }
  }
}
