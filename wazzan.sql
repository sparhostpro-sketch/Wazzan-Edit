-- شغّل الملف ده مرة واحدة في Supabase > SQL Editor
create table if not exists public.wazzan_projects (
  id text primary key,
  device_id text not null,
  name text,
  data jsonb,
  updated_at timestamptz default now()
);

alter table public.wazzan_projects enable row level security;

drop policy if exists "wazzan_all" on public.wazzan_projects;
create policy "wazzan_all" on public.wazzan_projects
  for all to anon using (true) with check (true);
