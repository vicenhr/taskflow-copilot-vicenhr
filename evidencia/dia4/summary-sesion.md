# Copilot CLI Session

> [!NOTE]
> - **Session ID:** `016cb3d4-882e-4b35-88d4-ff8e3972c16d`  
> - **Started:** 9/12/2026, 8:53:49 a.m.  
> - **Duration:** 2m 11s  
> - **Exported:** 9/12/2026, 8:56:00 a.m.  

---

<sub>8s</sub>

### User

/crear-endpoint-taskflow Implementa la especificación de specs/summary.md.

---

<sub>10s</sub>

### `skill`

**crear-endpoint-taskflow**

<details>
<summary>Arguments</summary>

```json
{
  "skill": "crear-endpoint-taskflow"
}
```

</details>

```
Skill "crear-endpoint-taskflow" loaded successfully. Follow the instructions in the skill context.

[cost: 0% used · $0.30 left]
```


---

<sub>13s</sub>

### Copilot

Voy a revisar la especificación, la plantilla obligatoria y las piezas vecinas de `/projects` antes de implementar el endpoint y sus pruebas nuevas.

---

<sub>13s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\specs\\summary.md.**

`C:\Users\vicen\taskflow-copilot-vicenhr\specs\summary.md`

<details>
<summary>53 lines</summary>

````
## Qué se pide

Un endpoint nuevo, `GET /projects/{id}/summary`, que resume un proyecto: **cuántas tareas tiene en
cada estado y cuántas están vencidas**. Sirve para pintar un tablero sin descargar todas las tareas del
proyecto. Pide el token de `POST /auth/login`, como todo lo que no es público.

## Respuesta 200

```json
{
  "projectId": 2,
  "projectName": "App Móvil",
  "totalTasks": 4,
  "byStatus": { "TODO": 1, "IN_PROGRESS": 2, "DONE": 1 },
  "overdue": 1
}
```

| Campo | Tipo | Qué es |
|---|---|---|
| `projectId` | número | el `id` del proyecto pedido |
| `projectName` | texto | el `name` del proyecto |
| `totalTasks` | número | cuántas tareas tiene el proyecto |
| `byStatus` | objeto | una clave por cada valor de `TaskStatus` (`TODO`, `IN_PROGRESS`, `DONE`), **siempre las tres**, aunque valgan 0 |
| `overdue` | número | cuántas tareas del proyecto cumplen `Task.estaVencida()` |

## Reglas

1. **Vencida** es exactamente lo que ya dice `Task.estaVencida()`: tiene fecha límite, la fecha ya pasó y
   el estado no es `DONE`. Se reutiliza ese método; no se reescribe la regla en el servicio.
2. Un proyecto **sin tareas** responde 200 con `totalTasks` 0, las tres claves de `byStatus` en 0 y `overdue` 0.
3. Un proyecto **que no existe** responde **404** con el `ErrorResponse` uniforme de siempre
   (`ProjectNotFoundException`, igual que `GET /projects/{id}`).
4. **Sin token** responde **401**, como todo lo que no es público.
5. Cualquier usuario autenticado puede pedir el resumen de cualquier proyecto (igual que `GET /projects/{id}/tasks`).

## Resultado esperado con la semilla del perfil `h2`

| Petición | `totalTasks` | `byStatus` | `overdue` |
|---|---|---|---|
| `GET /projects/1/summary` | 5 | `TODO` 3 · `IN_PROGRESS` 1 · `DONE` 1 | 0 (la tarea 2 tiene fecha pasada, pero está `DONE`) |
| `GET /projects/2/summary` | 4 | `TODO` 1 · `IN_PROGRESS` 2 · `DONE` 1 | 1 (la tarea 7) |
| `GET /projects/3/summary` | 0 | `TODO` 0 · `IN_PROGRESS` 0 · `DONE` 0 | 0 |
| `GET /projects/99/summary` | — | — | 404 |

Si antes de probar creaste tareas en un proyecto (por la UI o con el servidor MCP), `totalTasks` y
`TODO` de ese proyecto suben en la misma cantidad. Al reiniciar la app con el perfil `h2` vuelven a
ser los de la tabla.

## Cómo se construye (convenciones de TaskFlow)

- DTO de salida: un `record` en `com.taskflow.dto`, `ProjectSummaryResponse`.
- La lógica de conteo va en el servicio (`ProjectService`), no en el controller.
- El controller solo traduce HTTP: busca el proyecto (404 si no existe) y delega.
- Tests:
  - **unit** del servicio con Mockito: un proyecto con tareas en los tres estados y una vencida; un proyecto sin tareas.
  - **slice** `@WebMvcTest` del controller: 200 con el JSON de arriba y 404 con un proyecto inexistente.
- `mvn -q test` en verde al terminar, sin modificar tests existentes.

## Criterios de aceptación

- [ ] `GET /projects/2/summary` con el token de `ana` devuelve el JSON del ejemplo.
- [ ] `GET /projects/3/summary` devuelve ceros en los cinco números.
- [ ] `GET /projects/99/summary` devuelve 404.
- [ ] `mvn -q test` en verde: los tests de antes más los nuevos.


[cost: 1% used · $0.30 left]
````

</details>


---

<sub>13s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\.github\\skills\\crear-endpoint-taskflow\\plantillas.md.**

`C:\Users\vicen\taskflow-copilot-vicenhr\.github\skills\crear-endpoint-taskflow\plantillas.md`

<details>
<summary>168 lines</summary>

````
# Plantillas de la skill `crear-endpoint-taskflow`

> **Ejemplo, no el endpoint que te piden.** Todo este archivo implementa un endpoint inventado,
> `GET /projects/{id}/carga`, que cuenta cuántas tareas de un proyecto tienen responsable y cuántas
> no. Úsalo para copiar la **forma** (anotaciones, imports, nombres, estructura de los tests), no el
> contenido. El código de este archivo compila y sus tests pasan contra `taskflow-api` (verificado
> con Spring Boot 3.5.3).

Respuesta del ejemplo:

```json
{"projectId":1,"conResponsable":4,"sinResponsable":1}
```

## 1. DTO de salida — `src/main/java/com/taskflow/dto/CargaProyectoResponse.java`

```java
package com.taskflow.dto;

/**
 * CargaProyectoResponse — contrato de salida de GET /projects/{id}/carga.
 * Un record: Jackson lo serializa por sus componentes, en este orden.
 */
public record CargaProyectoResponse(
        Long projectId,
        long conResponsable,
        long sinResponsable
) {
}
```

## 2. Mapper — método nuevo en `src/main/java/com/taskflow/mapper/ProjectMapper.java`

```java
    /** Conteos ya calculados por el service -> DTO de salida de GET /projects/{id}/carga. */
    public static CargaProyectoResponse aCarga(Long projectId, long conResponsable, long sinResponsable) {
        return new CargaProyectoResponse(projectId, conResponsable, sinResponsable);
    }
```

(y el import `com.taskflow.dto.CargaProyectoResponse` arriba del archivo).

## 3. Service — método nuevo en `src/main/java/com/taskflow/service/ProjectService.java`

`ProjectService` ya tiene `taskRepository`: no hace falta inyectar nada nuevo. Recibe el proyecto ya
encontrado (el 404 lo resuelve el controller, como en `GET /projects/{id}/tasks`).

```java
    /**
     * Carga de un proyecto: cuántas de sus tareas tienen responsable y cuántas no.
     * Reutiliza ReportService.SIN_ASIGNAR (no reescribe la regla).
     */
    public CargaProyectoResponse carga(Project proyecto) {
        List<Task> tareas = taskRepository.findByProjectId(proyecto.getId());
        long sinResponsable = tareas.stream().filter(ReportService.SIN_ASIGNAR).count();
        return ProjectMapper.aCarga(proyecto.getId(), tareas.size() - sinResponsable, sinResponsable);
    }
```

