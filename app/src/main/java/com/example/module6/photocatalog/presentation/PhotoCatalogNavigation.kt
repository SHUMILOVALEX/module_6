package com.example.module6.photocatalog.presentation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.module6.photocatalog.presentation.photodetail.PhotoDetailScreen
import com.example.module6.photocatalog.presentation.photolist.PhotoListScreen

sealed class PhotoCatalogRoute(val route: String) {
    data object PhotoList : PhotoCatalogRoute("photo_list")
    data object PhotoDetail : PhotoCatalogRoute("photo_detail/{photoId}") {
        fun createRoute(photoId: String) = "photo_detail/$photoId"
    }
}

@Composable
fun PhotoCatalogNavigation(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = PhotoCatalogRoute.PhotoList.route
    ) {
        composable(PhotoCatalogRoute.PhotoList.route) {
            PhotoListScreen(
                onPhotoClick = { photoId ->
                    navController.navigate(PhotoCatalogRoute.PhotoDetail.createRoute(photoId))
                }
            )
        }
        
        composable(
            route = PhotoCatalogRoute.PhotoDetail.route,
            arguments = listOf(
                navArgument("photoId") { type = NavType.StringType }
            )
        ) {
            PhotoDetailScreen(
                onBackClick = { navController.popBackStack() }
            )
        }
    }
}
