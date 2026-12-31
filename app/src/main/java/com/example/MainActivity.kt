package com.example

import com.example.review.InAppReviewAndShareManager

import androidx.activity.result.contract.ActivityResultContracts
import com.example.update.InAppUpdateController
import com.example.update.InAppUpdateHost

import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import java.util.Calendar
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.ContentPaste
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.ClipItem
import com.example.data.ClipRepository
import com.example.data.ClipVaultDatabase
import com.example.ui.ClipVaultViewModel
import com.example.ui.ClipVaultViewModelFactory
import com.example.ui.components.CategoryChipGroup
import com.example.ui.components.ClipCard
import com.example.ui.components.CodeViewerDialog
import com.example.ui.components.ColorPreviewDialog
import com.example.ui.components.PoliteAdBanner
import com.example.ui.components.QuickCaptureBanner
import com.example.ui.components.SettingsBottomSheet
import com.example.ui.components.SnippetEditorDialog
import com.example.ui.components.VaultStatsBottomSheet
import com.example.ui.onboarding.OnboardingScreen
import com.example.ui.theme.AmberPin
import com.example.ui.theme.CardBackground
import com.example.ui.theme.CardBorder
import com.example.ui.theme.ClipVaultTheme
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.OledBlack
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.ClipCategory
import com.example.util.ClipboardHelper
import com.example.util.FirebaseAndAdManager
import kotlinx.coroutines.launch
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.net.Uri
import java.io.File

class MainActivity : ComponentActivity() {
    private lateinit var inAppReviewAndShareManager: InAppReviewAndShareManager

    private lateinit var inAppUpdateController: InAppUpdateController

