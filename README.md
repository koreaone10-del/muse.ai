# MuseDeck

**Semua akunmu, satu tempat.**

MuseDeck adalah aplikasi Android pihak ketiga untuk mengelola banyak akun Muse dalam satu aplikasi. Setiap akun memiliki sesi login terpisah, sehingga kamu dapat berpindah akun tanpa keluar-masuk berulang kali.

> MuseDeck dikembangkan secara independen oleh **Royan Royani** dan tidak berafiliasi dengan Meta.

## Screenshot

Screenshot tampilan MuseDeck tersedia sebagai berkas `MuseDeck-1.0.0-screenshots.zip` di halaman **Releases**.

## Fitur utama

- **Multi-akun dengan sesi terpisah** — cookie dan sesi login tiap akun tersimpan terpisah di perangkat.
- **Tab hangat** — akun yang baru dibuka tetap siap digunakan dan dapat dilanjutkan dengan cepat.
- **Broadcast** — kirim pesan yang sama ke beberapa akun, dengan template pesan, jeda antar akun, dan status pengiriman per akun.
- **Muse Talk (Premium)** — kirim pesan dari satu akun Muse ke akun Muse lain yang kamu kelola.
- **Auto Approve (Premium)** — membantu menyetujui permintaan yang jelas aman, dengan pagar keamanan dan catatan audit. Tindakan berisiko seperti menghapus, membayar, mentransfer, atau memasukkan kata sandi tidak disetujui otomatis.
- **Monitor & Sesi** — lihat aktivitas, akun terhubung, tab aktif, riwayat, notifikasi, dan unduhan dari data nyata di perangkat.
- **Grup, label, dan catatan akun** — kelompokkan akun untuk kerja, pribadi, klien, atau kategori buatanmu sendiri.
- **Kunci aplikasi** — PIN dan biometrik yang didukung perangkat, kunci otomatis, serta perlindungan dari percobaan PIN berulang.
- **Cadangan & pulihkan** — simpan cadangan data MuseDeck dan pulihkan saat diperlukan. Sesi login WebView tidak ikut berpindah ke perangkat lain.
- **Jaringan (Beta)** — cek IP, server VPN gratis publik, konfigurasi VPN manual, Proxy Semua Akun, dan Proxy per Akun (Premium). Kecepatan dan ketersediaan server gratis tidak dijamin; periksa IP setelah tersambung dan jangan gunakan server publik untuk hal sensitif.
- **Kustomisasi Premium** — warna aksen, ikon aplikasi bawaan, wallpaper, bentuk ikon, ukuran huruf, dan kepadatan tampilan.
- **Bahasa Indonesia & English** — mengikuti bahasa sistem secara bawaan dan dapat diubah manual.
- **Pembaruan dari GitHub** — Cek Pembaruan di dalam aplikasi mengunduh APK versi baru, memverifikasi checksum bila tersedia, lalu membuka pemasang Android untuk persetujuanmu.

## Free dan Premium

|  | Free | Premium |
| --- | --- | --- |
| Jumlah akun | Maksimal 2 akun | Sampai 100 akun |
| Multi-akun & sesi terpisah | Ya | Ya |
| Broadcast | Ya | Ya |
| Muse Talk | Tidak | Ya |
| Auto Approve | Tidak | Ya |
| Kustomisasi tampilan & ikon | Tidak | Ya |
| Proxy per Akun (Beta) | Tidak | Ya |
| Pembaruan aplikasi | Ya | Ya |

**Premium: Rp49.000, sekali beli untuk selamanya** — bukan langganan.

- Uji coba Premium gratis **7 hari**, sekali per perangkat.
- Satu kunci aktivasi berlaku untuk **satu perangkat**.
- Pindah perangkat **1 kali gratis** melalui developer.
- Garansi **7 hari uang kembali**.
- Pemesanan dilakukan melalui tombol WhatsApp atau Telegram di halaman Premium dalam aplikasi. ID perangkat tampil di halaman tersebut untuk dikirim kepada developer.

## Cara instal

MuseDeck dibagikan sebagai APK langsung dari halaman rilis repo ini, bukan melalui Google Play Store.

1. Unduh APK MuseDeck terbaru dari halaman **Releases**.
2. Ketuk file APK dan izinkan instalasi dari sumber tersebut bila Android memintanya.
3. Buka MuseDeck, baca dan setujui Kebijakan Privasi, lalu tambahkan akunmu.
4. Hanya unduh MuseDeck dari repo resmi ini agar kamu mendapatkan APK asli dari developer.

Minimal Android **8.0**.

## Cara memperbarui

Buka **Pengaturan > Cek Pembaruan** atau **Tentang Aplikasi > Cek Pembaruan**. Bila ada versi baru, MuseDeck mengunduhnya di dalam aplikasi, memverifikasi berkasnya, lalu menampilkan tombol **Instal Pembaruan**. Persetujuan akhir tetap kamu berikan di pemasang Android.

Pengguna Free juga dapat memperbarui aplikasi, tetap dengan batasan paket Free.

## Keamanan & privasi

- Sesi dan cookie akun tersimpan lokal di perangkatmu dan tidak dikirim ke server developer.
- Data sensitif dilindungi enkripsi di perangkat.
- Kamera, mikrofon, dan lokasi hanya diminta saat Muse di dalam akun benar-benar membutuhkannya, dengan penjelasan akun dan situs yang meminta.
- MuseDeck tidak menampilkan sisa token Muse karena tidak ada jalur resmi untuk membacanya; angka yang ditampilkan berasal dari aktivitas nyata di perangkat.
- Broadcast bergantung pada tampilan kotak pesan muse.ai dan akun yang sudah login. Bila pengiriman gagal, MuseDeck menampilkan alasan kegagalannya per akun.
- Broadcast terjadwal menampilkan notifikasi untuk diketuk, bukan mengirim diam-diam saat aplikasi tertutup.

## Verifikasi APK resmi

Sidik jari SHA-256 sertifikat penandatanganan rilis resmi MuseDeck:

```text
AD:45:87:77:3F:89:A3:32:B0:DB:83:FA:68:DE:43:B5:CF:28:A8:A9:5B:57:60:3C:88:BA:9A:EE:82:94:B7:C7
```

Checksum SHA-256 `MuseDeck-1.0.0.apk`:

```text
fd173c0fc506fa7dcc44658cf7b1feb2976be10d8933208284f90124d037915b
```

## Bantuan & kontak developer

- Telegram: [@royan_royani](https://t.me/royan_royani)
- GitHub: [github.com/royanroyani](https://github.com/royanroyani)
- Email: [royanroyani@outlook.com](mailto:royanroyani@outlook.com)
- WhatsApp: melalui tombol Hubungi Developer di dalam aplikasi

Untuk laporan bug, gunakan menu **Bantuan > Lapor Bug** di dalam aplikasi agar versi aplikasi dan ID perangkat terisi otomatis.

## Hak cipta

© Royan Royani. MuseDeck adalah aplikasi pihak ketiga dan tidak berafiliasi dengan Meta. Nama dan merek Muse adalah milik pemiliknya masing-masing.
