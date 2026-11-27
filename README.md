# Proyecto Alba Lab (`app_corpaliv_grupo12`)

Aplicación móvil Android desarrollada en **Kotlin** y **Jetpack Compose** con persistencia local mediante **Room** y sincronización REST hacia un microservicio en **Spring Boot 3.4.4** respaldado por una base de datos en memoria **H2**.

---

## Arquitectura del Proyecto

* **App Android (`app/`):** Arquitectura modularizada con almacenamiento local *offline-first* (Room) y cliente HTTP (**Retrofit / OkHttp**) configurado para apuntar a `http://localhost:8081/` tanto en compilaciones `debug` como en `release`.
* **Microservicio Backend (`backend/`):** API REST construida con Spring Boot 3.4.4 y Spring Data JPA que expone el recurso `/api/contactos` en el puerto `8081`.
* **Persistencia:** Base de datos H2 en memoria (`donacionesdb`) con consola web habilitada para inspección en tiempo real.

---

## Requisitos Previos

* **Java JDK 17** o superior y **Apache Maven**.
* **Android Studio** con Android SDK (`platform-tools` / `adb`).
* Emulador Android o dispositivo físico conectado por USB con **Depuración USB** habilitada.

---

## 1. Ejecución del Backend (Spring Boot)

1. Abre una terminal en la carpeta `backend/` e inicia el servidor:
   ```bash
   mvn spring-boot:run
   ```
2. Confirma que el servicio esté escuchando en `http://localhost:8081` probando el endpoint:
   ```bash
   curl http://localhost:8081/api/contactos
   ```

---

## 2. Configuración del Túnel ADB (`debug` y `release`)

Tanto la variante **`debug`** como el APK firmado **`release`** consumen la URL base `http://localhost:8081/`. Debido a que `localhost` dentro de Android apunta al propio emulador o teléfono, **es obligatorio habilitar el túnel `adb reverse` antes de utilizar la aplicación**:

* **En PowerShell (Windows):**
  ```powershell
  & "$env:LOCALAPPDATA\Android\Sdk\platform-tools\adb.exe" reverse tcp:8081 tcp:8081
  ```
* **En Bash / Terminal (si `adb` está en el `PATH`):**
  ```bash
  adb reverse tcp:8081 tcp:8081
  ```

Para verificar que el túnel quedó activo:
```bash
adb reverse --list
```
Debe aparecer la regla `tcp:8081 tcp:8081`. *(Si reinicias el emulador o desconectas el dispositivo USB, vuelve a ejecutar el comando).*

---

## 3. Pruebas, Compilación e Instalación del APK `release`

1. **Ejecutar pruebas unitarias (JUnit / MockK):**
   ```powershell
   .\gradlew test
   ```
2. **Generar el APK `release` firmado:**
   ```powershell
   .\gradlew assembleRelease
   ```
   El artefacto generado se ubica en `app/build/outputs/apk/release/app-release.apk`. *(El archivo de firma `alba-release.jks` y `local.properties` están excluidos del repositorio mediante `.gitignore` por seguridad).*
3. **Instalar el APK en el emulador o dispositivo:**
   ```powershell
   adb install -r app/build/outputs/apk/release/app-release.apk
   ```

---

## 4. Verificación de Datos en H2 Console

1. Abre `http://localhost:8081/h2-console` en tu navegador.
2. Ingresa los siguientes parámetros y presiona **Connect**:

| Campo | Valor |
| :--- | :--- |
| **JDBC URL** | `jdbc:h2:mem:donacionesdb` |
| **User Name** | `sa` |
| **Password** | *(dejar en blanco)* |

3. Ejecuta la consulta para comprobar los registros sincronizados desde la aplicación:
   ```sql
   SELECT * FROM CONTACTOS;
   ```