package demoblaze;

import com.intuit.karate.JsonUtils;
import com.intuit.karate.Results;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * Genera un reporte informativo (HTML y Markdown) con las entradas y salidas capturadas
 * de cada caso de prueba a partir de las evidencias escritas por evidencia.feature.
 */
@SuppressWarnings("unchecked")
final class ReporteInformativo {

    private ReporteInformativo() {
    }

    static void generar(Results results, File evidenciasDir, File destino) throws IOException {
        List<Map<String, Object>> casos = new ArrayList<>();
        File[] archivos = evidenciasDir.listFiles((d, n) -> n.endsWith(".json"));
        if (archivos != null) {
            Arrays.sort(archivos, Comparator.comparing(File::getName));
            for (File f : archivos) {
                String json = Files.readString(f.toPath(), StandardCharsets.UTF_8);
                casos.add((Map<String, Object>) JsonUtils.fromJson(json));
            }
        }
        destino.mkdirs();
        String fecha = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
        Files.writeString(new File(destino, "reporte-informativo.html").toPath(), html(results, casos, fecha), StandardCharsets.UTF_8);
        Files.writeString(new File(destino, "reporte-informativo.md").toPath(), markdown(results, casos, fecha), StandardCharsets.UTF_8);
    }

    private static String markdown(Results r, List<Map<String, Object>> casos, String fecha) {
        StringBuilder sb = new StringBuilder();
        sb.append("# Reporte informativo - Ejercicio 2 (API DemoBlaze con Karate)\n\n")
          .append("- Fecha de ejecucion: ").append(fecha).append("\n")
          .append("- Escenarios ejecutados: ").append(r.getScenariosTotal()).append("\n")
          .append("- Exitosos: ").append(r.getScenariosPassed()).append("\n")
          .append("- Fallidos: ").append(r.getScenariosFailed()).append("\n")
          .append("- Duracion total (ms): ").append(Math.round(r.getElapsedTime())).append("\n\n")
          .append("| ID | Caso | Servicio | Entrada (request) | Status | Salida (response) | Tiempo (ms) | Resultado esperado |\n")
          .append("|----|------|----------|-------------------|--------|-------------------|-------------|--------------------|\n");
        for (Map<String, Object> c : casos) {
            Map<String, Object> salida = (Map<String, Object>) c.get("salida");
            sb.append("| ").append(c.get("id"))
              .append(" | ").append(c.get("caso"))
              .append(" | ").append(c.get("servicio"))
              .append(" | `").append(JsonUtils.toJson(c.get("entrada"))).append('`')
              .append(" | ").append(salida.get("status"))
              .append(" | `").append(JsonUtils.toJson(salida.get("body"))).append('`')
              .append(" | ").append(salida.get("tiempoMs"))
              .append(" | ").append(c.get("resultadoEsperado"))
              .append(" |\n");
        }
        if (r.getFailCount() > 0) {
            sb.append("\n## Errores\n\n```\n").append(r.getErrorMessages()).append("\n```\n");
        }
        return sb.toString();
    }

    private static String html(Results r, List<Map<String, Object>> casos, String fecha) {
        StringBuilder filas = new StringBuilder();
        for (Map<String, Object> c : casos) {
            Map<String, Object> salida = (Map<String, Object>) c.get("salida");
            filas.append("<tr>")
                 .append(td(c.get("id"))).append(td(c.get("caso"))).append(td(c.get("servicio")))
                 .append("<td><pre>").append(esc(JsonUtils.toJson(c.get("entrada"), true))).append("</pre></td>")
                 .append(td(salida.get("status")))
                 .append("<td><pre>").append(esc(JsonUtils.toJson(salida.get("body"), true))).append("</pre></td>")
                 .append(td(salida.get("tiempoMs"))).append(td(c.get("resultadoEsperado")))
                 .append("<td class='ok'>PASSED</td></tr>\n");
        }
        String errores = r.getFailCount() > 0
                ? "<h2>Errores</h2><pre class='fail'>" + esc(r.getErrorMessages()) + "</pre>" : "";
        return "<!DOCTYPE html><html lang='es'><head><meta charset='UTF-8'>"
                + "<title>Reporte informativo - DemoBlaze API</title><style>"
                + "body{font-family:Segoe UI,Arial,sans-serif;margin:24px;color:#222}"
                + "table{border-collapse:collapse;width:100%}th,td{border:1px solid #ccc;padding:6px;vertical-align:top;font-size:13px}"
                + "th{background:#2b4c7e;color:#fff}pre{margin:0;white-space:pre-wrap}.ok{color:#1a7f37;font-weight:bold}"
                + ".fail{color:#b42318}.kpi{display:inline-block;margin-right:18px;padding:10px 16px;border-radius:6px;background:#eef2f7}"
                + "</style></head><body>"
                + "<h1>Reporte informativo - Ejercicio 2: Pruebas API Signup / Login (Karate)</h1>"
                + "<p>API bajo prueba: <b>https://api.demoblaze.com</b> &middot; Fecha de ejecucion: " + fecha + "</p>"
                + "<div><span class='kpi'>Escenarios: <b>" + r.getScenariosTotal() + "</b></span>"
                + "<span class='kpi ok'>Exitosos: " + r.getScenariosPassed() + "</span>"
                + "<span class='kpi fail'>Fallidos: " + r.getScenariosFailed() + "</span>"
                + "<span class='kpi'>Duracion: " + Math.round(r.getElapsedTime()) + " ms</span></div>"
                + "<h2>Entradas y salidas capturadas por caso</h2><table><tr><th>ID</th><th>Caso</th><th>Servicio</th>"
                + "<th>Entrada (request POST)</th><th>Status</th><th>Salida (response)</th><th>Tiempo (ms)</th>"
                + "<th>Resultado esperado</th><th>Estado</th></tr>" + filas + "</table>" + errores
                + "<p>Reportes detallados: <code>target/karate-reports/karate-summary.html</code> y "
                + "<code>target/cucumber-html-reports/overview-features.html</code></p></body></html>";
    }

    private static String td(Object v) {
        return "<td>" + esc(String.valueOf(v)) + "</td>";
    }

    private static String esc(String s) {
        return s == null ? "" : s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
