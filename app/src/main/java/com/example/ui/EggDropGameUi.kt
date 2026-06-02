package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.GameStats
import com.example.model.AchievementRegistry
import com.example.model.EggInfo
import com.example.model.EggRegistry
import com.example.viewmodel.*
import kotlinx.coroutines.delay

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun EggDropGameUi(viewModel: GameViewModel) {
    val stats by viewModel.uiState.collectAsStateWithLifecycle()

    var showUpgradeDialog by remember { mutableStateOf(false) }
    var snackbarMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(snackbarMessage) {
        if (snackbarMessage != null) {
            delay(2500)
            snackbarMessage = null
        }
    }

    if (!stats.isAuthenticated) {
        AuthScreen(viewModel = viewModel)
    } else {
        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .testTag("app_scaffold"),
            bottomBar = {
                if (!viewModel.duelActive) {
                    GameBottomNavigation(
                        activeTab = viewModel.activeTab,
                        onTabSelected = { viewModel.activeTab = it }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF0F172A), // Slate 900
                                Color(0xFF020617)  // Slate 950
                            )
                        )
                    )
            ) {
                when (viewModel.activeTab) {
                    0 -> SoloArenaTab(
                        viewModel = viewModel,
                        stats = stats,
                        onShowUpgrade = { showUpgradeDialog = true }
                    )
                    1 -> ShopTab(
                        viewModel = viewModel,
                        stats = stats,
                        onShowMessage = { snackbarMessage = it }
                    )
                    2 -> OnlineArenaTab(
                        viewModel = viewModel,
                        stats = stats
                    )
                    3 -> TrophiesAndTasksTab(
                        viewModel = viewModel,
                        stats = stats,
                        onShowMessage = { snackbarMessage = it }
                    )
                }

                // Simple snackbar overlay
                snackbarMessage?.let { msg ->
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 16.dp, start = 24.dp, end = 24.dp)
                            .testTag("snackbar_card"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = msg,
                            modifier = Modifier.padding(16.dp),
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Skyscraper upgrade confirmation dialog
                if (showUpgradeDialog) {
                    SkyscraperUpgradeDialog(
                        currentFloor = stats.maxFloor,
                        upgradeCost = viewModel.getFloorUpgradeCost(stats.maxFloor),
                        onConfirm = {
                            viewModel.upgradeSkyscraper(
                                onSuccess = {
                                    snackbarMessage = "Небоскреб успешно построен выше! Тек. этаж: ${stats.maxFloor + 5}"
                                    showUpgradeDialog = false
                                },
                                onError = { err ->
                                    snackbarMessage = err
                                    showUpgradeDialog = false
                                }
                            )
                        },
                        onDismiss = { showUpgradeDialog = false }
                    )
                }
            }
        }
    }
}

@Composable
fun GameBottomNavigation(activeTab: Int, onTabSelected: (Int) -> Unit) {
    NavigationBar(
        modifier = Modifier.testTag("bottom_nav_bar"),
        containerColor = Color(0xFF0F172A),
        tonalElevation = 8.dp
    ) {
        NavigationBarItem(
            selected = activeTab == 0,
            onClick = { onTabSelected(0) },
            icon = { Icon(Icons.Default.Home, contentDescription = "Дом") },
            label = { Text("Сброс", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFFFFD700),
                selectedTextColor = Color(0xFFFFD700),
                unselectedIconColor = Color(0xFF64748B),
                unselectedTextColor = Color(0xFF64748B),
                indicatorColor = Color(0xFF1E293B)
            )
        )
        NavigationBarItem(
            selected = activeTab == 1,
            onClick = { onTabSelected(1) },
            icon = { Icon(Icons.Default.ShoppingCart, contentDescription = "Магазин") },
            label = { Text("Магазин", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFFFFD700),
                selectedTextColor = Color(0xFFFFD700),
                unselectedIconColor = Color(0xFF64748B),
                unselectedTextColor = Color(0xFF64748B),
                indicatorColor = Color(0xFF1E293B)
            )
        )
        NavigationBarItem(
            selected = activeTab == 2,
            onClick = { onTabSelected(2) },
            icon = { Icon(Icons.Default.PlayArrow, contentDescription = "Арена") },
            label = { Text("Онлайн дуэль", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFFFFD700),
                selectedTextColor = Color(0xFFFFD700),
                unselectedIconColor = Color(0xFF64748B),
                unselectedTextColor = Color(0xFF64748B),
                indicatorColor = Color(0xFF1E293B)
            )
        )
        NavigationBarItem(
            selected = activeTab == 3,
            onClick = { onTabSelected(3) },
            icon = { Icon(Icons.Default.Star, contentDescription = "Лидеры") },
            label = { Text("Задания", fontSize = 11.sp) },
            colors = NavigationBarItemDefaults.colors(
                selectedIconColor = Color(0xFFFFD700),
                selectedTextColor = Color(0xFFFFD700),
                unselectedIconColor = Color(0xFF64748B),
                unselectedTextColor = Color(0xFF64748B),
                indicatorColor = Color(0xFF1E293B)
            )
        )
    }
}

