-- SVC-06 ServicioNotificacion
-- Ejecutar en Supabase SQL Editor como administrador.
-- ANTES de ejecutar: reemplaza CAMBIA_ESTA_CLAVE por la clave que elijas para svc_notificacion. No la subas a Git.
-- Es repetible y solo crea cosas nuevas: no toca las tablas de los otros servicios.

create schema if not exists notificacion;

do $$
begin
  if not exists (select 1 from pg_roles where rolname = 'svc_notificacion') then
    create role svc_notificacion login password 'CAMBIA_ESTA_CLAVE';
  end if;
end
$$;

alter role svc_notificacion set search_path = notificacion;
grant usage on schema notificacion to svc_notificacion;
revoke all on schema notificacion from anon, authenticated;

create table if not exists notificacion.notificacion (
  id             uuid primary key default gen_random_uuid(),
  id_cliente     uuid,
  id_reserva     uuid,
  tipo           varchar(30)   not null
                 check (tipo in ('RESERVA_CONFIRMADA', 'ENTREGA', 'DEVOLUCION', 'GENERAL')),
  canal          varchar(10)   not null check (canal in ('EMAIL', 'SMS')),
  destinatario   varchar(120)  not null,
  asunto         varchar(150),
  mensaje        varchar(2000) not null,
  adjunto        varchar(200),
  estado         varchar(10)   not null check (estado in ('ENVIADO', 'FALLIDO')),
  solicitado_por varchar(120)  not null,
  fecha_envio    timestamptz   not null default now()
);

create index if not exists idx_notificacion_reserva on notificacion.notificacion (id_reserva, tipo);
create index if not exists idx_notificacion_fecha on notificacion.notificacion (fecha_envio desc);

-- Solo se registran y consultan: nunca se modifican ni se borran.
grant select, insert on notificacion.notificacion to svc_notificacion;
revoke update, delete, truncate on notificacion.notificacion from svc_notificacion;

alter table notificacion.notificacion enable row level security;
drop policy if exists svc_notificacion_notificacion on notificacion.notificacion;
create policy svc_notificacion_notificacion
  on notificacion.notificacion
  for all to svc_notificacion
  using (true)
  with check (true);
