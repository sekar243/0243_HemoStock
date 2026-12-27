package com.example.hemostock.view

import com.example.hemostock.R
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.filled.Close
import android.Manifest
import android.app.DatePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.hemostock.modeldata.StatusKantong
import com.example.hemostock.ui.theme.HsColors
import com.example.hemostock.viewmodel.KantongFormViewModel
import java.util.Calendar

@Composable
fun HalamanFormKantong(id: Int?, onBack: () -> Unit) {
    val c = appContainer()
    val vm: KantongFormViewModel = viewModel(
        key = "kantong-form-${id ?: "baru"}",
        factory = vmFactory { KantongFormViewModel(id, c.repositoryKantong, c.repositoryGolongan, c.repositoryLokasi, c.repositorySumber, c.fileStorage) },
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HsTopBar(if (vm.isEdit) stringResource(R.string.ubah_kantong) else stringResource(R.string.tambah_kantong)) {
                IconButton(onClick = onBack) { Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.batal)) }
            }
        },
    ) { padding ->
        when {
            vm.loading -> LoadingBox(Modifier.padding(padding))
            vm.loadError != null -> ErrorState(vm.loadError.orEmpty(), onRetry = vm::load, modifier = Modifier.padding(padding))
            else -> FormContent(vm, id, onBack, Modifier.padding(padding))
        }
    }
}

@Composable
private fun FormContent(vm: KantongFormViewModel, id: Int?, onBack: () -> Unit, modifier: Modifier) {
    val c = appContainer()
    val context = LocalContext.current

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) vm.onPhotoPicked(uri)
    }
    val izinGaleri = if (Build.VERSION.SDK_INT >= 33) Manifest.permission.READ_MEDIA_IMAGES else Manifest.permission.READ_EXTERNAL_STORAGE
    var izinDitolak by remember { mutableStateOf(false) }
    val bukaGaleri = { picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) }
    val izinLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        izinDitolak = !granted
        if (granted) bukaGaleri()
    }

    Column(
        modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(dimensionResource(R.dimen.jarak_lg)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.dp_6)),
    ) {
        if (vm.dataKosong) {
            Text(
                stringResource(R.string.data_golongan_lokasi_atau_sumber_darah_b),
                color = MaterialTheme.colorScheme.error,
            )
        }

        HsTextField(vm.kode, vm::onKode, "Kode kantong", error = vm.errors["kode_kantong"], enabled = !vm.saving)
        DropdownField(
            stringResource(R.string.golongan_darah), vm.golongan.map { it.id to it.nama }, vm.idGolongan, vm::onGolongan,
            error = vm.errors["id_golongan"],
        )
        DropdownField(
            stringResource(R.string.lokasi_penyimpanan), vm.lokasi.map { it.id to it.nama }, vm.idLokasi, vm::onLokasi,
            error = vm.errors["id_lokasi"],
        )
        DropdownField(
            stringResource(R.string.sumber_darah), vm.sumber.map { it.id to it.nama }, vm.idSumber, vm::onSumber,
            error = vm.errors["id_sumber"],
        )

        Box(Modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = if (vm.tanggal.isBlank()) "" else formatTanggal(vm.tanggal),
                onValueChange = {},
                readOnly = true,
                label = { Text(stringResource(R.string.tanggal_kedaluwarsa)) },
                trailingIcon = { Icon(Icons.Filled.DateRange, contentDescription = null) },
                isError = vm.errors["tanggal_kedaluwarsa"] != null,
                supportingText = vm.errors["tanggal_kedaluwarsa"]?.let { { Text(it) } },
                modifier = Modifier.fillMaxWidth(),
            )
            Box(
                Modifier
                    .matchParentSize()
                    .padding(bottom = if (vm.errors["tanggal_kedaluwarsa"] != null) dimensionResource(R.dimen.dp_20) else 0.dp)
                    .clickable {
                        val cal = Calendar.getInstance()
                        vm.tanggal.split("-").takeIf { it.size == 3 }?.let {
                            cal.set(it[0].toInt(), it[1].toInt() - 1, it[2].toInt())
                        }
                        DatePickerDialog(
                            context,
                            { _, y, m, d -> vm.onTanggal("%04d-%02d-%02d".format(y, m + 1, d)) },
                            cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH),
                        ).show()
                    },
            )
        }

        val statusOptions = vm.pilihanStatus.mapIndexed { i, s -> i to s }
        DropdownField(
            stringResource(R.string.status), statusOptions, vm.pilihanStatus.indexOf(vm.status).takeIf { it >= 0 },
            { vm.pilihanStatus.getOrNull(it)?.let(vm::onStatus) }, error = vm.errors["status"],
        )

        Text(stringResource(R.string.foto_label_opsional), color = HsColors.textSecondary)
        val file = c.fileStorage.resolve(vm.foto)
        if (file != null && file.isFile) {
            AsyncImage(
                model = file,
                contentDescription = stringResource(R.string.pratinjau_foto_label),
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.dp_200)),
            )
        } else if (!vm.foto.isNullOrBlank()) {
            Text(stringResource(R.string.lampiran_tidak_ditemukan_pada_perangkat), color = MaterialTheme.colorScheme.secondary)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_sm))) {
            OutlinedButton(
                onClick = {
                    if (ContextCompat.checkSelfPermission(context, izinGaleri) == PackageManager.PERMISSION_GRANTED) {
                        izinDitolak = false
                        bukaGaleri()
                    } else {
                        izinLauncher.launch(izinGaleri)
                    }
                },
                enabled = !vm.saving,
            ) { Text(if (vm.foto.isNullOrBlank()) stringResource(R.string.pilih_dari_galeri) else stringResource(R.string.ganti_foto)) }
            if (!vm.foto.isNullOrBlank()) {
                OutlinedButton(onClick = vm::removePhoto, enabled = !vm.saving) { Text(stringResource(R.string.hapus_foto)) }
            }
        }
        if (izinDitolak) Text(stringResource(R.string.izin_akses_galeri_diperlukan_untuk_memil), color = MaterialTheme.colorScheme.error)
        vm.errors["foto_label"]?.let { Text(it, color = MaterialTheme.colorScheme.error) }

        vm.generalError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        PrimaryButton(
            text = stringResource(R.string.simpan),
            loading = vm.saving,
            enabled = !vm.dataKosong,
            modifier = Modifier.padding(top = dimensionResource(R.dimen.jarak_sm)),
            onClick = {
                vm.save { message ->
                    c.flash.value = message
                    onBack()
                }
            },
        )
        OutlinedButton(onClick = onBack, enabled = !vm.saving, modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.tinggi_tombol))) { Text(stringResource(R.string.batal)) }
    }
}