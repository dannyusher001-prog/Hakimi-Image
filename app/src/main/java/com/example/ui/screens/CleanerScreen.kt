package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.PhotoEntity
import com.example.ui.GalleryViewModel
import com.example.ui.ScanState
import com.example.ui.theme.*
import kotlin.math.roundToInt

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun CleanerScreen(
    viewModel: GalleryViewModel,
    modifier: Modifier = Modifier
) {
    val scanState by viewModel.scanState.collectAsState()
    val scanProgress by viewModel.scanProgress.collectAsState()
    val scannedFilesCount by viewModel.scannedFilesCount.collectAsState()
    val similarFoundCount by viewModel.similarFoundCount.collectAsState()
    val currentScanningPath by viewModel.currentScanningPath.collectAsState()
    val photos by viewModel.photos.collectAsState()
    val language by viewModel.language.collectAsState()

    val isZh = language == "zh"

    // Local state for interactive side-by-side split slider comparison
    var activeComparePhotos by remember { mutableStateOf<Pair<PhotoEntity, PhotoEntity>?>(null) }

    // Extract similar image groups (isSimilar == true, grouped by similarityGroupId)
    // We only display groups that have 2 or more photos left in them
    val similarGroups = remember(photos) {
        photos.filter { it.isSimilar && it.similarityGroupId != null }
            .groupBy { it.similarityGroupId!! }
            .filter { it.value.size >= 2 }
    }

    // Calculate total deletable files and space reclaimable
    val reclaimableDetails = remember(similarGroups) {
        var count = 0
        var bytes = 0L
        for (group in similarGroups.values) {
            if (group.size > 1) {
                count += (group.size - 1)
                bytes += group.drop(1).sumOf { it.fileSize }
            }
        }
        val mb = bytes.toDouble() / (1024 * 1024)
        Pair(count, String.format("%.1f MB", mb))
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LightBg)
    ) {
        AnimatedContent(
            targetState = scanState,
            transitionSpec = {
                fadeIn(animationSpec = tween(300)) togetherWith fadeOut(animationSpec = tween(300))
            }
        ) { state ->
            when (state) {
                ScanState.IDLE -> {
                    IdleView(
                        isZh = isZh,
                        totalPhotos = photos.size,
                        onStartScan = { viewModel.startScan() }
                    )
                }
                ScanState.SCANNING -> {
                    ScanningView(
                        isZh = isZh,
                        progress = scanProgress,
                        scannedCount = scannedFilesCount,
                        similarCount = similarFoundCount,
                        currentPath = currentScanningPath,
                        onCancel = { viewModel.cancelScan() }
                    )
                }
                ScanState.RESULT -> {
                    ResultView(
                        isZh = isZh,
                        similarGroups = similarGroups,
                        reclaimableCount = reclaimableDetails.first,
                        reclaimableSpace = reclaimableDetails.second,
                        onDeletePhoto = { viewModel.deletePhoto(it) },
                        onBatchDelete = { viewModel.batchDeleteSimilar(similarGroups) },
                        onReset = { viewModel.resetDatabase() },
                        onPreview = { viewModel.showPreview(it) },
                        onCompare = { original, duplicate ->
                            activeComparePhotos = Pair(original, duplicate)
                        }
                    )
                }
            }
        }
    }

    // Interactive Pixel Compare Dialog Overlay
    activeComparePhotos?.let { pair ->
        InteractiveCompareDialog(
            originalPhoto = pair.first,
            duplicatePhoto = pair.second,
            isZh = isZh,
            onDismiss = { activeComparePhotos = null },
            onDeleteDuplicate = {
                viewModel.deletePhoto(pair.second)
            }
        )
    }
}

