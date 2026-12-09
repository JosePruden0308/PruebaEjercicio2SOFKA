function fn() {
  var env = karate.env || 'qa';
  karate.log('karate.env =', env);

  var config = {
    env: env,
    baseUrl: 'https://api.demoblaze.com',
    // El front de demoblaze.com envia el password codificado en Base64 (btoa); se replica el mismo comportamiento.
    // Karate recrea estas funciones en los features llamados sin su closure: no deben usar variables externas.
    encodePassword: function (plain) {
      var Base64 = Java.type('java.util.Base64');
      var StandardCharsets = Java.type('java.nio.charset.StandardCharsets');
      return Base64.getEncoder().encodeToString(new java.lang.String(plain).getBytes(StandardCharsets.UTF_8));
    },
    uniqueUsername: function (prefix) {
      return prefix + '_' + java.lang.System.currentTimeMillis() + '_' + Math.floor(Math.random() * 10000);
    }
  };

  karate.configure('connectTimeout', 15000);
  karate.configure('readTimeout', 30000);
  karate.configure('logPrettyRequest', true);
  karate.configure('logPrettyResponse', true);
  // Ultimo recurso (mvn test -DtrustAllSsl=true): desactiva la validacion del certificado y del host.
  // En Windows no suele ser necesario: ConfianzaTls agrega las CA raiz del sistema.
  if (karate.properties['trustAllSsl'] == 'true') {
    karate.configure('ssl', true);
  }
  return config;
}
