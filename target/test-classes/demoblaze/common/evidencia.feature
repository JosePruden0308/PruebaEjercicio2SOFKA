@ignore
Feature: Utilitario para registrar la evidencia (entrada y salida) de cada caso de prueba

  Scenario: Guardar evidencia en target/evidencias
    * def evidencia =
      """
      {
        id: '#(caso)',
        caso: '#(descripcion)',
        servicio: '#(servicio)',
        metodo: 'POST',
        url: '#(url)',
        entrada: '#(entrada)',
        salida: {
          status: '#(status)',
          tiempoMs: '#(tiempo)',
          body: '#(salida)'
        },
        resultadoEsperado: '#(esperado)',
        fecha: '#(new java.util.Date().toString())'
      }
      """
    * karate.write(evidencia, 'evidencias/' + caso + '.json')
