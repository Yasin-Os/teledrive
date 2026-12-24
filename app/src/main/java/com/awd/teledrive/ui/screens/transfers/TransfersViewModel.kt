package com.awd.teledrive.ui.screens.transfers

import androidx.lifecycle.ViewModel
import com.awd.teledrive.data.model.TransferInfo
import com.awd.teledrive.data.repository.DriveRepository
import com.awd.teledrive.data.repository.TransferRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.StateFlow
import javax.inject.Inject

@HiltViewModel
class TransfersViewModel @Inject constructor(
    private val transferRepository: TransferRepository,
    private val driveRepository: DriveRepository
) : ViewModel() {
    val transfers: StateFlow<Map<String, TransferInfo>> = transferRepository.transfers
    val retryableSplitUploads: StateFlow<Set<String>> = driveRepository.retryableSplitUploads

    fun retrySplitUpload(aggregateKey: String) {
        driveRepository.retrySplitUpload(aggregateKey)
    }

    fun cancelTransfer(uniqueId: String) {
        transferRepository.cancelTransfer(uniqueId)
    }

    fun removeTransfer(uniqueId: String) {
        transferRepository.removeTransfer(uniqueId)
    }

    fun clearCompleted() {
        transferRepository.clearCompleted()
    }
}
