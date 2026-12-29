PROGRESS MINGGUAN 

### 📅 Minggu 9 (12 November 2026 – 18 November 2026)
- Penyusunan Software Requirements Specification (SRS): Menyusun dokumen SRS sebagai dasar pengembangan aplikasi HemoStock, yang mencakup: pendahuluan, ruang lingkup sistem, deskripsi keseluruhan, kebutuhan fungsional, dan kebutuhan nonfungsional.

### 📅 Minggu 10 (19 November 2026 – 25 November 2026)
- Perancangan Diagram Sistem: Membuat diagram untuk menggambarkan kebutuhan dan proses sistem HemoStock, meliputi Use Case Diagram, Entity Relationship Diagram (ERD), Activity Diagram dengan tiga swimlane (Admin, Aplikasi, dan Database), serta Diagram CRUDS Umum (Create, Read, Update, Delete, dan Search).
- Penyempurnaan Dokumen Analisis Sistem: Menambahkan penjelasan pada setiap diagram agar rancangan sistem lebih mudah dipahami dan sesuai dengan kebutuhan yang telah dijelaskan dalam dokumen SRS.

### 📅 Minggu 14 (23 Desember 2026)

- **Penambahan Dependensi Utama Proyek** (`b5d9ee2`): Menambahkan pustaka yang dibutuhkan aplikasi pada `gradle/libs.versions.toml` dan `app/build.gradle.kts`, yaitu `Navigation Compose` untuk perpindahan antarlayar, `ViewModel` dan `lifecycle-runtime-compose` untuk arsitektur MVVM, `Retrofit` dengan konverter `Gson` dan `OkHttp` untuk komunikasi REST API (JSON), `Coil` untuk menampilkan foto label dari berkas lokal, `security-crypto` untuk menyimpan token JWT secara terenkripsi, `Coroutines` untuk proses asinkron, serta `material-icons-extended` untuk ikon antarmuka.

### 📅 Minggu 15 (24 - 27 Desember 2026)

- **Migrasi Serialisasi JSON dari Gson ke `kotlinx.serialization`** (`b84a36b`, `1477849`, `978f78e`): Mengganti konverter `Gson` pada Retrofit dengan `kotlinx.serialization` (menambahkan plugin serialization pada `build.gradle.kts` dan pustaka pada `libs.versions.toml`), mengatur `Json` pada `ContainerApp`, serta mengubah tipe balikan `ApiResponse` dari `Any` menjadi `JsonElement`.
- **Anotasi `@Serializable` pada Model Data** (`2637a93`, `9ffcc02`, `5eadbb7`, `811a92d`, `cdad93d`, `c6fe3d4`, `4c8efe7`, `8158a17`): Menambahkan `@Serializable` dan `@SerialName` pada `ApiResponses`, `AkunRequest`, `DataAuth`, `DataDashboard`, `Golongan`, `DataKantong`, `Lokasi`, dan `Sumber` agar dapat diubah dari dan ke JSON.
- **Penyesuaian Repositori dengan `Json`** (`e9cdac3`, `4f6bd60`, `2f9f492`, `285d6aa`, `ea2dea7`, `20d7a98`, `7f43209`): Mengganti penguraian respons berbasis `Gson` dengan `Json` pada `RepositoryAkun`, `RepositoryAuth`, `RepositoryDashboard`, `RepositoryGolongan`, `RepositoryKantong`, `RepositoryLokasi`, dan `RepositorySumber`. Pada `RepositoryAuth` ditambahkan pencatatan galat (`Log.e`) untuk membantu penelusuran masalah koneksi dan respons server.
- **Daftar Golongan Darah** (`f21f4f3`): Menambahkan objek `DaftarGolongan` berisi delapan golongan darah (`A+`, `A-`, `B+`, `B-`, `AB+`, `AB-`, `O+`, `O-`) yang dipakai sebagai pilihan pada halaman golongan.
- **Resource, Tema, dan Format Kode** (`50db957`, `f299b09`, `ba016ed`, `b9fba7c`): Memperbaiki tag `resources` ganda pada `dimens.xml`, menambahkan string resource baru, memperbarui tema dengan skema warna kustom beserta objek `HsColors`, dan merapikan format kode `FileStorage`.
- **Navigasi Aplikasi** (`9819918`): Membuat `PetaNavigasi` dengan Navigation Compose yang menghubungkan halaman autentikasi, dashboard, kantong darah, golongan, lokasi, sumber, dan akun.
- **Halaman Antarmuka (Compose)** (`6b7c94e`, `b8e9c12`, `3ba90f2`, `b3f1f3e`, `1ab0150`, `2cfa8f3`, `a65290a`, `77b7c56`): Membuat `HalamanAkun`, dashboard beserta menu data pendukung, detail kantong, form tambah/ubah kantong (validasi, pemilih tanggal, dan foto label), serta halaman daftar kantong dengan pencarian, filter, detail, ubah, dan hapus. Halaman golongan, lokasi, dan sumber dibuat dengan fitur tambah, ubah, hapus, dan pencarian.
- **ViewModel (MVVM)** (`7fb59a0`, `9b6182d`, `a8a82a2`, `f989fc3`, `ce36ee2`, `f7a9ecd`): Membuat ViewModel untuk login dan registrasi, golongan, lokasi, sumber, dan akun, serta menambahkan validasi status dan tanggal kedaluwarsa pada `KantongViewModel` (kantong yang sudah *Kedaluwarsa* atau *Tidak Tersedia* tidak dapat kembali menjadi *Tersedia*).
- **Manifest dan Kelas Aplikasi** (`7fc12b2`, `d0522ce`): Menambahkan izin akses internet dan konfigurasi pada `AndroidManifest.xml`, serta mendaftarkan kelas aplikasi HemoStock agar `ContainerApp` terinisialisasi saat aplikasi dibuka.
- **Konfigurasi Proyek** (`57a3ccc`, `129b21f`): Memperbarui `misc.xml` dan menambahkan pengaturan migrasi Gradle pada `.idea/gradle.xml`.

### 📅 Minggu 16 (29 Desember 2026)

- **Validasi Nama pada Kelola Akun** (`ac99bf1`): Memperbarui `AkunViewModel.kt`. Nama kini minimal 3 karakter dan harus mengandung minimal satu huruf (angka masih boleh, tetapi tidak boleh hanya simbol atau angka).
- **Validasi Nama pada Registrasi** (`cd1508a`): Memperbarui `AuthViewModel.kt` dengan aturan nama yang sama, yaitu minimal 3 karakter dan minimal satu huruf, sehingga kesalahan langsung tampil di layar sebelum data dikirim ke server.
- **Validasi Nama Lokasi** (`8d8f38e`): Memperbarui `LokasiViewModel.kt` agar nama lokasi penyimpanan tidak boleh hanya berisi angka.
- **Validasi Nama dan Alamat Sumber** (`f34b788`): Memperbarui `SumberViewModel.kt` agar nama sumber darah dan alamat sumber tidak boleh hanya berisi angka.
- - **Penyederhanaan Validasi Akun** (`ce836fc`): Menghapus aturan format akun (minimal 4 karakter, tanpa spasi, dan harus berisi huruf) pada `AkunViewModel.kt` sehingga validasi akun kembali sesuai SRS, yaitu hanya wajib diisi dan unik.
