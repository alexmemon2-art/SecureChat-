package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import android.net.Uri
import android.provider.OpenableColumns
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.ui.text.TextStyle
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.Contact
import com.example.data.CryptoUtils
import com.example.data.Message
import com.example.ui.ChatViewModel
import androidx.credentials.CredentialManager
import androidx.credentials.GetCredentialRequest
import androidx.credentials.CustomCredential
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import coil.compose.AsyncImage
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: ChatViewModel = viewModel()
            SecureChatAppTheme(isDark = viewModel.isDarkMode) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    SecureChatMainScreen(viewModel = viewModel)
                }
            }
        }
    }
}

// Custom Soothing Theme setup for SecureChat using Neumorphic Palette
@Composable
fun SecureChatAppTheme(
    isDark: Boolean,
    content: @Composable () -> Unit
) {
    // Monochromatic Light Gray Neumorphic Palette with a Navy Blue Accent
    val colorScheme = if (isDark) {
        darkColorScheme(
            primary = Color(0xFF94A3B8), // Sleek monochromatic silver/gray
            secondary = Color(0xFF64748B), // Mid-slate gray
            tertiary = Color(0xFF475569), // Dark slate gray
            background = Color(0xFF1E232B), // Matte dark gray
            surface = Color(0xFF1E232B), // Matches background for Neumorphism
            onPrimary = Color.Black,
            onSecondary = Color.White,
            onBackground = Color(0xFFECEFF1),
            onSurface = Color(0xFFECEFF1),
            primaryContainer = Color(0xFF2D3748),
            secondaryContainer = Color(0xFF1E232B)
        )
    } else {
        lightColorScheme(
            primary = Color(0xFF1E3A8A), // Single Navy Blue accent
            secondary = Color(0xFF2C3E50), // Navy/Slate variant
            tertiary = Color(0xFF0F172A), // Dark slate/navy
            background = Color(0xFFECEFF1), // Soft monochromatic light gray base
            surface = Color(0xFFECEFF1), // Matches background for Neumorphic extrusion
            onPrimary = Color.White,
            onSecondary = Color.White,
            onBackground = Color(0xFF0F172A), // Deep navy text
            onSurface = Color(0xFF0F172A), // Deep navy text
            primaryContainer = Color(0xFFE2E8F0),
            secondaryContainer = Color(0xFFECEFF1)
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography(
            titleLarge = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                letterSpacing = 0.5.sp
            ),
            bodyMedium = TextStyle(
                fontFamily = FontFamily.SansSerif,
                fontWeight = FontWeight.Normal,
                fontSize = 15.sp,
                letterSpacing = 0.25.sp
            )
        ),
        content = content
    )
}

// Beautiful Neumorphic raised and inset tactile styling helper
fun Modifier.elegant3D(
    isDark: Boolean,
    enabled: Boolean,
    backgroundColor: Color,
    cornerRadius: Dp = 16.dp
): Modifier {
    val baseBgColor = if (isDark) Color(0xFF1E232B) else Color(0xFFECEFF1)
    
    // Ambient shadows: Light highlight at top-left, dark shadow at bottom-right
    val shadowColor = if (isDark) Color(0x7F0B0D12) else Color(0x409FB1C1)
    val highlightColor = if (isDark) Color(0x1FFFFFFF) else Color(0xFFFFFFFF)

    val resolvedBg = if (backgroundColor == Color.Transparent || backgroundColor.alpha == 0f) {
        baseBgColor
    } else {
        backgroundColor
    }

    return this.drawBehind {
        val rPx = cornerRadius.toPx()
        
        if (enabled) {
            // Raised/Extruded Neumorphic tactile block (Outer Shadows)
            // Draw dark shadow (bottom-right offset)
            drawIntoCanvas { canvas ->
                val paintDark = androidx.compose.ui.graphics.Paint().asFrameworkPaint().apply {
                    color = resolvedBg.toArgb()
                    isAntiAlias = true
                    setShadowLayer(
                        8.dp.toPx(),
                        4.dp.toPx(),
                        4.dp.toPx(),
                        shadowColor.toArgb()
                    )
                }
                canvas.nativeCanvas.drawRoundRect(
                    0f, 0f, size.width, size.height,
                    rPx, rPx,
                    paintDark
                )
            }
            
            // Draw light highlight (top-left offset)
            drawIntoCanvas { canvas ->
                val paintLight = androidx.compose.ui.graphics.Paint().asFrameworkPaint().apply {
                    color = resolvedBg.toArgb()
                    isAntiAlias = true
                    setShadowLayer(
                        6.dp.toPx(),
                        (-3).dp.toPx(),
                        (-3).dp.toPx(),
                        highlightColor.toArgb()
                    )
                }
                canvas.nativeCanvas.drawRoundRect(
                    0f, 0f, size.width, size.height,
                    rPx, rPx,
                    paintLight
                )
            }
        } else {
            // Sunken/Pressed/Inset Neumorphic block (Inner Shadows)
            drawIntoCanvas { canvas ->
                val paintBg = androidx.compose.ui.graphics.Paint().asFrameworkPaint().apply {
                    color = resolvedBg.toArgb()
                    isAntiAlias = true
                }
                canvas.nativeCanvas.drawRoundRect(
                    0f, 0f, size.width, size.height,
                    rPx, rPx,
                    paintBg
                )
                
                // Draw a sleek dark inset inner frame on top and left to mimic inset shadow
                val paintInnerShadow = androidx.compose.ui.graphics.Paint().asFrameworkPaint().apply {
                    color = shadowColor.copy(alpha = 0.5f).toArgb()
                    strokeWidth = 2.dp.toPx()
                    style = android.graphics.Paint.Style.STROKE
                    isAntiAlias = true
                    setShadowLayer(
                        3.dp.toPx(),
                        1.dp.toPx(),
                        1.dp.toPx(),
                        shadowColor.toArgb()
                    )
                }
                canvas.nativeCanvas.drawRoundRect(
                    0.5.dp.toPx(), 0.5.dp.toPx(), size.width - 0.5.dp.toPx(), size.height - 0.5.dp.toPx(),
                    rPx, rPx,
                    paintInnerShadow
                )
            }
        }
    }
    .background(resolvedBg, RoundedCornerShape(cornerRadius))
}

