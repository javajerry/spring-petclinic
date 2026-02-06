function fn() {
  var env = karate.env;
  karate.log('karate.env system property was:', env);
  if (!env) {
    env = 'dev';
  }
  var config = {
    env: env,
    baseUrl: 'http://localhost:8080'
  };
  if (env == 'dev') {
    config.baseUrl = 'http://localhost:8080';
  } else if (env == 'staging') {
    config.baseUrl = 'http://staging.petclinic.example.com';
  } else if (env == 'prod') {
    config.baseUrl = 'http://petclinic.example.com';
  }
  return config;
}
