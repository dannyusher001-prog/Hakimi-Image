package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.PhotoEntity
import com.example.ui.GalleryViewModel
import com.example.ui.ScanState
import com.example.ui.theme.*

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
                fadeIn(animationSpec = tween(300)) with fadeOut(animationSpec = tween(300))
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
                        onPreview = { viewModel.showPreview(it) }
                    )
                }
            }
        }
    }
}

@Composable
fun IdleView(
    isZh: Boolean,
    totalPhotos: Int,
    onStartScan: () -> Unit
) {
    val title = if (isZh) "相似图片查找" else "Similar Photo Finder"
    val subtitle = if (isZh) "快速扫描相册中的连拍、相似、及重复照片，智能推荐保留最佳画面，一键清理释放大量空间。" else "Scan burst shots, visual duplicates, and similar photos instantly. Retain the best shot and batch-delete redundancies in one tap."
    val btnText = if (isZh) "开始智能扫描" else "Start Smart Scan"
    val txtAdvTitle = if (isZh) "为什么选择 AI 清理？" else "Why Clean with AI?"
    val adv1 = if (isZh) "像素级特征识别" else "Pixel-Level Vision Matching"
    val adv1Desc = if (isZh) "采用轻量级神经网络检测相似度" else "Utilizes light neural hashing to identify matches"
    val adv2 = if (isZh) "保留最佳照片" else "Smart Frame Recommendation"
    val adv2Desc = if (isZh) "自动识别对焦清晰、构图完整的一张" else "Auto-recommends keeping the sharpest, best framed shot"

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
                    .background(
                        Brush.linearGradient(
                            colors = listOf(VibrantBlue, PurpleAccent)
                        )
                    )
            ) {
                Icon(
                    imageVector = Icons.Default.CleaningServices,
                    contentDescription = null,
                    tint = Color.White,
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
                            imageVector = Icons.Default.AutoAwesome,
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
            colors = ButtonDefaults.buttonColors(containerColor = Slate900, contentColor = Color.White),
            shape = RoundedCornerShape(16.dp)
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
            // Sweep Radar Animation Circle
            Box(
                modifier = Modifier
                    .size(180.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .testTag("radar_graphic"),
                contentAlignment = Alignment.Center
            ) {
                // Background Circle rings
                Box(modifier = Modifier.size(140.dp).clip(CircleShape).background(LightBg))
                Box(modifier = Modifier.size(100.dp).clip(CircleShape).background(Color.White))

                // Rotating radar beam
                Box(
                    modifier = Modifier
                        .size(180.dp)
                        .rotate(angle)
                        .background(
                            Brush.sweepGradient(
                                colors = listOf(
                                    VibrantBlue.copy(alpha = 0f),
                                    VibrantBlue.copy(alpha = 0.3f),
                                    VibrantBlue
                                )
                            )
                        )
                )

                // White mask overlay to keep it in a circle
                Box(
                    modifier = Modifier
                        .size(174.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                )

                // Inner Stats
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = "${(progress * 100).toInt()}%",
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = VibrantBlue
                    )
                    Text(
                        text = if (isZh) "扫描中..." else "Scanning...",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Slate400,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(40.dp))

            // File scanning preview ticker
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                border = BorderStroke(1.dp, Color(0xFFF1F5F9))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = null,
                        tint = VibrantBlue,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = currentPath,
                        fontSize = 11.sp,
                        color = Slate600,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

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
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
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
                        .height(40.dp)
                        .background(Color(0xFFE2E8F0))
                        .align(Alignment.CenterVertically)
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "$similarCount",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.Bold,
                        color = VibrantBlue
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = if (isZh) "匹配相似图片" else "Similar Matches",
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
                text = if (isZh) "取消扫描" else "Cancel Scanning",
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
    onPreview: (PhotoEntity) -> Unit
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
                    .background(SoftBlueBg)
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
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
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
                                .background(SoftOrangeBg, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteSweep,
                                contentDescription = null,
                                tint = WarmOrange,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Batch delete button
                    Button(
                        onClick = onBatchDelete,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("batch_delete_button"),
                        colors = ButtonDefaults.buttonColors(containerColor = VibrantBlue, contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.AutoDelete, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isZh) "一键批量删除 (保留一张)" else "One-Click Batch Clean (Keep 1)",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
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
                        border = BorderStroke(1.dp, Color(0xFFF1F5F9))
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
                                    color = SoftBlueBg,
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text(
                                        text = if (isZh) "含 ${groupPhotos.size} 张图片" else "${groupPhotos.size} files",
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = VibrantBlueDark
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
                                            .clickable { onPreview(photo) }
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
