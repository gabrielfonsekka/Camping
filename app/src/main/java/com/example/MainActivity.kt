package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.game.CampingViewModel
import com.example.game.GamePhase
import com.example.ui.screens.CampingTableScreen
import com.example.ui.screens.LocalLanLobbyScreen
import com.example.ui.screens.RulesDialog
import com.example.ui.screens.StartMenuScreen
import com.example.ui.theme.CampingTheme

class MainActivity : ComponentActivity() {
    private val viewModel: CampingViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            CampingTheme {
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                val lanState by viewModel.lanState.collectAsStateWithLifecycle()

                when (state.phase) {
                    GamePhase.START_MENU -> {
                        StartMenuScreen(
                            selectedMode = state.mode,
                            quickTapPlay = state.quickTapPlay,
                            scoreP1 = state.scoreP1,
                            scoreP2 = state.scoreP2,
                            onSelectMode = viewModel::selectMode,
                            onToggleQuickTap = viewModel::setQuickTapPlay,
                            onStartGame = { viewModel.startGame(state.mode) },
                            onOpenRules = { viewModel.setRulesSheetVisible(true) },
                        )
                        if (state.showRulesSheet) {
                            RulesDialog(onDismiss = { viewModel.setRulesSheetVisible(false) })
                        }
                    }

                    GamePhase.LAN_LOBBY -> {
                        LocalLanLobbyScreen(
                            lanState = lanState,
                            disconnectNotice = state.lastBanner?.text?.takeIf { it.contains("desconectó") },
                            onBack = viewModel::leaveLanLobby,
                            onHostRoom = viewModel::hostLanRoom,
                            onDiscoverRooms = viewModel::discoverLanRooms,
                            onJoinRoom = viewModel::joinLanRoom,
                        )
                    }

                    else -> {
                        CampingTableScreen(
                            state = state,
                            onCardClick = viewModel::onCardClicked,
                            onCardLongClick = viewModel::onCardLongClicked,
                            onConfirmMultiDiscard = viewModel::confirmDiscardSelection,
                            onClearMultiDiscard = viewModel::clearDiscardSelection,
                            onClearSelection = viewModel::clearSelection,
                            onPlaySelected = { target -> viewModel.playSelectedCard(target) },
                            onPlayCardDirectly = { cardId, target -> viewModel.playCardDirectly(cardId, target) },
                            onDiscardCardDirectly = viewModel::discardCardDirectly,
                            onDiscardSelected = viewModel::discardSelectedCard,
                            onDrawClick = viewModel::drawIfPossible,
                            onPassTurn = viewModel::passTurn,
                            onToggleQuickTap = viewModel::setQuickTapPlay,
                            onHandoffReady = viewModel::confirmHandoffReady,
                            onOpenRules = { viewModel.setRulesSheetVisible(true) },
                            onCloseRules = { viewModel.setRulesSheetVisible(false) },
                            onOpenLog = { viewModel.setLogSheetVisible(true) },
                            onCloseLog = { viewModel.setLogSheetVisible(false) },
                            onRequestRestart = { viewModel.setRestartConfirmVisible(true) },
                            onConfirmRestart = viewModel::restartMatch,
                            onDismissRestart = { viewModel.setRestartConfirmVisible(false) },
                            onReturnMenu = viewModel::returnToMenu,
                        )
                    }
                }
            }
        }
    }
}
