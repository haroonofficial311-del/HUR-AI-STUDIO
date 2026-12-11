package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.local.AssetType
import com.example.ui.navigation.StudioRoutes
import com.example.ui.screens.AiToolsHubScreen
import com.example.ui.screens.CreateHubScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.ProjectsScreen
import com.example.ui.screens.tools.AutoCaptionsScreen
import com.example.ui.screens.tools.AutomationAgentScreen
import com.example.ui.screens.tools.CharactersScreen
import com.example.ui.screens.tools.ContentPlannerScreen
import com.example.ui.screens.tools.ImageGeneratorScreen
import com.example.ui.screens.tools.LinkAnalyzerScreen
import com.example.ui.screens.tools.LongToShortsScreen
import com.example.ui.screens.tools.QualityCheckerScreen
import com.example.ui.screens.tools.RepurposerScreen
import com.example.ui.screens.tools.ScriptWriterScreen
import com.example.ui.screens.tools.StoryboardScreen
import com.example.ui.screens.tools.ThumbnailMakerScreen
import com.example.ui.screens.tools.TrendFinderScreen
import com.example.ui.screens.tools.VideoEditorScreen
import com.example.ui.screens.tools.VideoGeneratorScreen
import com.example.ui.screens.tools.VoiceStudioScreen
import com.example.ui.theme.HurCreatorTheme
import com.example.ui.viewmodel.StudioViewModel

private data class TopTabItem(
    val route: String,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private val TopTabs = listOf(
    TopTabItem(StudioRoutes.HOME, "Home", Icons.Filled.Home, Icons.Outlined.Home),
    TopTabItem(StudioRoutes.CREATE, "Create", Icons.Filled.AddCircle, Icons.Outlined.AddCircleOutline),
    TopTabItem(StudioRoutes.PROJECTS, "Projects", Icons.Filled.Folder, Icons.Outlined.Folder),
    TopTabItem(StudioRoutes.AI_TOOLS, "AI Tools", Icons.Filled.AutoAwesome, Icons.Outlined.AutoAwesome),
    TopTabItem(StudioRoutes.PROFILE, "Profile", Icons.Filled.Person, Icons.Outlined.Person)
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HurCreatorApp()
        }
    }
}