// ==========================================
// SOLO ARENA TAB
// ==========================================
@Composable
fun SoloArenaTab(
    viewModel: GameViewModel,
    stats: GameStats,
    onShowUpgrade: () -> Unit
) {
    val currentEgg = EggRegistry.getEggById(stats.currentEggId)
    val leadDrop = viewModel.activePlayerDrops.firstOrNull()

    // Smoothly follow the leading drop (pan vertical viewport along with the falling egg!)
    val cameraProgress by animateFloatAsState(
        targetValue = leadDrop?.progress ?: 0f,
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "camera_progress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Game Stats Hub
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = if (stats.nickname.isNotEmpty()) "👤 ${stats.nickname}" else "Игрок",
                    color = Color(0xFF4ADE80),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${stats.maxFloor}-й этаж 🏢",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                // Logout option to comfortably test authentication
                IconButton(
                    onClick = { viewModel.handleLogout() },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ExitToApp,
                        contentDescription = "Выйти из аккаунта",
                        tint = Color(0xFFEF4444).copy(0.8f)
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                // Coin counter with animated pop
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF151929)),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, Color(0xFFFFD700).copy(0.2f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "🪙",
                            fontSize = 16.sp,
                            modifier = Modifier.padding(end = 4.dp)
                        )
                        Text(
                            text = "${stats.coins}",
                            color = Color(0xFFFFD700),
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.testTag("coins_text")
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Skyscraper height upgrading shortcut
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1E293B).copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                .clickable { onShowUpgrade() }
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Add, contentDescription = "Up", tint = Color(0xFFF59E0B), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text("Улучшить высоту этажей", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    Text("Больше высота = х2 монеты!", color = Color(0xFF94A3B8), fontSize = 11.sp)
                }
            }
            Text(
                text = "${viewModel.getFloorUpgradeCost(stats.maxFloor)} 🪙",
                color = Color(0xFFFFC107),
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Central Physics Window drawing
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF111827), // twilight deep purple blue
                            Color(0xFF1E1E38),
                            Color(0xFF2E1A47)  // fiery violet red sunset
                        )
                    )
                )
                .border(2.dp, Color(0xFF1E293B), RoundedCornerShape(24.dp))
        ) {
            // Skyscraper Background Graphics
            Canvas(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("game_drop_canvas")
            ) {
                drawSkyscraperCanvas(
                    isOpponent = false,
                    maxFloor = stats.maxFloor,
                    drops = viewModel.activePlayerDrops,
                    particles = viewModel.activeParticles,
                    cameraProgress = cameraProgress
                )
            }

            // Decorative Clouds or Labels
            Text(
                text = if (leadDrop != null) "Камера следит за падением...🎥" else "Кликните СБРОС внизу 👇",
                color = Color.White.copy(0.4f),
                fontSize = 11.sp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 16.dp)
            )

            // Current Active Egg display overlay at springboard position
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.Black.copy(0.6f)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(currentEgg.emoji, fontSize = 16.sp)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        currentEgg.nameRu,
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        "x${currentEgg.multiplier}",
                        color = Color(0xFF4ADE80),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Rolling 15-second rate limits row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "Заряд сброса: ",
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp
                )
                Text(
                    text = "${viewModel.rateLimitRemaining}/${viewModel.maxDropsIn15Seconds} 🔋",
                    color = if (viewModel.rateLimitRemaining <= 2) Color(0xFFEF4444) else Color(0xFF4ADE80),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            if (viewModel.rateLimitWarningActive) {
                Text(
                    text = "Лимит дотигнут! Ждите ${viewModel.rateLimitNextAvailableSec}с",
                    color = Color(0xFFEF4444),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.animateContentSize()
                )
            } else {
                Text(
                    text = "Ограничение: 8 яиц в 15 сек",
                    color = Color(0xFF94A3B8).copy(alpha = 0.8f),
                    fontSize = 11.sp
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Huge interactive drop button with bouncy tap animation and rate warning colors
        val targetButtonColor = if (viewModel.rateLimitWarningActive) Color(0xFFEF4444) else Color(0xFF6366F1)
        val buttonText = if (viewModel.rateLimitWarningActive) "ЛИМИТ СБРОСОВ ПРЕВЫШЕН!" else "СБРОСИТЬ ЯЙЦО!"
        Button(
            onClick = { viewModel.dropEgg() },
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .testTag("drop_egg_button"),
            colors = ButtonDefaults.buttonColors(containerColor = targetButtonColor),
            shape = RoundedCornerShape(16.dp),
            elevation = ButtonDefaults.buttonElevation(defaultElevation = 6.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🥚", fontSize = 24.sp)
                Spacer(modifier = Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.Start) {
                    Text(
                        buttonText,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Text(
                        "Высота: ${stats.maxFloor}м • Ценность: ${(5 + (stats.maxFloor - 60)) * currentEgg.multiplier} монет за удар",
                        fontSize = 11.sp,
                        color = Color.White.copy(0.8f)
                    )
                }
            }
        }
    }
}

// Helper to draw Skyscraper inside standard Compose canvas
fun DrawScope.drawSkyscraperCanvas(
    isOpponent: Boolean,
    maxFloor: Int,
    drops: List<EggDropInstance>,
    particles: List<Particle>,
    cameraProgress: Float = 0f
) {
    val canvasWidth = size.width
    val canvasHeight = size.height

    // Calculate dimensions
    // Single skyscraper centered vertically
    val towerWidth = canvasWidth * 0.35f
    val towerLeft = if (isOpponent) canvasWidth * 0.55f else canvasWidth * 0.325f
    val towerRight = towerLeft + towerWidth

    val roofY = canvasHeight * 0.12f
    val groundY = canvasHeight * 0.88f
    val towerHeight = groundY - roofY

    // 1. Draw Star sky particles (Static background remains fixed to represent space!)
    val starPositions = listOf(
        Offset(canvasWidth * 0.1f, canvasHeight * 0.2f),
        Offset(canvasWidth * 0.85f, canvasHeight * 0.15f),
        Offset(canvasWidth * 0.15f, canvasHeight * 0.45f),
        Offset(canvasWidth * 0.9f, canvasHeight * 0.5f),
        Offset(canvasWidth * 0.2f, canvasHeight * 0.75f)
    )
    starPositions.forEach { pos ->
        drawCircle(
            color = Color.White.copy(alpha = 0.5f),
            radius = 3f,
            center = pos
        )
    }

    // Camera movement: as egg falls down, the skyscraper vertically shifts up, centering the camera on the egg!
    val translationY = if (cameraProgress > 0f) {
        val eggY = roofY + cameraProgress * towerHeight
        val targetSway = (canvasHeight * 0.5f) - eggY
        targetSway * cameraProgress
    } else {
        0f
    }

    translate(left = 0f, top = translationY) {
        // 2. Draw ground Splat Zone pavement
        drawRect(
            color = Color(0xFF1E293B),
            topLeft = Offset(0f, groundY),
            size = Size(canvasWidth, canvasHeight - groundY)
        )

        // Warning strip tiles
        val step = 40f
        var currX = 0f
        while (currX < canvasWidth) {
            drawLine(
                color = Color(0xFFF59E0B),
                start = Offset(currX, groundY),
                end = Offset(currX + 20f, groundY + 15f),
                strokeWidth = 5f
            )
            currX += step
        }

        // 3. Draw active Skyscraper column
        drawRect(
            color = Color(0xFF1E293B), // Dark slate body
            topLeft = Offset(towerLeft, roofY),
            size = Size(towerWidth, towerHeight)
        )
        // Draw tower highlight edge outline
        drawRect(
            color = Color(0xFF334155),
            topLeft = Offset(towerLeft, roofY),
            size = Size(towerWidth, towerHeight),
            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 3f)
        )

        // 4. Draw Skyscraper window grid
        val rows = 12
        val cols = 3
        val spacingY = towerHeight / (rows + 1)
        val spacingX = towerWidth / (cols + 1)

        for (r in 1..rows) {
            val windY = roofY + r * spacingY
            for (c in 1..cols) {
                val windX = towerLeft + c * spacingX
                // glow colors based on floor range
                val valGlow = if (r % 3 == 0) Color(0xFFFFD700).copy(0.4f) else Color(0xFFFFD700).copy(0.8f)
                drawRect(
                    color = valGlow,
                    topLeft = Offset(windX - 6f, windY - 10f),
                    size = Size(12f, 20f)
                )
            }
        }

        // 5. Draw launch platform springboard at the roof
        drawRect(
            color = Color(0xFFEF4444), // red ramp
            topLeft = Offset(towerLeft - 15f, roofY - 8f),
            size = Size(35f, 8f)
        )

        // 6. Draw active falling eggs
        drops.forEach { drop ->
            val eggY = roofY + drop.progress * towerHeight
            val eggX = towerLeft + 2.5f // dropped slightly to the left side

            // Draw cute Egg oval with custom color
            drawOval(
                color = drop.eggInfo.color,
                topLeft = Offset(eggX - 10f, eggY - 15f),
                size = Size(20f, 30f)
            )
            // Shell contour highlight
            drawOval(
                color = Color.Black.copy(0.4f),
                topLeft = Offset(eggX - 10f, eggY - 15f),
                size = Size(20f, 30f),
                style = androidx.compose.ui.graphics.drawscope.Stroke(width = 1.5f)
            )
        }

        // 7. Draw exploded particles
        particles.forEach { p ->
            // Render physical vector splat circles
            val absoluteX = if (isOpponent) canvasWidth * 0.70f + p.x else canvasWidth * 0.35f + p.x
            val absoluteY = groundY + p.y

            drawCircle(
                color = Color(p.color).copy(alpha = p.alpha),
                radius = p.size,
                center = Offset(absoluteX, absoluteY)
            )
        }
    }
}

// Upgrade Skyscraper Dialog
@Composable
fun SkyscraperUpgradeDialog(
    currentFloor: Int,
    upgradeCost: Long,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Пристроить этажи 🏢", fontWeight = FontWeight.Bold, color = Color.White) },
        text = {
            Column {
                Text(
                    text = "Хотите увеличить высоту небоскреба с $currentFloor-го этажа до ${currentFloor + 5}-го?",
                    color = Color(0xFF94A3B8)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Высокое падение значительно усиливает удар яиц и увеличивает количество получаемых монет за каждый удар!",
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Стоимость:", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("$upgradeCost 🪙", color = Color(0xFFFFD700), fontWeight = FontWeight.Bold)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981))
            ) {
                Text("Начать стройку", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Отмена", color = Color(0xFF94A3B8))
            }
        },
        containerColor = Color(0xFF1A1F36),
        shape = RoundedCornerShape(16.dp)
    )
}

// ==========================================
// SHOP TAB - EGG SELECTION & INCUBATOR
// ==========================================
@Composable
fun ShopTab(
    viewModel: GameViewModel,
    stats: GameStats,
    onShowMessage: (String) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Инкубатор Яиц 🪺",
            color = Color.White,
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold
        )
        Text(
            text = "Разблокируйте экзотические яйца с невероятными множителями!",
            color = Color(0xFF94A3B8),
            fontSize = 13.sp
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Balance Hub
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF151929)),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Ваш Баланс Монет:", color = Color.White, fontWeight = FontWeight.Medium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("🪙", fontSize = 20.sp, modifier = Modifier.padding(end = 4.dp))
                    Text("${stats.coins}", color = Color(0xFFFFD700), fontSize = 20.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Grid listing of eggs
        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier
                .weight(1f)
                .testTag("egg_shop_grid"),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(EggRegistry.eggs) { egg ->
                val isUnlocked = stats.isEggUnlocked(egg.id)
                val isActive = stats.currentEggId == egg.id

                EggCardItem(
                    egg = egg,
                    isUnlocked = isUnlocked,
                    isActive = isActive,
                    onAction = {
                        if (isUnlocked) {
                            viewModel.selectEgg(egg.id)
                            onShowMessage("Вы взяли в игру: ${egg.nameRu}")
                        } else {
                            viewModel.buyEgg(
                                eggId = egg.id,
                                cost = egg.cost,
                                onSuccess = {
                                    onShowMessage("Поздравляем! Разблокировано и экипировано: ${egg.nameRu}")
                                },
                                onError = { err ->
                                    onShowMessage(err)
                                }
                            )
                        }
                    }
                )
            }
        }
    }
}

