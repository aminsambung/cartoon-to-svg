package com.replica.island

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun IslandOverlay(stateFlow: kotlinx.coroutines.flow.StateFlow<IslandState>) {
    val state by stateFlow.collectAsStateWithLifecycle()
    val (w, h, r) = when (state) {
        IslandState.Idle -> Triple(120.dp, 34.dp, 17.dp)
        is IslandState.Compact -> Triple(200.dp, 40.dp, 20.dp)
        else -> Triple(360.dp, 96.dp, 28.dp)
    }
    val aw by animateDpAsState(w, spring(500f, 0.75f), label = "w")
    val ah by animateDpAsState(h, spring(500f, 0.75f), label = "h")
    val ar by animateDpAsState(r, spring(500f, 0.75f), label = "r")

    Box(
        Modifier
            .width(aw).height(ah)
            .clip(RoundedCornerShape(ar))
            .background(Color(0xFF0A0A0C))
            .border(1.dp, Color(0xFF2C2C2E), RoundedCornerShape(ar)),
        contentAlignment = Alignment.Center
    ) {
        AnimatedContent(targetState = state, label = "content") { s ->
            when (s) {
                IslandState.Idle -> Box(
                    Modifier.size(8.dp).background(Color.Black, RoundedCornerShape(50))
                )
                is IslandState.Compact -> Row(
                    Modifier.padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(s.icon, fontSize = 13.sp)
                    Text(s.label, color = Color.White, fontSize = 12.sp)
                }
                is IslandState.Media -> MediaRow(s)
                is IslandState.Notif -> NotifRow(s)
                is IslandState.Timer -> TimerRow(s)
                is IslandState.Charging -> ChargingRow(s)
            }
        }
    }
}

@Composable
private fun MediaRow(m: IslandState.Media) {
    Row(Modifier.fillMaxSize().padding(12.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(56.dp).clip(RoundedCornerShape(12.dp))
            .background(Color(0xFF5B8DEF)))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(m.title, color = Color.White, fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text(m.artist, color = Color(0xFF8E8E93), fontSize = 11.sp, maxLines = 1)
        }
        Icon(Icons.Default.SkipPrevious, null, tint = Color.White,
            modifier = Modifier.padding(6.dp).clickable { })
        Icon(if (m.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
            null, tint = Color.White,
            modifier = Modifier.padding(6.dp).clickable { })
        Icon(Icons.Default.SkipNext, null, tint = Color.White,
            modifier = Modifier.padding(6.dp).clickable { })
    }
}

@Composable
private fun NotifRow(n: IslandState.Notif) {
    Row(Modifier.fillMaxSize().padding(14.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(36.dp).clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF5B8DEF)))
        Spacer(Modifier.width(12.dp))
        Column {
            Text(n.appLabel, color = Color(0xFF8E8E93), fontSize = 10.sp)
            Text(n.title, color = Color.White, fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold, maxLines = 1)
            Text(n.text, color = Color(0xFFAEAEB2), fontSize = 11.sp, maxLines = 1)
        }
    }
}

@Composable
private fun TimerRow(t: IslandState.Timer) {
    val sec = t.remainingMs / 1000
    val color = if (sec <= 10) Color(0xFFFF453A) else Color.White
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            "%02d:%02d".format(sec / 60, sec % 60),
            color = color, fontSize = 22.sp, fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ChargingRow(c: IslandState.Charging) {
    Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center) {
        Icon(Icons.Default.BatteryChargingFull, null, tint = Color(0xFF34C759))
        Spacer(Modifier.width(8.dp))
        Text("${c.percent}%", color = Color(0xFF34C759), fontSize = 18.sp,
            fontWeight = FontWeight.Bold)
    }
}
