package com.charshine.app

import android.app.Activity
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Typeface
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.ContentTransform
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntRect
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupPositionProvider
import androidx.compose.ui.window.PopupProperties
import androidx.core.view.WindowCompat
import java.io.File
import kotlin.math.abs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import top.yukonga.miuix.kmp.basic.Button
import top.yukonga.miuix.kmp.basic.Card
import top.yukonga.miuix.kmp.basic.Scaffold
import top.yukonga.miuix.kmp.basic.SmallTitle
import top.yukonga.miuix.kmp.basic.Text
import top.yukonga.miuix.kmp.icon.MiuixIcons
import top.yukonga.miuix.kmp.icon.extended.Clear
import top.yukonga.miuix.kmp.icon.extended.ListView
import top.yukonga.miuix.kmp.icon.extended.File
import top.yukonga.miuix.kmp.icon.extended.Filter
import top.yukonga.miuix.kmp.icon.extended.FileDownloads
import top.yukonga.miuix.kmp.icon.extended.Recent
import top.yukonga.miuix.kmp.icon.extended.Info
import top.yukonga.miuix.kmp.icon.extended.Link
import top.yukonga.miuix.kmp.icon.extended.Help
import top.yukonga.miuix.kmp.icon.extended.Image
import top.yukonga.miuix.kmp.icon.extended.Theme
import top.yukonga.miuix.kmp.icon.extended.Tune
import top.yukonga.miuix.kmp.icon.extended.Update
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.squircle.LocalSquircleEnabled
import top.yukonga.miuix.kmp.theme.MiuixTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        WindowCompat.setDecorFitsSystemWindows(window, false)
        setContent { CharShineMiuix() }
    }
}

private val SeedColors = listOf(
    "蓝" to Color(0xFF1A73E8),
    "紫" to Color(0xFF6750A4),
    "绿" to Color(0xFF34C759),
    "粉" to Color(0xFFF06292),
    "橙" to Color(0xFFF57C00),
)

@Composable
private fun CharShineMiuix() {
    val ctx = LocalContext.current
    val prefs = remember { ctx.getSharedPreferences("charshine", Context.MODE_PRIVATE) }
    var dark by remember { mutableStateOf(prefs.getBoolean("dark", false)) }
    var seedArgb by remember { mutableStateOf(prefs.getInt("seed", 0xFF1A73E8.toInt())) }
    var page by remember { mutableStateOf(0) }
    var cmapFont by remember { mutableStateOf<FontStore.FontEntry?>(null) }
    var welcomeShown by remember { mutableStateOf(prefs.getBoolean("welcome_shown", false)) }
    var welcomeReturnToSettings by remember { mutableStateOf(false) }
    var storageGranted by remember { mutableStateOf(false) }
    val requestStorage = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        storageGranted = granted
        if (granted) Toast.makeText(ctx, "已获得文件读取权限", Toast.LENGTH_SHORT).show()
        else Toast.makeText(ctx, "未授权，仍可通过系统选择器导入", Toast.LENGTH_SHORT).show()
    }
    var disclaimerOpen by remember { mutableStateOf(false) }
    var pendingImageImport by remember { mutableStateOf(false) }
    val customFontFile = remember { File(ctx.filesDir, "glyphs/custom.ttf") }
    var customCps by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var customEntry by remember { mutableStateOf<FontStore.FontEntry?>(null) }
    var customOwners by remember { mutableStateOf<Map<Int, String>>(emptyMap()) }
    var glyphTick by remember { mutableStateOf(0) }

    fun setGlyphOwner(cp: Int, fontId: String) {
        val m = HashMap(customOwners)
        m[cp] = fontId
        customOwners = m
        val sb = StringBuilder()
        for ((k, v) in m) {
            if (sb.isNotEmpty()) sb.append("\n")
            sb.append(k.toString(16)).append(':').append(v)
        }
        prefs.edit().putString("cg_owner", sb.toString()).apply()
    }
    var input by remember { mutableStateOf("U+E411") }
    var mode by remember { mutableStateOf(0) }
    val fontStore = remember { FontStore(ctx) }
    var fonts by remember { mutableStateOf(fontStore.entries()) }
    var fontIndex by remember { mutableStateOf(0) }
    var history by remember {
        mutableStateOf(prefs.getString("history", "")?.split("\n")?.filter { it.isNotBlank() } ?: emptyList())
    }
    var loading by remember { mutableStateOf(false) }
    var loadingText by remember { mutableStateOf("") }
    val scope = rememberCoroutineScope()

    val versionName = remember {
        try {
            ctx.packageManager.getPackageInfo(ctx.packageName, 0).versionName ?: "1.44"
        } catch (t: Throwable) {
            "1.44"
        }
    }
    var updateInfo by remember { mutableStateOf<UpdateChecker.Info?>(null) }
    var updateChecking by remember { mutableStateOf(false) }

    fun checkUpdate(manual: Boolean) {
        if (updateChecking) return
        updateChecking = true
        scope.launch {
            val info = withContext(Dispatchers.IO) { UpdateChecker.latest() }
            updateChecking = false
            if (info != null && UpdateChecker.isNewer(info.version, versionName)) {
                updateInfo = info
            } else if (manual) {
                Toast.makeText(
                    ctx,
                    if (info == null) "检查更新失败（可能没网络）" else "已是最新版本 $versionName",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    LaunchedEffect(Unit) {
        val info = withContext(Dispatchers.IO) { UpdateChecker.latest() }
        if (info != null && UpdateChecker.isNewer(info.version, versionName)) updateInfo = info
    }

    val colors = remember(seedArgb, dark) { TonalTheme.miuix(seedArgb, dark) }

    val view = LocalView.current
    SideEffect {
        val w = (view.context as? Activity)?.window ?: return@SideEffect
        val c = WindowCompat.getInsetsController(w, view)
        c.isAppearanceLightStatusBars = !dark
        c.isAppearanceLightNavigationBars = !dark
    }

    val fontPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            loading = true
            loadingText = "正在导入字体…"
            scope.launch {
                val start = System.currentTimeMillis()
                val e = fontStore.import(uri)
                val list = fontStore.entries()
                fonts = list
                // 导入本身很快，加载弹窗至少显示 4.6 秒（七形状 7×650ms 走完一轮），方便看清加载动画
                val elapsed = System.currentTimeMillis() - start
                if (elapsed < 4600L) delay(4600L - elapsed)
                if (e != null) {
                    val idx = list.indexOfFirst { it.id == e.id }
                    if (idx >= 0) fontIndex = idx
                    Toast.makeText(ctx, "已导入字体：${e.label}", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(ctx, "导入失败：不是可用的字体文件", Toast.LENGTH_SHORT).show()
                }
                loading = false
            }
        }
    }

    fun useCode(cp: Int) {
        val s = UnicodeInfo.formatCp(cp)
        val list = (listOf(s) + history.filter { it != s }).take(12)
        history = list
        prefs.edit().putString("history", list.joinToString("\n")).apply()
    }

    LaunchedEffect(glyphTick) {
        withContext(Dispatchers.IO) {
            try {
                val legacy = File(ctx.filesDir, "fonts/自定义字体.ttf")
                if (legacy.exists() && !customFontFile.exists()) {
                    customFontFile.parentFile?.mkdirs()
                    legacy.copyTo(customFontFile, overwrite = true)
                    legacy.delete()
                }
            } catch (t: Throwable) {
            }
        }
        val keys: Set<Int> = withContext(Dispatchers.IO) {
            try {
                if (customFontFile.exists()) GlyphFont.readOwnFont(customFontFile.readBytes()).keys.toSet()
                else emptySet()
            } catch (t: Throwable) {
                emptySet()
            }
        }
        customCps = keys
        customEntry = if (keys.isEmpty()) null
        else FontStore.FontEntry("file:${customFontFile.absolutePath}", "手绘", file = customFontFile)
        val om = HashMap<Int, String>()
        for (line in (prefs.getString("cg_owner", "") ?: "").split("\n")) {
            if (line.isBlank()) continue
            val i = line.indexOf(':')
            if (i <= 0) continue
            val cp = line.substring(0, i).toIntOrNull(16) ?: continue
            om[cp] = line.substring(i + 1)
        }
        customOwners = om
    }

    CompositionLocalProvider(LocalSquircleEnabled provides false) {
        val m3Colors = remember(seedArgb, dark) { TonalTheme.material(seedArgb, dark) }
        androidx.compose.material3.MaterialTheme(colorScheme = m3Colors) {
        MiuixTheme(colors = colors) {
            Scaffold(
                containerColor = MiuixTheme.colorScheme.background,
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
            ) { _ ->
                Box(Modifier.fillMaxSize().background(MiuixTheme.colorScheme.background)) {
                    AnimatedContent(
                        targetState = page,
                        transitionSpec = { sharedAxisX(targetState > initialState) },
                        label = "page",
                    ) { p ->
                        when (p) {
                            0 -> MiuixMainPage(
                                input = input, onInput = { input = it },
                                mode = mode, onMode = { mode = it },
                                fonts = fonts, fontIndex = fontIndex, onFontIndex = { fontIndex = it },
                                fontStore = fontStore, onPickFont = { fontPicker.launch(arrayOf("*/*")) },
                                customCps = customCps,
                                customEntry = customEntry,
                                customOwners = customOwners,
                                onUse = { cp -> useCode(cp) },
                            )
                            1 -> MiuixHistoryPage(
                                history = history,
                                onPickHistory = { h -> input = h; mode = 0; page = 0 },
                                onClearHistory = {
                                    history = emptyList()
                                    prefs.edit().putString("history", "").apply()
                                },
                            )
                            2 -> MiuixFontsPage(
                                fonts = fonts,
                                fontIndex = fontIndex,
                                onFontIndex = { fontIndex = it },
                                onPickFont = { fontPicker.launch(arrayOf("*/*")) },
                                onDeleteFont = { f ->
                                    fontStore.delete(f)
                                    fonts = fontStore.entries()
                                    if (fontIndex >= fonts.size) fontIndex = 0
                                },
                                onOpenCharMap = { f -> cmapFont = f; page = 4 },
                            )
                            4 -> MiuixCharMapPage(
                                font = cmapFont,
                                fontStore = fontStore,
                                customCps = customCps,
                                customEntry = customEntry,
                                customOwners = customOwners,
                                onGlyphOwner = { cp -> setGlyphOwner(cp, cmapFont?.id ?: "") },
                                onGlyphsChanged = { glyphTick++ },
                                autoOpenImage = pendingImageImport,
                                onAutoOpenImageConsumed = { pendingImageImport = false },
                                onBack = { page = 2 },
                            )
                            else -> MiuixSettingsPage(
                                dark = dark,
                                onDark = {
                                    dark = it
                                    prefs.edit().putBoolean("dark", it).apply()
                                },
                                seedArgb = seedArgb,
                                onSeed = {
                                    seedArgb = it
                                    prefs.edit().putInt("seed", it).apply()
                                },
                                versionName = versionName,
                                onCheckUpdate = { checkUpdate(true) },
                                onOpenImageImport = {
                                    cmapFont = fonts.getOrNull(fontIndex)
                                    pendingImageImport = true
                                    page = 4
                                },
                                onOpenDisclaimer = { disclaimerOpen = true },
                                onReopenWelcome = { welcomeShown = false; welcomeReturnToSettings = true },
                            )
                        }
                    }
                    if (page < 4) {
                        MiuixGlassBottomBar(
                            selected = page,
                            onSelect = { page = it },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .navigationBarsPadding()
                                .padding(horizontal = 16.dp, vertical = 8.dp),
                        )
                    }
                    updateInfo?.let { info ->
                        UpdateDialog(
                            info = info,
                            currentVersion = versionName,
                            seedArgb = seedArgb,
                            dark = dark,
                            onDismiss = { updateInfo = null },
                            onDownload = {
                                try {
                                    val url = info.apkUrl ?: info.url
                                    ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
                                } catch (t: Throwable) {
                                }
                                updateInfo = null
                            },
                        )
                    }
                    if (!welcomeShown) WelcomePage(
                        versionName = versionName,
                        fromSettings = welcomeReturnToSettings,
                        storageGranted = storageGranted,
                        onRequestStorage = {
                            if (Build.VERSION.SDK_INT <= 28) {
                                requestStorage.launch(android.Manifest.permission.READ_EXTERNAL_STORAGE)
                            } else {
                                storageGranted = true
                                Toast.makeText(ctx, "Android 11+ 使用系统选择器，无需存储权限", Toast.LENGTH_SHORT).show()
                            }
                        },
                        onFinish = { ok ->
                            welcomeShown = true
                            prefs.edit().putBoolean("welcome_shown", true).apply()
                            if (welcomeReturnToSettings && !ok) page = 3
                            welcomeReturnToSettings = false
                        },
                        onOpenDisclaimer = { disclaimerOpen = true },
                    )
                    if (disclaimerOpen) DisclaimerPage(onBack = { disclaimerOpen = false })
                    if (loading) MiuixLoadingOverlay(loadingText)
                }
            }
        }
        }
    }
}

private fun AnimatedContentTransitionScope<Int>.sharedAxisX(forward: Boolean): ContentTransform {
    val enter = slideInHorizontally(animationSpec = tween(420)) { if (forward) it else -it } + fadeIn(tween(420))
    val exit = slideOutHorizontally(animationSpec = tween(420)) { if (forward) -it else it } + fadeOut(tween(420))
    return (enter togetherWith exit).using(SizeTransform(clip = false))
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MiuixMainPage(
    input: String,
    onInput: (String) -> Unit,
    mode: Int,
    onMode: (Int) -> Unit,
    fonts: List<FontStore.FontEntry>,
    fontIndex: Int,
    onFontIndex: (Int) -> Unit,
    fontStore: FontStore,
    onPickFont: () -> Unit,
    customCps: Set<Int>,
    customEntry: FontStore.FontEntry?,
    customOwners: Map<Int, String>,
    onUse: (Int) -> Unit,
) {
    val c = MiuixTheme.colorScheme
    val ctx = LocalContext.current
    val clipboard = LocalClipboardManager.current
    val previewFontId = fonts.getOrNull(fontIndex)?.id
    // 只显示属于当前预览字体的自绘/拼字（旧数据没有 owner 的当通配）
    val myCustomCps = remember(customCps, customOwners, previewFontId) {
        customCps.filter { customOwners[it] == null || customOwners[it] == previewFontId }.toSet()
    }

    fun copyText(s: String, cp: Int) {
        clipboard.setText(AnnotatedString(s))
        onUse(cp)
        Toast.makeText(ctx, "已复制：$s", Toast.LENGTH_SHORT).show()
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Spacer(Modifier.height(10.dp))
        Row(Modifier.padding(horizontal = 16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("UnicodePadX", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = c.onBackground)
                Text("码位 ⇄ 字符 · 把显示不出的字显示出来", fontSize = 12.sp, color = c.onBackgroundVariant)
            }
        }
        Spacer(Modifier.height(12.dp))

        Row(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            MiuixModeChip("码位 → 字符", mode == 0) { onMode(0) }
            MiuixModeChip("字符 → 码位", mode == 1) { onMode(1) }
        }
        Spacer(Modifier.height(10.dp))

        TextField(
            value = input,
            onValueChange = onInput,
            modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
            label = if (mode == 0) "输入码位，如 U+E411" else "输入字符或文本",
            singleLine = true,
        )
        Spacer(Modifier.height(8.dp))

        FlowRow(Modifier.padding(horizontal = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("U+E411", "U+D4C8", "U+0336", "U+9FE0").forEach { s ->
                Box(
                    Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(c.surfaceContainerHigh)
                        .clickable { onMode(0); onInput(s) }
                        .padding(horizontal = 12.dp, vertical = 7.dp),
                ) {
                    Text(s, fontSize = 12.sp, color = c.onSurface)
                }
            }
        }
        Spacer(Modifier.height(12.dp))

        val singleFont = fonts.getOrNull(fontIndex)
        if (mode == 0) {
            val codes = remember(input) { UnicodeInfo.parseCodes(input) }
            when {
                codes == null -> MiuixHintCard("无法解析这个输入。可以输入 U+E411、0xE411、E411、\\uE411 或十进制 58385，多个码位用空格分隔。")
                codes.size == 1 -> MiuixSingleResult(
                    cp = codes[0],
                    fonts = fonts,
                    fontIndex = fontIndex,
                    fontStore = fontStore,
                    customFont = if (codes[0] in myCustomCps) customEntry else null,
                    onCopy = { cp -> copyText(UnicodeInfo.textOf(cp), cp) },
                    onCopyCode = { cp -> copyText(UnicodeInfo.formatCp(cp), cp) },
                )
                codes.size > 1 -> Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    codes.forEach { cp ->
                        val f = if (cp in myCustomCps) customEntry else singleFont
                        MiuixSmallResult(cp, fontStore, f) { x -> copyText(UnicodeInfo.textOf(x), x) }
                    }
                }
            }
        } else {
            val cps = remember(input) { UnicodeInfo.codesOf(input) }
            if (cps.isEmpty()) {
                MiuixHintCard("输入字符或文本，查看每个字符对应的码位。")
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    cps.forEach { cp ->
                        val f = if (cp in myCustomCps) customEntry else singleFont
                        MiuixSmallResult(cp, fontStore, f) { x -> copyText(UnicodeInfo.formatCp(x), x) }
                    }
                }
            }
        }

        Spacer(Modifier.height(16.dp))
        MiuixFontCard(fonts, fontIndex, onFontIndex, onPickFont)

        Spacer(Modifier.height(110.dp))
    }
}

@Composable
private fun MiuixModeChip(text: String, selected: Boolean, onClick: () -> Unit) {
    val c = MiuixTheme.colorScheme
    Box(
        Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) c.primaryContainer else c.surfaceContainerHigh)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
    ) {
        Text(
            text,
            fontSize = 13.sp,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
            color = if (selected) c.onPrimaryContainer else c.onBackgroundVariant,
        )
    }
}

