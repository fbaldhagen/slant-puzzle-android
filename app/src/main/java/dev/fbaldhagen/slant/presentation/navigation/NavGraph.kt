package dev.fbaldhagen.slant.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import dev.fbaldhagen.slant.domain.model.Difficulty
import dev.fbaldhagen.slant.presentation.screen.game.GameScreen
import dev.fbaldhagen.slant.presentation.screen.menu.MenuScreen
import dev.fbaldhagen.slant.presentation.screen.stats.StatsScreen

sealed class Screen(val route: String) {
    data object Menu : Screen("menu")
    data object Game : Screen("game/{difficulty}") {
        fun createRoute(difficulty: String) = "game/$difficulty"
    }
    data object ContinueGame : Screen("game/continue")
    data object Stats : Screen("stats")
}

@Composable
fun SlantNavGraph(navController: NavHostController) {
    NavHost(
        navController = navController,
        startDestination = Screen.Menu.route
    ) {
        composable(Screen.Menu.route) {
            MenuScreen(
                onNewGame = { difficulty ->
                    navController.navigate(Screen.Game.createRoute(difficulty.name))
                },
                onContinueGame = {
                    navController.navigate(Screen.ContinueGame.route)
                },
                onStats = {
                    navController.navigate(Screen.Stats.route)
                }
            )
        }

        composable(
            route = Screen.Game.route,
            arguments = listOf(
                navArgument("difficulty") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val difficultyName = backStackEntry.arguments?.getString("difficulty") ?: "EASY"
            GameScreen(
                difficulty = Difficulty.valueOf(difficultyName),
                isContinuing = false,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.ContinueGame.route) {
            GameScreen(
                difficulty = null,
                isContinuing = true,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Stats.route) {
            StatsScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}