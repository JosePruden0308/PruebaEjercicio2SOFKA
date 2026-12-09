@ignore
Feature: Utilitario - crear un usuario nuevo en el servicio signup (precondicion)

  Scenario: Crear usuario
    * def datos = read('classpath:demoblaze/data/usuario-base.json')
    * def usuario = uniqueUsername(datos.prefijoUsuario)
    * def passwordPlano = datos.password
    Given url baseUrl
    And path 'signup'
    And request { username: '#(usuario)', password: '#(encodePassword(passwordPlano))' }
    When method post
    Then status 200
    And assert !response.errorMessage