@Composable
private fun MiuixHintCard(text: String) {
    val c = MiuixTheme.colorScheme
    Card(Modifier.padding(horizontal = 16.dp).fillMaxWidth(), cornerRadius = 16.dp) {
        Text(text, fontSize = 13.sp, color = c.onBackgroundVariant, modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp))
    }
}

@Composable
private fun MiuixSingleResult(
    cp: Int,
    fonts: List<FontStore.FontEntry>,
    fontIndex: Int,
    fontStore: FontStore,
    customFont: FontStore.FontEntry? = null,
    customText: String? = null,
    onCopy: (Int) -> Unit,
    onCopyCode: (Int) -> Unit,
) {
    val c = MiuixTheme.colorScheme
    val info = remember(cp) { UnicodeInfo.info(cp) }
    val font = customFont ?: fonts.getOrNull(fontIndex)
    val glyphOk = remember(cp, fontIndex, fonts, customFont) { fontStore.hasGlyph(font, info.text) }
    val sysOk = remember(cp) { fontStore.systemHasGlyph(info.text) }

    Card(Modifier.padding(horizontal = 16.dp).fillMaxWidth(), cornerRadius = 16.dp) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White),
                contentAlignment = Alignment.Center,
            ) {
                if (customText != null) {
                    Text(customText, fontSize = 56.sp, color = Color.Black)
                } else if (glyphOk) {
                    CharGlyphView(info.text, font, fontStore, Modifier.fillMaxSize(), Color.Black)
                } else {
                    Box(
                        Modifier
                            .size(110.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(c.surfaceContainerHighest)
                            .border(1.5.dp, c.outline, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Text(
                            UnicodeInfo.formatCp(cp),
                            fontSize = 18.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            color = c.onBackgroundVariant,
                        )
                    }
                }
            }
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(if (glyphOk || customText != null) c.primary else c.error))
                Spacer(Modifier.width(6.dp))
                Text(
                    when {
                        customText != null -> "使用自定义字显示：$customText"
                        glyphOk -> "当前字体可以显示这个字符"
                        else -> "当前字体没有这个字符的字形（显示成方框）"
                    },
                    fontSize = 12.sp,
                    color = if (glyphOk || customText != null) c.onBackgroundVariant else c.error,
                )
            }
            Spacer(Modifier.height(8.dp))
            InfoRow("码位", UnicodeInfo.formatCp(cp))
            InfoRow("十进制", cp.toString())
            InfoRow("UTF-8", info.utf8)
            InfoRow("UTF-16", info.utf16)
            InfoRow("名称", info.name)
            InfoRow("类别", info.kind)
            info.note?.let {
                Text(it, fontSize = 12.sp, color = c.onBackgroundVariant, modifier = Modifier.padding(top = 6.dp))
            }
            if (!glyphOk) {
                Text(
                    "提示：系统字体也${if (sysOk) "能" else "不能"}显示它。导入一个包含这个码位的字体（如图标字体）后，在下方「预览字体」里选中它即可显示。",
                    fontSize = 12.sp,
                    color = c.onBackgroundVariant,
                    modifier = Modifier.padding(top = 6.dp),
                )
            }
            Spacer(Modifier.height(12.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                androidx.compose.material3.FilledTonalButton(onClick = { onCopy(cp) }, shape = RoundedCornerShape(22.dp), contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)) { Text("复制字符") }
                androidx.compose.material3.TextButton(onClick = { onCopyCode(cp) }) { Text("复制码位") }
            }
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    val c = MiuixTheme.colorScheme
    Row(Modifier.fillMaxWidth().padding(vertical = 3.dp)) {
        Text(label, fontSize = 13.sp, color = c.onBackgroundVariant, modifier = Modifier.width(64.dp))
        Text(
            value,
            fontSize = 13.sp,
            color = c.onSurface,
            fontFamily = FontFamily.Monospace,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun MiuixSmallResult(
    cp: Int,
    fontStore: FontStore,
    font: FontStore.FontEntry?,
    onCopy: (Int) -> Unit,
) {
    val c = MiuixTheme.colorScheme
    val info = remember(cp) { UnicodeInfo.info(cp) }
    val ok = remember(cp, font?.id) { fontStore.hasGlyph(font, info.text) }
    Card(Modifier.padding(horizontal = 16.dp).fillMaxWidth(), cornerRadius = 14.dp) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(56.dp).clip(RoundedCornerShape(12.dp)).background(c.surfaceContainerHigh),
                contentAlignment = Alignment.Center,
            ) {
                if (ok) {
                    CharGlyphView(info.text, font, fontStore, Modifier.fillMaxSize(), Color.Black, 26f, autoSize = false)
                } else {
                    Text("□", fontSize = 22.sp, color = c.onBackgroundVariant)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(
                    UnicodeInfo.formatCp(cp),
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace,
                    fontSize = 15.sp,
                    color = c.onSurface,
                )
                Text(
                    info.name,
                    fontSize = 11.sp,
                    color = c.onBackgroundVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            androidx.compose.material3.TextButton(onClick = { onCopy(cp) }) { Text("复制") }
        }
    }
}

@Composable
private fun MiuixFontCard(
    fonts: List<FontStore.FontEntry>,
    fontIndex: Int,
    onFontIndex: (Int) -> Unit,
    onPickFont: () -> Unit,
) {
    val c = MiuixTheme.colorScheme
    val labels = fonts.map { f ->
        f.label + when {
            f.isSystem -> ""
            f.asset != null -> " · 内置"
            else -> " · 导入"
        }
    }
    val sel = fontIndex.coerceIn(0, (labels.size - 1).coerceAtLeast(0))
    // 面板是否在 composition 里 + 0..1 的动画进度（0 = 收起，1 = 展开）
    var panelShown by remember { mutableStateOf(false) }
    val panelAnim = remember { Animatable(0f) }
    val panelScope = rememberCoroutineScope()

    fun openPanel() {
        panelShown = true
        panelScope.launch {
            panelAnim.animateTo(1f, tween(200))
        }
    }

    fun closePanel() {
        if (!panelShown) return
        panelScope.launch {
            panelAnim.animateTo(0f, tween(160))
            panelShown = false
        }
    }

    val density = LocalDensity.current
    val posProvider = remember(density) {
        RightPanelPositionProvider(
            marginPx = with(density) { 16.dp.roundToPx() },
            gapPx = with(density) { 8.dp.roundToPx() },
        )
    }

    Card(Modifier.padding(horizontal = 16.dp).fillMaxWidth(), cornerRadius = 16.dp) {
        Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
            Text("预览字体", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = c.onSurface)
            Spacer(Modifier.height(6.dp))
            Box(Modifier.fillMaxWidth()) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(c.surfaceContainerHigh)
                        .clickable { openPanel() }
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    NavTabIcon(2, c.primary)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("选择字体", fontSize = 15.sp, color = c.onSurface)
                        Text(
                            "字符能不能显示，取决于字体里有没有它的字形",
                            fontSize = 11.sp,
                            color = c.onBackgroundVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Spacer(Modifier.width(6.dp))
                    Text(
                        labels.getOrNull(sel) ?: "系统默认",
                        fontSize = 13.sp,
                        color = c.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.widthIn(max = 88.dp),
                    )
                    Spacer(Modifier.width(4.dp))
                    UpDownArrows(c.onBackgroundVariant)
                }
                if (panelShown) {
                    Popup(
                        popupPositionProvider = posProvider,
                        onDismissRequest = { closePanel() },
                        properties = PopupProperties(focusable = true),
                    ) {
                        Box(
                            Modifier.graphicsLayer {
                                val p = panelAnim.value
                                val s = 0.9f + 0.1f * p
                                scaleX = s
                                scaleY = s
                                alpha = p
                                transformOrigin = TransformOrigin(1f, 0f)
                            },
                        ) {
                            MiuixDropdownPanel(
                                labels = labels,
                                selectedIndex = sel,
                                onSelect = { i ->
                                    closePanel()
                                    onFontIndex(i)
                                },
                            )
                        }
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
            androidx.compose.material3.FilledTonalButton(onClick = onPickFont, shape = RoundedCornerShape(22.dp), contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)) { Text("导入字体文件") }
        }
    }
}

/** 右侧长面板下拉：锚定在触发行下方（放不下则上方），右对齐，距屏幕边 16dp */
private class RightPanelPositionProvider(
    private val marginPx: Int,
    private val gapPx: Int,
) : PopupPositionProvider {
    override fun calculatePosition(
        anchorBounds: IntRect,
        windowSize: IntSize,
        layoutDirection: LayoutDirection,
        popupContentSize: IntSize,
    ): IntOffset {
        val maxX = (windowSize.width - marginPx - popupContentSize.width).coerceAtLeast(marginPx)
        val x = (anchorBounds.right - popupContentSize.width).coerceIn(marginPx, maxX)
        val below = anchorBounds.bottom + gapPx
        val above = anchorBounds.top - gapPx - popupContentSize.height
        val y = when {
            below + popupContentSize.height <= windowSize.height - marginPx -> below
            above >= marginPx -> above
            else -> (windowSize.height - marginPx - popupContentSize.height).coerceAtLeast(marginPx)
        }
        return IntOffset(x, y)
    }
}

@Composable
private fun UpDownArrows(color: Color) {
    Canvas(Modifier.size(14.dp)) {
        val w = size.width
        val h = size.height
        val up = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.5f, h * 0.12f)
            lineTo(w * 0.88f, h * 0.46f)
            lineTo(w * 0.12f, h * 0.46f)
            close()
        }
        drawPath(up, color)
        val down = androidx.compose.ui.graphics.Path().apply {
            moveTo(w * 0.5f, h * 0.88f)
            lineTo(w * 0.88f, h * 0.54f)
            lineTo(w * 0.12f, h * 0.54f)
            close()
        }
        drawPath(down, color)
    }
}

