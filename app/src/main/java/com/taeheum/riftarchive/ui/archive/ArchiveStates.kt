package com.taeheum.riftarchive.ui.archive

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun ArchiveStatus(state: ArchiveUiState) {
    when {
        state.isLoading -> CircularProgressIndicator()
        state.errorMessage != null -> Text(
            text = if (state.matches.isEmpty()) {
                state.errorMessage
            } else {
                "오프라인 저장 기록을 표시합니다: " + state.errorMessage
            },
            modifier = Modifier.fillMaxWidth().padding(12.dp),
        )
        state.matches.isEmpty() -> Column(
            modifier = Modifier.fillMaxWidth().padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("저장된 전적이 없습니다")
            Text("수집기를 실행한 뒤 새로고침해 주세요.")
        }
    }
}
