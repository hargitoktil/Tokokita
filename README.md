# TokoKita – Marketplace UMKM Lokal (Android)

Proyek UAS **Pemrograman Berbasis Perangkat Bergerak** – Universitas Siber Asia
Ninin Sapto Hargiyanto · NIM 260101020078 · Studi kasus: **E-Business**

TokoKita adalah aplikasi e-commerce sederhana untuk membantu UMKM menjual produk lokal
(makanan, minuman, kerajinan, fashion). Alurnya: katalog → detail → keranjang → checkout → pesanan berhasil.

## Cara menjalankan
1. Buka folder ini di **Android Studio** (Ladybug 2024.2 atau lebih baru), pilih *Open*.
2. Tunggu *Gradle Sync* selesai (butuh internet untuk mengunduh dependensi pertama kali).
3. Jalankan di emulator / HP Android 8.0 (API 26) ke atas: tombol ▶ **Run 'app'**.

## Menjalankan pengujian
| Jenis | Lokasi | Perintah |
|---|---|---|
| Unit test (JVM) – 27 test | `app/src/test` | `./gradlew testDebugUnitTest` |
| UI test (Espresso) – 13 test | `app/src/androidTest` | `./gradlew connectedDebugAndroidTest` (emulator harus menyala) |

Di Android Studio: klik kanan folder `test` atau `androidTest` → **Run 'Tests in ...'**.

## Pemetaan materi ke kode
| Materi | Implementasi |
|---|---|
| Activities & Intents | 5 Activity (`MainActivity`, `DetailActivity`, `CartActivity`, `CheckoutActivity`, `SuccessActivity`); explicit intent + extras (`EXTRA_PRODUCT_ID`); Activity Result API (`registerForActivityResult` + `setResult`); implicit intent `ACTION_SEND` (bagikan) & `ACTION_VIEW` (chat WhatsApp); `FLAG_ACTIVITY_CLEAR_TOP` |
| Testing | Unit test JUnit4: `PriceFormatterTest`, `CheckoutValidatorTest`, `CartTest`, `ProductRepositoryTest` |
| Debugging | `AppLog` (tag `TokoKita/*`, hanya aktif di debug), `StrictMode` di `TokoKitaApp`, build type `debug` terpisah, catatan bug di `CartActivity.deleteItem()` |
| Support libraries | AndroidX AppCompat, Material Components 3, RecyclerView + ListAdapter/DiffUtil, ConstraintLayout, CardView, Lifecycle ViewModel + LiveData, Activity KTX, Core SplashScreen, ViewBinding |
| User interaction | Pencarian real-time, filter Chip, stepper jumlah, swipe-to-delete + Undo (Snackbar), validasi form dengan pesan error, menu tema |
| Delightful UX | Splash screen, shared element transition, animasi daftar, animasi centang (AnimatedVectorDrawable), haptic feedback, progress "gratis ongkir", empty state, mode gelap, grid 3 kolom di tablet |
| Testing UI | Espresso + Espresso-Intents + Espresso-Contrib: `CatalogUiTest`, `DetailIntentTest`, `CartUiTest`, `CheckoutFlowTest` |

## Tips debugging
- **Logcat**: filter `tag:TokoKita` untuk melihat alur (buka detail, tambah ke keranjang, validasi gagal, pesanan dibuat).
- **Breakpoint**: pasang di `Cart.add()` atau `CheckoutActivity.submit()`, lalu jalankan **Debug 'app'** (ikon 🐞).
- **Layout Inspector**: *Tools → Layout Inspector* untuk memeriksa hierarki view saat aplikasi berjalan.
- **StrictMode**: peringatan operasi disk/jaringan di main thread muncul di Logcat dengan tag `StrictMode`.
