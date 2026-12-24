package com.awd.teledrive.ui.screens.transfers

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import com.awd.teledrive.R
import com.awd.teledrive.core.utils.FileUtils
import com.awd.teledrive.data.model.TransferInfo
import com.awd.teledrive.ui.theme.TeledriveTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransfersScreen(
    onBack: () -> Unit,
    viewModel: TransfersViewModel = hiltViewModel()
) {
    val transfers by viewModel.transfers.collectAsState()
    val retryableSplitUploads by viewModel.retryableSplitUploads.collectAsState()

    TransfersContent(
        transfers = transfers.values.toList(),
        onBack = onBack,
        onCancelTransfer = viewModel::cancelTransfer,
        onRemoveTransfer = viewModel::removeTransfer,
        onClearCompleted = viewModel::clearCompleted,
        retryableSplitUploads = retryableSplitUploads,
        onRetrySplitUpload = viewModel::retrySplitUpload
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransfersContent(
    transfers: List<TransferInfo>,
    onBack: () -> Unit,
    onCancelTransfer: (String) -> Unit,
    onRemoveTransfer: (String) -> Unit,
    onClearCompleted: () -> Unit,
    retryableSplitUploads: Set<String> = emptySet(),
    onRetrySplitUpload: (String) -> Unit = {}
) {
    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.transfers)) },
                modifier = Modifier.statusBarsPadding(),
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.cancel))
                    }
                },
                actions = {
                    IconButton(onClick = onClearCompleted) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = stringResource(R.string.clear_selection))
                    }
                }
            )
        }
    ) { padding ->
        if (transfers.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = androidx.compose.ui.Alignment.Center) {
                Text(stringResource(R.string.no_results))
            }
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(padding)) {
                items(transfers, key = { it.remoteUniqueId }) { transfer ->
                    ListItem(
                        headlineContent = { Text(transfer.fileName) },
                        supportingContent = {
                            Column {
                                val sizeText = if (transfer.totalSize > 0) {
                                    "${FileUtils.formatSize(transfer.downloadedSize)} / ${FileUtils.formatSize(transfer.totalSize)}"
                                } else {
                                    FileUtils.formatSize(transfer.downloadedSize)
                                }
                                val statusText = when(transfer.status) {
                                    com.awd.teledrive.data.repository.TransferRepository.Status.QUEUED -> stringResource(R.string.status_queued)
                                    com.awd.teledrive.data.repository.TransferRepository.Status.DOWNLOADING -> stringResource(R.string.downloading_file, "")
                                    com.awd.teledrive.data.repository.TransferRepository.Status.UPLOADING -> stringResource(R.string.uploading_file, "")
                                    com.awd.teledrive.data.repository.TransferRepository.Status.COMPLETED -> stringResource(R.string.completed)
                                    com.awd.teledrive.data.repository.TransferRepository.Status.CANCELLED -> stringResource(R.string.cancel)
                                    else -> transfer.status
                                }
                                Text("$statusText - $sizeText (${(transfer.progress * 100).toInt()}%)")
                                LinearProgressIndicator(
                                    progress = { transfer.progress },
                                    modifier = Modifier.fillMaxWidth().padding(top = 4.dp)
                                )
                            }
                        },
                        leadingContent = {
                            Icon(
                                if (transfer.isDownload) Icons.Default.Download else Icons.Default.Upload,
                                contentDescription = null
                            )
                        },
                        trailingContent = {
                            val isTerminal = transfer.status == com.awd.teledrive.data.repository.TransferRepository.Status.COMPLETED || 
                                             transfer.status == com.awd.teledrive.data.repository.TransferRepository.Status.CANCELLED ||
                                             transfer.status.startsWith(com.awd.teledrive.data.repository.TransferRepository.Status.FAILED)
                            
                            if (!isTerminal) {
                                IconButton(onClick = { onCancelTransfer(transfer.remoteUniqueId) }) {
                                    Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cancel))
                                }
                            } else if (transfer.remoteUniqueId in retryableSplitUploads) {
                                // Failed large upload: retry reuses the
                                // already-sent parts.
                                androidx.compose.foundation.layout.Row {
                                    IconButton(onClick = { onRetrySplitUpload(transfer.remoteUniqueId) }) {
                                        Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.retry))
                                    }
                                    IconButton(onClick = { onRemoveTransfer(transfer.remoteUniqueId) }) {
                                        Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete), tint = MaterialTheme.colorScheme.outline)
                                    }
                                }
                            } else {
                                // Allow individual removal for finished/failed tasks
                                IconButton(onClick = { onRemoveTransfer(transfer.remoteUniqueId) }) {
                                    Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete), tint = MaterialTheme.colorScheme.outline)
                                }
                            }
                        }
                    )
                    HorizontalDivider()
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun TransfersPreview() {
    TeledriveTheme {
        TransfersContent(
            transfers = listOf(
                TransferInfo(1, "unique_id_1", "Large_Movie.mkv", 0.45f, true, "Transferring")
            ),
            onBack = {},
            onCancelTransfer = {},
            onRemoveTransfer = {},
            onClearCompleted = {}
        )
    }
}


