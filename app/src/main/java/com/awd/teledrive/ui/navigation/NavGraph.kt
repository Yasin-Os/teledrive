package com.awd.teledrive.ui.navigation

import androidx.compose.animation.ExitTransition
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.PermMedia
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.awd.teledrive.R
import com.awd.teledrive.data.repository.DriveRepository
import com.awd.teledrive.domain.model.DriveItem
import com.awd.teledrive.ui.livebg.SuppressLiveBackground
import com.awd.teledrive.ui.screens.auth.ApiCredentialsWebViewScreen
import com.awd.teledrive.ui.screens.auth.LoginScreen
import com.awd.teledrive.ui.screens.home.HomeScreen
import com.awd.teledrive.ui.screens.home.HomeViewModel
import com.awd.teledrive.ui.screens.logs.LogsScreen
import com.awd.teledrive.ui.screens.media.MediaScreen
import com.awd.teledrive.ui.screens.preview.PdfViewerScreen
import com.awd.teledrive.ui.screens.preview.PreviewScreen
import com.awd.teledrive.ui.screens.preview.TextViewerScreen
import com.awd.teledrive.ui.screens.preview.VideoPlayerScreen
import com.awd.teledrive.ui.screens.security.CreateSafeFolderPinDialog
import com.awd.teledrive.ui.screens.security.MasterPasswordScreen
import com.awd.teledrive.ui.screens.security.SafeFolderUnlockDialog
import com.awd.teledrive.ui.screens.security.SecureStorageLockedGate
import com.awd.teledrive.ui.screens.security.SecureStorageScreen
import com.awd.teledrive.ui.screens.security.SecurityViewModel
import com.awd.teledrive.ui.screens.security.activitySecurityViewModel
import com.awd.teledrive.ui.screens.settings.AboutScreen
import com.awd.teledrive.ui.screens.settings.BackupSettingsScreen
import com.awd.teledrive.ui.screens.settings.CacheDetailsScreen
import com.awd.teledrive.ui.screens.settings.CloudAnalysisScreen
import com.awd.teledrive.ui.screens.settings.SettingsScreen
import com.awd.teledrive.ui.screens.insights.BackupHealthScreen
import com.awd.teledrive.ui.screens.insights.DuplicateFinderScreen
import com.awd.teledrive.ui.screens.insights.StorageAnalyzerScreen
import com.awd.teledrive.ui.screens.starred.StarredScreen
import com.awd.teledrive.ui.screens.transfers.TransfersScreen
import android.net.Uri
import java.io.File

sealed class Screen(val route: String, val icon: ImageVector? = null, val labelRes: Int? = null) {
    object Security : Screen("security")
    object Login : Screen("login")
    object ApiCredentialsWebView : Screen("api_credentials_webview")
    object Home : Screen("home", Icons.Default.Home, R.string.home)
    object Starred : Screen("starred", Icons.Default.Star, R.string.starred)
    object Media : Screen("media", Icons.Default.PermMedia, R.string.media)
    object Transfers : Screen("transfers", Icons.Default.SwapVert, R.string.transfers)
    object Settings : Screen("settings", Icons.Default.Settings, R.string.settings)
    object About : Screen("about")
    object CacheDetails : Screen("cache_details")
    object CloudAnalysis : Screen("cloud_analysis")
    object StorageAnalyzer : Screen("storage_analyzer")
    object DuplicateFinder : Screen("duplicate_finder")
    object BackupHealth : Screen("backup_health")
    object Logs : Screen("logs")
    object BackupSettings : Screen("backup_settings")
    object SecureStorage : Screen("secure_storage")
    object Preview : Screen("preview/{chatId}/{fileId}?isMediaOnly={isMediaOnly}&virtualParentId={virtualParentId}") {
        fun createRoute(chatId: Long, fileId: Long, isMediaOnly: Boolean = false, virtualParentId: String = "0") = 
            "preview/$chatId/$fileId?isMediaOnly=$isMediaOnly&virtualParentId=$virtualParentId"
    }
    // H15: use RFC 3986 percent-encoding (Uri.encode) rather than form-urlencoded
    // URLEncoder.encode, and let Navigation Compose decode once on extraction.
    // This preserves literal '+', '%', spaces, and '|' in file names and tdstream URIs.
    object VideoPlayer : Screen("video_player/{path}") {
        fun createRoute(path: String) = "video_player/${Uri.encode(path)}"
    }
    object PdfViewer : Screen("pdf_viewer/{path}") {
        fun createRoute(path: String) = "pdf_viewer/${Uri.encode(path)}"
    }
    object TextViewer : Screen("text_viewer/{path}") {
        fun createRoute(path: String) = "text_viewer/${Uri.encode(path)}"
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun NavGraph(
    navController: NavHostController,
    securityViewModel: SecurityViewModel = activitySecurityViewModel(),
    onSensitiveScreenChanged: (Boolean) -> Unit = {}
) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    val loginViewModel: com.awd.teledrive.ui.screens.auth.LoginViewModel = hiltViewModel()
    val settingsViewModel: com.awd.teledrive.ui.screens.settings.SettingsViewModel = hiltViewModel()
    
