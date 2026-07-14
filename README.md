# push-notif

Sistem push notification untuk menggantikan WhatsApp Gateway pada sistem akademik,
menggunakan Firebase Cloud Messaging.

## Struktur

- **`backend/`** — Modul Laravel (API, Job, Service) untuk ditempel ke sistem Laravel existing.
  Lihat `backend/README.md`.
- **`android/`** — Aplikasi Android Kotlin untuk end-user menerima & membaca notifikasi.
  Lihat `android/README.md`.

## Urutan Setup

1. Buat Firebase Project → `backend/README.md` bagian "Setup Firebase"
2. Pasang modul ke Laravel Anda → `backend/README.md`
3. Buka `android/` di Android Studio → `android/README.md`
4. Contoh pemakaian di kode bisnis → `backend/CONTOH-PENGGUNAAN.md`

## Arsitektur Singkat

```
Laravel (Event/Job) -> NotificationService -> FirebaseDriver -> FCM -> Android
                              |
                              v
                         Database (riwayat, status terkirim/dibaca)
```

Firebase hanya sebagai "pengantar" — riwayat & status tetap disimpan di database Laravel,
dan Android tetap sinkron walau HP sempat offline.
