package com.awd.teledrive.ui.screens.home

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.net.Uri
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import android.widget.Toast
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Article
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.automirrored.filled.Sort
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Android
import androidx.compose.material.icons.filled.Apps
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.CloudQueue
import androidx.compose.material.icons.filled.CreateNewFolder
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.DriveFileMove
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.FolderZip
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircleFilled
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material.icons.filled.VideoFile
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Movie
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedCard
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import coil.compose.AsyncImage
import coil.request.ImageRequest
import coil.size.Size
import com.awd.teledrive.R
import com.awd.teledrive.core.ConnectivityObserver
import com.awd.teledrive.core.FileSharingHelper
import com.awd.teledrive.core.utils.FileUtils
import com.awd.teledrive.data.model.TransferInfo
import com.awd.teledrive.data.repository.SearchDateFilter
import com.awd.teledrive.data.repository.SearchScope
import com.awd.teledrive.data.repository.SearchSizeFilter
import com.awd.teledrive.data.repository.SearchTypeFilter
import com.awd.teledrive.data.repository.TransferRepository
import com.awd.teledrive.domain.model.DriveItem
import com.awd.teledrive.ui.components.DriveItemMenu
import com.awd.teledrive.ui.components.getFileIconAndColor
import com.awd.teledrive.ui.theme.AccentCyan
import com.awd.teledrive.ui.theme.CloudAnalysisIndigo
import com.awd.teledrive.ui.theme.FileTypeApk
import com.awd.teledrive.ui.theme.FileTypeArchive
import com.awd.teledrive.ui.theme.FileTypeAudio
import com.awd.teledrive.ui.theme.FileTypeImage
import com.awd.teledrive.ui.theme.FileTypeText
import com.awd.teledrive.ui.theme.FileTypeVideo
import com.awd.teledrive.ui.theme.SafeFolderBlue
import com.awd.teledrive.ui.theme.StarredGold
import com.awd.teledrive.ui.theme.TelegramCloudCyan
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.drinkless.tdlib.TdApi
import java.io.File
import java.io.FileOutputStream
import kotlin.time.Duration.Companion.seconds

