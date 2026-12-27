package com.example.hemostock.view

import com.example.hemostock.R
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hemostock.modeldata.DaftarGolongan
import com.example.hemostock.modeldata.Golongan
import com.example.hemostock.viewmodel.GolonganViewModel

@Composable
fun HalamanGolongan(onBack: () -> Unit, bottomBar: @Composable () -> Unit = {}) {
    val c = appContainer()
    val vm: GolonganViewModel = viewModel(factory = vmFactory { GolonganViewModel(c.repositoryGolongan) })
    val snackbar = remember { SnackbarHostState() }
    var toDelete by remember { mutableStateOf<Golongan?>(null) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.refresh() }
    LaunchedEffect(vm.message) {
        vm.message?.let {
            snackbar.showSnackbar(it)
            vm.messageShown()
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = bottomBar,
        topBar = {
            HsTopBar(stringResource(R.string.golongan_darah_2), onBack = onBack) {
                IconButton(onClick = vm::openCreate) { Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.tambah)) }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            OutlinedTextField(
                value = vm.query,
                onValueChange = vm::onQuery,
                label = { Text(stringResource(R.string.cari_golongan_darah)) },
                singleLine = true,
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (vm.query.isNotEmpty()) {
                        IconButton(onClick = { vm.onQuery("") }) { Icon(Icons.Filled.Clear, contentDescription = "Hapus kata kunci") }
                    }
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = dimensionResource(R.dimen.jarak_lg)),
            )
            if (vm.loading) LinearProgressIndicator(Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.jarak_sm)))

            when {
                vm.error != null && vm.items.isEmpty() -> ErrorState(vm.error.orEmpty(), onRetry = { vm.refresh() })
                !vm.loading && vm.items.isEmpty() -> EmptyState(
                    if (vm.query.isNotBlank()) stringResource(R.string.data_tidak_ditemukan) else stringResource(R.string.belum_ada_data),
                )
                else -> LazyColumn(
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(dimensionResource(R.dimen.jarak_lg), dimensionResource(R.dimen.jarak_md), dimensionResource(R.dimen.jarak_lg), dimensionResource(R.dimen.jarak_lg)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.dp_10)),
                ) {
                    items(vm.items, key = { it.id }) { item ->
                        KartuGolongan(item, onEdit = { vm.openEdit(item) }, onDelete = { toDelete = item })
                    }
                }
            }
        }
    }

    if (vm.formOpen) DialogGolongan(vm)
    toDelete?.let { item ->
        ConfirmDeleteDialog(
            onConfirm = {
                vm.delete(item.id)
                toDelete = null
            },
            onDismiss = { toDelete = null },
        )
    }
}

@Composable
private fun KartuGolongan(item: Golongan, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(Modifier.fillMaxWidth(), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
        Row(Modifier.padding(start = dimensionResource(R.dimen.jarak_lg), top = dimensionResource(R.dimen.jarak_md), bottom = dimensionResource(R.dimen.jarak_md), end = dimensionResource(R.dimen.jarak_xs)), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(item.nama, fontWeight = FontWeight.Bold)
            }
            IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.ubah), tint = MaterialTheme.colorScheme.secondary) }
            IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.hapus), tint = MaterialTheme.colorScheme.error) }
        }
    }
}

@Composable
private fun DialogGolongan(vm: GolonganViewModel) {
    AlertDialog(
        onDismissRequest = { if (!vm.saving) vm.closeForm() },
        title = { Text(if (vm.editingId == null) stringResource(R.string.tambah_golongan_darah) else stringResource(R.string.ubah_golongan_darah)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_xs))) {
                DropdownField(
                    label = "Nama golongan",
                    options = DaftarGolongan.semua.mapIndexed { i, g -> i to g },
                    selectedId = DaftarGolongan.semua.indexOf(vm.nama).takeIf { it >= 0 },
                    onSelect = { vm.onNama(DaftarGolongan.semua[it]) },
                    error = vm.errors["nama"],
                )
            }
        },
        confirmButton = { TextButton(onClick = vm::save, enabled = !vm.saving) { Text(if (vm.saving) stringResource(R.string.menyimpan) else stringResource(R.string.simpan)) } },
        dismissButton = { TextButton(onClick = vm::closeForm, enabled = !vm.saving) { Text(stringResource(R.string.batal)) } },
    )
}