(imports: `com.taskflow.dto.CargaProyectoResponse`, `com.taskflow.mapper.ProjectMapper`).

## 4. Controller — método nuevo en `src/main/java/com/taskflow/controller/ProjectController.java`

```java
    /** GET /projects/{id}/carga — 200 con los conteos; 404 uniforme si el proyecto no existe. */
    @Operation(summary = "Carga de un proyecto",
            description = "Cuántas tareas del proyecto tienen responsable y cuántas no. 404 si el proyecto no existe.")
    @GetMapping("/projects/{id}/carga")
    public CargaProyectoResponse getCarga(@PathVariable("id") Long id) {
        Project proyecto = projectService.buscarPorId(id)
                .orElseThrow(() -> new ProjectNotFoundException(id));
        return projectService.carga(proyecto);
    }
```

(import: `com.taskflow.dto.CargaProyectoResponse`; `Project` y `ProjectNotFoundException` ya están importados).

## 5. Test unitario (clase nueva) — `src/test/java/com/taskflow/unit/CargaProyectoServiceTest.java`

```java
package com.taskflow.unit;

import com.taskflow.dto.CargaProyectoResponse;
import com.taskflow.exception.TaskValidationException;
import com.taskflow.model.Priority;
import com.taskflow.model.Project;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.repository.ProjectRepository;
import com.taskflow.repository.TaskRepository;
import com.taskflow.repository.UserRepository;
import com.taskflow.service.ProjectService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

/** Unit de ProjectService.carga: sin Spring, repositorios mockeados, tareas reales. */
@ExtendWith(MockitoExtension.class)
class CargaProyectoServiceTest {

    // Un @Mock por CADA dependencia del constructor de ProjectService.
    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ProjectService service;

    private final Project proyecto = new Project(1L, "Plataforma", "d", 1L, null);

    @Test
    void carga_cuentaConYSinResponsable() throws TaskValidationException {
        when(taskRepository.findByProjectId(1L)).thenReturn(List.of(
                tarea(1L, 1L), tarea(2L, null), tarea(3L, 2L)));

        // 3 tareas y solo la 2 sin responsable -> 2 con, 1 sin (contado a mano, no copiado del código)
        assertEquals(new CargaProyectoResponse(1L, 2, 1), service.carga(proyecto));
    }

    @Test
    void carga_proyectoSinTareas_todoEnCero() {
        when(taskRepository.findByProjectId(1L)).thenReturn(List.of());

        assertEquals(new CargaProyectoResponse(1L, 0, 0), service.carga(proyecto));
    }

    private Task tarea(Long id, Long assigneeId) throws TaskValidationException {
        return new Task(id, "Tarea " + id, "d", TaskStatus.TODO, Priority.MED, 1L, assigneeId, null);
    }
}
```

## 6. Test slice (clase nueva) — `src/test/java/com/taskflow/slice/CargaProyectoControllerTest.java`

```java
package com.taskflow.slice;

import com.taskflow.controller.ProjectController;
import com.taskflow.dto.CargaProyectoResponse;
import com.taskflow.model.Project;
import com.taskflow.security.JwtAuthenticationFilter;
import com.taskflow.service.ProjectService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Slice web de GET /projects/{id}/carga: solo la capa HTTP; la lógica se prueba en el unit. */
@WebMvcTest(ProjectController.class)
@AutoConfigureMockMvc(addFilters = false)   // la seguridad se prueba en integration/, no aquí
class CargaProyectoControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectService projectService;

    // Sin este mock el slice intenta crear el filtro JWT real y falla por JwtService.
    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    void getCarga_existente_devuelve200ConCadaCampo() throws Exception {
        when(projectService.buscarPorId(1L)).thenReturn(Optional.of(new Project(1L, "Plataforma", "d", 1L, null)));
        when(projectService.carga(any(Project.class))).thenReturn(new CargaProyectoResponse(1L, 4, 1));

        mockMvc.perform(get("/projects/1/carga"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId").value(1))
                .andExpect(jsonPath("$.conResponsable").value(4))
                .andExpect(jsonPath("$.sinResponsable").value(1));
    }

    @Test
    void getCarga_proyectoInexistente_devuelve404() throws Exception {
        when(projectService.buscarPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/projects/99/carga"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
```

## 7. Comprobar

```powershell
mvn -q test
```

Termina sin líneas `[ERROR]` y con código de salida 0. `git status --porcelain src/test` muestra solo
líneas que empiezan por `??` (archivos nuevos): ningún test existente cambió.


[cost: 1% used · $0.30 left]
````

</details>


---

<sub>13s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\src\\main\\java\\com\\taskflow\\controller\\ProjectController.java.**

`C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\controller\ProjectController.java`

<details>
<summary>134 lines</summary>

