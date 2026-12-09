# Reporte informativo - Ejercicio 2 (API DemoBlaze con Karate)

- Fecha de ejecucion: 2026-12-09 12:14:49
- Escenarios ejecutados: 5
- Exitosos: 5
- Fallidos: 0
- Duracion total (ms): 9316

| ID | Caso | Servicio | Entrada (request) | Status | Salida (response) | Tiempo (ms) | Resultado esperado |
|----|------|----------|-------------------|--------|-------------------|-------------|--------------------|
| CP01 | Crear un nuevo usuario en signup | signup | `{"username":"sofka_qa_1796836485144_4962","password":"U29ma2EyMDI2Kg=="}` | 200 | `"\"\"\n"` | 686 | HTTP 200 con body vacio (""), usuario registrado |
| CP02 | Intentar crear un usuario ya existente | signup | `{"username":"sofka_qa_1796836485881_4977","password":"U29ma2EyMDI2Kg=="}` | 200 | `{"errorMessage":"This user already exist."}` | 803 | HTTP 200 con errorMessage "This user already exist." |
| CP03 | Usuario y password correcto en login | login | `{"username":"sofka_qa_1796836480392_7841","password":"U29ma2EyMDI2Kg=="}` | 200 | `"\"Auth_token: c29ma2FfcWFfMTc5NjgzNjQ4MDM5Ml83ODQxMTc5NzQzNg==\"\n"` | 766 | HTTP 200 con body "Auth_token: <token>" |
| CP04a | Usuario y password incorrecto en login - usuario existente y password incorrecto | login | `{"username":"sofka_qa_1796836480392_7841","password":"Q2xhdmVFcnJvbmVhMTIz"}` | 200 | `{"errorMessage":"Wrong password."}` | 621 | HTTP 200 con errorMessage "Wrong password." |
| CP04b | Usuario y password incorrecto en login - usuario inexistente y password incorrecto | login | `{"username":"usuario_que_no_existe_sofka_9z8y7x","password":"Q2xhdmVFcnJvbmVhMTIz"}` | 200 | `{"errorMessage":"User does not exist."}` | 572 | HTTP 200 con errorMessage "User does not exist." |
