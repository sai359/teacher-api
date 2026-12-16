-- Teacher's own schema. It lives in the Supabase Postgres database but is NOT exposed through
-- Supabase's REST API: only teacher-api (with its own DB credentials) can read or write it.

-- One memory = a moment: when it happened, which life area, how it felt, a note, optional place.
-- note and place are encrypted by the application (AES-256-GCM, per-user key) before they get here.
create table teacher.memory (
    id               uuid primary key,
    user_id          uuid        not null,
    occurred_at      timestamptz not null,
    area             text        not null check (area in ('health','career','investments','mental-health',
                                                          'emotional-support','family','spirituality','other')),
    mood             text        check (mood in ('good','hard','mixed')),
    note_ciphertext  bytea,
    place_ciphertext bytea,
    created_at       timestamptz not null default now(),
    updated_at       timestamptz not null default now()
);
create index memory_user_occurred_idx on teacher.memory (user_id, occurred_at desc);

-- Photos and videos attached to a memory. The file itself is in S3; this row is its record.
-- status: pending (upload link issued) -> uploaded (verified in S3) -> ready (processed) | failed
create table teacher.memory_media (
    id            uuid primary key,
    memory_id     uuid        not null references teacher.memory(id) on delete cascade,
    user_id       uuid        not null,
    s3_key        text        not null unique,
    kind          text        not null check (kind in ('image','video')),
    content_type  text        not null,
    size_bytes    bigint      not null check (size_bytes > 0),
    width         int,
    height        int,
    duration_ms   int,
    status        text        not null default 'pending' check (status in ('pending','uploaded','ready','failed')),
    created_at    timestamptz not null default now(),
    uploaded_at   timestamptz
);
create index memory_media_memory_idx on teacher.memory_media (memory_id);
create index memory_media_user_idx on teacher.memory_media (user_id);

-- Envelope encryption: each user has their own data key, stored only in wrapped (encrypted) form.
-- Unwrapping needs the master key in AWS KMS, which never leaves KMS.
create table teacher.user_data_key (
    user_id       uuid primary key,
    wrapped_key   bytea       not null,
    key_provider  text        not null,   -- 'kms' or 'local' (dev only)
    master_key_id text        not null,
    created_at    timestamptz not null default now()
);
