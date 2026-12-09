package demoblaze;

import com.intuit.karate.Results;
import com.intuit.karate.Runner;
import net.masterthought.cucumber.Configuration;
import net.masterthought.cucumber.ReportBuilder;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class DemoBlazeRunner {

    @BeforeAll
    static void configurarConfianzaTls() throws Exception {
        ConfianzaTls.incluirCertificadosDeWindows();
    }

    @Test
    void ejecutarPruebasDemoBlaze() throws Exception {
        Results results = Runner.path("classpath:demoblaze")
                .tags("~@ignore")
                .outputCucumberJson(true)
                .outputJunitXml(true)
                .parallel(1);

        generarReporteCucumber(results.getReportDir());
        ReporteInformativo.generar(results, new File("target/evidencias"), new File("target/reporte-informativo"));

        assertEquals(0, results.getFailCount(), results.getErrorMessages());
    }

    private static void generarReporteCucumber(String karateOutputPath) {
        File[] jsonFiles = new File(karateOutputPath).listFiles((dir, name) -> name.endsWith(".json"));
        List<String> jsonPaths = new ArrayList<>();
        if (jsonFiles != null) {
            Arrays.stream(jsonFiles).forEach(f -> jsonPaths.add(f.getAbsolutePath()));
        }
        Configuration config = new Configuration(new File("target"), "PruebaDemoBlaze - API Signup/Login");
        config.addClassifications("Herramienta", "Karate");
        config.addClassifications("API", "https://api.demoblaze.com");
        new ReportBuilder(jsonPaths, config).generateReports();
    }
}