@Composable
private fun MiuixDropdownPanel(
    labels: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
) {
    val c = MiuixTheme.colorScheme
    val shape = RoundedCornerShape(20.dp)
    Column(
        Modifier
            .width(208.dp)
            .heightIn(max = 288.dp)
            .shadow(10.dp, shape)
            .clip(shape)
            .background(c.surface.copy(alpha = 0.95f))
            .border(1.dp, c.dividerLine, shape)
            .verticalScroll(rememberScrollState())
            .padding(vertical = 6.dp),
    ) {
        labels.forEachIndexed { i, label ->
            val selected = i == selectedIndex
            Row(
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = 46.dp)
                    .clickable { onSelect(i) }
                    .padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    label,
                    fontSize = 14.sp,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                    color = if (selected) c.primary else c.onSurface,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (selected) Text("✓", fontSize = 16.sp, color = c.primary)
            }
        }
    }
}

@Composable
private fun MiuixSettingsPage(
    dark: Boolean,
    onDark: (Boolean) -> Unit,
    seedArgb: Int,
    onSeed: (Int) -> Unit,
    versionName: String,
    onCheckUpdate: () -> Unit,
    onOpenImageImport: () -> Unit,
    onOpenDisclaimer: () -> Unit,
    onReopenWelcome: () -> Unit,
) {
    val c = MiuixTheme.colorScheme
    val ctx = LocalContext.current
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Spacer(Modifier.height(10.dp))
        Text("设置", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = c.onBackground, modifier = Modifier.padding(horizontal = 16.dp))
        Spacer(Modifier.height(8.dp))

        SmallTitle("外观", insideMargin = PaddingValues(horizontal = 16.dp, vertical = 6.dp))
        Card(Modifier.padding(horizontal = 16.dp).fillMaxWidth(), cornerRadius = 16.dp) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                androidx.compose.material3.Icon(
                    imageVector = MiuixIcons.Theme,
                    contentDescription = "深色模式",
                    tint = c.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("深色模式", fontSize = 16.sp, color = c.onSurface)
                    Text("使用 TonalSpot 深色配色", fontSize = 12.sp, color = c.onBackgroundVariant)
                }
                ExpressSwitch(checked = dark, onCheckedChange = onDark)
            }
        }

        Spacer(Modifier.height(12.dp))
        SmallTitle("种子色", insideMargin = PaddingValues(horizontal = 16.dp, vertical = 6.dp))
        Card(Modifier.padding(horizontal = 16.dp).fillMaxWidth(), cornerRadius = 16.dp) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                androidx.compose.material3.Icon(
                    imageVector = MiuixIcons.Theme,
                    contentDescription = "种子色",
                    tint = c.primary,
                    modifier = Modifier.size(24.dp),
                )
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text("种子色", fontSize = 16.sp, color = c.onSurface)
                    Text("TonalSpot 动态取色", fontSize = 11.sp, color = c.onBackgroundVariant)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                SeedColors.forEach { (_, color) ->
                    val selected = color.toArgb() == seedArgb
                    Box(
                        Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(color)
                            .border(if (selected) 3.dp else 0.dp, c.onSurface, CircleShape)
                            .clickable { onSeed(color.toArgb()) },
                    )
                }
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        SmallTitle("其他", insideMargin = PaddingValues(horizontal = 16.dp, vertical = 6.dp))
        Card(Modifier.padding(horizontal = 16.dp).fillMaxWidth(), cornerRadius = 16.dp) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable { onOpenDisclaimer() },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = MiuixIcons.Info,
                        contentDescription = "免责声明",
                        tint = c.primary,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("免责声明", fontSize = 15.sp, color = c.onSurface)
                        Text("使用条款与免责说明", fontSize = 11.sp, color = c.onBackgroundVariant)
                    }
                    Text("›", fontSize = 20.sp, color = c.onBackgroundVariant)
                }
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 56.dp).clickable { onReopenWelcome() },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = MiuixIcons.Help,
                        contentDescription = "欢迎导览",
                        tint = c.primary,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("欢迎导览", fontSize = 15.sp, color = c.onSurface)
                        Text("重新查看导览与权限说明", fontSize = 11.sp, color = c.onBackgroundVariant)
                    }
                    Text("›", fontSize = 20.sp, color = c.onBackgroundVariant)
                }
            }
        }

        Spacer(Modifier.height(12.dp))
        SmallTitle("关于", insideMargin = PaddingValues(horizontal = 16.dp, vertical = 6.dp))
        Card(Modifier.padding(horizontal = 16.dp).fillMaxWidth(), cornerRadius = 16.dp) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clickable {
                            try {
                                ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/ffuserc")))
                            } catch (t: Throwable) {
                            }
                        },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = MiuixIcons.Recent,
                        contentDescription = "原作者",
                        tint = c.primary,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("原作者", fontSize = 15.sp, color = c.onSurface)
                        Text("github.com/ffuserc", fontSize = 11.sp, color = c.onBackgroundVariant)
                    }
                    Text("›", fontSize = 20.sp, color = c.onBackgroundVariant)
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clickable {
                            try {
                                ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://github.com/ffuserc/UnicodePadX")))
                            } catch (t: Throwable) {
                            }
                        },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    CodeIcon(c.primary)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("GitHub 源代码", fontSize = 15.sp, color = c.onSurface)
                        Text("github.com/ffuserc/UnicodePadX", fontSize = 11.sp, color = c.onBackgroundVariant)
                    }
                    Text("›", fontSize = 20.sp, color = c.onBackgroundVariant)
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clickable {
                            try {
                                ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://b23.tv/bCnyIel")))
                            } catch (t: Throwable) {
                            }
                        },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BiliIcon(c.primary)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("B站", fontSize = 15.sp, color = c.onSurface)
                        Text("b23.tv/bCnyIel", fontSize = 11.sp, color = c.onBackgroundVariant)
                    }
                    Text("›", fontSize = 20.sp, color = c.onBackgroundVariant)
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clickable {
                            try {
                                ctx.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://v.douyin.com/o76jULdEYKw/")))
                            } catch (t: Throwable) {
                            }
                        },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    DouyinIcon(c.primary)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("抖音", fontSize = 15.sp, color = c.onSurface)
                        Text("v.douyin.com/o76jULdEYKw/", fontSize = 11.sp, color = c.onBackgroundVariant)
                    }
                    Text("›", fontSize = 20.sp, color = c.onBackgroundVariant)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        Card(Modifier.padding(horizontal = 16.dp).fillMaxWidth(), cornerRadius = 16.dp) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                Text("UnicodePadX", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = c.onSurface)
                Text("版本 $versionName", fontSize = 12.sp, color = c.onBackgroundVariant)
                Spacer(Modifier.height(6.dp))
                Text(
                    "输入 Unicode 码位（如 U+E411）转成字符；系统字体没有字形时，导入含该字形的字体即可显示。也支持把字符转成码位。",
                    fontSize = 13.sp,
                    color = c.onBackgroundVariant,
                )
                Spacer(Modifier.height(10.dp))
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 56.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = MiuixIcons.Update,
                        contentDescription = "检查更新",
                        tint = c.primary,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("检查更新", fontSize = 15.sp, color = c.onSurface)
                        Text("从 GitHub Releases 查最新版本", fontSize = 11.sp, color = c.onBackgroundVariant)
                    }
                    androidx.compose.material3.FilledTonalButton(
                        onClick = onCheckUpdate,
                        shape = RoundedCornerShape(22.dp),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                    ) { androidx.compose.material3.Text("检查") }
                }
            }
        }
        Spacer(Modifier.height(110.dp))
    }
}

