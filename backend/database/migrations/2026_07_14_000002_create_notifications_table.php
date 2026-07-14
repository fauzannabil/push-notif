<?php

use Illuminate\Database\Migrations\Migration;
use Illuminate\Database\Schema\Blueprint;
use Illuminate\Support\Facades\Schema;

return new class extends Migration
{
    public function up(): void
    {
        Schema::create('app_notifications', function (Blueprint $table) {
            $table->id();
            $table->string('title');
            $table->text('body');
            $table->string('type')->comment('mis: submission_schedule, submission_approved, reminder');
            $table->string('reference_id')->nullable()->comment('id data terkait, mis: submission_id');
            $table->json('payload')->nullable()->comment('data tambahan untuk deep-link Android');
            // idempotency: mencegah kiriman dobel jika job di-retry
            $table->string('idempotency_key')->unique()->nullable();
            $table->timestamps();

            $table->index(['type', 'reference_id']);
        });
    }

    public function down(): void
    {
        Schema::dropIfExists('app_notifications');
    }
};
