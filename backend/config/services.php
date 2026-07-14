<?php

// Tambahkan blok 'firebase' berikut ke dalam array yang dikembalikan config/services.php Anda.

return [

    'firebase' => [
        // Path ke file JSON service-account yang didownload dari Firebase Console
        // (Project Settings -> Service Accounts -> Generate new private key)
        'credentials' => env('FIREBASE_CREDENTIALS', storage_path('app/firebase/service-account.json')),
    ],

];