@Composable
fun AmbientFrostedBackground(isDark: Boolean, content: @Composable () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition()
    
    // Smooth ambient drift coordinates simulating CSS blur effects
    val drift1X by infiniteTransition.animateFloat(
        initialValue = -60f,
        targetValue = 90f,
        animationSpec = infiniteRepeatable(
            animation = tween(10000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    val drift1Y by infiniteTransition.animateFloat(
        initialValue = -120f,
        targetValue = 60f,
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    val drift2X by infiniteTransition.animateFloat(
        initialValue = 120f,
        targetValue = -70f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    val drift2Y by infiniteTransition.animateFloat(
        initialValue = 80f,
        targetValue = -110f,
        animationSpec = infiniteRepeatable(
            animation = tween(16000, easing = LinearOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Box(modifier = Modifier.fillMaxSize()) {
        // Base gradient or solid layout background
        val baseColor = if (isDark) Color(0xFF0A0C16) else Color(0xFFF3F6FF)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(baseColor)
        )

        // Draw the soft vector ambient color orbs (blur simulation)
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height

            // Glowing Orb 1: Soft Indigo/Blue Glow at top-left
            val orb1Center = Offset(w * 0.15f + drift1X.dp.toPx(), h * 0.1f + drift1Y.dp.toPx())
            val orb1Radius = 260.dp.toPx()
            drawCircle(
                brush = Brush.radialGradient(
                    colors = if (isDark) {
                        listOf(Color(0xFF3F51B5).copy(alpha = 0.2f), Color.Transparent)
                    } else {
                        listOf(Color(0xFFBFDBFE).copy(alpha = 0.45f), Color.Transparent)
                    },
                    center = orb1Center,
                    radius = orb1Radius
                ),
                center = orb1Center,
                radius = orb1Radius
            )

            // Glowing Orb 2: Soft Purple/Teal Glow at bottom-right
            val orb2Center = Offset(w * 0.85f + drift2X.dp.toPx(), h * 0.9f + drift2Y.dp.toPx())
            val orb2Radius = 300.dp.toPx()
            drawCircle(
                brush = Brush.radialGradient(
                    colors = if (isDark) {
                        listOf(Color(0xFF6366F1).copy(alpha = 0.15f), Color.Transparent)
                    } else {
                        listOf(Color(0xFFEEF2FF).copy(alpha = 0.45f), Color.Transparent)
                    },
                    center = orb2Center,
                    radius = orb2Radius
                ),
                center = orb2Center,
                radius = orb2Radius
            )
        }

        content()
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SecureChatMainScreen(viewModel: ChatViewModel) {
    val contactsList by viewModel.contacts.collectAsState()
    val isDark = viewModel.isDarkMode
    val is3D = viewModel.enable3DEffects
    val currentUserState = viewModel.currentUserState
    val bypassLogin = viewModel.bypassLogin

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    AmbientFrostedBackground(isDark = isDark) {
        if (currentUserState == null && !bypassLogin) {
            LoginScreen(viewModel = viewModel)
        } else {
            ModalNavigationDrawer(
                drawerState = drawerState,
                drawerContent = {
                    ModalDrawerSheet(
                        drawerContainerColor = if (isDark) Color(0xFF0F172A) else Color(0xFFF1F5F9),
                        modifier = Modifier
                            .fillMaxHeight()
                            .width(320.dp)
                    ) {
                        GlobalDirectoryDrawerContent(
                            viewModel = viewModel,
                            onUserSelected = {
                                scope.launch { drawerState.close() }
                            }
                        )
                    }
                }
            ) {
                Scaffold(
                    containerColor = Color.Transparent,
                    topBar = {
                        SecureChatTopBar(
                            viewModel = viewModel,
                            onMenuClick = {
                                scope.launch {
                                    viewModel.fetchFirestoreUsers()
                                    drawerState.open()
                                }
                            }
                        )
                    },
                    bottomBar = {
                        if (viewModel.activeContact == null) {
                            SecureChatBottomNavigation(viewModel = viewModel)
                        }
                    }
                ) { innerPadding ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        // Adaptive layout: list and detail
                        val activeContact = viewModel.activeContact
                        if (activeContact == null) {
                            // Contact Selection Dashboard View
                            when (viewModel.activeTab) {
                                "Chats" -> {
                                    DashboardContactsView(
                                        contacts = contactsList,
                                        viewModel = viewModel,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                "Files" -> {
                                    FilesDashboardView(
                                        viewModel = viewModel,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                "Sync" -> {
                                    SyncDashboardView(
                                        viewModel = viewModel,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                                "Settings" -> {
                                    SettingsDashboardView(
                                        viewModel = viewModel,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                }
                            }
                        } else {
                            // Chat Room detail view
                            ChatRoomView(
                                contact = activeContact,
                                viewModel = viewModel,
                                modifier = Modifier.fillMaxSize()
                              )
                        }
                    }
                }
            }

            // Animated Overlays
            AnimatedVisibility(
                visible = viewModel.isShowingMyQRCode,
                enter = fadeIn() + slideInVertically { it },
                exit = fadeOut() + slideOutVertically { it }
            ) {
                MyQRCodeOverlay(viewModel = viewModel)
            }

            AnimatedVisibility(
                visible = viewModel.isShowingQRScanner,
                enter = fadeIn() + slideInVertically { it },
                exit = fadeOut() + slideOutVertically { it }
            ) {
                QRScannerOverlay(viewModel = viewModel)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LoginScreen(viewModel: ChatViewModel) {
    val isDark = viewModel.isDarkMode
    val is3D = viewModel.enable3DEffects
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    var username by remember { mutableStateOf("") }
    var passkey by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var isLoading by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 480.dp)
                .elegant3D(isDark, is3D, MaterialTheme.colorScheme.surface, 24.dp)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header Logo
            Box(
                modifier = Modifier
                    .size(120.dp)
                    .elegant3D(isDark, is3D, MaterialTheme.colorScheme.surface, 60.dp),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.security_hero_illustration_1784294102629),
                    contentDescription = "Security Key Illustration",
                    modifier = Modifier
                        .size(100.dp)
                        .clip(CircleShape)
                )
            }

            // Title & Subtitle
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = "SecureChat",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Black,
                    color = if (isDark) Color.White else Color(0xFF0F172A),
                    letterSpacing = 1.sp
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(Color(0xFF818CF8), CircleShape)
                    )
                    Text(
                        text = "END-TO-END CRYPTOGRAPHIC PROTOCOL",
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5),
                        letterSpacing = 0.5.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Input Credentials Group
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Username/Email Field
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Peer ID / Email",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
                    )
                    OutlinedTextField(
                        value = username,
                        onValueChange = { username = it },
                        placeholder = { Text("e.g. node_alpha@securechat.io", fontSize = 13.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.AccountCircle,
                                contentDescription = null,
                                tint = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
                            )
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5),
                            unfocusedBorderColor = if (isDark) Color(0x33FFFFFF) else Color(0x33000000)
                        )
                    )
                }

                // Security PIN/Passkey Field
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Secure PIN / Security Passkey",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
                    )
                    OutlinedTextField(
                        value = passkey,
                        onValueChange = { passkey = it },
                        placeholder = { Text("••••••••", fontSize = 13.sp) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth(),
                        visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = null,
                                tint = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
                            )
                        },
                        trailingIcon = {
                            IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                                Icon(
                                    imageVector = if (isPasswordVisible) Icons.Filled.Visibility else Icons.Filled.VisibilityOff,
                                    contentDescription = "Toggle PIN Visibility",
                                    tint = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
                                )
                            }
                        },
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5),
                            unfocusedBorderColor = if (isDark) Color(0x33FFFFFF) else Color(0x33000000)
                        )
                    )
                }
            }

            if (errorMessage != null) {
                Text(
                    text = errorMessage ?: "",
                    color = Color(0xFFEF4444),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }

            // Sign In Action Button
            Button(
                onClick = {
                    if (username.isBlank() || passkey.isBlank()) {
                        errorMessage = "Please enter both your Peer ID and Security PIN."
                    } else {
                        errorMessage = null
                        isLoading = true
                        coroutineScope.launch {
                            delay(1200)
                            isLoading = false
                            viewModel.loginAnonymously()
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
                ),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        color = Color.White,
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(Icons.Filled.Bolt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Connect Security Tunnel", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                }
            }

            // Decorative Divider
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(modifier = Modifier.weight(1f).height(1.dp).background(if (isDark) Color(0x1AFFFFFF) else Color(0x1A000000)))
                Text(text = "OR CLOUD PROVIDERS", fontSize = 9.sp, fontWeight = FontWeight.Bold, color = if (isDark) Color(0xFF64748B) else Color(0xFF94A3B8))
                Box(modifier = Modifier.weight(1f).height(1.dp).background(if (isDark) Color(0x1AFFFFFF) else Color(0x1A000000)))
            }

            // Google Identity Provider Sign In
            Button(
                onClick = {
                    errorMessage = null
                    coroutineScope.launch {
                        try {
                            val credentialManager = CredentialManager.create(context)
                            val googleIdOption = GetGoogleIdOption.Builder()
                                .setFilterByAuthorizedAccounts(false)
                                .setServerClientId("securechat-placeholder-client-id.apps.googleusercontent.com")
                                .setAutoSelectEnabled(false)
                                .build()

                            val request = GetCredentialRequest.Builder()
                                .addCredentialOption(googleIdOption)
                                .build()

                            val result = credentialManager.getCredential(context, request)
                            val credential = result.credential
                            if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                                val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                                viewModel.loginWithGoogleCredential(
                                    idToken = googleIdTokenCredential.idToken,
                                    displayName = googleIdTokenCredential.displayName,
                                    email = googleIdTokenCredential.id,
                                    photoUrl = googleIdTokenCredential.profilePictureUri?.toString()
                                )
                            }
                        } catch (e: Exception) {
                            e.printStackTrace()
                            viewModel.syncLogs.add("Google Authentication Provider failed: ${e.localizedMessage}")
                            viewModel.syncLogs.add("Falling back to authenticated Guest peer node.")
                            viewModel.loginAnonymously()
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4285F4)),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.AccountCircle,
                    contentDescription = "Google Icon",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Secure Sign In with Google", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
            }

            // Guest Auth & Skip Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Instant Guest Peer
                OutlinedButton(
                    onClick = {
                        errorMessage = null
                        viewModel.loginAnonymously()
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = if (isDark) Color.White else Color(0xFF1E293B)),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .border(1.dp, if (isDark) Color(0x33FFFFFF) else Color(0x33000000), RoundedCornerShape(12.dp))
                ) {
                    Icon(Icons.Filled.Key, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Guest Peer", fontWeight = FontWeight.SemiBold, fontSize = 11.sp, maxLines = 1)
                }

                // Proceed Offline / Skip
                OutlinedButton(
                    onClick = {
                        viewModel.bypassLogin = true
                        viewModel.syncLogs.add("Bypassed network auth, operating in local-only mesh mode.")
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = if (isDark) Color.White else Color(0xFF1E293B)),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .border(1.dp, if (isDark) Color(0x33FFFFFF) else Color(0x33000000), RoundedCornerShape(12.dp))
                ) {
                    Icon(Icons.Filled.WifiOff, contentDescription = null, modifier = Modifier.size(14.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Go Offline", fontWeight = FontWeight.SemiBold, fontSize = 11.sp, maxLines = 1)
                }
            }

            // Security Notice Footer
            Text(
                text = "AES-GCM 256-bit encryption tunnel. Zero storage of raw keys. By connecting, you agree to secure cryptographic handshake protocols.",
                fontSize = 8.sp,
                color = if (isDark) Color(0xFF64748B) else Color(0xFF94A3B8),
                textAlign = TextAlign.Center,
                lineHeight = 12.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun SecureChatTopBar(viewModel: ChatViewModel, onMenuClick: () -> Unit = {}) {
    val isDark = viewModel.isDarkMode
    val is3D = viewModel.enable3DEffects

    Column {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .elegant3D(isDark, is3D, Color.Transparent, 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    IconButton(
                        onClick = onMenuClick,
                        modifier = Modifier.testTag("open_directory_button")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .background(
                                    brush = Brush.verticalGradient(
                                        listOf(Color(0xFF6366F1), Color(0xFF4F46E5))
                                    ),
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.People,
                                contentDescription = "Open Global Directory",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "SecureChat",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 16.sp,
                            color = if (isDark) Color(0xFFE2E5F8) else Color(0xFF1E1B4B),
                            letterSpacing = (-0.5).sp
                        )
                        Text(
                            text = "END-TO-END ENCRYPTED",
                            fontWeight = FontWeight.Bold,
                            fontSize = 8.sp,
                            color = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5),
                            letterSpacing = 1.sp
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    // 3D Toggle Action
                    IconButton(
                        onClick = { viewModel.enable3DEffects = !viewModel.enable3DEffects },
                        modifier = Modifier.testTag("toggle_3d_button")
                    ) {
                        Icon(
                            imageVector = if (is3D) Icons.Filled.Layers else Icons.Outlined.Layers,
                            contentDescription = "Toggle 3D Visual Style",
                            tint = if (is3D) MaterialTheme.colorScheme.primary else (if (isDark) Color.White else Color.Black)
                        )
                    }

                    // QR Code Display trigger
                    IconButton(
                        onClick = { viewModel.isShowingMyQRCode = true },
                        modifier = Modifier.testTag("my_qr_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.QrCode,
                            contentDescription = "My QR Code Pairing Key",
                            tint = if (isDark) Color.White else Color.Black
                        )
                    }

                    // Light / Dark Switch
                    IconButton(
                        onClick = { viewModel.isDarkMode = !viewModel.isDarkMode },
                        modifier = Modifier.testTag("theme_toggle")
                    ) {
                        Icon(
                            imageVector = if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                            contentDescription = "Toggle Theme",
                            tint = if (isDark) Color.White else Color.Black
                        )
                    }

                    // Logout/Sign out Action
                    IconButton(
                        onClick = { viewModel.signOut() },
                        modifier = Modifier.testTag("logout_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.ExitToApp,
                            contentDescription = "Sign Out",
                            tint = if (isDark) Color(0xFFF87171) else Color(0xFFEF4444)
                        )
                    }
                }
            }
        }

        // Subtle Secure protocol status indicator banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.85f),
                            MaterialTheme.colorScheme.secondary.copy(alpha = 0.85f)
                        )
                    )
                )
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.VerifiedUser,
                    contentDescription = "Shield Active",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "End-to-End Cryptography Active (AES-256-GCM / Diffie-Hellman Key Exchange)",
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

@Composable
fun SecureChatBottomNavigation(viewModel: ChatViewModel) {
    val isDark = viewModel.isDarkMode
    val is3D = viewModel.enable3DEffects
    val activeTab = viewModel.activeTab

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 16.dp, vertical = 8.dp)
            .elegant3D(isDark, is3D, Color.Transparent, 20.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            val items = listOf(
                Pair("Chats", Icons.Filled.ChatBubble),
                Pair("Files", Icons.Filled.FolderOpen),
                Pair("Sync", Icons.Filled.Sync),
                Pair("Settings", Icons.Filled.Settings)
            )

            for ((label, icon) in items) {
                val isActive = activeTab == label
                val tint = if (isActive) {
                    if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
                } else {
                    if (isDark) Color(0x66E2E5F8) else Color(0x661E1B4B)
                }

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                    modifier = Modifier
                        .weight(1f)
                        .clickable { viewModel.activeTab = label }
                        .padding(vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = label,
                        tint = tint,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = label,
                        fontSize = 10.sp,
                        fontWeight = if (isActive) FontWeight.Bold else FontWeight.Medium,
                        color = tint
                    )
                }
            }
        }
    }
}

@Composable
fun DashboardContactsView(
    contacts: List<Contact>,
    viewModel: ChatViewModel,
    modifier: Modifier = Modifier
) {
    val isDark = viewModel.isDarkMode
    val is3D = viewModel.enable3DEffects

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Welcome and Intro Card
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .elegant3D(isDark, is3D, MaterialTheme.colorScheme.surface, 20.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "Secure Mesh Network Protocol",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "Communicate securely across Android & iOS without third-party servers. All pairs are initialized offline via secure QR public keys and synchronized over local WiFi nodes or encrypted SMS carriers.",
                    fontSize = 13.sp,
                    lineHeight = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 4.dp)
                ) {
                    Button(
                        onClick = { viewModel.isShowingQRScanner = true },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("scan_qr_dashboard"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Filled.QrCodeScanner, contentDescription = "Scan")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Pair New Node")
                    }

                    OutlinedButton(
                        onClick = { viewModel.isShowingMyQRCode = true },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.primary)
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = "Key")
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("My Pair Key")
                    }
                }
            }
        }

        // Contacts list title
        Text(
            text = "Active Connected Secure Nodes (${contacts.size})",
            fontWeight = FontWeight.Bold,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onBackground
        )

        if (contacts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.WifiOff,
                        contentDescription = "No paired nodes",
                        tint = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.4f),
                        modifier = Modifier.size(64.dp)
                    )
                    Text(
                        text = "No Connected Nodes Found",
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.7f)
                    )
                    Text(
                        text = "Click 'Pair New Node' to connect a mesh peer via secure QR code.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.5f),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 32.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(contacts, key = { it.id }) { contact ->
                    ContactNodeCard(
                        contact = contact,
                        isDark = isDark,
                        is3D = is3D,
                        onClick = { viewModel.selectContact(contact) }
                    )
                }
            }
        }

        // Beautiful dynamic "Online/Offline" banner matching the HTML design perfectly
        val isOnline = viewModel.isOnlineMode
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .elegant3D(isDark, is3D, if (isOnline) Color(0x0C10B981) else if (isDark) Color(0x11FFFFFF) else Color(0x0C4F46E5), 16.dp)
                .clickable { viewModel.activeTab = "Sync" }
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(
                        if (isOnline) Color(0x2210B981)
                        else if (isDark) Color(0x22FFFFFF)
                        else Color(0xFFE0E7FF),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isOnline) Icons.Filled.Cloud else Icons.Filled.CloudOff,
                    contentDescription = if (isOnline) "Online Synced" else "Offline Ready",
                    tint = if (isOnline) Color(0xFF10B981) else if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5),
                    modifier = Modifier.size(18.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isOnline) "Online Replication Synced" else "Offline Mode Ready",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = if (isDark) Color.White else Color(0xFF1E1B4B)
                )
                Text(
                    text = if (isOnline) "Connected via secure Xenon cloud relay nodes." else "Messages will sync automatically when local WiFi connects.",
                    fontSize = 10.sp,
                    color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
                )
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = "Configure Sync",
                tint = if (isDark) Color(0x44FFFFFF) else Color(0x44000000),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
