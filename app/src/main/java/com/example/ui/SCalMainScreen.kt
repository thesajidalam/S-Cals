package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.LocalIndication
import com.example.data.SCalSettings
import com.example.data.CalculationHistory
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.SoundSynthesizer
import com.example.haptic.SCalHapticFeedback
import kotlinx.coroutines.launch
import kotlin.math.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SCalMainScreen(viewModel: SCalViewModel) {
    val expression by viewModel.expression.collectAsState()
    val result by viewModel.result.collectAsState()
    val settings by viewModel.settings.collectAsState()
    val hasError by viewModel.hasError.collectAsState()
    val historyList by viewModel.historyFlow.collectAsState(initial = emptyList())

    val palette = remember(settings.theme) { UIThemeHelper.getPalette(settings.theme) }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    var showSettings by remember { mutableStateOf(false) }
    var showHistory by remember { mutableStateOf(false) }

    // Interactive animated overlay for errors
    val errorFlashAlpha by animateFloatAsState(
        targetValue = if (hasError) 0.5f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(500, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "error_flash"
    )

    // Dynamic duration depending on user choice of Speed Spec
    val animationDuration = remember(settings.animationSpeed) {
        when (settings.animationSpeed) {
            "Fast Synth" -> 150
            "Fluid Spring" -> 300
            "Cinematic" -> 600
            else -> 0
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        contentWindowInsets = WindowInsets.safeDrawing
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            // Live Interactive Animated Background
            SCalBackground(backgroundStyle = settings.background, palette = palette)

            // Red glow flash on mathematical syntax errors
            if (hasError) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Red.copy(alpha = errorFlashAlpha * 0.15f))
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // TOP BAR: Navigation, Settings, Security Encryption badge
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Title Logo
                    Column {
                        Text(
                            text = "S-CALS",
                            style = UIThemeHelper.getTextStyle(settings.font, 20, palette).copy(
                                fontWeight = FontWeight.Black,
                                color = palette.primary
                            )
                        )
                        Text(
                            text = "EXTREME V25",
                            fontSize = 8.sp,
                            fontWeight = FontWeight.Bold,
                            color = palette.accent,
                            letterSpacing = 2.sp
                        )
                    }

                    // Secure local encryption indicators & control icons
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // AES 256 Lock Badge
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(palette.surface)
                                .border(1.dp, palette.gridBorder, RoundedCornerShape(20.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Lock,
                                contentDescription = "AES-256 Secured",
                                tint = palette.primary,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "AES-256 SECURED",
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.textPrimary,
                                letterSpacing = 0.5.sp
                            )
                        }

                        // History trigger
                        IconButton(
                            onClick = {
                                SoundSynthesizer.playSound(settings.soundProfile)
                                SCalHapticFeedback.performHaptic(context, settings.haptic)
                                showHistory = true
                            },
                            modifier = Modifier
                                .scale(0.9f)
                                .clip(CircleShape)
                                .background(palette.surface)
                                .border(1.dp, palette.gridBorder, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.History,
                                contentDescription = "Calculations History",
                                tint = palette.primary
                            )
                        }

                        // Configurations Control panel toggle
                        IconButton(
                            onClick = {
                                SoundSynthesizer.playSound(settings.soundProfile)
                                SCalHapticFeedback.performHaptic(context, settings.haptic)
                                showSettings = true
                            },
                            modifier = Modifier
                                .scale(0.9f)
                                .clip(CircleShape)
                                .background(palette.surface)
                                .border(1.dp, palette.gridBorder, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Settings,
                                contentDescription = "Settings Configuration",
                                tint = palette.primary
                            )
                        }
                    }
                }

                // SCREEN DISPLAY
                SCalDisplay(
                    expression = expression,
                    result = result,
                    settings = settings,
                    palette = palette,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(vertical = 16.dp)
                )

                // KEYPAD AREA: Animated switching based on selected layout
                AnimatedContent(
                    targetState = settings.layout,
                    transitionSpec = {
                        if (animationDuration > 0) {
                            (slideInVertically(animationSpec = tween(animationDuration)) { it } + fadeIn(animationSpec = tween(animationDuration))) togetherWith
                                    (slideOutVertically(animationSpec = tween(animationDuration)) { -it } + fadeOut(animationSpec = tween(animationDuration)))
                        } else {
                            ContentTransform(EnterTransition.None, ExitTransition.None)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp),
                    label = "layout_switcher"
                ) { layoutStyle ->
                    when (layoutStyle) {
                        "Standard Grid" -> StandardGridKeyboard(viewModel, settings, palette)
                        "Sci-Fi HUD" -> SciFiHUDKeyboard(viewModel, settings, palette)
                        "Radial Wheel" -> RadialWheelKeyboard(viewModel, settings, palette)
                        "Gesture Split" -> GestureSplitKeyboard(viewModel, settings, palette)
                        else -> StandardGridKeyboard(viewModel, settings, palette)
                    }
                }

                // SUBTLE BRAND CREDITS BOTTOM STRIP
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "S-Cals © 2026 | @thesajidalam",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = palette.textSecondary.copy(alpha = 0.5f),
                        letterSpacing = 1.sp
                    )
                }
            }

            // MODAL SETTINGSDRAWER OVERLAY
            if (showSettings) {
                SettingsDrawer(
                    viewModel = viewModel,
                    settings = settings,
                    palette = palette,
                    onClose = { showSettings = false }
                )
            }

            // MODAL HISTORYDRAWER OVERLAY
            if (showHistory) {
                HistoryDrawer(
                    historyList = historyList,
                    palette = palette,
                    settings = settings,
                    onResultSelect = { selectedExpression ->
                        viewModel.handleInput("AC")
                        repeat(selectedExpression.length) { index ->
                            viewModel.handleInput(selectedExpression[index].toString())
                        }
                        showHistory = false
                    },
                    onClearAll = {
                        viewModel.clearAllHistory()
                    },
                    onClose = { showHistory = false }
                )
            }
        }
    }
}