@Composable
private fun MiuixHistoryPage(
    history: List<String>,
    onPickHistory: (String) -> Unit,
    onClearHistory: () -> Unit,
) {
    val c = MiuixTheme.colorScheme
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Spacer(Modifier.height(10.dp))
        Text(
            "历史",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = c.onBackground,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Spacer(Modifier.height(8.dp))
        if (history.isEmpty()) {
            Card(Modifier.padding(horizontal = 16.dp).fillMaxWidth(), cornerRadius = 16.dp) {
                Text(
                    "还没有历史记录。在「转换」页转换或复制码位后会出现在这里。",
                    fontSize = 13.sp,
                    color = c.onBackgroundVariant,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                )
            }
        } else {
            Card(Modifier.padding(horizontal = 16.dp).fillMaxWidth(), cornerRadius = 16.dp) {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                    history.forEach { h ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .heightIn(min = 56.dp)
                                .clickable { onPickHistory(h) },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            androidx.compose.material3.Icon(
                                imageVector = MiuixIcons.Recent,
                                contentDescription = "历史",
                                tint = c.primary,
                                modifier = Modifier.size(24.dp),
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(
                                h,
                                fontSize = 15.sp,
                                fontFamily = FontFamily.Monospace,
                                color = c.onSurface,
                                modifier = Modifier.weight(1f),
                            )
                            Text("›", fontSize = 20.sp, color = c.onBackgroundVariant)
                        }
                    }
                }
            }
            Spacer(Modifier.height(12.dp))
            Card(Modifier.padding(horizontal = 16.dp).fillMaxWidth(), cornerRadius = 16.dp) {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = MiuixIcons.Clear,
                        contentDescription = "清除历史",
                        tint = c.primary,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Text("共 ${history.size} 条", fontSize = 14.sp, color = c.onSurface, modifier = Modifier.weight(1f))
                    androidx.compose.material3.FilledTonalButton(
                        onClick = onClearHistory,
                        shape = RoundedCornerShape(22.dp),
                        contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                    ) { androidx.compose.material3.Text("清除历史") }
                }
            }
        }
        Spacer(Modifier.height(110.dp))
    }
}