private fun isMediaStreamOrImage(file: DriveItem.File): Boolean {
    return file.mimeType.startsWith("video/") ||
           file.mimeType.startsWith("audio/") ||
           file.mimeType.startsWith("image/")
}

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun HomeScreen(
    onNavigateToTransfers: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateToStarred: () -> Unit = {},
    onNavigateToSafeFolder: () -> Unit = {},
    onNavigateToCloudAnalysis: () -> Unit = {},
    onNavigateToPreview: (DriveItem.File) -> Unit,
    viewModel: HomeViewModel = hiltViewModel()
) {
    // P1-12: এখানে আর collect করা হয় না — StateFlow গুলো নিচে HomeContent ও
    // সাব-কম্পোজেবলে পাঠানো হয়, প্রতিটি state সেখানেই collect হয় যেখানে সেটা লাগে।
    // বিশেষ করে transfers (প্রোগ্রেস টিক) আর পুরো স্ক্রিনকে recompose করায় না।
    HomeContent(
        itemsFlow = viewModel.items,
        allCloudFilesFlow = viewModel.allCloudFiles,
        virtualFoldersFlow = viewModel.virtualFolders,
        recentFilesFlow = viewModel.recentFiles,
        transfersFlow = viewModel.transfers,
        totalStorageUsedFlow = viewModel.totalStorageUsed,
        searchQueryFlow = viewModel.searchQuery,
        contentMatchedIdsFlow = viewModel.contentMatchedIds,
        recentSearchesFlow = viewModel.recentSearches,
        searchTypeFilterFlow = viewModel.searchTypeFilter,
        searchSizeFilterFlow = viewModel.searchSizeFilter,
        searchDateFilterFlow = viewModel.searchDateFilter,
        searchScopeFlow = viewModel.searchScope,
        sortOrderFlow = viewModel.sortOrder,
        filterTypeFlow = viewModel.filterType,
        customCategoryFlow = viewModel.customCategory,
        selectedCategoryFolderIdFlow = viewModel.selectedCategoryFolderId,
        isRefreshingFlow = viewModel.isRefreshing,
        isInitialLoadingFlow = viewModel.isInitialLoading,
        currentFolderIdFlow = viewModel.currentFolderId,
        currentVirtualFolderIdFlow = viewModel.currentVirtualFolderId,
        currentFolderNameFlow = viewModel.currentFolderName,
        isGridViewFlow = viewModel.isGridView,
        connectivityStatusFlow = viewModel.connectivityStatus,
        onNavigateToStarred = onNavigateToStarred,
        onNavigateToSafeFolder = onNavigateToSafeFolder,
        onNavigateToCloudAnalysis = onNavigateToCloudAnalysis,
        onNavigateToPreview = { file ->
            viewModel.recordFileOpened(file.id)
            onNavigateToPreview(file)
        },
        onRemoveFromRecents = viewModel::removeFromRecents,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        onSearchSubmit = viewModel::saveRecentSearch,
        onDeleteRecentSearch = viewModel::deleteRecentSearch,
        onSetSearchTypeFilter = viewModel::setSearchTypeFilter,
        onSetSearchSizeFilter = viewModel::setSearchSizeFilter,
        onSetSearchDateFilter = viewModel::setSearchDateFilter,
        onSetSearchScope = viewModel::setSearchScope,
        onClearSearchFilters = viewModel::clearSearchFilters,
        onToggleViewMode = viewModel::toggleViewMode,
        onSetSortOrder = viewModel::setSortOrder,
        onSetFilterType = viewModel::setFilterType,
        onSetCustomCategory = viewModel::setCustomCategory,
        onSetSelectedCategoryFolder = viewModel::setSelectedCategoryFolder,
        onCreateFolder = viewModel::createFolder,
        onUploadFile = viewModel::uploadFile,
        onUploadLargeFile = viewModel::uploadLargeFile,
        retryableSplitUploadsFlow = viewModel.retryableSplitUploads,
        onRetrySplitUpload = viewModel::retrySplitUpload,
        onDeleteItems = viewModel::deleteItems,
        onDownloadFile = viewModel::downloadFile,
        onDownloadFolderContents = viewModel::downloadFolderContents,
        onToggleStarred = viewModel::toggleStarred,
        onNavigateToFolder = { chatId, vId, name -> viewModel.navigateToFolder(chatId, vId, name) },
        onNavigateBack = viewModel::navigateBack,
        onRefresh = viewModel::fetchItems,
        onRenameItem = viewModel::renameItem,
        onPauseTransfer = viewModel::pauseTransfer,
        onResumeTransfer = viewModel::resumeTransfer,
        onCancelTransfer = viewModel::cancelTransfer,
        onClearCompletedTransfers = viewModel::clearCompletedTransfers,
        onSaveAsPhone = viewModel::saveAsPhone,
        onMoveItemsToVirtualFolder = viewModel::moveItemsToVirtualFolder,
        onGetInviteLink = viewModel::getFolderInviteLink,
        onGetMembers = viewModel::getFolderMembers,
        onShareFile = viewModel::shareFileToPhone
    )
}

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun HomeContent(
    itemsFlow: StateFlow<List<DriveItem>>,
    allCloudFilesFlow: StateFlow<List<DriveItem.File>>,
    virtualFoldersFlow: StateFlow<List<DriveItem.Folder>>,
    recentFilesFlow: StateFlow<List<DriveItem.File>>,
    transfersFlow: StateFlow<Map<String, TransferInfo>>,
    totalStorageUsedFlow: StateFlow<Long>,
    searchQueryFlow: StateFlow<String>,
    contentMatchedIdsFlow: StateFlow<Set<Long>>,
    recentSearchesFlow: StateFlow<List<String>>,
    searchTypeFilterFlow: StateFlow<SearchTypeFilter>,
    searchSizeFilterFlow: StateFlow<SearchSizeFilter>,
    searchDateFilterFlow: StateFlow<SearchDateFilter>,
    searchScopeFlow: StateFlow<SearchScope>,
    sortOrderFlow: StateFlow<SortOrder>,
    filterTypeFlow: StateFlow<FilterType>,
    customCategoryFlow: StateFlow<CustomCategory>,
    selectedCategoryFolderIdFlow: StateFlow<String>,
    isRefreshingFlow: StateFlow<Boolean>,
    // P1-12: বর্তমানে এই স্ক্রিনে ব্যবহৃত হয় না, তবে API সামঞ্জস্যের জন্য রাখা হয়েছে
    @Suppress("UNUSED_PARAMETER") isInitialLoadingFlow: StateFlow<Boolean>,
    currentFolderIdFlow: StateFlow<Long?>,
    currentVirtualFolderIdFlow: StateFlow<String>,
    currentFolderNameFlow: StateFlow<String?>,
    isGridViewFlow: StateFlow<Boolean>,
    connectivityStatusFlow: StateFlow<ConnectivityObserver.Status>,
    onNavigateToStarred: () -> Unit = {},
    onNavigateToSafeFolder: () -> Unit = {},
    onNavigateToCloudAnalysis: () -> Unit = {},
    onNavigateToPreview: (DriveItem.File) -> Unit,
    onRemoveFromRecents: (Long) -> Unit = {},
    onSearchQueryChange: (String) -> Unit,
    onSearchSubmit: (String) -> Unit = {},
    onDeleteRecentSearch: (String) -> Unit = {},
    onSetSearchTypeFilter: (SearchTypeFilter) -> Unit = {},
    onSetSearchSizeFilter: (SearchSizeFilter) -> Unit = {},
    onSetSearchDateFilter: (SearchDateFilter) -> Unit = {},
    onSetSearchScope: (SearchScope) -> Unit = {},
    onClearSearchFilters: () -> Unit = {},
    onToggleViewMode: () -> Unit,
    onSetSortOrder: (SortOrder) -> Unit,
    onSetFilterType: (FilterType) -> Unit,
    onSetCustomCategory: (CustomCategory) -> Unit = {},
    onSetSelectedCategoryFolder: (String) -> Unit = {},
    onCreateFolder: (String, Boolean, Boolean) -> Unit,
    onUploadFile: (String, String) -> Unit,
    onUploadLargeFile: (Uri, String, Long) -> Unit = { _, _, _ -> },
    retryableSplitUploadsFlow: StateFlow<Set<String>> = kotlinx.coroutines.flow.MutableStateFlow(emptySet()),
    onRetrySplitUpload: (String) -> Unit = {},
    onDeleteItems: (List<DriveItem>) -> Unit,
    onDownloadFile: (Long, Long, String) -> Unit,
    onDownloadFolderContents: (DriveItem.Folder) -> Unit,
    onToggleStarred: (DriveItem) -> Unit,
    onNavigateToFolder: (Long?, String?, String?) -> Unit,
    onNavigateBack: () -> Unit,
    onRefresh: () -> Unit,
    onRenameItem: (DriveItem, String) -> Unit,
    onMoveItemsToVirtualFolder: (Set<Long>, String) -> Unit = { _, _ -> },
    onPauseTransfer: (String) -> Unit = {},
    onResumeTransfer: (String) -> Unit = {},
    onCancelTransfer: (String) -> Unit = {},
    onClearCompletedTransfers: () -> Unit = {},
    onSaveAsPhone: (String, String) -> Unit = { _, _ -> },
    onGetInviteLink: (Long, (String?) -> Unit) -> Unit,
    onGetMembers: (Long, (List<TdApi.User>) -> Unit) -> Unit,
    onShareFile: (String, Long, (Boolean, String?) -> Unit) -> Unit
) {
    // P1-12: শুধু এই বডিতে সরাসরি লাগে এমন state গুলোই এখানে collect হয়।
    // transfers / allCloudFiles / recentFiles / totalStorageUsed নিচের
    // সাব-কম্পোজেবলে (TransferPopups, TransferBarItem, Dashboard, DriveItemsList)
    // collect হয়, তাই প্রোগ্রেস টিক পুরো HomeContent-কে recompose করায় না।
    val items by itemsFlow.collectAsState()
    val virtualFolders by virtualFoldersFlow.collectAsState()
    val searchQuery by searchQueryFlow.collectAsState()
    val contentMatchedIds by contentMatchedIdsFlow.collectAsState()
    val recentSearches by recentSearchesFlow.collectAsState()
    val searchTypeFilter by searchTypeFilterFlow.collectAsState()
    val searchSizeFilter by searchSizeFilterFlow.collectAsState()
    val searchDateFilter by searchDateFilterFlow.collectAsState()
    val searchScope by searchScopeFlow.collectAsState()
    val sortOrder by sortOrderFlow.collectAsState()
    val filterType by filterTypeFlow.collectAsState()
    val customCategory by customCategoryFlow.collectAsState()
    val selectedCategoryFolderId by selectedCategoryFolderIdFlow.collectAsState()
    val isRefreshing by isRefreshingFlow.collectAsState()
    val currentFolderId by currentFolderIdFlow.collectAsState()
    val currentFolderName by currentFolderNameFlow.collectAsState()
    val currentVirtualFolderId by currentVirtualFolderIdFlow.collectAsState()
    val isGridView by isGridViewFlow.collectAsState()
    val connectivityStatus by connectivityStatusFlow.collectAsState()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState()
    var showNewSheet by remember { mutableStateOf(false) }
    var showUploadPopup by remember { mutableStateOf(false) }
    var showDownloadPopup by remember { mutableStateOf(false) }

    TransferPopups(
        transfersFlow = transfersFlow,
        showUploads = showUploadPopup,
        showDownloads = showDownloadPopup,
        onDismissUploads = { showUploadPopup = false },
        onDismissDownloads = { showDownloadPopup = false },
        onPauseTransfer = onPauseTransfer,
        onResumeTransfer = onResumeTransfer,
        onCancelTransfer = onCancelTransfer,
        onClearCompleted = onClearCompletedTransfers,
        retryableSplitUploadsFlow = retryableSplitUploadsFlow,
        onRetrySplitUpload = onRetrySplitUpload
    )

    val isOffline = connectivityStatus == ConnectivityObserver.Status.Unavailable || connectivityStatus == ConnectivityObserver.Status.Lost
    var selectedItems by remember { mutableStateOf(setOf<String>()) }
    val isSelectionMode = selectedItems.isNotEmpty()
    var showFolderDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf<List<DriveItem>?>(null) }
    // M29: files waiting for a Move destination (one file from the menu,
    // or the selected files from the selection bar).
    var moveItems by remember { mutableStateOf<List<DriveItem.File>>(emptyList()) }
    var itemToRename by remember { mutableStateOf<DriveItem?>(null) }
    var renameValue by remember { mutableStateOf("") }

    val handleFileItemClick: (DriveItem.File) -> Unit = { file ->
        if (isMediaStreamOrImage(file)) {
            onNavigateToPreview(file)
        } else {
            val path = file.localPath
            if (!path.isNullOrEmpty()) {
                val isPdfOrTxt = file.mimeType == "application/pdf" || file.mimeType.startsWith("text/") || file.name.endsWith(".txt", true)
                if (isPdfOrTxt) onNavigateToPreview(file)
                else FileSharingHelper.openFileExternally(context, path, file.mimeType)
            } else {
                onDownloadFile(file.id, file.parentChatId, file.name)
                Toast.makeText(context, "Downloading ${file.name}...", Toast.LENGTH_SHORT).show()
            }
        }
    }

    if (itemToRename != null) {
        AlertDialog(
            onDismissRequest = { itemToRename = null },
            title = { Text(stringResource(R.string.rename)) },
            text = {
                OutlinedTextField(
                    value = renameValue, onValueChange = { renameValue = it },
                    label = { Text(stringResource(R.string.folder_name)) },
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = { itemToRename?.let { onRenameItem(it, renameValue) }; itemToRename = null }) {
                    Text(stringResource(R.string.confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { itemToRename = null }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }

    var shareItem by remember { mutableStateOf<DriveItem?>(null) }
    var folderToDownload by remember { mutableStateOf<DriveItem.Folder?>(null) }
    // Large picked files queue for the split-upload confirm dialog.
    // They are NOT copied into cache first: the repository stream-
    // splits straight from the Uri (one copy total, not two).
    var largeFilesToUpload by remember { mutableStateOf<List<Triple<Uri, String, Long>>>(emptyList()) }
    var isPreparingFile by remember { mutableStateOf(false) }
    var preparingProgress by remember { mutableStateOf(-1f) }
    var preparingJob by remember { mutableStateOf<Job?>(null) }
    // C3: phone originals waiting for their upload to be confirmed in
    // the cloud list before they may be deleted. In-memory only: if
    // the process dies, the original simply stays on the phone.
    var pendingOriginalDeletes by remember { mutableStateOf<List<PendingOriginalDelete>>(emptyList()) }
    var newFolderName by remember { mutableStateOf("") }
    var isSearchActive by remember { mutableStateOf(false) }

    // Batch 7b: when search opens, focus the field so the keyboard comes
    // up and recent searches can show (focused + empty).
    val searchFocusRequester = remember { FocusRequester() }
    var searchFocused by remember { mutableStateOf(false) }
    LaunchedEffect(isSearchActive) {
        if (isSearchActive) searchFocusRequester.requestFocus()
    }

    val multiFilePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        preparingJob = scope.launch {
            isPreparingFile = true
            preparingProgress = -1f
            val customPrefs = context.getSharedPreferences("mycloud_custom_prefs", Context.MODE_PRIVATE)
            val shouldDeleteOriginal = customPrefs.getBoolean("delete_after_backup", false)
            try {
                withContext(Dispatchers.IO) {
                    for (uri in uris) {
                        ensureActive()
                        var fileName = "File_${System.currentTimeMillis()}"
                        var fileSize = -1L
                        context.contentResolver.query(uri, null, null, null, null)?.use { c ->
                            val nameIndex = c.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                            val sizeIndex = c.getColumnIndex(OpenableColumns.SIZE)
                            if (c.moveToFirst()) {
                                if (nameIndex >= 0) c.getString(nameIndex)?.let { fileName = it }
                                if (sizeIndex >= 0 && !c.isNull(sizeIndex)) fileSize = c.getLong(sizeIndex)
                            }
                        }

                        if (fileSize > FileUtils.MAX_FILE_SIZE) {
                            // Large file: no cache copy at all. Confirm,
                            // then the repository stream-splits from the
                            // Uri into 1900 MiB parts.
                            val pendingDelete = if (shouldDeleteOriginal) {
                                val alreadyThere = allCloudFilesFlow.value.count { it.name == fileName && it.size == fileSize }
                                PendingOriginalDelete(uri, fileName, fileSize, alreadyThere)
                            } else {
                                null
                            }
                            withContext(Dispatchers.Main) {
                                if (pendingDelete != null) {
                                    pendingOriginalDeletes = pendingOriginalDeletes + pendingDelete
                                }
                                largeFilesToUpload = largeFilesToUpload + Triple(uri, fileName, fileSize)
                            }
                            continue
                        }

                        // Normal file: copy to cache with visible %
                        // and cancellation. try/finally below always
                        // resets the dialog — an IOException used to
                        // leave the spinner up forever.
                        val tempFile = File(context.cacheDir, "up_${System.nanoTime()}_$fileName")
                        try {
                            val input = context.contentResolver.openInputStream(uri)
                                ?: throw java.io.IOException("Cannot open picked file")
                            input.use { stream ->
                                FileOutputStream(tempFile).use { output ->
                                    val buffer = ByteArray(1024 * 1024)
                                    var copied = 0L
                                    var lastEmitMs = 0L
                                    while (true) {
                                        ensureActive()
                                        val read = stream.read(buffer)
                                        if (read == -1) break
                                        output.write(buffer, 0, read)
                                        copied += read
                                        if (fileSize > 0) {
                                            val now = System.currentTimeMillis()
                                            if (now - lastEmitMs >= 100L) {
                                                lastEmitMs = now
                                                val fraction = (copied.toFloat() / fileSize.toFloat()).coerceIn(0f, 1f)
                                                withContext(Dispatchers.Main) { preparingProgress = fraction }
                                            }
                                        }
                                    }
                                }
                            }
                        } catch (e: CancellationException) {
                            try { tempFile.delete() } catch (_: Exception) {}
                            throw e
                        } catch (e: Exception) {
                            try { tempFile.delete() } catch (_: Exception) {}
                            withContext(Dispatchers.Main) {
                                Toast.makeText(context, context.getString(R.string.upload_prepare_failed, fileName), Toast.LENGTH_LONG).show()
                            }
                            continue
                        }

                        // Unknown provider size but the copy turned out
                        // large: hand the cache file to the normal
                        // upload path, which split-uploads from it and
                        // deletes the copy after splitting.
                        if (tempFile.length() > FileUtils.MAX_FILE_SIZE) {
                            val pendingDelete = if (shouldDeleteOriginal && tempFile.length() > 0) {
                                val alreadyThere = allCloudFilesFlow.value.count { it.name == fileName && it.size == tempFile.length() }
                                PendingOriginalDelete(uri, fileName, tempFile.length(), alreadyThere)
                            } else {
                                null
                            }
                            withContext(Dispatchers.Main) {
                                if (pendingDelete != null) {
                                    pendingOriginalDeletes = pendingOriginalDeletes + pendingDelete
                                }
                                onUploadFile(tempFile.absolutePath, fileName)
                            }
                            continue
                        }

                        // C3: never delete the phone original here — the
                        // upload has not even started yet. Record it;
                        // PendingOriginalDeleteWatcher deletes it only
                        // once a matching file shows up in the cloud.
                        val pendingDelete = if (shouldDeleteOriginal && tempFile.exists() && tempFile.length() > 0) {
                            val alreadyThere = allCloudFilesFlow.value.count { it.name == fileName && it.size == tempFile.length() }
                            PendingOriginalDelete(uri, fileName, tempFile.length(), alreadyThere)
                        } else {
                            null
                        }
                        withContext(Dispatchers.Main) {
                            if (pendingDelete != null) {
                                pendingOriginalDeletes = pendingOriginalDeletes + pendingDelete
                            }
                            onUploadFile(tempFile.absolutePath, fileName)
                        }
                    }
                }
            } catch (e: CancellationException) {
                // User cancelled preparing; partial copies were deleted.
            } finally {
                isPreparingFile = false
                preparingProgress = -1f
                preparingJob = null
            }
        }
    }

    // C3: delete a phone original only after its upload is confirmed —
    // a matching file appeared in the cloud list. Until then the
    // original stays, whatever happens to the upload.
    PendingOriginalDeleteWatcher(
        pendingDeletes = pendingOriginalDeletes,
        allCloudFilesFlow = allCloudFilesFlow,
        onConfirmed = { confirmed ->
            deleteOriginalUriFromPhone(context, confirmed.uri)
            pendingOriginalDeletes = pendingOriginalDeletes - confirmed
        }
    )

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        bitmap?.let {
            scope.launch {
                isPreparingFile = true
                try {
                    withContext(Dispatchers.IO) {
                        val fileName = "IMG_${System.currentTimeMillis()}.jpg"
                        val file = File(context.cacheDir, fileName)
                        FileOutputStream(file).use { out -> it.compress(android.graphics.Bitmap.CompressFormat.JPEG, 100, out) }
                        withContext(Dispatchers.Main) { onUploadFile(file.absolutePath, fileName) }
                    }
                } finally {
                    isPreparingFile = false
                }
            }
        }
    }

    val pressBackMsg = stringResource(R.string.press_back_again)
    var backPressedOnce by remember { mutableStateOf(false) }
    val isCategoryActive = filterType != FilterType.ALL || customCategory != CustomCategory.NONE

    BackHandler(enabled = true) {
        when {
            showNewSheet -> showNewSheet = false
            isSearchActive -> { isSearchActive = false; onSearchQueryChange(""); onClearSearchFilters() }
            isSelectionMode -> selectedItems = emptySet()
            (currentFolderId != null || currentVirtualFolderId != "0" || isCategoryActive) -> onNavigateBack()
            else -> {
                if (backPressedOnce) {
                    (context as? android.app.Activity)?.finish()
                } else {
                    backPressedOnce = true
                    Toast.makeText(context, pressBackMsg, Toast.LENGTH_SHORT).show()
                    scope.launch { delay(2.seconds); backPressedOnce = false }
                }
            }
        }
    }

    if (showDeleteConfirm != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = null },
            title = { Text(stringResource(R.string.delete_item_title)) },
            text = { Text(stringResource(R.string.delete_item_confirm)) },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm?.let { onDeleteItems(it) }
                    showDeleteConfirm = null
                    selectedItems = emptySet()
                }) { Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = null }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }

    // M29: Move destination picker (single file from the menu, or the
    // selected files from the selection bar).
    if (moveItems.isNotEmpty()) {
        MoveToFolderDialog(
            virtualFolders = virtualFolders,
            onDismiss = { moveItems = emptyList() },
            onConfirm = { folderId ->
                onMoveItemsToVirtualFolder(moveItems.map { it.id }.toSet(), folderId)
                moveItems = emptyList()
                selectedItems = emptySet()
            }
        )
    }

    if (shareItem != null) {
        ShareDialog(
            item = shareItem!!, onDismiss = { shareItem = null },
            onGetInviteLink = onGetInviteLink, onGetMembers = onGetMembers, onShareFile = onShareFile
        )
    }

    if (folderToDownload != null) {
        AlertDialog(
            onDismissRequest = { folderToDownload = null },
            title = { Text(stringResource(R.string.folder_download_warning_title)) },
            text = { Text(stringResource(R.string.folder_download_warning_message, folderToDownload?.name ?: "")) },
            confirmButton = {
                Button(onClick = { folderToDownload?.let { onDownloadFolderContents(it) }; folderToDownload = null }) {
                    Text(stringResource(R.string.download_contents))
                }
            },
            dismissButton = {
                TextButton(onClick = { folderToDownload = null }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }

    if (largeFilesToUpload.isNotEmpty()) {
        val (largeUri, largeName, largeSize) = largeFilesToUpload.first()
        AlertDialog(
            onDismissRequest = { largeFilesToUpload = largeFilesToUpload.drop(1) },
            title = { Text(stringResource(R.string.large_file_title)) },
            text = { Text(stringResource(R.string.large_file_message, largeName)) },
            confirmButton = {
                Button(onClick = {
                    onUploadLargeFile(largeUri, largeName, largeSize)
                    largeFilesToUpload = largeFilesToUpload.drop(1)
                }) { Text(stringResource(R.string.confirm)) }
            },
            dismissButton = {
                TextButton(onClick = { largeFilesToUpload = largeFilesToUpload.drop(1) }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (isPreparingFile) {
        AlertDialog(
            onDismissRequest = { preparingJob?.cancel() },
            title = { Text(stringResource(R.string.preparing_file)) },
            text = {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(16.dp))
                        Text(
                            if (preparingProgress >= 0f) {
                                stringResource(R.string.copying_to_temp) + " ${(preparingProgress * 100).toInt()}%"
                            } else {
                                stringResource(R.string.copying_to_temp)
                            }
                        )
                    }
                    if (preparingProgress >= 0f) {
                        Spacer(modifier = Modifier.height(12.dp))
                        LinearProgressIndicator(
                            progress = { preparingProgress },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { preparingJob?.cancel() }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }

    if (showNewSheet) {
        ModalBottomSheet(onDismissRequest = { showNewSheet = false }, sheetState = sheetState) {
            Column(modifier = Modifier.fillMaxWidth().padding(bottom = 32.dp, start = 16.dp, end = 16.dp)) {
                Text(stringResource(R.string.create_new), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), modifier = Modifier.padding(16.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    NewActionItem(Icons.Default.CreateNewFolder, stringResource(R.string.folder)) { showNewSheet = false; showFolderDialog = true }
                    NewActionItem(Icons.Default.FileUpload, stringResource(R.string.upload)) { showNewSheet = false; multiFilePickerLauncher.launch("*/*") }
                    NewActionItem(Icons.Default.CameraAlt, stringResource(R.string.camera)) { showNewSheet = false; cameraLauncher.launch(null) }
                }
            }
        }
    }

    if (showFolderDialog) {
        AlertDialog(
            onDismissRequest = { showFolderDialog = false },
            title = { Text(stringResource(R.string.create_folder)) },
            text = {
                OutlinedTextField(
                    value = newFolderName, onValueChange = { newFolderName = it },
                    label = { Text(stringResource(R.string.folder_name)) },
                    singleLine = true, modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    if (newFolderName.isNotBlank()) {
                        onCreateFolder(newFolderName, true, false)
                        newFolderName = ""
                        showFolderDialog = false
                    }
                }) { Text(stringResource(R.string.create)) }
            },
            dismissButton = {
                TextButton(onClick = { showFolderDialog = false }) { Text(stringResource(R.string.cancel)) }
            }
        )
    }

    val activeTitle = when {
        currentFolderName != null -> currentFolderName
        customCategory == CustomCategory.ALL_STORAGE -> "Telegram Cloud"
        customCategory == CustomCategory.RECENTS -> "Recents"
        customCategory == CustomCategory.APPS -> "Apps"
        customCategory == CustomCategory.DOWNLOADS -> "Downloads"
        customCategory == CustomCategory.ARCHIVES -> "Archives"
        filterType == FilterType.PHOTOS -> "Images"
        filterType == FilterType.VIDEOS -> "Videos"
        filterType == FilterType.AUDIO -> "Audio"
        filterType == FilterType.DOCUMENTS -> "Documents"
        else -> stringResource(R.string.my_drive)
    }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            when {
                isSelectionMode -> {
                    TopAppBar(
                        title = { Text(stringResource(R.string.selected_count, selectedItems.size)) },
                        modifier = Modifier.statusBarsPadding(),
                        navigationIcon = {
                            IconButton(onClick = { selectedItems = emptySet() }) {
                                Icon(Icons.Default.Close, contentDescription = stringResource(R.string.cancel))
                            }
                        },
                        actions = {
                            IconButton(onClick = {
                                val files = items.filterIsInstance<DriveItem.File>()
                                selectedItems = if (selectedItems.size >= files.size && files.isNotEmpty()) emptySet() else files.map { it.selectionKey() }.toSet()
                            }) {
                                val files = items.filterIsInstance<DriveItem.File>()
                                Icon(
                                    if (selectedItems.size >= files.size && files.isNotEmpty()) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                                    contentDescription = stringResource(R.string.select_all)
                                )
                            }
                            // M29: bulk move of the selected files (only
                            // shown when at least one selected item is a file).
                            // Selection uses F8's composite selectionKey().
                            if (items.any { it.selectionKey() in selectedItems && it is DriveItem.File }) {
                                IconButton(onClick = {
                                    moveItems = items.filter { it.selectionKey() in selectedItems }.filterIsInstance<DriveItem.File>()
                                }) {
                                    Icon(Icons.Default.DriveFileMove, contentDescription = stringResource(R.string.move))
                                }
                            }
                            IconButton(onClick = {
                                val selectedFiles = items.filter { it.selectionKey() in selectedItems }.filterIsInstance<DriveItem.File>()
                                val selectedFolders = items.filter { it.selectionKey() in selectedItems }.filterIsInstance<DriveItem.Folder>()
                                selectedFiles.forEach { onDownloadFile(it.id, it.parentChatId, it.name) }
                                selectedFolders.forEach { onDownloadFolderContents(it) }
                                selectedItems = emptySet()
                            }) {
                                Icon(Icons.Default.Download, contentDescription = stringResource(R.string.download))
                            }
                            IconButton(onClick = { showDeleteConfirm = items.filter { it.selectionKey() in selectedItems } }) {
                                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.delete))
                            }
                        }
                    )
                }
                (currentFolderId != null || currentVirtualFolderId != "0" || isCategoryActive) && !isSearchActive -> {
                    Column {
                        TopAppBar(
                            title = {
                                Text(
                                    text = activeTitle.orEmpty(), maxLines = 1, overflow = TextOverflow.Ellipsis,
                                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold)
                                )
                            },
                            navigationIcon = {
                                IconButton(onClick = onNavigateBack) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                                }
                            },
                            actions = {
                                IconButton(onClick = { isSearchActive = true }) {
                                    Icon(Icons.Default.Search, contentDescription = stringResource(R.string.search_teledrive))
                                }
                                IconButton(onClick = onToggleViewMode) {
                                    Icon(if (isGridView) Icons.AutoMirrored.Filled.ViewList else Icons.Default.GridView, contentDescription = null)
                                }
                            },
                            modifier = Modifier.statusBarsPadding()
                        )
                        if (isCategoryActive && customCategory != CustomCategory.ALL_STORAGE && currentVirtualFolderId == "0") {
                            CategoryFolderTabsRow(
                                virtualFolders = virtualFolders, selectedFolderId = selectedCategoryFolderId,
                                sortOrder = sortOrder, onSelectFolder = onSetSelectedCategoryFolder,
                                onSetSortOrder = onSetSortOrder, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                            )
                        }
                    }
                }
                else -> {
                    Column(
                        modifier = Modifier.fillMaxWidth().statusBarsPadding().padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        if (!isSearchActive) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                UploadTransferBarItem(
                                    transfersFlow = transfersFlow, onClick = { showUploadPopup = true }
                                )

                                Surface(
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                                    shape = RoundedCornerShape(26.dp),
                                    border = BorderStroke(
                                        1.dp,
                                        Brush.linearGradient(
                                            colors = listOf(
                                                MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f),
                                                MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)
                                            )
                                        )
                                    ),
                                    modifier = Modifier.weight(1f).height(52.dp).clickable { isSearchActive = true }
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 16.dp)) {
                                        Icon(Icons.Default.Search, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(stringResource(R.string.search), style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium), color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                                    }
                                }

                                DownloadTransferBarItem(
                                    transfersFlow = transfersFlow, onClick = { showDownloadPopup = true }
                                )
                            }
                        } else {
                            Surface(
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(26.dp),
                                modifier = Modifier.fillMaxWidth().height(52.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(horizontal = 8.dp)) {
                                    IconButton(onClick = { isSearchActive = false; onSearchQueryChange(""); onClearSearchFilters() }) {
                                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                        BasicTextField(
                                            value = searchQuery, onValueChange = onSearchQueryChange,
                                            textStyle = MaterialTheme.typography.bodyLarge.copy(color = MaterialTheme.colorScheme.onSurface),
                                            modifier = Modifier.fillMaxWidth()
                                                .focusRequester(searchFocusRequester)
                                                .onFocusChanged { searchFocused = it.isFocused },
                                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                            keyboardActions = KeyboardActions(onSearch = { onSearchSubmit(searchQuery) }),
                                            singleLine = true
                                        )
                                        if (searchQuery.isEmpty()) Text(stringResource(R.string.search), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = { onSearchQueryChange("") }) {
                                            Icon(Icons.Default.Close, contentDescription = null)
                                        }
                                    }
                                }
                            }
                        }
                        // Batch 7b smart search: filter row under the search
                        // field, shown while searching.
                        if (isSearchActive) {
                            Spacer(modifier = Modifier.height(8.dp))
                            SearchFilterRow(
                                searchTypeFilter = searchTypeFilter,
                                searchSizeFilter = searchSizeFilter,
                                searchDateFilter = searchDateFilter,
                                searchScope = searchScope,
                                onSetSearchTypeFilter = onSetSearchTypeFilter,
                                onSetSearchSizeFilter = onSetSearchSizeFilter,
                                onSetSearchDateFilter = onSetSearchDateFilter,
                                onSetSearchScope = onSetSearchScope
                            )
                        }
                    }
                }
            }
        },
        floatingActionButton = {
            if (!isOffline) {
                ExtendedFloatingActionButton(
                    onClick = { showNewSheet = true },
                    icon = { Icon(Icons.Default.Add, null) },
                    text = { Text(stringResource(R.string.new_label), fontWeight = FontWeight.SemiBold) },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    elevation = FloatingActionButtonDefaults.elevation(8.dp)
                )
            }
        }
    ) { padding ->
        PullToRefreshBox(
            isRefreshing = isRefreshing, onRefresh = onRefresh,
            modifier = Modifier.padding(padding).fillMaxSize()
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                if (isRefreshing) LinearProgressIndicator(modifier = Modifier.fillMaxWidth())

                if (isOffline) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(8.dp).fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.CloudOff, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(stringResource(R.string.offline_msg), style = MaterialTheme.typography.labelMedium)
                        }
                    }
                }

                // M28: the dashboard used to show whenever the search box was
                // empty — even with a search filter chip active (type/size/
                // date/scope), hiding the filtered results. It now shows
                // only when no filter is active either.
                val showDashboard = currentVirtualFolderId == "0" && searchQuery.isEmpty() && !isCategoryActive &&
                    searchTypeFilter == SearchTypeFilter.ALL && searchSizeFilter == SearchSizeFilter.ANY &&
                    searchDateFilter == SearchDateFilter.ANY && searchScope == SearchScope.EVERYWHERE

                // Batch 7b: recent searches while the search field is
                // focused and empty (tap re-runs, X / long-press deletes).
                val showRecentSearches = isSearchActive && searchFocused &&
                    searchQuery.isEmpty() && recentSearches.isNotEmpty()

                if (showRecentSearches) {
                    RecentSearchesList(
                        recentSearches = recentSearches,
                        onSelect = { selected -> onSearchQueryChange(selected); onSearchSubmit(selected) },
                        onDelete = onDeleteRecentSearch
                    )
                } else if (showDashboard) {
                    LazyColumn(
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        item(key = "dashboard_main") {
                            GoogleFilesDashboardSection(
                                totalStorageUsedFlow = totalStorageUsedFlow,
                                allFilesFlow = allCloudFilesFlow,
                                recentFilesFlow = recentFilesFlow,
                                transfersFlow = transfersFlow,
                                onSelectFilter = onSetFilterType,
                                onSelectCustom = onSetCustomCategory,
                                onOpenFile = handleFileItemClick,
                                onShareFile = { shareItem = it },
                                onDownloadFile = { onDownloadFile(it.id, it.parentChatId, it.name) },
                                onSaveAsPhone = onSaveAsPhone,
                                onStarFile = onToggleStarred,
                                onRemoveRecent = onRemoveFromRecents,
                                onNavigateToStarred = onNavigateToStarred,
                                onNavigateToSafeFolder = onNavigateToSafeFolder,
                                onNavigateToCloudAnalysis = onNavigateToCloudAnalysis
                            )
                            Spacer(modifier = Modifier.height(80.dp))
                        }
                    }
                } else if (items.isEmpty()) {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = if (searchQuery.isEmpty()) Icons.Default.CloudQueue else Icons.Default.SearchOff,
                                contentDescription = null, modifier = Modifier.size(80.dp),
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = if (searchQuery.isEmpty()) stringResource(R.string.drive_empty) else stringResource(R.string.no_results),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    HomeDriveItemsList(
                        items = items,
                        transfersFlow = transfersFlow,
                        isGridView = isGridView,
                        contentMatchedIds = contentMatchedIds,
                        selectedItems = selectedItems,
                        isSelectionMode = isSelectionMode,
                        onToggleSelection = { id -> selectedItems = if (selectedItems.contains(id)) selectedItems - id else selectedItems + id },
                        onSelectOnly = { id -> selectedItems = setOf(id) },
                        onFileClick = handleFileItemClick,
                        onNavigateToFolder = onNavigateToFolder,
                        onToggleStarred = onToggleStarred,
                        onShareClick = { shareItem = it },
                        onDownloadFile = onDownloadFile,
                        onDownloadFolderContents = { folderToDownload = it },
                        onSaveAsPhone = onSaveAsPhone,
                        onRenameClick = { itemToRename = it; renameValue = it.name },
                        onMoveClick = { if (it is DriveItem.File) moveItems = listOf(it) },
                        onDeleteClick = { showDeleteConfirm = listOf(it) }
                    )
                }
            }
        }
    }
}

