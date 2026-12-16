package com.antigravity.montagnedellafollia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.viewmodel.compose.viewModel
import com.antigravity.montagnedellafollia.ui.GameScreen
import com.antigravity.montagnedellafollia.ui.LobbyScreen
import com.antigravity.montagnedellafollia.ui.TableBoardScreen
import com.antigravity.montagnedellafollia.ui.theme.MontagneTheme
import com.antigravity.montagnedellafollia.viewmodel.GameViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MontagneTheme {
                val vm: GameViewModel = viewModel()
                val state by vm.gameState.collectAsState()
                val isCentralTable by vm.isCentralTable.collectAsState()
                when {
                    state == null -> LobbyScreen(vm)
                    isCentralTable -> TableBoardScreen(vm, state!!)
                    else -> GameScreen(vm, state!!)
                }
            }
        }
    }
}
