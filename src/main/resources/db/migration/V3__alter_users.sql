begin;

do $$
    begin
        if not exists (
            select 1
            from pg_type t
                     join pg_namespace n on n.oid = t.typnamespace
            where t.typname = 'users_gender'
              and n.nspname = 'public'
        ) then
            create type users_gender as enum ('male', 'female', 'unknown');
        end if;
    end
$$;

alter table "users"
    add column if not exists gender users_gender not null default 'unknown',
    add column if not exists phone_number text,
    add column if not exists surname text;

alter table "users"
    add column id_new uuid default gen_random_uuid();

alter table "users"
    alter column id_new set not null;

alter table "users"
    drop constraint users_pkey;

alter table "users"
    add primary key (id_new);

alter table "users"
    drop column id;

alter table "users"
    rename column id_new to id;

alter table "users"
    drop constraint users_email_key;

commit;