// Batch 7b smart search: filter chips under the search field, shown
// while searching. Row 1 is the type filter; row 2 holds size, date and
// folder-scope. Type labels reuse the existing filter/category strings.
@Composable
private fun SearchFilterRow(
    searchTypeFilter: SearchTypeFilter,
    searchSizeFilter: SearchSizeFilter,
    searchDateFilter: SearchDateFilter,
    searchScope: SearchScope,
    onSetSearchTypeFilter: (SearchTypeFilter) -> Unit,
    onSetSearchSizeFilter: (SearchSizeFilter) -> Unit,
    onSetSearchDateFilter: (SearchDateFilter) -> Unit,
    onSetSearchScope: (SearchScope) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.horizontalScroll(rememberScrollState())
        ) {
            Text(stringResource(R.string.search_filter_type), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            SearchFilterChip(stringResource(R.string.filter_all), searchTypeFilter == SearchTypeFilter.ALL) { onSetSearchTypeFilter(SearchTypeFilter.ALL) }
            SearchFilterChip(stringResource(R.string.category_images), searchTypeFilter == SearchTypeFilter.IMAGES) { onSetSearchTypeFilter(SearchTypeFilter.IMAGES) }
            SearchFilterChip(stringResource(R.string.filter_videos), searchTypeFilter == SearchTypeFilter.VIDEOS) { onSetSearchTypeFilter(SearchTypeFilter.VIDEOS) }
            SearchFilterChip(stringResource(R.string.filter_audio), searchTypeFilter == SearchTypeFilter.AUDIO) { onSetSearchTypeFilter(SearchTypeFilter.AUDIO) }
            SearchFilterChip(stringResource(R.string.filter_documents), searchTypeFilter == SearchTypeFilter.DOCUMENTS) { onSetSearchTypeFilter(SearchTypeFilter.DOCUMENTS) }
            SearchFilterChip(stringResource(R.string.category_others), searchTypeFilter == SearchTypeFilter.OTHER) { onSetSearchTypeFilter(SearchTypeFilter.OTHER) }
        }
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.horizontalScroll(rememberScrollState())
        ) {
            Text(stringResource(R.string.search_filter_size), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            SearchFilterChip(stringResource(R.string.search_size_any), searchSizeFilter == SearchSizeFilter.ANY) { onSetSearchSizeFilter(SearchSizeFilter.ANY) }
            SearchFilterChip(stringResource(R.string.search_size_under_1mb), searchSizeFilter == SearchSizeFilter.UNDER_1_MB) { onSetSearchSizeFilter(SearchSizeFilter.UNDER_1_MB) }
            SearchFilterChip(stringResource(R.string.search_size_1_100mb), searchSizeFilter == SearchSizeFilter.FROM_1_TO_100_MB) { onSetSearchSizeFilter(SearchSizeFilter.FROM_1_TO_100_MB) }
            SearchFilterChip(stringResource(R.string.search_size_over_100mb), searchSizeFilter == SearchSizeFilter.OVER_100_MB) { onSetSearchSizeFilter(SearchSizeFilter.OVER_100_MB) }
            Text(stringResource(R.string.search_filter_date), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            SearchFilterChip(stringResource(R.string.search_date_any), searchDateFilter == SearchDateFilter.ANY) { onSetSearchDateFilter(SearchDateFilter.ANY) }
            SearchFilterChip(stringResource(R.string.search_date_today), searchDateFilter == SearchDateFilter.TODAY) { onSetSearchDateFilter(SearchDateFilter.TODAY) }
            SearchFilterChip(stringResource(R.string.search_date_week), searchDateFilter == SearchDateFilter.THIS_WEEK) { onSetSearchDateFilter(SearchDateFilter.THIS_WEEK) }
            SearchFilterChip(stringResource(R.string.search_date_month), searchDateFilter == SearchDateFilter.THIS_MONTH) { onSetSearchDateFilter(SearchDateFilter.THIS_MONTH) }
            Text(stringResource(R.string.search_filter_scope), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            SearchFilterChip(stringResource(R.string.search_scope_everywhere), searchScope == SearchScope.EVERYWHERE) { onSetSearchScope(SearchScope.EVERYWHERE) }
            SearchFilterChip(stringResource(R.string.search_scope_current_folder), searchScope == SearchScope.CURRENT_FOLDER) { onSetSearchScope(SearchScope.CURRENT_FOLDER) }
        }
    }
}

@Composable
private fun SearchFilterChip(label: String, selected: Boolean, onClick: () -> Unit) {
    FilterChip(selected = selected, onClick = onClick, label = { Text(label) })
}

// Batch 7b: recent searches, shown while the search field is focused
// and empty. Tap re-runs the query, X or long-press deletes it.
@Composable
@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
private fun RecentSearchesList(
    recentSearches: List<String>,
    onSelect: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        item(key = "recent_searches_title") {
            Text(
                text = stringResource(R.string.search_recent_title),
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
        items(recentSearches, key = { "recent_$it" }) { query ->
            ListItem(
                headlineContent = { Text(query, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                leadingContent = { Icon(Icons.Default.History, contentDescription = null) },
                trailingContent = {
                    IconButton(onClick = { onDelete(query) }) {
                        Icon(Icons.Default.Close, contentDescription = null)
                    }
                },
                modifier = Modifier.combinedClickable(
                    onClick = { onSelect(query) },
                    onLongClick = { onDelete(query) }
                )
            )
        }
    }
}

// P1-12: transfers state শুধু এই ছোট কম্পোজেবলগুলোতেই collect হয়, তাই
// প্রোগ্রেস টিক পুরো Home স্ক্রিনকে recompose করায় না।
@Composable
private fun TransferPopups(
    transfersFlow: StateFlow<Map<String, TransferInfo>>,
    showUploads: Boolean,
    showDownloads: Boolean,
    onDismissUploads: () -> Unit,
    onDismissDownloads: () -> Unit,
    onPauseTransfer: (String) -> Unit,
    onResumeTransfer: (String) -> Unit,
    onCancelTransfer: (String) -> Unit,
    onClearCompleted: () -> Unit,
    retryableSplitUploadsFlow: StateFlow<Set<String>> = kotlinx.coroutines.flow.MutableStateFlow(emptySet()),
    onRetrySplitUpload: (String) -> Unit = {}
) {
    val transfers by transfersFlow.collectAsState()
    val retryableSplitUploads by retryableSplitUploadsFlow.collectAsState()
    if (!showUploads && !showDownloads) return
    val uploadTransfers = remember(transfers) { transfers.values.filter { !it.isDownload } }
    val downloadTransfers = remember(transfers) { transfers.values.filter { it.isDownload } }

    if (showUploads) {
        TransferPositionedPopup(
            title = stringResource(R.string.uploads), isDownloadPopup = false, transferList = uploadTransfers,
            onDismiss = onDismissUploads, onPauseTransfer = onPauseTransfer,
            onResumeTransfer = onResumeTransfer, onCancelTransfer = onCancelTransfer,
            onClearCompleted = onClearCompleted,
            retryableSplitUploads = retryableSplitUploads,
            onRetrySplitUpload = onRetrySplitUpload
        )
    }
    if (showDownloads) {
        TransferPositionedPopup(
            title = stringResource(R.string.downloads), isDownloadPopup = true, transferList = downloadTransfers,
            onDismiss = onDismissDownloads, onPauseTransfer = onPauseTransfer,
            onResumeTransfer = onResumeTransfer, onCancelTransfer = onCancelTransfer,
            onClearCompleted = onClearCompleted
        )
    }
}

@Composable
private fun DownloadTransferBarItem(
    transfersFlow: StateFlow<Map<String, TransferInfo>>,
    onClick: () -> Unit
) {
    val transfers by transfersFlow.collectAsState()
    val downloadTransfers = remember(transfers) { transfers.values.filter { it.isDownload } }
    val downloadProgress = remember(downloadTransfers) {
        if (downloadTransfers.isEmpty()) null else (downloadTransfers.map { it.progress }.average().toFloat() * 100).toInt().coerceIn(0, 100)
    }
    // Deliberately ArrowUpward for Download per owner's explicit icon mapping.
    SplitTransferBarItem(
        icon = Icons.Default.ArrowUpward, percentage = downloadProgress,
        hasActiveOrHistory = downloadTransfers.isNotEmpty(), onClick = onClick
    )
}

@Composable
private fun UploadTransferBarItem(
    transfersFlow: StateFlow<Map<String, TransferInfo>>,
    onClick: () -> Unit
) {
    val transfers by transfersFlow.collectAsState()
    val uploadTransfers = remember(transfers) { transfers.values.filter { !it.isDownload } }
    val uploadProgress = remember(uploadTransfers) {
        if (uploadTransfers.isEmpty()) null else (uploadTransfers.map { it.progress }.average().toFloat() * 100).toInt().coerceIn(0, 100)
    }
    // Deliberately ArrowDownward for Upload per owner's explicit icon mapping.
    SplitTransferBarItem(
        icon = Icons.Default.ArrowDownward, percentage = uploadProgress,
        hasActiveOrHistory = uploadTransfers.isNotEmpty(), onClick = onClick
    )
}

// H25: a Telegram message id repeats in every chat (Room's primary
// key is the (id, parentChatId) pair), so a bare id is not an identity.
// Selection keys, Lazy keys and bulk-action filters all use the
// (parentChatId, id) pair — selecting a file in one chat must never
// select, download or delete the same-id file in another chat.
private fun DriveItem.selectionKey(): String = "$parentChatId:$id"

private fun findItemTransfer(transfers: Map<String, TransferInfo>, item: DriveItem): TransferInfo? {
    if (item !is DriveItem.File) return null
    // M20: match by Telegram unique id, then by TDLib file id only —
    // never by file name: two different files with the same name would
    // show each other's progress, and pause/cancel would hit the wrong
    // row. The file-id fallback is guarded against 0 (unset), which
    // would otherwise match every not-yet-sent transfer.
    return transfers[item.remoteUniqueId]
        ?: item.telegramFileId.takeIf { it != 0 }?.let { fid ->
            transfers.values.find { it.fileId == fid }
        }
}

@Composable
private fun HomeDriveItemsList(
    items: List<DriveItem>,
    transfersFlow: StateFlow<Map<String, TransferInfo>>,
    isGridView: Boolean,
    contentMatchedIds: Set<Long> = emptySet(),
    selectedItems: Set<String>,
    isSelectionMode: Boolean,
    onToggleSelection: (String) -> Unit,
    onSelectOnly: (String) -> Unit,
    onFileClick: (DriveItem.File) -> Unit,
    onNavigateToFolder: (Long?, String?, String?) -> Unit,
    onToggleStarred: (DriveItem) -> Unit,
    onShareClick: (DriveItem) -> Unit,
    onDownloadFile: (Long, Long, String) -> Unit,
    onDownloadFolderContents: (DriveItem.Folder) -> Unit,
    onSaveAsPhone: (String, String) -> Unit,
    onRenameClick: (DriveItem) -> Unit,
    onMoveClick: (DriveItem) -> Unit = {},
    onDeleteClick: (DriveItem) -> Unit
) {
    // P1-12: transfers এখানেই collect হয় — টিক শুধু এই লিস্টটুকু recompose করে
    val transfers by transfersFlow.collectAsState()
    if (isGridView) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            contentPadding = PaddingValues(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(items, key = { it.selectionKey() }) { item ->
                val isSelected = selectedItems.contains(item.selectionKey())
                DriveGridItem(
                    item = item, isSelected = isSelected, activeTransfer = findItemTransfer(transfers, item),
                    matchedInContent = contentMatchedIds.contains(item.id),
                    onClick = {
                        if (isSelectionMode) onToggleSelection(item.selectionKey())
                        else if (item is DriveItem.File) onFileClick(item)
                        else if (item is DriveItem.Folder) onNavigateToFolder(null, item.virtualId, item.name)
                    },
                    onLongClick = { if (!isSelectionMode) onSelectOnly(item.selectionKey()) },
                    onStarClick = { onToggleStarred(item) },
                    onShareClick = { onShareClick(item) },
                    onDownloadClick = {
                        if (item is DriveItem.File) onDownloadFile(item.id, item.parentChatId, item.name)
                        else if (item is DriveItem.Folder) onDownloadFolderContents(item)
                    },
                    onSaveAsPhoneClick = {
                        if (item is DriveItem.File && !item.localPath.isNullOrEmpty()) onSaveAsPhone(item.localPath, item.name)
                    },
                    onMoveClick = { if (item is DriveItem.File) onMoveClick(item) },
                    onRenameClick = { onRenameClick(item) },
                    onDeleteClick = { onDeleteClick(item) }
                )
            }
        }
    } else {
        LazyColumn(
            contentPadding = PaddingValues(bottom = 88.dp, top = 4.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(items, key = { it.selectionKey() }) { item ->
                val isSelected = selectedItems.contains(item.selectionKey())
                DriveListItem(
                    item = item, isSelected = isSelected, activeTransfer = findItemTransfer(transfers, item),
                    matchedInContent = contentMatchedIds.contains(item.id),
                    onClick = {
                        if (isSelectionMode) onToggleSelection(item.selectionKey())
                        else if (item is DriveItem.File) onFileClick(item)
                        else if (item is DriveItem.Folder) onNavigateToFolder(null, item.virtualId, item.name)
                    },
                    onLongClick = { if (!isSelectionMode) onSelectOnly(item.selectionKey()) },
                    onStarClick = { onToggleStarred(item) },
                    onShareClick = { onShareClick(item) },
                    onDownloadClick = {
                        if (item is DriveItem.File) onDownloadFile(item.id, item.parentChatId, item.name)
                        else if (item is DriveItem.Folder) onDownloadFolderContents(item)
                    },
                    onSaveAsPhoneClick = {
                        if (item is DriveItem.File && !item.localPath.isNullOrEmpty()) onSaveAsPhone(item.localPath, item.name)
                    },
                    onMoveClick = { if (item is DriveItem.File) onMoveClick(item) },
                    onRenameClick = { onRenameClick(item) },
                    onDeleteClick = { onDeleteClick(item) }
                )
            }
        }
    }
}

@Composable
fun SplitTransferBarItem(
    icon: ImageVector,
    percentage: Int?,
    hasActiveOrHistory: Boolean,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(26.dp),
        color = if (percentage != null) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(
            1.dp,
            if (percentage != null) MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
            else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)
        ),
        modifier = Modifier.height(52.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = if (percentage != null) 14.dp else 16.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (percentage != null) {
                    CircularProgressIndicator(
                        progress = { percentage / 100f },
                        modifier = Modifier.size(24.dp),
                        strokeWidth = 2.5.dp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Icon(
                    imageVector = icon, contentDescription = null,
                    tint = if (percentage != null || hasActiveOrHistory) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.size(if (percentage != null) 14.dp else 20.dp)
                )
            }
            if (percentage != null) {
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "$percentage%",
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
        }
    }
}

@Composable
fun TransferPositionedPopup(
    title: String,
    isDownloadPopup: Boolean,
    transferList: List<TransferInfo>,
    onDismiss: () -> Unit,
    onPauseTransfer: (String) -> Unit,
    onResumeTransfer: (String) -> Unit,
    onCancelTransfer: (String) -> Unit,
    onClearCompleted: () -> Unit,
    retryableSplitUploads: Set<String> = emptySet(),
    onRetrySplitUpload: (String) -> Unit = {}
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null, onClick = onDismiss
                )
                .padding(horizontal = 16.dp, vertical = 28.dp),
            contentAlignment = if (isDownloadPopup) Alignment.TopCenter else Alignment.BottomCenter
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
                tonalElevation = 10.dp, shadowElevation = 16.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null, onClick = {})
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = if (isDownloadPopup) Icons.Default.Download else Icons.Default.Upload,
                                contentDescription = null, tint = MaterialTheme.colorScheme.primary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(title, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold))
                        }
                        if (transferList.isNotEmpty()) {
                            IconButton(onClick = onClearCompleted) {
                                Icon(Icons.Default.DeleteSweep, contentDescription = "Clear")
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    if (transferList.isEmpty()) {
                        Box(modifier = Modifier.fillMaxWidth().height(90.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = if (isDownloadPopup) "No active downloads" else "No active uploads",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxWidth().heightIn(max = 320.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(transferList, key = { it.remoteUniqueId }) { transfer ->
                                val isPaused = transfer.status == TransferRepository.Status.PAUSED
                                val percent = (transfer.progress * 100).toInt().coerceIn(0, 100)

                                Surface(
                                    shape = RoundedCornerShape(16.dp),
                                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(modifier = Modifier.padding(12.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = transfer.fileName,
                                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                                    maxLines = 1, overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = "${transfer.status} • ${FileUtils.formatSize(transfer.downloadedSize)} / ${FileUtils.formatSize(transfer.totalSize)} ($percent%)",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                            if (transfer.remoteUniqueId in retryableSplitUploads &&
                                                transfer.status.startsWith(TransferRepository.Status.FAILED)
                                            ) {
                                                IconButton(onClick = { onRetrySplitUpload(transfer.remoteUniqueId) }) {
                                                    Icon(
                                                        imageVector = Icons.Default.Refresh,
                                                        contentDescription = stringResource(R.string.retry),
                                                        tint = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            } else {
                                                IconButton(onClick = {
                                                    if (isPaused) onResumeTransfer(transfer.remoteUniqueId)
                                                    else onPauseTransfer(transfer.remoteUniqueId)
                                                }) {
                                                    Icon(
                                                        imageVector = if (isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                                        contentDescription = null, tint = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                            }
                                            IconButton(onClick = { onCancelTransfer(transfer.remoteUniqueId) }) {
                                                Icon(Icons.Default.Close, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        LinearProgressIndicator(progress = { transfer.progress }, modifier = Modifier.fillMaxWidth())
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) }
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryFolderTabsRow(
    virtualFolders: List<DriveItem.Folder>,
    selectedFolderId: String,
    sortOrder: SortOrder,
    onSelectFolder: (String) -> Unit,
    onSetSortOrder: (SortOrder) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier.fillMaxWidth()) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 4.dp),
            modifier = Modifier.weight(1f)
        ) {
            item {
                val isAll = selectedFolderId == "ALL"
                FilterChip(
                    selected = isAll, onClick = { onSelectFolder("ALL") }, label = { Text(stringResource(R.string.filter_all)) },
                    leadingIcon = if (isAll) { { Icon(Icons.Default.Check, null, modifier = Modifier.size(FilterChipDefaults.IconSize)) } } else null
                )
            }
            items(virtualFolders, key = { it.virtualId ?: it.id.toString() }) { folder ->
                val vId = folder.virtualId ?: "0"
                val isSelected = selectedFolderId == vId
                FilterChip(
                    selected = isSelected, onClick = { onSelectFolder(vId) }, label = { Text(folder.name) },
                    leadingIcon = {
                        Icon(
                            if (isSelected) Icons.Default.Check else Icons.Default.Folder,
                            contentDescription = null, modifier = Modifier.size(FilterChipDefaults.IconSize)
                        )
                    }
                )
            }
        }

        var showSortMenu by remember { mutableStateOf(false) }
        Box {
            IconButton(onClick = { showSortMenu = true }) { Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = "Sort") }
            DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.sort_name)) },
                    onClick = { onSetSortOrder(SortOrder.NAME); showSortMenu = false },
                    leadingIcon = { if (sortOrder == SortOrder.NAME) Icon(Icons.Default.Check, null) }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.sort_date)) },
                    onClick = { onSetSortOrder(SortOrder.DATE); showSortMenu = false },
                    leadingIcon = { if (sortOrder == SortOrder.DATE) Icon(Icons.Default.Check, null) }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.sort_size)) },
                    onClick = { onSetSortOrder(SortOrder.SIZE); showSortMenu = false },
                    leadingIcon = { if (sortOrder == SortOrder.SIZE) Icon(Icons.Default.Check, null) }
                )
            }
        }
    }
}

