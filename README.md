PROGRESS MINGGUAN 

### 📅 Minggu 1 (12 November 2026 – 18 November 2026)
- Penyusunan Software Requirements Specification (SRS): Menyusun dokumen SRS sebagai dasar pengembangan aplikasi HemoStock, yang mencakup: pendahuluan, ruang lingkup sistem, deskripsi keseluruhan, kebutuhan fungsional, dan kebutuhan nonfungsional.

### 📅 Minggu 2 (19 November 2026 – 25 November 2026)
- Perancangan Diagram Sistem: Membuat diagram untuk menggambarkan kebutuhan dan proses sistem HemoStock, meliputi Use Case Diagram, Entity Relationship Diagram (ERD), Activity Diagram dengan tiga swimlane (Admin, Aplikasi, dan Database), serta Diagram CRUDS Umum (Create, Read, Update, Delete, dan Search).
- Penyempurnaan Dokumen Analisis Sistem: Menambahkan penjelasan pada setiap diagram agar rancangan sistem lebih mudah dipahami dan sesuai dengan kebutuhan yang telah dijelaskan dalam dokumen SRS.

### 📅 Minggu 14 (23 Desember 2026)

- **Penambahan Dependensi Utama Proyek** (`b5d9ee2`): Menambahkan pustaka yang dibutuhkan aplikasi pada `gradle/libs.versions.toml` dan `app/build.gradle.kts`, yaitu `Navigation Compose` untuk perpindahan antarlayar, `ViewModel` dan `lifecycle-runtime-compose` untuk arsitektur MVVM, `Retrofit` dengan konverter `Gson` dan `OkHttp` untuk komunikasi REST API (JSON), `Coil` untuk menampilkan foto label dari berkas lokal, `security-crypto` untuk menyimpan token JWT secara terenkripsi, `Coroutines` untuk proses asinkron, serta `material-icons-extended` untuk ikon antarmuka.
