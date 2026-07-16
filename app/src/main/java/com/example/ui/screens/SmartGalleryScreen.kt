package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.PersonEntity
import com.example.data.PhotoEntity
import com.example.ui.GalleryViewModel
import com.example.ui.theme.*

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SmartGalleryScreen(
    viewModel: GalleryViewModel,
    modifier: Modifier = Modifier
) {
    val language by viewModel.language.collectAsState()
    val selectedCategory by viewModel.selectedCategory.collectAsState()
    val isFaceClusterMode by viewModel.isFaceClusterMode.collectAsState()
    val selectedPerson by viewModel.selectedPerson.collectAsState()
    val persons by viewModel.persons.collectAsState()
    val photos by viewModel.photos.collectAsState()

    // Strings depending on language
    val isZh = language == "zh"
    val txtCategorySort = if (isZh) "相册分类 🐾" else "Categories 🐾"
    val txtFaceSort = if (isZh) "喵喵人像 🐱" else "Meow Faces 🐱"
    val txtAll = if (isZh) "全部 🐾" else "All"
    val txtLandscape = if (isZh) "风景 🌲" else "Scenery"
    val txtAnimals = if (isZh) "动物 🐱" else "Animals"
    val txtPeople = if (isZh) "人物 👤" else "Person"
    val txtScannedCount = if (isZh) "喵咪相册共有 ${photos.size} 张照片" else "Meow has ${photos.size} photos"
    val txtSelectPersonPrompt = if (isZh) "选择可爱的面孔查看相册 😻" else "Select a cute face to view photos 😻"
    val txtNoPhotos = if (isZh) "此分类下暂无照片喵~" else "No photos under this category yet meow~"

    val categories = listOf("全部", "风景", "动物", "人物")
    val categoryEnglishNames = mapOf("全部" to "All", "风景" to "Scenery", "动物" to "Animals", "人物" to "Person")

    // Filter photos by selectedCategory
    val filteredPhotos = remember(photos, selectedCategory) {
        if (selectedCategory == "全部") {
            photos
        } else {
            photos.filter { it.category == selectedCategory }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(LightBg)
            .padding(horizontal = 16.dp)
    ) {
        // App Subtitle / Info Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp),
            border = BorderStroke(1.dp, MeowChocoLight.copy(alpha = 0.6f)),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = if (isZh) "智能相册分类器 🐱" else "Smart Photo Categorizer 🐱",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = Slate900
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = txtScannedCount,
                        style = MaterialTheme.typography.bodySmall,
                        color = Slate600
                    )
                }
                Surface(
                    color = MeowOrangeLight,
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(
                        text = if (isZh) "喵喵本地守护" else "Meow Shield",
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = VibrantBlue
                    )
                }
            }
        }

        // Toggle Segmented Control between Category Classification and Face Cluster
        ObsidianSegmentedControl(
            isZh = isZh,
            isFaceClusterMode = isFaceClusterMode,
            onTabSelected = { viewModel.setFaceClusterMode(it) },
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 8.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (!isFaceClusterMode) {
            // --- Auto Category Classification View ---
            // Horizontal scrollable categories
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(categories) { category ->
                    val isSelected = selectedCategory == category
                    val label = if (isZh) {
                        category
                    } else {
                        categoryEnglishNames[category] ?: category
                    }

                    // Theme-specific Pill styles
                    val containerColor = if (isSelected) VibrantBlue else Color.White
                    val contentColor = if (isSelected) Color.White else Slate900
                    val borderStroke = if (isSelected) null else BorderStroke(1.dp, MeowChocoLight.copy(alpha = 0.6f))

                    Surface(
                        modifier = Modifier
                            .clickable { viewModel.setCategory(category) }
                            .testTag("category_pill_$category"),
                        color = containerColor,
                        shape = RoundedCornerShape(20.dp),
                        border = borderStroke
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val icon = when (category) {
                                "风景" -> Icons.Default.Landscape
                                "动物" -> Icons.Default.Pets
                                "人物" -> Icons.Default.Face
                                else -> Icons.Default.Image
                            }
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = contentColor
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = label,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = contentColor
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Photos Grid
            if (filteredPhotos.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = txtNoPhotos,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Slate600
                    )
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("photos_grid"),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(filteredPhotos, key = { it.id }) { photo ->
                        PhotoItemCard(
                            photo = photo,
                            onClick = { viewModel.showPreview(photo) }
                        )
                    }
                }
            }
        } else {
            // --- Person Face Clustering View ---
            if (selectedPerson == null) {
                // List of automatically identified persons
                Text(
                    text = txtSelectPersonPrompt,
                    style = MaterialTheme.typography.titleSmall,
                    color = Slate600,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(vertical = 4.dp)
                )

                Spacer(modifier = Modifier.height(8.dp))

                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .testTag("persons_grid"),
                    contentPadding = PaddingValues(bottom = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(persons, key = { it.id }) { person ->
                        // Count photo belonging to this person
                        val count = photos.count { it.personId == person.id }

                        BouncyCard(
                            onClick = { viewModel.selectPerson(person) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("person_card_${person.id}"),
                            containerColor = Color.White,
                            shape = RoundedCornerShape(24.dp),
                            border = BorderStroke(1.dp, MeowChocoLight.copy(alpha = 0.6f))
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                AsyncImage(
                                    model = ImageRequest.Builder(LocalContext.current)
                                        .data(person.avatarUrl)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = person.name,
                                    modifier = Modifier
                                        .size(80.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFF1F5F9)),
                                    contentScale = ContentScale.Crop
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                Text(
                                    text = person.name,
                                    fontWeight = FontWeight.Bold,
                                    color = Slate900,
                                    fontSize = 15.sp,
                                    textAlign = TextAlign.Center
                                )

                                Spacer(modifier = Modifier.height(4.dp))

                                Surface(
                                    color = MeowOrangeLight,
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = if (isZh) "$count 张照片" else "$count Photos",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = VibrantBlue
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                // Drill-down view: Photos of the selected person
                val person = selectedPerson!!
                val personPhotos = photos.filter { it.personId == person.id }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        AsyncImage(
                            model = ImageRequest.Builder(LocalContext.current)
                                .data(person.avatarUrl)
                                .crossfade(true)
                                .build(),
                            contentDescription = person.name,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFF1F5F9)),
                            contentScale = ContentScale.Crop
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = person.name,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.titleMedium,
                                color = Slate900
                            )
                            Text(
                                text = if (isZh) "人物智能分组" else "Face Grouped Album",
                                style = MaterialTheme.typography.bodySmall,
                                color = Slate600
                            )
                        }
                    }

                    IconButton(
                        onClick = { viewModel.selectPerson(null) },
                        modifier = Modifier
                            .background(Color.White, CircleShape)
                            .size(36.dp)
                            .testTag("close_person_detail")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Slate900,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (personPhotos.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = txtNoPhotos,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Slate600
                        )
                    }
                } else {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .testTag("person_photos_grid"),
                        contentPadding = PaddingValues(bottom = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(personPhotos, key = { it.id }) { photo ->
                            PhotoItemCard(
                                photo = photo,
                                onClick = { viewModel.showPreview(photo) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PhotoItemCard(
    photo: PhotoEntity,
    onClick: () -> Unit
) {
    // Formatted file size string
    val sizeText = remember(photo.fileSize) {
        val mb = photo.fileSize.toDouble() / (1024 * 1024)
        String.format("%.1f MB", mb)
    }

    BouncyCard(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("photo_card_${photo.id}"),
        containerColor = Color.White,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, MeowChocoLight.copy(alpha = 0.6f))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(photo.url)
                        .crossfade(true)
                        .build(),
                    contentDescription = photo.fileName,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )

                // High-fidelity styling tags on photo overlay
                Surface(
                    color = Color.Black.copy(alpha = 0.5f),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(6.dp)
                ) {
                    Text(
                        text = sizeText,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                    )
                }

                if (photo.isSimilar) {
                    Surface(
                        color = WarmOrange.copy(alpha = 0.9f),
                        shape = RoundedCornerShape(topStart = 0.dp, bottomEnd = 8.dp, topEnd = 0.dp, bottomStart = 0.dp),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = "SIMILAR",
                            color = Color.White,
                            fontSize = 8.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            PaddingValues(8.dp).let {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = photo.fileName,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Slate900,
                        maxLines = 1
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = photo.filePath.substringBeforeLast("/"),
                        fontSize = 9.sp,
                        color = Slate400,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun BouncyCard(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = Color.White,
    shape: androidx.compose.ui.graphics.Shape = RoundedCornerShape(24.dp),
    border: BorderStroke? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    var isPressed by remember { mutableStateOf(false) }
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.94f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "card_scale"
    )

    Card(
        modifier = modifier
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
            },
        colors = CardDefaults.cardColors(containerColor = containerColor),
        shape = shape,
        border = border,
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        content = content
    )
}

@Composable
fun ObsidianSegmentedControl(
    isZh: Boolean,
    isFaceClusterMode: Boolean,
    onTabSelected: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val txtCategorySort = if (isZh) "相册分类 🐾" else "Categories 🐾"
    val txtFaceSort = if (isZh) "喵喵人像 🐱" else "Meow Faces 🐱"

    BoxWithConstraints(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .clip(RoundedCornerShape(26.dp))
            .background(MeowOrangeLight)
            .border(BorderStroke(1.2.dp, MeowChocoLight.copy(alpha = 0.5f)), RoundedCornerShape(26.dp))
            .padding(4.dp)
    ) {
        val tabWidth = maxWidth / 2

        // Sliding capsule pill
        val pillOffset by animateDpAsState(
            targetValue = if (isFaceClusterMode) tabWidth else 0.dp,
            animationSpec = spring(dampingRatio = 0.82f, stiffness = Spring.StiffnessMediumLow),
            label = "tab_pill_offset"
        )

        Box(
            modifier = Modifier
                .offset(x = pillOffset)
                .width(tabWidth)
                .fillMaxHeight()
                .clip(RoundedCornerShape(22.dp))
                .background(Color.White)
                .border(1.dp, MeowOrange.copy(alpha = 0.3f), RoundedCornerShape(22.dp))
        )

        Row(modifier = Modifier.fillMaxSize()) {
            // Tab 1: Categories
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { onTabSelected(false) }
                    .testTag("toggle_category_sort"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Category,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = if (!isFaceClusterMode) MeowChoco else Slate600
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = txtCategorySort,
                        color = if (!isFaceClusterMode) MeowChoco else Slate600,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                }
            }

            // Tab 2: Faces
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .clip(RoundedCornerShape(22.dp))
                    .clickable { onTabSelected(true) }
                    .testTag("toggle_face_sort"),
                contentAlignment = Alignment.Center
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.Face,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                        tint = if (isFaceClusterMode) MeowChoco else Slate600
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = txtFaceSort,
                        color = if (isFaceClusterMode) MeowChoco else Slate600,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}