```
package com.taskflow.controller;

import com.taskflow.dto.ProjectRequest;
import com.taskflow.dto.ProjectResponse;
import com.taskflow.dto.ProjectSummaryResponse;
import com.taskflow.dto.TaskResponse;
import com.taskflow.exception.ProjectNotFoundException;
import com.taskflow.mapper.ProjectMapper;
import com.taskflow.mapper.TaskMapper;
import com.taskflow.model.Project;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

/**
 * ProjectController — la puerta HTTP de los proyectos: CRUD completo, en DTOs
 * (ProjectRequest / ProjectResponse); las tareas de un proyecto salen como TaskResponse.
 *
 * Repetición deliberada del patrón de TaskController: mismos gestos (201 + Location, @Valid, 404 vía
 * orElseThrow -> advice). Con el lado Project queda completa la tabla de endpoints de la API (menos /auth/*).
 */
@RestController
@Tag(name = "Projects", description = "CRUD de proyectos y sus tareas. Borrar un proyecto arrastra sus tareas (cascada).")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    /** GET /projects — todos los proyectos como ProjectResponse. */
    @Operation(summary = "Lista todos los proyectos",
            description = "Devuelve todos los proyectos como ProjectResponse (lista vacía si no hay ninguno).")
    @GetMapping("/projects")
    public List<ProjectResponse> getProjects() {
        return projectService.listar().stream()
                .map(ProjectMapper::aResponse)
                .toList();
    }

    /** GET /projects/{id} — 200 con ProjectResponse; 404 uniforme si no existe. */
    @Operation(summary = "Obtiene un proyecto por id",
            description = "200 con el ProjectResponse; 404 uniforme si el id no existe.")
    @GetMapping("/projects/{id}")
    public ProjectResponse getProject(@PathVariable("id") Long id) {
        Project proyecto = projectService.buscarPorId(id)
                .orElseThrow(() -> new ProjectNotFoundException(id));
        return ProjectMapper.aResponse(proyecto);
    }

    /** GET /projects/{id}/summary — resumen de tareas; 404 uniforme si no existe el proyecto. */
    @Operation(summary = "Resume las tareas de un proyecto",
            description = "Devuelve el total, el conteo por estado y las tareas vencidas; 404 si el proyecto no existe.")
    @GetMapping("/projects/{id}/summary")
    public ProjectSummaryResponse getProjectSummary(@PathVariable("id") Long id) {
        Project proyecto = projectService.buscarPorId(id)
                .orElseThrow(() -> new ProjectNotFoundException(id));
        return projectService.resumir(proyecto);
    }

    /**
     * GET /projects/{id}/tasks — las tareas de un proyecto como TaskResponse. Distinción clave:
     * proyecto inexistente -> 404 (orElseThrow); proyecto sin tareas -> 200 con []. El filtro
     * ?status= es opcional (mismo enum que /tasks). Delega en ProjectService.tareasDe.
     */
    @Operation(summary = "Lista las tareas de un proyecto",
            description = "Tareas del proyecto como TaskResponse; 404 si el proyecto no existe, 200 con [] si no tiene tareas. Filtro opcional ?status=.")
    @GetMapping("/projects/{id}/tasks")
    public List<TaskResponse> getTareasDeProyecto(
            @PathVariable("id") Long id,
            @RequestParam(name = "status", required = false) TaskStatus status) {   // status: opcional
        projectService.buscarPorId(id)
                .orElseThrow(() -> new ProjectNotFoundException(id));
        List<Task> tareas = projectService.tareasDe(id);
        if (status != null) {                          // filtro opcional por estado
            tareas = tareas.stream().filter(t -> t.getStatus() == status).toList();
        }
        return tareas.stream().map(TaskMapper::aResponse).toList();
    }

    /**
     * POST /projects — 201 + Location a /projects/{id}. @Valid dispara Bean Validation (400 si falla).
     * El owner sale del JWT — el Authentication (inyectado por Spring Security) trae el username
     * del token; el service lo resuelve a ownerId. El dueño es QUIEN crea, no una constante.
     */
    @Operation(summary = "Crea un proyecto",
            description = "El owner se toma del usuario autenticado (el username del JWT).")
    @PostMapping("/projects")
    public ResponseEntity<ProjectResponse> createProject(@Valid @RequestBody ProjectRequest request,
                                                         Authentication authentication) {
        Project creado = projectService.crear(request, authentication.getName());
        URI location = ServletUriComponentsBuilder.fromCurrentContextPath()
                .path("/projects/{id}")
                .buildAndExpand(creado.getId())
                .toUri();
        return ResponseEntity.created(location).body(ProjectMapper.aResponse(creado));
    }

    /** PUT /projects/{id} — reemplazo COMPLETO. 200 con ProjectResponse; 404 si no existe. */
    @Operation(summary = "Reemplaza un proyecto",
            description = "Conserva id, owner y createdAt; name y description vienen del cuerpo.")
    @PutMapping("/projects/{id}")
    public ProjectResponse updateProject(@PathVariable("id") Long id,
                                         @Valid @RequestBody ProjectRequest request) {
        Project actualizado = projectService.reemplazar(id, request);
        return ProjectMapper.aResponse(actualizado);
    }

    /**
     * DELETE /projects/{id} — 204 No Content; 404 si no existe. Borra en cascada las tareas del
     * proyecto (regla "no Task sin Project").
     *
     * La regla de negocio, aplicada: @PreAuthorize se evalúa ANTES del método: pasa si el
     * usuario es ADMIN o es el owner del proyecto (bean @projectSecurity, data-driven). Un USER que no
     * es owner -> 403 (la API SÍ sabe quién es, por eso 403 y no 401). Proyecto inexistente ->
     * esOwner devuelve true a propósito para que hable el 404 del servicio.
     */
    @Operation(summary = "Borra un proyecto y sus tareas",
            description = "Solo ADMIN o el owner. Un USER no-owner recibe 403.")
    @PreAuthorize("hasRole('ADMIN') or @projectSecurity.esOwner(#id, authentication.name)")
    @DeleteMapping("/projects/{id}")
    public ResponseEntity<Void> deleteProject(@PathVariable("id") Long id) {
        projectService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>13s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\src\\main\\java\\com\\taskflow\\service\\ProjectService.java.**

`C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\service\ProjectService.java`

<details>
<summary>113 lines</summary>

```
package com.taskflow.service;

import com.taskflow.dto.ProjectRequest;
import com.taskflow.dto.ProjectSummaryResponse;
import com.taskflow.exception.ProjectNotFoundException;
import com.taskflow.model.Project;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.model.User;
import com.taskflow.repository.ProjectRepository;
import com.taskflow.repository.TaskRepository;
import com.taskflow.repository.UserRepository;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 * ProjectService — la capa de negocio del lado Project. Cero HTTP aquí (el "no existe" se traduce con
 * orElseThrow -> ProjectNotFoundException; el advice le pone el 404).
 *
 * Dos decisiones que se ven aquí:
 *   - Project guarda un ownerId (Long), no un objeto User, así que 'crear' y 'reemplazar' manejan
 *     ese Long. 'crear' construye con id null y la BD asigna el id (IDENTITY).
 *   - 'tareasDe' usa la derived query taskRepository.findByProjectId(id) en vez de filtrar findAll()
 *     con un stream: el filtro lo hace la BD.
 */