@Composable
fun EggCardItem(
    egg: EggInfo,
    isUnlocked: Boolean,
    isActive: Boolean,
    onAction: () -> Unit
) {
    val borderColor = when {
        isActive -> Color(0xFFFFD700)
        isUnlocked -> Color(0xFF334155)
        else -> Color(0xFFEF4444).copy(alpha = 0.3f)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(2.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("egg_card_${egg.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
                .heightIn(min = 200.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Egg Visual Emoji and Label
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier = Modifier
                        .size(60.dp)
                        .background(egg.color.copy(alpha = 0.15f), CircleShape)
                        .border(1.dp, egg.color.copy(0.4f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(egg.emoji, fontSize = 28.sp)
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = egg.nameRu,
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "Множитель: x${egg.multiplier}",
                    color = Color(0xFF4ADE80),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = egg.descRu,
                    color = Color(0xFF94A3B8),
                    fontSize = 10.sp,
                    lineHeight = 13.sp,
                    textAlign = TextAlign.Center,
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Lower Action segment
            if (isActive) {
                Button(
                    onClick = {},
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(36.dp),
                    enabled = false
                ) {
                    Text("В ИГРЕ", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            } else if (isUnlocked) {
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(36.dp)
                ) {
                    Text("ВЫБРАТЬ", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            } else {
                Button(
                    onClick = onAction,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF4444)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth().height(36.dp)
                ) {
                    Text("${egg.cost} 🪙", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                }
            }
        }
    }
}

// ==========================================
// ONLINE MULTIPLAYER TAB
// ==========================================
@Composable
fun OnlineArenaTab(
    viewModel: GameViewModel,
    stats: GameStats
) {
    if (viewModel.duelActive) {
        ActiveDuelArenaScreen(viewModel)
    } else if (viewModel.matchmakingActive) {
        MatchmakingScreen(viewModel)
    } else {
        OnlineLobbyScreen(viewModel, stats)
    }
}

@Composable
fun OnlineLobbyScreen(viewModel: GameViewModel, stats: GameStats) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                "Онлайн Duel Арена ⚔️",
                color = Color.White,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Сразитесь с игроками со всего мира в сбросе яиц!",
                color = Color(0xFF94A3B8),
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Player Profile Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Color(0xFF10B981).copy(0.3f))
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(Color(0xFF10B981).copy(0.15f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("🇷🇺", fontSize = 24.sp)
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text("Игрок (Вы)", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("Сетевой статус: В сети 🟢", color = Color(0xFF10B981), fontSize = 11.sp)
                            }
                        }

                        Column(horizontalAlignment = Alignment.End) {
                            Text("Кубки 🏆", color = Color(0xFFEF4444), fontSize = 11.sp)
                            Text("${stats.trophies}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = Color(0xFF334155))
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Победы ⚔️", color = Color(0xFF94A3B8), fontSize = 11.sp)
                            Text("${stats.multiplayerWins}", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Баланс 🪙", color = Color(0xFF94A3B8), fontSize = 11.sp)
                            Text("${stats.coins}", color = Color(0xFFFFD700), fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Тек. яйцо 🥚", color = Color(0xFF94A3B8), fontSize = 11.sp)
                            val currentEgg = EggRegistry.getEggById(stats.currentEggId)
                            Text(currentEgg.emoji, fontSize = 16.sp)
                        }
                    }
                }
            }

            // Game Instructions Card
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFF151929)),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Правила Поединка:", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("• Продолжительность дуэли: 30 секунд\n" +
                            "• Цель: Разбить больше яиц, чем оппонент\n" +
                            "• Победитель уносит +25 Кубков 🏆 и гору монет!\n" +
                            "• Доступны смайлы для реального общения во время сброса!",
                        color = Color(0xFF94A3B8),
                        fontSize = 11.sp,
                        lineHeight = 16.sp
                    )
                }
            }
        }

        // Action button to start matchmaking
        Button(
            onClick = { viewModel.startOnlineMatchmaking() },
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .testTag("search_match_button"),
            shape = RoundedCornerShape(16.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.PlayArrow, contentDescription = "Play", tint = Color.White)
                Spacer(modifier = Modifier.width(8.dp))
                Text("ВЫЙТИ НА АРЕНУ ПОЕДИНКОВ", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            }
        }
    }
}