    val isLocked by securityViewModel.isLocked.collectAsState()
    val isSecurityEnabled by securityViewModel.isSecurityEnabled.collectAsState()
    val isSecureModeActive by securityViewModel.isSecureModeActive.collectAsState()
    val loginUiState by loginViewModel.uiState.collectAsState()
    val showCacheWarning by settingsViewModel.showCacheWarning.collectAsState()

    val isSafeFolderPinSet by securityViewModel.isSafeFolderPinSet.collectAsState()
    val isSafeFolderLockEnabled by securityViewModel.isSafeFolderLockEnabled.collectAsState()

    var showSafePinUnlockDialog by remember { mutableStateOf(false) }
    var showCreateSafePinDialog by remember { mutableStateOf(false) }

    // M36: keep FLAG_SECURE active on PIN, Safe Folder, Login, vault-content
    // viewers, PIN dialogs, and whenever App Lock / Vault session is active so
    // sensitive content never leaks into screenshots, recordings, or Recents.
    val currentVirtualParentArg = navBackStackEntry?.arguments?.getString("virtualParentId")
    val currentPathArg = navBackStackEntry?.arguments?.getString("path")
    val isViewingSafeContent = currentVirtualParentArg == DriveRepository.SAFE_SPACE_VIRTUAL_ID ||
        (currentPathArg != null && currentPathArg.contains("vault_preview_tmp"))
    val isSensitiveScreen = isLocked ||
        isSecurityEnabled ||
        isSecureModeActive ||
        showSafePinUnlockDialog ||
        showCreateSafePinDialog ||
        isViewingSafeContent ||
        currentRoute == Screen.Security.route ||
        currentRoute == Screen.SecureStorage.route ||
        currentRoute == Screen.Login.route ||
        currentRoute == Screen.ApiCredentialsWebView.route

    LaunchedEffect(isSensitiveScreen) {
        onSensitiveScreenChanged(isSensitiveScreen)
    }

    // Safe Folder সম্পূর্ণ আলাদা পিন লজিক (শুধুমাত্র পিন কোড, কোনো বায়োমেট্রিক নয়)
    val triggerSafeFolderOpen = {
        if (!isSafeFolderPinSet) {
            showCreateSafePinDialog = true
        } else if (!isSafeFolderLockEnabled) {
            navController.navigate(Screen.SecureStorage.route)
        } else {
            showSafePinUnlockDialog = true
        }
    }

    val openVideoPlayer: (String) -> Unit = { playTarget ->
        if (navController.currentDestination?.route != Screen.VideoPlayer.route) {
            navController.navigate(Screen.VideoPlayer.createRoute(playTarget)) {
                launchSingleTop = true
            }
        }
    }

