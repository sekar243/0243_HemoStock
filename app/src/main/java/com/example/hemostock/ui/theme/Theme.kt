package com.example.hemostock.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.colorResource
import com.example.hemostock.R

@Composable
fun HemoStockTheme(content: @Composable () -> Unit) {
    val skema = darkColorScheme(
        primary = colorResource(R.color.hs_merah),
        onPrimary = colorResource(R.color.hs_teks_utama),
        primaryContainer = colorResource(R.color.hs_merah_gelap),
        onPrimaryContainer = colorResource(R.color.hs_teks_utama),
        secondary = colorResource(R.color.hs_biru_muda),
        onSecondary = colorResource(R.color.hs_biru_tua),
        background = colorResource(R.color.hs_biru_tua),
        onBackground = colorResource(R.color.hs_teks_utama),
        surface = colorResource(R.color.hs_biru_permukaan),
        onSurface = colorResource(R.color.hs_teks_utama),
        surfaceVariant = colorResource(R.color.hs_biru_variasi),
        onSurfaceVariant = colorResource(R.color.hs_teks_kedua),
        surfaceContainer = colorResource(R.color.hs_biru_permukaan),
        surfaceContainerHigh = colorResource(R.color.hs_biru_variasi),
        outline = colorResource(R.color.hs_biru_garis),
        outlineVariant = colorResource(R.color.hs_biru_garis),
        error = colorResource(R.color.hs_merah_teks),
        onError = colorResource(R.color.hs_teks_utama),
    )
    MaterialTheme(colorScheme = skema, content = content)
}

/** Warna tambahan (dibaca dari colors.xml): biru untuk status baik, merah muda untuk peringatan. */
object HsColors {
    val success @Composable get() = colorResource(R.color.hs_status_baik)
    val warning @Composable get() = colorResource(R.color.hs_status_peringatan)
    val textSecondary @Composable get() = colorResource(R.color.hs_teks_kedua)
}