"use client";

import { useEffect, useRef } from "react";
import * as echarts from "echarts";

/** Gráfico de barras con Apache ECharts. Con "horizontal" las categorías van en el eje vertical. */
export function GraficoBarras({
  titulo,
  categorias,
  valores,
  horizontal = false,
}: {
  titulo: string;
  categorias: string[];
  valores: number[];
  horizontal?: boolean;
}) {
  const contenedor = useRef<HTMLDivElement>(null);

  useEffect(() => {
    if (!contenedor.current) return;
    const grafico = echarts.init(contenedor.current);
    const ejeCategorias = { type: "category" as const, data: categorias, inverse: horizontal };
    const ejeValores = { type: "value" as const, minInterval: 1 };
    grafico.setOption({
      aria: { enabled: true },
      color: ["#f2b705"],
      tooltip: { trigger: "axis", axisPointer: { type: "shadow" } },
      grid: { left: 8, right: 24, top: 16, bottom: 8, containLabel: true },
      xAxis: horizontal ? ejeValores : ejeCategorias,
      yAxis: horizontal ? ejeCategorias : ejeValores,
      series: [{ name: titulo, type: "bar", data: valores, barMaxWidth: 36 }],
    });
    const ajustar = () => grafico.resize();
    window.addEventListener("resize", ajustar);
    return () => {
      window.removeEventListener("resize", ajustar);
      grafico.dispose();
    };
  }, [titulo, categorias, valores, horizontal]);

  return <div ref={contenedor} role="img" aria-label={titulo} className="h-80 w-full" />;
}
