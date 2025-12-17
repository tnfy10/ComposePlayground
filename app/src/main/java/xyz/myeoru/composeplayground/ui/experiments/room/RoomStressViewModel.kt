package xyz.myeoru.composeplayground.ui.experiments.room

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import xyz.myeoru.composeplayground.data.local.AppDatabase
import xyz.myeoru.composeplayground.data.local.StressEntity

class RoomStressViewModel(application: Application) : AndroidViewModel(application) {

    private val dao = AppDatabase.getDatabase(application).stressDao()

    // 슬라이더 UI 상태 (즉각적인 UI 반응을 위해 필요)
    var sliderValue by mutableFloatStateOf(0f)
        private set

    // DB 업데이트 횟수 카운터
    var updateCount by mutableIntStateOf(0)
        private set

    // DB에 실제로 저장된 값을 관찰 (Room -> Flow -> UI)
    val dbValueFlow = dao.getIntensityFlow()

    // 😱 Bad Case: 값이 바뀔 때마다 무조건 DB 업데이트
    fun onSliderChangeBad(newValue: Float) {
        sliderValue = newValue
        updateCount++

        viewModelScope.launch(Dispatchers.IO) {
            // 슬라이더를 드래그하는 1초 동안 수십 번 호출됨
            dao.updateIntensity(StressEntity(intensity = newValue))
        }
    }

    // 😎 Good Case: UI만 업데이트하고, DB 저장은 나중에(onFinished)
    fun onSliderChangeGood(newValue: Float) {
        sliderValue = newValue
        // DB 호출 안 함! UI만 빠릿하게 갱신
    }

    // 드래그가 끝났을 때 딱 한 번 호출
    fun onSliderChangeFinished() {
        updateCount++
        viewModelScope.launch(Dispatchers.IO) {
            dao.updateIntensity(StressEntity(intensity = sliderValue))
        }
    }

    fun reset() {
        sliderValue = 0f
        updateCount = 0
        viewModelScope.launch(Dispatchers.IO) {
            dao.clear()
            dao.updateIntensity(StressEntity(intensity = 0f))
        }
    }
}

// ViewModel Factory (Application Context를 넘겨주기 위함)
class RoomStressViewModelFactory(private val application: Application) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RoomStressViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RoomStressViewModel(application) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}