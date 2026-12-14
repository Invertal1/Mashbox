package com.mashbox.game

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import com.mashbox.game.audio.SoundFx
import com.mashbox.game.logic.GameViewModel
import com.mashbox.game.ui.AppRoot
import com.mashbox.game.ui.MashTheme

class MainActivity : ComponentActivity() {
    private val vm: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
        )
        SoundFx.init(this)
        val model = vm // создаём ViewModel после init звука
        setContent { MashTheme { AppRoot(model) } }
    }

    override fun onResume() { super.onResume(); SoundFx.resume() }
    override fun onPause() { super.onPause(); SoundFx.pause() }
}
