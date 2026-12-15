CINETIX LAMPUNG
SISTEM MANAJEMEN BIOSKOP

1. DESKRIPSI APLIKASI

CineTix Lampung merupakan aplikasi desktop berbasis Java yang menggunakan JavaFX sebagai antarmuka pengguna. Aplikasi ini dirancang untuk membantu pengelolaan operasional bioskop, meliputi pengelolaan film, data member, transaksi tiket, promosi, serta pencatatan transaksi.

Pengembangan aplikasi menerapkan konsep Separation of Concerns (SoC) dan pola arsitektur Model-View-Controller (MVC) untuk memisahkan pengelolaan data, tampilan, dan alur pengendalian aplikasi.

2. ARSITEKTUR DAN STRUKTUR PROYEK

Proyek menggunakan pemisahan tanggung jawab ke dalam beberapa package sebagai berikut:

- Model: Mengelola entitas domain, aturan bisnis, validasi data, dan proses penyimpanan data.
- View: Menyediakan antarmuka pengguna menggunakan JavaFX dan FXML serta komponen dialog.
- Controller: Mengatur interaksi antara View dan Model serta menangani alur aplikasi.
- Test: Menyediakan pengujian terhadap fungsi dan aturan bisnis pada lapisan Model.
- Resources: Menyimpan file FXML yang digunakan untuk membangun tampilan aplikasi.

Komponen Utama:

- BioskopGUI: Class utama aplikasi JavaFX yang bertugas memuat tampilan FXML dan menghubungkan Controller dengan Model.
- Bioskop: Class Model utama yang mengelola data film, member, dan proses penyimpanan.
- DashboardController: Mengatur interaksi pengguna pada halaman dashboard.
- LoginController: Menangani proses autentikasi pengguna.
- FormFilmController: Menangani proses penambahan dan pengelolaan data film.
- ModelTest: Menjalankan pengujian otomatis terhadap lapisan Model.

Pemisahan ini bertujuan agar setiap bagian aplikasi memiliki tanggung jawab yang jelas dan lebih mudah dipelihara.

3. PRASYARAT SISTEM

Untuk menjalankan proyek ini, diperlukan perangkat lunak berikut:

- Java Development Kit (JDK) 21.
- Apache Maven 3.9 atau versi lebih baru.
- JavaFX 21.0.6, yang dikelola melalui dependensi Maven.
- IDE yang mendukung pengembangan Java, seperti Apache NetBeans.

4. CARA MENJALANKAN APLIKASI

Pastikan JDK dan Maven sudah terpasang serta konfigurasi lingkungan sudah benar.

Buka terminal pada direktori utama proyek, kemudian jalankan perintah berikut:

mvn clean javafx:run

Setelah proses berhasil, aplikasi CineTix Lampung akan dijalankan.

KREDENSIAL LOGIN AWAL

Username: admin
Password: admin123

5. PENGUJIAN LAPISAN MODEL

Pengujian dilakukan menggunakan class ModelTest.java dengan memanfaatkan Java Assertion (assert).

Sebelum menjalankan pengujian, kompilasi terlebih dahulu source code dan test menggunakan perintah:

mvn clean test-compile

Selanjutnya, jalankan pengujian dengan mengaktifkan assertions menggunakan opsi -ea.

WINDOWS (COMMAND PROMPT / POWERSHELL):

java -ea -cp "target\test-classes;target\classes" com.mycompany.sistembioskop.test.ModelTest

LINUX / MACOS:

java -ea -cp target/test-classes:target/classes com.mycompany.sistembioskop.test.ModelTest

SKENARIO PENGUJIAN

Pengujian Model mencakup enam skenario:

1. Penambahan data film dengan nilai yang valid.
2. Penolakan penambahan film dengan judul duplikat.
3. Penolakan penambahan data film bernilai null.
4. Pengujian enkapsulasi koleksi menggunakan Collections.unmodifiableList.
5. Penolakan penambahan member dengan ID duplikat.
6. Pengujian integrasi penyimpanan dan pemuatan data menggunakan File I/O.

Pengujian dinyatakan berhasil apabila seluruh skenario berjalan sesuai hasil yang diharapkan.

6. PENYIMPANAN DATA

Aplikasi menggunakan mekanisme serialisasi Java untuk menyimpan dan memuat data.

File yang digunakan:

- data_bioskop.dat: Menyimpan data bioskop, termasuk film dan member.
- log_transaksi.txt: Menyimpan catatan transaksi tiket.

Kedua file dibuat ketika proses penyimpanan atau pencatatan transaksi dilakukan. File data tidak disertakan dalam paket awal proyek. Apabila file data belum tersedia, aplikasi menggunakan data awal yang telah disediakan.

7. DOKUMENTASI DAN PEMELIHARAAN KODE

Pengembangan proyek menerapkan beberapa prinsip peningkatan kualitas kode, antara lain:

- Separation of Concerns: Memisahkan tanggung jawab Model, View, dan Controller.
- Encapsulation: Melindungi koleksi data agar tidak dapat dimodifikasi secara langsung dari luar Model.
- Validation: Memastikan data yang dimasukkan memenuhi aturan bisnis.
- Refactoring: Menerapkan Introduce Constant dan Extract Method untuk meningkatkan keterbacaan kode.
- Exception Handling: Menangani kesalahan melalui mekanisme exception agar proses aplikasi lebih terkontrol.
- Javadoc: Memberikan dokumentasi pada class dan method penting untuk mempermudah pemahaman serta pemeliharaan kode.