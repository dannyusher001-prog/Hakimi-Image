package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.GalleryViewModel
import com.example.ui.theme.*

@Composable
fun ProfileScreen(
    viewModel: GalleryViewModel,
    modifier: Modifier = Modifier
) {
    val language by viewModel.language.collectAsState()
    val context = LocalContext.current
    val isZh = language == "zh"

    // Dialog state controllers
    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showAgreementDialog by remember { mutableStateOf(false) }
    var showRatingDialog by remember { mutableStateOf(false) }
    var userRating by remember { mutableIntStateOf(0) }

    // Translations
    val title = if (isZh) "相册助手 · 我的" else "Gallery Assistant · Profile"
    val subtitle = if (isZh) "版本 1.0.0 (离线智能版)" else "v1.0.0 (Offline Smart)"
    val sectionSettings = if (isZh) "系统设置" else "System Settings"
    val sectionAbout = if (isZh) "关于我们" else "About Us"
    val sectionRating = if (isZh) "支持相册" else "Support Gallery"

    val itemLanguage = if (isZh) "应用语言" else "App Language"
    val itemLanguageDesc = if (isZh) "中文简体" else "English"
    val itemPrivacy = if (isZh) "隐私协议" else "Privacy Policy"
    val itemAgreement = if (isZh) "用户服务协议" else "Terms of Service"
    val itemShare = if (isZh) "分享给好友" else "Share App with Friends"
    val itemRating = if (isZh) "给个好评" else "Rate Our App"
    val itemReset = if (isZh) "恢复演示相册数据" else "Reset Demo Gallery Data"
    val itemResetDesc = if (isZh) "重新加载已删除的 13 张演示相片" else "Reload all 13 deleted demo files"

    // Sharing action
    val shareApp = {
        val shareText = if (isZh) {
            "推荐一款超赞的智能相册清理工具：AI Gallery Clean！离线对照片进行自动分类、人物聚合以及极速相似图片一键清理！"
        } else {
            "Check out AI Gallery Clean! An incredible offline smart gallery that automatically categorizes photos, groups faces, and cleans similar duplicates in one tap!"
        }
        val sendIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, shareText)
            type = "text/plain"
        }
        val shareIntent = Intent.createChooser(sendIntent, null)
        context.startActivity(shareIntent)
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LightBg)
            .padding(horizontal = 16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // Profile Header Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(28.dp),
            border = BorderStroke(1.dp, MeowChocoLight.copy(alpha = 0.6f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .background(MeowOrangeLight, CircleShape)
                        .border(BorderStroke(1.dp, MeowChocoLight.copy(alpha = 0.6f)), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = "User Avatar",
                        tint = VibrantBlue,
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.width(16.dp))

                Column {
                    Text(
                        text = title,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = Slate900
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        fontSize = 12.sp,
                        color = Slate600
                    )
                }
            }
        }

        // Section: System Settings
        Text(
            text = sectionSettings,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Slate400,
            modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            border = BorderStroke(1.dp, MeowChocoLight.copy(alpha = 0.6f))
        ) {
            Column {
                // Item: Language Toggler
                ProfileItemRow(
                    icon = Icons.Default.Translate,
                    title = itemLanguage,
                    subtitle = itemLanguageDesc,
                    testTag = "language_toggle_row",
                    onClick = { viewModel.toggleLanguage() }
                )

                HorizontalDivider(color = MeowChocoLight.copy(alpha = 0.4f), modifier = Modifier.padding(horizontal = 16.dp))

                // Item: Reset App Database
                ProfileItemRow(
                    icon = Icons.Default.RestartAlt,
                    title = itemReset,
                    subtitle = itemResetDesc,
                    iconColor = VibrantBlue,
                    bgColor = MeowOrangeLight,
                    testTag = "reset_db_row",
                    onClick = {
                        viewModel.resetDatabase()
                        Toast.makeText(
                            context,
                            if (isZh) "相册数据已全部复原" else "Demo gallery successfully reset!",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                )
            }
        }

        // Section: Support & Interaction
        Text(
            text = sectionRating,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Slate400,
            modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 12.dp),
            border = BorderStroke(1.dp, MeowChocoLight.copy(alpha = 0.6f))
        ) {
            Column {
                // Item: Share
                ProfileItemRow(
                    icon = Icons.Default.Share,
                    title = itemShare,
                    subtitle = if (isZh) "向朋友推荐此清理工具" else "Recommend us to friends",
                    testTag = "share_row",
                    onClick = shareApp
                )

                HorizontalDivider(color = MeowChocoLight.copy(alpha = 0.4f), modifier = Modifier.padding(horizontal = 16.dp))

                // Item: Rate App
                ProfileItemRow(
                    icon = Icons.Default.Star,
                    title = itemRating,
                    subtitle = if (isZh) "给我们的离线智能引擎打分" else "Rate our smart database engine",
                    testTag = "rate_row",
                    onClick = { showRatingDialog = true }
                )
            }
        }

        // Section: About & Agreements
        Text(
            text = sectionAbout,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Slate400,
            modifier = Modifier.padding(start = 12.dp, top = 8.dp, bottom = 8.dp)
        )

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp),
            border = BorderStroke(1.dp, MeowChocoLight.copy(alpha = 0.6f))
        ) {
            Column {
                // Item: Privacy Policy
                ProfileItemRow(
                    icon = Icons.Default.Security,
                    title = itemPrivacy,
                    subtitle = if (isZh) "个人相册隐私数据保护条款" else "Photo & user data privacy terms",
                    testTag = "privacy_row",
                    onClick = { showPrivacyDialog = true }
                )

                HorizontalDivider(color = MeowChocoLight.copy(alpha = 0.4f), modifier = Modifier.padding(horizontal = 16.dp))

                // Item: User Agreement
                ProfileItemRow(
                    icon = Icons.Default.Description,
                    title = itemAgreement,
                    subtitle = if (isZh) "用户服务守则及相册使用许可" else "Service rules & photo storage terms",
                    testTag = "agreement_row",
                    onClick = { showAgreementDialog = true }
                )
            }
        }
    }

    // --- Privacy Policy Dialog ---
    if (showPrivacyDialog) {
        AgreementTextDialog(
            title = itemPrivacy,
            isZh = isZh,
            content = getPrivacyContent(isZh),
            onClose = { showPrivacyDialog = false }
        )
    }

    // --- User Agreement Dialog ---
    if (showAgreementDialog) {
        AgreementTextDialog(
            title = itemAgreement,
            isZh = isZh,
            content = getAgreementContent(isZh),
            onClose = { showAgreementDialog = false }
        )
    }

    // --- Rating Star Dialog ---
    if (showRatingDialog) {
        AlertDialog(
            onDismissRequest = { showRatingDialog = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRatingDialog = false
                        if (userRating > 0) {
                            Toast.makeText(
                                context,
                                if (isZh) "感谢您的 $userRating 星好评！我们会继续努力！" else "Thanks for your $userRating-star rating! We appreciate it!",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    },
                    modifier = Modifier.testTag("submit_rating_button")
                ) {
                    Text(
                        text = if (isZh) "提交" else "Submit",
                        color = VibrantBlueDark,
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { showRatingDialog = false }) {
                    Text(text = if (isZh) "取消" else "Cancel", color = Slate600)
                }
            },
            title = {
                Text(
                    text = itemRating,
                    fontWeight = FontWeight.Bold,
                    color = Slate900,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            text = {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = if (isZh) "觉得此工具好用吗？点亮星星为我们打分吧！" else "Do you like our cleanup assistant? Tap the stars to evaluate!",
                        fontSize = 13.sp,
                        color = Slate600,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )

                    // Interactive 5 stars row
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        for (star in 1..5) {
                            val isFilled = star <= userRating
                            Icon(
                                imageVector = if (isFilled) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = "Star $star",
                                tint = if (isFilled) Color(0xFFFBBF24) else Slate400, // Gold Yellow / Slate Gray
                                modifier = Modifier
                                    .size(36.dp)
                                    .clickable { userRating = star }
                                    .testTag("star_button_$star")
                            )
                        }
                    }

                    if (userRating > 0) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = when (userRating) {
                                5 -> if (isZh) "太棒了！非常感谢您的绝对支持！" else "Incredible! Thank you so much for your support!"
                                4 -> if (isZh) "谢谢！我们会继续优化体验！" else "Thanks! We will keep optimizing the app!"
                                else -> if (isZh) "收到您的反馈，我们会继续改进产品！" else "Received your evaluation. We will work to make it better!"
                            },
                            fontSize = 11.sp,
                            color = VibrantBlueDark,
                            fontWeight = FontWeight.SemiBold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            },
            shape = RoundedCornerShape(28.dp),
            containerColor = Color.White
        )
    }
}

