# Ecoembes — Teamwork 2

Software Design · Equipo E10

## Requisitos

- JDK 21 (no solo JRE), Eclipse IDE for Java Developers con Buildship (Gradle Integration).
- Internet para la primera descarga de Gradle y las dependencias.
- Gradle Wrapper 9.8.2, Spring Boot 4.1.2 y Springdoc 3.2.0: se mantienen las versiones originales del equipo.

## Estructura

La carpeta `Ecoembes/` del ZIP de entrega contiene tres proyectos Gradle **independientes**, no un cuarto proyecto Java. Cada servidor tiene su propio `build.gradle`, `settings.gradle`, código fuente y wrapper.

| Proyecto | Main class | Puerto |
|---|---|---|
| PlasSBServer | com.plassb.PlasSbApplication | 8082 (HTTP) |
| ContSocketServer | com.contsocket.ContSocketApplication | 8081 (TCP) |
| EcoembesServer | com.ecoembes.EcoembesApplication | 8080 (HTTP) |

## Eclipse: instalación limpia (Windows)

1. Guarda tu trabajo, los UML `.vpp` y cualquier base de datos que necesites conservar. Descomprime el ZIP de entrega en una carpeta nueva, por ejemplo `C:\Proyectos\E10`. El código está dentro de `C:\Proyectos\E10\Ecoembes`.
2. En Eclipse, `File > Switch Workspace > Other...`: elige un workspace nuevo fuera de la carpeta de código. No borres el proyecto anterior del disco.
3. `Window > Preferences > Java > Installed JREs`: añade y selecciona un JDK 21. Si existe la preferencia `Gradle > Java home`, apunta al mismo JDK.
4. `File > Import... > Gradle > Existing Gradle Project`. Selecciona **PlasSBServer** (la carpeta que contiene su build.gradle), usa `Gradle wrapper` y JDK 21. Pulsa Finish. Repite con **ContSocketServer** y **EcoembesServer**. No importes la carpeta raíz como proyecto Java; es solo la carpeta contenedora.
5. Comprueba que los tres aparecen al mismo nivel y no hay errores rojos. Si Eclipse pide sincronizar: clic derecho sobre cada proyecto > Gradle > Refresh Gradle Project. Buildship crea el Java Build Path; no añadas `src` como Source Folder. Debe usar `src/main/java` y las carpetas de recursos y pruebas que existan.
6. En cada proyecto hay un archivo `.launch` con el nombre del servidor. Selecciona `Run As > Java Application` sobre la clase main indicada arriba, o elige su configuración en `Run > Run Configurations > Java Application`. Usa el directorio de trabajo del proyecto correspondiente. Arranca en el orden de la tabla y no detengas los servidores anteriores. Si una configuración antigua intenta ejecutar `main.java.com.plassb...`, elimínala de Run Configurations y usa la nueva.

## Compilación y arranque alternativo (PowerShell)

Desde la carpeta raíz, `java -version` debe mostrar Java 21. Para validar, en cada una de las tres carpetas ejecuta:

```powershell
.\gradlew.bat clean build --warning-mode all
```

Para arrancar, abre tres terminales independientes en la raíz:

```powershell
# Terminal 1
cd .\PlasSBServer
.\gradlew.bat bootRun
```

```powershell
# Terminal 2
cd .\ContSocketServer
.\gradlew.bat run
```

```powershell
# Terminal 3
cd .\EcoembesServer
.\gradlew.bat bootRun
```

En Eclipse también puedes usar estas tareas desde la vista Gradle Tasks. Si Gradle no descarga sus dependencias, comprueba la conexión y la configuración de proxy; no cambies los paquetes Java.

## Pruebas en Postman / Swagger

API central: `http://localhost:8080`. Swagger: `http://localhost:8080/swagger-ui/index.html`.

1. `POST /login`, cuerpo JSON `{"email":"empleado@ecoembes.com","password":"123456"}` (cuenta de demo local). Espera 200 y copia el token.
2. En las peticiones protegidas usa `Authorization: Bearer <token>`.
3. Usa la fecha local del día de prueba (YYYY-MM-DD). Consulta `GET /plants/PL-01/capacity?date=...` y `GET /plants/PL-02/capacity?date=...`.
4. Crea D-201 y D-202 con `POST /dumpsters`: JSON con `id`, `address`, `postalCode` (48200) e `initialCapacity` (100). Espera 201. Crea lecturas de 75 y 30 mediante `PUT /dumpsters/{id}`, JSON con `date`, `estimatedContainers`, `fillLevel` (GREEN). Espera 200.
5. Prueba `GET /dumpsters/{id}/usage?startDate=...&endDate=...` y `GET /dumpsters/status?postalCode=48200&date=...` (200).
6. `POST /assignments`, JSON con `plantId`, `date`, `dumpsterIds`. Asigna ambos a PL-01 y consulta su saldo. Con datos limpios, 25.5 - 0.00525 = 25.49475 t. Crea otro contenedor y lectura para asignarlo a PL-02; el saldo inicial es 30 t. La asignación se confirma cuando la planta acepta y la respuesta es 201. `POST /assignments/{id}/confirm` reintenta una asignación pendiente; si ya está confirmada devuelve 409.
7. Comprueba errores: alta duplicada (409), fecha sin capacidad (404), falta de capacidad (409), planta detenida (503). Reinicia Ecoembes y PlasSB, vuelve a iniciar sesión y comprueba persistencia. ContSocket guarda datos solo durante su ejecución.
8. `POST /logout` (204), seguido de una petición con el token anterior (401).

Más detalles: [contratos TW2 de plantas](docs/TW2-plant-contracts.md).

## Persistencia y entrega

EcoembesServer y PlasSBServer crean sus bases de datos H2 en `data/` dentro de cada proyecto al arrancar. Este paquete no contiene datos locales de pruebas; la documentación incluye las evidencias de persistencia. ContSocketServer utiliza memoria.

- Documento: `Ecoembes_TW2_Documentacion_Entrega.docx`.
- PDF de los diagramas UML: carpeta `UML/`.
- Repositorio de trabajo del equipo: https://github.com/ainare/Ecoembes (el acceso depende de sus permisos).
- Código: tres proyectos Gradle independientes, sin archivos generados ni historial Git.

El código se ha copiado del ZIP proporcionado por el equipo sin modificar los archivos fuente ni las versiones de dependencias. La compilación independiente y la revisión de warnings deben realizarse antes de entregar.
