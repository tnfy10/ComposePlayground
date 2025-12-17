package xyz.myeoru.composeplayground.ui.experiments.sideeffect

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class SideEffectViewModel : ViewModel() {

    // 화면에 뿌려줄 로그 리스트
    private val _logs = mutableStateListOf<LogItem>()
    val logs: List<LogItem> get() = _logs

    fun addLog(tag: String, message: String) {
        val time = SimpleDateFormat("HH:mm:ss.SSS", Locale.getDefault()).format(Date())
        _logs.add(0, LogItem(time, tag, message))

        if (_logs.size > 100) {
            _logs.removeAt(_logs.lastIndex)
        }
    }

    fun clearLogs() {
        _logs.clear()
    }
}

data class LogItem(val time: String, val tag: String, val message: String)