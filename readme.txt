PRUEBA TÉCNICA - EJERCICIO 2
Pruebas de los servicios REST Signup y Login de DemoBlaze con Karate
=====================================================================

Repositorio: https://github.com/JosePrudo/PruebaDemoBlaze


1. OBJETIVO
-----------
Probar los servicios REST de registro (signup) e inicio de sesión (login) de
https://www.demoblaze.com/, identificando las entradas y capturando las
salidas de estos casos:

  CP01   Crear un nuevo usuario en signup.
  CP02   Intentar crear un usuario ya existente.
  CP03   Usuario y password correcto en login.
  CP04a  Usuario existente y password incorrecto en login.
  CP04b  Usuario inexistente y password incorrecto en login.

Servicios probados:

  Signup: POST https://api.demoblaze.com/signup
  Login:  POST https://api.demoblaze.com/login


2. HERRAMIENTAS
---------------
  - Karate 1.5.1 (karate-junit5): pruebas de servicios REST.
  - JUnit 5: ejecución de las pruebas.
  - Maven: dependencias, compilación y ejecución.
  - cucumber-reporting 5.8.4: reporte HTML en formato Cucumber.


3. REQUISITOS PREVIOS
---------------------
  - JDK 25.
  - Maven 3.9 o posterior.
  - Git.
  - Acceso a Internet a https://api.demoblaze.com y al repositorio central
    de Maven, para descargar las dependencias.

Para verificar las versiones instaladas, ejecutar en una terminal:

  java -version
  mvn -version

Ambos comandos deben mostrar Java 25.


4. EJECUCIÓN PASO A PASO
------------------------
Paso 1. Clonar el repositorio:

          git clone https://github.com/JosePrudo/PruebaDemoBlaze.git

Paso 2. Entrar en la carpeta del proyecto:

          cd PruebaDemoBlaze

Paso 3. Ejecutar las pruebas:

          mvn clean test

        En la primera ejecución, Maven descarga las dependencias. Después
        compila el proyecto, ejecuta los cinco escenarios y genera los
        reportes.

Paso 4. Revisar el resultado en la consola. Una ejecución correcta muestra:

          Tests run: 1, Failures: 0, Errors: 0, Skipped: 0
          BUILD SUCCESS

        JUnit cuenta una sola prueba porque la clase DemoBlazeRunner ejecuta
        los cinco escenarios de Karate. El resumen de Karate en la consola
        debe indicar 5 escenarios exitosos (passed) y 0 fallidos (failed).

Paso 5. Abrir los reportes en un navegador (ver la sección 5).

También se puede ejecutar la clase src/test/java/demoblaze/DemoBlazeRunner.java
desde un IDE, por ejemplo, desde el Test Explorer de VS Code.


5. REPORTES Y EVIDENCIAS
------------------------
Cada ejecución genera estos archivos:

  target/karate-reports/karate-summary.html
      Reporte de Karate con cada paso, petición y respuesta.

  target/cucumber-html-reports/overview-features.html
      Reporte HTML en formato Cucumber.

  target/reporte-informativo/reporte-informativo.html
  target/reporte-informativo/reporte-informativo.md
      Tabla con la entrada, el código HTTP, la salida y el tiempo de
      respuesta de cada caso.

  target/evidencias/CP01.json a target/evidencias/CP04b.json
      Entrada y salida capturadas de cada caso, en formato JSON.

  target/surefire-reports/
      Resultado de JUnit.

Se recomienda ejecutar "mvn clean test" para que la carpeta target solo
contenga los reportes de la última ejecución. Sin "clean", Karate guarda el
reporte anterior en target/karate-reports_<marca de tiempo>.


6. ENTRADAS Y SALIDAS POR CASO
------------------------------
Todas las peticiones usan el método POST, el encabezado
"Content-Type: application/json" y este cuerpo:

  {"username": "<usuario>", "password": "<password codificado en Base64>"}

