package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.*
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.AppDatabase
import com.example.data.PhotoEntity
import com.example.data.PhotoRepository
import com.example.ui.AppTab
import com.example.ui.GalleryViewModel
import com.example.ui.GalleryViewModelFactory
import com.example.ui.screens.CleanerScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SmartGalleryScreen
import com.example.ui.theme.*

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Initialize Room persistence
        val database = AppDatabase.getDatabase(this)
        val repository = PhotoRepository(database.photoDao())

        // 2. Instantiate ViewModel
        val viewModelFactory = GalleryViewModelFactory(application, repository)

        setContent {
            MyApplicationTheme {
                // Safely obtain ViewModel reference
                val viewModel: GalleryViewModel by viewModels { viewModelFactory }
                val currentTab by viewModel.currentTab.collectAsState()
                val previewPhoto by viewModel.previewPhoto.collectAsState()
                val language by viewModel.language.collectAsState()

                val isZh = language == "zh"

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    topBar = {
                        GalleryTopBar(
                            currentTab = currentTab,
                            isZh = isZh
                        )
                    },
                    bottomBar = {
                        GalleryBottomNavigationBar(
                            currentTab = currentTab,
                            isZh = isZh,
                            onTabSelected = { viewModel.selectTab(it) }
                        )
                    },
                    containerColor = LightBg
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        // Smooth transition between screens
                        Crossfade(
                            targetState = currentTab,
                            animationSpec = tween(220),
                            label = "screen_transition"
                        ) { tab ->
                            when (tab) {
                                AppTab.SMART -> {
                                    SmartGalleryScreen(viewModel = viewModel)
                                }
                                AppTab.CLEANER -> {
                                    CleanerScreen(viewModel = viewModel)
                                }
                                AppTab.PROFILE -> {
                                    ProfileScreen(viewModel = viewModel)
                                }
                            }
                        }

                        // Immersive Full-Screen Photo Preview Overlay
                        previewPhoto?.let { photo ->
                            ImmersivePhotoPreviewDialog(
                                photo = photo,
                                isZh = isZh,
                                onClose = { viewModel.showPreview(null) },
                                onDelete = {
                                    viewModel.deletePhoto(photo)
                                    viewModel.showPreview(null)
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun GalleryTopBar(
    currentTab: AppTab,
    isZh: Boolean
) {
    Column(modifier = Modifier.fillMaxWidth().background(Color.White)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(64.dp)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Cute Cat Paw Badge (Logo)
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(MeowOrangeLight)
                        .border(BorderStroke(1.2.dp, MeowOrange.copy(alpha = 0.4f)), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Pets,
                        contentDescription = "Cute Cat Paw Logo",
                        tint = MeowOrange,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Column {
                    val mainTitle = if (isZh) "喵喵相册 🐾" else "MeowPhoto 🐾"
                    val subTitle = if (isZh) "智能守护 · 喵喵管家 🐱" else "Smart Butler · Offline Secure 🐱"

                    Text(
                        text = mainTitle,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.ExtraBold,
                        color = Slate900,
                        letterSpacing = (-0.5).sp
                    )
                    Text(
                        text = subTitle,
                        fontSize = 10.sp,
                        color = Slate600,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Cute playful indicator badge on the right side of Top Bar
            Surface(
                color = MeowOrangeLight,
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MeowOrange.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "🐾",
                        fontSize = 11.sp
                    )
                    Text(
                        text = if (isZh) "喵喵在线" else "Meow Active",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.ExtraBold,
                        color = MeowOrange
                    )
                }
            }
        }
        HorizontalDivider(color = MeowChocoLight.copy(alpha = 0.4f), thickness = 1.dp)
    }
}

@Composable
fun GalleryBottomNavigationBar(
    currentTab: AppTab,
    isZh: Boolean,
    onTabSelected: (AppTab) -> Unit
) {
    Column(modifier = Modifier.background(Color.White)) {
        HorizontalDivider(color = MeowChocoLight.copy(alpha = 0.4f), thickness = 1.dp)
        NavigationBar(
            modifier = Modifier.navigationBarsPadding(),
            containerColor = Color.White,
            tonalElevation = 0.dp
        ) {
            NavigationBarItem(
                selected = currentTab == AppTab.SMART,
                onClick = { onTabSelected(AppTab.SMART) },
                icon = {
                    Icon(
                        imageVector = if (currentTab == AppTab.SMART) Icons.Default.Category else Icons.Outlined.Category,
                        contentDescription = "Categories"
                    )
                },
                label = {
                    Text(
                        text = if (isZh) "相册分类" else "Categories",
                        fontWeight = if (currentTab == AppTab.SMART) FontWeight.ExtraBold else FontWeight.Bold,
                        fontSize = 11.sp
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = VibrantBlue,
                    selectedTextColor = VibrantBlue,
                    indicatorColor = MeowOrangeLight,
                    unselectedIconColor = Slate600,
                    unselectedTextColor = Slate600
                ),
                modifier = Modifier.testTag("nav_smart_tab")
            )

            NavigationBarItem(
                selected = currentTab == AppTab.CLEANER,
                onClick = { onTabSelected(AppTab.CLEANER) },
                icon = {
                    Icon(
                        imageVector = if (currentTab == AppTab.CLEANER) Icons.Default.CleaningServices else Icons.Outlined.CleaningServices,
                        contentDescription = "Cleaner"
                    )
                },
                label = {
                    Text(
                        text = if (isZh) "相册清理" else "Cleaner",
                        fontWeight = if (currentTab == AppTab.CLEANER) FontWeight.ExtraBold else FontWeight.Bold,
                        fontSize = 11.sp
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = VibrantBlue,
                    selectedTextColor = VibrantBlue,
                    indicatorColor = MeowOrangeLight,
                    unselectedIconColor = Slate600,
                    unselectedTextColor = Slate600
                ),
                modifier = Modifier.testTag("nav_cleaner_tab")
            )

            NavigationBarItem(
                selected = currentTab == AppTab.PROFILE,
                onClick = { onTabSelected(AppTab.PROFILE) },
                icon = {
                    Icon(
                        imageVector = if (currentTab == AppTab.PROFILE) Icons.Default.Person else Icons.Outlined.Person,
                        contentDescription = "Profile"
                    )
                },
                label = {
                    Text(
                        text = if (isZh) "个人中心" else "Profile",
                        fontWeight = if (currentTab == AppTab.PROFILE) FontWeight.ExtraBold else FontWeight.Bold,
                        fontSize = 11.sp
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = VibrantBlue,
                    selectedTextColor = VibrantBlue,
                    indicatorColor = MeowOrangeLight,
                    unselectedIconColor = Slate600,
                    unselectedTextColor = Slate600
                ),
                modifier = Modifier.testTag("nav_profile_tab")
            )
        }
    }
}

@Composable
fun ImmersivePhotoPreviewDialog(
    photo: PhotoEntity,
    isZh: Boolean,
    onClose: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val sizeStr = remember(photo.fileSize) {
        val mb = photo.fileSize.toDouble() / (1024 * 1024)
        String.format("%.2f MB", mb)
    }

    Dialog(
        onDismissRequest = onClose,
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
                .testTag("photo_preview_overlay")
        ) {
            // Immersive Zoomable Style View Image
            AsyncImage(
                model = ImageRequest.Builder(context)
                    .data(photo.url)
                    .crossfade(true)
                    .build(),
                contentDescription = photo.fileName,
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(0.7f)
                    .align(Alignment.Center),
                contentScale = ContentScale.Fit
            )

            // Header close and title details
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(16.dp)
                    .align(Alignment.TopCenter),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = photo.fileName,
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = photo.filePath,
                        color = Color.White.copy(alpha = 0.6f),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onClose,
                    modifier = Modifier
                        .background(Color.White.copy(alpha = 0.2f), CircleShape)
                        .size(36.dp)
                        .testTag("close_preview_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Footer control action buttons
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)), // Charcoal/slate-800
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding(),
                elevation = CardDefaults.cardElevation(defaultElevation = 16.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Photo Metadata details row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (isZh) "存储大小" else "Disk Size",
                                color = Color.White.copy(alpha = 0.5f),
                                fontSize = 10.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = sizeStr,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }

                        Box(modifier = Modifier.width(1.dp).height(24.dp).background(Color.White.copy(alpha = 0.1f)))

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = if (isZh) "分类类型" else "Category",
                                color = Color.White.copy(alpha = 0.5f),
                                fontSize = 10.sp
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = photo.category,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Delete Actions
                    Button(
                        onClick = onDelete,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("delete_photo_from_preview"),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444), contentColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(imageVector = Icons.Default.DeleteForever, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isZh) "物理删除此图片 (不可逆)" else "Permanently Delete (Irreversible)",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
