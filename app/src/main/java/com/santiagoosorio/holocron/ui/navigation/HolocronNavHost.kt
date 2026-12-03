package com.santiagoosorio.holocron.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.santiagoosorio.holocron.HolocronApp
import com.santiagoosorio.holocron.ui.detalle.DetalleScreen
import com.santiagoosorio.holocron.ui.detalle.DetalleViewModel
import com.santiagoosorio.holocron.ui.home.HomeScreen
import com.santiagoosorio.holocron.ui.peliculas.PeliculasScreen
import com.santiagoosorio.holocron.ui.peliculas.PeliculasViewModel
import com.santiagoosorio.holocron.ui.personajes.PersonajesScreen
import com.santiagoosorio.holocron.ui.personajes.PersonajesViewModel

object HolocronDestinations {
    const val HOME_ROUTE = "home"
    const val PERSONAJES_ROUTE = "personajes"
    const val DETALLE_ROUTE = "detalle/{id}"
    const val PELICULAS_ROUTE = "peliculas"
}

@Composable
fun HolocronNavHost(
    navController: NavHostController = rememberNavController()
) {
    val context = LocalContext.current
    val repository = (context.applicationContext as HolocronApp).container.starWarsRepository

    NavHost(
        navController = navController,
        startDestination = HolocronDestinations.HOME_ROUTE
    ) {
        composable(HolocronDestinations.HOME_ROUTE) {
            HomeScreen(
                onNavigateToPersonajes = {
                    navController.navigate(HolocronDestinations.PERSONAJES_ROUTE)
                },
                onNavigateToPeliculas = {
                    navController.navigate(HolocronDestinations.PELICULAS_ROUTE)
                }
            )
        }

        composable(HolocronDestinations.PERSONAJES_ROUTE) {
            val personajesViewModel: PersonajesViewModel = viewModel(
                factory = PersonajesViewModel.Factory(repository)
            )
            PersonajesScreen(
                viewModel = personajesViewModel,
                onNavigateBack = { navController.popBackStack() },
                onPersonajeClick = { id ->
                    navController.navigate("detalle/$id")
                }
            )
        }

        composable(
            route = HolocronDestinations.DETALLE_ROUTE,
            arguments = listOf(
                navArgument("id") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            val personajeId = backStackEntry.arguments?.getString("id") ?: ""
            val detalleViewModel: DetalleViewModel = viewModel(
                factory = DetalleViewModel.Factory(repository)
            )
            DetalleScreen(
                personajeId = personajeId,
                viewModel = detalleViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(HolocronDestinations.PELICULAS_ROUTE) {
            val peliculasViewModel: PeliculasViewModel = viewModel(
                factory = PeliculasViewModel.Factory(repository)
            )
            PeliculasScreen(
                viewModel = peliculasViewModel,
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