@Composable
fun GoogleFilesDashboardSection(
    totalStorageUsedFlow: StateFlow<Long>,
    allFilesFlow: StateFlow<List<DriveItem.File>>,
    recentFilesFlow: StateFlow<List<DriveItem.File>>,
    transfersFlow: StateFlow<Map<String, TransferInfo>>,
    onSelectFilter: (FilterType) -> Unit,
    onSelectCustom: (CustomCategory) -> Unit,
    onOpenFile: (DriveItem.File) -> Unit,
    onShareFile: (DriveItem.File) -> Unit,
    onDownloadFile: (DriveItem.File) -> Unit,
    onSaveAsPhone: (String, String) -> Unit,
    onStarFile: (DriveItem.File) -> Unit,
    onRemoveRecent: (Long) -> Unit,
    onNavigateToStarred: () -> Unit,
    onNavigateToSafeFolder: () -> Unit,
    onNavigateToCloudAnalysis: () -> Unit
) {
    // P1-12: এই সেকশনে লাগে এমন state গুলো এখানেই collect হয়
    val totalStorageUsed by totalStorageUsedFlow.collectAsState()
    val allFiles by allFilesFlow.collectAsState()
    val recentFiles by recentFilesFlow.collectAsState()
    val transfers by transfersFlow.collectAsState()

    // মেমোরি ক্যাশড সাইজ ক্যালকুলেশন (মেইন থ্রেডে কোনো File.exists() কল হবে না)
    val sizes = remember(allFiles) {
        var vid = 0L
        var img = 0L
        var aud = 0L
        var app = 0L
        var dl = 0L
        var total = 0L

        for (f in allFiles) {
            total += f.size
            if (!f.localPath.isNullOrEmpty()) dl += f.size
            when {
                f.mimeType.startsWith("video/") -> vid += f.size
                f.mimeType.startsWith("image/") -> img += f.size
                f.mimeType.startsWith("audio/") -> aud += f.size
                f.mimeType.contains("android.package-archive") || f.name.endsWith(".apk", true) -> app += f.size
            }
        }
        val doc = (total - (vid + img + aud + app)).coerceAtLeast(0L)
        longArrayOf(dl, img, vid, aud, doc, app)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.recents),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp),
                color = MaterialTheme.colorScheme.onSurface
            )
            if (recentFiles.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.see_all),
                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onSelectCustom(CustomCategory.RECENTS) }
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                )
            }
        }

        if (recentFiles.isEmpty()) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth().height(110.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = stringResource(R.string.recents_empty),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                items(recentFiles.take(10), key = { it.selectionKey() }) { file ->
                    val activeTransfer = findItemTransfer(transfers, file)
                    RecentOpenedFileCard(
                        file = file, activeTransfer = activeTransfer,
                        onClick = { onOpenFile(file) },
                        onShareClick = { onShareFile(file) },
                        onDownloadClick = { onDownloadFile(file) },
                        onSaveAsPhoneClick = { if (!file.localPath.isNullOrEmpty()) onSaveAsPhone(file.localPath, file.name) },
                        onStarClick = { onStarFile(file) },
                        onRemoveRecentClick = { onRemoveRecent(file.id) }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        Text(
            text = stringResource(R.string.categories),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                GoogleFilesCategoryCard(
                    title = stringResource(R.string.downloads),
                    subtitle = FileUtils.formatSize(sizes[0]),
                    icon = Icons.Default.Download,
                    accentColor = FileTypeArchive,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectCustom(CustomCategory.DOWNLOADS) }
                )
                GoogleFilesCategoryCard(
                    title = stringResource(R.string.category_images),
                    subtitle = FileUtils.formatSize(sizes[1]),
                    icon = Icons.Outlined.Image,
                    accentColor = FileTypeImage,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectFilter(FilterType.PHOTOS) }
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                GoogleFilesCategoryCard(
                    title = stringResource(R.string.category_videos),
                    subtitle = FileUtils.formatSize(sizes[2]),
                    icon = Icons.Outlined.Movie,
                    accentColor = FileTypeVideo,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectFilter(FilterType.VIDEOS) }
                )
                GoogleFilesCategoryCard(
                    title = stringResource(R.string.category_audio),
                    subtitle = FileUtils.formatSize(sizes[3]),
                    icon = Icons.Default.MusicNote,
                    accentColor = FileTypeAudio,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectFilter(FilterType.AUDIO) }
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                GoogleFilesCategoryCard(
                    title = stringResource(R.string.category_documents),
                    subtitle = FileUtils.formatSize(sizes[4]),
                    icon = Icons.Default.Description,
                    accentColor = FileTypeText,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectFilter(FilterType.DOCUMENTS) }
                )
                GoogleFilesCategoryCard(
                    title = stringResource(R.string.apps),
                    subtitle = FileUtils.formatSize(sizes[5]),
                    icon = Icons.Default.Apps,
                    accentColor = FileTypeApk,
                    modifier = Modifier.weight(1f),
                    onClick = { onSelectCustom(CustomCategory.APPS) }
                )
            }
        }

        Spacer(modifier = Modifier.height(26.dp))

        Text(
            text = stringResource(R.string.collections),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            GoogleFilesCollectionCard(
                title = stringResource(R.string.starred), icon = Icons.Outlined.StarOutline,
                accentColor = StarredGold, modifier = Modifier.weight(1f),
                onClick = onNavigateToStarred
            )
            GoogleFilesCollectionCard(
                title = stringResource(R.string.safe_folder), icon = Icons.Outlined.Lock,
                accentColor = SafeFolderBlue, modifier = Modifier.weight(1f),
                onClick = onNavigateToSafeFolder
            )
        }

        Spacer(modifier = Modifier.height(26.dp))

        Text(
            text = stringResource(R.string.all_storage),
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, letterSpacing = 0.3.sp),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
            GoogleFilesStorageCard(
                title = stringResource(R.string.telegram_cloud),
                subtitle = stringResource(R.string.storage_used_unlimited, FileUtils.formatSize(totalStorageUsed)),
                icon = Icons.Default.CloudQueue,
                accentColor = TelegramCloudCyan,
                modifier = Modifier.weight(1f),
                onClick = { onSelectCustom(CustomCategory.ALL_STORAGE) }
            )
            GoogleFilesStorageCard(
                title = stringResource(R.string.cloud_analysis_title),
                subtitle = stringResource(R.string.files_stored_count, allFiles.size),
                icon = Icons.Default.Storage,
                accentColor = CloudAnalysisIndigo,
                modifier = Modifier.weight(1f),
                onClick = onNavigateToCloudAnalysis
            )
        }
    }
}