@Composable
fun MatchmakingScreen(viewModel: GameViewModel) {
    val infiniteTransition = rememberInfiniteTransition()
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Glowing spinning search orb
        Box(
            modifier = Modifier
                .size(160.dp)
                .drawBehind {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color(0xFF10B981),
                                Color(0xFF6366F1),
                                Color(0xFFFF5722),
                                Color(0xFF10B981)
                            )
                        ),
                        alpha = 0.8f
                    )
                }
                .padding(10.dp)
                .background(Color(0xFF090D1A), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                "🥚",
                fontSize = 54.sp,
                modifier = Modifier.drawBehind {
                    // draw glowing ring rotation shadow
                }
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "ГЛОБАЛЬНЫЙ МАТЧМЕЙКИНГ",
            color = Color.White,
            fontWeight = FontWeight.Black,
            fontSize = 20.sp,
            letterSpacing = 1.sp
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = viewModel.searchStatusText,
            color = Color(0xFF94A3B8),
            fontSize = 14.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.height(48.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Linear Progress
        LinearProgressIndicator(
            progress = { viewModel.matchmakingProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .testTag("matchmake_progress"),
            color = Color(0xFF10B981),
            trackColor = Color(0xFF1E293B)
        )

        Spacer(modifier = Modifier.height(48.dp))

        TextButton(
            onClick = { viewModel.resetMatchmaking() },
            modifier = Modifier.testTag("cancel_matchmaking")
        ) {
            Text("Отменить поиск", color = Color(0xFFEF4444), fontWeight = FontWeight.Bold, fontSize = 16.sp)
        }
    }
}

@Composable
fun ActiveDuelArenaScreen(viewModel: GameViewModel) {
    val opponent = viewModel.opponentFound ?: return
    val currentEgg = EggRegistry.getEggById(viewModel.uiState.collectAsStateWithLifecycle().value.currentEggId)

    // Layout configuration: vertical split skyscrapers
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top score stats header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // Player stats
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("🇷🇺", fontSize = 20.sp)
                Spacer(modifier = Modifier.width(4.dp))
                Column {
                    Text("Вы", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text("${viewModel.duelPlayerScore} 🥚", color = Color(0xFF6366F1), fontWeight = FontWeight.Black, fontSize = 16.sp)
                }
            }

            // Duel Clock timer
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEF4444)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(
                    text = "${viewModel.duelTimeRemaining}с",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                )
            }

            // Opponent stats
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.End) {
                    Text(opponent.name, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                    Text("${viewModel.duelOpponentScore} 🥚", color = Color(0xFFFF5722), fontWeight = FontWeight.Black, fontSize = 16.sp)
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text(opponent.countryFlag, fontSize = 20.sp)
            }
        }

        // Active Arena Buildings Drawing Segment
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .border(2.dp, Color(0xFF334155), RoundedCornerShape(20.dp))
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color(0xFF0F172A), Color(0xFF1E293B))
                    )
                )
        ) {
            // Left skyscraper (Player)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .border(1.dp, Color(0xFF6366F1).copy(0.2f))
            ) {
                Canvas(
                    modifier = Modifier.fillMaxSize()
                ) {
                    drawSkyscraperCanvas(
                        isOpponent = false,
                        maxFloor = 60, // locked for arena standardization
                        drops = viewModel.activePlayerDrops,
                        particles = viewModel.activeParticles
                    )
                }
                Text(
                    "ВАШ НЕБОСКРЕБ",
                    color = Color(0xFF6366F1).copy(0.8f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                )
            }

            // Right skyscraper (Opponent)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .border(1.dp, Color(0xFFFF5722).copy(0.2f))
            ) {
                Canvas(
                    modifier = Modifier.fillMaxSize()
                ) {
                    drawSkyscraperCanvas(
                        isOpponent = true,
                        maxFloor = 60,
                        drops = viewModel.activeOpponentDrops,
                        particles = viewModel.activeParticles
                    )
                }
                Text(
                    "НЕБОСКРЕБ СОПЕРНИКА",
                    color = Color(0xFFFF5722).copy(0.8f),
                    fontWeight = FontWeight.Bold,
                    fontSize = 9.sp,
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(8.dp)
                )
            }
        }

        // Floating speech / Chat logs bubble row
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .height(60.dp)
                .padding(vertical = 4.dp),
            reverseLayout = true
        ) {
            items(viewModel.duelChatLog.reversed()) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = if (msg.isMe) Arrangement.End else Arrangement.Start
                ) {
                    Text(
                        text = "${msg.sender}: ${msg.text}",
                        color = if (msg.isMe) Color(0xFF818CF8) else Color(0xFFFCA5A5),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier
                            .background(Color(0xFF1E293B), RoundedCornerShape(8.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }

        // Quick chat buttons row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            viewModel.chatPhrases.forEach { phrase ->
                Button(
                    onClick = { viewModel.sendQuickChat(phrase) },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF151929)),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.height(28.dp)
                ) {
                    Text(phrase, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Big Main Arena Drop Trigger Button
        Button(
            onClick = { viewModel.dropEgg() },
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .testTag("duel_arena_drop_button"),
            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF10B981)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("СБРОСИТЬ ЯЙЦО! 🍳", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }

        // Result Dialog overlaid on screen when finished
        if (viewModel.duelFinished) {
            Dialog(onDismissRequest = { viewModel.exitDuelArena() }) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
                    shape = RoundedCornerShape(24.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .testTag("duel_result_dialog")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "ПОЕДИНОК ЗАВЕРШЕН",
                            color = Color(0xFF94A3B8),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        Text(
                            text = viewModel.duelWinnerName,
                            color = if (viewModel.duelWinnerName.contains("ВЫ")) Color(0xFF10B981) else Color(0xFFFF5722),
                            fontSize = 24.sp,
                            fontWeight = FontWeight.Black,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = "Счет: ${viewModel.duelPlayerScore} - ${viewModel.duelOpponentScore}",
                            fontSize = 18.sp,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Награда:", color = Color(0xFF94A3B8), fontSize = 11.sp)
                                Text("+${viewModel.duelEarnedCoins} 🪙", color = Color(0xFFFFD700), fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("Кубки:", color = Color(0xFF94A3B8), fontSize = 11.sp)
                                Text("${if (viewModel.duelEarnedTrophies >= 20) "+" else "-"}${viewModel.duelEarnedTrophies} 🏆", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 18.sp)
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Button(
                            onClick = { viewModel.exitDuelArena() },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth().testTag("exit_arena_button")
                        ) {
                            Text("ВЕРНУТЬСЯ В ЛОББИ", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}

// ==========================================
// TROPHIES, TASKS & LEADERBOARD TAB
// ==========================================
@Composable
fun TrophiesAndTasksTab(
    viewModel: GameViewModel,
    stats: GameStats,
    onShowMessage: (String) -> Unit
) {
    var subTab by remember { mutableStateOf(0) } // 0 = Leaderboard, 1 = Achievements, 2 = Daily Bonus

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // Tab Segment Control
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF151929), RoundedCornerShape(12.dp))
                .padding(4.dp)
        ) {
            val tabs = listOf("🏆 Таблица", "🎯 Задания", "🎁 Подарок")
            tabs.forEachIndexed { index, title ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (subTab == index) Color(0xFF334155) else Color.Transparent)
                        .clickable { subTab = index }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = title,
                        color = if (subTab == index) Color.White else Color(0xFF94A3B8),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (subTab) {
            0 -> GlobalLeaderboardView(viewModel)
            1 -> AchievementsView(stats)
            2 -> DailyBonusView(viewModel, onShowMessage)
        }
    }
}

@Composable
fun GlobalLeaderboardView(viewModel: GameViewModel) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Глобальные Чемпионы 🏆",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
        Text(
            text = "Рейтинг лучших по количеству кубков дуэлей",
            color = Color(0xFF94A3B8),
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .testTag("leaderboard_list"),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(viewModel.leaderboardList) { user ->
                val bg = if (user.isMe) Color(0xFF10B981).copy(0.15f) else Color(0xFF1E293B)
                val border = if (user.isMe) BorderStroke(1.5.dp, Color(0xFF10B981)) else null

                Card(
                    colors = CardDefaults.cardColors(containerColor = bg),
                    shape = RoundedCornerShape(12.dp),
                    border = border,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            // Rank number
                            Text(
                                text = "#${user.rank}",
                                color = when (user.rank) {
                                    1 -> Color(0xFFFFD700)
                                    2 -> Color(0xFFC0C0C0)
                                    3 -> Color(0xFFCD7F32)
                                    else -> Color(0xFF94A3B8)
                                },
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(32.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(user.countryFlag, fontSize = 20.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                user.name,
                                color = Color.White,
                                fontWeight = if (user.isMe) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 14.sp
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                "${user.trophies}",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("🏆", fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun AchievementsView(stats: GameStats) {
    Column(modifier = Modifier.fillMaxSize()) {
        Text(
            text = "Награды и задачи",
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
        Text(
            text = "Выполняйте условия для автоматического начисления монет!",
            color = Color(0xFF94A3B8),
            fontSize = 12.sp
        )

        Spacer(modifier = Modifier.height(12.dp))

        LazyColumn(
            modifier = Modifier.weight(1f).testTag("achievements_list"),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(AchievementRegistry.achievements) { ach ->
                val isUnlocked = stats.isAchievementUnlocked(ach.id)
                val cardBg = if (isUnlocked) Color(0xFF1E293B) else Color(0xFF151929).copy(alpha = 0.5f)

                Card(
                    colors = CardDefaults.cardColors(containerColor = cardBg),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isUnlocked) Color(0xFF10B981).copy(0.3f) else Color(0xFF334155).copy(0.3f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .background(
                                        if (isUnlocked) Color(0xFF10B981).copy(0.1f) else Color(0xFF475569).copy(0.1f),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(ach.badgeEmoji, fontSize = 20.sp)
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = ach.titleRu,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = ach.descRu,
                                    color = Color(0xFF94A3B8),
                                    fontSize = 11.sp,
                                    lineHeight = 14.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.width(8.dp))

                        // Status Badge
                        if (isUnlocked) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text("ВЫПОЛНЕНО", color = Color(0xFF10B981), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                Text("+${ach.rewardCoins} 🪙", color = Color(0xFFFFD700), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        } else {
                            Column(horizontalAlignment = Alignment.End) {
                                Text("В ПРОЦЕССЕ", color = Color(0xFF94A3B8), fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                Text("+${ach.rewardCoins} 🪙", color = Color(0xFFFFD700).copy(0.6f), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DailyBonusView(viewModel: GameViewModel, onShowMessage: (String) -> Unit) {
    var cooldownText by remember { mutableStateOf("") }

    // Live update of daily countdown timer
    LaunchedEffect(Unit) {
        while (true) {
            val stats = viewModel.uiState.value
            val lastClaim = stats.lastDailyBonusClaimed
            val now = System.currentTimeMillis()
            val cooldown = 86400000L
            val elapsed = now - lastClaim

            if (elapsed >= cooldown) {
                cooldownText = "ГОТОВ К КЛЕЙМУ! 🎉"
            } else {
                val diffMs = cooldown - elapsed
                val hours = diffMs / (1000 * 60 * 60)
                val minutes = (diffMs % (1000 * 60 * 60)) / (1000 * 60)
                val seconds = (diffMs % (1000 * 60)) / 1000
                cooldownText = String.format("%02dч %02dм %02dс", hours, minutes, seconds)
            }
            delay(1000)
        }
    }

    Column(
        modifier = Modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B)),
            shape = RoundedCornerShape(24.dp),
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            border = BorderStroke(1.dp, Color(0xFFFFD700).copy(0.2f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("ЕЖЕДНЕВНЫЙ ПОДАРОК 🎁", fontWeight = FontWeight.Black, color = Color.White, fontSize = 20.sp)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Каждые 24 часа заходите получить ценный набор монет бесплатно!",
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Giant interactive animated Box element
                Box(
                    modifier = Modifier
                        .size(120.dp)
                        .background(Color(0xFF151929), CircleShape)
                        .border(2.dp, Color(0xFFFFD700), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (cooldownText.contains("ГОТОВ")) "🎁" else "🔒",
                        fontSize = 54.sp
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Таймер получения:",
                    color = Color(0xFF64748B),
                    fontSize = 12.sp
                )
                Text(
                    text = cooldownText,
                    color = if (cooldownText.contains("ГОТОВ")) Color(0xFF10B981) else Color(0xFFFF5722),
                    fontWeight = FontWeight.Bold,
                    fontSize = 20.sp,
                    modifier = Modifier.padding(top = 4.dp).testTag("daily_bonus_cooldown")
                )

                Spacer(modifier = Modifier.height(28.dp))

                // Claim Button
                Button(
                    onClick = {
                        viewModel.tryClaimDailyBonus(
                            onSuccess = { reward ->
                                onShowMessage("Вы получили ежедневный бонус: +$reward монет! 🪙")
                            },
                            onNextClaimTimeReady = { info ->
                                onShowMessage(info)
                            }
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("claim_daily_bonus_button"),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFD700)),
                    shape = RoundedCornerShape(12.dp),
                    enabled = cooldownText.contains("ГОТОВ")
                ) {
                    Text(
                        "ОТКРЫТЬ КОРОБКУ",
                        color = Color.Black,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Cheat panel helper to make debugging of reward Claim easy for players
        TextButton(
            onClick = {
                viewModel.debugResetDailyCooldown()
                onShowMessage("Таймер подарка успешно сброшен (Режим отладки)!")
            },
            modifier = Modifier.testTag("cheat_reset_button")
        ) {
            Icon(Icons.Default.Refresh, contentDescription = "Cheat", tint = Color(0xFF64748B).copy(0.7f))
            Spacer(modifier = Modifier.width(4.dp))
            Text("СБРОСИТЬ ТАЙМЕР ПОДАРКА (ДЛЯ ТЕСТА)", color = Color(0xFF64748B).copy(0.7f), fontSize = 11.sp)
        }
    }
}