@Service
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final UserRepository userRepository;   // para resolver el owner desde el username del JWT

    public ProjectService(ProjectRepository projectRepository, TaskRepository taskRepository,
                          UserRepository userRepository) {
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.userRepository = userRepository;
    }

    /** Todos los proyectos. */
    public List<Project> listar() {
        return projectRepository.findAll();
    }

    /** Un proyecto por id (el Optional sube tal cual: el controller decide 404 vs 200). */
    public Optional<Project> buscarPorId(Long id) {
        return projectRepository.findById(id);
    }

    /**
     * Las tareas de un proyecto, con la derived query taskRepository.findByProjectId(projectId):
     * el WHERE project_id = ? lo hace
     * la BD (viajan solo las filas del proyecto). "no existe el proyecto" (404) lo decide el
     * controller con buscarPorId; ESTE método, si el proyecto existe pero no tiene tareas, devuelve
     * [] (-> 200 con []). No son lo mismo.
     */
    public List<Task> tareasDe(Long projectId) {
        return taskRepository.findByProjectId(projectId);
    }

    /** Resume las tareas del proyecto, reutilizando la regla de vencimiento de cada tarea. */
    public ProjectSummaryResponse resumir(Project project) {
        List<Task> tareas = tareasDe(project.getId());
        Map<TaskStatus, Long> byStatus = new EnumMap<>(TaskStatus.class);
        for (TaskStatus status : TaskStatus.values()) {
            byStatus.put(status, 0L);
        }

        long overdue = 0;
        for (Task tarea : tareas) {
            byStatus.compute(tarea.getStatus(), (status, total) -> total + 1);
            if (tarea.estaVencida()) {
                overdue++;
            }
        }

        return new ProjectSummaryResponse(
                project.getId(), project.getName(), tareas.size(), byStatus, overdue);
    }

    /**
     * Crea un proyecto (POST): el request trae name y description; el ownerId NO es una constante
     * — se resuelve del USERNAME AUTENTICADO (el que puso el JWT en el
     * Authentication). El dueño no lo decide el cliente ni una semilla: es QUIEN llama. createdAt = hoy;
     * id == null -> la BD lo asigna (IDENTITY).
     */
    public Project crear(ProjectRequest request, String ownerUsername) {
        User owner = userRepository.findByUsername(ownerUsername)
                .orElseThrow(() -> new UsernameNotFoundException(ownerUsername));
        Project nuevo = new Project(null, request.name(), request.description(),
                owner.getId(), LocalDate.now());
        return projectRepository.save(nuevo);
    }

    /**
     * Reemplazo COMPLETO (PUT): existe -> reconstruye con el MISMO id, conservando ownerId y createdAt
     * (el cliente no los toca); name y description vienen del request. save con id presente = update.
     * No existe -> 404.
     */
    public Project reemplazar(Long id, ProjectRequest request) {
        Project actual = projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException(id));
        Project reemplazo = new Project(actual.getId(), request.name(), request.description(),
                actual.getOwnerId(), actual.getCreatedAt());
        return projectRepository.save(reemplazo);
    }

    /**
     * Elimina un proyecto (DELETE) con CASCADA MANUAL: borra primero sus tareas (regla "no Task sin
     * Project" — y además la FK task.project_id lo EXIGE: borrar el proyecto con tareas colgando daría
     * una violación de integridad) y luego el proyecto. No existe -> 404. La regla owner/ADMIN no
     * vive aquí: la aplica el @PreAuthorize del controller antes de llegar a este método.
     */
    public void eliminar(Long id) {
        projectRepository.findById(id)
                .orElseThrow(() -> new ProjectNotFoundException(id));
        tareasDe(id).forEach(t -> taskRepository.deleteById(t.getId()));   // cascada manual (la FK obliga el orden)
        projectRepository.deleteById(id);
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>13s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\src\\main\\java\\com\\taskflow\\mapper\\ProjectMapper.java.**

`C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\mapper\ProjectMapper.java`

<details>
<summary>21 lines</summary>

```
package com.taskflow.mapper;

import com.taskflow.dto.ProjectResponse;
import com.taskflow.model.Project;

/**
 * ProjectMapper — puente DTO &lt;-&gt; dominio del lado Project. Estático, a mano, sin MapStruct.
 *
 * Mapeo trivial: la entidad guarda 'ownerId' directo (no un objeto User), así que aResponse no
 * deriva el id desde un objeto — lee p.getOwnerId() tal cual. Cuando el
 * dominio coincide con el contrato de salida (ProjectResponse con ownerId Long), el mapeo es una línea.
 */
public final class ProjectMapper {

    private ProjectMapper() {
        // no instanciable
    }

    /** Entidad -> DTO de salida. ownerId sale directo del campo (sin puente por objeto). */
    public static ProjectResponse aResponse(Project p) {
        return new ProjectResponse(p.getId(), p.getName(), p.getDescription(),
                p.getOwnerId(), p.getCreatedAt());
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>13s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\src\\main\\java\\com\\taskflow\\advice\\GlobalExceptionHandler.java.**

`C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\advice\GlobalExceptionHandler.java`

<details>
<summary>117 lines</summary>

```
package com.taskflow.advice;

import com.taskflow.dto.ErrorResponse;
import com.taskflow.exception.ProjectNotFoundException;
import com.taskflow.exception.TaskNotFoundException;
import com.taskflow.exception.TaskStateException;
import com.taskflow.exception.TaskValidationException;
import com.taskflow.exception.UsernameAlreadyExistsException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.time.Instant;
import java.util.List;

/**
 * GlobalExceptionHandler — el INTERCEPTOR GLOBAL de excepciones de la API. Centraliza en un solo
 * lugar lo que sin él queda disperso: el 404 a mano en cada controller, el 400 default feo de Boot,
 * y la TaskValidationException dando 500.
 *
 * @RestControllerAdvice = @ControllerAdvice + @ResponseBody: cada método devuelve el cuerpo JSON
 * directo. Cada @ExceptionHandler ataja UN tipo (o una lista de tipos) y lo traduce al ErrorResponse
 * uniforme con su status. Spring elige el handler MÁS ESPECÍFICO declarado.
 *
 * Mapa de decisión de status:
 *   400 = el request está mal construido/formato   (Bean Validation, JSON malformado, tipo ilegible)
 *   404 = el recurso no existe
 *   422 = el request es impecable, pero el ESTADO del negocio dice "no" (regla de estado)
 *
 * Lección "el advice tragón": NO declaramos un handler de Exception.class
 * "por si acaso" — se tragaría los 400/404 que Spring ya lanza (HttpMessageNotReadableException,
 * NoResourceFoundException) y los volvería 500. Regla: maneja lo que CONOCES; deja que Spring
 * responda su default para lo que no. Si algún día declaras el genérico, declara TAMBIÉN explícitas
 * las de Spring que te importan (como estas de abajo) y re-prueba los casos de error.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    /** 404 — recurso inexistente. Un solo handler para las dos excepciones de "no encontrado". */
    @ExceptionHandler({TaskNotFoundException.class, ProjectNotFoundException.class})
    public ResponseEntity<ErrorResponse> handleNotFound(RuntimeException ex) {
        return construir(HttpStatus.NOT_FOUND, ex.getMessage(), List.of());
    }

    /**
     * 400 — reglas de dominio violadas al CREAR/EDITAR (título fuera de rango, projectId nulo,
     * dueDate en el pasado al crear). Es la checked TaskValidationException subiendo desde
     * Task.crear/constructor: aquí es donde "la fecha pasada da 400".
     */
    @ExceptionHandler(TaskValidationException.class)
    public ResponseEntity<ErrorResponse> handleTaskValidation(TaskValidationException ex) {
        return construir(HttpStatus.BAD_REQUEST, ex.getMessage(), List.of());
    }

    /**
     * 400 con DETALLE POR CAMPO — falló @Valid en un @RequestBody (Bean Validation en la frontera).
     * getFieldErrors() + stream map a "campo: mensaje": el cuerpo default de Boot,
     * feo y sin detalle, se vuelve una lista accionable de qué campo falló y por qué.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleBeanValidation(MethodArgumentNotValidException ex) {
        List<String> errores = ex.getBindingResult().getFieldErrors().stream()
                .map(fe -> fe.getField() + ": " + fe.getDefaultMessage())
                .toList();
        return construir(HttpStatus.BAD_REQUEST, "La validación de la petición falló.", errores);
    }

    /**
     * 400 — JSON malformado o valor ilegible (una coma de más, un enum que no matchea como
     * {"status":"FINISHED"}). Ocurre en la DESERIALIZACIÓN, ANTES de @Valid: por eso el parseo NUNCA
     * dispara la validación (parseo != validación). Handler EXPLÍCITO de esta excepción DE Spring.
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ErrorResponse> handleUnreadable(HttpMessageNotReadableException ex) {
        return construir(HttpStatus.BAD_REQUEST, "JSON malformado o valor ilegible.", List.of());
    }

    /**
     * 422 — el request es sintácticamente impecable, pero el ESTADO del dominio no permite la
     * operación ("no DONE sin assignee"). TaskService.cambiarStatus tradujo la TaskValidationException
     * de setStatus a esta TaskStateException. Es la distinción de diseño frente al 400.
     */
    @ExceptionHandler(TaskStateException.class)
    public ResponseEntity<ErrorResponse> handleState(TaskStateException ex) {
        return construir(HttpStatus.UNPROCESSABLE_ENTITY, ex.getMessage(), List.of());
    }

    /**
     * 409 — username duplicado al registrar. El request es válido, pero choca con el estado
     * actual del recurso (username único). AuthService.register lanza UsernameAlreadyExistsException.
     */
    @ExceptionHandler(UsernameAlreadyExistsException.class)
    public ResponseEntity<ErrorResponse> handleUsernameExists(UsernameAlreadyExistsException ex) {
        return construir(HttpStatus.CONFLICT, ex.getMessage(), List.of());
    }

    /**
     * 401 — credenciales inválidas en el login. El AuthenticationManager lanza
     * BadCredentialsException DENTRO del controller /auth/login (endpoint público), así que SÍ llega
     * al advice (contraste con las excepciones del filtro JWT, que corren antes del DispatcherServlet
     * y este advice NO ve). No se filtra si falló el usuario o el password: mensaje genérico a propósito.
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<ErrorResponse> handleBadCredentials(BadCredentialsException ex) {
        return construir(HttpStatus.UNAUTHORIZED, "Credenciales inválidas.", List.of());
    }

    /**
     * 400 para un path variable de tipo ilegible: GET /tasks/abc (id no numérico) sin este handler da
     * un 400 default sin cuerpo uniforme; aquí lo unificamos al ErrorResponse.
     */
    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<ErrorResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        return construir(HttpStatus.BAD_REQUEST,
                "El parámetro '" + ex.getName() + "' tiene un valor ilegible.", List.of());
    }

    /** Fábrica del cuerpo uniforme: mismo formato para todos los status. */
    private ResponseEntity<ErrorResponse> construir(HttpStatus status, String message, List<String> errors) {
        ErrorResponse cuerpo = new ErrorResponse(Instant.now(), status.value(), message, errors);
        return ResponseEntity.status(status).body(cuerpo);
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>17s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\src\\main\\java\\com\\taskflow\\dto\\ProjectSummaryResponse.java.**

`C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\dto\ProjectSummaryResponse.java`

<details>
<summary>12 lines</summary>

```
package com.taskflow.dto;

import com.taskflow.model.TaskStatus;

import java.util.Map;

public record ProjectSummaryResponse(
        Long projectId,
        String projectName,
        long totalTasks,
        Map<TaskStatus, Long> byStatus,
        long overdue
) {
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>17s</sub>

### `rg`

**ProjectSummary|resumir|summary**

`"ProjectSummary|resumir|summary" in *.java (src\test\java)`

<details>
<summary>13 matches</summary>

```
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\unit\ProjectServiceTest.java:40:    void resumir_cuentaEstadosYTareasVencidas() {
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\unit\ProjectServiceTest.java:47:        var resumen = service.resumir(project);
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\unit\ProjectServiceTest.java:59:    void resumir_sinTareas_retornaCerosParaTodosLosEstados() {
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\unit\ProjectServiceTest.java:63:        var resumen = service.resumir(project);
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\slice\ProjectSummaryControllerTest.java:4:import com.taskflow.dto.ProjectSummaryResponse;
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\slice\ProjectSummaryControllerTest.java:27:class ProjectSummaryControllerTest {
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\slice\ProjectSummaryControllerTest.java:39:    void getProjectSummary_conResumen_devuelve200YJson() throws Exception {
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\slice\ProjectSummaryControllerTest.java:46:        when(projectService.resumir(project)).thenReturn(
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\slice\ProjectSummaryControllerTest.java:47:                new ProjectSummaryResponse(2L, "App Móvil", 4, byStatus, 1));
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\slice\ProjectSummaryControllerTest.java:49:        mockMvc.perform(get("/projects/2/summary"))
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\slice\ProjectSummaryControllerTest.java:61:    void getProjectSummary_proyectoInexistente_devuelve404Uniforme() throws Exception {
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\slice\ProjectSummaryControllerTest.java:64:        mockMvc.perform(get("/projects/99/summary"))

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>17s</sub>

### `powershell` — Failed

**Inspecta cambios previos relacionados con el resumen**

<details>
<summary>Arguments</summary>

```json
{
  "command": "git status --short; git --no-pager diff -- src/main/java/com/taskflow/controller/ProjectController.java src/main/java/com/taskflow/service/ProjectService.java src/main/java/com/taskflow/mapper/ProjectMapper.java src/main/java/com/taskflow/dto/ProjectSummaryResponse.java",
  "description": "Inspecta cambios previos relacionados con el resumen"
}
```

</details>

```
Permission denied because no interactive user response was available. Retry in an interactive session so the user can approve it, or try an alternative that does not require this permission.
```


---

<sub>21s</sub>

### Copilot

El endpoint y parte de la lógica ya existen en el árbol, junto con pruebas anteriores. Voy a comprobar si cumplen todos los requisitos y completar solo lo que falte, sin alterar pruebas existentes.

---

<sub>21s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\src\\test\\java\\com\\taskflow\\unit\\ProjectServiceTest.java.**

`C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\unit\ProjectServiceTest.java`

<details>
<summary>66 lines</summary>

```
package com.taskflow.unit;

import com.taskflow.exception.TaskValidationException;
import com.taskflow.model.Priority;
import com.taskflow.model.Project;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.repository.ProjectRepository;
import com.taskflow.repository.TaskRepository;
import com.taskflow.repository.UserRepository;
import com.taskflow.service.ProjectService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock
    private ProjectRepository projectRepository;

    @Mock
    private TaskRepository taskRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private ProjectService service;

    @Test
    void resumir_cuentaEstadosYTareasVencidas() {
        Project project = new Project(2L, "App Móvil", "desc", 1L, null);
        when(taskRepository.findByProjectId(2L)).thenReturn(List.of(
                tarea("Una TODO vencida", TaskStatus.TODO, LocalDate.now().minusDays(1)),
                tarea("Una en curso", TaskStatus.IN_PROGRESS, null),
                tarea("Una terminada", TaskStatus.DONE, LocalDate.now().minusDays(1))));

        var resumen = service.resumir(project);

        assertThat(resumen.projectId()).isEqualTo(2L);
        assertThat(resumen.projectName()).isEqualTo("App Móvil");
        assertThat(resumen.totalTasks()).isEqualTo(3);
        assertThat(resumen.byStatus()).containsEntry(TaskStatus.TODO, 1L)
                .containsEntry(TaskStatus.IN_PROGRESS, 1L)
                .containsEntry(TaskStatus.DONE, 1L);
        assertThat(resumen.overdue()).isEqualTo(1);
    }

    @Test
    void resumir_sinTareas_retornaCerosParaTodosLosEstados() {
        Project project = new Project(3L, "Sin tareas", "desc", 1L, null);
        when(taskRepository.findByProjectId(3L)).thenReturn(List.of());

        var resumen = service.resumir(project);

        assertThat(resumen.totalTasks()).isZero();
        assertThat(resumen.byStatus()).containsOnlyKeys(TaskStatus.values())
                .containsEntry(TaskStatus.TODO, 0L)
                .containsEntry(TaskStatus.IN_PROGRESS, 0L)
                .containsEntry(TaskStatus.DONE, 0L);
        assertThat(resumen.overdue()).isZero();
    }

    private Task tarea(String title, TaskStatus status, LocalDate dueDate) {
        try {
            return new Task(null, title, "desc", status, Priority.MED, 2L, 1L, dueDate);
        } catch (TaskValidationException e) {
            throw new IllegalStateException("dato de prueba inválido", e);
        }
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>21s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\src\\test\\java\\com\\taskflow\\slice\\ProjectSummaryControllerTest.java.**

`C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\slice\ProjectSummaryControllerTest.java`

<details>
<summary>58 lines</summary>

```
package com.taskflow.slice;

import com.taskflow.controller.ProjectController;
import com.taskflow.dto.ProjectSummaryResponse;
import com.taskflow.model.Project;
import com.taskflow.model.TaskStatus;
import com.taskflow.security.JwtAuthenticationFilter;
import com.taskflow.service.ProjectService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProjectController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProjectSummaryControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectService projectService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    void getProjectSummary_conResumen_devuelve200YJson() throws Exception {
        Project project = new Project(2L, "App Móvil", "desc", 1L, null);
        Map<TaskStatus, Long> byStatus = new EnumMap<>(TaskStatus.class);
        byStatus.put(TaskStatus.TODO, 1L);
        byStatus.put(TaskStatus.IN_PROGRESS, 2L);
        byStatus.put(TaskStatus.DONE, 1L);
        when(projectService.buscarPorId(2L)).thenReturn(Optional.of(project));
        when(projectService.resumir(project)).thenReturn(
                new ProjectSummaryResponse(2L, "App Móvil", 4, byStatus, 1));

        mockMvc.perform(get("/projects/2/summary"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.projectId").value(2))
                .andExpect(jsonPath("$.projectName").value("App Móvil"))
                .andExpect(jsonPath("$.totalTasks").value(4))
                .andExpect(jsonPath("$.byStatus.TODO").value(1))
                .andExpect(jsonPath("$.byStatus.IN_PROGRESS").value(2))
                .andExpect(jsonPath("$.byStatus.DONE").value(1))
                .andExpect(jsonPath("$.overdue").value(1));
    }

    @Test
    void getProjectSummary_proyectoInexistente_devuelve404Uniforme() throws Exception {
        when(projectService.buscarPorId(99L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/projects/99/summary"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>21s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\src\\main\\java\\com\\taskflow\\model\\Task.java.**

`C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\model\Task.java`

<details>
<summary>226 lines</summary>

```
package com.taskflow.model;

import com.taskflow.exception.TaskValidationException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Task — entidad central del dominio TaskFlow (persistida con JPA).
 *
 * Es una clase de dominio normal (8 campos, validaciones, comportamiento): NO hay un "modelo de
 * BD" aparte. Lo que la hace entidad, todo por anotación:
 *   - @Entity + @Table(name = "tasks"): esta clase mapea a la tabla TASKS.
 *   - @Id + @GeneratedValue(IDENTITY): el id lo asigna la BD (columna autoincremental). Nada de
 *     secuencia manual en Java: el id lo pone la BD y nadie más.
 *   - @Enumerated(STRING) en status y priority: se guardan como TEXTO ('TODO'), NUNCA como ORDINAL
 *     (0,1,2): reordenar o insertar un enum corrompería datos históricos. El orden LOW,MED,HIGH
 *     es contrato del SORT (compareTo), no del almacenamiento.
 *   - relación @ManyToOne Task->Project (patrón "asociación de solo lectura"): la COLUMNA la
 *     manda el escalar 'projectId' (por eso Task.crear, TaskService, mappers y DTOs hablan de projectId);
 *     el objeto 'project' solo NAVEGA. Frase ancla: "la columna manda; el objeto navega".
 *
 * Tensión JPA vs validaciones: JPA rehidrata
 * por reflexión con un constructor sin args protegido, SIN pasar por las validaciones. Está bien:
 * Task.crear(...) sigue siendo el ÚNICO camino de CREACIÓN de negocio; JPA solo REHIDRATA datos que
 * ya existían (la distinción crear/rehidratar).
 *
 * OJO: las columnas persistentes NO pueden ser 'final' (JPA las escribe por reflexión tras el no-arg);
 * por eso title/description/projectId/dueDate no son 'final'. La inmutabilidad
 * de negocio la sigue garantizando la ausencia de setters públicos para esos campos.
 */
@Entity
@Table(name = "tasks")
public class Task implements Comparable<Task> {

    // Reglas de longitud del título (regla de negocio).
    private static final int TITULO_MIN = 3;
    private static final int TITULO_MAX = 120;

    // id nace null; lo asigna la BD (IDENTITY). Ver setId (uso interno de JPA/repo).
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 120)
    private String title;

    private String description;                 // por convención -> columna DESCRIPTION

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status;                  // texto 'TODO'/'IN_PROGRESS'/'DONE' (nunca 0/1/2)

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority;                  // texto 'LOW'/'MED'/'HIGH'

    // La COLUMNA project_id la posee este escalar (insertable/updatable por default). Sigue siendo
    // el dueño: Task.crear, el mapper y el servicio hablan con projectId, no con el objeto.
    @Column(name = "project_id", nullable = false)
    private Long projectId;

    // assigneeId se queda Long a secas (juicio explícito): es nullable, NUNCA navegamos al User
    // completo al leer tareas, y las derived queries operan igual. No toda FK necesita ser objeto:
    // mapea objeto cuando NAVEGAS, deja el id cuando solo REFERENCIAS.
    @Column(name = "assignee_id")
    private Long assigneeId;

    private LocalDate dueDate;                  // por convención -> columna DUE_DATE (camelCase->snake_case)

    /**
     * Asociación de SOLO LECTURA hacia el proyecto. Comparte la MISMA columna project_id con
     * el escalar de arriba, pero marcada insertable=false/updatable=false: no escribe la columna (el
     * escalar lo hace), solo permite NAVEGAR (task.getProject().getName()). LAZY: no se carga hasta
     * que se toca — y fuera de una sesión abierta, tocarla lanza LazyInitializationException (por eso
     * la API responde con DTOs, nunca con la entidad).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", insertable = false, updatable = false)
    private Project project;

    /**
     * Constructor NO-ARG protegido: EXCLUSIVO de JPA (rehidratación por reflexión). Nunca es un camino
     * de creación de negocio. Su existencia es obligatoria para cualquier @Entity: sin él, al arrancar
     * Hibernate lanza "No default constructor for entity: com.taskflow.model.Task".
     */
    protected Task() {
        // solo para JPA: rehidratación, nunca creación de negocio
    }

    /**
     * Constructor de REHIDRATACIÓN: reconstruye una tarea que YA existía (semilla del DataSeeder,
     * datos releídos). Valida las INVARIANTES que siempre deben cumplirse (título y proyecto), pero
     * NO la regla temporal de dueDate: una tarea vencida es un dato válido que hay que poder releer.
     */
    public Task(Long id, String title, String description, TaskStatus status,
                Priority priority, Long projectId, Long assigneeId, LocalDate dueDate)
            throws TaskValidationException {
        // Invariante 1: título obligatorio, 3-120 chars.
        if (title == null || title.isBlank()) {
            throw new TaskValidationException("El título es obligatorio (no puede ir vacío).");
        }
        if (title.length() < TITULO_MIN || title.length() > TITULO_MAX) {
            throw new TaskValidationException(
                    "El título debe tener entre " + TITULO_MIN + " y " + TITULO_MAX
                            + " caracteres; recibí " + title.length() + ": \"" + title + "\".");
        }
        // Invariante 2: una tarea no puede existir sin proyecto (regla de negocio).
        if (projectId == null) {
            throw new TaskValidationException(
                    "Una tarea no puede existir sin proyecto (projectId == null).");
        }
        this.id = id;
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.projectId = projectId;
        this.assigneeId = assigneeId;
        this.dueDate = dueDate;
    }

    /**
     * Factory de CREACIÓN de negocio: añade la regla temporal (dueDate no en el pasado) y delega en
     * el constructor. id nace null, status nace TODO. La usan el mapper y el servicio tal cual: que
     * Task sea @Entity no cambia esta firma.
     */
    public static Task crear(String title, String description, Priority priority,
                             LocalDate dueDate, Long projectId, Long assigneeId)
            throws TaskValidationException {
        if (dueDate != null && dueDate.isBefore(LocalDate.now())) {
            throw new TaskValidationException(
                    "La fecha límite no puede estar en el pasado: " + dueDate + ".");
        }
        return new Task(null, title, description, TaskStatus.TODO, priority, projectId, assigneeId, dueDate);
    }

    // ---- Comportamiento: vive CON los datos ----

    /** true si tiene fecha, ya pasó, y la tarea aún no está terminada. */
    public boolean estaVencida() {
        return dueDate != null && dueDate.isBefore(LocalDate.now()) && status != TaskStatus.DONE;
    }

    // ---- Getters ----

    public Long getId() {
        return id;
    }

    /** Uso interno (JPA/repo) para el id autoincremental. Nadie más lo llama a mano. */
    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public Priority getPriority() {
        return priority;
    }

    public Long getProjectId() {
        return projectId;
    }

    public Long getAssigneeId() {
        return assigneeId;
    }

    public LocalDate getDueDate() {
        return dueDate;
    }

    /**
     * Navega al proyecto asociado (asociación de solo lectura). Fuera de una sesión JPA abierta puede
     * lanzar LazyInitializationException (por eso la API expone DTOs, no la entidad). En el runtime
     * nadie del camino principal lo usa; existe para NAVEGAR cuando haga falta.
     */
    public Project getProject() {
        return project;
    }

    // ---- Setters SOLO donde el dominio muta ----

    /**
     * Cambia el estado aplicando la regla de negocio: no se puede pasar a DONE una tarea sin
     * responsable (assigneeId). La regla vive AQUÍ, no en el servicio ni en el controller.
     */
    public void setStatus(TaskStatus status) throws TaskValidationException {
        if (status == TaskStatus.DONE && assigneeId == null) {
            throw new TaskValidationException(
                    "No se puede marcar como " + TaskStatus.DONE
                            + " una tarea sin responsable: \"" + title + "\".");
        }
        this.status = status;
    }

    public void setPriority(Priority priority) {
        this.priority = priority;
    }

    public void setAssigneeId(Long assigneeId) {
        this.assigneeId = assigneeId;
    }

    // ---- Identidad de ENTIDAD por id (literalmente lo que hace JPA) ----

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Task otra = (Task) o;
        return Objects.equals(id, otra.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    // ---- Orden natural por prioridad (Comparable) ----

    @Override
    public int compareTo(Task otra) {
        return this.priority.compareTo(otra.priority);
    }

    @Override
    public String toString() {
        return "Task{id=" + id
                + ", title='" + title + '\''
                + ", status=" + status
                + ", priority=" + priority
                + ", assigneeId=" + (assigneeId == null ? "sin asignar" : assigneeId)
                + ", dueDate=" + (dueDate == null ? "sin fecha" : dueDate)
                + (estaVencida() ? " *VENCIDA*" : "")
                + '}';
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>21s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\src\\main\\java\\com\\taskflow\\model\\TaskStatus.java.**

`C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\model\TaskStatus.java`

<details>
<summary>20 lines</summary>

```
package com.taskflow.model;

/**
 * TaskStatus — los 3 estados posibles de una tarea. Conjunto CERRADO que vigila el
 * compilador: nadie puede meter un "DONEE", como pasaría con String mágicos.
 *
 * Cada constante lleva su 'etiqueta' legible: un enum PUEDE tener campos y constructor.
 */
public enum TaskStatus {
    TODO("Por hacer"),
    IN_PROGRESS("En curso"),
    DONE("Hecha");

    private final String etiqueta;

    TaskStatus(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>22s</sub>

### `rg`

**ProjectMapper|aSummary|SummaryResponse**

`"ProjectMapper|aSummary|SummaryResponse" in *.java (src\main\java)`

<details>
<summary>16 matches</summary>

```
C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\mapper\ProjectMapper.java:7: * ProjectMapper — puente DTO &lt;-&gt; dominio del lado Project. Estático, a mano, sin MapStruct.
C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\mapper\ProjectMapper.java:13:public final class ProjectMapper {
C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\mapper\ProjectMapper.java:15:    private ProjectMapper() {
C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\controller\ProjectController.java:5:import com.taskflow.dto.ProjectSummaryResponse;
C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\controller\ProjectController.java:8:import com.taskflow.mapper.ProjectMapper;
C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\controller\ProjectController.java:56:                .map(ProjectMapper::aResponse)
C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\controller\ProjectController.java:67:        return ProjectMapper.aResponse(proyecto);
C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\controller\ProjectController.java:74:    public ProjectSummaryResponse getProjectSummary(@PathVariable("id") Long id) {
C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\controller\ProjectController.java:115:        return ResponseEntity.created(location).body(ProjectMapper.aResponse(creado));
C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\controller\ProjectController.java:125:        return ProjectMapper.aResponse(actualizado);
C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\service\ProjectService.java:4:import com.taskflow.dto.ProjectSummaryResponse;
C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\service\ProjectService.java:68:    public ProjectSummaryResponse resumir(Project project) {
C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\service\ProjectService.java:83:        return new ProjectSummaryResponse(
C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\dto\ProjectResponse.java:9: * Project guarda ese mismo ownerId, así que ProjectMapper lo copia tal cual.
C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\dto\ProjectSummaryResponse.java:7:public record ProjectSummaryResponse(

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>39s</sub>

### `apply_patch`

<details>
<summary>Arguments</summary>

```json
"*** Begin Patch\n*** Update File: src/main/java/com/taskflow/mapper/ProjectMapper.java\n@@\n package com.taskflow.mapper;\n \n+import com.taskflow.dto.ProjectSummaryResponse;\n import com.taskflow.dto.ProjectResponse;\n import com.taskflow.model.Project;\n+import com.taskflow.model.TaskStatus;\n+\n+import java.util.Map;\n@@\n     public static ProjectResponse aResponse(Project p) {\n         return new ProjectResponse(p.getId(), p.getName(), p.getDescription(),\n                 p.getOwnerId(), p.getCreatedAt());\n     }\n+\n+    /** Conteos calculados por el servicio -> DTO de salida del resumen del proyecto. */\n+    public static ProjectSummaryResponse aSummary(Long projectId, String projectName, long totalTasks,\n+                                                   Map<TaskStatus, Long> byStatus, long overdue) {\n+        return new ProjectSummaryResponse(projectId, projectName, totalTasks, byStatus, overdue);\n+    }\n }\n*** Update File: src/main/java/com/taskflow/service/ProjectService.java\n@@\n import com.taskflow.dto.ProjectRequest;\n import com.taskflow.dto.ProjectSummaryResponse;\n import com.taskflow.exception.ProjectNotFoundException;\n+import com.taskflow.mapper.ProjectMapper;\n import com.taskflow.model.Project;\n@@\n-        return new ProjectSummaryResponse(\n-                project.getId(), project.getName(), tareas.size(), byStatus, overdue);\n+        return ProjectMapper.aSummary(\n+                project.getId(), project.getName(), tareas.size(), byStatus, overdue);\n*** Add File: src/test/java/com/taskflow/unit/ProjectSummaryServiceTest.java\n+package com.taskflow.unit;\n+\n+import com.taskflow.model.Priority;\n+import com.taskflow.model.Project;\n+import com.taskflow.model.Task;\n+import com.taskflow.model.TaskStatus;\n+import com.taskflow.repository.ProjectRepository;\n+import com.taskflow.repository.TaskRepository;\n+import com.taskflow.repository.UserRepository;\n+import com.taskflow.service.ProjectService;\n+import org.junit.jupiter.api.Test;\n+import org.junit.jupiter.api.extension.ExtendWith;\n+import org.mockito.InjectMocks;\n+import org.mockito.Mock;\n+import org.mockito.junit.jupiter.MockitoExtension;\n+\n+import java.time.LocalDate;\n+import java.util.List;\n+\n+import static org.junit.jupiter.api.Assertions.assertEquals;\n+import static org.mockito.Mockito.when;\n+\n+@ExtendWith(MockitoExtension.class)\n+class ProjectSummaryServiceTest {\n+\n+    @Mock\n+    private ProjectRepository projectRepository;\n+\n+    @Mock\n+    private TaskRepository taskRepository;\n+\n+    @Mock\n+    private UserRepository userRepository;\n+\n+    @InjectMocks\n+    private ProjectService service;\n+\n+    @Test\n+    void resumir_cuentaEstadosYTareasVencidas() {\n+        Project project = new Project(2L, \"App Móvil\", \"desc\", 1L, null);\n+        when(taskRepository.findByProjectId(2L)).thenReturn(List.of(\n+                tarea(1L, TaskStatus.TODO, LocalDate.now().minusDays(1)),\n+                tarea(2L, TaskStatus.TODO, null),\n+                tarea(3L, TaskStatus.IN_PROGRESS, LocalDate.now().minusDays(1)),\n+                tarea(4L, TaskStatus.DONE, LocalDate.now().minusDays(1))));\n+\n+        var resumen = service.resumir(project);\n+\n+        assertEquals(2L, resumen.projectId());\n+        assertEquals(\"App Móvil\", resumen.projectName());\n+        assertEquals(4L, resumen.totalTasks());\n+        assertEquals(2L, resumen.byStatus().get(TaskStatus.TODO));\n+        assertEquals(1L, resumen.byStatus().get(TaskStatus.IN_PROGRESS));\n+        assertEquals(1L, resumen.byStatus().get(TaskStatus.DONE));\n+        assertEquals(2L, resumen.overdue());\n+    }\n+\n+    @Test\n+    void resumir_proyectoSinTareas_devuelveCerosEnTodosLosEstados() {\n+        Project project = new Project(3L, \"Sin tareas\", \"desc\", 1L, null);\n+        when(taskRepository.findByProjectId(3L)).thenReturn(List.of());\n+\n+        var resumen = service.resumir(project);\n+\n+        assertEquals(0L, resumen.totalTasks());\n+        assertEquals(0L, resumen.byStatus().get(TaskStatus.TODO));\n+        assertEquals(0L, resumen.byStatus().get(TaskStatus.IN_PROGRESS));\n+        assertEquals(0L, resumen.byStatus().get(TaskStatus.DONE));\n+        assertEquals(0L, resumen.overdue());\n+    }\n+\n+    private Task tarea(Long id, TaskStatus status, LocalDate dueDate) {\n+        try {\n+            return new Task(id, \"Tarea \" + id, \"desc\", status, Priority.MED, 2L, 1L, dueDate);\n+        } catch (Exception e) {\n+            throw new IllegalStateException(e);\n+        }\n+    }\n+}\n*** Add File: src/test/java/com/taskflow/slice/ProjectSummaryEndpointTest.java\n+package com.taskflow.slice;\n+\n+import com.taskflow.controller.ProjectController;\n+import com.taskflow.dto.ProjectSummaryResponse;\n+import com.taskflow.model.Project;\n+import com.taskflow.model.TaskStatus;\n+import com.taskflow.security.JwtAuthenticationFilter;\n+import com.taskflow.service.ProjectService;\n+import org.junit.jupiter.api.Test;\n+import org.springframework.beans.factory.annotation.Autowired;\n+import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;\n+import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;\n+import org.springframework.test.context.bean.override.mockito.MockitoBean;\n+import org.springframework.test.web.servlet.MockMvc;\n+\n+import java.util.EnumMap;\n+import java.util.Optional;\n+\n+import static org.mockito.Mockito.when;\n+import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;\n+import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;\n+import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;\n+\n+@WebMvcTest(ProjectController.class)\n+@AutoConfigureMockMvc(addFilters = false)\n+class ProjectSummaryEndpointTest {\n+\n+    @Autowired\n+    private MockMvc mockMvc;\n+\n+    @MockitoBean\n+    private ProjectService projectService;\n+\n+    @MockitoBean\n+    private JwtAuthenticationFilter jwtAuthenticationFilter;\n+\n+    @Test\n+    void getResumen_proyectoExistente_devuelveCadaCampo() throws Exception {\n+        Project project = new Project(2L, \"App Móvil\", \"desc\", 1L, null);\n+        EnumMap<TaskStatus, Long> byStatus = new EnumMap<>(TaskStatus.class);\n+        byStatus.put(TaskStatus.TODO, 1L);\n+        byStatus.put(TaskStatus.IN_PROGRESS, 2L);\n+        byStatus.put(TaskStatus.DONE, 1L);\n+        when(projectService.buscarPorId(2L)).thenReturn(Optional.of(project));\n+        when(projectService.resumir(project)).thenReturn(\n+                new ProjectSummaryResponse(2L, \"App Móvil\", 4L, byStatus, 1L));\n+\n+        mockMvc.perform(get(\"/projects/2/summary\"))\n+                .andExpect(status().isOk())\n+                .andExpect(jsonPath(\"$.projectId\").value(2))\n+                .andExpect(jsonPath(\"$.projectName\").value(\"App Móvil\"))\n+                .andExpect(jsonPath(\"$.totalTasks\").value(4))\n+                .andExpect(jsonPath(\"$.byStatus.TODO\").value(1))\n+                .andExpect(jsonPath(\"$.byStatus.IN_PROGRESS\").value(2))\n+                .andExpect(jsonPath(\"$.byStatus.DONE\").value(1))\n+                .andExpect(jsonPath(\"$.overdue\").value(1));\n+    }\n+\n+    @Test\n+    void getResumen_proyectoInexistente_devuelve404() throws Exception {\n+        when(projectService.buscarPorId(99L)).thenReturn(Optional.empty());\n+\n+        mockMvc.perform(get(\"/projects/99/summary\"))\n+                .andExpect(status().isNotFound())\n+                .andExpect(jsonPath(\"$.status\").value(404));\n+    }\n+}\n*** End Patch\n"
```

</details>

```
Added 2 file(s): C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\unit\ProjectSummaryServiceTest.java, C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\slice\ProjectSummaryEndpointTest.java
Modified 2 file(s): C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\mapper\ProjectMapper.java, C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\service\ProjectService.java

[cost: 2% used · $0.29 left]
```


---

<sub>44s</sub>

### `apply_patch`

<details>
<summary>Arguments</summary>

```json
"*** Begin Patch\n*** Update File: src/main/java/com/taskflow/mapper/ProjectMapper.java\n@@\n-import com.taskflow.dto.ProjectSummaryResponse;\n import com.taskflow.dto.ProjectResponse;\n+import com.taskflow.dto.ProjectSummaryResponse;\n*** Update File: src/test/java/com/taskflow/unit/ProjectSummaryServiceTest.java\n@@\n package com.taskflow.unit;\n \n+import com.taskflow.exception.TaskValidationException;\n import com.taskflow.model.Priority;\n@@\n                 tarea(1L, TaskStatus.TODO, LocalDate.now().minusDays(1)),\n                 tarea(2L, TaskStatus.TODO, null),\n-                tarea(3L, TaskStatus.IN_PROGRESS, LocalDate.now().minusDays(1)),\n+                tarea(3L, TaskStatus.IN_PROGRESS, null),\n                 tarea(4L, TaskStatus.DONE, LocalDate.now().minusDays(1))));\n@@\n-        assertEquals(2L, resumen.overdue());\n+        assertEquals(1L, resumen.overdue());\n@@\n-        } catch (Exception e) {\n-            throw new IllegalStateException(e);\n+        } catch (TaskValidationException e) {\n+            throw new IllegalStateException(\"dato de prueba inválido\", e);\n         }\n*** End Patch\n"
```

</details>

```
Modified 2 file(s): C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\mapper\ProjectMapper.java, C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\unit\ProjectSummaryServiceTest.java

[cost: 2% used · $0.29 left]
```


---

<sub>45s</sub>

### Copilot

La lógica existente ya cubría los conteos y el 404; conecté el DTO al mapper y añadí pruebas aisladas nuevas para evitar tocar las pruebas existentes. Ahora ejecuto la suite completa exigida.

---

<sub>2m 6s</sub>

### `powershell`

**Ejecuta la suite completa de pruebas Maven**

<details>
<summary>Arguments</summary>

```json
{
  "command": "mvn -q test",
  "description": "Ejecuta la suite completa de pruebas Maven",
  "initial_wait": 180,
  "mode": "sync"
}
```

</details>

<details>
<summary>7 lines</summary>

```
Output too large to read at once (29.8 KB). Saved to: C:\Users\vicen\AppData\Local\Temp\1796828151373-copilot-tool-output-9884-83b6b21e-cdd6-49b0-a7db-d60de016dea5.txt
Consider using tools like rg (for searching), head/tail (for viewing start/end), view with view_range (for specific sections), or jq (for JSON) to examine portions of the output.

Preview (first 500 chars):
08:55:04.322 [main] INFO org.springframework.test.context.support.AnnotationConfigContextLoaderUtils -- Could not detect default configuration classes for test class [com.taskflow.integration.AuthControllerTest]: AuthControllerTest does not declare any static, non-private, non-final, nested classes annotated with @Configuration.
08:55:05.210 [main] INFO org.springframework.boot.test.context.SpringBootTestContextBootstrapper -- Found @SpringBootConfiguration com.taskflow.TaskflowApiApplication fo
<shellId: 1 completed with exit code 0>

[cost: 2% used · $0.29 left]
```

</details>


---

<sub>2m 10s</sub>

### Copilot

Implementé el resumen usando `ProjectMapper` y añadí pruebas unitarias y de slice. La ruta, el DTO y el conteo del servicio ya estaban presentes; no modifiqué las pruebas existentes.

**Modificados:** `ProjectMapper.java`, `ProjectService.java`.  
**Creados:** `ProjectSummaryServiceTest.java`, `ProjectSummaryEndpointTest.java`.

`mvn -q test` terminó correctamente.

---

<sub>Generated by [GitHub Copilot CLI](https://github.com/features/copilot/cli)</sub>
