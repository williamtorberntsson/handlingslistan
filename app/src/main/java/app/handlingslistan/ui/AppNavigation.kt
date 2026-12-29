package app.handlingslistan.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.runtime.Composable
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.lifecycle.Lifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument

private const val NO_LIST = -1L
private const val FAST = 120 // ms
private const val MAIN = "main"
private const val CREATE = "create"
private const val LIST = "list/{listId}"
private const val ADD = "add/{listId}"

private fun NavBackStackEntry.isResumed() = lifecycle.currentState == Lifecycle.State.RESUMED

/** Goes back, or to the main page if the list was opened directly at app start. */
private fun NavHostController.backToMain() {
    if (previousBackStackEntry != null) {
        popBackStack()
    } else {
        navigate(MAIN) { popUpTo(graph.id) { inclusive = true } }
    }
}

@Composable
fun AppNavigation(resumeListId: Long?) {
    val nav = rememberNavController()
    val startListId = rememberSaveable { resumeListId ?: NO_LIST }

    NavHost(
        navController = nav,
        startDestination = if (startListId != NO_LIST) LIST else MAIN,
        // Quick transitions: a short fade with a small slide.
        enterTransition = { fadeIn(tween(FAST)) + slideInHorizontally(tween(FAST)) { it / 12 } },
        exitTransition = { fadeOut(tween(FAST)) },
        popEnterTransition = { fadeIn(tween(FAST)) },
        popExitTransition = { fadeOut(tween(FAST)) + slideOutHorizontally(tween(FAST)) { it / 12 } },
    ) {
        composable(MAIN) {
            MainScreen(
                onOpenList = { id -> nav.navigate("list/$id") { launchSingleTop = true } },
                onCreateList = { nav.navigate(CREATE) { launchSingleTop = true } },
            )
        }
        composable(CREATE) { entry ->
            CreateListScreen(
                // Back to the main page; the new list is shown there and is opened by tapping it.
                onCreated = { if (entry.isResumed()) nav.popBackStack() },
                onBack = { if (entry.isResumed()) nav.popBackStack() },
            )
        }
        composable(
            LIST,
            arguments = listOf(navArgument("listId") { type = NavType.LongType; defaultValue = startListId }),
        ) { entry ->
            val listId = entry.arguments?.getLong("listId") ?: NO_LIST
            BackHandler(enabled = nav.previousBackStackEntry == null) { nav.backToMain() }
            ListScreen(
                listId = listId,
                onBack = { if (entry.isResumed()) nav.backToMain() },
                onAddItem = { if (entry.isResumed()) nav.navigate("add/$listId") },
                onListGone = { if (entry.isResumed()) nav.backToMain() },
            )
        }
        composable(
            ADD,
            arguments = listOf(navArgument("listId") { type = NavType.LongType }),
        ) { entry ->
            val listId = entry.arguments?.getLong("listId") ?: NO_LIST
            AddItemScreen(
                listId = listId,
                onDone = { if (entry.isResumed()) nav.popBackStack() },
            )
        }
    }
}
