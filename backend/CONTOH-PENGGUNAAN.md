# Contoh Penggunaan

## 1. Binding driver — taruh di `app/Providers/AppServiceProvider.php`

Ini titik **satu-satunya** yang perlu diubah jika kelak ganti channel
(mis. balik ke WhatsApp sebagai fallback, atau tambah Email/Telegram).

```php
use App\Services\PushNotification\FirebaseDriver;
use App\Services\PushNotification\PushDriverInterface;

public function register(): void
{
    $this->app->bind(PushDriverInterface::class, FirebaseDriver::class);
}
```

## 2. Mengganti kode lama

Dulu:
```php
WhatsappHelper::send($mahasiswa->no_hp, "Surat Anda telah disetujui");
```

Sekarang, di Controller/Observer Anda:

```php
use App\Jobs\SendPushNotificationJob;

// --- Kirim ke SATU mahasiswa (submission approved) ---
SendPushNotificationJob::dispatch(
    title: 'Surat Disetujui',
    body: "Surat Anda untuk sidang telah disetujui.",
    type: 'submission_approved',
    referenceId: (string) $submission->id,
    payload: ['submission_id' => $submission->id, 'url' => "submission/{$submission->id}"],
    userIds: [$submission->user_id],
    idempotencyKey: "submission_approved_{$submission->id}", // mencegah kiriman dobel kalau job di-retry
);
```

```php
// --- Kirim ke BEBERAPA user (mis. dosen penguji) ---
SendPushNotificationJob::dispatch(
    title: 'Jadwal Sidang',
    body: 'Anda dijadwalkan menjadi penguji pada sidang tanggal 20 Juli.',
    type: 'submission_schedule',
    referenceId: (string) $submission->id,
    payload: ['submission_id' => $submission->id],
    userIds: $dosenPenguji->pluck('id')->all(),
    idempotencyKey: "jadwal_sidang_{$submission->id}",
);
```

```php
// --- Kirim ke SEMUA user aktif (send to all) ---
SendPushNotificationJob::dispatch(
    title: 'Pengumuman',
    body: 'Libur semester genap dimulai 1 Agustus.',
    type: 'announcement',
    userIds: null, // null artinya broadcast ke semua
    idempotencyKey: 'announcement_libur_genap_2026',
);
```

```php
// --- Kirim berdasarkan ROLE (mis. semua dosen) ---
$dosenIds = \App\Models\User::where('role', 'dosen')->pluck('id')->all();
SendPushNotificationJob::dispatch(
    title: 'Rapat Prodi',
    body: 'Rapat koordinasi prodi hari Jumat jam 10.00.',
    type: 'announcement',
    userIds: $dosenIds,
);
```