@Composable
fun IdleView(
    isZh: Boolean,
    totalPhotos: Int,
    onStartScan: () -> Unit
) {
    val title = if (isZh) "喵喵相似照片清理 🐾" else "Meow Similar Finder 🐾"
    val subtitle = if (isZh) "快速扫描相册中的连拍、相似、及重复照片，智能推荐保留最佳画面，一键清理释放大量空间。" else "Scan burst shots, visual duplicates, and similar photos instantly. Retain the best shot and batch-delete redundancies in one tap."
    val btnText = if (isZh) "开始喵喵智能扫描 🐾" else "Start Meow Smart Scan 🐾"
    val txtAdvTitle = if (isZh) "为什么选择 喵净 智能清理？" else "Why Choose MeowClean?"
    val adv1 = if (isZh) "🐱 像素级特征识别" else "Pixel-Level Vision Matching"
    val adv1Desc = if (isZh) "采用轻量级神经网络，像猫咪抓老鼠一样敏锐检测相似度" else "Detects matches with an intelligent, cat-like local vision model"
    val adv2 = if (isZh) "🐾 智能推荐最佳" else "Smart Frame Recommendation"
    val adv2Desc = if (isZh) "自动推荐对焦最清晰、表情最萌、构图最佳的一张照片" else "Recommends keeping the sharpest, most adorable and clear shot"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            // Icon Banner
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(120.dp)
                    .clip(RoundedCornerShape(32.dp))
                    .background(MeowOrangeLight)
                    .border(BorderStroke(1.5.dp, VibrantBlue), RoundedCornerShape(32.dp))
            ) {
                Icon(
                    imageVector = Icons.Default.Pets,
                    contentDescription = null,
                    tint = VibrantBlue,
                    modifier = Modifier.size(56.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.ExtraBold,
                color = Slate900,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = Slate600,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            // AI Advantages list
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                border = BorderStroke(1.dp, MeowChocoLight.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = txtAdvTitle,
                        fontWeight = FontWeight.Bold,
                        color = Slate900,
                        fontSize = 14.sp
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Default.Pets,
                            contentDescription = null,
                            tint = VibrantBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = adv1, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Slate900)
                            Text(text = adv1Desc, fontSize = 11.sp, color = Slate600)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(verticalAlignment = Alignment.Top) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = PurpleAccent,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(text = adv2, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = Slate900)
                            Text(text = adv2Desc, fontSize = 11.sp, color = Slate600)
                        }
                    }
                }
            }
        }

        // Action Button
        Button(
            onClick = onStartScan,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .testTag("start_scan_button"),
            colors = ButtonDefaults.buttonColors(containerColor = VibrantBlue, contentColor = Color.White),
            shape = RoundedCornerShape(20.dp)
        ) {
            Icon(imageVector = Icons.Default.Search, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = btnText,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun ScanningView(
    isZh: Boolean,
    progress: Float,
    scannedCount: Int,
    similarCount: Int,
    currentPath: String,
    onCancel: () -> Unit
) {
    // Rotation animation for radar
    val infiniteTransition = rememberInfiniteTransition(label = "radar")
    val angle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "radarRotation"
    )

    // Upgraded concentric expanding pulse wave rings
    val waveScale1 by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveScale1"
    )
    val waveAlpha1 by infiniteTransition.animateFloat(
        initialValue = 0.5f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveAlpha1"
    )

    val waveScale2 by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveScale2"
    )
    val waveAlpha2 by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveAlpha2"
    )

    // Dynamically scroll / display console terminal stream matching progress
    val consoleLogs = remember(progress) {
        val list = mutableListOf<String>()
        list.add("[SYS] Booting duplicant discovery core v3.1...")
        list.add("[SYS] Accessing partition /sdcard/DCIM...")
        
        if (progress > 0.15f) {
            list.add("[HASH] Computing SHA-256 signatures...")
            list.add("[COMPARE] Image similarity indexing: ACTIVE")
        }
        if (progress > 0.35f) {
            list.add("[MATCH] IMG_Sunset_Coast_A.jpg <=> IMG_Sunset_Coast_B.jpg")
            list.add("[MATCH] SSIM: 0.982 [SIMILARITY_MATCH]")
        }
        if (progress > 0.55f) {
            list.add("[HASH] Parsing face vector orientations...")
            list.add("[MATCH] IMG_Sleeping_Cat_A.jpg <=> IMG_Sleeping_Cat_B.jpg")
            list.add("[MATCH] Match confidence: 99.1% [EXACT_MATCH]")
        }
        if (progress > 0.75f) {
            list.add("[HASH] Aligning cluster coordinates...")
            list.add("[MATCH] IMG_Alice_Profile_A.jpg <=> IMG_Alice_Profile_B.jpg")
            list.add("[MATCH] Match confidence: 96.5% [SIMILARITY_MATCH]")
        }
        if (progress > 0.92f) {
            list.add("[SYS] Scanning partition operations completed.")
            list.add("[SYS] Found 3 duplicate clusters (6 files reclaimable).")
        }
        
        // Return latest 3 items to fit the monospaced terminal perfectly
        list.takeLast(3)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.Center
        ) {
            // Sensory pulse radar graphic
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .testTag("radar_graphic"),
                contentAlignment = Alignment.Center
            ) {
                // Outer expanding pulsing waves
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .scale(waveScale1)
                        .border(1.5.dp, VibrantBlue.copy(alpha = waveAlpha1), CircleShape)
                )
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .scale(waveScale2)
                        .border(1.dp, VibrantBlue.copy(alpha = waveAlpha2), CircleShape)
                )

                // Main circular base
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                ) {
                    // Background Circle rings
                    Box(modifier = Modifier.size(140.dp).align(Alignment.Center).clip(CircleShape).background(LightBg))
                    Box(modifier = Modifier.size(100.dp).align(Alignment.Center).clip(CircleShape).background(Color.White))

                    // Rotating sweep radar beam
                    Box(
                        modifier = Modifier
                            .size(180.dp)
                            .rotate(angle)
                            .background(
                                Brush.sweepGradient(
                                    colors = listOf(
                                        VibrantBlue.copy(alpha = 0f),
                                        VibrantBlue.copy(alpha = 0.25f),
                                        VibrantBlue
                                    )
                                )
                            )
                    )

                    // Cover to keep outer rings clean
                    Box(
                        modifier = Modifier
                            .size(174.dp)
                            .align(Alignment.Center)
                            .clip(CircleShape)
                            .background(Color.White)
                    )

                    // Centered progress details
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "${(progress * 100).toInt()}%",
                            fontSize = 34.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Slate900,
                            letterSpacing = (-1).sp
                        )
                        Text(
                            text = if (isZh) "正在深度分析..." else "Deep Analysis...",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Slate400,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(36.dp))

            // Sensory Live Console Terminal Stream
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFF0F172A)), // Deep obsidian dark slate
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                border = BorderStroke(1.dp, Color(0xFF334155))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    consoleLogs.forEach { logLine ->
                        val color = if (logLine.contains("MATCH")) MeowOrange else Color(0xFF38BDF8)
                        Text(
                            text = logLine,
                            fontSize = 10.sp,
                            fontFamily = FontFamily.Monospace,
                            color = color,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // File path ticker preview card
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                border = BorderStroke(1.dp, Color(0xFFF1F5F9))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = null,
                        tint = VibrantBlue,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = currentPath,
                        fontSize = 11.sp,
                        color = Slate600,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontFamily = FontFamily.Monospace,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Live Scanned Stats Dashboard
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = String.format("%,d", scannedCount),
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Slate900
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isZh) "扫描文件总数" else "Files Checked",
                        fontSize = 11.sp,
                        color = Slate600,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(36.dp)
                        .background(Color(0xFFE2E8F0))
                        .align(Alignment.CenterVertically)
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "$similarCount",
                        fontSize = 26.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = VibrantBlue
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isZh) "发现相似图片" else "Similar Matches",
                        fontSize = 11.sp,
                        color = Slate600,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Cancel scanner Button
        Button(
            onClick = onCancel,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("cancel_scan_button"),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFF1F5F9), contentColor = Slate900),
            shape = RoundedCornerShape(16.dp)
        ) {
            Text(
                text = if (isZh) "取消深度扫描" else "Cancel Scanning",
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        }
    }
}

