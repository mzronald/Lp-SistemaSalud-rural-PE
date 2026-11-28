package servicios;

/** Resultado simple e inmutable de los conteos del sistema. */
public record ReporteGeneral(
        long totalPacientes,
        long totalCitas,
        long citasPendientes,
        long citasAtendidas,
        long citasCanceladas,
        long totalAtenciones,
        double promedioEdad
) {}
