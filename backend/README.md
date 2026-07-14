# Modul Push Notification (Laravel + FCM)

Modul ini menggantikan `WhatsappHelper` dengan Firebase Cloud Messaging,
tanpa mengubah alur bisnis existing Anda.

## 1. Instalasi Package

```bash
composer require kreait/laravel-firebase
```

## 2. Setup Firebase (lakukan sebelum langkah lain)

1. Buka https://console.firebase.google.com → **Add project**.
2. Beri nama project, misalnya `sistem-akademik-notif`.
3. Setelah project jadi → masuk ke **Project Settings (ikon gerigi) → Service accounts**.
4. Klik **Generate new private key** → unduh file JSON.
5. Simpan file itu di server Laravel Anda di:
   `storage/app/firebase/service-account.json`
   (folder ini **jangan** masuk git — tambahkan ke `.gitignore`).
6. Di project Firebase yang sama → **Project Settings → General → Add app → Android**
   untuk didaftarkan nanti oleh app Kotlin (lihat folder `android-app`).

## 3. Copy File

Salin seluruh isi folder `app/`, `database/migrations/`, ke project Laravel Anda
(struktur folder sudah sama persis, tinggal timpa/gabung).

Tempelkan isi `routes/api.php` di sini ke `routes/api.php` project Anda.
Tempelkan isi `config/services.php` di sini ke dalam array `config/services.php` project Anda.

## 4. Migrasi Database

```bash
php artisan migrate
```

## 5. Daftarkan Driver (lihat CONTOH-PENGGUNAAN.md bagian 1)

Tambahkan binding `PushDriverInterface -> FirebaseDriver` di `AppServiceProvider::register()`.

## 6. Ganti Pemanggilan Lama

Cari semua tempat yang memanggil `WhatsappHelper::send(...)` dan ganti dengan
`SendPushNotificationJob::dispatch(...)` — lihat contoh lengkap di `CONTOH-PENGGUNAAN.md`.

## 7. Auth API

Modul ini mengasumsikan Anda sudah memakai **Laravel Sanctum** untuk autentikasi API
(dipakai Android untuk login & memanggil endpoint). Jika belum:

```bash
php artisan install:api
```

## Ringkasan Endpoint untuk Android

| Method | Endpoint                     | Fungsi                              |
|--------|-------------------------------|--------------------------------------|
| POST   | /api/login                    | (pakai auth existing Anda)           |
| POST   | /api/device/register          | Simpan/refresh FCM token             |
| POST   | /api/device/unregister         | Nonaktifkan device saat logout       |
| GET    | /api/notifications             | Inbox (paginated)                    |
| GET    | /api/notifications/{id}        | Detail satu notifikasi               |
| GET    | /api/notifications/unread-count| Badge counter                        |
| POST   | /api/notifications/read        | Tandai sudah dibaca                  |
