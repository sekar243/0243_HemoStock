package com.example.hemostock.view

import com.example.hemostock.R
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.hemostock.modeldata.Kantong
import com.example.hemostock.ui.theme.HsColors
import com.example.hemostock.viewmodel.KantongDetailViewModel

@Composable
fun HalamanDetailKantong(id: Int, onBack: () -> Unit, onEdit: (Int) -> Unit) {
    val c = appContainer()
    val vm: KantongDetailViewModel = viewModel(
        key = "kantong-detail-$id",
        factory = vmFactory { KantongDetailViewModel(id, c.repositoryKantong) },
    )
    val user by c.session.user.collectAsState()
    var confirmDelete by remember { mutableStateOf(false) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.load() }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HsTopBar(stringResource(R.string.detail_kantong), onBack = onBack)
        },
    ) { padding ->
        val k = vm.kantong
        when {
            k != null -> Column(
                Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(dimensionResource(R.dimen.jarak_lg)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_md)),
            ) {
                Text(k.kode, fontSize = 26.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
                StatusChip(k.status)
                InfoRow(stringResource(R.string.golongan_darah), k.namaGolongan)
                InfoRow(stringResource(R.string.lokasi_penyimpanan), k.namaLokasi)
                InfoRow(stringResource(R.string.sumber_darah), k.namaSumber)
                InfoRow(stringResource(R.string.tanggal_kedaluwarsa), formatTanggal(k.tanggalKedaluwarsa))
                InfoRow(stringResource(R.string.dicatat_oleh), k.namaPencatat)
                LabelPhoto(k)
                vm.deleteError?.let { PesanBanner(it) }
                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_md)), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { onEdit(id) }, modifier = Modifier.weight(1f).height(dimensionResource(R.dimen.tinggi_tombol_kecil))) { Text(stringResource(R.string.ubah)) }
                    if (user?.isAdmin == true) {
                        OutlinedButton(
                            onClick = { confirmDelete = true },
                            modifier = Modifier.weight(1f).height(dimensionResource(R.dimen.tinggi_tombol_kecil)),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        ) { Text(stringResource(R.string.hapus)) }
                    }
                }
            }
            vm.error != null -> ErrorState(vm.error.orEmpty(), onRetry = vm::load, modifier = Modifier.padding(padding))
            else -> LoadingBox(Modifier.padding(padding))
        }
    }

    if (confirmDelete) {
        ConfirmDeleteDialog(
            onConfirm = {
                confirmDelete = false
                vm.delete(onDeleted = onBack)
            },
            onDismiss = { confirmDelete = false },
        )
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Column {
        Text(label, color = HsColors.textSecondary, fontSize = 12.sp)
        Text(value, fontSize = 16.sp)
    }
}

@Composable
private fun LabelPhoto(k: Kantong) {
    val storage = appContainer().fileStorage
    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.dp_6))) {
        Text(stringResource(R.string.foto_label), color = HsColors.textSecondary, fontSize = 12.sp)
        when {
            k.fotoLabel.isNullOrBlank() -> Text(stringResource(R.string.tidak_ada_lampiran), color = HsColors.textSecondary)
            !storage.exists(k.fotoLabel) -> Text(
                stringResource(R.string.lampiran_tidak_ditemukan_pada_perangkat),
                color = MaterialTheme.colorScheme.secondary,
            )
            else -> AsyncImage(
                model = storage.resolve(k.fotoLabel),
                contentDescription = "Foto label kantong ${k.kode}",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.tinggi_foto)),
            )
        }
    }
}