package xyz.myeoru.composeplayground.ui.experiments.debounce

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch

@OptIn(FlowPreview::class)
class DebounceViewModel: ViewModel() {
    // --- 😱 Bad Case: 최적화 없는 상태 ---
    var badClickCount by mutableIntStateOf(0)
        private set
    var badApiCallCount by mutableIntStateOf(0)
        private set

    // --- 😎 Good Case: Debounce 적용 ---
    var goodClickCount by mutableIntStateOf(0)
        private set
    var goodApiCallCount by mutableIntStateOf(0)
        private set

    // 이벤트를 흘려보낼 파이프라인 (Flow)
    private val _debounceClickFlow = MutableSharedFlow<Unit>()

    init {
        // Flow 파이프라인 설정
        _debounceClickFlow
            .debounce(500L) // 0.5초 동안 추가 입력이 없으면 통과
            .onEach {
                // 실제 API 호출 시뮬레이션
                goodApiCallCount++
            }
            .launchIn(viewModelScope) // ViewModel 생명주기에 맞춤
    }

    fun onBadClick() {
        badClickCount++
        // 클릭하자마자 무조건 호출 (서버가 힘들어해요 😭)
        badApiCallCount++
    }

    fun onGoodClick() {
        goodClickCount++
        // Flow에 이벤트만 던져주고, 처리는 debounce가 알아서 함
        viewModelScope.launch {
            _debounceClickFlow.emit(Unit)
        }
    }

    fun reset() {
        badClickCount = 0
        badApiCallCount = 0
        goodClickCount = 0
        goodApiCallCount = 0
    }
}