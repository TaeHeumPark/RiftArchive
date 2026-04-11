package com.taeheum.riftarchive

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import com.taeheum.riftarchive.ui.RiftArchiveApp
import com.taeheum.riftarchive.ui.archive.ArchiveViewModel
import com.taeheum.riftarchive.ui.theme.RiftArchiveTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val application = application as RiftArchiveApplication
        setContent {
            RiftArchiveTheme {
                val archiveViewModel: ArchiveViewModel = viewModel(
                    factory = object : ViewModelProvider.Factory {
                        @Suppress("UNCHECKED_CAST")
                        override fun <T : ViewModel> create(modelClass: Class<T>): T =
                            ArchiveViewModel(
                                application.container.repository,
                                BuildConfig.DEFAULT_PLAYER_PUUID,
                            ) as T
                    },
                )
                RiftArchiveApp(archiveViewModel)
            }
        }
    }
}
