# Shinigami Android App

Aplikasi Android (WebView) sederhana untuk membuka **https://s2.shinigami.mx/**.

## Fitur
- Membuka website langsung di dalam aplikasi Android
- **Pull-to-refresh** (tarik layar ke bawah untuk memuat ulang)
- Tombol **Back** kembali ke halaman sebelumnya
- Indikator loading (progress bar)
- Halaman error dengan tombol **Coba Lagi** saat koneksi bermasalah
- **Auto-build APK di GitHub Actions** & otomatis diunggah ke halaman **Releases**

## Cara Mengubah URL Website
Jika domain website berubah di kemudian hari, cukup edit file ini langsung di GitHub:
`app/src/main/res/values/strings.xml`

```xml
<string name="base_url">https://s2.shinigami.mx/</string>
```

Setelah disimpan (commit ke branch `main`), GitHub Actions akan otomatis membangun ulang APK versi terbaru dan merilisnya di tab **Releases**.

## Cara Download APK di Android
1. Buka repository GitHub ini di browser Android.
2. Buka tab **Releases** (atau menu **Actions** → pilih run terbaru → **ShinigamiApp-APK**).
3. Download file **`ShinigamiApp.apk`**.
4. Buka file tersebut dan izinkan *Install from unknown sources* / *Instal dari sumber tidak dikenal* jika diminta.
