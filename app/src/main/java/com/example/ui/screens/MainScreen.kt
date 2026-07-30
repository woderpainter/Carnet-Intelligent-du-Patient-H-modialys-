package com.example.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MonitorWeight
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.Language
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.ui.components.PinPadDialog
import com.example.ui.navigation.Screen
import com.example.ui.navigation.drawerScreens
import com.example.ui.theme.DangerRed
import com.example.ui.theme.PrimaryOcean
import com.example.ui.theme.SecondaryWater
import com.example.ui.viewmodel.MainViewModel
import kotlinx.coroutines.launch

import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import com.example.ui.theme.GlassBorderColor

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    viewModel: MainViewModel
) {
    val isAuthenticated by viewModel.isAuthenticated.collectAsState()
    val isSecurityLocked by viewModel.isSecurityLocked.collectAsState()
    val currentLang by viewModel.currentLanguage.collectAsState()
    val isDarkTheme by viewModel.isDarkTheme.collectAsState()
    val alerts by viewModel.medicalAlerts.collectAsState()
    val profile by viewModel.profile.collectAsState()

    var currentScreen by remember { mutableStateOf<Screen>(Screen.Dashboard) }
    var showSecurityPinDialog by remember { mutableStateOf(false) }
    var showLanguageMenu by remember { mutableStateOf(false) }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    if (!isAuthenticated) {
        AuthScreen(
            viewModel = viewModel,
            onLoginSuccess = { currentScreen = Screen.Dashboard }
        )
        return
    }

    if (isSecurityLocked && showSecurityPinDialog) {
        PinPadDialog(
            onSuccess = {
                showSecurityPinDialog = false
                viewModel.setSecurityLock(false)
            },
            onDismiss = { showSecurityPinDialog = false }
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = MaterialTheme.colorScheme.surface,
                modifier = Modifier.width(310.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(16.dp)
                ) {
                    // Drawer Header (Frosted Ocean Gradient)
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = PrimaryOcean,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(50.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_app_icon_1785351223436),
                                    contentDescription = "Logo",
                                    modifier = Modifier.size(38.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = "${profile?.firstName ?: "Mohamed"} ${profile?.lastName ?: "Benali"}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
                                )
                                Text(
                                    text = profile?.dialysisCenterName ?: "Centre Saint-Luc",
                                    style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.8f))
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(drawerScreens) { sc ->
                            NavigationDrawerItem(
                                icon = {
                                    Icon(
                                        imageVector = sc.icon,
                                        contentDescription = null,
                                        tint = if (sc == Screen.Emergency) DangerRed else PrimaryOcean
                                    )
                                },
                                label = {
                                    Text(
                                        text = sc.getTitle(currentLang),
                                        fontWeight = if (currentScreen == sc) FontWeight.Bold else FontWeight.Medium,
                                        color = if (sc == Screen.Emergency) DangerRed else MaterialTheme.colorScheme.onSurface
                                    )
                                },
                                selected = currentScreen == sc,
                                onClick = {
                                    currentScreen = sc
                                    scope.launch { drawerState.close() }
                                },
                                shape = RoundedCornerShape(16.dp),
                                colors = NavigationDrawerItemDefaults.colors(
                                    selectedContainerColor = PrimaryOcean.copy(alpha = 0.12f)
                                )
                            )
                        }
                    }
                }
            }
        }
    ) {
        Scaffold(
            topBar = {
                val borderColor = GlassBorderColor
                TopAppBar(
                    modifier = Modifier.drawBehind {
                        val strokeWidth = 1.dp.toPx()
                        val y = size.height - strokeWidth / 2
                        drawLine(
                            color = borderColor,
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = strokeWidth
                        )
                    },
                    title = {
                        Text(
                            text = currentScreen.getTitle(currentLang),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                    },
                    navigationIcon = {
                        IconButton(onClick = { scope.launch { drawerState.open() } }) {
                            Icon(Icons.Default.Menu, contentDescription = "Menu")
                        }
                    },
                    actions = {
                        // Quick Multi-Language Switcher (FR, AR, EN)
                        Box {
                            IconButton(onClick = { showLanguageMenu = true }) {
                                Icon(
                                    imageVector = Icons.Default.Language,
                                    contentDescription = "Changer la langue",
                                    tint = PrimaryOcean
                                )
                            }

                            DropdownMenu(
                                expanded = showLanguageMenu,
                                onDismissRequest = { showLanguageMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("🇫🇷 Français ${if (currentLang == "fr") "✓" else ""}") },
                                    onClick = {
                                        viewModel.setLanguage("fr")
                                        showLanguageMenu = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("🇸🇦 العربية ${if (currentLang == "ar") "✓" else ""}") },
                                    onClick = {
                                        viewModel.setLanguage("ar")
                                        showLanguageMenu = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("🇬🇧 English ${if (currentLang == "en") "✓" else ""}") },
                                    onClick = {
                                        viewModel.setLanguage("en")
                                        showLanguageMenu = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("🇪🇸 Español ${if (currentLang == "es") "✓" else ""}") },
                                    onClick = {
                                        viewModel.setLanguage("es")
                                        showLanguageMenu = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("🇩🇪 Deutsch ${if (currentLang == "de") "✓" else ""}") },
                                    onClick = {
                                        viewModel.setLanguage("de")
                                        showLanguageMenu = false
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("🇮🇹 Italiano ${if (currentLang == "it") "✓" else ""}") },
                                    onClick = {
                                        viewModel.setLanguage("it")
                                        showLanguageMenu = false
                                    }
                                )
                            }
                        }

                        // Dark / Light Theme Toggle Button
                        IconButton(onClick = { viewModel.toggleDarkTheme(!isDarkTheme) }) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Default.LightMode else Icons.Default.DarkMode,
                                contentDescription = if (isDarkTheme) "Mode Clair" else "Mode Sombre",
                                tint = if (isDarkTheme) Color(0xFFFFB74D) else PrimaryOcean
                            )
                        }

                        // Nephrology AI Quick Button
                        IconButton(onClick = { currentScreen = Screen.AiAssistant }) {
                            Icon(Icons.Default.Psychology, contentDescription = "IA", tint = PrimaryOcean)
                        }

                        // Notification alert bell
                        IconButton(onClick = { currentScreen = Screen.Dashboard }) {
                            BadgedBox(
                                badge = {
                                    if (alerts.isNotEmpty()) {
                                        Badge(containerColor = DangerRed) {
                                            Text("${alerts.size}")
                                        }
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Notifications, contentDescription = "Alertes")
                            }
                        }

                        // Lock security button
                        IconButton(onClick = {
                            viewModel.setSecurityLock(true)
                            showSecurityPinDialog = true
                        }) {
                            Icon(Icons.Default.Lock, contentDescription = "Verrouiller", tint = SecondaryWater)
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                )
            },
            bottomBar = {
                val borderColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, borderColor),
                    shadowElevation = 12.dp
                ) {
                    NavigationBar(
                        containerColor = Color.Transparent,
                        tonalElevation = 0.dp,
                        modifier = Modifier.height(64.dp)
                    ) {
                        val bottomItems = listOf(
                            Screen.Dashboard,
                            Screen.Sessions,
                            Screen.Weight,
                            Screen.Medications,
                            Screen.Emergency
                        )

                        bottomItems.forEach { sc ->
                            val isSelected = currentScreen == sc
                            NavigationBarItem(
                                selected = isSelected,
                                onClick = { currentScreen = sc },
                                icon = {
                                    Icon(
                                        imageVector = sc.icon,
                                        contentDescription = sc.getTitle(currentLang),
                                        tint = if (sc == Screen.Emergency) DangerRed else if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                label = {
                                    Text(
                                        text = sc.getTitle(currentLang),
                                        fontSize = 10.sp,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                        color = if (sc == Screen.Emergency) DangerRed else if (isSelected) PrimaryOcean else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    indicatorColor = if (sc == Screen.Emergency) DangerRed.copy(alpha = 0.2f) else PrimaryOcean
                                )
                            )
                        }
                    }
                }
            }
        ) { padding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            ) {
                Crossfade(targetState = currentScreen, label = "screenTransition") { screen ->
                    when (screen) {
                        Screen.Dashboard -> DashboardScreen(viewModel = viewModel, onNavigate = { currentScreen = it })
                        Screen.Sessions -> SessionsScreen(viewModel = viewModel)
                        Screen.Weight, Screen.BP -> DailyVitalsScreen(viewModel = viewModel)
                        Screen.Fistula -> FistulaScreen(viewModel = viewModel, onNavigateEmergency = { currentScreen = Screen.Emergency })
                        Screen.Medications -> MedicationsScreen(viewModel = viewModel)
                        Screen.Labs -> LabsScreen(viewModel = viewModel)
                        Screen.Hydration -> HydrationScreen(viewModel = viewModel)
                        Screen.Nutrition -> NutritionScreen(viewModel = viewModel)
                        Screen.Calendar -> CalendarScreen(viewModel = viewModel)
                        Screen.Documents -> DocumentsScreen(viewModel = viewModel)
                        Screen.Messages -> MessagesScreen(viewModel = viewModel)
                        Screen.Emergency -> EmergencyScreen(viewModel = viewModel)
                        Screen.AiAssistant -> AiAssistantScreen(viewModel = viewModel)
                        Screen.Education -> EducationScreen(viewModel = viewModel)
                        Screen.Profile -> ProfileScreen(viewModel = viewModel)
                        Screen.Settings -> SettingsScreen(viewModel = viewModel)
                        Screen.Auth, Screen.History -> DashboardScreen(viewModel = viewModel, onNavigate = { currentScreen = it })
                    }
                }
            }
        }
    }
}
