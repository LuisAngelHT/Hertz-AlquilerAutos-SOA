-- Auditoria de clientes: quien creo la ficha y quien la modifico por ultima vez.
-- Ejecutar en Supabase SQL Editor como administrador, ANTES de volver a desplegar service-cliente.
-- Solo agrega dos columnas opcionales: no borra ni cambia datos y se puede repetir.

alter table cliente.cliente add column if not exists creado_por      varchar(120);
alter table cliente.cliente add column if not exists actualizado_por varchar(120);

grant select (creado_por, actualizado_por) on cliente.cliente to svc_cliente;
grant insert (creado_por, actualizado_por) on cliente.cliente to svc_cliente;
grant update (actualizado_por) on cliente.cliente to svc_cliente;
