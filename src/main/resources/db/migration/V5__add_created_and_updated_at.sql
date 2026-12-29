alter table "users"
    add column if not exists created_at timestamptz,
    add column if not exists updated_at timestamptz default null;

alter table "users"
    alter column created_at set default now();