@Composable
fun SCalDisplay(
    expression: String,
    result: String,
    settings: SCalSettings,
    palette: ColorPalette,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "cursor_blink")
    val cursorAlpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(400, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "cursor"
    )

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(24.dp))
            .background(palette.surface)
            .border(1.5.dp, palette.gridBorder, RoundedCornerShape(24.dp))
            .padding(24.dp)
            .drawBehind {
                // Cyber HUD aesthetic border accents
                val lineSize = 25f
                // Top-Left corner accent
                drawRect(
                    color = palette.primary,
                    topLeft = Offset(0f, 0f),
                    size = Size(lineSize, 6f)
                )
                drawRect(
                    color = palette.primary,
                    topLeft = Offset(0f, 0f),
                    size = Size(6f, lineSize)
                )
                // Bottom-Right corner accent
                drawRect(
                    color = palette.primary,
                    topLeft = Offset(size.width - lineSize, size.height - 6f),
                    size = Size(lineSize, 6f)
                )
                drawRect(
                    color = palette.primary,
                    topLeft = Offset(size.width - 6f, size.height - lineSize),
                    size = Size(6f, lineSize)
                )
            }
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.End
        ) {
            // Security badge string
            Text(
                text = "CPU LOCAL MATRIX V25 // ACTIVE",
                fontSize = 8.sp,
                color = palette.primary.copy(alpha = 0.4f),
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.5.sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Left
            )

            // Calculation inputs input row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = expression.ifEmpty { "0" },
                    style = UIThemeHelper.getTextStyle(settings.font, 28, palette).copy(
                        color = palette.textPrimary,
                        lineHeight = 34.sp
                    ),
                    modifier = Modifier.testTag("expression_field"),
                    textAlign = TextAlign.Right
                )
                // Animated glowing tech cursor
                Box(
                    modifier = Modifier
                        .padding(start = 4.dp)
                        .width(3.dp)
                        .height(28.dp)
                        .background(palette.primary.copy(alpha = cursorAlpha))
                )
            }

            // Calculation result row
            Column(
                horizontalAlignment = Alignment.End,
                modifier = Modifier.fillMaxWidth()
            ) {
                Divider(
                    color = palette.gridBorder.copy(alpha = 0.3f),
                    thickness = 1.dp,
                    modifier = Modifier.padding(bottom = 8.dp)
                )
                Text(
                    text = result.ifEmpty { "S-CALS" },
                    style = UIThemeHelper.getTextStyle(settings.font, 38, palette).copy(
                        color = if (result.isNotEmpty()) palette.accent else palette.primary.copy(alpha = 0.45f),
                        fontWeight = FontWeight.Black
                    ),
                    modifier = Modifier.testTag("result_field"),
                    textAlign = TextAlign.Right
                )
            }
        }
    }
}

