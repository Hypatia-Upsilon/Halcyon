package com.ella.music.ui.settings

import com.ella.music.ui.components.EllaIcons
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.EaseOutCubic
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import com.ella.music.R
import com.ella.music.data.SettingsManager
import com.ella.music.ui.effect.BgEffectBackground
import com.ella.music.ui.effect.WizardGlow
import com.ella.music.ui.components.ellaLayerBackdrop
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.mutableStateOf
import com.ella.music.ui.about.aboutCardBlendColors
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.blur.layerBackdrop
import top.yukonga.miuix.kmp.blur.rememberLayerBackdrop
import top.yukonga.miuix.kmp.glass.glassPanel
import top.yukonga.miuix.kmp.glass.GlassTopAppBarDefaults
import top.yukonga.miuix.kmp.material.GlassDefaults
import top.yukonga.miuix.kmp.material.GlassShadows
import top.yukonga.miuix.kmp.material.GlassShape
import top.yukonga.miuix.kmp.material.isRenderEffectSupported
import top.yukonga.miuix.kmp.material.isRuntimeShaderSupported
import top.yukonga.miuix.kmp.basic.Icon
import top.yukonga.miuix.kmp.basic.IconButton
import com.ella.music.ui.components.GlassChevronBackwardIcon
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.preference.SwitchPreference
import com.ella.music.ui.components.EllaSpinnerPreference
import top.yukonga.miuix.kmp.basic.DropdownItem
import top.yukonga.miuix.kmp.theme.MiuixTheme

