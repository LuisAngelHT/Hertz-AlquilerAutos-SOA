"use client";

import { useEffect, useMemo, useState, type ReactNode } from "react";
import { Download } from "lucide-react";
import { Button } from "@/components/ui/button";
import { Card, CardContent } from "@/components/ui/card";
import { Input } from "@/components/ui/input";
import { ApiRequestError } from "@/lib/api-client";
import { GraficoBarras } from "@/features/clientes/components/grafico";
import { descargarExcel } from "@/features/clientes/lib/descargar-excel";
import {
  reporteClientesFrecuentes,
  reporteClientesNuevos,
  type ClienteFrecuente,
  type ReporteNuevos,
} from "@/features/clientes/lib/reportes-api";

interface Props {
  token: string;
  onAuthExpired: () => void;
}

const fecha = (iso: string | null | undefined) =>
  iso ? new Intl.DateTimeFormat("es-PE", { dateStyle: "short", timeZone: "America/Lima" }).format(new Date(iso)) : "—";

const nombreMes = (mes: string) =>
  new Intl.DateTimeFormat("es-PE", { month: "short", year: "numeric" }).format(new Date(`${mes}-15T12:00:00`));

export function ClientesReportes({ token, onAuthExpired }: Props) {
  return (
    <div className="space-y-8">
      <NuevosPorPeriodo token={token} onAuthExpired={onAuthExpired} />
      <Frecuentes token={token} onAuthExpired={onAuthExpired} />
    </div>
  );
}

function useReporte<T>(cargar: () => Promise<T>, onAuthExpired: () => void) {
  const [datos, setDatos] = useState<T | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    let activo = true;
    cargar()
      .then((respuesta) => {
        if (!activo) return;
        setDatos(respuesta);
        setError(null);
      })
      .catch((cause: unknown) => {
        if (!activo) return;
        if (cause instanceof ApiRequestError && cause.status === 401) {
          onAuthExpired();
          return;
        }
        setDatos(null);
        setError(cause instanceof Error ? cause.message : "No se pudo generar el reporte.");
      });
    return () => {
      activo = false;
    };
  }, [cargar, onAuthExpired]);

  return { datos, error };
}

function NuevosPorPeriodo({ token, onAuthExpired }: Props) {
  const [desde, setDesde] = useState("");
  const [hasta, setHasta] = useState("");
  const cargar = useMemo(() => () => reporteClientesNuevos(token, desde, hasta), [token, desde, hasta]);
  const { datos, error } = useReporte<ReporteNuevos>(cargar, onAuthExpired);
  const categorias = useMemo(() => datos?.porMes.map((m) => nombreMes(m.mes)) ?? [], [datos]);
  const valores = useMemo(() => datos?.porMes.map((m) => m.cantidad) ?? [], [datos]);

  function descargar() {
    if (!datos) return;
    void descargarExcel(
      `clientes-nuevos_${datos.desde}_a_${datos.hasta}`,
      "Clientes nuevos",
      ["Documento", "Nombres", "Apellidos", "Correo", "Teléfono", "Registrado el", "Registrado por"],
      datos.clientes.map((c) => [
        `${c.tipoDocumento} ${c.numeroDocumento}`,
        c.nombres,
        c.apellidos,
        c.email,
        c.telefono ?? "",
        fecha(c.creadoEn),
        c.creadoPor ?? "",
      ]),
    );
  }

  return (
    <Reporte
      titulo="Clientes nuevos por periodo"
      resumen={datos ? `${datos.total} clientes registrados entre el ${datos.desde} y el ${datos.hasta}` : "Cargando..."}
      error={error}
      onDescargar={datos && datos.total > 0 ? descargar : undefined}
      filtros={
        <>
          <label className="text-xs font-medium text-zinc-500">
            Desde
            <Input type="date" value={desde} onChange={(e) => setDesde(e.target.value)} className="mt-1 h-10 rounded-xl" />
          </label>
          <label className="text-xs font-medium text-zinc-500">
            Hasta
            <Input type="date" value={hasta} onChange={(e) => setHasta(e.target.value)} className="mt-1 h-10 rounded-xl" />
          </label>
        </>
      }
    >
      {datos && <GraficoBarras titulo="Clientes nuevos" categorias={categorias} valores={valores} />}
      {datos && datos.total > 0 && (
        <Tabla
          encabezados={["Mes", "Clientes nuevos"]}
          filas={datos.porMes.filter((m) => m.cantidad > 0).map((m) => [nombreMes(m.mes), m.cantidad])}
        />
      )}
    </Reporte>
  );
}