@Composable
private fun MiuixFontsPage(
    fonts: List<FontStore.FontEntry>,
    fontIndex: Int,
    onFontIndex: (Int) -> Unit,
    onPickFont: () -> Unit,
    onDeleteFont: (FontStore.FontEntry) -> Unit,
    onOpenCharMap: (FontStore.FontEntry) -> Unit,
) {
    val c = MiuixTheme.colorScheme
    val imported = fonts.filter { it.file != null }
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        Spacer(Modifier.height(10.dp))
        Text(
            "字体",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = c.onBackground,
            modifier = Modifier.padding(horizontal = 16.dp),
        )
        Spacer(Modifier.height(8.dp))
        MiuixFontCard(fonts, fontIndex, onFontIndex, onPickFont)
        Spacer(Modifier.height(10.dp))
        val cur = fonts.getOrNull(fontIndex)
        if (cur != null && !cur.isSystem) {
            Card(Modifier.padding(horizontal = 16.dp).fillMaxWidth(), cornerRadius = 16.dp) {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 56.dp)
                        .clickable { onOpenCharMap(cur) }
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = MiuixIcons.FileDownloads,
                        contentDescription = "字符表",
                        tint = c.primary,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("查看「${cur.label}」的字符表", fontSize = 15.sp, color = c.onSurface)
                        Text("按 Unicode 分区浏览全部字符", fontSize = 11.sp, color = c.onBackgroundVariant)
                    }
                    Text("›", fontSize = 20.sp, color = c.onBackgroundVariant)
                }
            }
        }
        Spacer(Modifier.height(12.dp))
        SmallTitle("已导入字体", insideMargin = PaddingValues(horizontal = 16.dp, vertical = 6.dp))
        Card(Modifier.padding(horizontal = 16.dp).fillMaxWidth(), cornerRadius = 16.dp) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                if (imported.isEmpty()) {
                    Text(
                        "还没有导入字体。点上面的「导入字体文件」添加 ttf / otf；字体里有该码位的字形，字符就能显示。",
                        fontSize = 13.sp,
                        color = c.onBackgroundVariant,
                    )
                } else {
                    imported.forEach { f ->
                        Row(
                            Modifier.fillMaxWidth().heightIn(min = 56.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            androidx.compose.material3.Icon(
                                imageVector = MiuixIcons.File,
                                contentDescription = "字体",
                                tint = c.primary,
                                modifier = Modifier.size(24.dp),
                            )
                            Spacer(Modifier.width(12.dp))
                            Text(f.label, fontSize = 14.sp, color = c.onSurface, modifier = Modifier.weight(1f))
                            androidx.compose.material3.FilledTonalButton(
                                onClick = { onOpenCharMap(f) },
                                shape = RoundedCornerShape(22.dp),
                                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                            ) { androidx.compose.material3.Text("字符表") }
                            Spacer(Modifier.width(6.dp))
                            androidx.compose.material3.TextButton(onClick = { onDeleteFont(f) }) { Text("删除") }
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(110.dp))
    }
}

private data class BlockChars(
    val block: UnicodeBlocks.Block,
    val cps: List<Int>,
    val keys: List<String>,
)

private fun searchKey(cp: Int): String {
    val nm = try { Character.getName(cp) } catch (t: Throwable) { null } ?: ""
    return (UnicodeInfo.formatCp(cp) + " " + nm).lowercase()
}

private fun groupByBlocks(cps: List<Int>): List<BlockChars> {
    val out = ArrayList<BlockChars>()
    var curBlock: UnicodeBlocks.Block? = null
    var cur = ArrayList<Int>()
    var curKeys = ArrayList<String>()
    for (cp in cps) {
        val b = UnicodeBlocks.of(cp) ?: UnicodeBlocks.Block(cp, cp, "未分区")
        if (curBlock == null || b.start != curBlock.start || b.end != curBlock.end) {
            if (curBlock != null) out.add(BlockChars(curBlock, cur, curKeys))
            curBlock = b
            cur = ArrayList()
            curKeys = ArrayList()
        }
        cur.add(cp)
        curKeys.add(searchKey(cp))
    }
    if (curBlock != null) out.add(BlockChars(curBlock, cur, curKeys))
    // 每条 key 里也拼上分区名，方便按分区名搜索（如“字母”“私用区”）
    return out.map { bc ->
        val bn = bc.block.name.lowercase()
        bc.copy(keys = bc.keys.map { it + " " + bn })
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun MiuixCharMapPage(
    font: FontStore.FontEntry?,
    fontStore: FontStore,
    customCps: Set<Int>,
    customEntry: FontStore.FontEntry?,
    customOwners: Map<Int, String>,
    onGlyphOwner: (Int) -> Unit,
    onGlyphsChanged: () -> Unit,
    autoOpenImage: Boolean,
    onAutoOpenImageConsumed: () -> Unit,
    onBack: () -> Unit,
) {
    val c = MiuixTheme.colorScheme
    val ctx = LocalContext.current
    var blocks by remember(font?.id) { mutableStateOf<List<BlockChars>?>(null) }
    var total by remember(font?.id) { mutableStateOf(0) }
    var query by remember { mutableStateOf("") }
    var blockIdx by remember { mutableStateOf(0) }
    var showCreate by remember { mutableStateOf(false) }
    var showCombine by remember { mutableStateOf(false) }
    var showImage by remember { mutableStateOf(false) }
    var onlyExisting by remember { mutableStateOf(false) }

    LaunchedEffect(onlyExisting) { blockIdx = 0 }

    LaunchedEffect(autoOpenImage) {
        if (autoOpenImage) {
            showImage = true
            onAutoOpenImageConsumed()
        }
    }

    // 分区下拉的展开/收起动画
    var blockShown by remember { mutableStateOf(false) }
    val blockAnim = remember { Animatable(0f) }
    val blockScope = rememberCoroutineScope()
    fun openBlock() {
        blockShown = true
        blockScope.launch { blockAnim.animateTo(1f, tween(200)) }
    }
    fun closeBlock() {
        if (!blockShown) return
        blockScope.launch {
            blockAnim.animateTo(0f, tween(160))
            blockShown = false
        }
    }
    val density = LocalDensity.current
    val posProvider = remember(density) {
        RightPanelPositionProvider(
            marginPx = with(density) { 16.dp.roundToPx() },
            gapPx = with(density) { 8.dp.roundToPx() },
        )
    }
    val clipboard = LocalClipboardManager.current
    // 手绘/拼字字形库：不是“字体”，只是一个内部文件；只合并属于当前字体的那些字
    val myCustomCps = remember(customCps, customOwners, font?.id) {
        customCps.filter { customOwners[it] == null || customOwners[it] == font?.id }.toSet()
    }
    val customFontFile = remember { File(ctx.filesDir, "glyphs/custom.ttf") }
    val tf = remember(font?.id) { fontStore.typeface(font) }
    val exportLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("font/ttf")) { uri ->
        if (uri != null) {
            try {
                ctx.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(customFontFile.readBytes())
                }
                Toast.makeText(ctx, "已下载字体：${uri.lastPathSegment}", Toast.LENGTH_SHORT).show()
            } catch (t: Throwable) {
                Toast.makeText(ctx, "导出失败：${t.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    fun saveGlyph(cp: Int, contours: List<List<GlyphPoint>>) {
        val merged = LinkedHashMap<Int, List<List<GlyphPoint>>>()
        try {
            if (customFontFile.exists()) merged.putAll(GlyphFont.readOwnFont(customFontFile.readBytes()))
        } catch (t: Throwable) {
        }
        merged[cp] = contours
        try {
            customFontFile.parentFile?.mkdirs()
            customFontFile.writeBytes(GlyphFont.buildFont(merged))
            Toast.makeText(ctx, "已写入字符表：${UnicodeInfo.formatCp(cp)}（手绘/拼字 ${merged.size} 个）", Toast.LENGTH_SHORT).show()
            query = ""
            blockIdx = 0
            onGlyphOwner(cp)
            onGlyphsChanged()
        } catch (t: Throwable) {
            Toast.makeText(ctx, "写入失败：${t.message}", Toast.LENGTH_SHORT).show()
        }
    }

    LaunchedEffect(font?.id, myCustomCps) {
        if (font == null) {
            blocks = emptyList()
            total = 0
            return@LaunchedEffect
        }
        val list = withContext(Dispatchers.IO) { FontCmap.readCodePoints(ctx, font) }
        val union = if (myCustomCps.isEmpty()) list else (list + myCustomCps).distinct().sorted()
        total = union.size
        blocks = groupByBlocks(union)
    }

    // 分区下拉：默认全部 353 个；打开「只显示已有区域」后只列当前字体实际有字符的分区
    val blockNames: List<String> = remember(onlyExisting, blocks) {
        val l = ArrayList<String>()
        l.add("全部")
        if (onlyExisting) {
            blocks?.forEach { l.add(it.block.name) }
        } else {
            UnicodeBlocks.blocks.forEach { l.add(it.name) }
        }
        l
    }
    val safeIdx = blockIdx.coerceIn(0, (blockNames.size - 1).coerceAtLeast(0))

    val q = query.trim().lowercase()
    val shown: List<BlockChars> = remember(blocks, safeIdx, q, blockNames) {
        val base: List<BlockChars> = if (safeIdx == 0) {
            blocks ?: emptyList()
        } else {
            (blocks ?: emptyList()).filter { it.block.name == blockNames.getOrNull(safeIdx) }
        }
        if (q.isEmpty()) base
        else base.mapNotNull { bc ->
            val idxs = bc.cps.indices.filter { bc.keys[it].contains(q) }
            if (idxs.isEmpty()) null
            else BlockChars(bc.block, idxs.map { bc.cps[it] }, idxs.map { bc.keys[it] })
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
        ) {
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                androidx.compose.material3.TextButton(onClick = onBack) { Text("← 返回") }
                Column(Modifier.weight(1f)) {
                    Text("字符表", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = c.onSurface)
                    Text(
                        (font?.label ?: "—") + " · 共 $total 个字符 · ${blocks?.size ?: 0} 个分区",
                        fontSize = 11.sp,
                        color = c.onBackgroundVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                androidx.compose.material3.FilledTonalButton(
                    onClick = {
                        if (!customFontFile.exists()) {
                            Toast.makeText(ctx, "还没有手绘/拼字，没有可下载的字体", Toast.LENGTH_SHORT).show()
                        } else {
                            exportLauncher.launch("UnicodePadX-created.ttf")
                        }
                    },
                    shape = RoundedCornerShape(22.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                ) { androidx.compose.material3.Text("下载字体") }
                /*
                    onClick = {
                        if (!customFontFile.exists()) {
                            Toast.makeText(ctx, "还没有手绘/拼字，没有可下载的字体", Toast.LENGTH_SHORT).show()
                        } else {
                        }
                    },
                )
                */
            }

            TextField(
                value = query,
                onValueChange = { query = it },
                modifier = Modifier.padding(horizontal = 16.dp).fillMaxWidth(),
                label = "搜索：字符 / U+码位 / 名称",
                singleLine = true,
            )
            Spacer(Modifier.height(6.dp))

            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.fillMaxWidth()) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(c.surfaceContainerHigh)
                            .clickable { openBlock() }
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        androidx.compose.material3.Icon(
                            imageVector = MiuixIcons.FileDownloads,
                            contentDescription = "分区",
                            tint = c.primary,
                            modifier = Modifier.size(24.dp),
                        )
                        Spacer(Modifier.width(8.dp))
                        Text("分区", fontSize = 12.sp, color = c.onBackgroundVariant)
                        Spacer(Modifier.width(8.dp))
                        Text(
                            blockNames.getOrNull(safeIdx) ?: "全部",
                            fontSize = 14.sp,
                            color = c.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f),
                        )
                        Spacer(Modifier.width(4.dp))
                        UpDownArrows(c.onBackgroundVariant)
                    }
                    if (blockShown) {
                        Popup(
                            popupPositionProvider = posProvider,
                            onDismissRequest = { closeBlock() },
                            properties = PopupProperties(focusable = true),
                        ) {
                            Box(
                                Modifier.graphicsLayer {
                                    val p = blockAnim.value
                                    val sc = 0.9f + 0.1f * p
                                    scaleX = sc
                                    scaleY = sc
                                    alpha = p
                                    transformOrigin = TransformOrigin(1f, 0f)
                                },
                            ) {
                                MiuixDropdownPanel(
                                    labels = blockNames,
                                    selectedIndex = safeIdx,
                                    onSelect = { i -> closeBlock(); blockIdx = i },
                                )
                            }
                        }
                    }
                }
            }
            Spacer(Modifier.height(6.dp))
            Card(Modifier.padding(horizontal = 16.dp).fillMaxWidth(), cornerRadius = 16.dp) {
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    androidx.compose.material3.Icon(
                        imageVector = MiuixIcons.Filter,
                        contentDescription = "只显示已有区域",
                        tint = c.primary,
                        modifier = Modifier.size(24.dp),
                    )
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("只显示已有区域", fontSize = 15.sp, color = c.onSurface)
                        Text("关闭时列出全部 ${UnicodeBlocks.blocks.size} 个 Unicode 分区", fontSize = 11.sp, color = c.onBackgroundVariant)
                    }
                    ExpressSwitch(checked = onlyExisting, onCheckedChange = { onlyExisting = it })
                }
            }
            Spacer(Modifier.height(6.dp))
            Row(
                Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                androidx.compose.material3.FilledTonalButton(onClick = { showCreate = true }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(22.dp)) {
                    Text("手绘", fontSize = 12.sp)
                }
                androidx.compose.material3.FilledTonalButton(onClick = { showCombine = true }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(22.dp)) {
                    Text("部件拼字", fontSize = 12.sp)
                }
                androidx.compose.material3.FilledTonalButton(onClick = { showImage = true }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(22.dp)) {
                    Text("图片导入", fontSize = 12.sp)
                }
            }
            Spacer(Modifier.height(6.dp))

            val bs = blocks
            when {
                bs == null -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("正在读取字体的字符表…", fontSize = 14.sp, color = c.onBackgroundVariant)
                }
                shown.isEmpty() -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        if (q.isEmpty()) "这个字体没有可读的字符（或不是 ttf / otf）。" else "没有匹配「$query」的字符",
                        fontSize = 14.sp,
                        color = c.onBackgroundVariant,
                    )
                }
                else -> LazyColumn(Modifier.fillMaxSize()) {
                    shown.forEach { bc ->
                        stickyHeader {
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .background(c.surfaceContainer)
                                    .padding(horizontal = 16.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    bc.block.name,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = c.primary,
                                    modifier = Modifier.weight(1f),
                                )
                                Text(
                                    "${bc.cps.size} 个 · ${UnicodeInfo.formatCp(bc.cps.first())}–${UnicodeInfo.formatCp(bc.cps.last())}",
                                    fontSize = 11.sp,
                                    color = c.onBackgroundVariant,
                                )
                            }
                        }
                        items(bc.cps) { cp ->
                            val isCustom = cp in myCustomCps
                            CharMapRow(
                                cp = cp,
                                font = if (isCustom) customEntry else font,
                                isCustom = isCustom,
                                fontStore = fontStore,
                                onCopyChar = {
                                    clipboard.setText(AnnotatedString(UnicodeInfo.textOf(cp)))
                                    Toast.makeText(ctx, "已复制字符 ${UnicodeInfo.formatCp(cp)}", Toast.LENGTH_SHORT).show()
                                },
                                onCopyCode = {
                                    clipboard.setText(AnnotatedString(UnicodeInfo.formatCp(cp)))
                                    Toast.makeText(ctx, "已复制码位 ${UnicodeInfo.formatCp(cp)}", Toast.LENGTH_SHORT).show()
                                },
                            )
                        }
                    }
                }
            }
        }
        if (showCreate) {
            DrawCharDialog(
                onDismiss = { showCreate = false },
                onSave = { cp, strokes ->
                    saveGlyph(cp, GlyphFont.strokesToContours(strokes))
                    showCreate = false
                },
            )
        }
        if (showCombine) {
            CombineCharDialog(
                tf = tf,
                fontLabel = font?.label ?: "系统默认",
                onDismiss = { showCombine = false },
                onSave = { cp, contours ->
                    saveGlyph(cp, contours)
                    showCombine = false
                },
            )
        }
        if (showImage) {
            ImageCharDialog(
                onDismiss = { showImage = false },
                onSave = { cp, contours ->
                    saveGlyph(cp, contours)
                    showImage = false
                },
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun CharMapRow(
    cp: Int,
    font: FontStore.FontEntry?,
    isCustom: Boolean,
    fontStore: FontStore,
    onCopyChar: () -> Unit,
    onCopyCode: () -> Unit,
) {
    val c = MiuixTheme.colorScheme
    val fontName = remember(cp) { UnicodeInfo.info(cp).name }
    val name = if (isCustom) "手绘字 · $fontName" else fontName
    var menuShown by remember { mutableStateOf(false) }
    val menuAnim = remember { Animatable(0f) }
    val menuScope = rememberCoroutineScope()
    fun openMenu() {
        menuShown = true
        menuScope.launch { menuAnim.animateTo(1f, tween(200)) }
    }
    fun closeMenu() {
        if (!menuShown) return
        menuScope.launch {
            menuAnim.animateTo(0f, tween(160))
            menuShown = false
        }
    }
    val density = LocalDensity.current
    val pos = remember(density) {
        RightPanelPositionProvider(
            marginPx = with(density) { 16.dp.roundToPx() },
            gapPx = with(density) { 8.dp.roundToPx() },
        )
    }
    Box {
        Row(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 44.dp)
                .combinedClickable(onClick = {}, onLongClick = { openMenu() })
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(36.dp).clip(RoundedCornerShape(10.dp)).background(c.surfaceContainerHigh),
                contentAlignment = Alignment.Center,
            ) {
                CharGlyphView(UnicodeInfo.textOf(cp), font, fontStore, Modifier.fillMaxSize(), Color.Black, 18f, autoSize = false)
            }
            Spacer(Modifier.width(10.dp))
            Text(
                UnicodeInfo.formatCp(cp),
                fontSize = 14.sp,
                fontFamily = FontFamily.Monospace,
                color = c.onSurface,
                modifier = Modifier.widthIn(min = 74.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                name,
                fontSize = 11.sp,
                color = c.onBackgroundVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
        }
        if (menuShown) {
            Popup(
                popupPositionProvider = pos,
                onDismissRequest = { closeMenu() },
                properties = PopupProperties(focusable = true),
            ) {
                Box(
                    Modifier.graphicsLayer {
                        val v = menuAnim.value
                        val s = 0.9f + 0.1f * v
                        scaleX = s
                        scaleY = s
                        alpha = v
                        transformOrigin = TransformOrigin(1f, 0f)
                    },
                ) {
                    MiuixDropdownPanel(
                        labels = listOf("复制字符", "复制 " + UnicodeInfo.formatCp(cp)),
                        selectedIndex = -1,
                        onSelect = { i ->
                            closeMenu()
                            if (i == 0) onCopyChar() else onCopyCode()
                        },
                    )
                }
            }
        }
    }
}

@Composable
private fun DrawCharDialog(
    onDismiss: () -> Unit,
    onSave: (Int, List<List<Pair<Float, Float>>>) -> Unit,
) {
    val c = MiuixTheme.colorScheme
    val ctx = LocalContext.current
    var cpText by remember { mutableStateOf("") }
    val strokes = remember { mutableStateListOf<List<Pair<Float, Float>>>() }
    var current by remember { mutableStateOf<List<Pair<Float, Float>>>(emptyList()) }
    var boxSize by remember { mutableStateOf(IntSize.Zero) }

    fun norm(p: Offset): Pair<Float, Float> {
        val w = boxSize.width.coerceAtLeast(1).toFloat()
        val h = boxSize.height.coerceAtLeast(1).toFloat()
        return (p.x / w).coerceIn(0f, 1f) to (p.y / h).coerceIn(0f, 1f)
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.4f))
            .clickable(enabled = true) { onDismiss() },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.clickable(enabled = true) { }) {
            Card(cornerRadius = 20.dp) {
                Column(
                    Modifier.widthIn(min = 260.dp, max = 300.dp).padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text("自己创字（手绘）", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = c.onSurface)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "输入码位，用黑笔在下面画字形；保存后写入当前字符表（按分区显示），不新建字体。",
                        fontSize = 11.sp,
                        color = c.onBackgroundVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    TextField(
                        value = cpText,
                        onValueChange = { cpText = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = "码位（如 U+1FAEA）",
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 17.sp),
                    )
                    Spacer(Modifier.height(8.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White)
                            .onSizeChanged { boxSize = it }
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragStart = { pos -> current = listOf(norm(pos)) },
                                    onDrag = { change, _ -> current = current + norm(change.position) },
                                    onDragEnd = {
                                        if (current.isNotEmpty()) strokes.add(current)
                                        current = emptyList()
                                    },
                                    onDragCancel = {
                                        if (current.isNotEmpty()) strokes.add(current)
                                        current = emptyList()
                                    },
                                )
                            }
                            .pointerInput(Unit) {
                                detectTapGestures { pos -> strokes.add(listOf(norm(pos))) }
                            },
                    ) {
                        Canvas(Modifier.fillMaxSize()) {
                            val baseY = size.height * 0.8f
                            drawLine(Color(0xFFD0D0D0), Offset(0f, baseY), Offset(size.width, baseY), strokeWidth = 1.5f)
                            val sw = size.width * 0.045f
                            fun drawOne(pts: List<Pair<Float, Float>>) {
                                if (pts.isEmpty()) return
                                val path = Path()
                                path.moveTo(pts[0].first * size.width, pts[0].second * size.height)
                                for (i in 1 until pts.size) {
                                    path.lineTo(pts[i].first * size.width, pts[i].second * size.height)
                                }
                                drawPath(path, Color.Black, style = Stroke(width = sw, cap = StrokeCap.Round, join = StrokeJoin.Round))
                            }
                            strokes.forEach { drawOne(it) }
                            drawOne(current)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End,
                    ) {
                        androidx.compose.material3.TextButton(onClick = { strokes.clear() }) { Text("清空") }
                        Spacer(Modifier.width(4.dp))
                        androidx.compose.material3.TextButton(onClick = onDismiss) { Text("取消") }
                        Spacer(Modifier.width(8.dp))
                        androidx.compose.material3.FilledTonalButton(onClick = {
                            val cp = UnicodeInfo.parseCodes(cpText)?.firstOrNull()
                            if (cp == null) {
                                Toast.makeText(ctx, "码位无效，填 U+E500 这样的形式", Toast.LENGTH_SHORT).show()
                            } else if (cp > 0xFFFFF || UnicodeInfo.isSurrogate(cp)) {
                                Toast.makeText(ctx, "只支持 U+0000–U+FFFFF 的码位", Toast.LENGTH_SHORT).show()
                            } else if (strokes.isEmpty()) {
                                Toast.makeText(ctx, "请先在画板上画字形", Toast.LENGTH_SHORT).show()
                            } else {
                                onSave(cp, strokes.map { it.toList() })
                            }
                        }) { Text("保存并写入字体") }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CombineCharDialog(
    tf: Typeface?,
    fontLabel: String,
    onDismiss: () -> Unit,
    onSave: (Int, List<List<GlyphPoint>>) -> Unit,
) {
    val c = MiuixTheme.colorScheme
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var cpText by remember { mutableStateOf("") }
    val structLabels = listOf("⿰ 左右", "⿱ 上下", "⿲ 左中右", "⿳ 上中下", "⿸ 左上包", "⿺ 左下包", "⿴ 全包", "⿵ 上三包", "⿶ 下三包", "⿷ 左三包")
    val structChars = listOf("⿰", "⿱", "⿲", "⿳", "⿸", "⿺", "⿴", "⿵", "⿶", "⿷")
    var structureIdx by remember { mutableStateOf(0) }
    var partsText by remember { mutableStateOf("") }
    var preview by remember { mutableStateOf<List<List<GlyphPoint>>>(emptyList()) }
    var fetching by remember { mutableStateOf(false) }
    var hint by remember { mutableStateOf("") }
    val parts = remember(partsText) { partsText.filter { !it.isWhitespace() }.map { it.toString() } }
    val ids = remember(structureIdx, parts) {
        if (parts.isEmpty()) "" else structChars[structureIdx] + parts.joinToString("")
    }
    val localPreview: List<List<GlyphPoint>> = remember(structureIdx, partsText, tf) {
        try {
            when {
                structureIdx == 0 && parts.size >= 2 -> GlyphFont.composeLeftRight(tf, parts[0], parts[1])
                structureIdx == 1 && parts.size >= 2 -> GlyphFont.composeUpDown(tf, parts[0], parts[1])
                else -> emptyList()
            }
        } catch (t: Throwable) {
            emptyList()
        }
    }
    LaunchedEffect(localPreview) {
        preview = localPreview
    }

    fun fetchOnline() {
        if (ids.isEmpty()) {
            Toast.makeText(ctx, "先选结构并填部件", Toast.LENGTH_SHORT).show()
            return
        }
        fetching = true
        hint = "正在请求 zi.tools…"
        scope.launch {
            val r = withContext(Dispatchers.IO) { ZiTools.compose(ids) }
            fetching = false
            if (r != null && r.first.isNotEmpty()) {
                preview = r.first
                hint = r.second
            } else {
                hint = "zi.tools 没取到字形（检查网络或 IDS）"
            }
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.4f))
            .clickable(enabled = true) { onDismiss() },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.clickable(enabled = true) { }) {
            Card(cornerRadius = 20.dp) {
                Column(
                    Modifier.widthIn(min = 270.dp, max = 330.dp).padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text("部件拼字 / zi.tools 组字", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = c.onSurface)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "选结构（左右、上下、包围等）再填部件。⿰/⿱ 可本地拼（当前字体「$fontLabel」），其它结构点「联网 zi.tools 拼」。",
                        fontSize = 11.sp,
                        color = c.onBackgroundVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    TextField(
                        value = cpText,
                        onValueChange = { cpText = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = "码位（如 U+1FAEA）",
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 17.sp),
                    )
                    Spacer(Modifier.height(6.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        structLabels.forEachIndexed { i, lb ->
                            val short = lb.substringAfter(' ')
                            Box(
                                Modifier
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (structureIdx == i) c.primaryContainer else c.surfaceContainerHigh)
                                    .clickable { structureIdx = i }
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    StructIcon(i, if (structureIdx == i) c.primary else c.onBackgroundVariant)
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        short,
                                        fontSize = 13.sp,
                                        fontWeight = if (structureIdx == i) FontWeight.Bold else FontWeight.Normal,
                                        color = if (structureIdx == i) c.primary else c.onSurface,
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    TextField(
                        value = partsText,
                        onValueChange = { partsText = it },
                        modifier = Modifier.fillMaxWidth(),
                        label = "部件（按顺序连写，如 女力）",
                        singleLine = true,
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "IDS：${if (ids.isEmpty()) "—" else ids}",
                        fontSize = 12.sp,
                        color = c.onBackgroundVariant,
                    )
                    Spacer(Modifier.height(6.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White),
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(Modifier.fillMaxSize()) {
                            if (preview.isEmpty()) return@Canvas
                            val s = minOf(size.width / 1000f, size.height / 800f)
                            val ox = (size.width - 1000f * s) / 2f
                            val oy = (size.height - 800f * s) / 2f
                            val path = Path()
                            preview.forEach { ct ->
                                if (ct.isNotEmpty()) {
                                    path.moveTo(ox + ct[0].x * s, oy + (800 - ct[0].y) * s)
                                    for (i in 1 until ct.size) {
                                        path.lineTo(ox + ct[i].x * s, oy + (800 - ct[i].y) * s)
                                    }
                                    path.close()
                                }
                            }
                            drawPath(path, Color.Black)
                        }
                        if (preview.isEmpty()) {
                            Text("（还没有预览）", fontSize = 12.sp, color = Color(0xFF888888))
                        }
                    }
                    if (hint.isNotEmpty()) {
                        Spacer(Modifier.height(4.dp))
                        Text(hint, fontSize = 11.sp, color = c.onBackgroundVariant)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End,
                    ) {
                        androidx.compose.material3.TextButton(onClick = onDismiss) { Text("取消") }
                        androidx.compose.material3.TextButton(onClick = { fetchOnline() }, enabled = !fetching) {
                            Text(if (fetching) "获取中…" else "联网 zi.tools 拼")
                        }
                        Spacer(Modifier.width(4.dp))
                        androidx.compose.material3.FilledTonalButton(onClick = {
                            val cp = UnicodeInfo.parseCodes(cpText)?.firstOrNull()
                            if (cp == null) {
                                Toast.makeText(ctx, "码位无效，填 U+E501 这样的形式", Toast.LENGTH_SHORT).show()
                            } else if (cp > 0xFFFFF || UnicodeInfo.isSurrogate(cp)) {
                                Toast.makeText(ctx, "只支持 U+0000–U+FFFFF 的码位", Toast.LENGTH_SHORT).show()
                            } else if (preview.isEmpty()) {
                                Toast.makeText(ctx, "还没有字形预览，先填部件或联网拼字", Toast.LENGTH_SHORT).show()
                            } else {
                                onSave(cp, preview)
                            }
                        }) { Text("拼好并写入") }
                    }
                }
            }
        }
    }
}

@Composable
private fun DisclaimerPage(onBack: () -> Unit) {
    val c = MiuixTheme.colorScheme
    val paragraphs = listOf(
        "本软件仅供学习交流使用。",
        "本软件按「现状」提供，不保证准确性、完整性和可用性，也不保证适用于任何特定用途。",
        "使用本软件所产生的任何风险与后果由用户自行承担。",
        "软件中涉及的第三方链接、字体、服务或数据归原方所有，本软件不对第三方内容负责。",
        "不得将本软件用于任何违法违规用途，用户应自行遵守所在地区的法律法规。",
        "如发现内容侵权，请联系作者删除。",
    )
    Column(Modifier.fillMaxSize().background(c.background).verticalScroll(rememberScrollState())
        .statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.padding(horizontal = 16.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            androidx.compose.material3.TextButton(onClick = onBack) { Text("← 返回") }
            Text("免责声明", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = c.onSurface)
        }
        Card(Modifier.padding(horizontal = 16.dp).fillMaxWidth(), cornerRadius = 16.dp) {
            Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                paragraphs.forEach {
                    Text(it, fontSize = 14.sp, color = c.onSurface, lineHeight = 22.sp)
                    Spacer(Modifier.height(10.dp))
                }
            }
        }
        Spacer(Modifier.height(110.dp))
    }
}

@Composable
private fun WelcomePage(
    versionName: String,
    fromSettings: Boolean,
    storageGranted: Boolean,
    onRequestStorage: () -> Unit,
    onFinish: (Boolean) -> Unit,
    onOpenDisclaimer: () -> Unit,
) {
    val c = MiuixTheme.colorScheme
    var step by remember { mutableStateOf(0) }
    var agreed by remember { mutableStateOf(false) }
    var localDisclaimer by remember { mutableStateOf(false) }

    Box(
        Modifier
            .fillMaxSize()
            .background(c.background)
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // 主要内容居中（参考图：内容块在上中部，底部固定按钮）
        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            when (step) {
                0 -> {
                    Card(
                        Modifier.fillMaxWidth(),
                        cornerRadius = 24.dp,
                    ) {
                        Column(
                            Modifier.padding(horizontal = 20.dp, vertical = 24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Image(
                                painter = painterResource(com.charshine.app.R.drawable.unicodepadx_icon),
                                contentDescription = "UnicodePadX 图标",
                                modifier = Modifier.size(112.dp).clip(RoundedCornerShape(24.dp)),
                                contentScale = ContentScale.Fit,
                            )
                            Spacer(Modifier.height(16.dp))
                            Text("UnicodePadX", fontSize = 26.sp, fontWeight = FontWeight.Bold, color = c.onSurface)
                            Text("版本 $versionName", fontSize = 12.sp, color = c.onBackgroundVariant)
                            Spacer(Modifier.height(10.dp))
                            Text(
                                "码位 ⇄ 字符 · 导入字体 · 分区浏览 · 自己造字",
                                fontSize = 13.sp,
                                color = c.onBackgroundVariant,
                                lineHeight = 20.sp,
                            )
                        }
                    }
                }
                1 -> {
                    Column(Modifier.fillMaxWidth()) {
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(c.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                androidx.compose.material3.Icon(
                                    imageVector = MiuixIcons.Info,
                                    contentDescription = "权限",
                                    tint = c.primary,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("配置必要权限", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = c.onSurface)
                                Text("开始体验前，请点按下方卡片申请基本访问权限。", fontSize = 12.sp, color = c.onBackgroundVariant)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        // 第二页卡片加宽（页面左右 16dp，卡片满宽）
                        Card(
                            Modifier
                                .fillMaxWidth()
                                .clickable { onRequestStorage() },
                            cornerRadius = 18.dp,
                        ) {
                            Row(
                                Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                androidx.compose.material3.Icon(
                                    imageVector = MiuixIcons.File,
                                    contentDescription = "文件读取",
                                    tint = c.primary,
                                    modifier = Modifier.size(24.dp),
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("文件读取", fontSize = 15.sp, color = c.onSurface)
                                    Text("点此申请权限，用于导入字体与图片", fontSize = 11.sp, color = c.onBackgroundVariant)
                                }
                                Text(
                                    if (storageGranted) "✓ 已授权" else "申请",
                                    fontSize = 12.sp,
                                    color = if (storageGranted) c.primary else c.onBackgroundVariant,
                                )
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Card(Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                            Row(
                                Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(horizontal = 16.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                androidx.compose.material3.Icon(
                                    imageVector = MiuixIcons.Link,
                                    contentDescription = "网络访问",
                                    tint = c.primary,
                                    modifier = Modifier.size(24.dp),
                                )
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("网络访问", fontSize = 15.sp, color = c.onSurface)
                                    Text("用于检查 GitHub 更新与 zi.tools 组字（安装时已声明）", fontSize = 11.sp, color = c.onBackgroundVariant)
                                }
                                Text("✓", fontSize = 14.sp, color = c.primary)
                            }
                        }
                    }
                }
                else -> {
                    Column(Modifier.fillMaxWidth()) {
                        Row(
                            Modifier.fillMaxWidth().padding(vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(c.primaryContainer),
                                contentAlignment = Alignment.Center,
                            ) {
                                androidx.compose.material3.Icon(
                                    imageVector = MiuixIcons.Info,
                                    contentDescription = "免责声明",
                                    tint = c.primary,
                                    modifier = Modifier.size(24.dp),
                                )
                            }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("使用须知与免责声明", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = c.onSurface)
                                Text("开始使用前，请务必了解以下内容。", fontSize = 12.sp, color = c.onBackgroundVariant)
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Card(
                            Modifier
                                .fillMaxWidth()
                                .clickable { localDisclaimer = true },
                            cornerRadius = 18.dp,
                        ) {
                            Column(Modifier.padding(horizontal = 16.dp, vertical = 14.dp)) {
                                Text(
                                    "本软件仅供学习交流使用；按「现状」提供，不保证准确性、完整性和可用性；使用风险由用户自行承担；第三方链接、字体与服务归原方所有；不得用于违法用途；如有侵权请联系删除。",
                                    fontSize = 13.sp,
                                    color = c.onBackgroundVariant,
                                    lineHeight = 21.sp,
                                )
                                Spacer(Modifier.height(8.dp))
                                androidx.compose.material3.TextButton(onClick = { localDisclaimer = true }) { Text("查看完整免责声明") }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        Card(Modifier.fillMaxWidth(), cornerRadius = 18.dp) {
                            Row(
                                Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 16.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Column(Modifier.weight(1f)) {
                                    Text("我已阅读并同意", fontSize = 15.sp, color = c.onSurface)
                                    Text("仅供学习交流，使用风险自负", fontSize = 11.sp, color = c.onBackgroundVariant)
                                }
                                ExpressSwitch(checked = agreed, onCheckedChange = { agreed = it })
                            }
                        }
                    }
                }
            }
        }
        // 底部按钮：第一页如果是从设置进入则显示「返回」可退回设置；首次进入第一页「返回」跳过导览
        Row(
            Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            androidx.compose.material3.FilledTonalButton(
                onClick = {
                    if (step == 0) {
                        onFinish(false)
                        if (fromSettings) {
                            // 从设置进导览时，返回不会丢弃 welcomeShown
                        }
                    } else step--
                },
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                shape = RoundedCornerShape(24.dp),
            ) { Text(if (step == 0 && fromSettings) "返回设置" else if (step == 0) "跳过" else "返回") }
            androidx.compose.material3.FilledTonalButton(
                onClick = {
                    if (step < 2) step++
                    else if (agreed) onFinish(true)
                },
                enabled = step < 2 || agreed,
                modifier = Modifier.weight(1f).heightIn(min = 48.dp),
                shape = RoundedCornerShape(24.dp),
            ) { Text(if (step < 2) "下一步" else "开始体验") }
        }
        if (localDisclaimer) {
            DisclaimerPage(onBack = { localDisclaimer = false })
        }
    }
}

@Composable
private fun UpdateDialog(
    info: UpdateChecker.Info,
    currentVersion: String,
    seedArgb: Int,
    dark: Boolean,
    onDismiss: () -> Unit,
    onDownload: () -> Unit,
) {
    val scheme = remember(seedArgb, dark) { TonalTheme.material(seedArgb, dark) }
    androidx.compose.material3.MaterialTheme(colorScheme = scheme) {
        val cs = androidx.compose.material3.MaterialTheme.colorScheme
        val typo = androidx.compose.material3.MaterialTheme.typography
        androidx.compose.material3.AlertDialog(
            onDismissRequest = onDismiss,
            shape = RoundedCornerShape(28.dp),
            containerColor = cs.surfaceContainerHigh,
            tonalElevation = 6.dp,
            title = {
                androidx.compose.material3.Text(
                    "发现新版本 v${info.version}",
                    style = typo.headlineSmall,
                    color = cs.onSurface,
                )
            },
            text = {
                Column {
                    androidx.compose.material3.Text(
                        "当前版本 $currentVersion → 最新 v${info.version}",
                        style = typo.bodyMedium,
                        color = cs.onSurface,
                    )
                    Spacer(Modifier.height(8.dp))
                    androidx.compose.material3.Text(
                        "更新理由：",
                        style = typo.titleSmall,
                        color = cs.primary,
                    )
                    Spacer(Modifier.height(4.dp))
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .heightIn(max = 220.dp)
                            .verticalScroll(rememberScrollState()),
                    ) {
                        androidx.compose.material3.Text(
                            info.body.ifBlank { "（本次发布未填写更新说明）" },
                            style = typo.bodySmall,
                            color = cs.onSurfaceVariant,
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                    androidx.compose.material3.Text(
                        "点「去下载」用浏览器打开 GitHub Releases 下载安装。",
                        style = typo.bodySmall,
                        color = cs.onSurfaceVariant,
                    )
                }
            },
            confirmButton = {
                androidx.compose.material3.FilledTonalButton(
                    onClick = onDownload,
                    shape = RoundedCornerShape(14.dp),
                ) { androidx.compose.material3.Text("去下载") }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(onClick = onDismiss) {
                    androidx.compose.material3.Text("稍后")
                }
            },
        )
    }
}

@Composable
private fun ImageCharDialog(
    onDismiss: () -> Unit,
    onSave: (Int, List<List<GlyphPoint>>) -> Unit,
) {
    val c = MiuixTheme.colorScheme
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var cpText by remember { mutableStateOf("") }
    var img by remember { mutableStateOf<ImageGlyph.Img?>(null) }
    var preview by remember { mutableStateOf<Bitmap?>(null) }
    var contours by remember { mutableStateOf<List<List<GlyphPoint>>>(emptyList()) }
    var srcBmp by remember { mutableStateOf<Bitmap?>(null) }
    var inverted by remember { mutableStateOf(false) }
    var processing by remember { mutableStateOf(false) }

    fun applyBinarize(bmp: Bitmap, inv: Boolean, done: (() -> Unit)? = null) {
        processing = true
        scope.launch {
            val r = withContext(Dispatchers.IO) {
                try {
                    val im = ImageGlyph.binarize(bmp, 1024, inv)
                    val c = ImageGlyph.toContours(im)
                    Triple(im, ImageGlyph.previewBitmap(im), c)
                } catch (t: Throwable) {
                    null
                }
            }
            processing = false
            if (r != null) {
                img = r.first
                preview = r.second
                contours = r.third
            } else {
                Toast.makeText(ctx, "图片处理失败，换一张试试", Toast.LENGTH_SHORT).show()
            }
            done?.invoke()
        }
    }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            processing = true
            scope.launch {
                val bmp = withContext(Dispatchers.IO) {
                    try {
                        ctx.contentResolver.openInputStream(uri)?.use { raw ->
                            val opt = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                            BitmapFactory.decodeStream(raw, null, opt)
                            val m = maxOf(opt.outWidth, opt.outHeight)
                            val sample = maxOf(1, m / 1024)
                            val opt2 = BitmapFactory.Options().apply { inSampleSize = sample }
                            ctx.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opt2) }
                        }
                    } catch (t: Throwable) {
                        null
                    }
                }
                if (bmp != null) {
                    srcBmp = bmp
                    inverted = false
                    processing = false
                    applyBinarize(bmp, false)
                } else {
                    processing = false
                    Toast.makeText(ctx, "读不出这张图片", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.4f))
            .clickable(enabled = true) { onDismiss() },
        contentAlignment = Alignment.Center,
    ) {
        Box(Modifier.clickable(enabled = true) { }) {
            Card(cornerRadius = 20.dp) {
                Column(
                    Modifier.widthIn(min = 260.dp, max = 320.dp).padding(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Text("图片导入（转黑白字）", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = c.onSurface)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "选一张图片，自动转成黑白两色并提取轮廓，写入当前字符表。",
                        fontSize = 11.sp,
                        color = c.onBackgroundVariant,
                    )
                    Spacer(Modifier.height(8.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White),
                        contentAlignment = Alignment.Center,
                    ) {
                        val p = preview
                        if (p != null) {
                            Image(
                                bitmap = p.asImageBitmap(),
                                contentDescription = "预览",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Fit,
                            )
                        } else {
                            Text("（还没选图片）", fontSize = 12.sp, color = Color(0xFF888888))
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                    Text(
                        if (img == null) "二值化后会变黑白两色" else "黑白两色 ${img!!.w}×${img!!.h}，轮廓 ${contours.size} 条",
                        fontSize = 11.sp,
                        color = c.onBackgroundVariant,
                    )
                    Spacer(Modifier.height(6.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        androidx.compose.material3.FilledTonalButton(onClick = { picker.launch(arrayOf("image/*")) }, shape = RoundedCornerShape(22.dp), contentPadding = PaddingValues(horizontal = 20.dp, vertical = 8.dp)) { Text("选择图片") }
                        androidx.compose.material3.TextButton(onClick = {
                                val b = srcBmp
                                if (b != null) {
                                    inverted = !inverted
                                    applyBinarize(b, inverted)
                                }
                            }) { Text(if (inverted) "反色：开" else "反色：关") }
                    }
                    Spacer(Modifier.height(6.dp))
                    TextField(
                        value = cpText,
                        onValueChange = { cpText = it },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 62.dp),
                        label = "码位（如 U+1FAEA，支持 U+0000–U+FFFFF）",
                        singleLine = true,
                        textStyle = androidx.compose.ui.text.TextStyle(fontSize = 17.sp),
                    )
                    Spacer(Modifier.height(8.dp))
                    Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.End,
                    ) {
                        androidx.compose.material3.TextButton(onClick = onDismiss) { Text("取消") }
                        Spacer(Modifier.width(8.dp))
                        androidx.compose.material3.FilledTonalButton(
                            onClick = {
                                val cp = UnicodeInfo.parseCodes(cpText)?.firstOrNull()
                                if (cp == null) {
                                    Toast.makeText(ctx, "码位无效，填 U+E502 这样的形式", Toast.LENGTH_SHORT).show()
                                } else if (cp > 0xFFFFF || UnicodeInfo.isSurrogate(cp)) {
                                    Toast.makeText(ctx, "只支持 U+0000–U+FFFFF 的码位", Toast.LENGTH_SHORT).show()
                                } else if (processing) {
                                    Toast.makeText(ctx, "图片还在处理，请稍等一下", Toast.LENGTH_SHORT).show()
                                } else if (srcBmp == null) {
                                    Toast.makeText(ctx, "请先选择一张图片", Toast.LENGTH_SHORT).show()
                                } else if (contours.isEmpty()) {
                                    Toast.makeText(ctx, "图片里没提取到轮廓，试试点「反色」或换一张图", Toast.LENGTH_SHORT).show()
                                } else {
                                    onSave(cp, contours)
                                }
                            },
                            enabled = !processing,
                        ) { Text(if (processing) "处理中…" else "保存并写入") }
                    }
                }
            }
        }
    }
}

@Composable
private fun ExpressSwitch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val cs = androidx.compose.material3.MaterialTheme.colorScheme
    val track by animateColorAsState(
        if (checked) cs.primary else Color(0xFFBFC3CC),
        animationSpec = tween(180),
        label = "track",
    )
    val thumbSize by animateDpAsState(
        if (checked) 24.dp else 16.dp,
        animationSpec = spring(dampingRatio = 0.55f, stiffness = 520f),
        label = "thumb",
    )
    val offsetX by animateDpAsState(
        if (checked) 24.dp else 8.dp,
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 480f),
        label = "offset",
    )
    Box(
        modifier
            .size(52.dp, 32.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(track)
            .clickable { onCheckedChange(!checked) },
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(Modifier.offset(x = offsetX).size(thumbSize).clip(CircleShape).background(Color.White))
    }
}

private val GlassTabLabels = listOf("主页", "历史", "字体", "设置")

/** 悬浮液态玻璃胶囊底栏 + 玻璃滑块（Glass Pill Indicator） */
@Composable
private fun MiuixGlassBottomBar(
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val c = MiuixTheme.colorScheme
    val shape = RoundedCornerShape(34.dp)
    Box(
        modifier
            .fillMaxWidth()
            .height(68.dp)
            .shadow(
                16.dp, shape,
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.25f),
                spotColor = Color.Black.copy(alpha = 0.25f),
            )
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    listOf(
                        c.surface.copy(alpha = 0.68f),
                        c.surface.copy(alpha = 0.50f),
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    listOf(Color.White.copy(alpha = 0.85f), Color.White.copy(alpha = 0.15f))
                ),
                shape = shape,
            ),
    ) {
        // 顶部高光层：Android 12+ 由 RenderEffect 做轻微模糊，低版本自动退化为不模糊
        Box(
            Modifier
                .matchParentSize()
                .clip(shape)
                .background(
                    Brush.verticalGradient(
                        0f to Color.White.copy(alpha = 0.32f),
                        0.5f to Color.White.copy(alpha = 0.04f),
                        1f to Color.White.copy(alpha = 0.10f),
                    )
                )
                .blur(10.dp),
        )
        BoxWithConstraints(Modifier.fillMaxSize()) {
            val count = GlassTabLabels.size
            val itemW = maxWidth / count
            val targetX = itemW * selected
            val pillX by animateDpAsState(
                targetValue = targetX,
                animationSpec = spring(dampingRatio = 0.75f, stiffness = 450f),
                label = "pillX",
            )
            val moving = abs((pillX - targetX).value) > 1f
            val pillW by animateDpAsState(
                targetValue = if (moving) itemW - 10.dp else itemW - 16.dp,
                animationSpec = spring(dampingRatio = 0.75f, stiffness = 450f),
                label = "pillW",
            )
            // 玻璃滑块
            Box(
                Modifier
                    .offset(x = pillX + (itemW - pillW) / 2)
                    .width(pillW)
                    .fillMaxHeight()
                    .padding(vertical = 6.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                c.primary.copy(alpha = 0.26f),
                                Color.White.copy(alpha = 0.36f),
                            )
                        )
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.55f), RoundedCornerShape(28.dp)),
            )
            Row(Modifier.fillMaxSize()) {
                GlassTabLabels.forEachIndexed { i, label ->
                    val sel = i == selected
                    Column(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable { onSelect(i) },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                    ) {
                        NavTabIcon(i, if (sel) c.primary else c.onSurfaceVariantSummary)
                        Spacer(Modifier.height(2.dp))
                        Text(
                            label,
                            fontSize = 11.sp,
                            fontWeight = if (sel) FontWeight.Bold else FontWeight.Normal,
                            color = if (sel) c.primary else c.onSurfaceVariantSummary,
                            lineHeight = 14.sp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun NavTabIcon(index: Int, tint: Color) {
    Canvas(Modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        val st = w * 0.075f
        when (index) {
            0 -> {
                // 主页：房子（屋顶 + 墙体 + 门）
                val roof = androidx.compose.ui.graphics.Path().apply {
                    moveTo(w * 0.12f, h * 0.48f)
                    lineTo(w * 0.5f, h * 0.16f)
                    lineTo(w * 0.88f, h * 0.48f)
                }
                drawPath(roof, tint, style = Stroke(width = st, cap = StrokeCap.Round, join = StrokeJoin.Round))
                drawLine(tint, Offset(w * 0.22f, h * 0.44f), Offset(w * 0.22f, h * 0.86f), st, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.78f, h * 0.44f), Offset(w * 0.78f, h * 0.86f), st, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.22f, h * 0.86f), Offset(w * 0.78f, h * 0.86f), st, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.44f, h * 0.86f), Offset(w * 0.44f, h * 0.62f), st, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.56f, h * 0.86f), Offset(w * 0.56f, h * 0.62f), st, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.44f, h * 0.62f), Offset(w * 0.56f, h * 0.62f), st, StrokeCap.Round)
            }
            1 -> {
                // 历史：时钟
                drawCircle(tint, radius = w * 0.36f, center = Offset(w * 0.5f, h * 0.5f), style = Stroke(width = st))
                drawLine(tint, Offset(w * 0.5f, h * 0.28f), Offset(w * 0.5f, h * 0.5f), st, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.5f, h * 0.5f), Offset(w * 0.67f, h * 0.6f), st, StrokeCap.Round)
            }
            2 -> {
                // 字体：A
                drawLine(tint, Offset(w * 0.18f, h * 0.84f), Offset(w * 0.5f, h * 0.16f), st, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.5f, h * 0.16f), Offset(w * 0.82f, h * 0.84f), st, StrokeCap.Round)
                drawLine(tint, Offset(w * 0.3f, h * 0.62f), Offset(w * 0.7f, h * 0.62f), st, StrokeCap.Round)
            }
            else -> {
                // 设置：真正的齿轮（带 8 个齿的封闭外廓 + 中心孔），不是太阳
                val teeth = 8
                val outer = w * 0.43f
                val inner = w * 0.31f
                val cx = w * 0.5f
                val cy = h * 0.5f
                val gp = androidx.compose.ui.graphics.Path()
                val total = teeth * 4
                for (i in 0 until total) {
                    val a = (i * 2.0 * Math.PI / total - Math.PI / 2).toFloat()
                    val r = when (i % 4) {
                        0, 1 -> outer
                        else -> inner
                    }
                    val x = cx + r * kotlin.math.cos(a)
                    val y = cy + r * kotlin.math.sin(a)
                    if (i == 0) gp.moveTo(x, y) else gp.lineTo(x, y)
                }
                gp.close()
                drawPath(gp, tint, style = Stroke(width = st * 0.85f, join = StrokeJoin.Round))
                drawCircle(tint, radius = w * 0.15f, center = Offset(cx, cy), style = Stroke(width = st * 0.9f))
            }
        }
    }
}

@Composable
private fun DouyinIcon(tint: Color) {
    Canvas(Modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        val st = w * 0.085f
        // 音符「♪」造型：竖杆 + 顶部横折 + 下方圆点
        drawLine(tint, Offset(w * 0.62f, h * 0.16f), Offset(w * 0.62f, h * 0.66f), st, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.62f, h * 0.16f), Offset(w * 0.8f, h * 0.16f), st, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.8f, h * 0.16f), Offset(w * 0.8f, h * 0.3f), st, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.62f, h * 0.3f), Offset(w * 0.34f, h * 0.3f), st, StrokeCap.Round)
        drawCircle(tint, radius = w * 0.14f, center = Offset(w * 0.42f, h * 0.72f), style = Stroke(width = st))
    }
}

@Composable
private fun BiliIcon(tint: Color) {
    Canvas(Modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        val st = w * 0.075f
        // 两根天线
        drawLine(tint, Offset(w * 0.3f, h * 0.26f), Offset(w * 0.2f, h * 0.12f), st, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.7f, h * 0.26f), Offset(w * 0.8f, h * 0.12f), st, StrokeCap.Round)
        // 小电视圆角框
        drawRoundRect(
            tint,
            topLeft = Offset(w * 0.12f, h * 0.26f),
            size = androidx.compose.ui.geometry.Size(w * 0.76f, h * 0.56f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.14f),
            style = Stroke(width = st),
        )
        // 两个眼睛
        drawLine(tint, Offset(w * 0.36f, h * 0.52f), Offset(w * 0.36f, h * 0.62f), st * 1.4f, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.64f, h * 0.52f), Offset(w * 0.64f, h * 0.62f), st * 1.4f, StrokeCap.Round)
    }
}

