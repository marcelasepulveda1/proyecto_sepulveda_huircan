# PanalSuite

Aplicación Android para gestionar solicitudes internas (tickets) de una cadena de tiendas y farmacias. Un trabajador reporta un problema desde su celular (con foto de evidencia), el equipo responsable lo toma y lo resuelve, y un supervisor ve el estado general.

Proyecto de la **Evaluación Parcial 3** de Desarrollo de Aplicaciones Móviles (DSY1105), Duoc UC. Es la continuación del proyecto de la Experiencia 2.

## 1. Nombre del proyecto

**PanalSuite**: app móvil en Kotlin con Jetpack Compose, más dos microservicios en Spring Boot.

## 2. Integrantes

| Integrante | Usuario GitHub | Rol |
|---|---|---|
| Marcela Sepúlveda Huircán | [@marcelasepulveda1](https://github.com/marcelasepulveda1) | Desarrollo completo: app móvil, microservicios, pruebas y documentación (trabajo individual) |

## Capturas

| Bandeja de solicitudes | Detalle de una solicitud |
|---|---|
| <img src="docs/bandeja.png" width="260" alt="Bandeja"> | <img src="docs/detalle.png" width="260" alt="Detalle"> |
| Saludo con el rol del usuario, buscador, filtros por estado y tarjetas con la prioridad en color. | Avance del estado con hexágonos, información de la solicitud e historial de cambios. |

## 3. Funcionalidades

**Lo que viene de la Experiencia 2:**

- **Login con validación**: formato de correo y contraseña de mínimo 8 caracteres con un número, con mensajes de error en cada campo.
- **Sesión persistente** con DataStore.
- **Bandeja**: búsqueda, filtros por estado con contador y deslizar para sincronizar.
- **Nueva solicitud**: formulario validado (título, descripción, categoría, prioridad y sucursal).
- **Detalle**: progreso del estado, información y línea de tiempo del historial.
- **Resumen (supervisor)**: totales por estado, prioridad y categoría, y alerta de solicitudes críticas.
- **Funciona sin conexión**: los cambios se guardan en el teléfono y se suben en la siguiente sincronización.
- **Diseño Material 3** con identidad de panal (paleta miel, hexágonos, tipografía Poppins), modo oscuro y animaciones.

**Lo nuevo de la Experiencia 3:**

- **Microservicios propios en Spring Boot** con base de datos MySQL: `user-service` (login y usuarios) y `ticket-service` (tickets).
- **CRUD completo desde la app**: crear, listar, actualizar, cambiar el estado y **eliminar** solicitudes.
- **Combobox de estado** (solo supervisor) en el detalle de la solicitud.
- **API externa**: próximos **feriados de Chile** (Nager.Date) en Perfil → "Ver próximos feriados", para planificar la atención de solicitudes.
- **Recurso nativo**: **cámara** y **galería** para adjuntar una foto de evidencia al crear una solicitud.
- **70 pruebas unitarias** con JUnit y MockK, con reporte de cobertura.
- **APK firmado** con llave `.jks`.

| Rol | Ve | Puede |
|---|---|---|
| Solicitante | Sus propias solicitudes | Crear (con foto), eliminar las suyas mientras estén abiertas, y cerrar o reabrir las resueltas |
| Resolutor | Las abiertas y las asignadas a él | Tomar una solicitud y marcarla como resuelta |
| Supervisor | Todas | Cambiar el estado con el combobox, cerrar, reabrir, eliminar y ver el resumen |

## 4. Endpoints utilizados

### Microservicio `user-service` (puerto 8081)

| Método | Endpoint | Uso |
|---|---|---|
| POST | `/api/v1/auth/login` | Inicio de sesión (responde 401 si la clave es incorrecta) |
| GET | `/api/v1/users` | Lista los usuarios |
| GET | `/api/v1/users/{id}` | Obtiene un usuario |
| POST | `/api/v1/users` | Crea un usuario |
| PUT | `/api/v1/users/{id}` | Actualiza un usuario |
| DELETE | `/api/v1/users/{id}` | Elimina un usuario |

### Microservicio `ticket-service` (puerto 8082)

| Método | Endpoint | Uso en la app |
|---|---|---|
| GET | `/api/v1/tickets` | Bandeja (opcional: `?status=OPEN`) |
| GET | `/api/v1/tickets/{id}` | Detalle de una solicitud |
| POST | `/api/v1/tickets` | Nueva solicitud (el servidor asigna el id `PS-xxxx`) |
| PUT | `/api/v1/tickets/{id}` | Tomar, resolver, cerrar o reabrir |
| PATCH | `/api/v1/tickets/{id}/status` | Combobox de estado del supervisor |
| DELETE | `/api/v1/tickets/{id}` | Eliminar una solicitud |

Los dos microservicios están documentados con **Swagger** en `http://localhost:8081/swagger-ui.html` y `http://localhost:8082/swagger-ui.html`.

### API externa

| Método | Endpoint | Uso en la app |
|---|---|---|
| GET | `https://date.nager.at/api/v3/PublicHolidays/{año}/CL` | Pantalla "Próximos feriados" |

**Diferencia entre la API externa y el microservicio propio:** los microservicios son nuestros, así que controlamos el código, la base de datos y los endpoints, y la app puede crear, editar y borrar datos. La API externa es de un tercero: la app solo lee su información, tiene su propio cliente Retrofit (`HolidayApi`) y no se mezcla con los tickets ni con la copia local.

## 5. Pasos para ejecutar

### Requisitos

- Android Studio con un emulador (por ejemplo, Pixel 7).
- IntelliJ IDEA para los microservicios.
- JDK 17 o superior.
- XAMPP (MySQL o MariaDB) en el puerto 3306, con el usuario `root` sin contraseña.

### Microservicios

1. Abrir el **XAMPP Control Panel** y presionar **Start** en **MySQL**.
2. En IntelliJ, abrir `microservices/user-service` y ejecutar `UserServiceApplication`.
3. En otra ventana, abrir `microservices/ticket-service` y ejecutar `TicketServiceApplication`.
4. La primera vez, cada servicio crea su base de datos (`panalsuite_users` y `panalsuite_tickets`) y carga los datos de ejemplo: 4 usuarios y 120 tickets.
5. Verificar en Swagger: `http://localhost:8082/swagger-ui.html` → `GET /api/v1/tickets`.

Por terminal también funciona: `cd microservices/ticket-service` y luego `mvn spring-boot:run`.

### App móvil

1. Abrir la carpeta raíz del proyecto en Android Studio y esperar el **Gradle Sync**.
2. Ejecutar la configuración **app** en el emulador.
3. La app se conecta a `http://10.0.2.2:8081/` y `http://10.0.2.2:8082/`, que es el `localhost` del computador visto desde el emulador.
4. Iniciar sesión con un usuario de prueba (también se pueden autocompletar desde el login):

| Rol | Correo | Contraseña |
|---|---|---|
| Solicitante | solicitante@panalsuite.test | Demo1234 |
| Resolutor | resolutor@panalsuite.test | Demo1234 |
| Supervisor | supervisor@panalsuite.test | Demo1234 |

### Pruebas unitarias y cobertura

```bash
./gradlew testDebugUnitTest                   # corre las 70 pruebas
./gradlew createDebugUnitTestCoverageReport   # reporte en app/build/reports/coverage/test/debug/index.html
```

Las pruebas están en `app/src/test` y usan **JUnit 4**, **MockK** y **kotlinx-coroutines-test**:

| Archivo | Qué prueba | Qué se mockea |
|---|---|---|
| `TicketRepositoryTest` | Crear con y sin conexión, sincronización, PATCH y DELETE | `TicketApi` y el DataStore |
| `AuthRepositoryTest` | Login correcto, 401, servidor caído | `UserApi` |
| `HolidayRepositoryTest` | Filtra y ordena los feriados | `HolidayApi` y la fecha de hoy |
| `LoginViewModelTest`, `CreateTicketViewModelTest`, `TicketDetailViewModelTest`, `InboxAndSummaryViewModelTest`, `HolidaysViewModelTest` | Estados de cada pantalla | Repositorios y `SessionManager` |
| `TicketWorkflowTest`, `ValidatorsTest`, `MappersTest` | Reglas de negocio por rol, validaciones y conversión de DTOs | Nada (lógica pura) |

Los microservicios también tienen pruebas con JUnit 5 y Mockito (`mvn test`).

## 6. APK firmado

- **Llave:** `keystore/panalsuite-release.jks` (alias `panalsuite`). Las contraseñas están en `keystore.properties`. ⚠️ La llave es **solo de uso académico**.
- **Configuración:** bloque `signingConfigs` en `app/build.gradle.kts`, que lee `keystore.properties`.
- **Generar el APK:** **Build → Generate Signed App Bundle or APK → APK**, o por terminal `./gradlew assembleRelease`.
- **APK generado:** `apk/PanalSuite-release.apk`.

<!-- Capturas del APK firmado y del .jks: agregar las imágenes en docs/ -->
| APK firmado | Llave .jks |
|---|---|
| <img src="docs/apk_firmado.png" width="380" alt="APK firmado"> | <img src="docs/jks.png" width="380" alt="Llave jks"> |

## 7. Diagramas y tecnologías

### Diagrama de arquitectura

```mermaid
flowchart LR
    subgraph APP["📱 App Android (MVVM)"]
        UI["UI<br/>Pantallas Compose"] -->|eventos| VM["ViewModel<br/>UiState (StateFlow)"]
        VM -->|estado| UI
        VM --> REPO["Repository<br/>Ticket / Auth / Holiday"]
        REPO --> LOCAL[("DataStore<br/>copia local + sesión")]
        REPO --> API["API Service<br/>Retrofit"]
        UI -. cámara / galería .-> NATIVE["Recurso nativo<br/>fotos de evidencia"]
    end

    subgraph BACK["☕ Microservicios Spring Boot"]
        US["user-service :8081<br/>Controller → Service → Repository"]
        TS["ticket-service :8082<br/>Controller → Service → Repository"]
    end

    subgraph DB["🗄️ MySQL (XAMPP)"]
        DBU[("panalsuite_users")]
        DBT[("panalsuite_tickets")]
    end

    EXT["🌐 API externa<br/>Nager.Date (feriados)"]

    API -->|HTTP + JSON| US
    API -->|HTTP + JSON| TS
    API -->|HTTPS + JSON| EXT
    US -->|JPA / Hibernate| DBU
    TS -->|JPA / Hibernate| DBT
```

### Diagrama de flujo (crear una solicitud, de la app a la base de datos y de vuelta)

```mermaid
flowchart TD
    A(["Usuario abre la pestaña Nueva"]) --> B[Completa el formulario y toma una foto]
    B --> C{¿Formulario válido?}
    C -- No --> D[Muestra errores en los campos] --> B
    C -- Sí --> E[CreateTicketViewModel.submit]
    E --> F[TicketRepository.createTicket]
    F --> G[Retrofit: POST /api/v1/tickets]
    G --> H{¿Responde el ticket-service?}
    H -- Sí --> I[TicketController → TicketService<br/>asigna id PS-xxxx]
    I --> J[(MySQL: INSERT en tickets<br/>y ticket_history)]
    J --> K[Respuesta 201 Created + JSON del ticket]
    K --> L[Se guarda en DataStore con la foto]
    H -- No --> M[Se guarda en DataStore<br/>como pendiente PS-L…]
    M --> N[Se sube en la próxima sincronización]
    L --> O[UI muestra el detalle de la solicitud]
    N --> O
```

### Flujo de estados de una solicitud

```mermaid
stateDiagram-v2
    [*] --> Abierta: Solicitante crea
    Abierta --> EnProgreso: Resolutor toma
    EnProgreso --> Resuelta: Resolutor resuelve
    Resuelta --> Cerrada: Solicitante o supervisor confirma
    Resuelta --> Abierta: Reabrir
    Cerrada --> Abierta: Supervisor reabre
    Abierta --> [*]: Eliminar (DELETE)
    Cerrada --> [*]
```

### Estructura del proyecto

```
proyecto_sepulveda_huircan
├── app/src/main/java/com/example/panalsuite
│   ├── ui            # 1. Pantallas Compose (login, inbox, create, detail, summary, profile, holidays), componentes, navegación y tema
│   ├── viewmodel     # 2. ViewModels y UiState de cada pantalla
│   ├── model         # 3. Modelos y reglas de negocio por rol (TicketWorkflow)
│   ├── repository    # 4. TicketRepository, AuthRepository, HolidayRepository
│   ├── api           # 5. Retrofit (asíncrono): ApiClient, TicketApi, UserApi, HolidayApi y DTOs
│   ├── local         # DataStore (copia de tickets y sesión) y EvidenceStorage (fotos)
│   └── util          # Validaciones y formato de fechas
├── app/src/test      # 70 pruebas unitarias (JUnit + MockK)
├── microservices
│   ├── user-service   # controller / service / repository / model / dto / config
│   └── ticket-service # controller / service / repository / model / dto / config
├── keystore          # Llave .jks (uso académico)
└── apk               # APK firmado
```

### Tecnologías y su función

| Tecnología | Función en la solución |
|---|---|
| **Kotlin** | Lenguaje de la app móvil |
| **Jetpack Compose** | Construcción de las pantallas de forma declarativa |
| **Material 3** | Componentes visuales, colores, tipografía y modo oscuro |
| **Navigation Compose** | Navegación entre pantallas y barra inferior por rol |
| **ViewModel + StateFlow** | Patrón MVVM: guarda el estado de cada pantalla y sobrevive a la rotación |
| **Coroutines** | Llamadas asíncronas a la API y a la base local sin bloquear la UI |
| **DataStore** | Almacenamiento local: sesión del usuario y copia de los tickets (modo sin conexión) |
| **Retrofit + Gson** | Cliente HTTP: consume los microservicios y la API externa, y convierte JSON a objetos |
| **Activity Result API** | Recurso nativo: cámara (`TakePicturePreview`) y galería (`PickVisualMedia`) |
| **Spring Boot 3** | Framework de los microservicios (API REST) |
| **Spring Data JPA / Hibernate** | Mapea las clases `@Entity` a tablas y genera el SQL |
| **MySQL (XAMPP)** | Base de datos de los microservicios |
| **Swagger (springdoc-openapi)** | Documentación y prueba de los endpoints |
| **Nager.Date API** | API externa de feriados de Chile |
| **JUnit + MockK + coroutines-test** | Pruebas unitarias de la app y simulación de dependencias |
| **JUnit 5 + Mockito** | Pruebas unitarias de los microservicios |
| **JaCoCo** | Reporte de cobertura de las pruebas |
| **Gradle** | Compilación de la app, dependencias y firma del APK |
| **Maven** | Compilación y dependencias de los microservicios |
| **Git + GitHub** | Control de versiones (ramas `feature/*` y Conventional Commits) |
