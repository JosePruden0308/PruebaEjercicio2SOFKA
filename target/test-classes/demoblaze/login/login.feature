@login
Feature: Servicio Login de DemoBlaze (https://api.demoblaze.com/login)
  Como usuario registrado de DemoBlaze
  Quiero autenticarme con mis credenciales
  Para obtener un token de sesion

  Entradas : JSON { "username": <string>, "password": <string codificado en Base64> }
  Salidas  : HTTP 200 con body "Auth_token: <token>" (exito) o { "errorMessage": <string> } (error de negocio)

  Background:
    * def datos = read('classpath:demoblaze/data/usuario-base.json')
    # Precondicion: usuario registrado una sola vez para todo el feature
    * def registrado = callonce read('classpath:demoblaze/common/crear-usuario.feature')
    * url baseUrl
    * path 'login'

  @caso3 @happyPath
  Scenario: CP03 - Usuario y password correcto en login
    * def entrada = { username: '#(registrado.usuario)', password: '#(encodePassword(datos.password))' }
    Given request entrada
    When method post
    Then status 200
    # La API responde con una cadena JSON: "Auth_token: <token>"
    * def cuerpo = JSON.parse(response)
    And match cuerpo == '#regex Auth_token: \\S+'
    * def token = cuerpo.replace('Auth_token: ', '')
    And match token == '#? _.length > 10'
    * karate.log('Token obtenido:', token)
    * call read('classpath:demoblaze/common/evidencia.feature') { caso: 'CP03', descripcion: 'Usuario y password correcto en login', servicio: 'login', url: '#(baseUrl + "/login")', entrada: '#(entrada)', status: '#(responseStatus)', tiempo: '#(responseTime)', salida: '#(response)', esperado: 'HTTP 200 con body "Auth_token: <token>"' }

  @caso4 @negativo
  Scenario Outline: CP04 - Usuario y password incorrecto en login (<variante>)
    * def usuarioPrueba = <usuario>
    * def entrada = { username: '#(usuarioPrueba)', password: '#(encodePassword(<password>))' }
    Given request entrada
    When method post
    Then status 200
    And match response == { errorMessage: '<mensaje>' }
    * call read('classpath:demoblaze/common/evidencia.feature') { caso: '<id>', descripcion: 'Usuario y password incorrecto en login - <variante>', servicio: 'login', url: '#(baseUrl + "/login")', entrada: '#(entrada)', status: '#(responseStatus)', tiempo: '#(responseTime)', salida: '#(response)', esperado: 'HTTP 200 con errorMessage "<mensaje>"' }

    Examples:
      | id    | variante                               | usuario                  | password                 | mensaje              |
      | CP04a | usuario existente y password incorrecto | registrado.usuario       | datos.passwordIncorrecto | Wrong password.      |
      | CP04b | usuario inexistente y password incorrecto | datos.usuarioInexistente | datos.passwordIncorrecto | User does not exist. |