El password se codifica en Base64, igual que en la página de DemoBlaze.
Base64 es una codificación reversible, no un cifrado.

Ambos servicios responden con el código HTTP 200 en todos los casos; el
resultado se identifica por el cuerpo de la respuesta:

  CP01 - Crear un nuevo usuario (signup)
    Entrada: usuario nuevo y password de prueba.
    Salida:  "" (cadena JSON vacía).

  CP02 - Intentar crear un usuario ya existente (signup)
    Entrada: usuario registrado previamente por la prueba.
    Salida:  {"errorMessage":"This user already exist."}

  CP03 - Usuario y password correcto (login)
    Entrada: usuario registrado por la prueba y su password.
    Salida:  "Auth_token: <token>"

  CP04a - Usuario existente y password incorrecto (login)
    Entrada: usuario registrado por la prueba y un password incorrecto.
    Salida:  {"errorMessage":"Wrong password."}

  CP04b - Usuario inexistente y password incorrecto (login)
    Entrada: usuario no registrado y un password incorrecto.
    Salida:  {"errorMessage":"User does not exist."}


7. DATOS DE PRUEBA
------------------
Los datos de prueba están en src/test/java/demoblaze/data/usuario-base.json:
prefijo de los usuarios, password, password incorrecto y usuario
inexistente.

Cada ejecución registra tres usuarios nuevos con nombres únicos, con el
formato sofka_qa_<milisegundos>_<número aleatorio>. Por eso, las pruebas
pueden repetirse sin conflictos. Los usuarios creados permanecen en
DemoBlaze.


8. ESTRUCTURA DEL PROYECTO
--------------------------
  pom.xml
      Dependencias y configuración de Maven.
  src/test/java/karate-config.js
      Configuración global: URL base, codificación del password y
      generación de nombres de usuario.
  src/test/java/demoblaze/DemoBlazeRunner.java
      Ejecuta los features y genera los reportes.
  src/test/java/demoblaze/ReporteInformativo.java
      Genera el reporte informativo de entradas y salidas.
  src/test/java/demoblaze/ConfianzaTls.java
      En Windows, hace que Java confíe también en las autoridades raíz del
      sistema (ver la sección 9).
  src/test/java/demoblaze/signup/signup.feature
      Casos CP01 y CP02.
  src/test/java/demoblaze/login/login.feature
      Casos CP03, CP04a y CP04b.
  src/test/java/demoblaze/common/crear-usuario.feature
      Precondición: registra un usuario nuevo.
  src/test/java/demoblaze/common/evidencia.feature
      Guarda la entrada y la salida de cada caso.
  src/test/java/demoblaze/data/usuario-base.json
      Datos de prueba.
  conclusiones.txt
      Hallazgos y conclusiones del ejercicio.


9. SOLUCIÓN DE PROBLEMAS
------------------------
"release version 25 not supported"
    Maven usa un JDK anterior a la versión 25. Instalar JDK 25 y configurar
    la variable JAVA_HOME.

"PKIX path building failed"
    Java no confía en el certificado de la conexión. Suele ocurrir en redes
    corporativas que inspeccionan el tráfico HTTPS. En Windows, las pruebas
    confían automáticamente en las autoridades raíz del sistema. En otros
    sistemas, importar el certificado raíz de la red en el almacén de
    confianza del JDK. Como último recurso, ejecutar:

      mvn clean test -DtrustAllSsl=true

    Esta opción desactiva la validación de certificados; usarla solo para
    diagnóstico.

Errores de conexión o de tiempo de espera
    Las pruebas dependen de que https://api.demoblaze.com esté disponible.


10. CONSIDERACIONES
-------------------
  - DemoBlaze es un servicio público de demostración: usar solo datos
    ficticios.
  - Los reportes incluyen el password de prueba codificado en Base64 y los
    tokens de sesión de los usuarios de prueba.