@Composable
fun RecentOpenedFileCard(
    file: DriveItem.File,
    activeTransfer: TransferInfo? = null,
    onClick: () -> Unit,
    onShareClick: () -> Unit,
    onDownloadClick: () -> Unit,
    onSaveAsPhoneClick: () -> Unit = {},
    onStarClick: () -> Unit,
    onRemoveRecentClick: () -> Unit
) {
    var showMenu by remember { mutableStateOf(false) }
    val (icon, accent) = getFileIconAndColor(file)
    val thumbnailModel = file.thumbnailPath?.takeIf { it.isNotEmpty() } ?: file.localPath?.takeIf { it.isNotEmpty() }
    val isDownloaded = !file.localPath.isNullOrEmpty()

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(colors = listOf(accent.copy(alpha = 0.35f), MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)))
        ),
        modifier = Modifier.width(172.dp).height(210.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            if (thumbnailModel != null) {
                AsyncImage(
                    // P1-13: thumbnailPath-ই মডেল (উপরে ঠিক করা আছে); ছোট সাইজে ডিকোড + placeholder/error
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(thumbnailModel)
                        .size(Size(360, 440))
                        .placeholder(R.drawable.ic_mycloud_logo)
                        .error(R.drawable.ic_mycloud_logo)
                        .crossfade(true)
                        .build(),
                    contentDescription = file.name,
                    modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop
                )
                Box(
                    modifier = Modifier.fillMaxSize().background(
                        Brush.verticalGradient(colors = listOf(Color.Black.copy(alpha = 0.15f), Color.Black.copy(alpha = 0.72f)))
                    )
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize().background(
                        Brush.radialGradient(colors = listOf(accent.copy(alpha = 0.22f), Color.Transparent))
                    ),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(shape = CircleShape, color = accent.copy(alpha = 0.16f), modifier = Modifier.size(64.dp)) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(imageVector = icon, contentDescription = null, tint = accent, modifier = Modifier.size(34.dp))
                        }
                    }
                }
            }

            if (file.mimeType.startsWith("video/") && activeTransfer == null) {
                Icon(
                    imageVector = Icons.Default.PlayCircleFilled, contentDescription = null,
                    tint = Color.White.copy(alpha = 0.85f), modifier = Modifier.size(38.dp).align(Alignment.Center)
                )
            }

            if (activeTransfer != null) {
                val pct = (activeTransfer.progress * 100).toInt().coerceIn(0, 100)
                Box(
                    modifier = Modifier.fillMaxSize().background(Color.Black.copy(alpha = 0.6f)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        CircularProgressIndicator(
                            progress = { activeTransfer.progress },
                            color = AccentCyan, strokeWidth = 3.dp, modifier = Modifier.size(44.dp)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(text = "$pct%", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            Box(modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)) {
                Surface(
                    shape = CircleShape, color = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
                    modifier = Modifier.size(34.dp)
                ) {
                    IconButton(onClick = { showMenu = true }, modifier = Modifier.fillMaxSize()) {
                        Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.more), tint = MaterialTheme.colorScheme.onSurface, modifier = Modifier.size(18.dp))
                    }
                }

                DropdownMenu(expanded = showMenu, onDismissRequest = { showMenu = false }) {
                    DropdownMenuItem(
                        text = { Text(if (file.isStarred) stringResource(R.string.remove_star) else stringResource(R.string.add_star)) },
                        onClick = { showMenu = false; onStarClick() },
                        leadingIcon = { Icon(if (file.isStarred) Icons.Default.Star else Icons.Outlined.StarOutline, null) }
                    )
                    if (isDownloaded) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.save_as_phone)) },
                            onClick = { showMenu = false; onSaveAsPhoneClick() },
                            leadingIcon = { Icon(Icons.Default.PhoneAndroid, null) }
                        )
                    } else {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.download)) },
                            onClick = { showMenu = false; onDownloadClick() },
                            leadingIcon = { Icon(Icons.Default.Download, null) }
                        )
                    }
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.share)) },
                        onClick = { showMenu = false; onShareClick() },
                        leadingIcon = { Icon(Icons.Default.Share, null) }
                    )
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.remove_from_recents)) },
                        onClick = { showMenu = false; onRemoveRecentClick() },
                        leadingIcon = { Icon(Icons.Default.Close, null) }
                    )
                }
            }

            Column(modifier = Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(14.dp)) {
                Text(
                    text = file.name,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = if (thumbnailModel != null) Color.White else MaterialTheme.colorScheme.onSurface,
                    maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = FileUtils.formatSize(file.size),
                    style = MaterialTheme.typography.labelSmall,
                    color = if (thumbnailModel != null) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun GoogleFilesCategoryCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(colors = listOf(accentColor.copy(alpha = 0.35f), MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.15f)))
        ),
        modifier = modifier.height(72.dp)
    ) {
        Row(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = RoundedCornerShape(13.dp), color = accentColor.copy(alpha = 0.16f), modifier = Modifier.size(42.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                    color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle, style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1
                )
            }
        }
    }
}

