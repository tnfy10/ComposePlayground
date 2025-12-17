package xyz.myeoru.composeplayground.ui.experiments.debounce

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DebounceScreen(
    viewModel: DebounceViewModel = viewModel()
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("⚡ 디바운스 실험실") },
                actions = {
                    IconButton(onClick = { viewModel.reset() }) {
                        Icon(Icons.Default.Refresh, contentDescription = "초기화")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // 설명 텍스트
            Text("버튼을 미친듯이 연타해보세요! 👇", fontSize = 16.sp)

            // 😱 Bad Case
            ExperimentCard(
                title = "😱 최적화 전 (Bad)",
                color = Color(0xFFFFEBEE), // 연한 빨강
                clickCount = viewModel.badClickCount,
                apiCount = viewModel.badApiCallCount,
                onClick = { viewModel.onBadClick() }
            )

            // 😎 Good Case
            ExperimentCard(
                title = "😎 최적화 후 (Debounce 0.5s)",
                color = Color(0xFFE8F5E9), // 연한 초록
                clickCount = viewModel.goodClickCount,
                apiCount = viewModel.goodApiCallCount,
                onClick = { viewModel.onGoodClick() }
            )
        }
    }
}

@Composable
fun ExperimentCard(
    title: String,
    color: Color,
    clickCount: Int,
    apiCount: Int,
    onClick: () -> Unit
) {
    Card(
        colors = CardDefaults.cardColors(containerColor = color),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 20.sp)
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                StatItem("👆 클릭 횟수", clickCount.toString())
                StatItem("📡 API 호출", apiCount.toString(), isDanger = apiCount > 10)
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(onClick = onClick) {
                Text("연타하세요!!! 🔥")
            }
        }
    }
}

@Composable
fun StatItem(label: String, value: String, isDanger: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, fontSize = 14.sp, color = Color.Gray)
        Text(
            value,
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = if (isDanger) Color.Red else Color.Black
        )
    }
}