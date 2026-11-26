# CORPALIV | Alba Lab

Aplicación Android de apoyo a la difusión institucional de CORPALIV y al registro y seguimiento de personas interesadas en colaborar. Proyecto académico: no procesa pagos ni reemplaza los canales oficiales de la fundación.

## Contexto y alineación EFT

El proyecto aborda la difusión y vinculación con una organización que acompaña a personas con discapacidad múltiple y sus familias. Sus flujos informativos se relacionan con los principios descritos por la fundación: apoyos integrales a lo largo de la vida, autonomía, participación y comunidades sin barreras. La aplicación permite conocer programas, consultar información institucional y registrar interés para seguimiento del equipo.

La pauta o documento oficial del EFT no estaba disponible en los archivos revisados. Por eso esta sección registra el contexto del proyecto, pero la validación criterio por criterio debe completarse contra la pauta oficial del curso antes de la entrega.

## Arquitectura

- **Android:** Kotlin, Jetpack Compose, Material 3, Navigation Compose y MVVM con `StateFlow`.
- **Persistencia local:** Room conserva contactos y donaciones en el dispositivo.
- **Microservicio propio:** Spring Boot expone una API REST de contactos en `backend/`.
- **API externa:** Nager.Date devuelve los feriados públicos de Chile; la pantalla institucional muestra el próximo feriado.

El formulario guarda primero el contacto en Room y luego intenta enviarlo al backend. Si el servidor no está disponible, el dato permanece local y la interfaz informa que no se sincronizó.

## Requisitos

- Android Studio, JDK 17 y Android SDK con la plataforma 37.
- Java 17 y Maven 3.9+ para el backend.
- Emulador o dispositivo Android API 24+.

## Ejecutar Android

Desde la raíz:

```powershell
.\gradlew.bat :app:assembleDebug
```

El APK de depuración queda en `app/build/outputs/apk/debug/app-debug.apk`.

## Ejecutar el microservicio

```powershell
cd backend
mvn spring-boot:run
```

Por defecto escucha en `http://localhost:8081`. En el emulador Android, la aplicación utiliza `http://10.0.2.2:8081/api`. La configuración de seguridad de red permite HTTP solo hacia ese host de emulador; el resto del tráfico debe usar HTTPS. Para un dispositivo físico, configura `apiBaseUrl` en `DonacionRepository` con la dirección LAN del equipo y permite ese host en `app/src/main/res/xml/network_security_config.xml`. Para producción, usa un host HTTPS y desactiva la excepción de HTTP del emulador.

### Endpoints

| Método | Ruta | Uso |
|---|---|---|
| `POST` | `/api/contactos` | Registra un contacto; responde `201` y el registro creado. |
| `GET` | `/api/contactos` | Lista los contactos recibidos en la ejecución actual del servicio. |
| `GET` | `/api/contactos/{id}` | Consulta un contacto por ID; responde `404` si no existe. |

Ejemplo de solicitud:

```json
{"id":"demo-1","nombre":"Ana Pérez","correo":"ana@example.cl","telefono":"+56912345678"}
```

El almacenamiento del backend es en memoria y se reinicia cuando el proceso se detiene; úsalo como demostración académica. Antes de producción, agregar persistencia (por ejemplo PostgreSQL), autenticación y autorización, HTTPS y políticas de privacidad y retención para datos personales.

## API externa

La aplicación consulta `https://date.nager.at/api/v3/PublicHolidays/{año}/CL`. Si la API falla o no hay conexión, la sección mantiene su contenido institucional y omite el dato del feriado.

## Pruebas

Pruebas unitarias Android:

```powershell
.\gradlew.bat :app:testDebugUnitTest
```

Pruebas del microservicio:

```powershell
cd backend
mvn test
```

Las pruebas Android cubren validación de nombre, correo y teléfono. Las pruebas del backend verifican creación, listado y rechazo de correo inválido.

## APK firmado de release

No guardes la clave ni sus contraseñas en Git. Crea un keystore local y configura estas propiedades en `local.properties` (archivo ignorado por Git) o como variables de entorno:

```properties
ALBA_STORE_FILE=C:/ruta/segura/alba-release.jks
ALBA_STORE_PASSWORD=tu-clave-del-keystore
ALBA_KEY_ALIAS=alba
ALBA_KEY_PASSWORD=tu-clave-de-firma
```

Con los cuatro valores configurados, genera el APK:

```powershell
.\gradlew.bat :app:assembleRelease
```

Salida: `app/build/outputs/apk/release/app-release.apk`. Conserva una copia segura del keystore y sus contraseñas: se requieren para publicar futuras actualizaciones con la misma identidad. Si se ejecuta `assembleRelease` sin configuración de firma, Gradle genera un APK release sin firmar.

## Acceso y datos de demostración

El inicio de sesión de trabajador continúa siendo local y acepta cualquier correo válido con una contraseña de seis caracteres o más. No es autenticación real; no usar con cuentas o datos sensibles hasta conectarlo a un flujo autenticado del backend.

## Estructura

```text
app/       Aplicación Android
backend/   Microservicio Spring Boot de contactos
```