@Composable
fun SettingsWizardScreen(
    onBack: () -> Unit,
    onOpenScanFolders: () -> Unit = {},
    onOpenCoverMedia: () -> Unit = {},
    onFinish: () -> Unit = onBack,
    mainViewModel: com.ella.music.viewmodel.MainViewModel? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settingsManager = remember { SettingsManager.getInstance(context) }
    var step by rememberSaveable { mutableIntStateOf(0) }
    val lastStep = 4
    val playerPageStyle by settingsManager.playerPageStyle.collectCachedAsState(
        "wizardPlayerPageStyle",
        SettingsManager.DEFAULT_PLAYER_PAGE_STYLE
    )
    val playerImmersiveCover by settingsManager.playerImmersiveCover.collectCachedAsState("wizardPlayerImmersive", true)
    val playerBackgroundTheme by settingsManager.playerBackgroundTheme.collectCachedAsState(
        "wizardPlayerBgTheme",
        SettingsManager.PLAYER_BG_THEME_DARK
    )
    val playerBackgroundThemeLabels = listOf(
        stringResource(R.string.theme_follow_system),
        stringResource(R.string.theme_light),
        stringResource(R.string.theme_dark)
    )
    val playerShowSongAnnotation by settingsManager.playerShowSongAnnotation.collectCachedAsState(
        "wizardPlayerAnnotation",
        true
    )
    val filterVideoFiles by settingsManager.filterVideoFiles.collectCachedAsState("wizardFilterVideo", true)
    val librarySource by settingsManager.librarySource.collectCachedAsState("wizardLibrarySource", SettingsManager.LIBRARY_SOURCE_LOCAL)
    val coldStartAutoScan by settingsManager.coldStartAutoScan.collectCachedAsState(
        "wizardColdStartAutoScan",
        SettingsManager.DEFAULT_COLD_START_AUTO_SCAN
    )
    val bottomBarStyle by settingsManager.bottomBarStyle.collectCachedAsState("wizardBottomBarStyle", com.ella.music.data.BottomBarStyle.Floating)
    val appNowPlayingFlowBackground by settingsManager.appNowPlayingFlowBackground.collectCachedAsState(
        "wizardAppNowPlayingFlow",
        false
    )
    var showNeteaseAccount by remember { mutableStateOf(false) }
    val librarySourceOptions = listOf(
        SettingsManager.LIBRARY_SOURCE_LOCAL to stringResource(R.string.settings_library_source_local),
        SettingsManager.LIBRARY_SOURCE_NETEASE to stringResource(R.string.netease_title),
        SettingsManager.LIBRARY_SOURCE_NAVIDROME to stringResource(R.string.remote_source_navidrome),
        SettingsManager.LIBRARY_SOURCE_OPENSUBSONIC to stringResource(R.string.remote_source_opensubsonic),
        SettingsManager.LIBRARY_SOURCE_EMBY to stringResource(R.string.remote_source_emby),
        SettingsManager.LIBRARY_SOURCE_WEBDAV to stringResource(R.string.webdav_library_title),
        SettingsManager.LIBRARY_SOURCE_SMB to stringResource(R.string.smb_title),
        SettingsManager.LIBRARY_SOURCE_FTP to stringResource(R.string.ftp_library_title),
        SettingsManager.LIBRARY_SOURCE_SFTP to stringResource(R.string.sftp_library_title)
    )
    val bottomBarStyleOptions = listOf(
        com.ella.music.data.BottomBarStyle.Normal to stringResource(R.string.bottom_bar_style_normal),
        com.ella.music.data.BottomBarStyle.Floating to stringResource(R.string.bottom_bar_style_floating),
        com.ella.music.data.BottomBarStyle.LiquidGlass to stringResource(R.string.bottom_bar_style_liquid),
        com.ella.music.data.BottomBarStyle.FloatingPill to stringResource(R.string.bottom_bar_style_floating_pill)
    )
    val playerPageStyleOptions = listOf(
        SettingsManager.PLAYER_PAGE_STYLE_HALCYON to stringResource(R.string.settings_player_page_style_halcyon),
        SettingsManager.PLAYER_PAGE_STYLE_APPLE_MUSIC to stringResource(R.string.settings_player_page_style_apple_music),
        SettingsManager.PLAYER_PAGE_STYLE_IMMERSIVE_LYRICS to stringResource(R.string.settings_player_page_style_immersive_lyrics)
    )
    val selectedPlayerPageStyle = playerPageStyleOptions.indexOfFirst { it.first == playerPageStyle }
        .takeIf { it >= 0 } ?: 0
    val isDark = MiuixTheme.colorScheme.background.luminance() < 0.5f
    val heroColor = MiuixTheme.colorScheme.onBackground
    val backdrop = rememberLayerBackdrop()
    // The wizard is not governed by the 流光効果 setting (bgEffectVersion) — that setting
    // only applies to the About page. The wizard always shows its own boot-wizard look.
    val blurEnable by remember { mutableStateOf(isRenderEffectSupported()) }
    val cardBlendColors = remember(isDark) { aboutCardBlendColors(isDark) }
    val frosting = remember(backdrop, blurEnable, cardBlendColors) {
        if (blurEnable) SettingsCardFrosting(backdrop, blurEnable, cardBlendColors) else null
    }

    if (showNeteaseAccount) {
        com.ella.music.ui.online.NeteaseAccountScreen(onDismiss = { showNeteaseAccount = false }, mainViewModel = mainViewModel)
    }

    fun completeWizard() {
        scope.launch { settingsManager.setSetupWizardCompleted(true) }
        onFinish()
    }

    BackHandler(enabled = step > 0) {
        step -= 1
    }

    // The MIUI OOBE "流光" glow (com.android.provision's renderengine) as the page
    // background. The shader is dark-scene, so light theme renders it with the melox
    // wash (0.9 layer alpha + 15% white) over the light canvas. It is recorded into
    // `backdrop` so the frosted cards sample the aurora.
    val glowSupported = remember { isRuntimeShaderSupported() }
    var titleCenterY by remember { mutableStateOf<Float?>(null) }
    Box(Modifier.fillMaxSize()) {
        if (glowSupported) {
            WizardGlow(
                modifier = Modifier.fillMaxSize()
                    .background(if (isDark) Color.Black else MiuixTheme.colorScheme.background)
                    .ellaLayerBackdrop(backdrop),
                dark = isDark,
                showCircle = true,
                circleCenterY = { titleCenterY },
            )
        } else {
            // Devices without RuntimeShader keep the flow background,
            // independent of bgEffectVersion.
            BgEffectBackground(
                dynamicBackground = true,
                modifier = Modifier.fillMaxSize(),
                bgModifier = Modifier.layerBackdrop(backdrop),
                effectBackground = true,
                isDarkTheme = isDark,
                isOs3 = true
            ) {}
        }
        CompositionLocalProvider(LocalSettingsCardFrosting provides frosting) {
            Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.statusBars)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                if (step > 0) {
                    IconButton(
                        onClick = { step -= 1 },
                        modifier = Modifier.align(Alignment.CenterStart)
                    ) {
                        Icon(
                            imageVector = GlassChevronBackwardIcon,
                            contentDescription = stringResource(R.string.common_back),
                            tint = heroColor
                        )
                    }
                }
                Text(
                    text = stringResource(R.string.settings_setup_wizard_skip),
                    color = heroColor.copy(alpha = 0.88f),
                    fontSize = 15.sp,
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .clickable { completeWizard() }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                )
            }
            // Provision moves between OOBE steps with the standard MIUI activity slide
            // (slide_in_right/slide_out_left); AnimatedContent mirrors it per direction.
            AnimatedContent(
                targetState = step,
                modifier = Modifier.weight(1f),
                transitionSpec = {
                    val easing = EaseOutCubic
                    if (targetState > initialState) {
                        slideInHorizontally(tween(300, easing = easing)) { it } togetherWith
                            slideOutHorizontally(tween(300, easing = easing)) { -it }
                    } else {
                        slideInHorizontally(tween(300, easing = easing)) { -it } togetherWith
                            slideOutHorizontally(tween(300, easing = easing)) { it }
                    }
                },
                label = "wizardStep",
            ) { stepPage ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberSettingsScrollState("settings_wizard_$stepPage"))
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(36.dp))
                Text(
                    text = stringResource(R.string.settings_setup_wizard),
                    fontSize = 34.sp,
                    fontWeight = FontWeight.Bold,
                    color = heroColor,
                    modifier = Modifier.onGloballyPositioned { titleCenterY = it.boundsInRoot().center.y }
                )
                Text(
                    text = stringResource(R.string.settings_setup_wizard_step, stepPage + 1, lastStep + 1),
                    fontSize = 14.sp,
                    color = heroColor.copy(alpha = 0.72f),
                    modifier = Modifier.padding(top = 8.dp, bottom = 20.dp)
                )
            when (stepPage) {
                0 -> WizardIntroCard()
                1 -> {
                    SmallTitle(text = stringResource(R.string.settings_library_scan))
                    SettingsCardGroup {
                        Column {
                            EllaSpinnerPreference(
                                title = stringResource(R.string.settings_library_source),
                                summary = stringResource(R.string.settings_library_source_summary),
                                items = librarySourceOptions.map { DropdownItem(title = it.second) },
                                selectedIndex = librarySourceOptions.indexOfFirst { it.first == librarySource }.coerceAtLeast(0),
                                onSelectedIndexChange = { index ->
                                    librarySourceOptions.getOrNull(index)?.first?.let { source ->
                                        if (source == SettingsManager.LIBRARY_SOURCE_NETEASE &&
                                            !com.ella.music.data.netease.NeteaseAccountStore.getInstance(context).account.value.loggedIn) {
                                            showNeteaseAccount = true
                                        }
                                        if (mainViewModel != null) mainViewModel.setLibrarySource(source)
                                        else scope.launch { settingsManager.setLibrarySource(source) }
                                    }
                                }
                            )
                            SwitchPreference(
                                title = stringResource(R.string.settings_cold_start_auto_scan),
                                summary = stringResource(R.string.settings_cold_start_auto_scan_summary),
                                checked = coldStartAutoScan,
                                onCheckedChange = { scope.launch { settingsManager.setColdStartAutoScan(it) } }
                            )
                            top.yukonga.miuix.kmp.preference.ArrowPreference(
                                title = stringResource(R.string.settings_scan_folders),
                                summary = stringResource(R.string.settings_scan_folders_summary),
                                onClick = onOpenScanFolders
                            )
                            SwitchPreference(
                                title = stringResource(R.string.settings_filter_video_files),
                                summary = stringResource(R.string.settings_filter_video_files_summary),
                                checked = filterVideoFiles,
                                onCheckedChange = { scope.launch { settingsManager.setFilterVideoFiles(it) } }
                            )
                        }
                    }
                }
                2 -> {
                    SmallTitle(text = stringResource(R.string.settings_player_page_style))
                    SettingsCardGroup {
                        Column {
                            EllaSpinnerPreference(
                                title = stringResource(R.string.settings_player_page_style),
                                summary = stringResource(R.string.settings_player_page_style_summary),
                                items = playerPageStyleOptions.map { DropdownItem(title = it.second) },
                                selectedIndex = selectedPlayerPageStyle,
                                onSelectedIndexChange = { index ->
                                    playerPageStyleOptions.getOrNull(index)?.first?.let { style ->
                                        scope.launch { settingsManager.setPlayerPageStyle(style) }
                                    }
                                }
                            )
                            EllaSpinnerPreference(
                                title = stringResource(R.string.settings_player_bg_theme),
                                summary = stringResource(R.string.settings_player_bg_theme_summary),
                                items = playerBackgroundThemeLabels.map { DropdownItem(title = it) },
                                selectedIndex = playerBackgroundTheme.coerceIn(playerBackgroundThemeLabels.indices),
                                onSelectedIndexChange = { index ->
                                    scope.launch { settingsManager.setPlayerBackgroundTheme(index) }
                                }
                            )
                            SwitchPreference(
                                title = stringResource(R.string.settings_player_immersive_cover),
                                summary = stringResource(R.string.settings_player_immersive_cover_summary),
                                checked = playerImmersiveCover,
                                onCheckedChange = { scope.launch { settingsManager.setPlayerImmersiveCover(it) } }
                            )
                            SwitchPreference(
                                title = stringResource(R.string.settings_player_show_song_annotation),
                                summary = stringResource(R.string.settings_player_show_song_annotation_summary),
                                checked = playerShowSongAnnotation,
                                onCheckedChange = { scope.launch { settingsManager.setPlayerShowSongAnnotation(it) } }
                            )
                        }
                    }
                    SmallTitle(text = stringResource(R.string.settings_wizard_interface))
                    SettingsCardGroup {
                        Column {
                            EllaSpinnerPreference(
                                title = stringResource(R.string.settings_bottom_bar_style),
                                summary = when (bottomBarStyle) {
                                    com.ella.music.data.BottomBarStyle.Normal -> stringResource(R.string.settings_bottom_bar_style_summary_normal)
                                    com.ella.music.data.BottomBarStyle.Floating -> stringResource(R.string.settings_bottom_bar_style_summary_floating)
                                    com.ella.music.data.BottomBarStyle.LiquidGlass -> stringResource(R.string.settings_bottom_bar_style_summary_liquid)
                                    com.ella.music.data.BottomBarStyle.FloatingPill -> stringResource(R.string.settings_bottom_bar_style_summary_floating_pill)
                                },
                                items = bottomBarStyleOptions.map { DropdownItem(title = it.second) },
                                selectedIndex = bottomBarStyleOptions.indexOfFirst { it.first == bottomBarStyle }.coerceAtLeast(0),
                                onSelectedIndexChange = { index ->
                                    bottomBarStyleOptions.getOrNull(index)?.first?.let { style ->
                                        scope.launch { settingsManager.setBottomBarStyle(style) }
                                    }
                                }
                            )
                            SwitchPreference(
                                title = stringResource(R.string.settings_app_now_playing_flow_background),
                                summary = stringResource(R.string.settings_wizard_flow_background_summary),
                                checked = appNowPlayingFlowBackground,
                                onCheckedChange = { scope.launch { settingsManager.setAppNowPlayingFlowBackground(it) } }
                            )
                        }
                    }
                }
                3 -> {
                    SettingsDynamicCoverSection()
                    SettingsMusicVideoSection()
                    SettingsArtistCoverSection()
                    SettingsCardGroup {
                        top.yukonga.miuix.kmp.preference.ArrowPreference(
                            title = stringResource(R.string.settings_cover_media),
                            summary = stringResource(R.string.settings_cover_media_summary),
                            onClick = onOpenCoverMedia
                        )
                    }
                }
                else -> WizardIntroCard(done = true)
            }
            Spacer(modifier = Modifier.height(24.dp))
        }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(bottom = 28.dp),
                contentAlignment = Alignment.Center
            ) {
                // The OOBE next button: a blurred circle over the page backdrop with the
                // arrow glyph, animating in at 1340ms like AnimHelper.startPageBtnAnim
                // (alpha 0→1, scale 0.9→1, cubicOut 450ms).
                val nextEnter = remember { Animatable(0f) }
                LaunchedEffect(Unit) {
                    nextEnter.animateTo(1f, tween(450, delayMillis = 1340, easing = EaseOutCubic))
                }
                Box(
                    modifier = Modifier
                        .graphicsLayer {
                            alpha = nextEnter.value
                            val s = 0.9f + 0.1f * nextEnter.value
                            scaleX = s
                            scaleY = s
                        }
                        .size(58.dp)
                        .glassPanel(
                            backdrop = backdrop,
                            shape = GlassShape(29.dp),
                            style = GlassDefaults.Style,
                            material = GlassTopAppBarDefaults.buttonMaterial(),
                            stroke = GlassTopAppBarDefaults.buttonStroke().takeIf { isDark },
                            shadow = GlassShadows.Regular,
                            shading = false,
                            fallback = Modifier.clip(CircleShape).background(MiuixTheme.colorScheme.primary),
                        )
                        .clip(CircleShape)
                        .clickable {
                            if (step == lastStep) completeWizard() else step += 1
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (step == lastStep) EllaIcons.Ok else OobeNextArrowIcon,
                        contentDescription = stringResource(
                            if (step == lastStep) R.string.settings_setup_wizard_finish else R.string.settings_setup_wizard_next
                        ),
                        tint = if (isDark) Color.White else MiuixTheme.colorScheme.onBackground,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
        }
    }
}

