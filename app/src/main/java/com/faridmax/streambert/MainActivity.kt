package com.faridmax.streambert

import android.app.Application
import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.faridmax.streambert.data.Graph
import com.faridmax.streambert.ui.StreambertNav
import com.faridmax.streambert.ui.StreambertTheme

class StreambertApp : Application() {
    override fun onCreate() {
        super.onCreate()
        Graph.init(this)
    }
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
        )
        setContent {
            StreambertTheme {
                StreambertNav()
            }
        }
    }
}
