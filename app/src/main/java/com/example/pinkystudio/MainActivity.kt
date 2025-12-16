package com.example.pinkystudio

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Surface
import androidx.navigation.compose.rememberNavController
import com.example.pinkystudio.navigation.AppNav
import com.example.pinkystudio.ui.theme.PinkyStudioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PinkyStudioTheme {
                Surface {
                    val navController = rememberNavController()
                    AppNav(navController = navController)
                }
            }
        }
    }
}
