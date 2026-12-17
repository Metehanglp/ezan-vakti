package com.ezanvakti.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ezanvakti.app.ui.navigation.Screen
import com.ezanvakti.app.ui.screens.*
import com.ezanvakti.app.ui.theme.EzanVaktiTheme
import com.ezanvakti.app.ui.theme.NavyDark
import com.ezanvakti.app.ui.theme.OrangePrimary
import com.ezanvakti.app.ui.viewmodel.MainViewModel
import com.ezanvakti.app.ui.viewmodel.ProViewModel
import kotlinx.coroutines.delay

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val vm: MainViewModel = viewModel()
            val proVm: ProViewModel = viewModel()
            val prefs by vm.prefs.collectAsState()
            var showAnimatedSplash by remember { mutableStateOf(true) }

            LaunchedEffect(Unit) {
                delay(900)
                showAnimatedSplash = false
            }

            EzanVaktiTheme(
                themeMode = prefs.themeMode,
                accentColor = Color(prefs.accentHex),
                fontScale = prefs.fontScale
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    EzanVaktiMainShell(viewModel = vm, proVm = proVm)

                    AnimatedVisibility(
                        visible = showAnimatedSplash,
                        enter = fadeIn(),
                        exit = fadeOut()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(OrangePrimary),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_launcher_foreground),
                                    contentDescription = "Ezan Vakti",
                                    tint = Color.Unspecified,
                                    modifier = Modifier.size(128.dp)
                                )
                                Spacer(Modifier.height(12.dp))
                                Text(
                                    text = "Ezan Vakti",
                                    color = Color.White,
                                    style = MaterialTheme.typography.headlineMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Namaz • Kur'an • İslami Yaşam",
                                    color = NavyDark,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.Medium
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

private data class BottomNavItem(val screen: Screen, val icon: ImageVector)

@Composable
private fun EzanVaktiMainShell(viewModel: MainViewModel, proVm: ProViewModel) {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination

    val bottomItems = listOf(
        BottomNavItem(Screen.Home, Icons.Rounded.Home),
        BottomNavItem(Screen.PrayerTimes, Icons.Rounded.AccessTimeFilled),
        BottomNavItem(Screen.Quran, Icons.Rounded.MenuBook),
        BottomNavItem(Screen.Qibla, Icons.Rounded.Explore),
        BottomNavItem(Screen.Profile, Icons.Rounded.Person)
    )

    val showBottomBar = bottomItems.any { it.screen.route == currentDestination?.route }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    bottomItems.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any { it.route == item.screen.route } == true
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (item.screen.route == Screen.Home.route) {
                                    navController.popBackStack(Screen.Home.route, inclusive = false)
                                } else if (currentDestination?.route != item.screen.route) {
                                    navController.navigate(item.screen.route) {
                                        popUpTo(Screen.Home.route) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.screen.title) },
                            label = { Text(item.screen.title, maxLines = 1) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(viewModel = viewModel, onNavigate = { navController.navigate(it) })
            }
            composable(Screen.PrayerTimes.route) {
                PrayerTimesScreen(viewModel = viewModel)
            }
            composable(Screen.Quran.route) {
                QuranScreen(viewModel = viewModel)
            }
            composable(Screen.Qibla.route) {
                QiblaScreen(viewModel = viewModel)
            }
            composable(Screen.Profile.route) {
                ProfileAndMoreScreen(viewModel = viewModel, onNavigate = { navController.navigate(it) })
            }
            composable(Screen.Zikirmatik.route) {
                ZikirmatikScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
            }
            composable(Screen.DuasHadiths.route) {
                DuasAndHadithsScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
            }
            composable(Screen.Esma.route) {
                EsmaScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
            }
            composable(Screen.CalendarRamadan.route) {
                CalendarAndRamadanScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
            }
            composable(Screen.Weather.route) {
                WeatherScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
            }
            composable(Screen.Zakat.route) {
                ZakatScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.NearbyMosques.route) {
                NearbyMosquesScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
            }
            composable(Screen.KaabaLive.route) {
                KaabaLiveScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.AmelDefteri.route) {
                AmelDefteriScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
            }
            composable(Screen.Reminders.route) {
                RemindersScreen(viewModel = viewModel, onBack = { navController.popBackStack() })
            }
            composable(Screen.CommunityFeatures.route) {
                CommunityFeaturesScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.GlobalSearch.route) {
                GlobalSearchScreen(
                    onNavigate = { navController.navigate(it) },
                    onOpenSurah = { viewModel.openSurah(it) },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.AiAssistant.route) {
                AiAssistantScreen(proVm = proVm, onBack = { navController.popBackStack() })
            }
            composable(Screen.KazaTracker.route) {
                KazaTrackerScreen(proVm = proVm, onBack = { navController.popBackStack() })
            }
            composable(Screen.Memorization.route) {
                MemorizationScreen(mainVm = viewModel, proVm = proVm, onBack = { navController.popBackStack() })
            }
            composable(Screen.WordByWord.route) {
                WordByWordQuranScreen(proVm = proVm, onBack = { navController.popBackStack() })
            }
            composable(Screen.SleepMode.route) {
                SleepModeScreen(proVm = proVm, onBack = { navController.popBackStack() })
            }
            composable(Screen.Quiz.route) {
                QuizScreen(proVm = proVm, onBack = { navController.popBackStack() })
            }
            composable(Screen.IslamicHistory.route) {
                IslamicHistoryScreen(proVm = proVm, onBack = { navController.popBackStack() })
            }
            composable(Screen.QiblaAr.route) {
                QiblaArScreen(mainVm = viewModel, onBack = { navController.popBackStack() })
            }
            composable(Screen.FamilyCalendar.route) {
                FamilyCalendarScreen(proVm = proVm, onBack = { navController.popBackStack() })
            }
            composable(Screen.RamadanCenter.route) {
                RamadanCenterScreen(mainVm = viewModel, proVm = proVm, onBack = { navController.popBackStack() })
            }
            composable(Screen.HalalPlaces.route) {
                HalalPlacesScreen(mainVm = viewModel, proVm = proVm, onBack = { navController.popBackStack() })
            }
            composable(Screen.VoiceDua.route) {
                VoiceDuaScreen(proVm = proVm, onBack = { navController.popBackStack() })
            }
            composable(Screen.StatisticsExport.route) {
                StatisticsExportScreen(mainVm = viewModel, proVm = proVm, onBack = { navController.popBackStack() })
            }
        }
    }
}