// PREMIUM BUTTON COMPOSABLE WITH FLUID PHYSICS ACTIONS AND STYLING TACTILITY
@Composable
fun SCalButton(
    text: String,
    style: String,
    buttonStyle: String, // Neon Glow, Isometric 3D, Cyber Neon Outline, Liquid Pill
    palette: ColorPalette,
    fontName: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    // 1. Fluid press animations for physics simulation
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.88f else 1.0f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "btn_scale"
    )

    // 2. Button colors based on type
    val containerColor = when (style) {
        "operator" -> palette.btnOperator
        "result" -> palette.btnResult
        else -> palette.btnNormal
    }

    val contentColor = when (style) {
        "result" -> palette.textPrimary
        "operator" -> palette.accent
        else -> palette.primary
    }

    // Dynamic shapes
    val shape = when (buttonStyle) {
        "Liquid Pill" -> RoundedCornerShape(28.dp)
        "Isometric 3D" -> RoundedCornerShape(12.dp)
        else -> RoundedCornerShape(16.dp)
    }

    Box(
        modifier = modifier
            .padding(4.dp)
            .scale(scale)
            .clip(shape)
            .background(
                if (buttonStyle == "Cyber Neon Outline") Color.Transparent else containerColor
            )
            .clickable(
                interactionSource = interactionSource,
                indication = LocalIndication.current,
                onClick = onClick
            )
            .border(
                width = if (buttonStyle == "Cyber Neon Outline") 2.dp else 1.dp,
                color = if (isPressed) palette.primary else palette.gridBorder,
                shape = shape
            )
            .padding(vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        // Futuristic Glow effects behind neon buttons
        if (buttonStyle == "Neon Glow" && style == "result") {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawRoundRect(
                    color = palette.glowColor.copy(alpha = 0.3f),
                    size = size,
                    cornerRadius = CornerRadius(16f, 16f)
                )
            }
        }

        Text(
            text = text,
            style = UIThemeHelper.getTextStyle(fontName, 20, palette).copy(
                fontWeight = FontWeight.Bold,
                color = contentColor
            ),
            textAlign = TextAlign.Center
        )
    }
}

// LAYOUT 1: STANDARD NEUMORPHIC MATRIX GRID
@Composable
fun StandardGridKeyboard(viewModel: SCalViewModel, settings: SCalSettings, palette: ColorPalette) {
    val keys = listOf(
        "AC", "(", ")", "÷",
        "7", "8", "9", "×",
        "4", "5", "6", "-",
        "1", "2", "3", "+",
        "DEL", "0", ".", "="
    )

    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(2.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        items(keys) { key ->
            val styleType = when {
                key == "=" -> "result"
                key in listOf("÷", "×", "-", "+", "AC", "DEL", "(", ")") -> "operator"
                else -> "normal"
            }
            SCalButton(
                text = key,
                style = styleType,
                buttonStyle = settings.buttonStyle,
                palette = palette,
                fontName = settings.font,
                onClick = { viewModel.handleInput(key) },
                modifier = Modifier.testTag("key_$key")
            )
        }
    }
}

