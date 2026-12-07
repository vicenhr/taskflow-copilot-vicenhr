# Arquitectura de TaskFlow

Esta guía presenta la estructura de la API y sigue una petición real para que puedas ubicar cada responsabilidad antes de cambiar el código.

## Capas y paquetes

El código de producción está bajo `src/main/java/com/taskflow/` y se organiza por responsabilidad:

| Paquete | Responsabilidad |
| --- | --- |
| `controller` | Define las rutas HTTP, recibe y valida las solicitudes y devuelve respuestas DTO. |
| `service` | Orquesta los casos de uso y coordina dominio y persistencia. |
| `model` | Contiene las entidades y reglas que protegen el estado del dominio, además de enums como `TaskStatus` y `Priority`. |
| `repository` | Declara contratos de persistencia basados en Spring Data JPA. |
| `dto` | Define los tipos de entrada y salida de la API, normalmente como `record` con Bean Validation. |
| `mapper` | Convierte DTOs y entidades sin exponer entidades en las respuestas HTTP. |
| `config` | Configura componentes transversales de Spring, incluida la cadena de seguridad. |
| `security` | Implementa autenticación JWT y autorización basada en el usuario. |
| `exception` | Contiene excepciones de aplicación y el tratamiento uniforme de errores. |

El recorrido habitual es `controller` → `service` → `repository` → base de datos. El servicio usa el `model` para aplicar las reglas del dominio y el `mapper` para transformar los datos de entrada y salida.

## Recorrido: `POST /projects/{projectId}/tasks`

1. **Entrada y validación HTTP.** `TaskController` recibe `projectId` de la ruta y un `TaskRequest` del cuerpo. `@Valid` aplica las restricciones declaradas en el DTO; si no se cumplen, la solicitud se rechaza como 400 antes de crear la tarea. La ruta está declarada en `src/main/java/com/taskflow/controller/TaskController.java`.
2. **Comprobación del proyecto.** Antes de crear la tarea, el controlador llama a `ProjectService.buscarPorId(projectId)`. Si no existe el proyecto, lanza `ProjectNotFoundException`, que se traduce a 404. La comprobación ocurre en el controlador; `TaskService` no depende del repositorio de proyectos.
3. **Creación del caso de uso.** El controlador llama a `TaskService.crear(request, projectId)`, pasando el identificador de la ruta. El servicio delega la conversión al método `TaskMapper.aEntidadNueva` y persiste el resultado mediante `TaskRepository.save`.
4. **Construcción de la entidad y reglas de dominio.** `TaskMapper.aEntidadNueva` usa la factoría `Task.crear`. La tarea nueva empieza en `TODO`; la entidad valida, entre otras reglas, que el título sea válido y que la fecha límite no esté en el pasado. Si la regla de dominio falla, `TaskValidationException` se convierte en una respuesta 400 mediante el manejo de errores de la aplicación.
5. **Persistencia.** `TaskRepository` extiende `JpaRepository<Task, Long>`. Spring Data JPA proporciona la implementación en tiempo de ejecución de `save`; la entidad se persiste en la base de datos y se devuelve con su identificador generado.
6. **Respuesta.** `TaskController` convierte la entidad a `TaskResponse` con `TaskMapper.aResponse` y responde 201 Created. La cabecera `Location` apunta al recurso de lectura, `/tasks/{id}`.

Los archivos principales de este flujo son `src/main/java/com/taskflow/controller/TaskController.java`, `src/main/java/com/taskflow/service/ProjectService.java`, `src/main/java/com/taskflow/service/TaskService.java`, `src/main/java/com/taskflow/mapper/TaskMapper.java`, `src/main/java/com/taskflow/model/Task.java` y `src/main/java/com/taskflow/repository/TaskRepository.java`. Los tipos de entrada y salida están en `src/main/java/com/taskflow/dto/TaskRequest.java` y `src/main/java/com/taskflow/dto/TaskResponse.java`.

