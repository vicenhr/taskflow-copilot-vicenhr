# Copilot CLI Session

> [!NOTE]
> - **Session ID:** `79434ba3-0157-402c-984f-f0ac8d7a7df7`  
> - **Started:** 9/12/2026, 9:49:16 a.m.  
> - **Duration:** 2m 29s  
> - **Exported:** 9/12/2026, 9:51:45 a.m.  

---

<sub>3s</sub>

### User

Lee specs/summary.md, la sección Casos sin test de evidencia/dia4/revision.md y los tests de GET /projects/{id}/summary. Escribe los tests que falten y corre mvn -q test.

---

<sub>6s</sub>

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


[cost: 0% used · $0.30 left]
````

</details>


---

<sub>6s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\evidencia\\dia4\\revision.md.**

`C:\Users\vicen\taskflow-copilot-vicenhr\evidencia\dia4\revision.md`

```
File too large to read at once (84.7 KB). Consider using the rg tool to search within the file, or view with view_range to read specific sections.

[cost: 0% used · $0.30 left]
```


---

<sub>6s</sub>

### `glob`

**src/test/java/\*\*/\*Project\*Summary\***

`"src/test/java/**/*Project*Summary*"`

```
.\src\test\java\com\taskflow\unit\ProjectSummaryServiceTest.java
.\src\test\java\com\taskflow\slice\ProjectSummaryEndpointTest.java
.\src\test\java\com\taskflow\slice\ProjectSummaryControllerTest.java

[cost: 0% used · $0.30 left]
```


---

<sub>6s</sub>

### `rg`

**summary|Summary|resumen|Resumen**

`"summary|Summary|resumen|Resumen" in *.java (src\test\java)`

<details>
<summary>5 matches</summary>

```
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\unit\ProjectServiceTest.java
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\unit\ProjectSummaryServiceTest.java
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\slice\ProjectSummaryControllerTest.java
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\slice\ProjectSummaryEndpointTest.java

[cost: 0% used · $0.30 left]
```

</details>


---

<sub>10s</sub>

### `rg`

**Casos sin test**

`"Casos sin test" (evidencia\dia4\revision.md)`

<details>
<summary>15 matches</summary>