@Composable
fun GoogleFilesCollectionCard(
    title: String,
    icon: ImageVector,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(colors = listOf(accentColor.copy(alpha = 0.35f), MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.15f)))
        ),
        modifier = modifier.height(64.dp)
    ) {
        Row(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = RoundedCornerShape(12.dp), color = accentColor.copy(alpha = 0.16f), modifier = Modifier.size(38.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(20.dp))
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.SemiBold),
                color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun GoogleFilesStorageCard(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
        border = BorderStroke(
            1.dp,
            Brush.linearGradient(colors = listOf(accentColor.copy(alpha = 0.4f), MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.15f)))
        ),
        modifier = modifier.height(76.dp)
    ) {
        Row(modifier = Modifier.fillMaxSize().padding(horizontal = 14.dp), verticalAlignment = Alignment.CenterVertically) {
            Surface(shape = RoundedCornerShape(13.dp), color = accentColor.copy(alpha = 0.16f), modifier = Modifier.size(42.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(22.dp))
                }
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle, style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun NewActionItem(icon: ImageVector, label: String, onClick: () -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.clickable(onClick = onClick).padding(16.dp)
    ) {
        Surface(color = MaterialTheme.colorScheme.secondaryContainer, shape = CircleShape, modifier = Modifier.size(56.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = MaterialTheme.colorScheme.onSecondaryContainer)
            }
        }
        Spacer(Modifier.height(8.dp))
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
fun FilterSortRow(
    filterType: FilterType,
    customCategory: CustomCategory = CustomCategory.NONE,
    sortOrder: SortOrder,
    onSetFilterType: (FilterType) -> Unit,
    onSetCustomCategory: (CustomCategory) -> Unit = {},
    onSetSortOrder: (SortOrder) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = modifier.fillMaxWidth()) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 4.dp),
            modifier = Modifier.weight(1f)
        ) {
            item {
                val isAllSelected = filterType == FilterType.ALL && customCategory == CustomCategory.NONE
                FilterChip(
                    selected = isAllSelected, onClick = { onSetFilterType(FilterType.ALL) },
                    label = { Text(stringResource(R.string.filter_all)) },
                    leadingIcon = if (isAllSelected) { { Icon(Icons.Default.Check, null, modifier = Modifier.size(FilterChipDefaults.IconSize)) } } else null
                )
            }
            val standardCategories = listOf(FilterType.VIDEOS, FilterType.AUDIO, FilterType.PHOTOS, FilterType.DOCUMENTS)
            items(standardCategories) { category ->
                val isSelected = customCategory == CustomCategory.NONE && filterType == category
                FilterChip(
                    selected = isSelected, onClick = { onSetFilterType(category) },
                    label = {
                        Text(
                            when (category) {
                                FilterType.PHOTOS -> stringResource(R.string.filter_photos)
                                FilterType.VIDEOS -> stringResource(R.string.filter_videos)
                                FilterType.AUDIO -> stringResource(R.string.filter_audio)
                                FilterType.DOCUMENTS -> stringResource(R.string.filter_documents)
                                else -> ""
                            }
                        )
                    },
                    leadingIcon = if (isSelected) { { Icon(Icons.Default.Check, null, modifier = Modifier.size(FilterChipDefaults.IconSize)) } } else null
                )
            }
        }

        var showSortMenu by remember { mutableStateOf(false) }
        Box {
            IconButton(onClick = { showSortMenu = true }) { Icon(Icons.AutoMirrored.Filled.Sort, contentDescription = "Sort") }
            DropdownMenu(expanded = showSortMenu, onDismissRequest = { showSortMenu = false }) {
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.sort_name)) },
                    onClick = { onSetSortOrder(SortOrder.NAME); showSortMenu = false },
                    leadingIcon = { if (sortOrder == SortOrder.NAME) Icon(Icons.Default.Check, null) }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.sort_date)) },
                    onClick = { onSetSortOrder(SortOrder.DATE); showSortMenu = false },
                    leadingIcon = { if (sortOrder == SortOrder.DATE) Icon(Icons.Default.Check, null) }
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.sort_size)) },
                    onClick = { onSetSortOrder(SortOrder.SIZE); showSortMenu = false },
                    leadingIcon = { if (sortOrder == SortOrder.SIZE) Icon(Icons.Default.Check, null) }
                )
            }
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun DriveListItem(
    item: DriveItem,
    isSelected: Boolean,
    activeTransfer: TransferInfo? = null,
    matchedInContent: Boolean = false,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onStarClick: () -> Unit,
    onShareClick: () -> Unit,
    onDownloadClick: () -> Unit,
    onSaveAsPhoneClick: (() -> Unit)? = null,
    onRenameClick: (() -> Unit)? = null,
    onMoveClick: (() -> Unit)? = null,
    onDeleteClick: (() -> Unit)? = null
) {
    val (icon, color) = getFileIconAndColor(item)
    val isSecure = (item is DriveItem.Folder && item.isSecure) || (item is DriveItem.File && item.isEncrypted)
    val isDownloaded = item is DriveItem.File && !item.localPath.isNullOrEmpty()

    ListItem(
        headlineContent = { 
            Text(text = item.name, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        },
        supportingContent = {
            if (activeTransfer != null) {
                val pct = (activeTransfer.progress * 100).toInt().coerceIn(0, 100)
                Column(modifier = Modifier.padding(top = 4.dp)) {
                    Text(
                        text = "${activeTransfer.status} • $pct% (${FileUtils.formatSize(activeTransfer.downloadedSize)} / ${FileUtils.formatSize(activeTransfer.totalSize)})",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(
                        progress = { activeTransfer.progress },
                        modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp))
                    )
                }
            } else if (item is DriveItem.File) {
                // Batch 7b: content hits are marked "in file text".
                val sizeText = if (isDownloaded) stringResource(R.string.downloaded_size, FileUtils.formatSize(item.size)) else FileUtils.formatSize(item.size)
                Text(
                    text = if (matchedInContent) "$sizeText • ${stringResource(R.string.search_matched_in_content)}" else sizeText,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (matchedInContent || isDownloaded) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(stringResource(R.string.folder), style = MaterialTheme.typography.bodySmall)
            }
        },
        leadingContent = {
            Surface(
                color = if (item is DriveItem.Folder) MaterialTheme.colorScheme.primaryContainer else color.copy(alpha = 0.14f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(46.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    val thumbnailModel = if (item is DriveItem.File) {
                        item.thumbnailPath?.takeIf { it.isNotEmpty() } ?: item.localPath?.takeIf { it.isNotEmpty() }
                    } else null

                    if (thumbnailModel != null) {
                        Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
                        AsyncImage(
                            // P1-13: ছোট সাইজে ডিকোড + placeholder/error
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(thumbnailModel)
                                .size(Size(128, 128))
                                .placeholder(R.drawable.ic_mycloud_logo)
                                .error(R.drawable.ic_mycloud_logo)
                                .crossfade(true)
                                .build(),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(12.dp)),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(imageVector = icon, contentDescription = null, tint = color)
                    }
                }
            }
        },
        trailingContent = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (isSelected) {
                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                }
                var showItemMenu by remember { mutableStateOf(false) }
                var showInfoDialog by remember { mutableStateOf(false) }
                IconButton(onClick = { showItemMenu = true }) { Icon(Icons.Default.MoreVert, contentDescription = stringResource(R.string.more)) }

                DriveItemMenu(
                    item = item,
                    isDownloaded = isDownloaded,
                    expanded = showItemMenu,
                    onDismissRequest = { showItemMenu = false },
                    onShareClick = onShareClick,
                    onStarClick = onStarClick,
                    onInfoClick = { showInfoDialog = true },
                    onRenameClick = onRenameClick,
                    onMoveClick = onMoveClick,
                    onSaveAsPhoneClick = onSaveAsPhoneClick,
                    onDownloadClick = onDownloadClick,
                    onDeleteClick = onDeleteClick
                )
                if (showInfoDialog) InfoDialog(item = item, onDismiss = { showInfoDialog = false })
            }
        },
        modifier = Modifier
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surface)
    )
}