    val openFileOrPlayVideo: (DriveItem.File, Boolean) -> Unit = { file, isMediaOnly ->
        // H1: never open hidden Safe Folder or encrypted files directly without
        // passing the Safe Folder access gate first.
        val isSafeFile = file.virtualParentId == DriveRepository.SAFE_SPACE_VIRTUAL_ID || file.isEncrypted
        if (isSafeFile && !securityViewModel.isSafeFolderAccessAllowed()) {
            triggerSafeFolderOpen()
        } else {
            val isDirectPlayable = !file.isEncrypted && (file.mimeType.startsWith("video/") || file.mimeType.startsWith("audio/"))
            if (isDirectPlayable) {
                val localFile = file.localPath?.let { File(it) }
                val playTarget = if (localFile != null && localFile.exists()) {
                    localFile.absolutePath
                } else {
                    "tdstream://${file.parentChatId}|${file.id}|${file.telegramFileId}|${file.size}|${file.name}"
                }
                openVideoPlayer(playTarget)
            } else if (navController.currentDestination?.route != Screen.Preview.route) {
                navController.navigate(
                    Screen.Preview.createRoute(
                        chatId = file.parentChatId,
                        fileId = file.id,
                        isMediaOnly = isMediaOnly,
                        virtualParentId = file.virtualParentId ?: "0"
                    )
                ) {
                    launchSingleTop = true
                }
            }
        }
    }

