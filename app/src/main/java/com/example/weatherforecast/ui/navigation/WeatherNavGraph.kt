package com.example.weatherforecast.ui.navigation

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.weatherforecast.di.LocalAppContainer
import com.example.weatherforecast.ui.screen.addcity.AddCityScreen
import com.example.weatherforecast.ui.screen.addcity.AddCityViewModel
import com.example.weatherforecast.ui.screen.citydetails.CityDetailsScreen
import com.example.weatherforecast.ui.screen.citydetails.CityDetailsViewModel
import com.example.weatherforecast.ui.screen.citylist.CityListScreen
import com.example.weatherforecast.ui.screen.citylist.CityListViewModel

@Composable
fun WeatherNavGraph(
    modifier: Modifier = Modifier,
) {
    val navController = rememberNavController()
    val appContainer = LocalAppContainer.current

    NavHost(
        navController = navController,
        startDestination = Screen.CityList.route,
        modifier = modifier,
    ) {
        composable(Screen.CityList.route) {
            val viewModel: CityListViewModel = viewModel(
                factory = CityListViewModel.factory(
                    savedCityRepository = appContainer.savedCityRepository,
                    forecastRepository = appContainer.forecastRepository,
                ),
            )
            CityListScreen(
                viewModel = viewModel,
                onAddCity = { navController.navigate(Screen.AddCity.route) },
                onOpenCity = { queryKey ->
                    navController.navigate(Screen.CityDetails.createRoute(queryKey))
                },
            )
        }

        composable(Screen.AddCity.route) {
            val viewModel: AddCityViewModel = viewModel(
                factory = AddCityViewModel.factory(
                    forecastRepository = appContainer.forecastRepository,
                    savedCityRepository = appContainer.savedCityRepository,
                ),
            )
            AddCityScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }

        composable(
            route = Screen.CityDetails.route,
            arguments = listOf(
                navArgument("queryKey") { type = NavType.StringType },
            ),
        ) { entry ->
            val encodedQueryKey = entry.arguments?.getString("queryKey").orEmpty()
            val queryKey = Uri.decode(encodedQueryKey)
            val viewModel: CityDetailsViewModel = viewModel(
                factory = CityDetailsViewModel.factory(
                    queryKey = queryKey,
                    savedCityRepository = appContainer.savedCityRepository,
                    forecastRepository = appContainer.forecastRepository,
                ),
            )
            CityDetailsScreen(
                viewModel = viewModel,
                onBack = { navController.popBackStack() },
            )
        }
    }
}