@Composable
fun ProfileItemRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    iconColor: Color = VibrantBlueDark,
    bgColor: Color = SoftBlueBg,
    testTag: String = "",
    onClick: () -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.95f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "item_bounce"
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        isPressed = true
                        try {
                            awaitRelease()
                        } finally {
                            isPressed = false
                        }
                        onClick()
                    }
                )
            }
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(bgColor, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(18.dp)
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = Slate900
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = Slate600
            )
        }

        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = Slate400,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
fun AgreementTextDialog(
    title: String,
    isZh: Boolean,
    content: String,
    onClose: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onClose,
        confirmButton = {
            TextButton(
                onClick = onClose,
                modifier = Modifier.testTag("dismiss_agreement_button")
            ) {
                Text(
                    text = if (isZh) "我已阅读并知悉" else "Close Agreement",
                    fontWeight = FontWeight.Bold,
                    color = VibrantBlueDark
                )
            }
        },
        title = {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                color = Slate900,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 300.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = content,
                    fontSize = 12.sp,
                    color = Slate600,
                    lineHeight = 18.sp
                )
            }
        },
        shape = RoundedCornerShape(28.dp),
        containerColor = Color.White
    )
}

// Mock terms text generator
private fun getPrivacyContent(isZh: Boolean): String {
    return if (isZh) {
        "《AI Gallery Clean 隐私保护指引》\n\n" +
                "本应用高度重视您的个人隐私与照片安全。请您在使用前详细阅读以下内容：\n\n" +
                "1. 离线沙盒安全保障：\n" +
                "本应用集成的所有AI图片分类算法、人物快照分组算法、以及相似图片扫描哈希引擎，均100%在您设备的本地沙盒中完全离线运行。我们承诺绝不将您的相册照片、人物面部轮廓特征或扫描路径上传到任何云端服务器，保障您的数据绝对安全隐私。\n\n" +
                "2. 权限使用说明：\n" +
                "我们需要获取您设备的“读取媒体照片”权限，该权限仅被用于在本地沙盒内遍历图片属性及呈现照片。我们不向第三方SDK或广告服务商共享任何此权限获取的内容。\n\n" +
                "3. 文件删除机制：\n" +
                "当您点击单张删除或“一键批量清理”时，我们将严格调用系统文件控制接口对底层物理图片进行永久移除。此物理动作不可撤销，请您在确认批量清理前务必核对保留照片。"
    } else {
        "AI Gallery Clean Privacy Protection Policy\n\n" +
                "We deeply value your personal privacy and photo security. Please carefully review the items below:\n\n" +
                "1. Full Offline Sandboxing:\n" +
                "All deep classification, face grouping, and duplicate scanning algorithms are processed 100% locally in your device's isolated sandbox. We do NOT upload, sync, or transmit any of your images, face shapes, or scan logs to cloud servers.\n\n" +
                "2. Permission Guidelines:\n" +
                "To display, index, and match duplicates, we require Read Media Gallery permissions. This payload is stored locally in-memory and in SQLite Room, never leaked to third parties or advertising services.\n\n" +
                "3. Safe Erasure Protocol:\n" +
                "Clicking 'One-Click Batch Cleanup' physically erases duplicate files from the disk sandbox. This file system deletion is terminal and cannot be recovered."
    }
}

