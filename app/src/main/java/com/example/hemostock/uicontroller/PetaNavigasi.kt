package com.example.hemostock.uicontroller

import com.example.hemostock.view.BarNavigasi
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.hemostock.uicontroller.route.DestinasiAkun
import com.example.hemostock.uicontroller.route.DestinasiDashboard
import com.example.hemostock.uicontroller.route.DestinasiDetailKantong
import com.example.hemostock.uicontroller.route.DestinasiFormKantong
import com.example.hemostock.uicontroller.route.DestinasiGolongan
import com.example.hemostock.uicontroller.route.DestinasiKantong
import com.example.hemostock.uicontroller.route.DestinasiLogin
import com.example.hemostock.uicontroller.route.DestinasiLokasi
import com.example.hemostock.uicontroller.route.DestinasiMenuData
import com.example.hemostock.uicontroller.route.DestinasiRegister
import com.example.hemostock.uicontroller.route.DestinasiSplash
import com.example.hemostock.uicontroller.route.DestinasiSumber
import com.example.hemostock.view.HalamanAksesDitolak
import com.example.hemostock.view.HalamanAkun
import com.example.hemostock.view.HalamanDashboard
import com.example.hemostock.view.HalamanDetailKantong
import com.example.hemostock.view.HalamanFormKantong
import com.example.hemostock.view.HalamanGolongan
import com.example.hemostock.view.HalamanKantong
import com.example.hemostock.view.HalamanLogin
import com.example.hemostock.view.HalamanLokasi
import com.example.hemostock.view.HalamanMenuData
import com.example.hemostock.view.HalamanRegister
import com.example.hemostock.view.HalamanSplash
import com.example.hemostock.view.HalamanSumber
import com.example.hemostock.view.appContainer

private fun NavHostController.pindahTab(rute: String) {
    navigate(rute) {
        popUpTo(DestinasiDashboard.route) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

private fun NavHostController.goToLogin() {
    navigate(DestinasiLogin.route) { popUpTo(0) { inclusive = true } }
}

@Composable
fun PetaNavigasi(modifier: Modifier = Modifier) {
    val nav = rememberNavController()
    val c = appContainer()
    val user by c.session.user.collectAsState()
    val isAdmin = user?.isAdmin == true

    LaunchedEffect(Unit) {
        c.session.expired.collect { nav.goToLogin() }
    }

    NavHost(navController = nav, startDestination = DestinasiSplash.route, modifier = modifier) {
        composable(DestinasiSplash.route) {
            HalamanSplash(
                onLoggedIn = { nav.navigate(DestinasiDashboard.route) { popUpTo(DestinasiSplash.route) { inclusive = true } } },
                onNeedLogin = { nav.navigate(DestinasiLogin.route) { popUpTo(DestinasiSplash.route) { inclusive = true } } },
            )
        }
        composable(DestinasiLogin.route) {
            HalamanLogin(
                onLoggedIn = { nav.navigate(DestinasiDashboard.route) { popUpTo(DestinasiLogin.route) { inclusive = true } } },
                onRegister = { nav.navigate(DestinasiRegister.route) },
            )
        }
        composable(DestinasiRegister.route) {
            HalamanRegister(
                onRegistered = { nav.popBackStack() },
                onBackToLogin = { nav.popBackStack() },
            )
        }
        composable(DestinasiDashboard.route) {
            HalamanDashboard(
                onKantong = { nav.pindahTab(DestinasiKantong.route) },
                onTambahKantong = { nav.navigate(DestinasiFormKantong.buat()) },
                onData = { nav.pindahTab(DestinasiMenuData.route) },
                onAkun = { nav.pindahTab(DestinasiAkun.route) },
                bottomBar = { BarNavigasi(DestinasiDashboard.route, isAdmin) { nav.pindahTab(it) } },
                onLogout = {
                    c.repositoryAuth.logout()
                    nav.goToLogin()
                },
            )
        }
        composable(DestinasiKantong.route) {
            HalamanKantong(
                onBack = { nav.popBackStack() },
                onDetail = { nav.navigate(DestinasiDetailKantong.buat(it)) },
                onAdd = { nav.navigate(DestinasiFormKantong.buat()) },
                onEdit = { nav.navigate(DestinasiFormKantong.buat(it)) },
                bottomBar = { BarNavigasi(DestinasiKantong.route, isAdmin) { nav.pindahTab(it) } },
            )
        }
        composable(
            DestinasiDetailKantong.routeWithArgs,
            arguments = listOf(navArgument(DestinasiDetailKantong.ARG_ID) { type = NavType.IntType }),
        ) { entry ->
            HalamanDetailKantong(
                id = entry.arguments?.getInt(DestinasiDetailKantong.ARG_ID) ?: -1,
                onBack = { nav.popBackStack() },
                onEdit = { nav.navigate(DestinasiFormKantong.buat(it)) },
            )
        }
        composable(
            DestinasiFormKantong.routeWithArgs,
            arguments = listOf(navArgument(DestinasiFormKantong.ARG_ID) { type = NavType.IntType; defaultValue = -1 }),
        ) { entry ->
            val id = entry.arguments?.getInt(DestinasiFormKantong.ARG_ID) ?: -1
            HalamanFormKantong(id = id.takeIf { it > 0 }, onBack = { nav.popBackStack() })
        }

        composable(DestinasiMenuData.route) {
            if (isAdmin) {
                HalamanMenuData(
                    onBack = { nav.popBackStack() },
                    onGolongan = { nav.navigate(DestinasiGolongan.route) },
                    onLokasi = { nav.navigate(DestinasiLokasi.route) },
                    onSumber = { nav.navigate(DestinasiSumber.route) },
                    bottomBar = { BarNavigasi(DestinasiMenuData.route, isAdmin) { nav.pindahTab(it) } },
                )
            } else {
                HalamanAksesDitolak { nav.popBackStack() }
            }
        }
        composable(DestinasiGolongan.route) {
            if (isAdmin) {
                HalamanGolongan(
                    onBack = { nav.popBackStack() },
                    bottomBar = { BarNavigasi(DestinasiMenuData.route, isAdmin) { nav.pindahTab(it) } },
                )
            } else HalamanAksesDitolak { nav.popBackStack() }
        }
        composable(DestinasiLokasi.route) {
            if (isAdmin) {
                HalamanLokasi(
                    onBack = { nav.popBackStack() },
                    bottomBar = { BarNavigasi(DestinasiMenuData.route, isAdmin) { nav.pindahTab(it) } },
                )
            } else HalamanAksesDitolak { nav.popBackStack() }
        }
        composable(DestinasiSumber.route) {
            if (isAdmin) {
                HalamanSumber(
                    onBack = { nav.popBackStack() },
                    bottomBar = { BarNavigasi(DestinasiMenuData.route, isAdmin) { nav.pindahTab(it) } },
                )
            } else HalamanAksesDitolak { nav.popBackStack() }
        }
        composable(DestinasiAkun.route) {
            if (isAdmin) {
                HalamanAkun(
                    onBack = { nav.popBackStack() },
                    bottomBar = { BarNavigasi(DestinasiAkun.route, isAdmin) { nav.pindahTab(it) } },
                )
            } else HalamanAksesDitolak { nav.popBackStack() }
        }
    }
}