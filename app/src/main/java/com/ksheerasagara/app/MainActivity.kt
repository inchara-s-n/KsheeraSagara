package com.ksheerasagara.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import com.ksheerasagara.app.ui.navigation.KsheeraNavGraph
import com.ksheerasagara.app.ui.theme.KsheeraTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            KsheeraTheme {
                Surface {
                    KsheeraNavGraph()
                }
            }
        }
    }
}
