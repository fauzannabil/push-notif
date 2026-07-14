# Aplikasi Android — Notifikasi Akademik (Kotlin)

Project ini siap dibuka di **Android Studio** (Open project → pilih folder `android-app`).

## Struktur

```
firebase/   -> MyFirebaseMessagingService (terima push, refresh token)
api/        -> Retrofit (komunikasi ke Laravel)
data/local/ -> Room (inbox offline)
data/repository/ -> jembatan API + Room
ui/login/   -> Login
ui/inbox/   -> Daftar notifikasi
ui/detail/  -> Detail notifikasi
model/      -> data class request/response
util/       -> SessionManager (simpan token login)
```

## Langkah Setup (urutan wajib)

### 1. Hubungkan ke Firebase Project yang sama dengan Laravel

Firebase project Android **harus sama** dengan yang dipakai `service-account.json`
di sisi Laravel — kalau beda project, push tidak akan pernah sampai.

1. Buka https://console.firebase.google.com, pilih project yang sudah dibuat di README Laravel.
2. Klik ikon **Android** (Add app) di halaman Project Overview.
3. Isi **Android package name** persis: `com.institusi.notifikasi`
   (harus sama dengan `applicationId` di `app/build.gradle.kts`).
4. Download file **`google-services.json`** yang diberikan.
5. Taruh file tersebut di: `android-app/app/google-services.json`
   (folder yang sama isinya dengan `build.gradle.kts` app-level).

### 2. Sesuaikan URL server

Buka `RetrofitClient.kt`, ganti:
```kotlin
private const val BASE_URL = "https://api.contoh-kampus.ac.id/"
```
dengan URL Laravel Anda yang sebenarnya (harus HTTPS untuk produksi).

### 3. Sesuaikan endpoint login

`ApiService.login()` mengasumsikan Laravel Anda punya endpoint `POST /api/login`
yang mengembalikan `{ token, user: { id, nama, email } }`. Sesuaikan `LoginResponse`
di `model/NotificationModels.kt` jika struktur response Anda beda.

### 4. Build & Run

Buka di Android Studio → Sync Gradle → Run ke emulator/HP.

Test alur:
1. Login → token disimpan, FCM token otomatis dikirim ke `/api/device/register`.
2. Dari Laravel, dispatch `SendPushNotificationJob` (lihat `CONTOH-PENGGUNAAN.php`).
3. Notifikasi muncul di system tray Android + otomatis masuk ke Inbox.
4. Tap notifikasi → detail terbuka → otomatis ditandai "read".

## Catatan Desain (sengaja dibuat simpel)

- **XML + Kotlin**, bukan Jetpack Compose — lebih ringan dipelajari & di-maintain untuk tim kecil.
- **Offline-first**: semua data notifikasi disimpan di Room. Push dari Firebase hanya "pemicu"
  untuk sinkron ulang ke server — jadi kalau HP mati saat notifikasi dikirim, begitu HP hidup
  dan buka app, data tetap lengkap (pull dari `/api/notifications`).
- Badge counter bisa diambil dari `repository.observeUnreadCount()` untuk ditampilkan
  di ikon app (perlu tambahan library shortcut-badger jika ingin badge di launcher icon).