// The OOBE next arrow, vendored from com.android.provision's res/drawable/icon_arrow.xml.
private val OobeNextArrowIcon: ImageVector by lazy {
    ImageVector.Builder(
        name = "OobeNextArrow",
        defaultWidth = 30.5f.dp,
        defaultHeight = 22.44f.dp,
        viewportWidth = 30.51f,
        viewportHeight = 22.44f,
        autoMirror = true,
    ).addPath(
        pathData = addPathNodes(
            "M29.7773,11.9345C30.0173,11.6945 30.1371,11.3798 30.1366,11.0651" +
                "C30.1406,10.746 30.0209,10.4256 29.7774,10.182L20.9212,1.3259" +
                "C20.4421,0.8468 19.6652,0.8468 19.1861,1.3259C18.707,1.8051 18.707,2.5819" +
                " 19.1861,3.0611L25.7778,9.6528L1.6739,9.6527C0.9532,9.6527 0.3689,10.237" +
                " 0.3689,10.9577C0.3689,11.6785 0.9532,12.2627 1.6739,12.2627L25.9788,12.2627" +
                "L19.186,19.0555C18.7069,19.5346 18.7069,20.3115 19.186,20.7906" +
                "C19.6652,21.2698 20.442,21.2698 20.9212,20.7906L29.7773,11.9345Z"
        ),
        fill = SolidColor(Color.Black),
        pathFillType = PathFillType.NonZero,
    ).build()
}

@Composable
private fun WizardIntroCard(done: Boolean = false) {
    SettingsCardGroup {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = stringResource(
                    if (done) R.string.settings_setup_wizard_done_title else R.string.settings_setup_wizard_welcome_title
                ),
                fontSize = 18.sp,
                color = MiuixTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = stringResource(
                    if (done) R.string.settings_setup_wizard_done_summary else R.string.settings_setup_wizard_welcome_summary
                ),
                fontSize = 14.sp,
                color = MiuixTheme.colorScheme.onSurfaceVariantSummary
            )
        }
    }
}
