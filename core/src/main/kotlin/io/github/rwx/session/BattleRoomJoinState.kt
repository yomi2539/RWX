package io.github.rwx.session

sealed interface BattleRoomJoinState {
    data object Idle : BattleRoomJoinState
    data object Connecting : BattleRoomJoinState
    data object AwaitingEngine : BattleRoomJoinState
    data object AwaitingRoom : BattleRoomJoinState
    data object Connected : BattleRoomJoinState
    data class Failed(val message: String) : BattleRoomJoinState
    data object Cancelled : BattleRoomJoinState
}
