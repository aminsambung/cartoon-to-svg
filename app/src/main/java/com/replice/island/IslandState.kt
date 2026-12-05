package com.replica.island

sealed class IslandState {
    object Idle : IslandState()
    data class Compact(val icon: String, val label: String) : IslandState()
    data class Media(
        val title: String,
        val artist: String,
        val isPlaying: Boolean,
        val packageName: String
    ) : IslandState()
    data class Notif(val appLabel: String, val title: String, val text: String) : IslandState()
    data class Timer(val remainingMs: Long) : IslandState()
    data class Charging(val percent: Int) : IslandState()
}