@Composable
fun HurCreatorApp(
    viewModel: StudioViewModel = viewModel()
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val assets by viewModel.assets.collectAsStateWithLifecycle()
    val characters by viewModel.characters.collectAsStateWithLifecycle()
    val plans by viewModel.plans.collectAsStateWithLifecycle()
    val workflows by viewModel.workflows.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(toastMessage) {
        val msg = toastMessage
        if (!msg.isNullOrBlank()) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearToast()
        }
    }

    HurCreatorTheme(themeMode = settings.themeMode) {
        val navController = rememberNavController()
        val navBackStack by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStack?.destination?.route
        val isTopTab = TopTabs.any { it.route == currentRoute }

        fun navigateTopTab(route: String) {
            navController.navigate(route) {
                popUpTo(navController.graph.findStartDestination().id) {
                    saveState = true
                }
                launchSingleTop = true
                restoreState = true
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavRail = maxWidth >= 600.dp

            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (isTopTab && !useNavRail) {
                        NavigationBar(
                            modifier = Modifier.navigationBarsPadding(),
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            TopTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTopTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label, maxLines = 1) },
                                    modifier = Modifier.testTag("nav_${tab.route}")
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (isTopTab && useNavRail) {
                        NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                            TopTabs.forEach { tab ->
                                val selected = currentRoute == tab.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { navigateTopTab(tab.route) },
                                    icon = {
                                        Icon(
                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                            contentDescription = tab.label
                                        )
                                    },
                                    label = { Text(tab.label) },
                                    modifier = Modifier.testTag("rail_${tab.route}")
                                )
                            }
                        }
                    }

                    NavHost(
                        navController = navController,
                        startDestination = StudioRoutes.HOME,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        composable(StudioRoutes.HOME) {
                            HomeScreen(
                                settings = settings,
                                recentAssets = assets,
                                upcomingPlans = plans,
                                onNavigate = { route ->
                                    if (TopTabs.any { it.route == route }) navigateTopTab(route)
                                    else navController.navigate(route)
                                }
                            )
                        }
                        composable(StudioRoutes.CREATE) {
                            CreateHubScreen(onNavigate = { navController.navigate(it) })
                        }
                        composable(StudioRoutes.PROJECTS) {
                            ProjectsScreen(
                                assets = assets,
                                onRename = { id, newTitle -> viewModel.renameAsset(id, newTitle) },
                                onDelete = { viewModel.deleteAsset(it) },
                                onExport = { viewModel.exportAsset(it) }
                            )
                        }
                        composable(StudioRoutes.AI_TOOLS) {
                            AiToolsHubScreen(onNavigate = { navController.navigate(it) })
                        }
                        composable(StudioRoutes.PROFILE) {
                            ProfileScreen(
                                settings = settings,
                                assetCount = assets.size,
                                characterCount = characters.size,
                                planCount = plans.size,
                                onSetThemeMode = { viewModel.setThemeMode(it) },
                                onSetCreatorName = { viewModel.setCreatorName(it) },
                                onSetPlatform = { viewModel.setDefaultPlatform(it) },
                                onSetLanguage = { viewModel.setDefaultLanguage(it) },
                                onSetExportQuality = { viewModel.setExportQuality(it) }
                            )
                        }

                        // Feature Modules
                        composable(StudioRoutes.SCRIPT_WRITER) {
                            val busy by viewModel.scriptBusy.collectAsStateWithLifecycle()
                            val res by viewModel.scriptResult.collectAsStateWithLifecycle()
                            ScriptWriterScreen(
                                defaultPlatform = settings.defaultPlatform,
                                defaultLanguage = settings.defaultLanguage,
                                isBusy = busy,
                                result = res,
                                onBack = { navController.popBackStack() },
                                onGenerate = { t, p, c, l, d -> viewModel.generateScript(t, p, c, l, d) },
                                onSaveToLibrary = { t, c -> viewModel.saveScriptToLibrary(t, c) },
                                onShare = { text -> viewModel.repository.shareText(text, "Share Script") }
                            )
                        }

                        composable(StudioRoutes.IMAGE_GEN) {
                            val busy by viewModel.imageBusy.collectAsStateWithLifecycle()
                            val pkg by viewModel.imagePromptResult.collectAsStateWithLifecycle()
                            ImageGeneratorScreen(
                                isBusy = busy,
                                characters = characters,
                                promptPackage = pkg,
                                onBack = { navController.popBackStack() },
                                onGeneratePrompt = { p, s, r, cid, v, e -> viewModel.buildImageConcept(p, s, r, cid, v, e) },
                                onSavePromptProject = { t, p, r -> viewModel.savePromptAsProjectNote(t, p, r) }
                            )
                        }

                        composable(StudioRoutes.VIDEO_GEN) {
                            VideoGeneratorScreen(
                                repository = viewModel.repository,
                                onBack = { navController.popBackStack() },
                                onMessage = { viewModel.showMessage(it) }
                            )
                        }

                        composable(StudioRoutes.LINK_ANALYZER) {
                            val busy by viewModel.linkBusy.collectAsStateWithLifecycle()
                            val fetched by viewModel.fetchedLinkInfo.collectAsStateWithLifecycle()
                            val analysis by viewModel.linkAnalysis.collectAsStateWithLifecycle()
                            LinkAnalyzerScreen(
                                isBusy = busy,
                                fetchedInfo = fetched,
                                analysis = analysis,
                                onBack = { navController.popBackStack() },
                                onAnalyze = { url, tr -> viewModel.fetchAndAnalyzeLink(url, tr) },
                                onSaveScript = { t, c -> viewModel.saveScriptToLibrary(t, c) }
                            )
                        }

                        composable(StudioRoutes.LONG_TO_SHORTS) {
                            val suggestions by viewModel.shortSuggestions.collectAsStateWithLifecycle()
                            val proc by viewModel.videoProcessing.collectAsStateWithLifecycle()
                            val prog by viewModel.videoProgress.collectAsStateWithLifecycle()
                            LongToShortsScreen(
                                suggestions = suggestions,
                                isProcessing = proc,
                                progress = prog,
                                onBack = { navController.popBackStack() },
                                onAnalyzeSegments = { uri, tr, sec -> viewModel.analyzeForShorts(uri, tr, sec) },
                                onExportShort = { t, type, cfg -> viewModel.runVideoExport(t, type, cfg) }
                            )
                        }

                        composable(StudioRoutes.VOICE_STUDIO) {
                            val busy by viewModel.voiceBusy.collectAsStateWithLifecycle()
                            val wav by viewModel.lastVoiceFile.collectAsStateWithLifecycle()
                            VoiceStudioScreen(
                                ttsEngine = viewModel.ttsEngine,
                                isBusy = busy,
                                lastVoiceFile = wav,
                                onBack = { navController.popBackStack() },
                                onExportWav = { t, txt, l, vid, p, s -> viewModel.exportVoiceoverWav(t, txt, l, vid, p, s) },
                                onShareFile = { f -> viewModel.repository.shareFile(f, "audio/wav", "Share Voiceover") }
                            )
                        }

                        composable(StudioRoutes.AUTO_CAPTIONS) {
                            val cues by viewModel.captionCues.collectAsStateWithLifecycle()
                            val proc by viewModel.videoProcessing.collectAsStateWithLifecycle()
                            val prog by viewModel.videoProgress.collectAsStateWithLifecycle()
                            AutoCaptionsScreen(
                                cues = cues,
                                isVideoProcessing = proc,
                                videoProgress = prog,
                                onBack = { navController.popBackStack() },
                                onGenerateCues = { txt, sec -> viewModel.generateCaptionsFromText(txt, sec) },
                                onUpdateCue = { idx, txt -> viewModel.updateCaptionCue(idx, txt) },
                                onExportSrt = { title -> viewModel.exportSrtAndSave(title) },
                                onBurnIntoVideo = { t, type, cfg -> viewModel.runVideoExport(t, type, cfg) }
                            )
                        }

                        composable(StudioRoutes.THUMBNAIL_MAKER) {
                            val bmp by viewModel.thumbnailBitmap.collectAsStateWithLifecycle()
                            ThumbnailMakerScreen(
                                previewBitmap = bmp,
                                onBack = { navController.popBackStack() },
                                onRender = { h, s, b, v, p, u -> viewModel.renderThumbnail(h, s, b, v, p, u) },
                                onSaveAndExport = { t, v, exp -> viewModel.saveAndExportThumbnail(t, v, exp) }
                            )
                        }

                        composable(StudioRoutes.VIDEO_EDITOR) {
                            val proc by viewModel.videoProcessing.collectAsStateWithLifecycle()
                            val prog by viewModel.videoProgress.collectAsStateWithLifecycle()
                            val exported by viewModel.exportedVideoFile.collectAsStateWithLifecycle()
                            VideoEditorScreen(
                                defaultQuality = settings.exportQuality,
                                isProcessing = proc,
                                progress = prog,
                                exportedFile = exported,
                                onBack = { navController.popBackStack() },
                                onExportVideo = { t, type, cfg -> viewModel.runVideoExport(t, type, cfg) },
                                onExportToGallery = { f ->
                                    viewModel.showMessage("Saved in Movies/HURCreatorAI via Library Export!")
                                    viewModel.repository.shareFile(f, "video/mp4", "Export MP4 Video")
                                }
                            )
                        }

                        composable(StudioRoutes.REPURPOSER) {
                            val busy by viewModel.toolsBusy.collectAsStateWithLifecycle()
                            val res by viewModel.repurposeResult.collectAsStateWithLifecycle()
                            RepurposerScreen(
                                isBusy = busy,
                                result = res,
                                onBack = { navController.popBackStack() },
                                onRepurpose = { s, n -> viewModel.repurposeScript(s, n) },
                                onSave = { t, c -> viewModel.saveScriptToLibrary(t, c) },
                                onShare = { txt -> viewModel.repository.shareText(txt, "Share Repurposed Content") }
                            )
                        }

                        composable(StudioRoutes.TREND_FINDER) {
                            val busy by viewModel.toolsBusy.collectAsStateWithLifecycle()
                            val trends by viewModel.trends.collectAsStateWithLifecycle()
                            TrendFinderScreen(
                                isBusy = busy,
                                trends = trends,
                                onBack = { navController.popBackStack() },
                                onFindTrends = { r, n -> viewModel.findTrends(r, n) },
                                onAddToPlanner = { t ->
                                    viewModel.addContentPlan(
                                        title = t.topicTitle,
                                        platform = settings.defaultPlatform,
                                        category = t.region,
                                        dateLabel = "This Week",
                                        reminderLabel = "12:00 PM",
                                        notes = t.angle
                                    )
                                }
                            )
                        }

                        composable(StudioRoutes.STORYBOARD) {
                            val busy by viewModel.toolsBusy.collectAsStateWithLifecycle()
                            val scenes by viewModel.storyboardScenes.collectAsStateWithLifecycle()
                            StoryboardScreen(
                                isBusy = busy,
                                characters = characters,
                                scenes = scenes,
                                onBack = { navController.popBackStack() },
                                onGenerate = { sc, st, cid -> viewModel.buildStoryboard(sc, st, cid) },
                                onSaveToProjects = { combined ->
                                    viewModel.savePromptAsProjectNote("Storyboard Sequence", combined, "16:9")
                                }
                            )
                        }

                        composable(StudioRoutes.CHARACTERS) {
                            CharactersScreen(
                                characters = characters,
                                onBack = { navController.popBackStack() },
                                onAddCharacter = { n, r, tr, o, st, uri -> viewModel.addCharacter(n, r, tr, o, st, uri) },
                                onDeleteCharacter = { id -> viewModel.deleteCharacter(id) }
                            )
                        }

                        composable(StudioRoutes.QUALITY_CHECKER) {
                            val busy by viewModel.qualityBusy.collectAsStateWithLifecycle()
                            val report by viewModel.qualityReport.collectAsStateWithLifecycle()
                            QualityCheckerScreen(
                                isBusy = busy,
                                report = report,
                                onBack = { navController.popBackStack() },
                                onInspectVideo = { uri -> viewModel.inspectVideoQuality(uri) }
                            )
                        }

                        composable(StudioRoutes.AUTOMATION_AGENT) {
                            val busy by viewModel.toolsBusy.collectAsStateWithLifecycle()
                            val pending by viewModel.pendingAutomation.collectAsStateWithLifecycle()
                            AutomationAgentScreen(
                                isBusy = busy,
                                characters = characters,
                                pendingPackage = pending,
                                savedWorkflows = workflows,
                                onBack = { navController.popBackStack() },
                                onPrepare = { i, p, l, cid -> viewModel.prepareAutomation(i, p, l, cid) },
                                onApprove = { viewModel.approveAndSaveAutomation() },
                                onDiscard = { viewModel.discardAutomation() },
                                onDeleteWorkflow = { id -> viewModel.deleteWorkflow(id) }
                            )
                        }

                        composable(StudioRoutes.CONTENT_PLANNER) {
                            ContentPlannerScreen(
                                plans = plans,
                                onBack = { navController.popBackStack() },
                                onAddPlan = { t, p, c, d, r, n -> viewModel.addContentPlan(t, p, c, d, r, n) },
                                onCycleStatus = { plan -> viewModel.cyclePlanStatus(plan) },
                                onDeletePlan = { id -> viewModel.deletePlan(id) }
                            )
                        }
                    }
                }
            }
        }
    }
}