@Composable
fun ResultView(
    isZh: Boolean,
    similarGroups: Map<Int, List<PhotoEntity>>,
    reclaimableCount: Int,
    reclaimableSpace: String,
    onDeletePhoto: (PhotoEntity) -> Unit,
    onBatchDelete: () -> Unit,
    onReset: () -> Unit,
    onPreview: (PhotoEntity) -> Unit,
    onCompare: (PhotoEntity, PhotoEntity) -> Unit
) {
    if (similarGroups.isEmpty()) {
        // Empty State (All duplicates cleaned up successfully!)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(96.dp)
                    .clip(CircleShape)
                    .background(MeowOrangeLight)
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = VibrantBlue,
                    modifier = Modifier.size(48.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = if (isZh) "相册清理完成！" else "Cleaner Completed!",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = Slate900
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (isZh) "未发现相似图片，您的相册非常整洁。" else "No duplicate or similar photos found. Your gallery is perfectly tidy.",
                fontSize = 14.sp,
                color = Slate600,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = 24.dp)
            )

            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = onReset,
                colors = ButtonDefaults.buttonColors(containerColor = Slate900),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("reset_cleaner_button")
            ) {
                Icon(imageVector = Icons.Default.Refresh, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (isZh) "重置相册并重新体验" else "Reset Gallery & Re-Scan",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }
    } else {
        // Normal Result List with Side-by-Side Comparison cards
        Column(
            modifier = Modifier
                .fillMaxSize()
        ) {
            // Floating Reclaim Summary Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(24.dp),
                border = BorderStroke(1.dp, MeowChocoLight.copy(alpha = 0.6f)),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = if (isZh) "发现 $reclaimableCount 张可清理图片" else "Found $reclaimableCount duplicates",
                                fontWeight = FontWeight.ExtraBold,
                                color = Slate900,
                                fontSize = 16.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isZh) "预计可释放空间：$reclaimableSpace" else "Recoverable storage: $reclaimableSpace",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate600
                            )
                        }

                        // Broom Icon Accent
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(MeowOrangeLight, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = null,
                                tint = VibrantBlue,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Ultra-premium slide-to-confirm tactile action button
                    SlideToCleanButton(
                        isZh = isZh,
                        onConfirm = onBatchDelete,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Group Comparison List
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .testTag("similar_groups_list"),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(similarGroups.entries.toList(), key = { it.key }) { entry ->
                    val groupId = entry.key
                    val groupPhotos = entry.value

                    // Name representation
                    val groupTitle = when (groupId) {
                        1 -> if (isZh) "落日海滩相似组" else "Sunset Coast Duplicates"
                        2 -> if (isZh) "熟睡小猫相似组" else "Sleeping Cat Duplicates"
                        3 -> if (isZh) "艾丽丝肖像相似组" else "Alice Portrait Duplicates"
                        else -> if (isZh) "相似图片组 #$groupId" else "Similar Group #$groupId"
                    }

                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.fillMaxWidth(),
                        border = BorderStroke(1.dp, MeowChocoLight.copy(alpha = 0.6f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            // Card Header
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = groupTitle,
                                    fontWeight = FontWeight.Bold,
                                    color = Slate900,
                                    fontSize = 14.sp
                                )

                                Surface(
                                    color = MeowOrangeLight,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = if (isZh) "含 ${groupPhotos.size} 张图片" else "${groupPhotos.size} files",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = VibrantBlue
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            // Comparison Layout: Horizontal display of dual/multiple files
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                groupPhotos.forEachIndexed { index, photo ->
                                    val sizeStr = String.format("%.1f MB", photo.fileSize.toDouble() / (1024 * 1024))
                                    val isOriginal = index == 0 // We recommend original for the first

                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(LightBg)
                                            .clickable {
                                                if (isOriginal) {
                                                    onPreview(photo)
                                                } else {
                                                    // Trigger split sliding comparison between recommended KEEP original and this replica
                                                    onCompare(groupPhotos.first(), photo)
                                                }
                                            }
                                            .padding(6.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(100.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                        ) {
                                            AsyncImage(
                                                model = ImageRequest.Builder(LocalContext.current)
                                                    .data(photo.url)
                                                    .crossfade(true)
                                                    .build(),
                                                contentDescription = null,
                                                modifier = Modifier.fillMaxSize(),
                                                contentScale = ContentScale.Crop
                                            )

                                            // Recommandation Badge overlay
                                            if (isOriginal) {
                                                Surface(
                                                    color = Color(0xFF10B981), // Emerald Green
                                                    shape = RoundedCornerShape(bottomEnd = 8.dp),
                                                    modifier = Modifier.align(Alignment.TopStart)
                                                ) {
                                                    Text(
                                                        text = if (isZh) "保留" else "KEEP",
                                                        color = Color.White,
                                                        fontSize = 8.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }

                                            // Delete single icon
                                            IconButton(
                                                onClick = { onDeletePhoto(photo) },
                                                modifier = Modifier
                                                    .align(Alignment.TopEnd)
                                                    .padding(2.dp)
                                                    .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                                                    .size(24.dp)
                                                    .testTag("delete_photo_${photo.id}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Delete,
                                                    contentDescription = "Delete",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(12.dp)
                                                )
                                            }
                                        }

                                        Spacer(modifier = Modifier.height(6.dp))

                                        // Metadata comparison lines
                                        Text(
                                            text = photo.fileName,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Slate900,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        Spacer(modifier = Modifier.height(2.dp))

                                        Text(
                                            text = sizeStr,
                                            fontSize = 9.sp,
                                            color = if (isOriginal) Color(0xFF10B981) else WarmOrange,
                                            fontWeight = FontWeight.Bold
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
}

@Composable
fun SlideToCleanButton(
    isZh: Boolean,
    onConfirm: () -> Unit,
    modifier: Modifier = Modifier
) {
    var dragProgress by remember { mutableStateOf(0f) }
    val density = LocalDensity.current
    var trackWidthPx by remember { mutableStateOf(0) }
    val dragLimit = remember(trackWidthPx) {
        with(density) { (trackWidthPx - 56.dp.toPx()).coerceAtLeast(0f) }
    }
    
    val currentOffset = remember(dragProgress, dragLimit) {
        dragProgress * dragLimit
    }

    // Spring animation to return home if released too early
    val animatedOffset by animateFloatAsState(
        targetValue = currentOffset,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "slider_spring"
    )

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(MeowOrangeLight)
            .border(BorderStroke(1.5.dp, MeowChocoLight.copy(alpha = 0.5f)), RoundedCornerShape(28.dp))
            .onSizeChanged { trackWidthPx = it.width }
    ) {
        // Track fill showing progress
        val fillWidthDp = with(density) {
            val progressWidth = if (currentOffset > 0f) animatedOffset else 0f
            (progressWidth + 28.dp.toPx()).coerceIn(0f, trackWidthPx.toFloat()).toDp()
        }
        
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .width(fillWidthDp)
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(MeowOrange.copy(alpha = 0.8f), MeowOrange)
                    )
                )
        )

        // Center Instruction Text (fades out as drag progress increases)
        val textAlpha = (1f - (dragProgress * 1.5f)).coerceIn(0f, 1f)
        Text(
            text = if (isZh) ">>> 右滑一键清理重复 🐾" else ">>> Swipe to Delete Duplicates 🐾",
            color = if (dragProgress > 0.4f) Color.White.copy(alpha = textAlpha) else MeowChocoMedium,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.ExtraBold,
            modifier = Modifier
                .align(Alignment.Center)
                .padding(start = 32.dp)
                .alpha(textAlpha)
        )

        // Draggable Handle
        Box(
            modifier = Modifier
                .offset {
                    val xOffset = if (dragProgress > 0f) animatedOffset.roundToInt() else 0
                    IntOffset(xOffset, 0)
                }
                .size(56.dp)
                .padding(4.dp)
                .clip(CircleShape)
                .background(Color.White)
                .border(1.5.dp, MeowOrange, CircleShape)
                .pointerInput(dragLimit) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            if (dragProgress >= 0.85f) {
                                dragProgress = 1f
                                onConfirm()
                            } else {
                                dragProgress = 0f
                            }
                        },
                        onDragCancel = {
                            dragProgress = 0f
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            if (dragLimit > 0) {
                                val newProgress = (dragProgress + dragAmount / dragLimit).coerceIn(0f, 1f)
                                dragProgress = newProgress
                            }
                        }
                    )
                }
                .testTag("slide_to_clean_handle"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.DeleteSweep,
                contentDescription = "Swipe Broom",
                tint = MeowOrange,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}

@Composable
fun InteractiveCompareDialog(
    originalPhoto: PhotoEntity,
    duplicatePhoto: PhotoEntity,
    isZh: Boolean,
    onDismiss: () -> Unit,
    onDeleteDuplicate: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            dismissOnBackPress = true,
            dismissOnClickOutside = true
        )
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.95f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .systemBarsPadding()
            ) {
                // Header Details Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isZh) "像素级滑动对比 🐾" else "Sleek Slide Comparison 🐾",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = if (isZh) "左右滑动查看两张图片的细节差异" else "Swipe left/right to inspect differences",
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 11.sp
                        )
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .background(Color.White.copy(alpha = 0.15f), CircleShape)
                            .size(36.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close Compare",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                // File metadata cards
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Left (Original) info card
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = if (isZh) "👈 保留 (建议)" else "👈 KEEP (Original)",
                                color = Color(0xFF10B981),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = originalPhoto.fileName,
                                color = Color.White,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = String.format("%.2f MB", originalPhoto.fileSize.toDouble() / (1024 * 1024)),
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    // Right (Duplicate) info card
                    Card(
                        modifier = Modifier.weight(1f),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Text(
                                text = if (isZh) "👉 删除 (重复)" else "👉 DELETE (Duplicate)",
                                color = MeowOrange,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = duplicatePhoto.fileName,
                                color = Color.White,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = String.format("%.2f MB", duplicatePhoto.fileSize.toDouble() / (1024 * 1024)),
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Interactive Split Slider Image Canvas
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(16.dp)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.DarkGray)
                        .testTag("interactive_pixel_compare_canvas")
                ) {
                    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                        val widthPx = constraints.maxWidth.toFloat()
                        val parentWidth = maxWidth
                        val parentHeight = maxHeight
                        
                        var sliderX by remember { mutableStateOf(widthPx / 2f) }
                        
                        // Detect horizontal drag gestures across the entire canvas
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(widthPx) {
                                    detectHorizontalDragGestures { change, dragAmount ->
                                        change.consume()
                                        sliderX = (sliderX + dragAmount).coerceIn(0f, widthPx)
                                    }
                                }
                        ) {
                            // Layer 1 (Bottom): Duplicate Photo (Shows on the right side)
                            AsyncImage(
                                model = ImageRequest.Builder(LocalContext.current)
                                    .data(duplicatePhoto.url)
                                    .crossfade(true)
                                    .build(),
                                contentDescription = "Duplicate photo",
                                modifier = Modifier.fillMaxSize(),
                                contentScale = ContentScale.Crop
                            )

                            // Layer 2 (Top Clipped): Original Keep Photo (Shows on the left side)
                            val density = LocalDensity.current
                            val clipWidthDp = with(density) { sliderX.toDp() }
                            
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .width(clipWidthDp)
                                    .clipToBounds()
                            ) {
                                AsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data(originalPhoto.url)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = "Original photo",
                                    modifier = Modifier.requiredWidth(parentWidth), // locked to parent full width to prevent stretching
                                    contentScale = ContentScale.Crop
                                )
                            }

                            // Interactive sliding vertical divider line
                            val dividerOffsetDp = with(density) { sliderX.toDp() }
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .width(2.dp)
                                    .offset(x = dividerOffsetDp - 1.dp)
                                    .background(Color.White)
                            )

                            // Glassmorphic Slider drag handle knob in middle
                            Box(
                                modifier = Modifier
                                    .size(46.dp)
                                    .offset(
                                        x = dividerOffsetDp - 23.dp,
                                        y = (parentHeight / 2) - 23.dp
                                    )
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .border(2.5.dp, MeowOrange, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Compare,
                                    contentDescription = "compare slider icon",
                                    tint = MeowOrange,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }
                }

                // Footer Actions Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text(
                            text = if (isZh) "保留两者 🐾" else "Keep Both 🐾",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    Button(
                        onClick = {
                            onDeleteDuplicate()
                            onDismiss()
                        },
                        modifier = Modifier
                            .weight(1.2f)
                            .height(52.dp)
                            .testTag("delete_duplicate_compare_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isZh) "立即删除重复项" else "Delete Duplicate",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 14.sp,
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