function Frecuentes({ token, onAuthExpired }: Props) {
  const cargar = useMemo(() => () => reporteClientesFrecuentes(token, 10), [token]);
  const { datos, error } = useReporte<ClienteFrecuente[]>(cargar, onAuthExpired);
  const categorias = useMemo(() => datos?.map((c) => c.nombre) ?? [], [datos]);
  const valores = useMemo(() => datos?.map((c) => c.reservas) ?? [], [datos]);
  const encabezados = ["Cliente", "Documento", "Reservas", "Finalizadas", "Días alquilados", "Último alquiler"];
  const filas = (datos ?? []).map((c) => [
    c.nombre,
    c.documento,
    c.reservas,
    c.finalizadas,
    c.diasAlquilados,
    c.ultimoAlquiler ?? "",
  ]);

  return (
    <Reporte
      titulo="Clientes frecuentes"
      resumen="Los 10 clientes con más reservas (no cuentan las canceladas)."
      error={error}
      onDescargar={
        filas.length > 0 ? () => void descargarExcel("clientes-frecuentes", "Clientes frecuentes", encabezados, filas) : undefined
      }
    >
      {datos && datos.length === 0 && <p className="text-sm text-zinc-500">Todavía no hay reservas que contar.</p>}
      {datos && datos.length > 0 && (
        <>
          <GraficoBarras titulo="Reservas" categorias={categorias} valores={valores} horizontal />
          <Tabla encabezados={encabezados} filas={filas} />
        </>
      )}
    </Reporte>
  );
}

function Reporte({
  titulo,
  resumen,
  error,
  filtros,
  onDescargar,
  children,
}: {
  titulo: string;
  resumen: string;
  error: string | null;
  filtros?: ReactNode;
  onDescargar?: () => void;
  children: ReactNode;
}) {
  return (
    <Card className="rounded-2xl border-0 bg-white shadow-sm ring-1 ring-zinc-200/80">
      <CardContent className="space-y-5 p-5 sm:p-7">
        <div className="flex flex-wrap items-end justify-between gap-4">
          <div>
            <h2 className="text-lg font-semibold text-zinc-950">{titulo}</h2>
            <p className="mt-1 text-sm text-zinc-500">{resumen}</p>
          </div>
          <div className="flex flex-wrap items-end gap-3">
            {filtros}
            <Button
              type="button"
              onClick={onDescargar}
              disabled={!onDescargar}
              className="h-10 rounded-xl bg-[#ffd400] px-4 font-semibold text-zinc-950 hover:bg-[#f2c900]"
            >
              <Download className="size-4" aria-hidden="true" />
              Descargar Excel
            </Button>
          </div>
        </div>
        {error && (
          <div role="alert" className="rounded-xl border border-red-200 bg-red-50 px-4 py-3 text-sm text-red-700">
            {error}
          </div>
        )}
        {children}
      </CardContent>
    </Card>
  );
}

function Tabla({ encabezados, filas }: { encabezados: string[]; filas: (string | number)[][] }) {
  return (
    <div className="overflow-x-auto rounded-xl ring-1 ring-zinc-200">
      <table className="w-full text-left text-sm">
        <thead className="bg-zinc-50">
          <tr>
            {encabezados.map((titulo) => (
              <th key={titulo} scope="col" className="px-3 py-2.5 font-semibold text-zinc-700">
                {titulo}
              </th>
            ))}
          </tr>
        </thead>
        <tbody className="divide-y divide-zinc-100">
          {filas.map((fila, i) => (
            <tr key={i}>
              {fila.map((celda, j) => (
                <td key={j} className="px-3 py-2.5 text-zinc-600">
                  {celda}
                </td>
              ))}
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
}
