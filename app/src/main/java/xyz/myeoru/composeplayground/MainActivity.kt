package xyz.myeoru.composeplayground

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import xyz.myeoru.composeplayground.navigation.Screen
import xyz.myeoru.composeplayground.ui.experiments.debounce.DebounceScreen
import xyz.myeoru.composeplayground.ui.experiments.room.RoomStressScreen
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
                    startDestination = Screen.Home,
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.background)
                        .fillMaxSize()
                        .systemBarsPadding()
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
                        PlaceholderScreen("SideEffect 테스트 준비 중 🚧")
                    }
                }
            }
        }
    }
}

// 임시 화면 (나중에 실제 실험 코드로 대체)
@Composable
fun PlaceholderScreen(text: String) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(text)
    }
}