// LAYOUT 2: SCI-FI SCIENTIFIC HUD COMPACT GRID
@Composable
fun SciFiHUDKeyboard(viewModel: SCalViewModel, settings: SCalSettings, palette: ColorPalette) {
    val keys = listOf(
        "sin", "cos", "tan", "AC",
        "sqrt", "^", "log", "DEL",
        "7", "8", "9", "÷",
        "4", "5", "6", "×",
        "1", "2", "3", "-",
        "π", "0", "=", "+"
    )

    LazyVerticalGrid(
        columns = GridCells.Fixed(4),
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(1.dp),
        horizontalArrangement = Arrangement.spacedBy(1.dp)
    ) {
        items(keys) { key ->
            val styleType = when {
                key == "=" -> "result"
                key in listOf("sin", "cos", "tan", "sqrt", "^", "log", "÷", "×", "-", "+", "AC", "DEL", "π") -> "operator"
                else -> "normal"
            }
            SCalButton(
                text = key,
                style = styleType,
                buttonStyle = settings.buttonStyle,
                palette = palette,
                fontName = settings.font,
                onClick = { viewModel.handleInput(key) },
                modifier = Modifier.testTag("key_$key")
            )
        }
    }
}

// LAYOUT 3: RADIAL COCKPIT GALAXY WHEEL LAYOUT
@Composable
fun RadialWheelKeyboard(viewModel: SCalViewModel, settings: SCalSettings, palette: ColorPalette) {
    // Wheel options positioned centrally surrounded by numbers on left/right wings
    Row(
        modifier = Modifier
            .fillMaxSize()
            .padding(4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left Wing Keypad: 1, 4, 7, . and AC, DEL
        Column(
            modifier = Modifier.weight(1.1f),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            val leftKeys = listOf("7", "4", "1", "AC", "DEL")
            leftKeys.forEach { key ->
                SCalButton(
                    text = key,
                    style = if (key in listOf("AC", "DEL")) "operator" else "normal",
                    buttonStyle = settings.buttonStyle,
                    palette = palette,
                    fontName = settings.font,
                    onClick = { viewModel.handleInput(key) },
                    modifier = Modifier.fillMaxWidth().testTag("radial_key_$key")
                )
            }
        }

        // Center Rotating Cyber Wheel core for Operators
        Box(
            modifier = Modifier
                .weight(1.8f)
                .aspectRatio(1f)
                .clip(CircleShape)
                .background(palette.surface)
                .border(2.dp, palette.gridBorder, CircleShape)
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            // Infinite revolving dial visual ring
            val transition = rememberInfiniteTransition(label = "dial_rot")
            val dialRotation by transition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(12000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "dial"
            )

            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = palette.accent.copy(alpha = 0.08f),
                    radius = size.width / 2f
                )
                // Draw rotating tick points
                val count = 24
                for (i in 0 until count) {
                    val angle = (i * 360f / count + dialRotation) * Math.PI / 180f
                    val outerStart = Offset(
                        (size.width / 2f + (size.width / 2f - 12f) * cos(angle)).toFloat(),
                        (size.height / 2f + (size.height / 2f - 12f) * sin(angle)).toFloat()
                    )
                    val outerEnd = Offset(
                        (size.width / 2f + (size.width / 2f - 2f) * cos(angle)).toFloat(),
                        (size.height / 2f + (size.height / 2f - 2f) * sin(angle)).toFloat()
                    )
                    drawLine(
                        color = palette.primary.copy(alpha = 0.35f),
                        start = outerStart,
                        end = outerEnd,
                        strokeWidth = 2f
                    )
                }
            }

            // Radial key placements
            Box(modifier = Modifier.fillMaxSize()) {
                // Top operator: +
                Box(modifier = Modifier.align(Alignment.TopCenter).padding(top = 10.dp)) {
                    SCalButton("+", "operator", settings.buttonStyle, palette, settings.font, { viewModel.handleInput("+") }, Modifier.size(52.dp))
                }
                // Right operator: -
                Box(modifier = Modifier.align(Alignment.CenterEnd).padding(end = 10.dp)) {
                    SCalButton("-", "operator", settings.buttonStyle, palette, settings.font, { viewModel.handleInput("-") }, Modifier.size(52.dp))
                }
                // Bottom operator: ×
                Box(modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 10.dp)) {
                    SCalButton("×", "operator", settings.buttonStyle, palette, settings.font, { viewModel.handleInput("×") }, Modifier.size(52.dp))
                }
                // Left operator: ÷
                Box(modifier = Modifier.align(Alignment.CenterStart).padding(start = 10.dp)) {
                    SCalButton("÷", "operator", settings.buttonStyle, palette, settings.font, { viewModel.handleInput("÷") }, Modifier.size(52.dp))
                }
                // Center core =
                Box(modifier = Modifier.align(Alignment.Center)) {
                    SCalButton("=", "result", "Liquid Pill", palette, settings.font, { viewModel.handleInput("=") }, Modifier.size(64.dp))
                }
            }
        }

        // Right Wing Keypad: 8, 9, 5, 6, 2, 3, 0
        Column(
            modifier = Modifier.weight(1.1f),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            val rightKeys = listOf("8", "9", "5", "6", "2", "3", "0")
            LazyVerticalGrid(
                columns = GridCells.Fixed(1),
                modifier = Modifier.fillMaxHeight(),
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                items(rightKeys) { key ->
                    SCalButton(
                        text = key,
                        style = "normal",
                        buttonStyle = settings.buttonStyle,
                        palette = palette,
                        fontName = settings.font,
                        onClick = { viewModel.handleInput(key) },
                        modifier = Modifier.fillMaxWidth().testTag("radial_key_$key")
                    )
                }
            }
        }
    }
}

