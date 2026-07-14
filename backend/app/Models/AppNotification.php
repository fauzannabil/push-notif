<?php

namespace App\Models;

use Illuminate\Database\Eloquent\Factories\HasFactory;
use Illuminate\Database\Eloquent\Model;
use Illuminate\Database\Eloquent\Relations\HasMany;

class AppNotification extends Model
{
    use HasFactory;

    protected $fillable = [
        'title', 'body', 'type', 'reference_id', 'payload', 'idempotency_key',
    ];

    protected $casts = [
        'payload' => 'array',
    ];

    public function receivers(): HasMany
    {
        return $this->hasMany(NotificationReceiver::class);
    }
}
