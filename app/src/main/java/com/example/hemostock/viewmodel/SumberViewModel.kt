package com.example.hemostock.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hemostock.modeldata.Sumber
import com.example.hemostock.repositori.ApiResult
import com.example.hemostock.repositori.RepositorySumber
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SumberViewModel(private val repo: RepositorySumber) : ViewModel() {
    var query by mutableStateOf("")
        private set
    var items by mutableStateOf<List<Sumber>>(emptyList())
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var message by mutableStateOf<String?>(null)
        private set

    // Form tambah/ubah
    var formOpen by mutableStateOf(false)
        private set
    var editingId by mutableStateOf<Int?>(null)
        private set
    var nama by mutableStateOf("")
        private set
    var alamat by mutableStateOf("")
        private set
    var kontak by mutableStateOf("")
        private set
    var errors by mutableStateOf<Map<String, String>>(emptyMap())
        private set
    var saving by mutableStateOf(false)
        private set

    private var job: Job? = null

    fun refresh(debounceMs: Long = 0) {
        job?.cancel()
        job = viewModelScope.launch {
            if (debounceMs > 0) delay(debounceMs)
            loading = true
            when (val r = repo.list(query)) {
                is ApiResult.Success -> {
                    items = r.data
                    error = null
                }
                is ApiResult.Failure -> error = r.message
            }
            loading = false
        }
    }

    fun onQuery(v: String) {
        query = v
        refresh(debounceMs = 350)
    }

    fun openCreate() {
        editingId = null
        nama = ""; alamat = ""; kontak = ""
        errors = emptyMap()
        formOpen = true
    }

    fun openEdit(item: Sumber) {
        editingId = item.id
        nama = item.nama
        alamat = item.alamat.orEmpty()
        kontak = item.kontak.orEmpty()
        errors = emptyMap()
        formOpen = true
    }

    fun closeForm() {
        formOpen = false
    }

    fun onNama(v: String) { nama = v; errors = errors - "nama" }
    fun onAlamat(v: String) { alamat = v; errors = errors - "alamat" }
    fun onKontak(v: String) { kontak = v.filter { it in '0'..'9' }; errors = errors - "kontak" }

    private fun validate(): Map<String, String> {
        val e = mutableMapOf<String, String>()
        if (nama.isBlank()) e["nama"] = "Nama sumber wajib diisi."
        else if (alamat.none { it.isLetter() }) e["alamat"] = "Alamat tidak boleh hanya berisi angka."
        else if (nama.trim().length > 100) e["nama"] = "Nama sumber maksimal 100 karakter."
        else if (nama.none { it.isLetter() }) e["nama"] = "Nama sumber tidak boleh hanya berisi angka."
        if (alamat.isBlank()) e["alamat"] = "Alamat wajib diisi."
        if (kontak.isBlank()) e["kontak"] = "Kontak wajib diisi."
        else if (!kontak.trim().all { it in '0'..'9' }) e["kontak"] = "Kontak hanya boleh berisi angka."
        else if (kontak.trim().length > 30) e["kontak"] = "Kontak maksimal 30 karakter."
        return e
    }

    fun save() {
        if (saving) return
        val local = validate()
        if (local.isNotEmpty()) {
            errors = local
            return
        }
        val body = mutableMapOf<String, String?>("nama" to nama.trim())
        body["alamat"] = alamat.trim()
        body["kontak"] = kontak.trim()
        saving = true
        viewModelScope.launch {
            val id = editingId
            val r = if (id == null) repo.create(body) else repo.update(id, body)
            when (r) {
                is ApiResult.Success -> {
                    message = r.message ?: if (id == null) "Data berhasil disimpan." else "Data berhasil diubah."
                    formOpen = false
                    refresh()
                }
                is ApiResult.Failure -> {
                    errors = r.fieldErrors
                    if (r.fieldErrors.isEmpty()) {
                        message = r.message
                        formOpen = false
                    }
                }
            }
            saving = false
        }
    }

    fun delete(id: Int) {
        viewModelScope.launch {
            when (val r = repo.delete(id)) {
                is ApiResult.Success -> {
                    message = r.message ?: "Data berhasil dihapus."
                    refresh()
                }
                is ApiResult.Failure -> message = r.message
            }
        }
    }

    fun messageShown() {
        message = null
    }
}