// LAYOUT 4: MINIMAL SLATE GESTURE SPLIT KEYBOARD
// Users can utilize fluid touches and swipes to calculate math beautifully
@Composable
fun GestureSplitKeyboard(viewModel: SCalViewModel, settings: SCalSettings, palette: ColorPalette) {
    var gestureLog by remember { mutableStateOf("DETECTING KINETIC SWIPES") }
    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // High-fidelity touch sensor trackpad surface taking up top area
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(180.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(Brush.radialGradient(listOf(palette.surface, palette.background)))
                .border(2.dp, palette.accent.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragEnd = {
                            // Swipes trigger core calculation states
                            // Clear instructions
                        },
                        onDrag = { change, dragAmount ->
                            change.consume()
                            val threshold = 35f
                            if (abs(dragAmount.x) > threshold && abs(dragAmount.y) < threshold) {
                                if (dragAmount.x > 0) {
                                    gestureLog = "SWIPE RIGHT → COMPUTE (=)"
                                    viewModel.handleInput("=")
                                } else {
                                    gestureLog = "SWIPE LEFT → BACKSPACE"
                                    viewModel.handleInput("DEL")
                                }
                            } else if (abs(dragAmount.y) > threshold && abs(dragAmount.x) < threshold) {
                                if (dragAmount.y > 0) {
                                    gestureLog = "SWIPE DOWN → CLEAR ALL (AC)"
                                    viewModel.handleInput("AC")
                                } else {
                                    gestureLog = "SWIPE UP → ACTIVATE OPERATORS"
                                    viewModel.handleInput("+")
                                }
                            }
                        }
                    )
                },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.Gesture,
                    contentDescription = "Kinetic Gesture Control",
                    tint = palette.accent,
                    modifier = Modifier.size(38.dp)
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = gestureLog,
                    fontSize = 11.sp,
                    color = palette.textPrimary,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = "R: =  |  L: DEL  |  Dn: AC  |  Up: +",
                    fontSize = 9.sp,
                    color = palette.primary.copy(alpha = 0.6f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // Lower Wing: Quick numbers backup row keys
        val quickKeys = listOf("1", "2", "3", "4", "5", "6", "7", "8", "9", "0")
        LazyVerticalGrid(
            columns = GridCells.Fixed(5),
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .padding(top = 8.dp),
            verticalArrangement = Arrangement.SpaceEvenly
        ) {
            items(quickKeys) { num ->
                SCalButton(
                    text = num,
                    style = "normal",
                    buttonStyle = "Liquid Pill",
                    palette = palette,
                    fontName = settings.font,
                    onClick = { viewModel.handleInput(num) },
                    modifier = Modifier.testTag("gesture_key_$num")
                )
            }
        }
    }
}

