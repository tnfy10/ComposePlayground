package xyz.myeoru.composeplayground.ui.home

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import xyz.myeoru.composeplayground.navigation.Screen

// 실험 항목 데이터 모델
data class ExperimentItem(
    val title: String,
    val description: String,
    val route: Screen
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateTo: (Screen) -> Unit
) {
    // 여기에 실험 목록을 정의합니다
    val experiments = listOf(
        ExperimentItem("⚡ 클릭 광란 (Debounce)", "연타 클릭 시 API 호출 최적화 실험", Screen.DebounceTest),
        ExperimentItem("💾 DB 스트레스 (Room)", "빈번한 DB 업데이트 성능 비교", Screen.RoomStressTest),
        ExperimentItem("👀 리컴포지션 (SideEffect)", "불필요한 리렌더링 탐지 및 해결", Screen.SideEffectTest),
    )

    Scaffold(
        topBar = { TopAppBar(title = { Text("🚀 성능 최적화 실험실") }) }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(experiments) { item ->
                ExperimentCard(item, onNavigateTo)
            }
        }
    }
}

@Composable
fun ExperimentCard(item: ExperimentItem, onClick: (Screen) -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick(item.route) },
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(text = item.title, style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = item.description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}