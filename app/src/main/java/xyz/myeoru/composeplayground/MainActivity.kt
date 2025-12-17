package xyz.myeoru.composeplayground

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import xyz.myeoru.composeplayground.navigation.Screen
import xyz.myeoru.composeplayground.ui.experiments.debounce.DebounceScreen
import xyz.myeoru.composeplayground.ui.experiments.room.RoomStressScreen
import xyz.myeoru.composeplayground.ui.experiments.sideeffect.SideEffectScreen
import xyz.myeoru.composeplayground.ui.home.HomeScreen
import xyz.myeoru.composeplayground.ui.theme.ComposePlaygroundTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            ComposePlaygroundTheme {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = Screen.Home
                ) {
                    // 1. 홈 화면
                    composable<Screen.Home> {
                        HomeScreen(onNavigateTo = { screen -> navController.navigate(screen) })
                    }

                    // 2. 각 실험 화면 (아직 내용은 비어있음)
                    composable<Screen.DebounceTest> {
                        DebounceScreen()
                    }
                    composable<Screen.RoomStressTest> {
                        RoomStressScreen()
                    }
                    composable<Screen.SideEffectTest> {
                        SideEffectScreen()
                    }
                }
            }
        }
    }
}