@OptIn(ExperimentalMaterial3Api::class, androidx.compose.foundation.ExperimentalFoundationApi::class)
@Composable
fun DriveGridItem(
    item: DriveItem,
    isSelected: Boolean,
    activeTransfer: TransferInfo? = null,
    matchedInContent: Boolean = false,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    onStarClick: () -> Unit,
    onShareClick: () -> Unit,
    onDownloadClick: () -> Unit,
    onSaveAsPhoneClick: (() -> Unit)? = null,
    onRenameClick: (() -> Unit)? = null,
    onMoveClick: (() -> Unit)? = null,
    onDeleteClick: (() -> Unit)? = null
) {
    var showItemMenu by remember { mutableStateOf(false) }
    var showInfoDialog by remember { mutableStateOf(false) }
    val (icon, color) = getFileIconAndColor(item)
    val isSecure = (item is DriveItem.Folder && item.isSecure) || (item is DriveItem.File && item.isEncrypted)
    val isDownloaded = item is DriveItem.File && !item.localPath.isNullOrEmpty()

    OutlinedCard(
        modifier = Modifier.fillMaxWidth().combinedClickable(onClick = onClick, onLongClick = onLongClick),
        shape = RoundedCornerShape(18.dp),
        border = BorderStroke(1.dp, color.copy(alpha = 0.3f)),
        colors = CardDefaults.outlinedCardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
        )
    ) {
        Box {
            Column(modifier = Modifier.padding(14.dp).fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.size(68.dp).background(color.copy(alpha = 0.14f), RoundedCornerShape(14.dp))
                ) {
                    val thumbnailModel = if (item is DriveItem.File) {
                        item.thumbnailPath?.takeIf { it.isNotEmpty() } ?: item.localPath?.takeIf { it.isNotEmpty() }
                    } else null

                    if (thumbnailModel != null) {
                        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(32.dp), tint = color)
                        AsyncImage(
                            // P1-13: ছোট সাইজে ডিকোড + placeholder/error
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(thumbnailModel)
                                .size(Size(192, 192))
                                .placeholder(R.drawable.ic_mycloud_logo)
                                .error(R.drawable.ic_mycloud_logo)
                                .crossfade(true)
                                .build(),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(14.dp)),
                            contentScale = ContentScale.Crop
                        )
                    } else {
                        Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(34.dp), tint = color)
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                if (activeTransfer != null) {
                    val pct = (activeTransfer.progress * 100).toInt().coerceIn(0, 100)
                    LinearProgressIndicator(
                        progress = { activeTransfer.progress },
                        modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp))
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("$pct%", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                        maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f)
                    )
                    Box {
                        IconButton(onClick = { showItemMenu = true }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Default.MoreVert, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                        DriveItemMenu(
                            item = item,
                            isDownloaded = isDownloaded,
                            expanded = showItemMenu,
                            onDismissRequest = { showItemMenu = false },
                            onShareClick = onShareClick,
                            onStarClick = onStarClick,
                            onInfoClick = { showInfoDialog = true },
                            onRenameClick = onRenameClick,
                            onMoveClick = onMoveClick,
                            onSaveAsPhoneClick = onSaveAsPhoneClick,
                            onDownloadClick = onDownloadClick,
                            onDeleteClick = onDeleteClick
                        )
                    }
                }
                if (matchedInContent) {
                    // Batch 7b: content hits are marked "in file text".
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = stringResource(R.string.search_matched_in_content),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            if (isSelected) {
                Icon(Icons.Default.CheckCircle, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.align(Alignment.TopEnd).padding(8.dp))
            }
        }
    }
    if (showInfoDialog) InfoDialog(item = item, onDismiss = { showInfoDialog = false })
}

