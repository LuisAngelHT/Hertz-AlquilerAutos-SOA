/** Genera un archivo .xlsx con una hoja y lo descarga. ExcelJS se carga solo cuando se pide la descarga. */
export async function descargarExcel(
  archivo: string,
  hoja: string,
  encabezados: string[],
  filas: (string | number)[][],
): Promise<void> {
  const { Workbook } = await import("exceljs");
  const libro = new Workbook();
  const pagina = libro.addWorksheet(hoja);
  pagina.addRow(encabezados).font = { bold: true };
  filas.forEach((fila) => pagina.addRow(fila));
  encabezados.forEach((titulo, i) => {
    const largo = Math.max(titulo.length, ...filas.map((f) => String(f[i] ?? "").length));
    pagina.getColumn(i + 1).width = Math.min(45, largo + 3);
  });
  const datos = await libro.xlsx.writeBuffer();
  const url = URL.createObjectURL(
    new Blob([datos], { type: "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet" }),
  );
  const enlace = document.createElement("a");
  enlace.href = url;
  enlace.download = `${archivo}.xlsx`;
  enlace.click();
  URL.revokeObjectURL(url);
}
