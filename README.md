# MUSE Revive untuk Android

Aplikasi Android independen untuk membuka hingga lima sesi **muse.ai** secara terpisah. Setiap profil menggunakan proses dan direktori data WebView sendiri; login dilakukan langsung di situs, bukan melalui penyimpanan kata sandi oleh aplikasi. Ini bukan produk resmi muse.ai.

## Fitur dan batasan

- Lima profil login dengan nama yang dapat diubah. Sesi bertahan selama data aplikasi tidak dihapus. Keberhasilan login tergantung kompatibilitas muse.ai dan penyedia login dengan Android WebView; beberapa penyedia mungkin menolak login di browser tertanam.
- Proxy HTTP `host:port` tanpa autentikasi per profil, diterapkan pada WebView profil tersebut. Tidak mendukung SOCKS atau proxy berkredensial. Jika WebView tidak mendukung proxy, profil dengan proxy tidak akan dibuka. Proxy tidak menggantikan VPN dan operator proxy tetap dapat melihat metadata koneksi.
- VPN eksternal menggunakan koneksi VPN aktif pada perangkat sesuai pengaturan Android/aplikasi VPN. Tidak ada VPN bawaan, tidak ada jaminan VPN selalu aktif: aktifkan *always-on VPN* dan pemblokiran koneksi tanpa VPN di Android jika perangkat mendukung.
- Tombol lokasi tiruan membuka opsi developer Android. Pasang aplikasi mock location terpisah dan pilih di opsi developer; aplikasi ini tidak menyediakan atau mengubah lokasi sendiri. Ketersediaan dan efek lokasi tiruan bergantung pada Android dan layanan terkait.
- Tombol zona waktu membuka pengaturan tanggal dan waktu perangkat; perubahan berlaku untuk seluruh perangkat, bukan per profil. Aplikasi biasa tidak dapat mengubahnya secara otomatis.
- Perubahan proxy berlaku saat profil dibuka lagi. Koneksi selain HTTPS diblokir di browser. Aplikasi tidak mengklaim menyamarkan identitas atau menjamin penerimaan oleh muse.ai.

## Membangun APK

Persyaratan: JDK 17, Android SDK platform 35, build tools, dan Gradle 8.9. Jalankan `gradle assembleDebug`, lalu temukan APK di `app/build/outputs/apk/debug/app-debug.apk`. Debug APK ditandatangani dengan kunci debug dan tidak dimaksudkan untuk distribusi produksi. Workflow GitHub Actions `Android APK` juga membangun dan mengunggah artefak `muse-revive-debug` pada push, pull request, atau pemicu manual.

Android 9 (API 28) atau lebih baru diperlukan. Jika sesi login atau unggahan tidak berjalan karena pembatasan WebView atau situs, gunakan browser resmi; kompatibilitas layanan tidak dapat dijamin.

## Menu profil dan jaringan

Di halaman **Akun Saya**, ketuk profil untuk membukanya, **Atur** untuk mengubah nama/proxy atau menghapus profil, dan **+ Tambah** untuk memakai kembali slot kosong (maksimal lima). Penghapusan meminta konfirmasi dan membersihkan cookie, data situs WebView, cache, izin lokasi, dan kredensial autentikasi HTTP pada proses profil. Pembersihan data situs mengikuti perilaku WebView perangkat; jangan menganggapnya sebagai penghapusan forensik yang terjamin. Untuk menghapus seluruh data aplikasi gunakan pengaturan Android.

Tombol **Uji proxy** mencoba membuat HTTP CONNECT ke `muse.ai:443` lewat alamat proxy yang dimasukkan. Hasil positif tidak menguji login, TLS, semua permintaan WebView, maupun kebocoran jaringan. Status VPN menunjukkan apakah jaringan aktif default Android memiliki transport VPN saat halaman dibuka/dilanjutkan, bukan jaminan seluruh lalu lintas terlindungi; pengaturan VPN per aplikasi atau perubahan jaringan dapat memengaruhi hasil.