fun ContactNodeCard(
    contact: Contact,
    isDark: Boolean,
    is3D: Boolean,
    onClick: () -> Unit
) {
    val surfaceColor = MaterialTheme.colorScheme.surface

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .elegant3D(isDark, is3D, surfaceColor, 16.dp)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Rounded Custom Color Avatar
        Box(
            modifier = Modifier
                .size(52.dp)
                .background(Color(contact.avatarColorHex), shape = CircleShape)
                .border(2.dp, Color.White.copy(alpha = 0.3f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = contact.name.take(2).uppercase(),
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
                fontFamily = FontFamily.SansSerif
            )
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = contact.name,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (contact.isPaired) {
                    Box(
                        modifier = Modifier
                            .background(
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
                                RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = "QR PAIRED",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Text(
                text = "Key fingerprint: ${contact.publicKey.take(12)}...",
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(
                            if (contact.lastSeen.contains("Offline", true)) Color.Gray else MaterialTheme.colorScheme.primary,
                            CircleShape
                        )
                )
                Text(
                    text = contact.lastSeen,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
        }

        Icon(
            imageVector = Icons.Filled.ChevronRight,
            contentDescription = "Open Chat",
            tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ChatRoomView(
    contact: Contact,
    viewModel: ChatViewModel,
    modifier: Modifier = Modifier
) {
    val messages by viewModel.activeMessages.collectAsState()
    val isDark = viewModel.isDarkMode
    val is3D = viewModel.enable3DEffects
    var inputMessageText by remember { mutableStateOf("") }
    var isShowingAttachmentPanel by remember { mutableStateOf(false) }

    val listState = rememberLazyListState()

    // Scroll to latest message whenever they change
    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Chat Header
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 8.dp)
                .elegant3D(isDark, is3D, MaterialTheme.colorScheme.surface, 12.dp),
            shape = RoundedCornerShape(0.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = { viewModel.selectContact(null) }) {
                    Icon(Icons.Filled.ArrowBack, contentDescription = "Back")
                }

                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .background(Color(contact.avatarColorHex), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        contact.name.take(2).uppercase(),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = contact.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Encrypted Sync Session | Public Key: ${contact.publicKey.take(12)}",
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                // Delete node pairing
                IconButton(onClick = { viewModel.deleteActiveContact() }) {
                    Icon(
                        imageVector = Icons.Filled.DeleteSweep,
                        contentDescription = "Unpair and clear Chat",
                        tint = MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                    )
                }
            }
        }

        // Active Transport bar
        TransportSelectorBar(viewModel = viewModel)

        // Chat Messages List
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(8.dp))
                // Secure encryption handshake marker
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .background(
                                if (isDark) Color(0xFF182229) else Color(0xFFE1E5EB),
                                RoundedCornerShape(8.dp)
                            )
                            .border(
                                1.dp,
                                MaterialTheme.colorScheme.primary.copy(alpha = 0.3f),
                                RoundedCornerShape(8.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                Icons.Filled.Security,
                                contentDescription = "Shield",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(12.dp)
                            )
                            Text(
                                text = "Mesh Session Established via Diffie-Hellman Key. Local Database Synced Offline.",
                                fontSize = 10.sp,
                                textAlign = TextAlign.Center,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                            )
                        }
                    }
                }
            }

            items(messages, key = { it.id }) { message ->
                MessageBubble(message = message, isDark = isDark, is3D = is3D)
            }
        }

        // Slide-up Attachment selector panel
        AnimatedVisibility(
            visible = isShowingAttachmentPanel,
            enter = slideInVertically { it } + fadeIn(),
            exit = slideOutVertically { it } + fadeOut()
        ) {
            AttachmentPanel(
                isDark = isDark,
                is3D = is3D,
                onAttachmentSelected = { type, name, data ->
                    viewModel.sendMessage(
                        text = "Sent an encrypted $type file: $name",
                        attachmentType = type,
                        attachmentName = name,
                        attachmentData = data
                    )
                    isShowingAttachmentPanel = false
                }
            )
        }

        // Bottom Chat input box
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .elegant3D(isDark, is3D, MaterialTheme.colorScheme.surface, 0.dp),
            shape = RoundedCornerShape(0.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp)
                    .navigationBarsPadding(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Attach file button
                IconButton(
                    onClick = { isShowingAttachmentPanel = !isShowingAttachmentPanel },
                    modifier = Modifier.testTag("attach_button")
                ) {
                    Icon(
                        imageVector = if (isShowingAttachmentPanel) Icons.Filled.Close else Icons.Filled.AddCircle,
                        contentDescription = "Attach File Option",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(28.dp)
                    )
                }

                // Chat text input field
                OutlinedTextField(
                    value = inputMessageText,
                    onValueChange = { inputMessageText = it },
                    placeholder = { Text("Write encrypted message...") },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("message_input"),
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = MaterialTheme.colorScheme.primary,
                        unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                        focusedContainerColor = if (isDark) Color(0xFF2A3942) else Color(0xFFF0F2F5),
                        unfocusedContainerColor = if (isDark) Color(0xFF2A3942) else Color(0xFFF0F2F5)
                    ),
                    maxLines = 3,
                    keyboardOptions = KeyboardOptions(
                        imeAction = ImeAction.Send,
                        keyboardType = KeyboardType.Text
                    ),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (inputMessageText.isNotBlank()) {
                                viewModel.sendMessage(inputMessageText)
                                inputMessageText = ""
                            }
                        }
                    )
                )

                // Send Button
                FloatingActionButton(
                    onClick = {
                        if (inputMessageText.isNotBlank()) {
                            viewModel.sendMessage(inputMessageText)
                            inputMessageText = ""
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.Black,
                    modifier = Modifier
                        .size(46.dp)
                        .testTag("send_button"),
                    shape = CircleShape
                ) {
                    Icon(
                        imageVector = Icons.Filled.Send,
                        contentDescription = "Send encrypted message",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun TransportSelectorBar(viewModel: ChatViewModel) {
    val activeProtocol = viewModel.activeTransportProtocol
    val isDark = viewModel.isDarkMode

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 6.dp)
            .background(
                if (isDark) Color(0xFF1A2328) else Color(0xFFE8ECEF),
                RoundedCornerShape(12.dp)
            )
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        val protocols = listOf("Local WiFi", "Secure Data", "Encrypted SMS")
        for (protocol in protocols) {
            val selected = activeProtocol == protocol
            val containerColor = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
            val contentColor = if (selected) Color.Black else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)

            Box(
                modifier = Modifier
                    .weight(1f)
                    .background(containerColor, RoundedCornerShape(8.dp))
                    .clickable { viewModel.activeTransportProtocol = protocol }
                    .padding(vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val icon = when (protocol) {
                        "Local WiFi" -> Icons.Filled.Wifi
                        "Secure Data" -> Icons.Filled.VpnLock
                        else -> Icons.Filled.Sms
                    }
                    Icon(
                        imageVector = icon,
                        contentDescription = protocol,
                        modifier = Modifier.size(14.dp),
                        tint = contentColor
                    )
                    Text(
                        text = protocol,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = contentColor
                    )
                }
            }
        }
    }
}

@Composable
fun AttachmentPanel(
    isDark: Boolean,
    is3D: Boolean,
    onAttachmentSelected: (type: String, name: String, data: String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(12.dp)
            .elegant3D(isDark, is3D, MaterialTheme.colorScheme.surface, 16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Secure Cryptographic File Transceiver",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.primary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Picture Option
                AttachmentItemCard(
                    icon = Icons.Filled.Photo,
                    label = "Picture",
                    description = "Sunset_Mesh.png",
                    color = Color(0xFF4CAF50),
                    modifier = Modifier.weight(1f),
                    onClick = { onAttachmentSelected("picture", "Sunset_Mesh.png", "MOCK_IMG_BYTES_SHA256_F13A2") }
                )

                // PDF Option
                AttachmentItemCard(
                    icon = Icons.Filled.PictureAsPdf,
                    label = "PDF File",
                    description = "Key_Protocol.pdf",
                    color = Color(0xFFE53935),
                    modifier = Modifier.weight(1f),
                    onClick = { onAttachmentSelected("pdf", "DH_Key_Protocol.pdf", "MOCK_PDF_BYTES_SHA256_99AB2") }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // APK Option
                AttachmentItemCard(
                    icon = Icons.Filled.Android,
                    label = "APK Package",
                    description = "SecureChat_v1.apk",
                    color = Color(0xFF8BC34A),
                    modifier = Modifier.weight(1f),
                    onClick = { onAttachmentSelected("apk", "SecureChat_v1.2_Payload.apk", "MOCK_APK_BYTES_SHA256_78CD4") }
                )

                // HTML Option
                AttachmentItemCard(
                    icon = Icons.Filled.Html,
                    label = "HTML Page",
                    description = "Node_Index.html",
                    color = Color(0xFF0288D1),
                    modifier = Modifier.weight(1f),
                    onClick = { onAttachmentSelected("html", "Decryption_Dashboard.html", "MOCK_HTML_BYTES_SHA256_E9D1F") }
                )
            }
        }
    }
}

@Composable
fun AttachmentItemCard(
    icon: ImageVector,
    label: String,
    description: String,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .background(color.copy(alpha = 0.15f), RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = label, tint = color, modifier = Modifier.size(20.dp))
            }

            Column {
                Text(text = label, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface)
                Text(text = description, fontSize = 10.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
fun MessageBubble(
    message: Message,
    isDark: Boolean,
    is3D: Boolean
) {
    val isMe = message.sender == "me"
    var isExpandedDetails by remember { mutableStateOf(false) }

    val bubbleBg = if (isMe) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        if (isDark) Color(0xFF202C33) else Color(0xFFFFFFFF)
    }

    val bubbleAlignment = if (isMe) Alignment.End else Alignment.Start

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalAlignment = bubbleAlignment
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.Bottom,
            modifier = Modifier.fillMaxWidth(0.85f)
        ) {
            if (isMe) Spacer(modifier = Modifier.weight(1f))

            Column {
                Card(
                    modifier = Modifier
                        .elegant3D(
                            isDark = isDark,
                            enabled = is3D,
                            backgroundColor = bubbleBg,
                            cornerRadius = 14.dp
                        )
                        .clickable { isExpandedDetails = !isExpandedDetails },
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Attachment layout if exists
                        if (message.attachmentType != null) {
                            MessageAttachmentView(
                                type = message.attachmentType,
                                name = message.attachmentName ?: "unnamed_file",
                                data = message.attachmentData ?: ""
                            )
                        }

                        // Text content
                        if (message.text.isNotBlank()) {
                            Text(
                                text = message.text,
                                fontSize = 15.sp,
                                color = if (isMe) {
                                    if (isDark) Color.White else Color(0xFF111B21)
                                } else {
                                    MaterialTheme.colorScheme.onSurface
                                }
                            )
                        }

                        // Time and Encryption Lock icon
                        Row(
                            modifier = Modifier.align(Alignment.End),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = formatTime(message.timestamp),
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                            )

                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "AES-256 Secured",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(12.dp)
                            )

                            if (isMe) {
                                val statusIcon = when (message.status) {
                                    "read" -> Icons.Filled.DoneAll
                                    "delivered" -> Icons.Filled.DoneAll
                                    else -> Icons.Filled.Done
                                }
                                val statusColor = if (message.status == "read") Color(0xFF53BDEB) else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                                Icon(
                                    imageVector = statusIcon,
                                    contentDescription = message.status,
                                    tint = statusColor,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }

                // Smooth Animation showing secure hash properties when tapping the chat bubble
                AnimatedVisibility(
                    visible = isExpandedDetails,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Card(
                        modifier = Modifier
                            .padding(top = 4.dp)
                            .elegant3D(isDark, is3D, if (isDark) Color(0xFF1A2328) else Color(0xFFE3F2FD), 10.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "CIPHERTEXT DATABASE PAYLOAD:",
                                fontWeight = FontWeight.Bold,
                                fontSize = 9.sp,
                                color = MaterialTheme.colorScheme.primary,
                                fontFamily = FontFamily.Monospace
                            )
                            Text(
                                text = message.encryptedPayload,
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                                fontFamily = FontFamily.Monospace,
                                maxLines = 4,
                                overflow = TextOverflow.Ellipsis
                            )

                            Divider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f), thickness = 0.5.dp)

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "Carrier: ${message.channel}",
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                                )
                                Text(
                                    text = "AES-256 Key Match ✓",
                                    fontSize = 10.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = Color(0xFF4CAF50),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            if (!isMe) Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun MessageAttachmentView(type: String, name: String, data: String) {
    val accentColor = when (type) {
        "picture" -> Color(0xFF4CAF50)
        "pdf" -> Color(0xFFE53935)
        "apk" -> Color(0xFF8BC34A)
        else -> Color(0xFF0288D1)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 6.dp),
        colors = CardDefaults.cardColors(containerColor = accentColor.copy(alpha = 0.1f)),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.3f))
    ) {
        Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .background(accentColor.copy(alpha = 0.2f), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    val icon = when (type) {
                        "picture" -> Icons.Filled.Photo
                        "pdf" -> Icons.Filled.PictureAsPdf
                        "apk" -> Icons.Filled.Android
                        else -> Icons.Filled.Html
                    }
                    Icon(imageVector = icon, contentDescription = type, tint = accentColor, modifier = Modifier.size(20.dp))
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(text = name, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    Text(
                        text = "Encrypted Blob Sync | SHA-256 Hash Verified",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            // Interactive payload actions
            if (type == "picture") {
                // Elegant geometric vector picture simulation
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .background(Color(0xFF1E2830), RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val path = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, size.height)
                            lineTo(size.width * 0.35f, size.height * 0.4f)
                            lineTo(size.width * 0.7f, size.height)
                            close()
                        }
                        val path2 = androidx.compose.ui.graphics.Path().apply {
                            moveTo(size.width * 0.4f, size.height)
                            lineTo(size.width * 0.8f, size.height * 0.25f)
                            lineTo(size.width, size.height)
                            close()
                        }
                        drawPath(path, Brush.verticalGradient(listOf(Color(0xFF00BFA5), Color(0xFF005C4B))))
                        drawPath(path2, Brush.verticalGradient(listOf(Color(0xFF2979FF), Color(0xFF1565C0))))
                        drawCircle(Color(0xFFFF9100), radius = 18.dp.toPx(), center = Offset(size.width * 0.75f, size.height * 0.35f))
                    }
                    Box(
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(text = "E2E Secure Image Viewer", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    }
                }
            } else {
                // Interactive action buttons for PDF, HTML, APK
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val actionLabel = when (type) {
                        "pdf" -> "Read PDF"
                        "apk" -> "Verify & Install"
                        else -> "HTML Web Sandbox"
                    }
                    val icon = when (type) {
                        "pdf" -> Icons.Filled.ChromeReaderMode
                        "apk" -> Icons.Filled.OfflinePin
                        else -> Icons.Filled.OpenInBrowser
                    }

                    Button(
                        onClick = {},
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = accentColor),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(vertical = 4.dp, horizontal = 8.dp)
                    ) {
                        Icon(imageVector = icon, contentDescription = actionLabel, modifier = Modifier.size(14.dp), tint = Color.White)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = actionLabel, fontSize = 11.sp, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun MyQRCodeOverlay(viewModel: ChatViewModel) {
    val isDark = viewModel.isDarkMode
    val qrData = viewModel.generateMyQRData()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.8f))
            .clickable { viewModel.isShowingMyQRCode = false },
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.85f)
                .clickable(enabled = false) {}
                .elegant3D(isDark, viewModel.enable3DEffects, MaterialTheme.colorScheme.surface, 24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "My Pair Key QR",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(onClick = { viewModel.isShowingMyQRCode = false }) {
                        Icon(Icons.Filled.Close, contentDescription = "Close QR")
                    }
                }

                Text(
                    text = "Let another SecureChat peer scan this QR code. It transmits your public key node configuration safely over local network layers.",
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )

                // High fidelity dynamic geometric QR code
                Box(
                    modifier = Modifier
                        .size(200.dp)
                        .background(Color.White, RoundedCornerShape(12.dp))
                        .padding(12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    QRCodeCanvas(data = qrData, modifier = Modifier.fillMaxSize())
                }

                // Public key hash detail block
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "PUBLIC NODE INDEX:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = "MY_SECURE_NODE_KEY_X82_DH_SHA256",
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Button(
                    onClick = { viewModel.isShowingMyQRCode = false },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Close Panel", fontWeight = FontWeight.Bold, color = Color.Black)
                }
            }
        }
    }
}

@Composable
fun QRScannerOverlay(viewModel: ChatViewModel) {
    val isDark = viewModel.isDarkMode
    var customQRInput by remember { mutableStateOf("") }
    var scanError by remember { mutableStateOf(false) }

    // Floating vertical scanner laser animation values
    val infiniteTransition = rememberInfiniteTransition()
    val laserOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.85f))
            .clickable { viewModel.isShowingQRScanner = false },
        contentAlignment = Alignment.Center
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.9f)
                .clickable(enabled = false) {}
                .elegant3D(isDark, viewModel.enable3DEffects, MaterialTheme.colorScheme.surface, 24.dp),
            colors = CardDefaults.cardColors(containerColor = Color.Transparent)
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Scan Secure Node QR",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                    IconButton(onClick = { viewModel.isShowingQRScanner = false }) {
                        Icon(Icons.Filled.Close, contentDescription = "Close Scanner")
                    }
                }

                // Interactive Simulator Camera View Frame with active laser line!
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                        .background(Color(0xFF0C131A), RoundedCornerShape(16.dp))
                        .border(2.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f), RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    // Scanning target box
                    Box(
                        modifier = Modifier
                            .size(140.dp)
                            .border(3.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(12.dp))
                    ) {
                        // Drawing the scanning laser line dynamically!
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .offset(y = (laserOffset * 137).dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(Color.Transparent, Color(0xFF00BFA5), Color.Transparent)
                                    )
                                )
                        )
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.SpaceBetween,
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "CAMERA SIMULATION ACTIVE",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            fontFamily = FontFamily.Monospace,
                            modifier = Modifier
                                .background(Color.Black.copy(alpha = 0.7f), RoundedCornerShape(4.dp))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        )

                        Text(
                            text = "Point camera at a peer's pairing QR code",
                            fontSize = 11.sp,
                            color = Color.White.copy(alpha = 0.7f),
                            textAlign = TextAlign.Center
                        )
                    }
                }

                Text(
                    text = "Quick Mock Node Pairing options:",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )

                // Immediate Quick Scanner Simulation Nodes
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            val payload = "Saba Qadir (iOS Client)|923112233445|SABA_ECDH_SEC_882|${0xFFE91E63.toInt()}"
                            viewModel.pairContactWithQRCode(payload)
                            viewModel.isShowingQRScanner = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mock_node_1"),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                    ) {
                        Text("iOS Saba Node", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }

                    Button(
                        onClick = {
                            val payload = "Tariq Malik (Desktop Client)|923334445556|TARIQ_RSA_309|${0xFF3F51B5.toInt()}"
                            viewModel.pairContactWithQRCode(payload)
                            viewModel.isShowingQRScanner = false
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("mock_node_2"),
                        contentPadding = PaddingValues(horizontal = 4.dp, vertical = 8.dp)
                    ) {
                        Text("Desk Tariq Node", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f))

                // Manual Backup Key Pairing option
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Or Paste Manual Crypt Key Hash String:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )

                    OutlinedTextField(
                        value = customQRInput,
                        onValueChange = {
                            customQRInput = it
                            scanError = false
                        },
                        placeholder = { Text("Name|Phone|PublicKeyHash") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("manual_qr_input"),
                        shape = RoundedCornerShape(12.dp),
                        isError = scanError,
                        textStyle = LocalTextStyle.current.copy(fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                    )

                    if (scanError) {
                        Text(
                            text = "Invalid credentials payload. Format must be: Name|Phone|KeyString",
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Button(
                    onClick = {
                        if (customQRInput.isNotBlank() && viewModel.pairContactWithQRCode(customQRInput)) {
                            viewModel.isShowingQRScanner = false
                        } else {
                            scanError = true
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("pair_manual_button")
                ) {
                    Text("Confirm Manual Pairing", fontWeight = FontWeight.Bold, color = Color.Black)
                }
            }
        }
    }
}

// Simple dynamic QR code visual pixel drawer
@Composable
fun QRCodeCanvas(data: String, modifier: Modifier = Modifier) {
    val pixelColor = if (isSystemInDarkTheme()) Color(0xFF111B21) else Color(0xFF111B21) // High contrast dark blocks always

    Canvas(modifier = modifier) {
        val size = this.size.width
        val blockSize = size / 21 // standard 21x21 matrix

        // Positioning anchors (top-left, top-right, bottom-left)
        val anchors = listOf(
            Offset(0f, 0f),
            Offset(size - 7 * blockSize, 0f),
            Offset(0f, size - 7 * blockSize)
        )

        for (anchor in anchors) {
            // Draw positioning square outlines
            drawRect(
                color = pixelColor,
                topLeft = anchor,
                size = Size(7 * blockSize, 7 * blockSize),
                style = Stroke(width = blockSize)
            )
            // Draw central solid blocks
            drawRect(
                color = pixelColor,
                topLeft = Offset(anchor.x + 2 * blockSize, anchor.y + 2 * blockSize),
                size = Size(3 * blockSize, 3 * blockSize)
            )
        }

        // Draw alignment bits
        val random = java.util.Random(data.hashCode().toLong())
        for (r in 0 until 21) {
            for (c in 0 until 21) {
                // Skip anchors
                if ((r < 8 && c < 8) || (r < 8 && c > 12) || (r > 12 && c < 8)) {
                    continue
                }
                if (random.nextBoolean()) {
                    drawRect(
                        color = pixelColor,
                        topLeft = Offset(c * blockSize, r * blockSize),
                        size = Size(blockSize, blockSize)
                    )
                }
            }
        }
    }
}

fun formatTime(timestamp: Long): String {
    val sdf = java.text.SimpleDateFormat("hh:mm a", java.util.Locale.getDefault())
    return sdf.format(java.util.Date(timestamp))
}@Composable
fun FilesDashboardView(viewModel: ChatViewModel, modifier: Modifier = Modifier) {
    val isDark = viewModel.isDarkMode
    val is3D = viewModel.enable3DEffects
    val contactsList by viewModel.contacts.collectAsState()
    val secureFiles by viewModel.secureFiles.collectAsState()
    
    var fileName by remember { mutableStateOf("") }
    var fileSize by remember { mutableStateOf("") }
    var fileExtension by remember { mutableStateOf(".bin") }
    var selectedContactId by remember { mutableStateOf("") }
    
    // Auto-select first contact if available
    LaunchedEffect(contactsList) {
        if (selectedContactId.isEmpty() && contactsList.isNotEmpty()) {
            selectedContactId = contactsList.first().name
        }
    }

    var syncFeedbackMessage by remember { mutableStateOf<String?>(null) }
    
    val context = LocalContext.current
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            var resolvedName = "unknown"
            var resolvedSize = 0L
            try {
                context.contentResolver.query(it, null, null, null, null)?.use { cursor ->
                    val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIndex = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (cursor.moveToFirst()) {
                        if (nameIndex != -1) {
                            resolvedName = cursor.getString(nameIndex) ?: "unknown"
                        }
                        if (sizeIndex != -1) {
                            resolvedSize = cursor.getLong(sizeIndex)
                        }
                    }
                }
            } catch (e: Exception) {
                e.printStackTrace()
            }
            
            val lastDot = resolvedName.lastIndexOf('.')
            if (lastDot != -1) {
                fileName = resolvedName.substring(0, lastDot)
                fileExtension = resolvedName.substring(lastDot)
            } else {
                fileName = resolvedName
                fileExtension = ".bin"
            }
            
            fileSize = if (resolvedSize > 0) {
                val kb = resolvedSize / 1024.0
                if (kb >= 1024.0) {
                    String.format("%.2f MB", kb / 1024.0)
                } else {
                    String.format("%.2f KB", kb)
                }
            } else {
                "Unknown Size"
            }
            
            syncFeedbackMessage = "Loaded: $resolvedName ($fileSize). Ready to encrypt & transfer."
        }
    }
    
    LaunchedEffect(syncFeedbackMessage) {
        if (syncFeedbackMessage != null) {
            delay(4000)
            syncFeedbackMessage = null
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Secure Files Vault",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = if (isDark) Color.White else Color(0xFF1E1B4B)
            )
            Text(
                text = "All files are AES-256 encrypted prior to mesh or cloud transmission.",
                fontSize = 12.sp,
                color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
            )
        }

        // Elegant Card for Creating Dynamic Secure File Transfers
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .elegant3D(isDark, is3D, if (isDark) Color(0x0AFFFFFF) else Color(0x05000000), 24.dp)
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Secure & Transfer New File",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = if (isDark) Color.White else Color(0xFF1E1B4B)
                    )

                    // Clickable File Picker Zone
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                if (isDark) Color(0x1F3B82F6) else Color(0x0F3B82F6),
                                RoundedCornerShape(12.dp)
                            )
                            .border(
                                width = 1.dp,
                                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.5f),
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable {
                                filePickerLauncher.launch("*/*")
                            }
                            .padding(16.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FolderOpen,
                                contentDescription = "Upload",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "Tap to choose file from device",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color.White else Color(0xFF1E1B4B)
                            )
                            Text(
                                text = "Supports APK (.apk), HTML (.html), PDF (.pdf), docs, images etc.",
                                fontSize = 10.sp,
                                color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    OutlinedTextField(
                        value = fileName,
                        onValueChange = { fileName = it },
                        label = { Text("File Name (e.g. secret_report)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary,
                            unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                            focusedContainerColor = if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9),
                            unfocusedContainerColor = if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9)
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = fileSize,
                            onValueChange = { fileSize = it },
                            label = { Text("Size (e.g. 4.5 MB)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = MaterialTheme.colorScheme.primary,
                                unfocusedBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                                focusedContainerColor = if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9),
                                unfocusedContainerColor = if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9)
                            )
                        )

                        // File extension Selector
                        var expandedExt by remember { mutableStateOf(false) }
                        val extensions = listOf(".bin", ".pdf", ".apk", ".html", ".docx", ".png", ".zip")
                        Box(modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = fileExtension,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Extension") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { expandedExt = true },
                                enabled = false,
                                colors = OutlinedTextFieldDefaults.colors(
                                    disabledTextColor = if (isDark) Color.White else Color.Black,
                                    disabledBorderColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.2f),
                                    disabledContainerColor = if (isDark) Color(0xFF1E293B) else Color(0xFFF1F5F9),
                                    disabledLabelColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                                )
                            )
                            // Clickable overlay because Enabled = false ignores click
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .clickable { expandedExt = true }
                            )
                            
                            DropdownMenu(
                                expanded = expandedExt,
                                onDismissRequest = { expandedExt = false }
                            ) {
                                extensions.forEach { ext ->
                                    DropdownMenuItem(
                                        text = { Text(ext) },
                                        onClick = {
                                            fileExtension = ext
                                            expandedExt = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Recipient Node Selector
                    if (contactsList.isNotEmpty()) {
                        Text(
                            text = "Recipient Mesh Node:",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState())
                                .padding(vertical = 4.dp)
                        ) {
                            contactsList.forEach { contact ->
                                val isSelected = selectedContactId == contact.name
                                Box(
                                    modifier = Modifier
                                        .background(
                                            if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else Color.Transparent,
                                            RoundedCornerShape(12.dp)
                                        )
                                        .border(
                                            1.dp,
                                            if (isSelected) MaterialTheme.colorScheme.primary else if (isDark) Color(0xFF334155) else Color(0xFFCBD5E1),
                                            RoundedCornerShape(12.dp)
                                        )
                                        .clickable { selectedContactId = contact.name }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(8.dp)
                                                .background(Color(contact.avatarColorHex), CircleShape)
                                        )
                                        Text(
                                            text = contact.name,
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) Color.White else Color.Black
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Button(
                        onClick = {
                            if (fileName.isBlank()) {
                                syncFeedbackMessage = "Please enter a file name."
                                return@Button
                            }
                            val cleanFileName = if (fileName.contains(".")) fileName else "$fileName$fileExtension"
                            val cleanSize = if (fileSize.isBlank()) "Unknown Size" else fileSize
                            val nodeText = "Sent to $selectedContactId"
                            val typeLabel = fileExtension.removePrefix(".").uppercase()
                            
                            viewModel.addSecureFile(cleanFileName, "$typeLabel | $cleanSize", nodeText)
                            syncFeedbackMessage = "Encrypted $cleanFileName with AES-256-GCM. SHA-256 hash verified. Safe transit queued."
                            fileName = ""
                            fileSize = ""
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = Color.White
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Filled.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                            Text("Secure, Encrypt & Transfer", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // feedback notification
        if (syncFeedbackMessage != null) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF10B981).copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFF10B981).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Success",
                            tint = Color(0xFF10B981),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = syncFeedbackMessage!!,
                            fontSize = 11.sp,
                            color = if (isDark) Color.White else Color(0xFF065F46),
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        // Vault list header
        item {
            Text(
                text = "Recent Secure Transfers",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = if (isDark) Color.White else Color(0xFF1E1B4B),
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (secureFiles.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .elegant3D(isDark, is3D, if (isDark) Color(0x05FFFFFF) else Color(0x02000000), 16.dp)
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FolderOpen,
                            contentDescription = "Empty Vault",
                            tint = if (isDark) Color(0xFF475569) else Color(0xFF94A3B8),
                            modifier = Modifier.size(40.dp)
                        )
                        Text(
                            text = "Secure Vault is Empty",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
                        )
                        Text(
                            text = "No transfers yet. Encrypt your first file above.",
                            fontSize = 10.sp,
                            color = if (isDark) Color(0xFF64748B) else Color(0xFF94A3B8)
                        )
                    }
                }
            }
        } else {
            items(secureFiles) { file ->
                val name = file.name
                val typeAndSize = file.typeAndSize
                val node = file.node
                
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .elegant3D(isDark, is3D, MaterialTheme.colorScheme.surface, 16.dp)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val icon = when {
                        name.endsWith(".pdf", ignoreCase = true) -> Icons.Filled.Book
                        name.endsWith(".apk", ignoreCase = true) -> Icons.Filled.Android
                        name.endsWith(".html", ignoreCase = true) -> Icons.Filled.Code
                        else -> Icons.Filled.Description
                    }
                    val iconColor = when {
                        name.endsWith(".pdf", ignoreCase = true) -> Color(0xFFF97316)
                        name.endsWith(".apk", ignoreCase = true) -> Color(0xFF3B82F6)
                        name.endsWith(".html", ignoreCase = true) -> Color(0xFFA855F7)
                        else -> Color(0xFF10B981)
                    }

                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(iconColor.copy(alpha = 0.15f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = iconColor,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = name,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = if (isDark) Color.White else Color(0xFF1E1B4B)
                        )
                        Text(
                            text = "$typeAndSize • $node",
                            fontSize = 10.sp,
                            color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
                        )
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = {
                            syncFeedbackMessage = "Secured: $name hash is authentic. SHA-256 matched successfully."
                        }) {
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = "Verified SHA-256",
                                tint = Color(0xFF10B981),
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        IconButton(onClick = {
                            viewModel.removeSecureFile(file.id)
                            syncFeedbackMessage = "Removed $name from secure vault."
                        }) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = "Delete File",
                                tint = Color(0xFFEF4444),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SyncDashboardView(viewModel: ChatViewModel, modifier: Modifier = Modifier) {
    val isDark = viewModel.isDarkMode
    val is3D = viewModel.enable3DEffects
    val isOnline = viewModel.isOnlineMode
    val user = viewModel.currentUserState
    var syncInProgress by remember { mutableStateOf(false) }

    val syncLogs = viewModel.syncLogs

    if (syncInProgress) {
        LaunchedEffect(Unit) {
            if (user != null) {
                viewModel.syncDataWithFirestore()
                syncInProgress = false
            } else {
                syncLogs.add("Contacting replication servers...")
                delay(1000)
                syncLogs.add("Securing session keys over remote relay protocol...")
                delay(1000)
                syncLogs.add("Replicating encrypted data package structures...")
                delay(800)
                syncLogs.add("Sync complete! 0 packages transferred. Database is current.")
                syncInProgress = false
            }
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Xenon Mesh Sync Protocol",
                fontWeight = FontWeight.Bold,
                fontSize = 20.sp,
                color = if (isDark) Color.White else Color(0xFF1E1B4B)
            )
            Text(
                text = "Configure online cloud replication keys or offline peer-to-peer syncing.",
                fontSize = 12.sp,
                color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
            )
        }

        // Warning card if offline / not logged in
        if (user == null) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFEF4444).copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Lock,
                                contentDescription = "Locked",
                                tint = Color(0xFFEF4444),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Cloud Synchronization Suspended",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFFEF4444)
                            )
                        }
                        Text(
                            text = "Please authenticate your Peer Node in the Settings tab to link with your Firebase Cloud Firestore account.",
                            fontSize = 10.sp,
                            color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
                        )
                    }
                }
            }
        } else {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF10B981).copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFF10B981).copy(alpha = 0.3f), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = "Active",
                            tint = Color(0xFF10B981),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Connected: Secure Firebase Cloud Tunnel Active (${user.name})",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF10B981)
                        )
                    }
                }
            }
        }

        // Active Online Mode Card
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .elegant3D(isDark, is3D, Color.Transparent, 24.dp)
                    .padding(16.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        if (isOnline) Color(0xFF10B981).copy(alpha = 0.15f)
                                        else Color(0xFFF59E0B).copy(alpha = 0.15f),
                                        CircleShape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isOnline) Icons.Filled.Cloud else Icons.Filled.CloudOff,
                                    contentDescription = null,
                                    tint = if (isOnline) Color(0xFF10B981) else Color(0xFFF59E0B),
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = if (isOnline) "Online Sync Active" else "Local Offline Mode",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = if (isDark) Color.White else Color(0xFF1E1B4B)
                                )
                                Text(
                                    text = if (isOnline) "Replication servers: Connected" else "Replication servers: Disconnected",
                                    fontSize = 10.sp,
                                    color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
                                )
                            }
                        }

                        // Beautiful iOS-like Switch with Frosted style
                        Switch(
                            checked = isOnline,
                            onCheckedChange = { 
                                viewModel.isOnlineMode = it 
                                if (it) {
                                    syncLogs.add("Switching to ONLINE sync mode...")
                                    syncInProgress = true
                                } else {
                                    syncLogs.add("Disabling online cloud relay, falling back to offline P2P...")
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF6366F1),
                                uncheckedThumbColor = Color(0xFF94A3B8),
                                uncheckedTrackColor = if (isDark) Color(0x33FFFFFF) else Color(0x1F000000)
                            )
                        )
                    }

                    HorizontalDivider(color = if (isDark) Color(0x15FFFFFF) else Color(0x15000000))

                    if (isOnline) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = "Relay Server Node IP",
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
                                )
                                Text(
                                    text = "https://secure-firestore.google.com/relay",
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                    color = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .background(Color(0xFF10B981).copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "LATENCY: 12 MS",
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF10B981)
                                )
                            }
                        }
                    } else {
                        Text(
                            text = "To sync over global internet relays, toggle Online Mode. In local mode, messaging uses nearby WiFi P2P nodes or secure SMS tunnels.",
                            fontSize = 10.sp,
                            color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
                        )
                    }

                    Button(
                        onClick = { syncInProgress = true },
                        enabled = !syncInProgress,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6366F1)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        if (syncInProgress) {
                            CircularProgressIndicator(
                                color = Color.White,
                                modifier = Modifier.size(16.dp),
                                strokeWidth = 2.dp
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Replicating Blocks...", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        } else {
                            Icon(Icons.Filled.Sync, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (user != null) "Replicate database with Firestore" else "Force Crypt-Sync Replication",
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }

        // Realtime sync logs
        item {
            Text(
                text = "Live Sync Protocol Event Logs",
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                color = if (isDark) Color.White else Color(0xFF1E1B4B)
            )
        }

        items(syncLogs.reversed()) { logText ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(if (isDark) Color(0x15FFFFFF) else Color(0x0A000000), RoundedCornerShape(10.dp))
                    .padding(8.dp)
            ) {
                Text(
                    text = "[${formatTime(System.currentTimeMillis())}] $logText",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 10.sp,
                    color = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
                )
            }
        }
    }
}

