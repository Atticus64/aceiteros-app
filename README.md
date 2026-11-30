# Aceiteros App

Aplicacion para el manejo, seguimiento de inventario, clientes, ventas
del negocio de aceite automotriz y servicios de mantenimiento que de 
solución a los negocios locales de la ciudad.

## Tecnologías

* Version de SDK: Minimo 23, target 37
* Android 5-8 para que se ejecute en el 90% de dispositivos
* Version de Kotlin: kotlin = "2.2.10"

Ver más detalles en `gradle/libs.versions.toml`

## Configuración de la URL de la API

`API_BASE_URL` se resuelve en este orden (la primera fuente que tenga valor gana):

1. Override de Gradle: `./gradlew assembleDebug -PAPI_BASE_URL=http://192.168.100.100:3000/api/v1/`
2. Variable de entorno: `API_BASE_URL=http://192.168.100.100:3000/api/v1/ ./gradlew assembleDebug`
3. Propiedad `api.base.url` en `local.properties` (archivo ignorado por git, ideal para la IP de cada máquina):
   ```properties
   api.base.url=http://192.168.100.100:3000/api/v1/
   ```
4. Valor por defecto del proyecto.

Si cambias `local.properties` y la URL no se actualiza, ejecuta una vez con
`./gradlew --no-configuration-cache ...` (o limpia `.gradle/configuration-cache`).
El valor se compila en `BuildConfig`: úsalo para URLs de desarrollo, nunca para secretos.


