package com.mashbox.game.ui

import android.app.Activity
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.mashbox.game.logic.GameViewModel
import com.mashbox.game.logic.Screen
import com.mashbox.game.ui.screens.*

@Composable
fun AppRoot(vm: GameViewModel) {
    val screen = vm.screen
    BackHandler(enabled = screen != Screen.HOME) { vm.onBack() }

    // цвет иконок статус-бара: светлые на тёмных экранах
    val view = LocalView.current
    val dark = screen == Screen.OPENING || screen == Screen.REWARD
    SideEffect {
        (view.context as? Activity)?.window?.let { w ->
            val c = WindowCompat.getInsetsController(w, view)
            c.isAppearanceLightStatusBars = !dark
            c.isAppearanceLightNavigationBars = !dark
        }
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(Paper)) {
        val widthPx = with(LocalDensity.current) { maxWidth.toPx() }
        val welcomeOffset = remember { Animatable(0f) }
        val progress = (-welcomeOffset.value / widthPx).coerceIn(0f, 1f)
        val showWelcome = !vm.welcomeDone && screen == Screen.HOME

        androidx.compose.foundation.layout.Box(
            Modifier.fillMaxSize().graphicsLayer {
                val k = if (showWelcome) 0.92f + 0.08f * progress else 1f
                scaleX = k; scaleY = k
            }
        ) {
            AnimatedContent(
                targetState = screen,
                transitionSpec = { (fadeIn(tween(260)) + scaleIn(tween(260), initialScale = 0.96f)) togetherWith fadeOut(tween(160)) },
                label = "nav"
            ) { sc ->
                when (sc) {
                    Screen.HOME -> HomeScreen(vm)
                    Screen.INVENTORY -> InventoryScreen(vm)
                    Screen.EQUIP -> EquipmentScreen(vm)
                    Screen.PASS -> PassScreen(vm)
                    Screen.PROFILE -> ProfileScreen(vm)
                    Screen.SETTINGS -> SettingsScreen(vm)
                    Screen.OPENING -> OpeningScreen(vm)
                    Screen.REWARD -> RewardScreen(vm)
                }
            }
        }
        if (showWelcome) {
            WelcomeScreen(
                offset = welcomeOffset, widthPx = widthPx,
                onDone = { vm.welcomeDone = true },
                onSettings = { vm.go(Screen.SETTINGS) }
            )
        }
    }
}