@Composable
private fun StructIcon(index: Int, tint: Color) {
    Canvas(Modifier.size(20.dp)) {
        val w = size.width
        val h = size.height
        val st = w * 0.07f
        // 外框（虚线感：用四段短线模拟）
        fun dashedRect(x0: Float, y0: Float, x1: Float, y1: Float) {
            val dash = (x1 - x0) / 4f
            for (k in 0 until 4) {
                drawLine(tint, Offset(x0 + k * dash, y0), Offset(x0 + k * dash + dash * 0.65f, y0), st, StrokeCap.Round)
                drawLine(tint, Offset(x0 + k * dash, y1), Offset(x0 + k * dash + dash * 0.65f, y1), st, StrokeCap.Round)
            }
            val vdash = (y1 - y0) / 4f
            for (k in 0 until 4) {
                drawLine(tint, Offset(x0, y0 + k * vdash), Offset(x0, y0 + k * vdash + vdash * 0.65f), st, StrokeCap.Round)
                drawLine(tint, Offset(x1, y0 + k * vdash), Offset(x1, y0 + k * vdash + vdash * 0.65f), st, StrokeCap.Round)
            }
        }
        dashedRect(1f, 1f, w - 1f, h - 1f)
        when (index) {
            0 -> drawLine(tint, Offset(w / 2, 1f), Offset(w / 2, h - 1f), st)
            1 -> drawLine(tint, Offset(1f, h / 2), Offset(w - 1f, h / 2), st)
            2 -> {
                drawLine(tint, Offset(w * 0.34f, 1f), Offset(w * 0.34f, h - 1f), st)
                drawLine(tint, Offset(w * 0.67f, 1f), Offset(w * 0.67f, h - 1f), st)
            }
            3 -> {
                drawLine(tint, Offset(1f, h * 0.34f), Offset(w - 1f, h * 0.34f), st)
                drawLine(tint, Offset(1f, h * 0.67f), Offset(w - 1f, h * 0.67f), st)
            }
            4 -> dashedRect(w * 0.35f, 1f, w - 1f, h * 0.65f)      // 左上包
            5 -> dashedRect(w * 0.35f, h * 0.35f, w - 1f, h - 1f)  // 左下包
            6 -> dashedRect(w * 0.22f, h * 0.22f, w * 0.78f, h * 0.78f) // 全包
            7 -> dashedRect(1f, 1f, w - 1f, h * 0.65f)             // 上三包
            8 -> dashedRect(1f, h * 0.35f, w - 1f, h - 1f)         // 下三包
            9 -> dashedRect(1f, 1f, w * 0.65f, h - 1f)             // 左三包
        }
    }
}