private fun getAgreementContent(isZh: Boolean): String {
    return if (isZh) {
        "《AI Gallery Clean 用户服务协议》\n\n" +
                "欢迎您使用 AI Gallery Clean 智能整理助手。本服务协议阐述了您使用本工具时的权利与义务关系：\n\n" +
                "1. 许可授予：\n" +
                "我们授予您一项个人、非独占、不可转让、免费的局部应用许可，您可以在移动设备上自由体验所有图片整理、人物聚合和垃圾清理功能。\n\n" +
                "2. 用户责任：\n" +
                "您应对由自身引发的文件物理删除行为独立承担后果。在执行“一键批量删除”操作时，软件会保留各重复组别中的一张。若因您对保留的样本不满意或错删其他相似版本，由您个人承担后果。\n\n" +
                "3. 免责声明：\n" +
                "本应用作为轻量清理整理辅助工具，不承诺替代任何系统备份服务。请保持定期备份重要照片的习惯。因设备故障造成的任何损失，本工具不承担额外责任。"
    } else {
        "AI Gallery Clean Terms of Service Agreement\n\n" +
                "Welcome to the smart photo clean-up service. This user license governs your permissions and terms:\n\n" +
                "1. License Grant:\n" +
                "We offer a personal, non-transferable, and royalty-free local license to use all album organizing, duplicate mapping, and profilings on your mobile android devices.\n\n" +
                "2. User Accountability:\n" +
                "You assume full accountability for disk-level photo deletions. The 'One-Click Batch Clean' is designed to maintain 1 original master photo. We are not responsible for any subjective dissatisfaction of chosen keepers.\n\n" +
                "3. Disclaimer of Storage Backup:\n" +
                "This app is a sandbox utility and does not replace regular system cloud backups. Please back up critical photos."
    }
}