    private val inAppUpdateLauncher = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        inAppUpdateController.handleActivityResult(result.resultCode)
    }


    private val viewModel: ClipVaultViewModel by viewModels {
        val db = ClipVaultDatabase.getDatabase(applicationContext)
        val repository = ClipRepository(db.clipDao(), applicationContext)
        ClipVaultViewModelFactory(repository)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        inAppReviewAndShareManager = InAppReviewAndShareManager(this).also {
            it.recordAppLaunch()
        }
        inAppUpdateController = InAppUpdateController(this).also {
            it.attach(inAppUpdateLauncher)
        }
        inAppUpdateController.checkForUpdates(manual = false, autoLaunchFlow = true)
        enableEdgeToEdge()

        // Start Clipboard Monitor Service
        try {
            val serviceIntent = Intent(this, com.example.util.ClipboardMonitorService::class.java)
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O) {
                startForegroundService(serviceIntent)
            } else {
                startService(serviceIntent)
            }
        } catch (e: Exception) {
            // Log or ignore
        }

        // Handle Share Intent from other apps
        intent?.let { handleSendIntent(it) }

        setContent {
            InAppUpdateHost(controller = inAppUpdateController) {

            val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
            ClipVaultTheme(themeMode = themeMode) {
                ClipVaultApp(viewModel = viewModel)
            }
        
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleSendIntent(intent)
    }

    private fun handleSendIntent(intent: Intent) {
        val action = intent.action
        val type = intent.type ?: return

        if (Intent.ACTION_SEND == action) {
            if (type.startsWith("text/")) {
                val sharedText = intent.getStringExtra(Intent.EXTRA_TEXT)
                if (!sharedText.isNullOrBlank()) {
                    viewModel.addCustomSnippet(
                        content = sharedText,
                        label = "Shared to Vault",
                        category = "",
                        isPinned = false,
                        isSensitive = false
                    )
                    viewModel.showShareNotification("Saved shared text to vault!")
                }
            } else if (type.startsWith("image/")) {
                val imageUri = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(Intent.EXTRA_STREAM)
                }
                if (imageUri != null) {
                    saveSharedImage(imageUri)
                }
            }
        }
    }

    private fun saveSharedImage(uri: Uri) {
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val contentResolver = applicationContext.contentResolver
                contentResolver.openInputStream(uri)?.use { inputStream ->
                    val imagesDir = File(applicationContext.filesDir, "images")
                    if (!imagesDir.exists()) {
                        imagesDir.mkdirs()
                    }
                    val fileName = "shared_image_${System.currentTimeMillis()}.jpg"
                    val file = File(imagesDir, fileName)
                    file.outputStream().use { outputStream ->
                        inputStream.copyTo(outputStream)
                    }

                    // Save to Room Database as a custom ClipItem with category = "IMAGE"
                    val path = file.absolutePath
                    viewModel.addCustomSnippet(
                        content = path,
                        label = "Shared Image",
                        category = "IMAGE",
                        isPinned = false,
                        isSensitive = false
                    )
                    withContext(Dispatchers.Main) {
                        viewModel.showShareNotification("Saved shared image to vault!")
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
                withContext(Dispatchers.Main) {
                    android.widget.Toast.makeText(
                        applicationContext,
                        "Failed to import shared image",
                        android.widget.Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) {
            viewModel.checkClipboard(applicationContext)
        }
    }

    override fun onStart() {
        super.onStart()
        if (::inAppUpdateController.isInitialized) inAppUpdateController.onStart()
    }

    override fun onResume() {
        super.onResume()
        if (::inAppUpdateController.isInitialized) inAppUpdateController.resumeStalledUpdateIfNeeded()
    }

    override fun onStop() {
        if (::inAppUpdateController.isInitialized) inAppUpdateController.onStop()
        super.onStop()
    }

    override fun onDestroy() {
        if (::inAppUpdateController.isInitialized) inAppUpdateController.onDestroy()
        super.onDestroy()
    }
}

fun getGroupHeader(timestamp: Long, isPinned: Boolean): String {
    if (isPinned) return "Pinned"

    val now = Calendar.getInstance()
    val itemCal = Calendar.getInstance().apply { timeInMillis = timestamp }

    val nowYear = now.get(Calendar.YEAR)
    val nowDayOfYear = now.get(Calendar.DAY_OF_YEAR)

    val itemYear = itemCal.get(Calendar.YEAR)
    val itemDayOfYear = itemCal.get(Calendar.DAY_OF_YEAR)

    if (nowYear == itemYear && nowDayOfYear == itemDayOfYear) {
        return "Today"
    }

    val yesterday = Calendar.getInstance().apply { timeInMillis = now.timeInMillis - 86_400_000L }
    if (yesterday.get(Calendar.YEAR) == itemYear && yesterday.get(Calendar.DAY_OF_YEAR) == itemDayOfYear) {
        return "Yesterday"
    }

    val diffMillis = now.timeInMillis - timestamp
    val diffDays = diffMillis / (1000 * 60 * 60 * 24)
    if (diffDays < 7) {
        return "This Week"
    }
    if (diffDays < 30) {
        return "This Month"
    }

    return "Older"
}

@Composable
fun DateGroupHeader(title: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(OledBlack)
            .padding(horizontal = 16.dp, vertical = 6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .clip(CircleShape)
                    .background(ElectricCyan)
            )
            Text(
                text = title.uppercase(),
                color = ElectricCyan,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(1.dp)
                    .background(CardBorder.copy(alpha = 0.5f))
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun ClipVaultApp(viewModel: ClipVaultViewModel) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // Check onboarding completion status
    val prefs = remember { context.getSharedPreferences("clipvault_prefs", Context.MODE_PRIVATE) }
    var showOnboarding by remember { mutableStateOf(!prefs.getBoolean("has_completed_onboarding", false)) }

    val shareNotification by viewModel.shareNotification.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        FirebaseAndAdManager.initialize(context)
    }

    LaunchedEffect(shareNotification) {
        shareNotification?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearShareNotification()
        }
    }

    if (showOnboarding) {
        OnboardingScreen(
            onOnboardingFinished = {
                showOnboarding = false
            }
        )
        return
    }

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategory by viewModel.selectedCategory.collectAsStateWithLifecycle()
    val incognitoMode by viewModel.incognitoMode.collectAsStateWithLifecycle()
    val autoCaptureEnabled by viewModel.autoCaptureEnabled.collectAsStateWithLifecycle()
    val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
    val currentClipboard by viewModel.currentSystemClipboard.collectAsStateWithLifecycle()
    val clips by viewModel.clips.collectAsStateWithLifecycle()
    val totalCount by viewModel.totalCount.collectAsStateWithLifecycle()
    val pinnedCount by viewModel.pinnedCount.collectAsStateWithLifecycle()

    val groupedClips = remember(clips) {
        clips.groupBy { getGroupHeader(it.timestamp, it.isPinned) }
    }

    // Modals & Dialogs state
    var activeColorDialogClip by remember { mutableStateOf<ClipItem?>(null) }
    var activeCodeDialogClip by remember { mutableStateOf<ClipItem?>(null) }
    var activeEditorClip by remember { mutableStateOf<ClipItem?>(null) }
    var showNewSnippetEditor by remember { mutableStateOf(false) }
    var showVaultStatsSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    var searchActive by remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = OledBlack,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(OledBlack)
                    .padding(top = 36.dp, bottom = 8.dp)
            ) {
                // Live Status + Header Action Buttons
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(ElectricCyan)
                        )
                        Text(
                            text = "LIVE VAULT",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        // Incognito Mode Toggle
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(CardBackground)
                                .border(1.dp, CardBorder, CircleShape)
                                .clickable { viewModel.toggleIncognitoMode() }
                                .testTag("incognito_toggle_topbar"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (incognitoMode) Icons.Filled.VisibilityOff else Icons.Outlined.VisibilityOff,
                                contentDescription = "Incognito",
                                tint = if (incognitoMode) AmberPin else TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // Vault Stats
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(CardBackground)
                                .border(1.dp, CardBorder, CircleShape)
                                .clickable { showVaultStatsSheet = true }
                                .testTag("vault_stats_button_topbar"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Analytics,
                                contentDescription = "Vault Stats",
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        // Settings
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(CardBackground)
                                .border(1.dp, CardBorder, CircleShape)
                                .clickable { showSettingsSheet = true }
                                .testTag("settings_button_topbar"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = "Settings",
                                tint = TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Header Title Section
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Clipboard ",
                            color = TextPrimary,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Light
                        )
                        Text(
                            text = "History",
                            color = ElectricCyan,
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    Text(
                        text = "$totalCount items stored locally",
                        color = TextSecondary,
                        fontSize = 13.sp,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Search Bar
                SearchBar(
                    query = searchQuery,
                    onQueryChange = { viewModel.onSearchQueryChange(it) },
                    onSearch = { searchActive = false },
                    active = searchActive,
                    onActiveChange = { searchActive = it },
                    windowInsets = WindowInsets(0, 0, 0, 0),
                    placeholder = { Text(stringResource(R.string.search_placeholder), color = TextSecondary, fontSize = 13.sp) },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            tint = ElectricCyan,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.onSearchQueryChange("") }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear Search",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    colors = SearchBarDefaults.colors(
                        containerColor = CardBackground
                    ),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .testTag("search_bar_input")
                ) {
                    // Inside active SearchBar overlay: display the real-time filtered clips stream!
                    if (clips.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(OledBlack)
                                .padding(32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(CardBackground)
                                        .border(1.dp, CardBorder, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.ContentPaste,
                                        contentDescription = "Empty",
                                        tint = TextSecondary,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Text(
                                    text = if (searchQuery.isNotEmpty()) "No clips matching '$searchQuery'" else "Search clips...",
                                    color = TextPrimary,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(OledBlack),
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
                        ) {
                            groupedClips.forEach { (header, itemsInGroup) ->
                                stickyHeader(key = "search_header_$header") {
                                    DateGroupHeader(title = header)
                                }
                                items(itemsInGroup, key = { it.id }) { clip ->
                                    ClipCard(
                                        clip = clip,
                                        onCopy = {
                                            viewModel.copyClipToClipboard(clip)
                                            scope.launch {
                                                snackbarHostState.showSnackbar("Copied clip back to clipboard")
                                            }
                                        },
                                        onTogglePin = { viewModel.togglePin(clip) },
                                        onDelete = { viewModel.deleteClip(clip) },
                                        onSmartAction = {
                                            when (clip.category) {
                                                "LINK" -> ClipboardHelper.openUrl(context, clip.content)
                                                "EMAIL" -> ClipboardHelper.composeEmail(context, clip.content)
                                                "PHONE" -> ClipboardHelper.dialPhone(context, clip.content)
                                                "COLOR" -> activeColorDialogClip = clip
                                                "CODE", "JSON" -> activeCodeDialogClip = clip
                                                "IMAGE" -> ClipboardHelper.viewImage(context, clip.content)
                                                else -> activeEditorClip = clip
                                            }
                                        },
                                        onCardClick = {
                                            if (clip.category == "COLOR") {
                                                activeColorDialogClip = clip
                                            } else if (clip.category == "CODE" || clip.category == "JSON") {
                                                activeCodeDialogClip = clip
                                            } else if (clip.category == "IMAGE") {
                                                ClipboardHelper.viewImage(context, clip.content)
                                            } else {
                                                activeEditorClip = clip
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Category Chips
                CategoryChipGroup(
                    selectedCategory = selectedCategory,
                    onCategorySelected = { viewModel.onCategorySelect(it) }
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showNewSnippetEditor = true },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape,
                modifier = Modifier.testTag("add_snippet_fab")
            ) {
                Icon(
                    imageVector = Icons.Default.Add,
                    contentDescription = "New Snippet",
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(OledBlack)
        ) {
            // Quick Capture System Clipboard Banner
            QuickCaptureBanner(
                currentClipboard = currentClipboard,
                incognitoMode = incognitoMode,
                autoCaptureEnabled = autoCaptureEnabled,
                onSaveToVault = {
                    viewModel.saveCurrentClipboardToVault()
                    scope.launch {
                        snackbarHostState.showSnackbar("Clipboard saved to ClipVault")
                    }
                }
            )

            // Clips Stream List
            if (clips.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(CardBackground)
                                .border(1.dp, CardBorder, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentPaste,
                                contentDescription = "Empty",
                                tint = TextSecondary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Text(
                            text = if (searchQuery.isNotEmpty()) "No clips matching '$searchQuery'" else "Vault is Empty",
                            color = TextPrimary,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Copy text anywhere on Android to auto-capture, or tap + to create custom snippets.",
                            color = TextSecondary,
                            fontSize = 13.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    groupedClips.forEach { (header, itemsInGroup) ->
                        stickyHeader(key = "header_$header") {
                            DateGroupHeader(title = header)
                        }
                        items(itemsInGroup, key = { it.id }) { clip ->
                            ClipCard(
                                clip = clip,
                                onCopy = {
                                    viewModel.copyClipToClipboard(clip)
                                    scope.launch {
                                        snackbarHostState.showSnackbar("Copied clip back to clipboard")
                                    }
                                },
                                onTogglePin = { viewModel.togglePin(clip) },
                                onDelete = { viewModel.deleteClip(clip) },
                                onSmartAction = {
                                    when (clip.category) {
                                        "LINK" -> ClipboardHelper.openUrl(context, clip.content)
                                        "EMAIL" -> ClipboardHelper.composeEmail(context, clip.content)
                                        "PHONE" -> ClipboardHelper.dialPhone(context, clip.content)
                                        "COLOR" -> activeColorDialogClip = clip
                                        "CODE", "JSON" -> activeCodeDialogClip = clip
                                        "IMAGE" -> ClipboardHelper.viewImage(context, clip.content)
                                        else -> activeEditorClip = clip
                                    }
                                },
                                onCardClick = {
                                    if (clip.category == "COLOR") {
                                        activeColorDialogClip = clip
                                    } else if (clip.category == "CODE" || clip.category == "JSON") {
                                        activeCodeDialogClip = clip
                                    } else if (clip.category == "IMAGE") {
                                        ClipboardHelper.viewImage(context, clip.content)
                                    } else {
                                        activeEditorClip = clip
                                    }
                                }
                            )
                        }
                    }

                    item {
                        PoliteAdBanner()
                    }

                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 12.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(CardBackground)
                                .border(1.dp, CardBorder, RoundedCornerShape(20.dp))
                                .padding(horizontal = 20.dp, vertical = 14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "PRIVACY SHIELD",
                                        color = TextSecondary,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.5.sp
                                    )
                                    Text(
                                        text = "100% On-Device",
                                        color = ElectricCyan,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(24.dp)
                                        .background(CardBorder)
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "Secure Lock",
                                        color = TextSecondary,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(16.dp)
                                            .clip(CircleShape)
                                            .background(com.example.ui.theme.NeonMint.copy(alpha = 0.2f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(6.dp)
                                                .clip(CircleShape)
                                                .background(com.example.ui.theme.NeonMint)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialogs & Sheets
    activeColorDialogClip?.let { clip ->
        ColorPreviewDialog(
            clip = clip,
            onDismiss = { activeColorDialogClip = null }
        )
    }

    activeCodeDialogClip?.let { clip ->
        CodeViewerDialog(
            clip = clip,
            onDismiss = { activeCodeDialogClip = null }
        )
    }

    if (showNewSnippetEditor || activeEditorClip != null) {
        SnippetEditorDialog(
            initialClip = activeEditorClip,
            onSave = { content, label, category, isPinned, isSensitive ->
                if (activeEditorClip != null) {
                    val updated = activeEditorClip!!.copy(
                        content = content,
                        label = label,
                        category = category,
                        isPinned = isPinned,
                        isSensitive = isSensitive
                    )
                    viewModel.updateClip(updated)
                } else {
                    viewModel.addCustomSnippet(content, label, category, isPinned, isSensitive)
                }
                activeEditorClip = null
                showNewSnippetEditor = false
            },
            onDismiss = {
                activeEditorClip = null
                showNewSnippetEditor = false
            }
        )
    }

    if (showVaultStatsSheet) {
        VaultStatsBottomSheet(
            clips = clips,
            totalCount = totalCount,
            pinnedCount = pinnedCount,
            onExportJson = { viewModel.exportVaultJson() },
            onImportJson = { jsonStr -> viewModel.importBackup(jsonStr) },
            onClearUnpinned = { viewModel.clearUnpinned() },
            onDismiss = { showVaultStatsSheet = false }
        )
    }

    if (showSettingsSheet) {
        SettingsBottomSheet(
            incognitoMode = incognitoMode,
            autoCaptureEnabled = autoCaptureEnabled,
            themeMode = themeMode,
            onThemeChange = { viewModel.setThemeMode(it) },
            onToggleIncognito = { viewModel.toggleIncognitoMode() },
            onToggleAutoCapture = { viewModel.toggleAutoCapture() },
            onClearAllData = { viewModel.clearAll() },
            onDismiss = { showSettingsSheet = false }
        )
    }
}
