package com.example.weatherforecast.ui.navigation

import android.net.Uri

sealed interface Screen {
    val route: String

    data object CityList : Screen {
        override val route: String = "city_list"
    }

    data object AddCity : Screen {
        override val route: String = "add_city"
    }

    data object CityDetails : Screen {
        override val route: String = "city_details/{queryKey}"

        fun createRoute(queryKey: String): String = "city_details/${Uri.encode(queryKey)}"
    }
}
