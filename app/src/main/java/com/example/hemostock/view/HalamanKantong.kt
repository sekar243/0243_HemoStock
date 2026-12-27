package com.example.hemostock.view

import com.example.hemostock.R
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.clickable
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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hemostock.modeldata.Kantong
import com.example.hemostock.ui.theme.HsColors
import com.example.hemostock.viewmodel.KantongListViewModel

@Composable
fun HalamanKantong(
    onBack: () -> Unit,
    onDetail: (Int) -> Unit,
    onAdd: () -> Unit,
    onEdit: (Int) -> Unit,
    bottomBar: @Composable () -> Unit = {},
) {
    val c = appContainer()
    val vm: KantongListViewModel = viewModel(factory = vmFactory { KantongListViewModel(c.repositoryKantong, c.repositoryGolongan, c.repositoryLokasi) })
    val user by c.session.user.collectAsState()
    val isAdmin = user?.isAdmin == true
    val snackbar = remember { SnackbarHostState() }
    var toDelete by remember { mutableStateOf<Kantong?>(null) }

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { vm.refresh() }
    val flash by c.flash.collectAsState()
    LaunchedEffect(flash) {
        flash?.let {
            snackbar.showSnackbar(it)
            c.flash.value = null
        }
    }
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
            HsTopBar(stringResource(R.string.kantong_darah)) {
                IconButton(onClick = onAdd) { Icon(Icons.Filled.Add, contentDescription = stringResource(R.string.tambah_kantong_darah_2)) }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(Modifier.padding(padding).fillMaxSize()) {
            Column(Modifier.padding(horizontal = dimensionResource(R.dimen.jarak_lg))) {
                OutlinedTextField(
                    value = vm.query,
                    onValueChange = vm::onQuery,
                    label = { Text(stringResource(R.string.cari_kode_kantong)) },
                    singleLine = true,
                    leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    trailingIcon = {
                        if (vm.query.isNotEmpty()) {
                            IconButton(onClick = { vm.onQuery("") }) {
                                Icon(Icons.Filled.Clear, contentDescription = stringResource(R.string.hapus_kata_kunci))
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_sm)), modifier = Modifier.padding(top = dimensionResource(R.dimen.jarak_sm))) {
                    DropdownField(
                        label = stringResource(R.string.golongan),
                        options = listOf(0 to stringResource(R.string.semua)) + vm.golongan.map { it.id to it.nama },
                        selectedId = vm.idGolongan ?: 0,
                        onSelect = { vm.onGolongan(if (it == 0) null else it) },
                        modifier = Modifier.weight(1f),
                    )
                    DropdownField(
                        label = stringResource(R.string.lokasi),
                        options = listOf(0 to stringResource(R.string.semua)) + vm.lokasi.map { it.id to it.nama },
                        selectedId = vm.idLokasi ?: 0,
                        onSelect = { vm.onLokasi(if (it == 0) null else it) },
                        modifier = Modifier.weight(1f),
                    )
                }
                if (vm.isFiltering) {
                    TextButton(onClick = vm::clearFilters) { Text(stringResource(R.string.hapus_pencarian_dan_filter)) }
                }
            }
            if (vm.loading) LinearProgressIndicator(Modifier.fillMaxWidth())

            when {
                vm.error != null && vm.items.isEmpty() -> ErrorState(vm.error.orEmpty(), onRetry = { vm.refresh() })
                !vm.loading && vm.items.isEmpty() -> EmptyState(
                    if (vm.isFiltering) stringResource(R.string.data_tidak_ditemukan) else stringResource(R.string.belum_ada_data_kantong_darah),
                )
                else -> LazyColumn(
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(dimensionResource(R.dimen.jarak_lg), dimensionResource(R.dimen.jarak_sm), dimensionResource(R.dimen.jarak_lg), dimensionResource(R.dimen.jarak_lg)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.dp_10)),
                ) {
                    items(vm.items, key = { it.id }) { k ->
                        KantongCard(
                            k = k,
                            canDelete = isAdmin,
                            onClick = { onDetail(k.id) },
                            onEdit = { onEdit(k.id) },
                            onDelete = { toDelete = k },
                        )
                    }
                }
            }
        }
    }

    toDelete?.let { k ->
        ConfirmDeleteDialog(
            onConfirm = {
                vm.delete(k.id)
                toDelete = null
            },
            onDismiss = { toDelete = null },
        )
    }
}

@Composable
private fun KantongCard(k: Kantong, canDelete: Boolean, onClick: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Row(Modifier.padding(start = dimensionResource(R.dimen.jarak_lg), top = dimensionResource(R.dimen.jarak_md), bottom = dimensionResource(R.dimen.jarak_md), end = dimensionResource(R.dimen.jarak_xs)), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.jarak_xs))) {
                Text(k.kode, fontWeight = FontWeight.Bold)
                Text("${k.namaGolongan}  •  ${k.namaLokasi}", color = HsColors.textSecondary)
                Text("Kedaluwarsa: ${formatTanggal(k.tanggalKedaluwarsa)}", color = HsColors.textSecondary)
                StatusChip(k.status)
            }
            IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, contentDescription = stringResource(R.string.ubah), tint = MaterialTheme.colorScheme.secondary) }
            if (canDelete) {
                IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, contentDescription = stringResource(R.string.hapus), tint = MaterialTheme.colorScheme.error) }
            }
        }
    }
}