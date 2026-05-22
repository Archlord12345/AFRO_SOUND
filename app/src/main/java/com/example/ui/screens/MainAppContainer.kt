package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.*
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.viewmodel.MusicViewModel

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun MainAppContainer(
    modifier: Modifier = Modifier,
    viewModel: MusicViewModel = viewModel()
) {
    val isArtistMode by viewModel.isArtistMode.collectAsState()
    var isPlayerExpanded by remember { mutableStateOf(false) }

    // Custom back-handler: if the player is expanded, collapse it first upon system back keys!
    BackHandler(enabled = isPlayerExpanded) {
        isPlayerExpanded = false
    }

    Box(modifier = modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = isArtistMode,
            transitionSpec = {
                // Beautiful horizontal slide between standard listener mode and creator suite
                if (targetState) {
                    slideInHorizontally { width -> width } + fadeIn() togetherWith
                            slideOutHorizontally { width -> -width } + fadeOut()
                } else {
                    slideInHorizontally { width -> -width } + fadeIn() togetherWith
                            slideOutHorizontally { width -> width } + fadeOut()
                }.using(SizeTransform(clip = false))
            },
            label = "mode_switch"
        ) { artistProfileEnabled ->
            if (artistProfileEnabled) {
                // If in artist professional dashboard:
                // Handle system back click to return to music player list safely
                BackHandler {
                    viewModel.setArtistMode(false)
                }

                ArtistScreen(viewModel = viewModel)
            } else {
                // Standard listener client stream view:
                ListenerScreen(
                    viewModel = viewModel,
                    onOpenPlayer = { isPlayerExpanded = true }
                )
            }
        }

        // Full Screen Immersive Player Overlay
        AnimatedVisibility(
            visible = isPlayerExpanded,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            PlayerScreen(
                viewModel = viewModel,
                onCollapse = { isPlayerExpanded = false }
            )
        }
    }
}
