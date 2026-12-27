package com.example.hemostock.viewmodel

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hemostock.local.FileStorage
import com.example.hemostock.modeldata.Golongan
import com.example.hemostock.modeldata.Kantong
import com.example.hemostock.modeldata.KantongRequest
import com.example.hemostock.modeldata.Lokasi
import com.example.hemostock.modeldata.StatusKantong
import com.example.hemostock.modeldata.Sumber
import com.example.hemostock.repositori.ApiResult
import com.example.hemostock.repositori.RepositoryGolongan
import com.example.hemostock.repositori.RepositoryKantong
import com.example.hemostock.repositori.RepositoryLokasi
import com.example.hemostock.repositori.RepositorySumber
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class KantongListViewModel(
    private val repo: RepositoryKantong,
    private val repoGolongan: RepositoryGolongan,
    private val repoLokasi: RepositoryLokasi,
) : ViewModel() {
    var query by mutableStateOf("")
        private set
    var idGolongan by mutableStateOf<Int?>(null)
        private set
    var idLokasi by mutableStateOf<Int?>(null)
        private set
    var items by mutableStateOf<List<Kantong>>(emptyList())
        private set
    var golongan by mutableStateOf<List<Golongan>>(emptyList())
        private set
    var lokasi by mutableStateOf<List<Lokasi>>(emptyList())
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var message by mutableStateOf<String?>(null)
        private set

    val isFiltering: Boolean get() = query.isNotBlank() || idGolongan != null || idLokasi != null

    private var job: Job? = null

    init {
        loadFilterOptions()
    }

    private fun loadFilterOptions() {
        viewModelScope.launch {
            (repoGolongan.list() as? ApiResult.Success)?.let { golongan = it.data }
            (repoLokasi.list() as? ApiResult.Success)?.let { lokasi = it.data }
        }
    }

    fun refresh(debounceMs: Long = 0) {
        job?.cancel()
        job = viewModelScope.launch {
            if (debounceMs > 0) delay(debounceMs)
            loading = true
            when (val r = repo.list(query, idGolongan, idLokasi)) {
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

    fun onGolongan(id: Int?) {
        idGolongan = id
        refresh()
    }

    fun onLokasi(id: Int?) {
        idLokasi = id
        refresh()
    }

    fun clearFilters() {
        query = ""
        idGolongan = null
        idLokasi = null
        refresh()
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

class KantongDetailViewModel(
    private val id: Int,
    private val repo: RepositoryKantong,
) : ViewModel() {
    var kantong by mutableStateOf<Kantong?>(null)
        private set
    var loading by mutableStateOf(false)
        private set
    var error by mutableStateOf<String?>(null)
        private set
    var deleteError by mutableStateOf<String?>(null)
        private set

    fun load() {
        loading = true
        viewModelScope.launch {
            when (val r = repo.detail(id)) {
                is ApiResult.Success -> {
                    kantong = r.data
                    error = null
                }
                is ApiResult.Failure -> error = r.message
            }
            loading = false
        }
    }

    fun delete(onDeleted: () -> Unit) {
        viewModelScope.launch {
            when (val r = repo.delete(id)) {
                is ApiResult.Success -> onDeleted()
                is ApiResult.Failure -> deleteError = r.message
            }
        }
    }
}

class KantongFormViewModel(
    private val id: Int?,
    private val repo: RepositoryKantong,
    private val repoGolongan: RepositoryGolongan,
    private val repoLokasi: RepositoryLokasi,
    private val repoSumber: RepositorySumber,
    private val files: FileStorage,
) : ViewModel() {
    var kode by mutableStateOf("")
        private set
    var idGolongan by mutableStateOf<Int?>(null)
        private set
    var idLokasi by mutableStateOf<Int?>(null)
        private set
    var idSumber by mutableStateOf<Int?>(null)
        private set
    var tanggal by mutableStateOf("")
        private set
    var status by mutableStateOf(StatusKantong.TERSEDIA)
        private set
    var foto by mutableStateOf<String?>(null)
        private set
    private var statusAwal by mutableStateOf(StatusKantong.TERSEDIA)
    private var tanggalAwal = ""
    val pilihanStatus: List<String>
        get() = if (id != null && statusAwal != StatusKantong.TERSEDIA)
            StatusKantong.semua.filter { it != StatusKantong.TERSEDIA }
        else StatusKantong.semua

    var golongan by mutableStateOf<List<Golongan>>(emptyList())
        private set
    var lokasi by mutableStateOf<List<Lokasi>>(emptyList())
        private set
    var sumber by mutableStateOf<List<Sumber>>(emptyList())
        private set

    var loading by mutableStateOf(true)
        private set
    var saving by mutableStateOf(false)
        private set
    var loadError by mutableStateOf<String?>(null)
        private set
    var generalError by mutableStateOf<String?>(null)
        private set
    var errors by mutableStateOf<Map<String, String>>(emptyMap())
        private set

    val isEdit: Boolean get() = id != null

    val dataKosong: Boolean
        get() = !loading && (golongan.isEmpty() || lokasi.isEmpty() || sumber.isEmpty())

    private var originalFoto: String? = null
    private var pendingFoto: String? = null

    init {
        load()
    }

    fun load() {
        loading = true
        loadError = null
        viewModelScope.launch {
            val g = repoGolongan.list()
            val l = repoLokasi.list()
            val s = repoSumber.list()
            val fail = listOf(g, l, s).filterIsInstance<ApiResult.Failure>().firstOrNull()
            if (fail != null) {
                loadError = fail.message
                loading = false
                return@launch
            }
            golongan = (g as ApiResult.Success).data
            lokasi = (l as ApiResult.Success).data
            sumber = (s as ApiResult.Success).data

            if (id != null) {
                when (val r = repo.detail(id)) {
                    is ApiResult.Success -> {
                        val k = r.data
                        kode = k.kode
                        idGolongan = k.idGolongan
                        idLokasi = k.idLokasi
                        idSumber = k.idSumber
                        tanggal = k.tanggalKedaluwarsa
                        status = k.status
                        status = k.status
                        statusAwal = k.status
                        tanggalAwal = k.tanggalKedaluwarsa
                        foto = k.fotoLabel
                        foto = k.fotoLabel
                        originalFoto = k.fotoLabel
                    }
                    is ApiResult.Failure -> loadError = r.message
                }
            }
            loading = false
        }
    }

    private fun clear(key: String) {
        errors = errors - key
        generalError = null
    }

    fun onKode(v: String) { kode = v; clear("kode_kantong") }
    fun onGolongan(v: Int) { idGolongan = v; clear("id_golongan") }
    fun onLokasi(v: Int) { idLokasi = v; clear("id_lokasi") }
    fun onSumber(v: Int) { idSumber = v; clear("id_sumber") }
    fun onTanggal(v: String) { tanggal = v; clear("tanggal_kedaluwarsa") }
    fun onStatus(v: String) { status = v; clear("status") }

    fun onPhotoPicked(uri: Uri) {
        val path = files.saveFromUri(uri)
        if (path == null) {
            errors = errors + ("foto_label" to "Foto label tidak dapat disimpan di perangkat.")
            return
        }
        discardPending()
        pendingFoto = path
        foto = path
        clear("foto_label")
    }

    fun removePhoto() {
        discardPending()
        foto = null
        clear("foto_label")
    }

    private fun discardPending() {
        pendingFoto?.let { files.delete(it) }
        pendingFoto = null
    }

    private fun validate(): Map<String, String> {
        val e = mutableMapOf<String, String>()
        if (kode.isBlank()) e["kode_kantong"] = "Kode kantong wajib diisi."
        else if (kode.trim().length > 50) e["kode_kantong"] = "Kode kantong maksimal 50 karakter."
        if (idGolongan == null) e["id_golongan"] = "Golongan darah wajib diisi."
        if (idLokasi == null) e["id_lokasi"] = "Lokasi penyimpanan wajib diisi."
        if (idSumber == null) e["id_sumber"] = "Sumber darah wajib diisi."
        if (tanggal.isBlank()) e["tanggal_kedaluwarsa"] = "Tanggal kedaluwarsa wajib diisi."
        if (id != null && statusAwal != StatusKantong.TERSEDIA) {
            if (status == StatusKantong.TERSEDIA)
                e["status"] = "Kantong yang sudah Kedaluwarsa atau Tidak Tersedia tidak dapat diubah menjadi Tersedia."
            val hariIni = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
            if (tanggalAwal.isNotBlank() && tanggalAwal < hariIni && tanggal.isNotBlank() && tanggal >= hariIni)
                e["tanggal_kedaluwarsa"] = "Kantong yang sudah kedaluwarsa tidak dapat diberi tanggal yang belum lewat."
        }
        return e
    }

    fun save(onSuccess: (String) -> Unit) {
        if (saving || dataKosong) return
        val local = validate()
        if (local.isNotEmpty()) {
            errors = local
            return
        }
        saving = true
        generalError = null
        val req = KantongRequest(kode.trim(), idGolongan, idLokasi, idSumber, tanggal, status, foto)
        viewModelScope.launch {
            val result = if (id == null) repo.create(req) else repo.update(id, req)
            when (result) {
                is ApiResult.Success -> {
                    if (originalFoto != null && originalFoto != foto) files.delete(originalFoto)
                    pendingFoto = null
                    onSuccess(result.message ?: if (id == null) "Data berhasil disimpan." else "Data berhasil diubah.")
                }
                is ApiResult.Failure -> {
                    errors = result.fieldErrors
                    generalError = if (result.fieldErrors.isEmpty()) result.message else null
                }
            }
            saving = false
        }
    }

    override fun onCleared() {
        discardPending()
    }
}