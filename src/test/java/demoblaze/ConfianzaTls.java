package demoblaze;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.TrustManagerFactory;
import javax.net.ssl.X509TrustManager;
import java.io.IOException;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.cert.Certificate;
import java.security.cert.X509Certificate;
import java.util.Collections;

/**
 * En Windows agrega a la confianza TLS de la JVM las autoridades raiz del sistema operativo.
 * En redes con inspeccion TLS la CA corporativa suele estar instalada en Windows pero no en el JDK;
 * asi las pruebas se conectan sin desactivar la validacion del certificado ni del nombre del host.
 */
final class ConfianzaTls {

    private ConfianzaTls() {
    }

    static void incluirCertificadosDeWindows() throws GeneralSecurityException, IOException {
        boolean configuradaExplicitamente = System.getProperty("javax.net.ssl.trustStore") != null
                || System.getProperty("javax.net.ssl.trustStoreType") != null;
        if (!System.getProperty("os.name", "").startsWith("Windows") || configuradaExplicitamente) {
            return;
        }
        KeyStore confianza = KeyStore.getInstance(KeyStore.getDefaultType());
        confianza.load(null, null);
        int indice = 0;
        for (TrustManager gestor : fabricaDeConfianza(null).getTrustManagers()) {
            if (gestor instanceof X509TrustManager x509) {
                for (X509Certificate certificado : x509.getAcceptedIssuers()) {
                    confianza.setCertificateEntry("jdk-" + indice++, certificado);
                }
            }
        }
        KeyStore windows = KeyStore.getInstance("Windows-ROOT");
        windows.load(null, null);
        for (String alias : Collections.list(windows.aliases())) {
            Certificate certificado = windows.getCertificate(alias);
            if (certificado != null) {
                confianza.setCertificateEntry("windows-" + indice++, certificado);
            }
        }
        SSLContext contexto = SSLContext.getInstance("TLS");
        contexto.init(null, fabricaDeConfianza(confianza).getTrustManagers(), null);
        SSLContext.setDefault(contexto);
    }

    private static TrustManagerFactory fabricaDeConfianza(KeyStore almacen) throws GeneralSecurityException {
        TrustManagerFactory fabrica = TrustManagerFactory.getInstance(TrustManagerFactory.getDefaultAlgorithm());
        fabrica.init(almacen);
        return fabrica;
    }
}
