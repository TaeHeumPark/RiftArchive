package com.taeheum.riftarchive.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun PlayerSettingsScreen(
    initialGameName: String,
    initialTagLine: String,
    onSave: (String, String) -> Unit,
    onBack: () -> Unit,
) {
    var gameName by remember { mutableStateOf(initialGameName) }
    var tagLine by remember { mutableStateOf(initialTagLine) }
    Column(
        modifier = Modifier.fillMaxSize().padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text("플레이어 설정")
        OutlinedTextField(
            value = gameName,
            onValueChange = { gameName = it },
            label = { Text("Riot 게임 이름") },
            modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
            value = tagLine,
            onValueChange = { tagLine = it },
            label = { Text("태그") },
            modifier = Modifier.fillMaxWidth(),
        )
        Button(
            onClick = { onSave(gameName.trim(), tagLine.trim()) },
            enabled = gameName.isNotBlank() && tagLine.isNotBlank(),
        ) { Text("저장") }
        Button(onClick = onBack) { Text("취소") }
    }
}