@Composable
private fun CodeIcon(tint: Color) {
    Canvas(Modifier.size(24.dp)) {
        val w = size.width
        val h = size.height
        val st = w * 0.09f
        drawLine(tint, Offset(w * 0.36f, h * 0.24f), Offset(w * 0.14f, h * 0.5f), st, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.14f, h * 0.5f), Offset(w * 0.36f, h * 0.76f), st, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.64f, h * 0.24f), Offset(w * 0.86f, h * 0.5f), st, StrokeCap.Round)
        drawLine(tint, Offset(w * 0.86f, h * 0.5f), Offset(w * 0.64f, h * 0.76f), st, StrokeCap.Round)
    }
}

@Composable
private fun MiuixLoadingOverlay(text: String) {
    val c = MiuixTheme.colorScheme
    Box(
        Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.35f))
            .clickable(enabled = true) { },
        contentAlignment = Alignment.Center,
    ) {
        Card(cornerRadius = 24.dp) {
            Column(
                Modifier.widthIn(min = 220.dp, max = 260.dp).padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                M3eLoader(Modifier.size(200.dp, 250.dp), c.primary, c.primaryContainer)
                Spacer(Modifier.height(6.dp))
                Text(text, fontSize = 14.sp, color = c.onSurface)
            }
        }
    }
}
