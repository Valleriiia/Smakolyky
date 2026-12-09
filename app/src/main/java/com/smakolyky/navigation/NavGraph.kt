package com.smakolyky.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.smakolyky.ui.screens.cooking.CookingScreen
import com.smakolyky.ui.screens.favorites.FavoritesScreen
import com.smakolyky.ui.screens.home.HomeScreen
import com.smakolyky.ui.screens.profile.ProfileScreen
import com.smakolyky.ui.screens.recipedetails.RecipeDetailsScreen
import com.smakolyky.ui.screens.search.SearchScreen
import com.smakolyky.ui.screens.shopping.ShoppingListScreen

@Composable
fun NavGraph(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Screen.Home.route) {
        composable(Screen.Home.route) {
            HomeScreen(
                onRecipeClick = { id -> navController.navigate(Screen.RecipeDetails.createRoute(id)) },
                onSearchClick = { navController.navigate(Screen.Search.route) },
            )
        }

        composable(Screen.Search.route) {
            SearchScreen(
                onRecipeClick = { id -> navController.navigate(Screen.RecipeDetails.createRoute(id)) },
                onBack = { navController.popBackStack() },
            )
        }

        composable(Screen.Favorites.route) {
            FavoritesScreen(onRecipeClick = { id -> navController.navigate(Screen.RecipeDetails.createRoute(id)) })
        }

        composable(Screen.ShoppingList.route) {
            ShoppingListScreen()
        }

        composable(Screen.Profile.route) {
            ProfileScreen()
        }

        composable(
            route = Screen.RecipeDetails.route,
            arguments = listOf(navArgument(Screen.RecipeDetails.ARG_RECIPE_ID) { type = NavType.StringType }),
        ) {
            RecipeDetailsScreen(
                onBack = { navController.popBackStack() },
                onStartCooking = { id -> navController.navigate(Screen.Cooking.createRoute(id)) },
                onLoginRequested = { navController.navigate(Screen.Profile.route) },
            )
        }

        composable(
            route = Screen.Cooking.route,
            arguments = listOf(navArgument(Screen.Cooking.ARG_RECIPE_ID) { type = NavType.StringType }),
        ) {
            CookingScreen(onBack = { navController.popBackStack() })
        }
    }
}

val BOTTOM_NAV_ROUTES =
    setOf(
        Screen.Home.route,
        Screen.Search.route,
        Screen.Favorites.route,
        Screen.ShoppingList.route,
        Screen.Profile.route,
    )