## Dónde viven las reglas de negocio

Las reglas propias de una tarea viven principalmente en `Task`, no en el controlador ni duplicadas en el servicio. Por ejemplo, `Task.crear` impone las reglas de creación y la transición a `DONE` requiere que haya una persona responsable. `Task.estaVencida()` también encapsula cómo se determina si una tarea está vencida.

`TaskService` orquesta los casos de uso: busca las entidades, invoca su comportamiento y guarda los cambios. Por ejemplo, al cambiar el estado, llama a `Task.setStatus`; traduce `TaskValidationException` a `TaskStateException`, que el manejador global presenta como 422. Los controladores se encargan del contrato HTTP y de validaciones de entrada, como comprobar que exista el proyecto antes de crear una tarea.

## Seguridad con JWT

`SecurityConfig` configura Spring Security como API sin estado: cada petición protegida debe incluir su credencial y el servidor no conserva una sesión. El filtro `JwtAuthenticationFilter` se ejecuta antes del filtro de autenticación de usuario y contraseña. Las rutas `/auth/**`, `/info`, la documentación Swagger, la consola H2 y los recursos de la interfaz estática son públicas; el resto requiere autenticación.

El inicio de sesión público autentica las credenciales y `JwtService` emite un token firmado con el nombre de usuario como `sub`, además de sus fechas de emisión y expiración. En las siguientes peticiones, el filtro toma el token Bearer de la cabecera `Authorization`, y `JwtService` verifica la firma y vigencia. Con el usuario cargado por la aplicación, Spring Security establece el contexto autenticado para que la petición continúe. El contenido de un JWT está firmado, no cifrado: no se deben incluir datos sensibles en sus claims.

Autenticación y autorización son pasos distintos. Las reglas generales de acceso se configuran en `SecurityConfig`; `@EnableMethodSecurity` habilita las comprobaciones por método. Por ejemplo, `ProjectSecurity` restringe el borrado de un proyecto a su dueño o a un usuario `ADMIN`. `GlobalExceptionHandler` mantiene las respuestas de error uniformes, incluidas las de autenticación y permisos.

Consulta `src/main/java/com/taskflow/config/SecurityConfig.java`, `src/main/java/com/taskflow/security/JwtAuthenticationFilter.java`, `src/main/java/com/taskflow/security/JwtService.java`, `src/main/java/com/taskflow/security/ProjectSecurity.java`, `src/main/java/com/taskflow/service/AuthService.java` y `src/main/java/com/taskflow/advice/GlobalExceptionHandler.java` para seguir la implementación.

## Organización de los tests

Los tests están en `src/test/java/com/taskflow/` y se agrupan por nivel:

- **Unitarios (`unit`)**: prueban lógica de servicio y reglas del dominio con JUnit y Mockito, sin levantar Spring. Por ejemplo, `TaskServiceTest` y `TaskValidationTest`.
- **De slice (`slice`)**: prueban una parte del framework aislada, como controladores con `@WebMvcTest` o persistencia con `@DataJpaTest`. Por ejemplo, `TaskControllerTest`, `ProjectControllerTest` y `TaskRepositoryTest`.
- **De integración (`integration`)**: prueban el comportamiento con el contexto de Spring, incluidas rutas completas y seguridad. Por ejemplo, `FlujoCompletoE2ETest` y `SecurityRulesTest`. Los archivos `src/test/java/com/taskflow/integration/*IT.java` usan Testcontainers y no forman parte de la ejecución normal de `mvn test`; no requieren activarse para la suite habitual.

Para ejecutar la suite normal, usa `mvn -q test`. Durante el desarrollo, ejecuta una clase concreta con `mvn -q test "-Dtest=TaskServiceTest"`.
Las fechas límite se validan al crear una tarea mediante `Task.crear` en `src/main/java/com/taskflow/model/Task.java`.
