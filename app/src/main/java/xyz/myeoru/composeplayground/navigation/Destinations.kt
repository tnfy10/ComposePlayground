package xyz.myeoru.composeplayground.navigation

import kotlinx.serialization.Serializable

// Type-Safe Navigation을 위해 Sealed Interface 사용
sealed interface Screen {
    @Serializable
    data object Home : Screen

    @Serializable
    data object DebounceTest : Screen

    @Serializable
    data object RoomStressTest : Screen

    @Serializable
    data object SideEffectTest : Screen
}