// PREMIUM REACTIONARY BOTTOM SETTINGS DRAWER
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsDrawer(
    viewModel: SCalViewModel,
    settings: SCalSettings,
    palette: ColorPalette,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.75f))
            .clickable { onClose() },
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.85f)
                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .background(palette.background)
                .border(1.5.dp, palette.primary, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .clickable(enabled = false) {} // prevent closing on inner clicks
                .padding(24.dp)
        ) {
            // Header Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "SETTINGS MATRIX",
                    style = UIThemeHelper.getTextStyle(settings.font, 20, palette).copy(
                        color = palette.primary,
                        fontWeight = FontWeight.Black
                    )
                )
                IconButton(onClick = onClose) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close Settings",
                        tint = palette.primary
                    )
                }
            }

            Divider(color = palette.gridBorder, thickness = 1.dp, modifier = Modifier.padding(vertical = 12.dp))

            // Settings Fields List
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Feature 1: Keypad Layout
                item {
                    SettingsSelectorBlock(
                        title = "KEYPAD SYSTEM LAYOUT",
                        current = settings.layout,
                        options = listOf("Standard Grid", "Sci-Fi HUD", "Radial Wheel", "Gesture Split"),
                        palette = palette,
                        onSelected = { viewModel.updateSetting("layout", it) }
                    )
                }

                // Feature 2: Themes Palette
                item {
                    SettingsSelectorBlock(
                        title = "CYBERNETIC MATRIX THEME",
                        current = settings.theme,
                        options = listOf("Cyber Neon", "Liquid Glass", "Tesla Minimal", "Iron Man HUD", "Cosmic Slate"),
                        palette = palette,
                        onSelected = { viewModel.updateSetting("theme", it) }
                    )
                }

                // Feature 3: Live Custom Backgrounds
                item {
                    SettingsSelectorBlock(
                        title = "HIGH-TECH LIVE BACKGROUND",
                        current = settings.background,
                        options = listOf("Kinetic Wave", "Aurora Flow", "Cosmic Dust", "Obsidian Carbon"),
                        palette = palette,
                        onSelected = { viewModel.updateSetting("background", it) }
                    )
                }

                // Feature 4: Buttons Styling
                item {
                    SettingsSelectorBlock(
                        title = "BUTTON TACTILE GEOMETRY",
                        current = settings.buttonStyle,
                        options = listOf("Neon Glow", "Isometric 3D", "Cyber Neon Outline", "Liquid Pill"),
                        palette = palette,
                        onSelected = { viewModel.updateSetting("buttonStyle", it) }
                    )
                }

                // Feature 5: Cybernetic Fonts
                item {
                    SettingsSelectorBlock(
                        title = "GLYPH TYPOGRAPHY FONT",
                        current = settings.font,
                        options = listOf("Space Grotesk", "JetBrains Mono", "Cyberpunk", "Futuristic", "Tech HUD", "Rounded"),
                        palette = palette,
                        onSelected = { viewModel.updateSetting("font", it) }
                    )
                }

                // Feature 6: Sound Effects
                item {
                    SettingsSelectorBlock(
                        title = "COSMIC SOUND REVERB PROFILE",
                        current = settings.soundProfile,
                        options = listOf("Cyber Click", "Mechanic Tap", "Fluid Synth Pop", "None"),
                        palette = palette,
                        onSelected = { viewModel.updateSetting("soundProfile", it) }
                    )
                }

                // Feature 7: Advanced Haptics intensity
                item {
                    SettingsSelectorBlock(
                        title = "PHYSICS HAPTIC INTENSITY",
                        current = settings.haptic,
                        options = listOf("Light", "Medium", "Heavy", "Cyber Impulse", "None"),
                        palette = palette,
                        onSelected = { viewModel.updateSetting("haptic", it) }
                    )
                }

                // Feature 8: Speed transitions
                item {
                    SettingsSelectorBlock(
                        title = "TRANSITION RESPONSE SPEED",
                        current = settings.animationSpeed,
                        options = listOf("Fast Synth", "Fluid Spring", "Cinematic", "Instant"),
                        palette = palette,
                        onSelected = { viewModel.updateSetting("animationSpeed", it) }
                    )
                }

                // CREDITS & SUPPORT CONTACT WINDOW (CRITICAL EXPLICIT REQUIREMENT)
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .background(palette.surface)
                            .border(1.5.dp, palette.gridBorder, RoundedCornerShape(16.dp))
                            .padding(16.dp)
                    ) {
                        Column {
                            Text(
                                text = "CORE TEAM & INQUIRIES",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = palette.primary,
                                letterSpacing = 1.sp,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            Text(
                                text = "App Concept & Original Design:\nSajid Alam (@thesajidalam)",
                                fontSize = 12.sp,
                                color = palette.textPrimary,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(bottom = 6.dp)
                            )
                            Text(
                                text = "Developer Contact & Technical Queries:\nsajidalamhere@gmail.com",
                                fontSize = 11.sp,
                                color = palette.accent,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsSelectorBlock(
    title: String,
    current: String,
    options: List<String>,
    palette: ColorPalette,
    onSelected: (String) -> Unit
) {
    Column {
        Text(
            text = title,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = palette.accent,
            letterSpacing = 1.sp,
            modifier = Modifier.padding(bottom = 8.dp)
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            maxItemsInEachRow = 3
        ) {
            options.forEach { option ->
                val selected = option == current
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(if (selected) palette.primary else palette.surface)
                        .border(
                            1.dp,
                            if (selected) palette.primary else palette.gridBorder,
                            RoundedCornerShape(20.dp)
                        )
                        .clickable { onSelected(option) }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = option.uppercase(),
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) palette.background else palette.textPrimary
                    )
                }
            }
        }
    }
}

// AES HISTORY SECURED DRAWER WINDOW
@Composable
fun HistoryDrawer(
    historyList: List<com.example.data.CalculationHistory>,
    palette: ColorPalette,
    settings: SCalSettings,
    onResultSelect: (String) -> Unit,
    onClearAll: () -> Unit,
    onClose: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.75f))
            .clickable { onClose() },
        contentAlignment = Alignment.BottomCenter
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.75f)
                .clip(RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .background(palette.background)
                .border(1.5.dp, palette.accent, RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp))
                .clickable(enabled = false) {}
                .padding(24.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "SECURE HISTORY LOG",
                        style = UIThemeHelper.getTextStyle(settings.font, 18, palette).copy(
                            color = palette.accent,
                            fontWeight = FontWeight.Black
                        )
                    )
                    Text(
                        text = "ENCRYPTED VOLATILE REGISTER",
                        fontSize = 8.sp,
                        color = palette.textSecondary.copy(alpha = 0.6f),
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp
                    )
                }
                Row {
                    IconButton(onClick = onClearAll) {
                        Icon(
                            imageVector = Icons.Default.DeleteForever,
                            contentDescription = "Clear History",
                            tint = Color.Red
                        )
                    }
                    IconButton(onClick = onClose) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close History",
                            tint = palette.accent
                        )
                    }
                }
            }

            Divider(color = palette.gridBorder, thickness = 1.dp, modifier = Modifier.padding(vertical = 12.dp))

            if (historyList.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "NO ENCRYPTED CALC DATA",
                        fontSize = 11.sp,
                        color = palette.textSecondary,
                        fontWeight = FontWeight.Bold
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(historyList) { item ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(palette.surface)
                                .border(1.dp, palette.gridBorder, RoundedCornerShape(16.dp))
                                .clickable { onResultSelect(item.expression) }
                                .padding(14.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = item.expression,
                                        style = UIThemeHelper.getTextStyle(settings.font, 14, palette).copy(
                                            color = palette.textPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Icon(
                                        imageVector = Icons.Default.ArrowRight,
                                        contentDescription = "Restore Formula",
                                        tint = palette.primary
                                    )
                                }
                                Text(
                                    text = "= ${item.result}",
                                    style = UIThemeHelper.getTextStyle(settings.font, 18, palette).copy(
                                        color = palette.accent,
                                        fontWeight = FontWeight.Black
                                    ),
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