    LaunchedEffect(isLocked, loginUiState, currentRoute) {
        if (isLocked &&
            securityViewModel.isLocked.value &&
            loginUiState is com.awd.teledrive.ui.screens.auth.LoginUiState.Success &&
            currentRoute != Screen.Security.route
        ) {
            navController.navigate(Screen.Security.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    LaunchedEffect(loginUiState, currentRoute) {
        if (currentRoute != null &&
            loginUiState !is com.awd.teledrive.ui.screens.auth.LoginUiState.Success &&
            loginUiState !is com.awd.teledrive.ui.screens.auth.LoginUiState.Loading &&
            currentRoute != Screen.Login.route &&
            currentRoute != Screen.ApiCredentialsWebView.route &&
            currentRoute != Screen.Security.route) {
            HomeViewModel.resetInitialSync()
            securityViewModel.lockSecureMode()
            navController.navigate(Screen.Login.route) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    val bottomNavScreens = listOf(Screen.Home, Screen.Media, Screen.Settings)
    val shouldShowBottomBar = currentRoute in bottomNavScreens.map { it.route } && currentRoute != Screen.SecureStorage.route

    val startDestination = remember {
        if (securityViewModel.isLocked.value) Screen.Security.route else Screen.Login.route
    }

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            if (shouldShowBottomBar) {
                NavigationBar {
                    bottomNavScreens.forEach { screen ->
                        val isHome = screen == Screen.Home
                        NavigationBarItem(
                            icon = { 
                                Box(
                                    modifier = if (isHome) {
                                        Modifier.combinedClickable(
                                            onClick = {
                                                if (currentRoute != screen.route) {
                                                    navController.navigate(screen.route) {
                                                        popUpTo(Screen.Home.route) { saveState = true }
                                                        launchSingleTop = true
                                                        restoreState = true
                                                    }
                                                }
                                            },
                                            onLongClick = { triggerSafeFolderOpen() }
                                        )
                                    } else Modifier
                                ) {
                                    Icon(screen.icon!!, contentDescription = null) 
                                }
                            },
                            label = { Text(stringResource(screen.labelRes!!)) },
                            selected = currentRoute == screen.route,
                            onClick = {
                                if (currentRoute != screen.route) {
                                    navController.navigate(screen.route) {
                                        popUpTo(Screen.Home.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier.padding(
                bottom = if (shouldShowBottomBar) innerPadding.calculateBottomPadding() else 0.dp
            )
        ) {
            composable(Screen.Security.route) {
                SuppressLiveBackground()
                MasterPasswordScreen(
                    onSuccess = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.Security.route) { inclusive = true }
                        }
                    },
                    viewModel = securityViewModel
                )
            }
            composable(Screen.Login.route) {
                SuppressLiveBackground()
                LoginScreen(
                    onLoginSuccess = {
                        val nextRoute = if (securityViewModel.isLocked.value) Screen.Security.route else Screen.Home.route
                        navController.navigate(nextRoute) {
                            popUpTo(Screen.Login.route) { inclusive = true }
                        }
                    },
                    onOpenApiCredentialsWebView = {
                        if (navController.currentDestination?.route != Screen.ApiCredentialsWebView.route) {
                            navController.navigate(Screen.ApiCredentialsWebView.route) {
                                launchSingleTop = true
                            }
                        }
                    }
                )
            }
            composable(Screen.ApiCredentialsWebView.route) {
                SuppressLiveBackground()
                ApiCredentialsWebViewScreen(
                    onClose = {
                        if (navController.currentDestination?.route == Screen.ApiCredentialsWebView.route) {
                            navController.popBackStack()
                        }
                    }
                )
            }
            composable(Screen.Home.route) {
                HomeScreen(
                    onNavigateToTransfers = { navController.navigate(Screen.Transfers.route) },
                    onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                    onNavigateToStarred = { navController.navigate(Screen.Starred.route) },
                    onNavigateToSafeFolder = { triggerSafeFolderOpen() },
                    onNavigateToCloudAnalysis = { navController.navigate(Screen.CloudAnalysis.route) },
                    onNavigateToPreview = { file -> openFileOrPlayVideo(file, false) }
                )
            }
            composable(Screen.Starred.route) {
                val homeEntry = remember(navController) { navController.getBackStackEntry(Screen.Home.route) }
                val homeViewModel: HomeViewModel = hiltViewModel(homeEntry)
                StarredScreen(
                    onBack = { navController.popBackStack() },
                    onNavigateToPreview = { file -> openFileOrPlayVideo(file, false) },
                    onNavigateToFolder = { chatId, virtualId, name ->
                        homeViewModel.navigateToFolder(chatId, virtualId, name)
                        navController.popBackStack()
                    }
                )
            }
            composable(Screen.Media.route) {
                MediaScreen(
                    onNavigateToPreview = { file -> openFileOrPlayVideo(file, true) }
                )
            }
            composable(Screen.Transfers.route) {
                TransfersScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.Settings.route) {
                SettingsScreen(
                    onBack = { navController.popBackStack() },
                    onNavigateToBackupFolders = { navController.navigate(Screen.BackupSettings.route) },
                    onNavigateToLogs = { navController.navigate(Screen.Logs.route) },
                    onNavigateToCacheDetails = { navController.navigate(Screen.CacheDetails.route) },
                    onNavigateToCloudAnalysis = { navController.navigate(Screen.CloudAnalysis.route) },
                    onNavigateToStorageAnalyzer = { navController.navigate(Screen.StorageAnalyzer.route) },
                    onNavigateToDuplicateFinder = { navController.navigate(Screen.DuplicateFinder.route) },
                    onNavigateToBackupHealth = { navController.navigate(Screen.BackupHealth.route) },
                    onNavigateToAbout = { navController.navigate(Screen.About.route) },
                    securityViewModel = securityViewModel
                )
            }
            composable(Screen.About.route) {
                AboutScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.CacheDetails.route) {
                CacheDetailsScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.CloudAnalysis.route) {
                CloudAnalysisScreen(
                    onBack = { navController.popBackStack() },
                    onNavigateToStorageAnalyzer = { navController.navigate(Screen.StorageAnalyzer.route) }
                )
            }
            composable(Screen.StorageAnalyzer.route) {
                StorageAnalyzerScreen(
                    onBack = { navController.popBackStack() },
                    onNavigateToPreview = { file -> openFileOrPlayVideo(file, true) },
                    onNavigateToDuplicateFinder = { navController.navigate(Screen.DuplicateFinder.route) }
                )
            }
            composable(Screen.DuplicateFinder.route) {
                DuplicateFinderScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.BackupHealth.route) {
                BackupHealthScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.BackupSettings.route) {
                BackupSettingsScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.Logs.route) {
                LogsScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.SecureStorage.route) {
                SuppressLiveBackground()
                val isPinSet by securityViewModel.isSafeFolderPinSet.collectAsState()
                val isLockEnabled by securityViewModel.isSafeFolderLockEnabled.collectAsState()
                val isVaultUnlocked by securityViewModel.isSecureModeActive.collectAsState()
                val exitSecureStorage: () -> Unit = {
                    if (!navController.popBackStack()) {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(Screen.SecureStorage.route) { inclusive = true }
                        }
                    }
                    securityViewModel.lockSecureMode()
                }

                // H21: enforce the Safe Folder PIN/session gate inside the route
                // itself on every entry (including back-stack restore after process
                // death or any direct in-app navigation).
                if (!securityViewModel.isSafeFolderAccessAllowed(isPinSet, isLockEnabled, isVaultUnlocked)) {
                    SecureStorageLockedGate(
                        isPinSet = isPinSet,
                        securityViewModel = securityViewModel,
                        onBack = exitSecureStorage,
                        showPrompt = currentRoute == Screen.SecureStorage.route
                    )
                } else {
                    SecureStorageScreen(
                        onBack = exitSecureStorage,
                        onNavigateToPreview = { file -> openFileOrPlayVideo(file, false) },
                        onNavigateToTransfers = { navController.navigate(Screen.Transfers.route) },
                        securityViewModel = securityViewModel
                    )
                }
            }
            composable(
                route = Screen.Preview.route,
                arguments = listOf(
                    navArgument("chatId") { type = NavType.LongType },
                    navArgument("fileId") { type = NavType.LongType },
                    navArgument("isMediaOnly") { type = NavType.BoolType; defaultValue = false },
                    navArgument("virtualParentId") { type = NavType.StringType; defaultValue = "0" }
                )
            ) {
                SuppressLiveBackground()
                PreviewScreen(
                    onBack = { navController.popBackStack() },
                    onOpenPlayer = openVideoPlayer,
                    onOpenPdf = { path -> navController.navigate(Screen.PdfViewer.createRoute(path)) },
                    onOpenText = { path -> navController.navigate(Screen.TextViewer.createRoute(path)) }
                )
            }
            composable(
                route = Screen.VideoPlayer.route,
                arguments = listOf(navArgument("path") { type = NavType.StringType }),
                popExitTransition = { ExitTransition.None }
            ) { backStackEntry ->
                SuppressLiveBackground()
                val path = backStackEntry.arguments?.getString("path") ?: ""
                VideoPlayerScreen(
                    url = path,
                    onBack = {
                        if (navController.currentDestination?.route == Screen.VideoPlayer.route) {
                            navController.popBackStack()
                        }
                    }
                )
            }
            composable(
                route = Screen.PdfViewer.route,
                arguments = listOf(navArgument("path") { type = NavType.StringType })
            ) { backStackEntry ->
                SuppressLiveBackground()
                val path = backStackEntry.arguments?.getString("path") ?: ""
                PdfViewerScreen(filePath = path, onBack = { navController.popBackStack() })
            }
            composable(
                route = Screen.TextViewer.route,
                arguments = listOf(navArgument("path") { type = NavType.StringType })
            ) { backStackEntry ->
                SuppressLiveBackground()
                val path = backStackEntry.arguments?.getString("path") ?: ""
                TextViewerScreen(filePath = path, onBack = { navController.popBackStack() })
            }
        }
    }

    // Safe Folder-এর স্বতন্ত্র পিন কোড তৈরি করার ডায়ালগ
    if (showCreateSafePinDialog) {
        CreateSafeFolderPinDialog(
            onPinCreated = {
                showCreateSafePinDialog = false
                navController.navigate(Screen.SecureStorage.route)
            },
            onDismiss = { showCreateSafePinDialog = false },
            securityViewModel = securityViewModel
        )
    }

    // Safe Folder আনলক ডায়ালগ — PIN + বায়োমেট্রিক (Vault 2.0)
    if (showSafePinUnlockDialog) {
        SafeFolderUnlockDialog(
            onUnlocked = {
                showSafePinUnlockDialog = false
                navController.navigate(Screen.SecureStorage.route)
            },
            onDismiss = { showSafePinUnlockDialog = false },
            securityViewModel = securityViewModel
        )
    }

    if (showCacheWarning) {
        AlertDialog(
            onDismissRequest = { settingsViewModel.dismissCacheWarning() },
            title = { Text(stringResource(R.string.clear_cache_confirm_title)) },
            text = { Text(stringResource(R.string.cache_limit_reached_message)) },
            confirmButton = {
                TextButton(onClick = {
                    settingsViewModel.clearCache()
                    settingsViewModel.dismissCacheWarning()
                }) { Text(stringResource(R.string.clear_now), color = MaterialTheme.colorScheme.primary) }
            },
            dismissButton = {
                TextButton(onClick = { settingsViewModel.dismissCacheWarning() }) { Text(stringResource(R.string.later)) }
            }
        )
    }
}
