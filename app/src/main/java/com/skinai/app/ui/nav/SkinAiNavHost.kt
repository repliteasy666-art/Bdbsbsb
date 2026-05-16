package com.skinai.app.ui.nav

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.skinai.app.AppContainer
import com.skinai.app.ui.screens.HomeScreen
import com.skinai.app.ui.screens.ProductsScreen
import com.skinai.app.ui.screens.ProgressScreen
import com.skinai.app.ui.screens.QuestionnaireScreen
import com.skinai.app.ui.screens.ResultsScreen
import com.skinai.app.ui.screens.RoutineScreen
import com.skinai.app.ui.screens.ScanScreen
import com.skinai.app.viewmodel.ProductsViewModel
import com.skinai.app.viewmodel.ResultsViewModel
import com.skinai.app.viewmodel.ScanViewModel

@Composable
fun SkinAiNavHost(container: AppContainer) {
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            HomeScreen(
                onScan = { nav.navigate(Routes.SCAN) },
                onQuestionnaire = { nav.navigate(Routes.QUESTIONNAIRE) },
                onRoutine = { nav.navigate(Routes.ROUTINE) },
                onProducts = { nav.navigate(Routes.PRODUCTS) },
                onProgress = { nav.navigate(Routes.PROGRESS) }
            )
        }

        composable(Routes.SCAN) {
            val vm: ScanViewModel = viewModel(factory = ScanViewModel.factory(container))
            ScanScreen(
                vm = vm,
                onAnalyzed = { id -> nav.navigate(Routes.results(id)) {
                    popUpTo(Routes.HOME)
                } },
                onBack = { nav.popBackStack() }
            )
        }

        composable(Routes.QUESTIONNAIRE) {
            val vm: ScanViewModel = viewModel(factory = ScanViewModel.factory(container))
            QuestionnaireScreen(
                onSubmit = { q ->
                    vm.analyze(faceBitmap = null, questionnaire = q)
                },
                onBack = { nav.popBackStack() }
            )
            // Auto-route on completion
            QuestionnaireFlowEffect(vm) { id -> nav.navigate(Routes.results(id)) { popUpTo(Routes.HOME) } }
        }

        composable(
            route = Routes.RESULTS,
            arguments = listOf(navArgument("profileId") {
                type = NavType.LongType
                defaultValue = -1L
            })
        ) { entry ->
            val id = entry.arguments?.getLong("profileId")?.takeIf { it >= 0 }
            val vm: ResultsViewModel = viewModel(factory = ResultsViewModel.factory(container))
            ResultsScreen(
                profileId = id,
                vm = vm,
                onSeeRoutine = { nav.navigate(Routes.ROUTINE) },
                onBack = { nav.popBackStack() }
            )
        }

        composable(Routes.ROUTINE) {
            val vm: ResultsViewModel = viewModel(factory = ResultsViewModel.factory(container))
            RoutineScreen(vm = vm, onBack = { nav.popBackStack() })
        }

        composable(Routes.PRODUCTS) {
            val vm: ProductsViewModel = viewModel(factory = ProductsViewModel.factory(container))
            ProductsScreen(vm = vm, onBack = { nav.popBackStack() })
        }

        composable(Routes.PROGRESS) {
            ProgressScreen(app = container, onBack = { nav.popBackStack() })
        }
    }
}

/**
 * Listens for [ScanViewModel.State.Done] inside the questionnaire route and
 * navigates to results when the analysis completes.
 */
@Composable
private fun QuestionnaireFlowEffect(
    vm: ScanViewModel,
    onDone: (Long) -> Unit
) {
    val state = vm.state
    androidx.compose.runtime.LaunchedEffect(Unit) {
        state.collect { s ->
            if (s is ScanViewModel.State.Done) {
                onDone(s.profileId)
                vm.reset()
            }
        }
    }
}
