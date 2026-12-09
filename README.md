# PruebaDemoBlaze
Repositorio para practicar automatización con Karate para SOFKA

Las instrucciones de ejecución paso a paso están en [readme.txt](readme.txt), y
los hallazgos y conclusiones del ejercicio, en [conclusiones.txt](conclusiones.txt).

## Requisitos

- JDK 25.
- Maven 3.9 o posterior.

Para compilar el proyecto y las pruebas, ejecuta `mvn test-compile`.
Para ejecutar las pruebas, usa `mvn test` o ejecuta la clase `DemoBlazeRunner`
desde el Test Explorer de VS Code. Las pruebas crean usuarios y envían
credenciales de prueba a la API de DemoBlaze.

En Windows, las pruebas confían en los certificados raíz del JDK y también en
los del sistema operativo. Esto permite ejecutarlas en redes corporativas con
inspección TLS sin desactivar la validación de certificados. Si defines
`javax.net.ssl.trustStore` o `javax.net.ssl.trustStoreType`, se usa esa
configuración.

## Casos de prueba de la API

Las pruebas usan peticiones `POST` con un objeto JSON que contiene `username`
y `password`. La contraseña se codifica en Base64, que no es cifrado. Los
usuarios de prueba se generan con nombres únicos.

### CP01: registro de un usuario nuevo

- **Precondición:** disponer de un nombre de usuario nuevo y una contraseña de prueba.
- **Pasos:** enviar los datos a `https://api.demoblaze.com/signup`.
- **Resultado esperado:** HTTP 200, cadena JSON vacía (`""`) y `Content-Type` que contenga `application/json`.

### CP02: registro de un usuario existente

- **Precondición:** registrar previamente un usuario de prueba.
- **Pasos:** volver a enviar ese usuario y su contraseña a `https://api.demoblaze.com/signup`.
- **Resultado esperado:** HTTP 200 y `{"errorMessage":"This user already exist."}`.

### CP03: inicio de sesión correcto

- **Precondición:** registrar previamente un usuario de prueba.
- **Pasos:** enviar el usuario y su contraseña correcta a `https://api.demoblaze.com/login`.
- **Resultado esperado:** HTTP 200 y la cadena JSON `"Auth_token: <token>"`, con un token de más de diez caracteres.

### CP04a: contraseña incorrecta

- **Precondición:** disponer de un usuario de prueba registrado.
- **Pasos:** enviar el usuario existente y una contraseña incorrecta a `https://api.demoblaze.com/login`.
- **Resultado esperado:** HTTP 200 y `{"errorMessage":"Wrong password."}`.

### CP04b: usuario inexistente

- **Precondición:** disponer de un nombre de usuario que no exista.
- **Pasos:** enviar ese usuario y una contraseña incorrecta a `https://api.demoblaze.com/login`.
- **Resultado esperado:** HTTP 200 y `{"errorMessage":"User does not exist."}`.

Los escenarios están implementados en [signup.feature](src/test/java/demoblaze/signup/signup.feature)
y [login.feature](src/test/java/demoblaze/login/login.feature). Los escenarios
de login comparten un usuario creado como precondición. Los valores de prueba
se configuran en [usuario-base.json](src/test/java/demoblaze/data/usuario-base.json).

Cada ejecución registra los resultados obtenidos en `target/karate-reports`,
`target/cucumber-html-reports` y `target/reporte-informativo`. Los reportes y
registros incluyen la contraseña de prueba codificada en Base64 y tokens de
sesión de los usuarios de prueba; usa solo datos ficticios. Ejecutar nuevamente
las pruebas puede sobrescribir reportes anteriores.