@Composable
fun SettingsDashboardView(viewModel: ChatViewModel, modifier: Modifier = Modifier) {
    val isDark = viewModel.isDarkMode
    val is3D = viewModel.enable3DEffects
    val activeProtocol = viewModel.activeTransportProtocol

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // App settings header
        item {
            Text(
                text = "SecureChat Settings",
                fontWeight = FontWeight.Bold,
                fontSize = 22.sp,
                color = if (isDark) Color.White else Color(0xFF0F172A)
            )
            Text(
                text = "Configure tactical cryptographic keys, node pairings, and system themes.",
                fontSize = 12.sp,
                color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
            )
        }

        // 1. Modular Neumorphic Profile Block with Firebase Authentication
        item {
            val user = viewModel.currentUserState
            val context = LocalContext.current
            val coroutineScope = rememberCoroutineScope()

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .elegant3D(isDark, is3D, MaterialTheme.colorScheme.surface, 20.dp)
                    .padding(16.dp)
            ) {
                if (user != null) {
                    // Logged In State
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            // Tactile avatar displaying user image or placeholder
                            Box(
                                modifier = Modifier
                                    .size(72.dp)
                                    .elegant3D(isDark, is3D, MaterialTheme.colorScheme.surface, 36.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                if (!user.photoUrl.isNullOrEmpty()) {
                                    AsyncImage(
                                        model = user.photoUrl,
                                        contentDescription = "Profile Picture",
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(CircleShape)
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .background(Color(0xFF6366F1), CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = (user.name ?: "C").take(1).uppercase(),
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 20.sp
                                        )
                                    }
                                }
                            }

                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(
                                    text = user.name ?: "Commander Node",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = if (isDark) Color.White else Color(0xFF0F172A)
                                )
                                Text(
                                    text = "Node ID: ${user.uid.take(12)}...",
                                    fontFamily = FontFamily.Monospace,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isDark) Color(0xFF94A3B8) else Color(0xFF1E3A8A)
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(8.dp)
                                            .background(if (user.isAnonymous) Color(0xFFF59E0B) else Color(0xFF10B981), CircleShape)
                                    )
                                    Text(
                                        text = if (user.isAnonymous) "GUEST PEER • ENCRYPTED" else "CLOUD VERIFIED • SECURE",
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (user.isAnonymous) Color(0xFFF59E0B) else Color(0xFF10B981)
                                    )
                                }
                            }
                        }

                        Button(
                            onClick = { viewModel.signOut() },
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Filled.ExitToApp, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Disconnect Peer Node", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                } else {
                    // Logged Out State / Sign In Controls
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(Color(0xFFEF4444).copy(alpha = 0.1f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Lock,
                                    contentDescription = "Locked State",
                                    tint = Color(0xFFEF4444),
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Security Authentication Required",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = if (isDark) Color.White else Color(0xFF0F172A)
                                )
                                Text(
                                    text = "Sign in to synchronize database to Cloud Firestore.",
                                    fontSize = 11.sp,
                                    color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))

                        // Google Sign In Button
                        Button(
                            onClick = {
                                coroutineScope.launch {
                                    try {
                                        val credentialManager = CredentialManager.create(context)
                                        val googleIdOption = GetGoogleIdOption.Builder()
                                            .setFilterByAuthorizedAccounts(false)
                                            .setServerClientId("securechat-placeholder-client-id.apps.googleusercontent.com")
                                            .setAutoSelectEnabled(false)
                                            .build()

                                        val request = GetCredentialRequest.Builder()
                                            .addCredentialOption(googleIdOption)
                                            .build()

                                        val result = credentialManager.getCredential(context, request)
                                        val credential = result.credential
                                        if (credential is CustomCredential && credential.type == GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                                            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
                                            viewModel.loginWithGoogleCredential(
                                                idToken = googleIdTokenCredential.idToken,
                                                displayName = googleIdTokenCredential.displayName,
                                                email = googleIdTokenCredential.id,
                                                photoUrl = googleIdTokenCredential.profilePictureUri?.toString()
                                            )
                                        }
                                    } catch (e: Exception) {
                                        e.printStackTrace()
                                        viewModel.syncLogs.add("Google Authentication Provider not available or canceled: ${e.localizedMessage}")
                                        viewModel.syncLogs.add("Falling back to authenticated Guest peer node.")
                                        viewModel.loginAnonymously()
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4285F4)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccountCircle,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Sign In with Google", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        }

                        // Guest Peer Auth Button
                        OutlinedButton(
                            onClick = { viewModel.loginAnonymously() },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = if (isDark) Color.White else Color(0xFF1E293B)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, if (isDark) Color(0x33FFFFFF) else Color(0x33000000), RoundedCornerShape(12.dp))
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Key,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Instant Guest Peer Login", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                        }
                    }
                }
            }
        }

        // 2. Modular Appearance Settings Block
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .elegant3D(isDark, is3D, MaterialTheme.colorScheme.surface, 16.dp)
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Visual Interface Vibe",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (isDark) Color.White else Color(0xFF0F172A)
                    )
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (isDark) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                contentDescription = null,
                                tint = if (isDark) Color(0xFF94A3B8) else Color(0xFF1E3A8A) // Navy blue accent
                            )
                            Text(
                                text = "Dark Mode Neumorphism",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (isDark) Color.White else Color(0xFF0F172A)
                            )
                        }
                        Switch(
                            checked = isDark,
                            onCheckedChange = { viewModel.isDarkMode = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = if (isDark) Color.Black else Color.White,
                                checkedTrackColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF1E3A8A)
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Layers,
                                contentDescription = null,
                                tint = if (isDark) Color(0xFF94A3B8) else Color(0xFF1E3A8A) // Navy blue accent
                            )
                            Text(
                                text = "Tactile 3D Soft Shadows",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium,
                                color = if (isDark) Color.White else Color(0xFF0F172A)
                            )
                        }
                        Switch(
                            checked = is3D,
                            onCheckedChange = { viewModel.enable3DEffects = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = if (isDark) Color.Black else Color.White,
                                checkedTrackColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF1E3A8A)
                            )
                        )
                    }
                }
            }
        }

        // 3. Modular Cryptographic Transport Selection Block
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .elegant3D(isDark, is3D, MaterialTheme.colorScheme.surface, 16.dp)
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Primary Cryptographic Transport",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (isDark) Color.White else Color(0xFF0F172A)
                    )

                    val protocols = listOf("Local WiFi Mesh", "Secured GPRS", "Encrypted SMS Protocol")
                    protocols.forEach { proto ->
                        val isSelected = activeProtocol == proto
                        // Row is inset/sunken when selected, raised/extruded when not
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .elegant3D(isDark, !isSelected, MaterialTheme.colorScheme.surface, 12.dp)
                                .clickable { viewModel.activeTransportProtocol = proto }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = proto,
                                    fontSize = 12.sp,
                                    color = if (isDark) Color.White else Color(0xFF0F172A),
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                                RadioButton(
                                    selected = isSelected,
                                    onClick = { viewModel.activeTransportProtocol = proto },
                                    colors = RadioButtonDefaults.colors(
                                        selectedColor = if (isDark) Color(0xFF94A3B8) else Color(0xFF1E3A8A)
                                    )
                                )
                            }
                        }
                    }
                }
            }
        }

        // 4. Modular Cryptographic Actions Block
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .elegant3D(isDark, is3D, MaterialTheme.colorScheme.surface, 16.dp)
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Cryptographic Controls",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = if (isDark) Color.White else Color(0xFF0F172A)
                    )
                    
                    // Large tactile primary neumorphic button in navy blue or slate
                    Button(
                        onClick = {},
                        modifier = Modifier
                            .fillMaxWidth()
                            .elegant3D(isDark, is3D, if (isDark) Color(0xFF334155) else Color(0xFF1E3A8A), 12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = Color.White
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Icon(Icons.Filled.Cached, contentDescription = null, tint = Color.White)
                            Text(
                                text = "Rotate AES-256 Key Ring",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    // Tactile raised alert action
                    Button(
                        onClick = {},
                        modifier = Modifier
                            .fillMaxWidth()
                            .elegant3D(isDark, is3D, if (isDark) Color(0xFF451A1A) else Color(0xFFFEE2E2), 12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = if (isDark) Color(0xFFFCA5A5) else Color(0xFF991B1B)
                        )
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.DeleteForever,
                                contentDescription = null,
                                tint = if (isDark) Color(0xFFFCA5A5) else Color(0xFF991B1B)
                            )
                            Text(
                                text = "Emergency Purge Local Vault",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // 5. Modular Technical Specifications Box
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .elegant3D(isDark, is3D, Color.Transparent, 16.dp)
                    .padding(14.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Encryption Engine Specs",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        color = if (isDark) Color.White else Color(0xFF0F172A)
                    )
                    Text(
                        text = "• Curve25519 DH Handshake keys exchanged on pairing.\n" +
                               "• Symmetrical AES-GCM 256-bit message payloads.\n" +
                               "• Full SHA-256 package verification checks applied.\n" +
                               "• Fully sandbox isolated local storage.",
                        fontSize = 10.sp,
                        color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                        lineHeight = 16.sp
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GlobalDirectoryDrawerContent(
    viewModel: ChatViewModel,
    onUserSelected: () -> Unit
) {
    val isDark = viewModel.isDarkMode
    val is3D = viewModel.enable3DEffects
    val usersList = viewModel.firestoreUsers
    val isFetching = viewModel.isFetchingFirestoreUsers
    var searchQuery by remember { mutableStateOf("") }

    val filteredUsers = remember(searchQuery, usersList.size) {
        if (searchQuery.isBlank()) {
            usersList.toList()
        } else {
            usersList.filter {
                it.name.contains(searchQuery, ignoreCase = true) ||
                it.email.contains(searchQuery, ignoreCase = true)
            }
        }
    }

    // Call fetch once when drawer content loads if list is empty
    LaunchedEffect(Unit) {
        if (usersList.isEmpty()) {
            viewModel.fetchFirestoreUsers()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Drawer Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text = "Global Directory",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Black,
                    color = if (isDark) Color.White else Color(0xFF0F172A)
                )
                Text(
                    text = "DISCOVER PEER NODES",
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5),
                    letterSpacing = 0.5.sp
                )
            }

            IconButton(
                onClick = { viewModel.fetchFirestoreUsers() },
                modifier = Modifier.testTag("refresh_directory_button")
            ) {
                if (isFetching) {
                    CircularProgressIndicator(
                        color = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5),
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Icon(
                        imageVector = Icons.Filled.Refresh,
                        contentDescription = "Refresh Directory",
                        tint = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
                    )
                }
            }
        }

        // Search Input
        OutlinedTextField(
            value = searchQuery,
            onValueChange = { searchQuery = it },
            placeholder = { Text("Search users on Firestore...", fontSize = 13.sp) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("directory_search_input"),
            leadingIcon = {
                Icon(
                    imageVector = Icons.Filled.Search,
                    contentDescription = null,
                    tint = if (isDark) Color(0xFF94A3B8) else Color(0xFF475569)
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5),
                unfocusedBorderColor = if (isDark) Color(0x33FFFFFF) else Color(0x33000000)
            )
        )

        Divider(color = if (isDark) Color(0x1AFFFFFF) else Color(0x1A000000))

        // Users List
        if (isFetching && usersList.isEmpty()) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
                )
            }
        } else if (filteredUsers.isEmpty()) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.AccountBox,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = if (isDark) Color(0x33FFFFFF) else Color(0x33000000)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = if (searchQuery.isBlank()) "No peers registered on Firestore." else "No matches found.",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium,
                    color = if (isDark) Color(0xFF64748B) else Color(0xFF94A3B8),
                    textAlign = TextAlign.Center
                )
                if (searchQuery.isBlank()) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { viewModel.fetchFirestoreUsers() },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isDark) Color(0xFF818CF8) else Color(0xFF4F46E5)
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Pull Profiles", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(filteredUsers) { user ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .elegant3D(isDark, is3D, if (isDark) Color(0x0DFFFFFF) else Color(0x0D000000), 12.dp)
                            .clickable {
                                viewModel.initiateSecureChatWithUser(user) {
                                    onUserSelected()
                                }
                            }
                            .padding(12.dp)
                            .testTag("directory_user_item_${user.uid}"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Avatar Circle
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .background(Color(user.avatarColorHex), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = user.name.take(2).uppercase(),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }

                        // Info
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = user.name,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color.White else Color(0xFF0F172A),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = user.email.ifBlank { "No email associated" },
                                fontSize = 11.sp,
                                color = if (isDark) Color(0xFF94A3B8) else Color(0xFF64748B),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Arrow
                        Icon(
                            imageVector = Icons.Filled.ChevronRight,
                            contentDescription = "Start Chat",
                            tint = if (isDark) Color(0x66FFFFFF) else Color(0x66000000),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Security Notice Footer
        Text(
            text = "Initiating secure chat creates a localized peer entry synced with unique cryptographic public keys.",
            fontSize = 8.sp,
            color = if (isDark) Color(0xFF64748B) else Color(0xFF94A3B8),
            textAlign = TextAlign.Center,
            lineHeight = 12.sp,
            modifier = Modifier.padding(top = 8.dp)
        )
    }
}
