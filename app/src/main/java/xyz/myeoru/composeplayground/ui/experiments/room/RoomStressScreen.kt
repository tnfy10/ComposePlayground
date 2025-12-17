package xyz.myeoru.composeplayground.ui.experiments.room

import android.app.Application
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomStressScreen() {
    val context = LocalContext.current
    val viewModel: RoomStressViewModel = viewModel(
        factory = RoomStressViewModelFactory(context.applicationContext as Application)
    )

    // DB에 실제 저장된 값 (Flow 구독)
    val dbValueState by viewModel.dbValueFlow.collectAsState(initial = null)
    val realDbValue = dbValueState?.intensity ?: 0f

    Scaffold(
        topBar = { TopAppBar(title = { Text("💾 Room 스트레스 테스트") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(32.dp)
        ) {
            // 상태 모니터링 보드
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("📊 모니터링 (실제 DB 값)")
                    Spacer(modifier = Modifier.height(8.dp))
                    Text("DB 저장된 값: ${String.format("%.1f", realDbValue)}", fontSize = 20.sp)
                    Text("DB 쓰기 횟수: ${viewModel.updateCount}회", fontSize = 20.sp, color = Color.Red)

                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.reset() },
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text("리셋")
                    }
                }
            }

            // 😱 Bad Case 슬라이더
            Column {
                Text("😱 Bad: 움직일 때마다 저장 (I/O 폭발)", color = Color.Red)
                Slider(
                    value = viewModel.sliderValue,
                    onValueChange = { viewModel.onSliderChangeBad(it) },
                    valueRange = 0f..100f
                )
            }

            // 😎 Good Case 슬라이더
            Column {
                Text("😎 Good: 손 뗄 때 한 번만 저장", color = Color(0xFF2E7D32))
                Slider(
                    value = viewModel.sliderValue,
                    onValueChange = { viewModel.onSliderChangeGood(it) },
                    onValueChangeFinished = { viewModel.onSliderChangeFinished() },
                    valueRange = 0f..100f
                )
            }

            Text(
                text = "Tip: Bad 슬라이더를 빠르게 움직이면 'DB 쓰기 횟수'가 미친듯이 올라갑니다. 반면 Good 슬라이더는 아무리 움직여도 1번만 올라갑니다.",
                style = MaterialTheme.typography.bodySmall,
                color = Color.Gray
            )
        }
    }
}