```
C:\Users\vicen\taskflow-copilot-vicenhr\evidencia\dia4\revision.md-| # | Gravedad | Archivo:línea | Punto de la checklist | Qué pasa | Qué harías |
C:\Users\vicen\taskflow-copilot-vicenhr\evidencia\dia4\revision.md-|---|---|---|---|---|---|
C:\Users\vicen\taskflow-copilot-vicenhr\evidencia\dia4\revision.md-| 1 | Corregir | `ProjectSummaryControllerTest.java:24`, `ProjectSummaryEndpointTest.java:23` | 7. Tests | Ambos slices usan `addFilters = false`, así que no comprueban las reglas explícitas de autenticación: sin token debe responder 401 y cualquier usuario autenticado debe poder consultar el proyecto. | Añadir una prueba que atraviese la seguridad y cubra esos casos. |
C:\Users\vicen\taskflow-copilot-vicenhr\evidencia\dia4\revision.md-| 2 | Sugerencia | `ProjectServiceTest.java`, `ProjectSummaryServiceTest.java`; `ProjectSummaryControllerTest.java`, `ProjectSummaryEndpointTest.java` | 1. Alcance | Hay dos clases de servicio y dos de slice que prueban esencialmente los mismos escenarios; la especificación pide una de cada tipo. | Consolidar los casos en una sola clase por tipo. |
C:\Users\vicen\taskflow-copilot-vicenhr\evidencia\dia4\revision.md-
C:\Users\vicen\taskflow-copilot-vicenhr\evidencia\dia4\revision.md:**Casos sin test:** petición sin token (401); usuario autenticado que no es dueño del proyecto. Los tests existentes cubren el resumen con tareas, el proyecto sin tareas y el 404.
C:\Users\vicen\taskflow-copilot-vicenhr\evidencia\dia4\revision.md-
C:\Users\vicen\taskflow-copilot-vicenhr\evidencia\dia4\revision.md-La ruta, los campos y sus tipos coinciden con la especificación; el servicio reutiliza `Task.estaVencida()`, inicializa todos los estados y el controller traduce el proyecto inexistente al 404 uniforme. El diff no modifica tests existentes.
C:\Users\vicen\taskflow-copilot-vicenhr\evidencia\dia4\revision.md-
C:\Users\vicen\taskflow-copilot-vicenhr\evidencia\dia4\revision.md-Veredicto: CAMBIOS PEDIDOS
C:\Users\vicen\taskflow-copilot-vicenhr\evidencia\dia4\revision.md-
C:\Users\vicen\taskflow-copilot-vicenhr\evidencia\dia4\revision.md----
C:\Users\vicen\taskflow-copilot-vicenhr\evidencia\dia4\revision.md-
C:\Users\vicen\taskflow-copilot-vicenhr\evidencia\dia4\revision.md-<sub>Generated by [GitHub Copilot CLI](https://github.com/features/copilot/cli)</sub>

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>10s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\src\\test\\java\\com\\taskflow\\unit\\ProjectSummaryServiceTest.java.**

`C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\unit\ProjectSummaryServiceTest.java`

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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjectSummaryServiceTest {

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
                tarea(1L, TaskStatus.TODO, LocalDate.now().minusDays(1)),
                tarea(2L, TaskStatus.TODO, null),
                tarea(3L, TaskStatus.IN_PROGRESS, null),
                tarea(4L, TaskStatus.DONE, LocalDate.now().minusDays(1))));

        var resumen = service.resumir(project);

        assertEquals(2L, resumen.projectId());
        assertEquals("App Móvil", resumen.projectName());
        assertEquals(4L, resumen.totalTasks());
        assertEquals(2L, resumen.byStatus().get(TaskStatus.TODO));
        assertEquals(1L, resumen.byStatus().get(TaskStatus.IN_PROGRESS));
        assertEquals(1L, resumen.byStatus().get(TaskStatus.DONE));
        assertEquals(1L, resumen.overdue());
    }

    @Test
    void resumir_proyectoSinTareas_devuelveCerosEnTodosLosEstados() {
        Project project = new Project(3L, "Sin tareas", "desc", 1L, null);
        when(taskRepository.findByProjectId(3L)).thenReturn(List.of());

        var resumen = service.resumir(project);

        assertEquals(0L, resumen.totalTasks());
        assertEquals(0L, resumen.byStatus().get(TaskStatus.TODO));
        assertEquals(0L, resumen.byStatus().get(TaskStatus.IN_PROGRESS));
        assertEquals(0L, resumen.byStatus().get(TaskStatus.DONE));
        assertEquals(0L, resumen.overdue());
    }

    private Task tarea(Long id, TaskStatus status, LocalDate dueDate) {
        try {
            return new Task(id, "Tarea " + id, "desc", status, Priority.MED, 2L, 1L, dueDate);
        } catch (TaskValidationException e) {
            throw new IllegalStateException("dato de prueba inválido", e);
        }
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>10s</sub>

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

<sub>10s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\src\\test\\java\\com\\taskflow\\slice\\ProjectSummaryEndpointTest.java.**

`C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\slice\ProjectSummaryEndpointTest.java`

<details>
<summary>57 lines</summary>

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
import java.util.Optional;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProjectController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProjectSummaryEndpointTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectService projectService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    @Test
    void getResumen_proyectoExistente_devuelveCadaCampo() throws Exception {
        Project project = new Project(2L, "App Móvil", "desc", 1L, null);
        EnumMap<TaskStatus, Long> byStatus = new EnumMap<>(TaskStatus.class);
        byStatus.put(TaskStatus.TODO, 1L);
        byStatus.put(TaskStatus.IN_PROGRESS, 2L);
        byStatus.put(TaskStatus.DONE, 1L);
        when(projectService.buscarPorId(2L)).thenReturn(Optional.of(project));
        when(projectService.resumir(project)).thenReturn(
                new ProjectSummaryResponse(2L, "App Móvil", 4L, byStatus, 1L));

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
    void getResumen_proyectoInexistente_devuelve404() throws Exception {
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

<sub>14s</sub>

### `rg`

**@WithMockUser|JwtAuthenticationFilter|addFilters = true|unauthorized|isUnauthorized|status\\(\\)\\.isUnauthorized**

`"@WithMockUser|JwtAuthenticationFilter|addFilters = true|unauthorized|isUnauthorized|status\(\)\.isUnauthorized" in *.java (src\test\java)`

<details>
<summary>16 matches</summary>

```
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\integration\AuthControllerTest.java:99:                .andExpect(status().isUnauthorized())
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\slice\TaskControllerTest.java:11:import com.taskflow.security.JwtAuthenticationFilter;
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\slice\TaskControllerTest.java:52: * Tropiezo típico: el slice ESCANEA los Filter @Component, y JwtAuthenticationFilter arrastra
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\slice\TaskControllerTest.java:54: * @MockitoBean JwtAuthenticationFilter (se mockea el filtro para que el slice no cargue sus dependencias).
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\slice\TaskControllerTest.java:76:    private JwtAuthenticationFilter jwtAuthenticationFilter;
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\slice\ProjectSummaryControllerTest.java:7:import com.taskflow.security.JwtAuthenticationFilter;
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\slice\ProjectSummaryControllerTest.java:36:    private JwtAuthenticationFilter jwtAuthenticationFilter;
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\slice\ProjectSummaryEndpointTest.java:7:import com.taskflow.security.JwtAuthenticationFilter;
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\slice\ProjectSummaryEndpointTest.java:35:    private JwtAuthenticationFilter jwtAuthenticationFilter;
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\slice\ProjectControllerTest.java:9:import com.taskflow.security.JwtAuthenticationFilter;
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\slice\ProjectControllerTest.java:44: * así que aquí se inyecta el principal directo en el request con .principal(...). (@WithMockUser sería
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\slice\ProjectControllerTest.java:59:    private JwtAuthenticationFilter jwtAuthenticationFilter;
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\integration\SecurityRulesTest.java:24: * @WithMockUser porque brincaría el filtro JWT, justo la pieza que se quiere probar.
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\integration\SecurityRulesTest.java:59:                .andExpect(status().isUnauthorized());
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\integration\SecurityRulesTest.java:103:                .andExpect(status().isUnauthorized());

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>14s</sub>

### `glob`

**src/main/java/com/taskflow/security/\*\*/\*.java**

`"src/main/java/com/taskflow/security/**/*.java"`

```
.\src\main\java\com\taskflow\security\ProjectSecurity.java
.\src\main\java\com\taskflow\security\JwtService.java
.\src\main\java\com\taskflow\security\JwtAuthenticationFilter.java

[cost: 1% used · $0.30 left]
```


---

<sub>14s</sub>

### `glob`

**src/main/java/com/taskflow/\*\*/\*Security\*.java**

`"src/main/java/com/taskflow/**/*Security*.java"`

```
.\src\main\java\com\taskflow\security\ProjectSecurity.java
.\src\main\java\com\taskflow\config\SecurityConfig.java

[cost: 1% used · $0.30 left]
```


---

<sub>14s</sub>

### `glob`

**src/test/java/com/taskflow/slice/\*.java**

`"src/test/java/com/taskflow/slice/*.java"`

<details>
<summary>6 matches</summary>

```
.\src\test\java\com\taskflow\slice\TaskRepositoryTest.java
.\src\test\java\com\taskflow\slice\TaskControllerTest.java
.\src\test\java\com\taskflow\slice\ProjectSummaryEndpointTest.java
.\src\test\java\com\taskflow\slice\ProjectSummaryControllerTest.java
.\src\test\java\com\taskflow\slice\ProjectControllerTest.java

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>17s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\src\\main\\java\\com\\taskflow\\config\\SecurityConfig.java.**

`C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\config\SecurityConfig.java`

<details>
<summary>165 lines</summary>

```
package com.taskflow.config;

import com.taskflow.security.JwtAuthenticationFilter;
import jakarta.servlet.DispatcherType;
import java.util.List;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * SecurityConfig — la configuración de seguridad de la API. Reemplaza CADA default de
 * spring-boot-starter-security:
 *   - la SecurityFilterChain por defecto -> nuestra chain con lambda DSL (moderna: el
 *     WebSecurityConfigurerAdapter MURIÓ en Spring Security 6, los tutoriales viejos no compilan);
 *   - el usuario en memoria -> la tabla users (vía JpaUserDetailsService);
 *   - Basic Auth -> JWT stateless (nuestro JwtAuthenticationFilter).
 *
 * @EnableMethodSecurity habilita @PreAuthorize (la regla de owner en el DELETE de proyectos).
 * Decisión de diseño: reglas por URL para lo GRUESO (aquí) + UN @PreAuthorize para lo DATA-DRIVEN.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    /**
     * La SecurityFilterChain. ORDEN de los matchers: de lo específico a lo general, y
     * anyRequest().authenticated() SIEMPRE al final (declararlo antes de un permitAll ->
     * IllegalStateException y la app NI ARRANCA).
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                // CSRF deshabilitado: protege apps con SESIÓN/cookies (un atacante forja requests que
                // viajan con tu cookie). Con token en header no hay cookie que forjar. En una app
                // server-side con sesión NO se deshabilita.
                .csrf(csrf -> csrf.disable())
                // CORS ANTES que todo lo demas: sin esto, un frontend servido en otro origen
                // (localhost:5173, :3000, :4200...) ni siquiera llega. El navegador manda primero
                // un OPTIONS de preflight, ese OPTIONS no lleva token, cae en
                // anyRequest().authenticated() -> 401, y el navegador cancela la peticion real.
                // El sintoma que ve quien programa el front es un error de CORS que no menciona
                // autenticacion por ningun lado. Con .cors(), Spring Security atiende el preflight
                // ANTES de la cadena de autenticacion.
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .authorizeHttpRequests(auth -> auth
                        // ERROR primero, y no es un detalle: cuando Spring no encuentra un handler
                        // responde 404 y REENVIA a /error. Ese reenvio vuelve a pasar por esta cadena,
                        // /error no estaba permitido, y el resultado era un 401 "No autenticado" para
                        // CUALQUIER ruta mal escrita. Quien se equivocaba en una letra de la URL se
                        // ponia a arreglar su login, que no era el problema. Permitiendo el dispatch
                        // de ERROR, el codigo real (404) llega intacto al cliente.
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        // La UI estática (index.html, register.html,
                        // projects.html, project.html, help.html y sus css/js), que vive
                        // en src/main/resources/static/. Sin esta línea, anyRequest()
                        // .authenticated() devuelve 401 hasta para "/" y el navegador no
                        // llega ni a pintar el login: la UI no se puede servir desde aquí.
                        // Solo GET, y solo la raíz o rutas con extensión — el API no usa
                        // extensiones, así que no hay forma de que choquen.
                        .requestMatchers(HttpMethod.GET,
                                "/", "/*.html", "/css/**", "/js/**", "/favicon.ico").permitAll()
                        // Público: login/registro y las herramientas de doc/consola.
                        .requestMatchers("/auth/**").permitAll()
                        // /info: metadatos del servicio (nombre + versión) — PÚBLICO para el smoke
                        // test de un despliegue (curl http://<host>:8080/info). Sin esta línea
                        // heredaría anyRequest().authenticated() -> 401 sin token, y el smoke test
                        // no podría distinguir "no desplegado" de "desplegado y pidiendo login".
                        .requestMatchers("/info").permitAll()
                        .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
                        .requestMatchers("/h2-console/**").permitAll()
                        // Todo lo demás exige autenticación (sin token -> 401).
                        .anyRequest().authenticated())
                // Stateless: el servidor no guarda sesión; cada request se autoexplica con su token.
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                // Sin este entry point, el anónimo recibiría 403; lo forzamos a 401 JSON (la
                // distinción 401 vs 403 depende de esto).
                .exceptionHandling(eh -> eh
                        .authenticationEntryPoint(restAuthenticationEntryPoint())
                        .accessDeniedHandler(restAccessDeniedHandler()))
                // La consola H2 se pinta en un <frame>: permitir same-origin para que no salga en blanco.
                .headers(h -> h.frameOptions(f -> f.sameOrigin()))
                // Nuestro filtro JWT ANTES del de user/password: si hay Bearer válido, ya deja autenticado.
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }

    /**
     * CORS para frontends servidos en otro origen. Origen abierto A PROPOSITO: cada frontend corre en
     * su propio puerto (Vite 5173, CRA 3000, Angular 4200...) y mantener una lista de orígenes
     * sería pelearse con ella a cada cambio.
     *
     * allowCredentials queda en FALSE, y por eso "*" es admisible: el token viaja en la cabecera
     * Authorization, no en una cookie. Si algun dia se pasara a cookies, "*" dejaria de estar
     * permitido por la propia especificacion y habria que enumerar los origenes.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration cfg = new CorsConfiguration();
        cfg.setAllowedOriginPatterns(List.of("*"));
        cfg.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        cfg.setAllowedHeaders(List.of("*"));
        cfg.setAllowCredentials(false);
        cfg.setMaxAge(3600L);   // el navegador cachea el preflight una hora
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", cfg);
        return source;
    }

    /** BCrypt: salt automático + factor de costo. El mismo password da hashes DISTINTOS -> matches(). */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * AuthenticationManager: Spring lo arma a partir de los
     * beans presentes (nuestro UserDetailsService + PasswordEncoder) en un DaoAuthenticationProvider.
     * Lo usa AuthService.login para verificar credenciales.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    /**
     * Entry point: responde 401 JSON cuando un request SIN autenticación toca un endpoint
     * protegido. "No sé quién eres" -> 401 (autenticación), distinto del 403 (autorización).
     */
    @Bean
    public AuthenticationEntryPoint restAuthenticationEntryPoint() {
        return (request, response, authException) -> {
            response.setStatus(HttpStatus.UNAUTHORIZED.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write("{\"status\":401,\"message\":\"No autenticado: falta un token válido.\"}");
        };
    }

    /**
     * Access denied handler: 403 JSON cuando un usuario AUTENTICADO no tiene permiso
     * (la regla @PreAuthorize del owner al borrar un proyecto ajeno). Distinto del 401.
     */
    @Bean
    public AccessDeniedHandler restAccessDeniedHandler() {
        return (request, response, ex) -> {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write("{\"status\":403,\"message\":\"Sin permiso para esta operación.\"}");
        };
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>17s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\src\\main\\java\\com\\taskflow\\security\\JwtAuthenticationFilter.java.**

`C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\security\JwtAuthenticationFilter.java`

<details>
<summary>76 lines</summary>

```
package com.taskflow.security;

import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;

import java.io.IOException;

/**
 * JwtAuthenticationFilter — la LÓGICA CENTRAL de la autenticación JWT. Corre UNA vez por request
 * (OncePerRequestFilter) ANTES del UsernamePasswordAuthenticationFilter: si el request trae un
 * "Bearer <token>" válido, autentica al usuario en el SecurityContext para que el resto de la cadena
 * (autorización por URL y @PreAuthorize) lo vea.
 *
 * Contraste clave: este filtro corre ANTES del DispatcherServlet, así que el
 * @ControllerAdvice (GlobalExceptionHandler) NO ve las excepciones que aquí se lancen. Por eso un token
 * corrupto se atrapa AQUÍ con try/catch y se responde 401 a mano — si no, el parser lanzaría y el
 * usuario vería un 500 en vez del 401 que corresponde.
 */
@Component
public class JwtAuthenticationFilter extends org.springframework.web.filter.OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;

    public JwtAuthenticationFilter(JwtService jwtService, UserDetailsService userDetailsService) {
        this.jwtService = jwtService;
        this.userDetailsService = userDetailsService;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        final String header = request.getHeader(HttpHeaders.AUTHORIZATION);

        // 1) Sin header o sin prefijo "Bearer ": request ANÓNIMO. Se deja pasar (chain.doFilter) y que
        //    la cadena decida (los endpoints públicos como /auth/** siguen; los protegidos darán 401).
        //    OJO: si aquí hiciéramos substring sin este guard, un /auth/register sin token daría NPE->500.
        if (header == null || !header.startsWith("Bearer ")) {
            chain.doFilter(request, response);
            return;
        }

        final String token = header.substring(7);   // quita "Bearer "
        try {
            // 2) Extraer el username del token (VERIFICA la firma; si está corrupto/expirado, lanza).
            final String username = jwtService.extractUsername(token);

            // 3) Si hay username y aún no hay autenticación en el contexto, cargar el UserDetails de la BD.
            if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);

                // 4) Si el token es válido para ese usuario, construir la Authentication CON sus
                //    authorities (los roles) y colocarla en el SecurityContext.
                if (jwtService.isTokenValid(token, userDetails)) {
                    UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                            userDetails, null, userDetails.getAuthorities());
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (JwtException | UsernameNotFoundException e) {
            // OJO: el advice NO ve esto (corremos antes del DispatcherServlet).
            // Respondemos 401 JSON aquí mismo y CORTAMOS la cadena (no llamamos chain.doFilter).
            SecurityContextHolder.clearContext();
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType(MediaType.APPLICATION_JSON_VALUE);
            response.getWriter().write("{\"status\":401,\"message\":\"Token inválido o expirado.\"}");
            return;
        }

        // 5) Continuar la cadena (autenticado o no: los endpoints públicos no exigen token).
        chain.doFilter(request, response);
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>17s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\src\\test\\java\\com\\taskflow\\integration\\SecurityRulesTest.java.**

`C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\integration\SecurityRulesTest.java`

<details>
<summary>95 lines</summary>

```
package com.taskflow.integration;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * SecurityRulesTest — INTEGRACIÓN: la seguridad se prueba DONDE VIVE (decisión de diseño: el
 * slice NO prueba seguridad — la prueba el contexto completo con token real). Patrón: TOKEN
 * REAL en el setup (login vía MockMvc contra los usuarios semilla) con el helper tokenDe. NO se usa
 * @WithMockUser porque brincaría el filtro JWT, justo la pieza que se quiere probar.
 *
 * Cierra la tabla 401 vs 403 con evidencia (sin token 401; con token 200; luis no-owner 403; owner/admin
 * 204), más un parametrizado de rutas protegidas sin token.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class SecurityRulesTest {

    @Autowired
    private MockMvc mockMvc;

    /** Helper: login real contra un usuario semilla; devuelve su JWT. */
    private String tokenDe(String username, String password) throws Exception {
        String body = """
                { "username": "%s", "password": "%s" }
                """.formatted(username, password);
        String json = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(json, "$.token");
    }

    /**
     * Rutas protegidas SIN token -> 401, en un solo parametrizado. Cada ruta
     * es un test independiente en el reporte; añadir una ruta protegida = añadir un string, no un método.
     */
    @ParameterizedTest(name = "GET {0} sin token → 401")
    @ValueSource(strings = {"/projects", "/tasks", "/projects/1/tasks"})
    void rutaProtegida_sinToken_devuelve401(String ruta) throws Exception {
        mockMvc.perform(get(ruta))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getProjects_conTokenDeAna_devuelve200() throws Exception {
        String token = tokenDe("ana", "ana123");
        mockMvc.perform(get("/projects").header("Authorization", "Bearer " + token))
                .andExpect(status().isOk());
    }

    @Test
    void deleteProject_comoLuisNoOwner_devuelve403() throws Exception {
        // luis (USER) no es owner del proyecto 1 (es de ana) ni ADMIN -> 403 (NO 401: la API sabe quién es).
        String token = tokenDe("luis", "luis123");
        mockMvc.perform(delete("/projects/1").header("Authorization", "Bearer " + token))
                .andExpect(status().isForbidden());
    }

    @Test
    void deleteProject_comoAnaOwner_devuelve204() throws Exception {
        String token = tokenDe("ana", "ana123");
        mockMvc.perform(delete("/projects/1").header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
    }

    @Test
    void deleteProject_comoAdmin_devuelve204() throws Exception {
        String token = tokenDe("admin", "admin123");
        mockMvc.perform(delete("/projects/1").header("Authorization", "Bearer " + token))
                .andExpect(status().isNoContent());
    }

    /**
     * Token MANIPULADO: se altera un carácter de la firma. El parser lanza DENTRO del filtro
     * JWT; el try/catch del filtro responde 401 (no 500).
     */
    @Test
    void getProjects_conTokenManipulado_devuelve401() throws Exception {
        String token = tokenDe("ana", "ana123");
        String[] parts = token.split("\\.");
        char[] firma = parts[2].toCharArray();
        firma[0] = (firma[0] == 'A') ? 'B' : 'A';
        String manipulado = parts[0] + "." + parts[1] + "." + new String(firma);
        mockMvc.perform(get("/projects").header("Authorization", "Bearer " + manipulado))
                .andExpect(status().isUnauthorized());
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>17s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\src\\test\\java\\com\\taskflow\\slice\\ProjectControllerTest.java.**

`C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\slice\ProjectControllerTest.java`

<details>
<summary>122 lines</summary>

```
package com.taskflow.slice;

import com.taskflow.controller.ProjectController;
import com.taskflow.exception.TaskValidationException;
import com.taskflow.model.Priority;
import com.taskflow.model.Project;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.security.JwtAuthenticationFilter;
import com.taskflow.service.ProjectService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.Optional;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.matchesPattern;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * ProjectControllerTest — SLICE web. MISMO tratamiento que TaskControllerTest:
 * @WebMvcTest + @MockitoBean del service + addFilters=false + @MockitoBean del filtro JWT.
 *
 * La seguridad (owner/ADMIN en el DELETE, 401/403) NO se prueba aquí: vive en integration/SecurityRulesTest
 * con token real. En el slice solo se verifica el CONTRATO web (200/201/400/404 + JSON).
 *
 * Nota del principal: createProject lee el username del Authentication; con
 * addFilters=false NO corre el filtro de seguridad que normalmente puebla request.getUserPrincipal(),
 * así que aquí se inyecta el principal directo en el request con .principal(...). (@WithMockUser sería
 * la alternativa cuando se quiere method security en el slice; aquí se elige addFilters=false y la
 * seguridad se deja a integration/.)
 */
@WebMvcTest(ProjectController.class)
@AutoConfigureMockMvc(addFilters = false)
class ProjectControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private ProjectService projectService;

    @MockitoBean
    private JwtAuthenticationFilter jwtAuthenticationFilter;

    // ==================== GET ====================

    @Test
    void getProjects_retorna200YLista() throws Exception {
        when(projectService.listar()).thenReturn(List.of(
                new Project(1L, "Plataforma", "d", 1L, null),
                new Project(2L, "App Móvil", "d", 2L, null),
                new Project(3L, "Legacy", "d", 1L, null)));

        mockMvc.perform(get("/projects"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(3));
    }

    @Test
    void getProject_inexistente_retorna404() throws Exception {
        when(projectService.buscarPorId(999L)).thenReturn(Optional.empty());

        mockMvc.perform(get("/projects/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void getTareasDeProyecto_conTareas_retorna200() throws Exception {
        when(projectService.buscarPorId(1L)).thenReturn(Optional.of(new Project(1L, "P", "d", 1L, null)));
        when(projectService.tareasDe(1L)).thenReturn(List.of(
                tarea(1L, "T-1"), tarea(2L, "T-2")));

        mockMvc.perform(get("/projects/1/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    // ==================== Escritura ====================

    @Test
    void postProject_valido_devuelve201ConLocation() throws Exception {
        // authentication.getName() = "ana" (lo pone .principal(...)). El service resuelve el ownerId.
        Authentication ana = new UsernamePasswordAuthenticationToken("ana", null, List.of());
        when(projectService.crear(any(), eq("ana")))
                .thenReturn(new Project(5L, "Nuevo proyecto de prueba", "Creado desde el test", 1L, null));

        String body = """
                {
                  "name": "Nuevo proyecto de prueba",
                  "description": "Creado desde el test"
                }
                """;

        mockMvc.perform(post("/projects")
                        .principal(ana)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern(".*/projects/\\d+")))
                .andExpect(jsonPath("$.name").value("Nuevo proyecto de prueba"))
                .andExpect(jsonPath("$.ownerId").value(1));
    }

    @Test
    void postProject_nombreEnBlanco_devuelve400ConDetalleDeCampo() throws Exception {
        // @Valid falla ANTES del cuerpo del controller: el detalle por campo del advice menciona "name".
        String body = """
                { "name": "", "description": "sin nombre" }
                """;

        mockMvc.perform(post("/projects")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors[0]").value(containsString("name")));
    }

    private Task tarea(Long id, String title) {
        try {
            return new Task(id, title, "desc", TaskStatus.TODO, Priority.MED, 1L, 1L, null);
        } catch (TaskValidationException e) {
            throw new IllegalStateException("dato de prueba inválido", e);
        }
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>17s</sub>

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

<sub>24s</sub>

### `glob`

**src/main/resources/\*test\***

`"src/main/resources/*test*"`

```
.\src\main\resources\application-test.yml

[cost: 1% used · $0.30 left]
```


---

<sub>23s</sub>

### `glob`

**src/test/resources/\*\*/\***

`"src/test/resources/**/*"`

```
.\src\test\resources\sql\escenario-tareas.sql

[cost: 1% used · $0.30 left]
```


---

<sub>23s</sub>

### `rg`

**ActiveProfiles\\("test"\\)|DataSeeder|ana123|CREATE TABLE**

`"ActiveProfiles\("test"\)|DataSeeder|ana123|CREATE TABLE" in *.java (src\test)`

<details>
<summary>12 matches</summary>

```
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\slice\TaskRepositoryTest.java:26: * datasource), Hibernate y TestEntityManager. NO carga el DataSeeder ni los @Service: la BD empieza
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\integration\FlujoCompletoE2ETest.java:30:@ActiveProfiles("test")
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\integration\TaskflowApiApplicationTests.java:11: * @ActiveProfiles("test"): H2 EN MEMORIA del perfil test — NO escribe en data/taskflow.mv.db.
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\integration\TaskflowApiApplicationTests.java:14:@ActiveProfiles("test")
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\integration\SecurityRulesTest.java:31:@ActiveProfiles("test")
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\integration\SecurityRulesTest.java:64:        String token = tokenDe("ana", "ana123");
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\integration\SecurityRulesTest.java:79:        String token = tokenDe("ana", "ana123");
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\integration\SecurityRulesTest.java:97:        String token = tokenDe("ana", "ana123");
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\integration\AuthControllerTest.java:27:@ActiveProfiles("test")
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\integration\AuthControllerTest.java:80:                { "username": "ana", "password": "ana123" }
C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\integration\InfoControllerTest.java:28:@ActiveProfiles("test")

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>24s</sub>

### `rg`

**class DataSeeder|@Profile|summary**

`"class DataSeeder|@Profile|summary" in *.java (src\main\java)`

<details>
<summary>27 matches</summary>

```
[grep content: 22 matches across 5 file(s) under C:/Users/vicen/taskflow-copilot-vicenhr/src/main/java/com/taskflow; delimited groups]

controller/TaskController.java (8 match(es)):
  58:     @Operation(summary = "Lista tareas",
  76:     @Operation(summary = "Lista las tareas vencidas",
  84:     @Operation(summary = "Lista las tareas sin responsable",
  92:     @Operation(summary = "Obtiene una tarea por id",
  106:     @Operation(summary = "Crea una tarea dentro de un proyecto",
  123:     @Operation(summary = "Reemplaza una tarea por completo",
  134:     @Operation(summary = "Borra una tarea",
  146:     @Operation(summary = "Cambia el estado de una tarea",

controller/ProjectController.java (9 match(es)):
  51:     @Operation(summary = "Lista todos los proyectos",
  61:     @Operation(summary = "Obtiene un proyecto por id",
  70:     /** GET /projects/{id}/summary — resumen de tareas; 404 uniforme si no existe el proyecto. */
  71:     @Operation(summary = "Resume las tareas de un proyecto",
  73:     @GetMapping("/projects/{id}/summary")
  85:     @Operation(summary = "Lista las tareas de un proyecto",
  105:     @Operation(summary = "Crea un proyecto",
  119:     @Operation(summary = "Reemplaza un proyecto",
  137:     @Operation(summary = "Borra un proyecto y sus tareas",

config/DataSeeder.java:43: public class DataSeeder implements CommandLineRunner {

controller/InfoController.java:36:     @Operation(summary = "Nombre y versión del servicio",

controller/AuthController.java (3 match(es)):
  45:     @Operation(summary = "Registra un usuario",
  55:     @Operation(summary = "Autentica y devuelve un JWT",
  66:     @Operation(summary = "Datos del usuario autenticado",

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>28s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\src\\main\\resources\\application-test.yml.**

`C:\Users\vicen\taskflow-copilot-vicenhr\src\main\resources\application-test.yml`

<details>
<summary>26 lines</summary>

```
# application-test.yml — perfil 'test' (se activa con @ActiveProfiles("test")).
#
# Regla: los tests NO tocan los datos reales. El runtime usa H2 en ARCHIVO
# (data/taskflow.mv.db); los @SpringBootTest usan H2 en MEMORIA, efímera y con esquema fresco, así
# NADA se escribe en el archivo.
#
# ${random.uuid} en el nombre de la BD: cada contexto de Spring (el de los MockMvc y el de contextLoads
# se cachean por separado) recibe una BD en memoria DISTINTA -> no se contaminan entre sí. DB_CLOSE_DELAY=-1
# mantiene viva la BD mientras el contexto exista (aunque el pool cierre conexiones).
#
# NOTA: @DataJpaTest NO usa este perfil — trae su propia BD embebida (auto-reemplazo del datasource).
# Este perfil es para la suite @SpringBootTest (los tests de integration/: MockMvc + contextLoads).
spring:
  datasource:
    url: jdbc:h2:mem:taskflow-test-${random.uuid};DB_CLOSE_DELAY=-1
    username: sa
    password: ""
  jpa:
    hibernate:
      ddl-auto: create-drop   # crea el esquema al arrancar el contexto, lo BORRA al pararlo (efímero)
    show-sql: false           # el log de los tests no se ahoga en SQL
    open-in-view: false
  h2:
    console:
      enabled: false


[cost: 2% used · $0.30 left]
```

</details>


---

<sub>29s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\src\\main\\java\\com\\taskflow\\config\\DataSeeder.java.**

`C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\config\DataSeeder.java`

<details>
<summary>117 lines</summary>

```
package com.taskflow.config;

import com.taskflow.exception.TaskValidationException;
import com.taskflow.model.Priority;
import com.taskflow.model.Project;
import com.taskflow.model.Role;
import com.taskflow.model.Task;
import com.taskflow.model.TaskStatus;
import com.taskflow.model.User;
import com.taskflow.repository.ProjectRepository;
import com.taskflow.repository.TaskRepository;
import com.taskflow.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.LocalDate;

/**
 * DataSeeder — la semilla del proyecto. Escribe en la BD (H2 archivo en runtime) a través de los
 * repositorios JPA, condicionada a count()==0 (con ddl-auto=update los datos SOBREVIVEN al reinicio;
 * sembrar en cada arranque duplicaría todo).
 *
 * Los usuarios llevan passwordHash. Decisión de diseño:
 * sembrar con el PasswordEncoder INYECTADO (no data.sql con hashes a mano) — hashes siempre válidos y
 * el código DOCUMENTA los passwords de prueba. El mismo password produce hashes DISTINTOS cada vez
 * (salt) -> se verifica con matches(), jamás comparando strings.
 *
 * Usuarios semilla (los usan los tests y la colección de Postman):
 *   ana   / ana123   / USER  (id 1) — owner del proyecto 1
 *   luis  / luis123  / USER  (id 2) — owner del proyecto 2 (App Movil), NO del 1 -> por eso es el
 *                                    protagonista del 403: borrar el proyecto 1, que es de ana
 *   admin / admin123 / ADMIN (id 3) — puede borrar cualquier proyecto
 * El proyecto 1 tiene ownerId = ana (id 1), la base de la regla "solo owner o ADMIN borra el proyecto".
 *
 * IMPORTANTE al cambiar una entidad (p.ej. añadir a User una columna como password_hash): con ddl-auto=update, borra
 * data/*.mv.db y deja que este seeder resiembre — si no, la columna vieja no cuadra.
 *
 * IDs por orden de inserción en BD fresca: users ana(1)/luis(2)/admin(3); projects 1..3; tasks 1..9.
 * El ORDEN users -> projects -> tasks lo OBLIGA la FK task.project_id.
 */
@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final ProjectRepository projectRepository;
    private final TaskRepository taskRepository;
    private final PasswordEncoder passwordEncoder;   // para hashear los passwords semilla

    public DataSeeder(UserRepository userRepository, ProjectRepository projectRepository,
                      TaskRepository taskRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.projectRepository = projectRepository;
        this.taskRepository = taskRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (taskRepository.count() > 0) {
            return;   // ya hay datos (arranque posterior con ddl-auto=update): no re-sembrar
        }
        try {
            sembrarUsuarios();
            sembrarProyectos();
            sembrarTareas();
        } catch (TaskValidationException e) {
            // La semilla es válida por construcción: si falla, es un error de programación, no de negocio.
            throw new IllegalStateException("La semilla inicial no pudo construirse: " + e.getMessage(), e);
        }
    }

    /**
     * 3 usuarios semilla con passwordHash (BCrypt vía el encoder inyectado): ana (id 1, USER, owner
     * del proyecto 1), luis (id 2, USER), admin (id 3, ADMIN). En H2 se ve la columna password_hash
     * con prefijo $2a$.
     */
    private void sembrarUsuarios() {
        userRepository.save(new User(null, "ana", passwordEncoder.encode("ana123"),
                "ana@taskflow.dev", Role.USER));      // -> id 1, owner del proyecto 1
        userRepository.save(new User(null, "luis", passwordEncoder.encode("luis123"),
                "luis@taskflow.dev", Role.USER));     // -> id 2, protagonista del 403
        userRepository.save(new User(null, "admin", passwordEncoder.encode("admin123"),
                "admin@taskflow.dev", Role.ADMIN));   // -> id 3, borra cualquier proyecto
    }

    /** 3 proyectos (ids 1..3). El proyecto 1 pertenece a ana (id 1); el 3 se queda SIN tareas. */
    private void sembrarProyectos() {
        projectRepository.save(new Project(null, "Plataforma TaskFlow",
                "El backend REST de TaskFlow", 1L, LocalDate.now().minusDays(30)));    // -> id 1, owner ana
        projectRepository.save(new Project(null, "App Móvil",
                "Cliente móvil que consume la API", 2L, LocalDate.now().minusDays(20))); // -> id 2, owner luis
        projectRepository.save(new Project(null, "Migración Legacy",
                "Aún sin tareas cargadas", 1L, LocalDate.now().minusDays(5)));           // -> id 3, sin tareas
    }

    /**
     * 9 tareas por el CONSTRUCTOR de rehidratación (id = null -> la BD lo asigna). El orden de
     * inserción fija los ids 1..9. Reparto: proyecto 1 = tareas 1..5; proyecto 2 = tareas 6..9;
     * proyecto 3 = 0. Fechas RELATIVAS a hoy. La tarea 7 es la única VENCIDA; la 6 es la única sin
     * responsable elegible para el 422; DONE = tareas 2 y 8.
     */
    private void sembrarTareas() throws TaskValidationException {
        // --- Proyecto 1: Plataforma TaskFlow (tareas 1..5) ---
        taskRepository.save(new Task(null, "Diseñar esquema de BD", "Tablas projects/tasks/users",
                TaskStatus.TODO, Priority.HIGH, 1L, 1L, LocalDate.now().plusDays(5)));           // id 1
        taskRepository.save(new Task(null, "Configurar Spring Boot", "Initializr + starter-web",
                TaskStatus.DONE, Priority.MED, 1L, 1L, LocalDate.now().minusDays(2)));           // id 2 (DONE)
        taskRepository.save(new Task(null, "Endpoint de login", "POST /auth/login con JWT",
                TaskStatus.IN_PROGRESS, Priority.HIGH, 1L, 2L, LocalDate.now().plusDays(3)));    // id 3
        taskRepository.save(new Task(null, "Escribir tests MockMvc", "Capa web con @SpringBootTest",
                TaskStatus.TODO, Priority.MED, 1L, null, LocalDate.now().plusDays(7)));          // id 4 (SIN assignee)
        taskRepository.save(new Task(null, "Optimizar consultas de la API", "Índices y paginación",
                TaskStatus.TODO, Priority.LOW, 1L, 1L, null));                                   // id 5

        // --- Proyecto 2: App Móvil (tareas 6..9) ---
        taskRepository.save(new Task(null, "Publicar en la tienda", "Alta en App Store / Play",
                TaskStatus.TODO, Priority.HIGH, 2L, null, LocalDate.now().plusDays(10)));        // id 6 (SIN assignee -> 422)
        taskRepository.save(new Task(null, "Corregir bug de fechas", "Zona horaria en el cliente",
                TaskStatus.IN_PROGRESS, Priority.LOW, 2L, 2L, LocalDate.now().minusDays(1)));    // id 7 (VENCIDA)
        taskRepository.save(new Task(null, "Integrar pasarela de pago", "Checkout con Stripe",
                TaskStatus.DONE, Priority.HIGH, 2L, 1L, LocalDate.now().minusDays(5)));          // id 8 (DONE)
        taskRepository.save(new Task(null, "Documentar la API con Swagger", "OpenAPI 3",
                TaskStatus.IN_PROGRESS, Priority.MED, 2L, 2L, null));                            // id 9
    }
}


[cost: 2% used · $0.30 left]
```

</details>


---

<sub>29s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\src\\test\\java\\com\\taskflow\\integration\\FlujoCompletoE2ETest.java.**

`C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\integration\FlujoCompletoE2ETest.java`

<details>
<summary>103 lines</summary>

```
package com.taskflow.integration;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * FlujoCompletoE2ETest — el test de INTEGRACIÓN de verdad. @SpringBootTest levanta TODO el contexto
 * (JPA, seguridad, seeder, advice) y automatiza PARA SIEMPRE el recorrido completo de un usuario:
 * un solo test-viaje que prueba seguridad + advice + JPA + dominio JUNTOS, UNA vez. Esto es lo que el
 * slice ya NO necesita repetir (cada capa se prueba donde es barata; el flujo entero, una vez).
 *
 * Disciplina que en CI es ley: el test CREA SUS PROPIOS DATOS (register de un usuario nuevo)
 * — no depende de la semilla. Corre sobre H2 en memoria (perfil test); @Transactional -> rollback.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class FlujoCompletoE2ETest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void viajeCompleto_registerLoginCrearCompletarYVerificar() throws Exception {
        // 1) REGISTER — usuario propio nuevo (nada de semilla). La respuesta trae su id -> será el assignee.
        String registerBody = """
                {
                  "username": "e2e_maria",
                  "email": "e2e_maria@taskflow.dev",
                  "password": "maria123"
                }
                """;
        String registerJson = mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(registerBody))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        int usuarioId = JsonPath.read(registerJson, "$.id");

        // 2) LOGIN — extraer el token del JSON.
        String loginJson = mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "username": "e2e_maria", "password": "maria123" }
                                """))
                .andExpect(status().isOk())
                .andReturn().getResponse().getContentAsString();
        String token = JsonPath.read(loginJson, "$.token");
        String bearer = "Bearer " + token;

        // 3) CREAR PROYECTO (con Bearer) -> extraer su id.
        String proyectoJson = mockMvc.perform(post("/projects")
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                { "name": "Proyecto E2E", "description": "Viaje completo" }
                                """))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        int proyectoId = JsonPath.read(proyectoJson, "$.id");

        // 4) CREAR TAREA bajo el proyecto, asignada al usuario que devolvió register -> extraer su id.
        String tareaBody = """
                {
                  "title": "Preparar el release",
                  "description": "El primero end-to-end",
                  "priority": "HIGH",
                  "assigneeId": %d,
                  "dueDate": "2099-12-31"
                }
                """.formatted(usuarioId);
        String tareaJson = mockMvc.perform(post("/projects/" + proyectoId + "/tasks")
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(tareaBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("TODO"))
                .andReturn().getResponse().getContentAsString();
        int tareaId = JsonPath.read(tareaJson, "$.id");

        // 5) PATCH a DONE (con assignee presente, la regla lo permite).
        mockMvc.perform(patch("/tasks/" + tareaId + "/status")
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{ \"status\": \"DONE\" }"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"));

        // 6) VERIFICAR: las tareas del proyecto muestran la tarea en DONE.
        mockMvc.perform(get("/projects/" + proyectoId + "/tasks").header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].status").value("DONE"));

        // 7) Bonus barato: GET /tasks (ejercita listar() -> POR_URGENCIA) responde 200 con el token.
        mockMvc.perform(get("/tasks").header("Authorization", bearer))
                .andExpect(status().isOk());
    }
}


[cost: 2% used · $0.30 left]
```

</details>


---

<sub>29s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\src\\test\\java\\com\\taskflow\\integration\\AuthControllerTest.java.**

`C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\integration\AuthControllerTest.java (lines 1-120)`

<details>
<summary>89 lines</summary>

```
package com.taskflow.integration;

import com.taskflow.model.User;
import com.taskflow.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.matchesPattern;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * AuthControllerTest — INTEGRACIÓN (register/login sobre el contexto completo). SON integración: tocan
 * seguridad + JPA + advice reales; por eso VIVEN en integration/. @SpringBootTest + MockMvc, perfil
 * test (H2 en memoria), @Transactional.
 */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private UserRepository userRepository;

    @Test
    void register_usuarioNuevo_devuelve201HasheaYNoDevuelvePassword() throws Exception {
        String body = """
                {
                  "username": "carla",
                  "email": "carla@taskflow.dev",
                  "password": "carla123"
                }
                """;

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.username").value("carla"))
                .andExpect(jsonPath("$.role").value("USER"))
                .andExpect(jsonPath("$.passwordHash").doesNotExist());

        User guardado = userRepository.findByUsername("carla").orElseThrow();
        assertThat(guardado.getPasswordHash()).startsWith("$2");
        assertThat(guardado.getPasswordHash()).isNotEqualTo("carla123");
    }

    @Test
    void register_usernameDuplicado_devuelve409() throws Exception {
        String body = """
                {
                  "username": "ana",
                  "email": "otra-ana@taskflow.dev",
                  "password": "otro-pass"
                }
                """;

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void login_credencialesValidas_devuelve200ConToken() throws Exception {
        String body = """
                { "username": "ana", "password": "ana123" }
                """;

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").value(matchesPattern("[^.]+\\.[^.]+\\.[^.]+")));
    }

    @Test
    void login_passwordMalo_devuelve401() throws Exception {
        String body = """
                { "username": "ana", "password": "password-incorrecto" }
                """;

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401));
    }
}


[cost: 2% used · $0.30 left]
```

</details>


---

<sub>36s</sub>

### Copilot

La revisión señala dos casos faltantes de seguridad. Los slices actuales desactivan los filtros, así que los cubriré en una clase de integración nueva con JWT real, sin tocar tests existentes ni código de producción.

---

<sub>37s</sub>

### `apply_patch`

<details>
<summary>Arguments</summary>

```json
"*** Begin Patch\n*** Add File: src/test/java/com/taskflow/integration/ProjectSummarySecurityTest.java\n+package com.taskflow.integration;\n+\n+import com.jayway.jsonpath.JsonPath;\n+import org.junit.jupiter.api.Test;\n+import org.springframework.beans.factory.annotation.Autowired;\n+import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;\n+import org.springframework.boot.test.context.SpringBootTest;\n+import org.springframework.http.MediaType;\n+import org.springframework.test.context.ActiveProfiles;\n+import org.springframework.test.web.servlet.MockMvc;\n+import org.springframework.transaction.annotation.Transactional;\n+\n+import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;\n+import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;\n+import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;\n+import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;\n+\n+@SpringBootTest\n+@AutoConfigureMockMvc\n+@ActiveProfiles(\"test\")\n+@Transactional\n+class ProjectSummarySecurityTest {\n+\n+    @Autowired\n+    private MockMvc mockMvc;\n+\n+    @Test\n+    void getProjectSummary_sinToken_devuelve401() throws Exception {\n+        mockMvc.perform(get(\"/projects/1/summary\"))\n+                .andExpect(status().isUnauthorized())\n+                .andExpect(jsonPath(\"$.status\").value(401));\n+    }\n+\n+    @Test\n+    void getProjectSummary_usuarioAutenticadoNoPropietario_devuelve200() throws Exception {\n+        String token = tokenDe(\"luis\", \"luis123\");\n+\n+        mockMvc.perform(get(\"/projects/1/summary\")\n+                        .header(\"Authorization\", \"Bearer \" + token))\n+                .andExpect(status().isOk())\n+                .andExpect(jsonPath(\"$.projectId\").value(1))\n+                .andExpect(jsonPath(\"$.totalTasks\").value(5))\n+                .andExpect(jsonPath(\"$.byStatus.TODO\").value(3))\n+                .andExpect(jsonPath(\"$.byStatus.IN_PROGRESS\").value(1))\n+                .andExpect(jsonPath(\"$.byStatus.DONE\").value(1))\n+                .andExpect(jsonPath(\"$.overdue\").value(0));\n+    }\n+\n+    private String tokenDe(String username, String password) throws Exception {\n+        String body = \"\"\"\n+                { \"username\": \"%s\", \"password\": \"%s\" }\n+                \"\"\".formatted(username, password);\n+        String json = mockMvc.perform(post(\"/auth/login\")\n+                        .contentType(MediaType.APPLICATION_JSON)\n+                        .content(body))\n+                .andExpect(status().isOk())\n+                .andReturn().getResponse().getContentAsString();\n+        return JsonPath.read(json, \"$.token\");\n+    }\n+}\n*** End Patch\n"
```

</details>

```
Added 1 file(s): C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\integration\ProjectSummarySecurityTest.java

[cost: 2% used · $0.29 left]
```


---

<sub>2m 23s</sub>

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
Output too large to read at once (30.3 KB). Saved to: C:\Users\vicen\AppData\Local\Temp\1796831494564-copilot-tool-output-6348-4de21f85-0957-45ff-bd92-fd9840cd0929.txt
Consider using tools like rg (for searching), head/tail (for viewing start/end), view with view_range (for specific sections), or jq (for JSON) to examine portions of the output.

Preview (first 500 chars):
09:50:39.879 [main] INFO org.springframework.test.context.support.AnnotationConfigContextLoaderUtils -- Could not detect default configuration classes for test class [com.taskflow.integration.AuthControllerTest]: AuthControllerTest does not declare any static, non-private, non-final, nested classes annotated with @Configuration.
09:50:41.018 [main] INFO org.springframework.boot.test.context.SpringBootTestContextBootstrapper -- Found @SpringBootConfiguration com.taskflow.TaskflowApiApplication fo
<shellId: 0 completed with exit code 0>

[cost: 2% used · $0.29 left]
```

</details>


---

<sub>2m 27s</sub>

### Copilot

Añadí los dos casos faltantes en `ProjectSummarySecurityTest`: `getProjectSummary_sinToken_devuelve401` y `getProjectSummary_usuarioAutenticadoNoPropietario_devuelve200`, usando el flujo real de autenticación JWT. `mvn -q test` terminó correctamente.

---

<sub>Generated by [GitHub Copilot CLI](https://github.com/features/copilot/cli)</sub>
