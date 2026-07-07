package com.yum.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.yum.app.ui.navigation.YumNavGraph
import com.yum.app.ui.theme.YumBackground
import com.yum.app.ui.theme.YumTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            YumTheme {
                Surface(modifier = Modifier.fillMaxSize(), color = YumBackground) {
                    YumNavGraph()
                }
            }
        }
    }
}
