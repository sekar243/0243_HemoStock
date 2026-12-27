package com.example.hemostock.view

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocalShipping
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hemostock.R
import com.example.hemostock.ui.theme.HsColors
import com.example.hemostock.viewmodel.DashboardViewModel

@Composable
fun HalamanDashboard(
    onKantong: () -> Unit,
    onTambahKantong: () -> Unit,
    onData: () -> Unit,
    onAkun: () -> Unit,
    onLogout: () -> Unit,
    bottomBar: @Composable () -> Unit = {},
) {
    val c = appContainer()
    val vm: DashboardViewModel = viewModel(factory = vmFactory { DashboardViewModel(c.repositoryDashboard) })
    val user by c.session.user.collectAsState()
    val isAdmin = user?.isAdmin == true

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.load() }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = bottomBar,
        topBar = {
            HsTopBar(title = stringResource(R.string.beranda)) {
                IconButton(onClick = vm::load) { Icon(Icons.Filled.Refresh, contentDescription = stringResource(R.string.segarkan)) }
                IconButton(onClick = onLogout) { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = stringResource(R.string.keluar)) }
            }
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.jarak_lg)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_md)),
        ) {
            user?.let { KartuProfil(it.nama, it.role, isAdmin) }
            if (vm.loading) LinearProgressIndicator(Modifier.fillMaxWidth())

            vm.error?.let { PesanBanner(it) }

            vm.data?.let { d ->
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(dimensionResource(R.dimen.jarak_lg))) {
                        Text(stringResource(R.string.total_kantong_darah), color = HsColors.textSecondary)
                        Text("${d.total}", fontSize = 40.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.secondary)
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_md))) {
                    StatCard(stringResource(R.string.mendekati_kedaluwarsa), "${d.mendekati}", "≤ ${d.batasHari} hari", HsColors.warning, Modifier.weight(1f))
                    StatCard(stringResource(R.string.sudah_kedaluwarsa), "${d.melewati}", stringResource(R.string.melewati_tanggal), MaterialTheme.colorScheme.error, Modifier.weight(1f))
                }
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column(Modifier.padding(dimensionResource(R.dimen.jarak_lg))) {
                        Text(stringResource(R.string.jumlah_per_golongan_darah), fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(dimensionResource(R.dimen.jarak_sm)))
                        if (d.perGolongan.isEmpty()) {
                            Text(stringResource(R.string.belum_ada_data_golongan), color = HsColors.textSecondary)
                        }
                        d.perGolongan.forEachIndexed { i, g ->
                            if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outline)
                            Row(Modifier.fillMaxWidth().padding(vertical = dimensionResource(R.dimen.dp_6)), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text(g.namaGolongan)
                                Text("${g.jumlah}", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            Text(stringResource(R.string.akses_cepat), fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = dimensionResource(R.dimen.jarak_xs)))
            if (isAdmin) {
                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_md))) {
                    AksesCepat(Icons.Filled.Storage, stringResource(R.string.data_pendukung), onData, Modifier.weight(1f))
                    AksesCepat(Icons.Filled.Group, stringResource(R.string.akun_pengguna), onAkun, Modifier.weight(1f))
                }
                PrimaryButton(stringResource(R.string.tambah_kantong_darah), onClick = onTambahKantong)
                OutlinedButton(onClick = onKantong, modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.tinggi_tombol))) { Text(stringResource(R.string.kelola_kantong_darah)) }
            } else {
                PrimaryButton(stringResource(R.string.tambah_kantong_darah), onClick = onTambahKantong)
                OutlinedButton(onClick = onKantong, modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.tinggi_tombol))) { Text(stringResource(R.string.lihat_daftar_kantong)) }
                Text(
                    stringResource(R.string.data_pendukung_dan_akun_pengguna_hanya_d),
                    color = HsColors.textSecondary,
                    fontSize = 13.sp,
                )
            }
        }
    }
}

@Composable
private fun KartuProfil(nama: String, role: String, isAdmin: Boolean) {
    val warnaRole = if (isAdmin) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.error
    Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.jarak_lg)), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(dimensionResource(R.dimen.ukuran_avatar)).background(warnaRole.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Text(nama.take(1).uppercase(), color = warnaRole, fontWeight = FontWeight.Bold, fontSize = 18.sp)
            }
            Spacer(Modifier.width(dimensionResource(R.dimen.jarak_md)))
            Column(Modifier.weight(1f)) {
                Text("Halo, $nama", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                Text(
                    if (isAdmin) stringResource(R.string.akses_penuh) else stringResource(R.string.akses_terbatas),
                    color = HsColors.textSecondary,
                    fontSize = 13.sp,
                )
            }
            Text(
                role,
                color = warnaRole,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .background(warnaRole.copy(alpha = 0.15f), RoundedCornerShape(50))
                    .padding(horizontal = dimensionResource(R.dimen.jarak_md), vertical = dimensionResource(R.dimen.jarak_xs)),
            )
        }
    }
}

@Composable
private fun AksesCepat(ikon: ImageVector, teks: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier.clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
    ) {
        Column(Modifier.fillMaxWidth().padding(dimensionResource(R.dimen.jarak_lg)), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(ikon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
            Spacer(Modifier.height(dimensionResource(R.dimen.dp_6)))
            Text(teks, fontSize = 13.sp)
        }
    }
}

@Composable
private fun StatCard(
    title: String,
    value: String,
    caption: String,
    accent: Color,
    modifier: Modifier = Modifier,
) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Column(Modifier.padding(dimensionResource(R.dimen.jarak_lg))) {
            Text(title, color = HsColors.textSecondary, fontSize = 13.sp)
            Text(value, fontSize = 30.sp, fontWeight = FontWeight.Bold, color = accent)
            Text(caption, color = HsColors.textSecondary, fontSize = 12.sp)
        }
    }
}

@Composable
fun HalamanMenuData(
    onBack: () -> Unit,
    onGolongan: () -> Unit,
    onLokasi: () -> Unit,
    onSumber: () -> Unit,
    bottomBar: @Composable () -> Unit = {},
) {
    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = bottomBar,
        topBar = { HsTopBar(stringResource(R.string.data_pendukung)) },
    ) { padding ->
        Column(Modifier.padding(padding).padding(dimensionResource(R.dimen.jarak_lg)), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.dp_10))) {
            Text(stringResource(R.string.kelola_data_yang_dipakai_pada_form_kanto), color = HsColors.textSecondary)
            BarisMenu(Icons.Filled.WaterDrop, stringResource(R.string.golongan_darah), onGolongan)
            BarisMenu(Icons.Filled.Warehouse, stringResource(R.string.lokasi_penyimpanan), onLokasi)
            BarisMenu(Icons.Filled.LocalShipping, stringResource(R.string.sumber_darah), onSumber)
        }
    }
}

@Composable
private fun BarisMenu(ikon: ImageVector, teks: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(Modifier.padding(dimensionResource(R.dimen.jarak_lg)), verticalAlignment = Alignment.CenterVertically) {
            Icon(ikon, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
            Spacer(Modifier.width(dimensionResource(R.dimen.jarak_md)))
            Text(teks, modifier = Modifier.weight(1f))
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = HsColors.textSecondary)
        }
    }
}