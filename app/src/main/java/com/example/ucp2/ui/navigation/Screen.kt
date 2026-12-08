package com.example.ucp2.ui.navigation

sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object HewanList : Screen("hewan_list")
    data object HewanDetail : Screen("hewan_detail/{hewanId}") {
        fun createRoute(hewanId: Int) = "hewan_detail/$hewanId"
    }
    data object HewanAdd : Screen("hewan_add")
    data object HewanEdit : Screen("hewan_edit/{hewanId}") {
        fun createRoute(hewanId: Int) = "hewan_edit/$hewanId"
    }
}
