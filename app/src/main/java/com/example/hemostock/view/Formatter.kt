package com.example.hemostock.view

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.hemostock.repositori.AplikasiHemoStock
import com.example.hemostock.repositori.ContainerApp

@Composable
fun appContainer(): ContainerApp = (LocalContext.current.applicationContext as AplikasiHemoStock).container

inline fun <reified VM : ViewModel> vmFactory(crossinline build: () -> VM): ViewModelProvider.Factory =
    object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T = build() as T
    }

fun formatTanggal(iso: String): String {
    val p = iso.split("-")
    return if (p.size == 3) "${p[2]}-${p[1]}-${p[0]}" else iso
}