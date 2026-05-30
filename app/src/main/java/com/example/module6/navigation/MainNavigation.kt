package com.example.module6.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.module6.photocatalog.presentation.photodetail.PhotoDetailScreen
import com.example.module6.photocatalog.presentation.photolist.PhotoListScreen
import com.example.module6.nobelprize.presentation.prizelist.NobelPrizeListScreen
import com.example.module6.nobelprize.presentation.prizedetail.NobelPrizeDetailScreen
import com.example.module6.auth.presentation.login.LoginScreen
import com.example.module6.auth.presentation.userlist.UserListScreen
import com.example.module6.auth.presentation.userdetail.UserDetailScreen
import com.example.module6.ble.presentation.BleScreen
import com.example.module6.nobelclient.presentation.NobelClientScreen

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    
    // Photo Catalog (Task 1)
    data object PhotoList : Screen("photo_list")
    data object PhotoDetail : Screen("photo_detail/{photoId}") {
        fun createRoute(photoId: String) = "photo_detail/$photoId"
    }
    
    // Nobel Prize (Task 2)
    data object NobelPrizeList : Screen("nobel_prize_list")
    data object NobelPrizeDetail : Screen("nobel_prize_detail/{year}/{category}") {
        fun createRoute(year: Int, category: String) = "nobel_prize_detail/$year/$category"
    }
    
    // Auth (Task 3)
    data object Login : Screen("login")
    data object UserList : Screen("user_list")
    data object UserDetail : Screen("user_detail/{userId}") {
        fun createRoute(userId: Int) = "user_detail/$userId"
    }
    
    // Nobel Client (Task 6)
    data object NobelClient : Screen("nobel_client")
    
    // BLE Heart Rate Monitor (Task 7)
    data object BleHeartRate : Screen("ble_heart_rate")
}

@Composable
fun MainNavigation(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToPhotoCatalog = { navController.navigate(Screen.PhotoList.route) },
                onNavigateToNobelPrize = { navController.navigate(Screen.NobelPrizeList.route) },
                onNavigateToAuth = { navController.navigate(Screen.Login.route) },
                onNavigateToNobelClient = { navController.navigate(Screen.NobelClient.route) },
                onNavigateToBle = { navController.navigate(Screen.BleHeartRate.route) }
            )
        }
        
        // Nobel Client (Task 6)
        composable(Screen.NobelClient.route) {
            NobelClientScreen(onBackClick = { navController.popBackStack() })
        }
        
        // BLE Heart Rate Monitor (Task 7)
        composable(Screen.BleHeartRate.route) {
            BleScreen(onBackClick = { navController.popBackStack() })
        }
        
        // Photo Catalog (Task 1)
        composable(Screen.PhotoList.route) {
            PhotoListScreen(
                onPhotoClick = { photoId ->
                    navController.navigate(Screen.PhotoDetail.createRoute(photoId))
                }
            )
        }
        
        composable(
            route = Screen.PhotoDetail.route,
            arguments = listOf(navArgument("photoId") { type = NavType.StringType })
        ) {
            PhotoDetailScreen(onBackClick = { navController.popBackStack() })
        }
        
        // Nobel Prize (Task 2)
        composable(Screen.NobelPrizeList.route) {
            NobelPrizeListScreen(
                onPrizeClick = { year, category ->
                    navController.navigate(Screen.NobelPrizeDetail.createRoute(year, category))
                },
                onBackClick = { navController.popBackStack() }
            )
        }
        
        composable(
            route = Screen.NobelPrizeDetail.route,
            arguments = listOf(
                navArgument("year") { type = NavType.IntType },
                navArgument("category") { type = NavType.StringType }
            )
        ) {
            NobelPrizeDetailScreen(onBackClick = { navController.popBackStack() })
        }
        
        // Auth (Task 3)
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Screen.UserList.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Screen.UserList.route) {
            UserListScreen(
                onUserClick = { userId ->
                    navController.navigate(Screen.UserDetail.createRoute(userId))
                },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
        
        composable(
            route = Screen.UserDetail.route,
            arguments = listOf(navArgument("userId") { type = NavType.IntType })
        ) {
            UserDetailScreen(
                onBackClick = { navController.popBackStack() },
                onLogout = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    onNavigateToPhotoCatalog: () -> Unit,
    onNavigateToNobelPrize: () -> Unit,
    onNavigateToAuth: () -> Unit,
    onNavigateToNobelClient: () -> Unit,
    onNavigateToBle: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Module 6 - Tasks") }
            )
        }
    ) { paddingValues ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                TaskCard(
                    title = "Task 1: Photo Catalog",
                    description = "Retrofit + Clean Architecture\nAPI: picsum.photos",
                    onClick = onNavigateToPhotoCatalog
                )
            }
            
            item {
                TaskCard(
                    title = "Task 2: Nobel Prize Laureates",
                    description = "Ktor Client + Clean Architecture\nAPI: nobelprize.org",
                    onClick = onNavigateToNobelPrize
                )
            }
            
            item {
                TaskCard(
                    title = "Task 3: Authorization",
                    description = "Ktor Client + DataStore\nAPI: dummyjson.com",
                    onClick = onNavigateToAuth
                )
            }
            
            item {
                TaskCard(
                    title = "Task 6: Nobel Client (Custom Server)",
                    description = "Ktor Client + Custom Ktor Server\nWith PostgreSQL & Favorites",
                    onClick = onNavigateToNobelClient
                )
            }
            
            item {
                TaskCard(
                    title = "Task 7: Heart Rate Monitor",
                    description = "Bluetooth Low Energy (BLE)\nHeart Rate Service",
                    onClick = onNavigateToBle
                )
            }
        }
    }
}

@Composable
private fun TaskCard(
    title: String,
    description: String,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
