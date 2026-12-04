import { requestJson } from "@/lib/api-client";
import type { Cliente } from "@/features/clientes/types/cliente";

export interface ReporteNuevos {
  desde: string;
  hasta: string;
  total: number;
  porMes: { mes: string; cantidad: number }[]; // mes = "2026-11"
  clientes: Cliente[];
}

export interface ClienteFrecuente {
  idCliente: string;
  nombre: string;
  documento: string;
  reservas: number;
  finalizadas: number;
  diasAlquilados: number;
  ultimoAlquiler: string | null;
}

const cabeceras = (token: string): HeadersInit => ({ Authorization: `Bearer ${token}` });

export function reporteClientesNuevos(token: string, desde: string, hasta: string): Promise<ReporteNuevos> {
  const query = new URLSearchParams();
  if (desde) query.set("desde", desde);
  if (hasta) query.set("hasta", hasta);
  const sufijo = query.toString();
  return requestJson(`/api/v1/cliente/reportes/nuevos${sufijo ? `?${sufijo}` : ""}`, { headers: cabeceras(token) });
}

export function reporteClientesFrecuentes(token: string, limite: number): Promise<ClienteFrecuente[]> {
  return requestJson(`/api/v1/reserva/reportes/clientes-frecuentes?limite=${limite}`, { headers: cabeceras(token) });
}
