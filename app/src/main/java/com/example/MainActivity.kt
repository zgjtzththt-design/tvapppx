package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.TvViewModel
import com.example.ui.home.TvHomeScreen
import com.example.ui.player.TvPlayerScreen
import com.example.ui.theme.ArabicTvTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )
        setContent {
            ArabicTvTheme {
                CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                    val tvViewModel: TvViewModel = viewModel()
                    val uiState by tvViewModel.uiState.collectAsStateWithLifecycle()
                    val playingIndex by tvViewModel.playingChannelIndex.collectAsStateWithLifecycle()
                    val activeChannels = tvViewModel.activePlaybackList()

                    val currentChannel = playingIndex?.let { index ->
                        activeChannels.getOrNull(index)
                    }

                    if (currentChannel != null && playingIndex != null) {
                        TvPlayerScreen(
                            channel = currentChannel,
                            channelIndex = playingIndex!!,
                            totalChannels = activeChannels.size,
                            onNextChannel = tvViewModel::switchToNextChannel,
                            onPreviousChannel = tvViewModel::switchToPreviousChannel,
                            onBack = tvViewModel::closePlayer,
                        )
                    } else {
                        TvHomeScreen(
                            uiState = uiState,
                            onChannelSelected = tvViewModel::playChannel,
                            onCategorySelected = tvViewModel::selectCategory,
                            onSearchQueryChanged = tvViewModel::updateSearchQuery,
                            onRefresh = tvViewModel::loadChannels,
                        )
                    }
                }
            }
        }
    }
}
