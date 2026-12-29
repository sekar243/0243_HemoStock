package com.example.hemostock.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hemostock.modeldata.Lokasi
import com.example.hemostock.repositori.ApiResult
import com.example.hemostock.repositori.RepositoryLokasi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class LokasiViewModel(private val repo: RepositoryLokasi) : ViewModel() {
    var query by mutableStateOf("")
        private set
    var items by mutableStateOf<List<Lokasi>>(emptyList())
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
    var keterangan by mutableStateOf("")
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
        nama = ""; keterangan = ""
        errors = emptyMap()
        formOpen = true
    }

    fun openEdit(item: Lokasi) {
        editingId = item.id
        nama = item.nama
        keterangan = item.keterangan.orEmpty()
        errors = emptyMap()
        formOpen = true
    }

    fun closeForm() {
        formOpen = false
    }

    fun onNama(v: String) { nama = v; errors = errors - "nama" }
    fun onKeterangan(v: String) { keterangan = v; errors = errors - "keterangan" }

    private fun validate(): Map<String, String> {
        val e = mutableMapOf<String, String>()
        if (nama.isBlank()) e["nama"] = "Nama lokasi wajib diisi."
        else if (nama.trim().length > 100) e["nama"] = "Nama lokasi maksimal 100 karakter."
        else if (nama.none { it.isLetter() }) e["nama"] = "Nama lokasi tidak boleh hanya berisi angka."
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
       body["keterangan"] = keterangan.trim()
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