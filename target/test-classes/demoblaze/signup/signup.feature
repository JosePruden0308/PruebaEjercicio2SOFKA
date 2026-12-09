@signup
Feature: Servicio Signup de DemoBlaze (https://api.demoblaze.com/signup)
  Como usuario de DemoBlaze
  Quiero registrarme en la tienda
  Para poder autenticarme y realizar compras

  Entradas : JSON { "username": <string>, "password": <string codificado en Base64> }
  Salidas  : HTTP 200 con body "" (exito) o { "errorMessage": <string> } (error de negocio)

  Background:
    * def datos = read('classpath:demoblaze/data/usuario-base.json')
    * url baseUrl
    * path 'signup'

  @caso1 @happyPath
  Scenario: CP01 - Crear un nuevo usuario en signup
    * def usuario = uniqueUsername(datos.prefijoUsuario)
    * def entrada = { username: '#(usuario)', password: '#(encodePassword(datos.password))' }
    Given request entrada
    When method post
    Then status 200
    # La API responde con la cadena JSON vacia ("")
    * def cuerpo = JSON.parse(response)
    And match cuerpo == ''
    And match header Content-Type contains 'application/json'
    * call read('classpath:demoblaze/common/evidencia.feature') { caso: 'CP01', descripcion: 'Crear un nuevo usuario en signup', servicio: 'signup', url: '#(baseUrl + "/signup")', entrada: '#(entrada)', status: '#(responseStatus)', tiempo: '#(responseTime)', salida: '#(response)', esperado: 'HTTP 200 con body vacio (""), usuario registrado' }

  @caso2 @negativo
  Scenario: CP02 - Intentar crear un usuario ya existente
    # Precondicion: se registra un usuario para garantizar que ya exista
    * def precondicion = call read('classpath:demoblaze/common/crear-usuario.feature')
    * def entrada = { username: '#(precondicion.usuario)', password: '#(encodePassword(datos.password))' }
    Given request entrada
    When method post
    Then status 200
    And match response == { errorMessage: 'This user already exist.' }
    * call read('classpath:demoblaze/common/evidencia.feature') { caso: 'CP02', descripcion: 'Intentar crear un usuario ya existente', servicio: 'signup', url: '#(baseUrl + "/signup")', entrada: '#(entrada)', status: '#(responseStatus)', tiempo: '#(responseTime)', salida: '#(response)', esperado: 'HTTP 200 con errorMessage "This user already exist."' }