@Composable
fun InfoDialog(item: DriveItem, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.item_info)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(stringResource(R.string.name_label, item.name), style = MaterialTheme.typography.bodyMedium)
                if (item is DriveItem.File) {
                    Text(stringResource(R.string.size_label, FileUtils.formatSize(item.size)), style = MaterialTheme.typography.bodyMedium)
                    Text(stringResource(R.string.type_label, item.mimeType), style = MaterialTheme.typography.bodyMedium)
                    Text(
                        stringResource(
                            R.string.status_label, 
                            if (!item.localPath.isNullOrEmpty()) stringResource(R.string.available_offline) else stringResource(R.string.cloud_only)
                        ), 
                        style = MaterialTheme.typography.bodyMedium
                    )
                } else {
                    Text(stringResource(R.string.type_label, stringResource(R.string.folder)), style = MaterialTheme.typography.bodyMedium)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}

/**
 * M29: the destination picker for Move. Lists the root ("Home") plus every
 * virtual folder; secure folders are not in virtualFolders, so a file can
 * never be moved into the Safe Folder by accident.
 */
@Composable
private fun MoveToFolderDialog(
    virtualFolders: List<DriveItem.Folder>,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var selectedFolderId by remember { mutableStateOf("0") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.move_to_folder)) },
        text = {
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { selectedFolderId = "0" }.padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = selectedFolderId == "0", onClick = { selectedFolderId = "0" })
                        Text(stringResource(R.string.home), style = MaterialTheme.typography.bodyMedium)
                    }
                }
                items(virtualFolders) { folder ->
                    val folderId = folder.virtualId ?: return@items
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable { selectedFolderId = folderId }.padding(vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(selected = selectedFolderId == folderId, onClick = { selectedFolderId = folderId })
                        Text(folder.name, style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selectedFolderId) }) { Text(stringResource(R.string.move)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        }
    )
}

@Composable
fun ShareDialog(
    item: DriveItem,
    onDismiss: () -> Unit,
    onGetInviteLink: (Long, (String?) -> Unit) -> Unit,
    onGetMembers: (Long, (List<TdApi.User>) -> Unit) -> Unit,
    onShareFile: (String, Long, (Boolean, String?) -> Unit) -> Unit
) {
    val context = LocalContext.current
    var shareToPhone by remember { mutableStateOf("") }
    var isSharingFile by remember { mutableStateOf(false) }

    // P1-15: folder share state. The dialog used to render nothing at all for
    // folders (empty text + no confirm button) even though the invite-link and
    // member callbacks were already passed in. Folders shown in the app are
    // virtual folders (local manifest/Room only, no Telegram chat behind
    // them), so no Telegram invite link can exist for them — that case shows
    // a clear message instead of a failing lookup.
    var inviteLink by remember { mutableStateOf<String?>(null) }
    var isLoadingLink by remember { mutableStateOf(false) }
    var members by remember { mutableStateOf<List<TdApi.User>>(emptyList()) }
    var membersLoaded by remember { mutableStateOf(false) }

    val folder = item as? DriveItem.Folder
    LaunchedEffect(item) {
        if (folder != null) {
            if (folder.isVirtual) {
                membersLoaded = true
            } else {
                isLoadingLink = true
                onGetInviteLink(folder.telegramChatId) { link ->
                    inviteLink = link
                    isLoadingLink = false
                }
                onGetMembers(folder.telegramChatId) { users ->
                    members = users
                    membersLoaded = true
                }
            }
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(if (item is DriveItem.Folder) Icons.Default.Folder else Icons.Default.InsertDriveFile, null, tint = MaterialTheme.colorScheme.primary)
                Spacer(Modifier.width(12.dp))
                Text(stringResource(R.string.share_item, item.name), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                if (item is DriveItem.File) {
                    Text(stringResource(R.string.share_to_telegram), style = MaterialTheme.typography.labelLarge)
                    OutlinedTextField(
                        value = shareToPhone, onValueChange = { shareToPhone = it },
                        placeholder = { Text(stringResource(R.string.phone_placeholder)) },
                        modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        singleLine = true, leadingIcon = { Icon(Icons.Default.Phone, null) }
                    )
                    if (isSharingFile) LinearProgressIndicator(Modifier.fillMaxWidth())
                } else if (folder != null) {
                    Text(stringResource(R.string.private_share_link), style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(4.dp))
                    when {
                        isLoadingLink -> Text(stringResource(R.string.loading), style = MaterialTheme.typography.bodyMedium)
                        inviteLink != null -> Text(inviteLink!!, style = MaterialTheme.typography.bodyMedium)
                        else -> Text(stringResource(R.string.link_gen_failed), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.error)
                    }
                    if (folder.isVirtual) {
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "This folder lives only inside the app, so it has no Telegram invite link to share.",
                            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Text(stringResource(R.string.people_with_access), style = MaterialTheme.typography.labelLarge)
                    Spacer(Modifier.height(4.dp))
                    if (!membersLoaded) {
                        Text(stringResource(R.string.loading), style = MaterialTheme.typography.bodyMedium)
                    } else if (members.isEmpty()) {
                        Text(stringResource(R.string.no_one_joined), style = MaterialTheme.typography.bodyMedium)
                    } else {
                        members.forEach { user ->
                            val displayName = "${user.firstName} ${user.lastName}".trim().ifEmpty { user.phoneNumber.ifEmpty { "ID ${user.id}" } }
                            Text(displayName, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            }
        },
        confirmButton = {
            if (item is DriveItem.File) {
                Button(
                    onClick = {
                        if (shareToPhone.isNotBlank()) {
                            isSharingFile = true
                            onShareFile(shareToPhone, item.id) { success, error ->
                                isSharingFile = false
                                if (success) {
                                    Toast.makeText(context, context.getString(R.string.share_success), Toast.LENGTH_SHORT).show()
                                    onDismiss()
                                } else {
                                    Toast.makeText(context, context.getString(R.string.failed_with_error, error ?: ""), Toast.LENGTH_LONG).show()
                                }
                            }
                        }
                    },
                    enabled = !isSharingFile && shareToPhone.isNotBlank()
                ) { Text(stringResource(R.string.send)) }
            } else if (folder != null) {
                Button(
                    onClick = {
                        inviteLink?.let { link ->
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            clipboard.setPrimaryClip(ClipData.newPlainText("MyCloud invite link", link))
                            Toast.makeText(context, context.getString(R.string.copy_success), Toast.LENGTH_SHORT).show()
                            onDismiss()
                        }
                    },
                    enabled = inviteLink != null
                ) { Text(stringResource(R.string.copy)) }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) }
        }
    )
}

/**
 * C3: a phone original queued for auto-delete after its manual upload.
 * [preExistingCount] is how many cloud files with the same name and size
 * already existed when the upload started, so an older copy never
 * triggers the delete — only a newly arrived one does. If the file never
 * shows up (cancelled / failed / split upload whose cloud rows differ),
 * the original is simply kept: deleting late is safe, deleting early
 * loses the file.
 */
private data class PendingOriginalDelete(
    val uri: Uri,
    val fileName: String,
    val fileSize: Long,
    val preExistingCount: Int
)

@Composable
private fun PendingOriginalDeleteWatcher(
    pendingDeletes: List<PendingOriginalDelete>,
    allCloudFilesFlow: StateFlow<List<DriveItem.File>>,
    onConfirmed: (PendingOriginalDelete) -> Unit
) {
    // Collected only here, so cloud-list changes do not recompose the
    // whole Home screen (see the P1-12 note on HomeScreen).
    val cloudFiles by allCloudFilesFlow.collectAsState()
    LaunchedEffect(cloudFiles, pendingDeletes) {
        if (pendingDeletes.isEmpty()) return@LaunchedEffect
        pendingDeletes.forEach { pending ->
            val matching = cloudFiles.count { it.name == pending.fileName && it.size == pending.fileSize }
            if (matching > pending.preExistingCount) {
                onConfirmed(pending)
            }
        }
    }
}

private fun deleteOriginalUriFromPhone(context: Context, uri: Uri) {
    try {
        if (DocumentsContract.isDocumentUri(context, uri)) {
            DocumentsContract.deleteDocument(context.contentResolver, uri)
            return
        }
    } catch (e: Exception) { Log.w("HomeScreen", "deleteOriginalUriFromPhone: deleteDocument failed", e) }
    try {
        context.contentResolver.delete(uri, null, null)
    } catch (e: Exception) { Log.w("HomeScreen", "deleteOriginalUriFromPhone: contentResolver.delete failed", e) }
}

