package xyz.myeoru.composeplayground.ui.experiments.sideeffect

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SideEffectScreen(
    viewModel: SideEffectViewModel = viewModel()
) {
    // 리컴포지션을 유발하기 위한 무의미한 상태값
    var triggerCount by remember { mutableIntStateOf(0) }
    // 위젯을 화면에 붙였다 뗐다 하기 위한 상태값
    var isWidgetVisible by remember { mutableStateOf(true) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("👀 생명주기 탐지기") },
                actions = {
                    IconButton(onClick = { viewModel.clearLogs() }) {
                        Icon(Icons.Default.Delete, contentDescription = "로그 삭제")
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. 컨트롤 패널
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("🕹 컨트롤 패널", fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Button(onClick = { triggerCount++ }) {
                            Text("⚡ 강제 리컴포지션 ($triggerCount)")
                        }

                        FilledTonalButton(onClick = { isWidgetVisible = !isWidgetVisible }) {
                            Text(if (isWidgetVisible) "❌ 위젯 제거" else "✅ 위젯 생성")
                        }
                    }
                    Text(
                        "왼쪽 버튼을 누르면 화면만 다시 그립니다.\n오른쪽 버튼은 컴포넌트를 아예 파괴/생성합니다.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }
            }

            // 2. 실험 대상 위젯 (이 녀석의 생명주기를 감시함)
            if (isWidgetVisible) {
                LifecycleTestWidget(
                    trigger = triggerCount,
                    log = { tag, msg -> viewModel.addLog(tag, msg) }
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .background(Color.LightGray, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("위젯이 제거됨 (Destroyed)", color = Color.DarkGray)
                }
            }

            // 3. 실시간 로그 콘솔
            LogConsole(viewModel.logs)
        }
    }
}

@Composable
fun LifecycleTestWidget(trigger: Int, log: (String, String) -> Unit) {
    // ⚠️ [Bad] 함수 본문에 직접 작성 -> 리컴포지션 될 때마다 실행됨
    log("BODY", "1. 본문 코드 실행됨 (Danger!)")

    // ✅ [Good] LaunchedEffect(Unit) -> 처음에 딱 한 번만 실행됨
    LaunchedEffect(Unit) {
        log("LAUNCHED", "2. 시작됨 (Enter Composition)")
        try {
            // 비동기 작업 시뮬레이션
            delay(1000)
            log("ASYNC", "비동기 작업 완료")
        } catch (e: Exception) {
            log("ASYNC", "비동기 작업 취소됨!")
        }
    }

    // ✅ [Good] LaunchedEffect(key) -> key가 변할 때만 실행됨
    LaunchedEffect(trigger) {
        if (trigger > 0) {
            log("TRIGGER", "3. Trigger 변경 감지: $trigger")
        }
    }

    // ✅ [Good] DisposableEffect -> 사라질 때 정리 작업 수행
    DisposableEffect(Unit) {
        onDispose {
            log("DISPOSE", "4. 종료됨 (Leave Composition) - 정리 작업 수행")
        }
    }

    // UI 그리기
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFFE3F2FD)),
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .border(2.dp, Color.Blue, RoundedCornerShape(12.dp))
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🧪 실험용 위젯", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Blue)
                Text("현재 Trigger 값: $trigger")
            }
        }
    }
}

@Composable
fun LogConsole(logs: List<LogItem>) {
    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF212121)),
        modifier = Modifier.fillMaxSize()
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text("🖥 시스템 로그", color = Color.White, fontWeight = FontWeight.Bold)
            HorizontalDivider(color = Color.Gray, modifier = Modifier.padding(vertical = 8.dp))

            LazyColumn(modifier = Modifier.fillMaxSize()) {
                items(logs) { log ->
                    Row(modifier = Modifier.padding(vertical = 2.dp)) {
                        Text(
                            log.time,
                            color = Color.Gray,
                            fontSize = 12.sp,
                            modifier = Modifier.width(80.dp)
                        )
                        Text(
                            "[${log.tag}]",
                            color = when (log.tag) {
                                "BODY" -> Color(0xFFFF8A80) // Red
                                "LAUNCHED" -> Color(0xFFB9F6CA) // Green
                                "DISPOSE" -> Color(0xFFFFFF8D) // Yellow
                                else -> Color.Cyan
                            },
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.width(90.dp)
                        )
                        Text(log.message, color = Color.White, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}