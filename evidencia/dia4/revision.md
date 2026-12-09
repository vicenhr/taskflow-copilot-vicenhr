# Copilot CLI Session

> [!NOTE]
> - **Session ID:** `afadd135-9755-41a8-83b1-a1860a81974e`  
> - **Started:** 9/12/2026, 9:42:13 a.m.  
> - **Duration:** 31s  
> - **Exported:** 9/12/2026, 9:42:44 a.m.  

---

<sub>3s</sub>

### User

Revisa evidencia/dia4/summary.diff contra la especificación specs/summary.md.

---

<sub>5s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\evidencia\\dia4\\summary.diff.**

`C:\Users\vicen\taskflow-copilot-vicenhr\evidencia\dia4\summary.diff`

<details>
<summary>442 lines</summary>

```diff
diff --git a/src/main/java/com/taskflow/controller/ProjectController.java b/src/main/java/com/taskflow/controller/ProjectController.java
index bef609e..6792262 100644
--- a/src/main/java/com/taskflow/controller/ProjectController.java
+++ b/src/main/java/com/taskflow/controller/ProjectController.java
@@ -2,6 +2,7 @@ package com.taskflow.controller;
 
 import com.taskflow.dto.ProjectRequest;
 import com.taskflow.dto.ProjectResponse;
+import com.taskflow.dto.ProjectSummaryResponse;
 import com.taskflow.dto.TaskResponse;
 import com.taskflow.exception.ProjectNotFoundException;
 import com.taskflow.mapper.ProjectMapper;
@@ -66,6 +67,16 @@ public class ProjectController {
         return ProjectMapper.aResponse(proyecto);
     }
 
+    /** GET /projects/{id}/summary — resumen de tareas; 404 uniforme si no existe el proyecto. */
+    @Operation(summary = "Resume las tareas de un proyecto",
+            description = "Devuelve el total, el conteo por estado y las tareas vencidas; 404 si el proyecto no existe.")
+    @GetMapping("/projects/{id}/summary")
+    public ProjectSummaryResponse getProjectSummary(@PathVariable("id") Long id) {
+        Project proyecto = projectService.buscarPorId(id)
+                .orElseThrow(() -> new ProjectNotFoundException(id));
+        return projectService.resumir(proyecto);
+    }
+
     /**
      * GET /projects/{id}/tasks — las tareas de un proyecto como TaskResponse. Distinción clave:
      * proyecto inexistente -> 404 (orElseThrow); proyecto sin tareas -> 200 con []. El filtro
diff --git a/src/main/java/com/taskflow/dto/ProjectSummaryResponse.java b/src/main/java/com/taskflow/dto/ProjectSummaryResponse.java
new file mode 100644
index 0000000..38c95ac
--- /dev/null
+++ b/src/main/java/com/taskflow/dto/ProjectSummaryResponse.java
@@ -0,0 +1,14 @@
+package com.taskflow.dto;
+
+import com.taskflow.model.TaskStatus;
+
+import java.util.Map;
+
+public record ProjectSummaryResponse(
+        Long projectId,
+        String projectName,
+        long totalTasks,
+        Map<TaskStatus, Long> byStatus,
+        long overdue
+) {
+}
diff --git a/src/main/java/com/taskflow/mapper/ProjectMapper.java b/src/main/java/com/taskflow/mapper/ProjectMapper.java
index 38f44a0..d28bf42 100644
--- a/src/main/java/com/taskflow/mapper/ProjectMapper.java
+++ b/src/main/java/com/taskflow/mapper/ProjectMapper.java
@@ -1,7 +1,11 @@
 package com.taskflow.mapper;
 
 import com.taskflow.dto.ProjectResponse;
+import com.taskflow.dto.ProjectSummaryResponse;
 import com.taskflow.model.Project;
+import com.taskflow.model.TaskStatus;
+
+import java.util.Map;
 
 /**
  * ProjectMapper — puente DTO &lt;-&gt; dominio del lado Project. Estático, a mano, sin MapStruct.
@@ -21,4 +25,10 @@ public final class ProjectMapper {
         return new ProjectResponse(p.getId(), p.getName(), p.getDescription(),
                 p.getOwnerId(), p.getCreatedAt());
     }
+
+    /** Conteos calculados por el servicio -> DTO de salida del resumen del proyecto. */
+    public static ProjectSummaryResponse aSummary(Long projectId, String projectName, long totalTasks,
+                                                   Map<TaskStatus, Long> byStatus, long overdue) {
+        return new ProjectSummaryResponse(projectId, projectName, totalTasks, byStatus, overdue);
+    }
 }
diff --git a/src/main/java/com/taskflow/service/ProjectService.java b/src/main/java/com/taskflow/service/ProjectService.java
index b3e9d0f..5757e4f 100644
--- a/src/main/java/com/taskflow/service/ProjectService.java
+++ b/src/main/java/com/taskflow/service/ProjectService.java
@@ -1,9 +1,12 @@
 package com.taskflow.service;
 
 import com.taskflow.dto.ProjectRequest;
+import com.taskflow.dto.ProjectSummaryResponse;
 import com.taskflow.exception.ProjectNotFoundException;
+import com.taskflow.mapper.ProjectMapper;
 import com.taskflow.model.Project;
 import com.taskflow.model.Task;
+import com.taskflow.model.TaskStatus;
 import com.taskflow.model.User;
 import com.taskflow.repository.ProjectRepository;
 import com.taskflow.repository.TaskRepository;
@@ -12,7 +15,9 @@ import org.springframework.security.core.userdetails.UsernameNotFoundException;
 import org.springframework.stereotype.Service;
 
 import java.time.LocalDate;
+import java.util.EnumMap;
 import java.util.List;
+import java.util.Map;
 import java.util.Optional;
 
 /**
@@ -60,6 +65,26 @@ public class ProjectService {
         return taskRepository.findByProjectId(projectId);
     }
 
+    /** Resume las tareas del proyecto, reutilizando la regla de vencimiento de cada tarea. */
+    public ProjectSummaryResponse resumir(Project project) {
+        List<Task> tareas = tareasDe(project.getId());
+        Map<TaskStatus, Long> byStatus = new EnumMap<>(TaskStatus.class);
+        for (TaskStatus status : TaskStatus.values()) {
+            byStatus.put(status, 0L);
+        }
+
+        long overdue = 0;
+        for (Task tarea : tareas) {
+            byStatus.compute(tarea.getStatus(), (status, total) -> total + 1);
+            if (tarea.estaVencida()) {
+                overdue++;
+            }
+        }
+
+        return ProjectMapper.aSummary(
+                project.getId(), project.getName(), tareas.size(), byStatus, overdue);
+    }
+
     /**
      * Crea un proyecto (POST): el request trae name y description; el ownerId NO es una constante
      * — se resuelve del USERNAME AUTENTICADO (el que puso el JWT en el
diff --git a/src/test/java/com/taskflow/slice/ProjectSummaryControllerTest.java b/src/test/java/com/taskflow/slice/ProjectSummaryControllerTest.java
new file mode 100644
index 0000000..c635aac
--- /dev/null
+++ b/src/test/java/com/taskflow/slice/ProjectSummaryControllerTest.java
@@ -0,0 +1,68 @@
+package com.taskflow.slice;
+
+import com.taskflow.controller.ProjectController;
+import com.taskflow.dto.ProjectSummaryResponse;
+import com.taskflow.model.Project;
+import com.taskflow.model.TaskStatus;
+import com.taskflow.security.JwtAuthenticationFilter;
+import com.taskflow.service.ProjectService;
+import org.junit.jupiter.api.Test;
+import org.springframework.beans.factory.annotation.Autowired;
+import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
+import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
+import org.springframework.test.context.bean.override.mockito.MockitoBean;
+import org.springframework.test.web.servlet.MockMvc;
+
+import java.util.EnumMap;
+import java.util.Map;
+import java.util.Optional;
+
+import static org.mockito.Mockito.when;
+import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
+import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
+import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
+
+@WebMvcTest(ProjectController.class)
+@AutoConfigureMockMvc(addFilters = false)
+class ProjectSummaryControllerTest {
+
+    @Autowired
+    private MockMvc mockMvc;
+
+    @MockitoBean
+    private ProjectService projectService;
+
+    @MockitoBean
+    private JwtAuthenticationFilter jwtAuthenticationFilter;
+
+    @Test
+    void getProjectSummary_conResumen_devuelve200YJson() throws Exception {
+        Project project = new Project(2L, "App Móvil", "desc", 1L, null);
+        Map<TaskStatus, Long> byStatus = new EnumMap<>(TaskStatus.class);
+        byStatus.put(TaskStatus.TODO, 1L);
+        byStatus.put(TaskStatus.IN_PROGRESS, 2L);
+        byStatus.put(TaskStatus.DONE, 1L);
+        when(projectService.buscarPorId(2L)).thenReturn(Optional.of(project));
+        when(projectService.resumir(project)).thenReturn(
+                new ProjectSummaryResponse(2L, "App Móvil", 4, byStatus, 1));
+
+        mockMvc.perform(get("/projects/2/summary"))
+                .andExpect(status().isOk())
+                .andExpect(jsonPath("$.projectId").value(2))
+                .andExpect(jsonPath("$.projectName").value("App Móvil"))
+                .andExpect(jsonPath("$.totalTasks").value(4))
+                .andExpect(jsonPath("$.byStatus.TODO").value(1))
+                .andExpect(jsonPath("$.byStatus.IN_PROGRESS").value(2))
+                .andExpect(jsonPath("$.byStatus.DONE").value(1))
+                .andExpect(jsonPath("$.overdue").value(1));
+    }
+
+    @Test
+    void getProjectSummary_proyectoInexistente_devuelve404Uniforme() throws Exception {
+        when(projectService.buscarPorId(99L)).thenReturn(Optional.empty());
+
+        mockMvc.perform(get("/projects/99/summary"))
+                .andExpect(status().isNotFound())
+                .andExpect(jsonPath("$.status").value(404));
+    }
+}
diff --git a/src/test/java/com/taskflow/slice/ProjectSummaryEndpointTest.java b/src/test/java/com/taskflow/slice/ProjectSummaryEndpointTest.java
new file mode 100644
index 0000000..1574ef3
--- /dev/null
+++ b/src/test/java/com/taskflow/slice/ProjectSummaryEndpointTest.java
@@ -0,0 +1,67 @@
+package com.taskflow.slice;
+
+import com.taskflow.controller.ProjectController;
+import com.taskflow.dto.ProjectSummaryResponse;
+import com.taskflow.model.Project;
+import com.taskflow.model.TaskStatus;
+import com.taskflow.security.JwtAuthenticationFilter;
+import com.taskflow.service.ProjectService;
+import org.junit.jupiter.api.Test;
+import org.springframework.beans.factory.annotation.Autowired;
+import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
+import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
+import org.springframework.test.context.bean.override.mockito.MockitoBean;
+import org.springframework.test.web.servlet.MockMvc;
+
+import java.util.EnumMap;
+import java.util.Optional;
+
+import static org.mockito.Mockito.when;
+import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
+import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
+import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
+
+@WebMvcTest(ProjectController.class)
+@AutoConfigureMockMvc(addFilters = false)
+class ProjectSummaryEndpointTest {
+
+    @Autowired
+    private MockMvc mockMvc;
+
+    @MockitoBean
+    private ProjectService projectService;
+
+    @MockitoBean
+    private JwtAuthenticationFilter jwtAuthenticationFilter;
+
+    @Test
+    void getResumen_proyectoExistente_devuelveCadaCampo() throws Exception {
+        Project project = new Project(2L, "App Móvil", "desc", 1L, null);
+        EnumMap<TaskStatus, Long> byStatus = new EnumMap<>(TaskStatus.class);
+        byStatus.put(TaskStatus.TODO, 1L);
+        byStatus.put(TaskStatus.IN_PROGRESS, 2L);
+        byStatus.put(TaskStatus.DONE, 1L);
+        when(projectService.buscarPorId(2L)).thenReturn(Optional.of(project));
+        when(projectService.resumir(project)).thenReturn(
+                new ProjectSummaryResponse(2L, "App Móvil", 4L, byStatus, 1L));
+
+        mockMvc.perform(get("/projects/2/summary"))
+                .andExpect(status().isOk())
+                .andExpect(jsonPath("$.projectId").value(2))
+                .andExpect(jsonPath("$.projectName").value("App Móvil"))
+                .andExpect(jsonPath("$.totalTasks").value(4))
+                .andExpect(jsonPath("$.byStatus.TODO").value(1))
+                .andExpect(jsonPath("$.byStatus.IN_PROGRESS").value(2))
+                .andExpect(jsonPath("$.byStatus.DONE").value(1))
+                .andExpect(jsonPath("$.overdue").value(1));
+    }
+
+    @Test
+    void getResumen_proyectoInexistente_devuelve404() throws Exception {
+        when(projectService.buscarPorId(99L)).thenReturn(Optional.empty());
+
+        mockMvc.perform(get("/projects/99/summary"))
+                .andExpect(status().isNotFound())
+                .andExpect(jsonPath("$.status").value(404));
+    }
+}
diff --git a/src/test/java/com/taskflow/unit/ProjectServiceTest.java b/src/test/java/com/taskflow/unit/ProjectServiceTest.java
new file mode 100644
index 0000000..c1786bd
--- /dev/null
+++ b/src/test/java/com/taskflow/unit/ProjectServiceTest.java
@@ -0,0 +1,80 @@
+package com.taskflow.unit;
+
+import com.taskflow.exception.TaskValidationException;
+import com.taskflow.model.Priority;
+import com.taskflow.model.Project;
+import com.taskflow.model.Task;
+import com.taskflow.model.TaskStatus;
+import com.taskflow.repository.ProjectRepository;
+import com.taskflow.repository.TaskRepository;
+import com.taskflow.repository.UserRepository;
+import com.taskflow.service.ProjectService;
+import org.junit.jupiter.api.Test;
+import org.junit.jupiter.api.extension.ExtendWith;
+import org.mockito.InjectMocks;
+import org.mockito.Mock;
+import org.mockito.junit.jupiter.MockitoExtension;
+
+import java.time.LocalDate;
+import java.util.List;
+
+import static org.assertj.core.api.Assertions.assertThat;
+import static org.mockito.Mockito.when;
+
+@ExtendWith(MockitoExtension.class)
+class ProjectServiceTest {
+
+    @Mock
+    private ProjectRepository projectRepository;
+
+    @Mock
+    private TaskRepository taskRepository;
+
+    @Mock
+    private UserRepository userRepository;
+
+    @InjectMocks
+    private ProjectService service;
+
+    @Test
+    void resumir_cuentaEstadosYTareasVencidas() {
+        Project project = new Project(2L, "App Móvil", "desc", 1L, null);
+        when(taskRepository.findByProjectId(2L)).thenReturn(List.of(
+                tarea("Una TODO vencida", TaskStatus.TODO, LocalDate.now().minusDays(1)),
+                tarea("Una en curso", TaskStatus.IN_PROGRESS, null),
+                tarea("Una terminada", TaskStatus.DONE, LocalDate.now().minusDays(1))));
+
+        var resumen = service.resumir(project);
+
+        assertThat(resumen.projectId()).isEqualTo(2L);
+        assertThat(resumen.projectName()).isEqualTo("App Móvil");
+        assertThat(resumen.totalTasks()).isEqualTo(3);
+        assertThat(resumen.byStatus()).containsEntry(TaskStatus.TODO, 1L)
+                .containsEntry(TaskStatus.IN_PROGRESS, 1L)
+                .containsEntry(TaskStatus.DONE, 1L);
+        assertThat(resumen.overdue()).isEqualTo(1);
+    }
+
+    @Test
+    void resumir_sinTareas_retornaCerosParaTodosLosEstados() {
+        Project project = new Project(3L, "Sin tareas", "desc", 1L, null);
+        when(taskRepository.findByProjectId(3L)).thenReturn(List.of());
+
+        var resumen = service.resumir(project);
+
+        assertThat(resumen.totalTasks()).isZero();
+        assertThat(resumen.byStatus()).containsOnlyKeys(TaskStatus.values())
+                .containsEntry(TaskStatus.TODO, 0L)
+                .containsEntry(TaskStatus.IN_PROGRESS, 0L)
+                .containsEntry(TaskStatus.DONE, 0L);
+        assertThat(resumen.overdue()).isZero();
+    }
+
+    private Task tarea(String title, TaskStatus status, LocalDate dueDate) {
+        try {
+            return new Task(null, title, "desc", status, Priority.MED, 2L, 1L, dueDate);
+        } catch (TaskValidationException e) {
+            throw new IllegalStateException("dato de prueba inválido", e);
+        }
+    }
+}
diff --git a/src/test/java/com/taskflow/unit/ProjectSummaryServiceTest.java b/src/test/java/com/taskflow/unit/ProjectSummaryServiceTest.java
new file mode 100644
index 0000000..061c1e5
--- /dev/null
+++ b/src/test/java/com/taskflow/unit/ProjectSummaryServiceTest.java
@@ -0,0 +1,80 @@
+package com.taskflow.unit;
+
+import com.taskflow.exception.TaskValidationException;
+import com.taskflow.model.Priority;
+import com.taskflow.model.Project;
+import com.taskflow.model.Task;
+import com.taskflow.model.TaskStatus;
+import com.taskflow.repository.ProjectRepository;
+import com.taskflow.repository.TaskRepository;
+import com.taskflow.repository.UserRepository;
+import com.taskflow.service.ProjectService;
+import org.junit.jupiter.api.Test;
+import org.junit.jupiter.api.extension.ExtendWith;
+import org.mockito.InjectMocks;
+import org.mockito.Mock;
+import org.mockito.junit.jupiter.MockitoExtension;
+
+import java.time.LocalDate;
+import java.util.List;
+
+import static org.junit.jupiter.api.Assertions.assertEquals;
+import static org.mockito.Mockito.when;
+
+@ExtendWith(MockitoExtension.class)
+class ProjectSummaryServiceTest {
+
+    @Mock
+    private ProjectRepository projectRepository;
+
+    @Mock
+    private TaskRepository taskRepository;
+
+    @Mock
+    private UserRepository userRepository;
+
+    @InjectMocks
+    private ProjectService service;
+
+    @Test
+    void resumir_cuentaEstadosYTareasVencidas() {
+        Project project = new Project(2L, "App Móvil", "desc", 1L, null);
+        when(taskRepository.findByProjectId(2L)).thenReturn(List.of(
+                tarea(1L, TaskStatus.TODO, LocalDate.now().minusDays(1)),
+                tarea(2L, TaskStatus.TODO, null),
+                tarea(3L, TaskStatus.IN_PROGRESS, null),
+                tarea(4L, TaskStatus.DONE, LocalDate.now().minusDays(1))));
+
+        var resumen = service.resumir(project);
+
+        assertEquals(2L, resumen.projectId());
+        assertEquals("App Móvil", resumen.projectName());
+        assertEquals(4L, resumen.totalTasks());
+        assertEquals(2L, resumen.byStatus().get(TaskStatus.TODO));
+        assertEquals(1L, resumen.byStatus().get(TaskStatus.IN_PROGRESS));
+        assertEquals(1L, resumen.byStatus().get(TaskStatus.DONE));
+        assertEquals(1L, resumen.overdue());
+    }
+
+    @Test
+    void resumir_proyectoSinTareas_devuelveCerosEnTodosLosEstados() {
+        Project project = new Project(3L, "Sin tareas", "desc", 1L, null);
+        when(taskRepository.findByProjectId(3L)).thenReturn(List.of());
+
+        var resumen = service.resumir(project);
+
+        assertEquals(0L, resumen.totalTasks());
+        assertEquals(0L, resumen.byStatus().get(TaskStatus.TODO));
+        assertEquals(0L, resumen.byStatus().get(TaskStatus.IN_PROGRESS));
+        assertEquals(0L, resumen.byStatus().get(TaskStatus.DONE));
+        assertEquals(0L, resumen.overdue());
+    }
+
+    private Task tarea(Long id, TaskStatus status, LocalDate dueDate) {
+        try {
+            return new Task(id, "Tarea " + id, "desc", status, Priority.MED, 2L, 1L, dueDate);
+        } catch (TaskValidationException e) {
+            throw new IllegalStateException("dato de prueba inválido", e);
+        }
+    }
+}


[cost: 0% used · $0.30 left]
```

</details>


---

<sub>8s</sub>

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

<sub>8s</sub>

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

<sub>8s</sub>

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

<sub>8s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\src\\main\\java\\com\\taskflow\\mapper\\ProjectMapper.java.**

`C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\mapper\ProjectMapper.java`

<details>
<summary>29 lines</summary>

```
package com.taskflow.mapper;

import com.taskflow.dto.ProjectResponse;
import com.taskflow.dto.ProjectSummaryResponse;
import com.taskflow.model.Project;
import com.taskflow.model.TaskStatus;

import java.util.Map;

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

    /** Conteos calculados por el servicio -> DTO de salida del resumen del proyecto. */
    public static ProjectSummaryResponse aSummary(Long projectId, String projectName, long totalTasks,
                                                   Map<TaskStatus, Long> byStatus, long overdue) {
        return new ProjectSummaryResponse(projectId, projectName, totalTasks, byStatus, overdue);
    }
}


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>8s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\src\\main\\java\\com\\taskflow\\service\\ProjectService.java.**

`C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\service\ProjectService.java`

<details>
<summary>114 lines</summary>

```
package com.taskflow.service;

import com.taskflow.dto.ProjectRequest;
import com.taskflow.dto.ProjectSummaryResponse;
import com.taskflow.exception.ProjectNotFoundException;
import com.taskflow.mapper.ProjectMapper;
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

        return ProjectMapper.aSummary(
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

<sub>8s</sub>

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

<sub>8s</sub>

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

<sub>8s</sub>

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

<sub>8s</sub>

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

<sub>14s</sub>

### `rg`

**estaVencida|class GlobalExceptionHandler|class SecurityConfig|requestMatchers|ProjectSummary**

`"estaVencida|class GlobalExceptionHandler|class SecurityConfig|requestMatchers|ProjectSummary" (src\main\java, src\test\java)`

<details>
<summary>41 matches</summary>

```
[grep content: 31 matches across 12 file(s) under C:/Users/vicen/taskflow-copilot-vicenhr/src; delimited groups]

test/java/com/taskflow/slice/ProjectSummaryEndpointTest.java (3 match(es)):
  4: import com.taskflow.dto.ProjectSummaryResponse;
  26: class ProjectSummaryEndpointTest {
  46:                 new ProjectSummaryResponse(2L, "App Móvil", 4L, byStatus, 1L));

main/java/com/taskflow/service/TaskService.java:110:                 .filter(Task::estaVencida)

test/java/com/taskflow/unit/ProjectSummaryServiceTest.java:25: class ProjectSummaryServiceTest {

test/java/com/taskflow/slice/ProjectSummaryControllerTest.java (5 match(es)):
  4: import com.taskflow.dto.ProjectSummaryResponse;
  27: class ProjectSummaryControllerTest {
  39:     void getProjectSummary_conResumen_devuelve200YJson() throws Exception {
  47:                 new ProjectSummaryResponse(2L, "App Móvil", 4, byStatus, 1));
  61:     void getProjectSummary_proyectoInexistente_devuelve404Uniforme() throws Exception {

main/java/com/taskflow/service/TaskOrders.java (3 match(es)):
  39:      *   1) las VENCIDAS primero (estaVencida() == true antes que false),
  44:      * reverseOrder() deja HIGH primero. Y reverseOrder() sobre el boolean de estaVencida() deja
  48:             Comparator.comparing(Task::estaVencida, Comparator.reverseOrder())

main/java/com/taskflow/service/ProjectService.java (3 match(es)):
  4: import com.taskflow.dto.ProjectSummaryResponse;
  69:     public ProjectSummaryResponse resumir(Project project) {
  79:             if (tarea.estaVencida()) {

main/java/com/taskflow/controller/ProjectController.java (2 match(es)):
  5: import com.taskflow.dto.ProjectSummaryResponse;
  74:     public ProjectSummaryResponse getProjectSummary(@PathVariable("id") Long id) {

main/java/com/taskflow/model/Task.java (2 match(es)):
  152:     public boolean estaVencida() {
  261:                 + (estaVencida() ? " *VENCIDA*" : "")

main/java/com/taskflow/config/SecurityConfig.java (6 match(es)):
  41: public class SecurityConfig {
  84:                         .requestMatchers(HttpMethod.GET,
  87:                         .requestMatchers("/auth/**").permitAll()
  92:                         .requestMatchers("/info").permitAll()
  93:                         .requestMatchers("/swagger-ui/**", "/swagger-ui.html", "/v3/api-docs/**").permitAll()
  94:                         .requestMatchers("/h2-console/**").permitAll()

main/java/com/taskflow/mapper/ProjectMapper.java (3 match(es)):
  4: import com.taskflow.dto.ProjectSummaryResponse;
  30:     public static ProjectSummaryResponse aSummary(Long projectId, String projectName, long totalTasks,
  32:         return new ProjectSummaryResponse(projectId, projectName, totalTasks, byStatus, overdue);

main/java/com/taskflow/advice/GlobalExceptionHandler.java:42: public class GlobalExceptionHandler {

main/java/com/taskflow/dto/ProjectSummaryResponse.java:7: public record ProjectSummaryResponse(

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>14s</sub>

### `rg`

**.**

`"." (src\main\java\com\taskflow\controller\ProjectController.java, src\main\java\com\taskflow\service\ProjectService.java, src\test\java\com\taskflow\slice\ProjectSummaryControllerTest.java, src\test\java\com\taskflow\slice\ProjectSummaryEndpointTest.java, src\test\java\com\taskflow\unit\ProjectServiceTest.java, src\test\java\com\taskflow\unit\ProjectSummaryServiceTest.java)`

<details>
<summary>158 matches</summary>

```
[grep content: 489 matches across 6 file(s) under C:/Users/vicen/taskflow-copilot-vicenhr/src; delimited groups]

main/java/com/taskflow/service/ProjectService.java (113 match(es)):
  1: package com.taskflow.service;
  3: import com.taskflow.dto.ProjectRequest;
  4: import com.taskflow.dto.ProjectSummaryResponse;
  5: import com.taskflow.exception.ProjectNotFoundException;
  6: import com.taskflow.mapper.ProjectMapper;
  7: import com.taskflow.model.Project;
  8: import com.taskflow.model.Task;
  9: import com.taskflow.model.TaskStatus;
  10: import com.taskflow.model.User;
  11: import com.taskflow.repository.ProjectRepository;
  12: import com.taskflow.repository.TaskRepository;
  13: import com.taskflow.repository.UserRepository;
  ... 89 more match(es) omitted in this file
  116:      * Elimina un proyecto (DELETE) con CASCADA MANUAL: borra primero sus tareas (regla "no Task sin
  117:      * Project" — y además la FK task.project_id lo EXIGE: borrar el proyecto con tareas colgando daría
  118:      * una violación de integridad) y luego el proyecto. No existe -> 404. La regla owner/ADMIN no
  119:      * vive aquí: la aplica el @PreAuthorize del controller antes de llegar a este método.
  120:      */
  121:     public void eliminar(Long id) {
  122:         projectRepository.findById(id)
  123:                 .orElseThrow(() -> new ProjectNotFoundException(id));
  124:         tareasDe(id).forEach(t -> taskRepository.deleteById(t.getId()));   // cascada manual (la FK obliga el orden)
  125:         projectRepository.deleteById(id);
  126:     }
  127: }

main/java/com/taskflow/controller/ProjectController.java (133 match(es)):
  1: package com.taskflow.controller;
  3: import com.taskflow.dto.ProjectRequest;
  4: import com.taskflow.dto.ProjectResponse;
  5: import com.taskflow.dto.ProjectSummaryResponse;
  6: import com.taskflow.dto.TaskResponse;
  7: import com.taskflow.exception.ProjectNotFoundException;
  8: import com.taskflow.mapper.ProjectMapper;
  9: import com.taskflow.mapper.TaskMapper;
  10: import com.taskflow.model.Project;
  11: import com.taskflow.model.Task;
  12: import com.taskflow.model.TaskStatus;
  13: import com.taskflow.service.ProjectService;
  ... 109 more match(es) omitted in this file
  134:      * es owner -> 403 (la API SÍ sabe quién es, por eso 403 y no 401). Proyecto inexistente ->
  135:      * esOwner devuelve true a propósito para que hable el 404 del servicio.
  136:      */
  137:     @Operation(summary = "Borra un proyecto y sus tareas",
  138:             description = "Solo ADMIN o el owner. Un USER no-owner recibe 403.")
  139:     @PreAuthorize("hasRole('ADMIN') or @projectSecurity.esOwner(#id, authentication.name)")
  140:     @DeleteMapping("/projects/{id}")
  141:     public ResponseEntity<Void> deleteProject(@PathVariable("id") Long id) {
  142:         projectService.eliminar(id);
  143:         return ResponseEntity.noContent().build();
  144:     }
  145: }

test/java/com/taskflow/unit/ProjectServiceTest.java (65 match(es)):
  1: package com.taskflow.unit;
  3: import com.taskflow.exception.TaskValidationException;
  4: import com.taskflow.model.Priority;
  5: import com.taskflow.model.Project;
  6: import com.taskflow.model.Task;
  7: import com.taskflow.model.TaskStatus;
  8: import com.taskflow.repository.ProjectRepository;
  9: import com.taskflow.repository.TaskRepository;
  10: import com.taskflow.repository.UserRepository;
  11: import com.taskflow.service.ProjectService;
  12: import org.junit.jupiter.api.Test;
  13: import org.junit.jupiter.api.extension.ExtendWith;
  ... 41 more match(es) omitted in this file
  68:                 .containsEntry(TaskStatus.IN_PROGRESS, 0L)
  69:                 .containsEntry(TaskStatus.DONE, 0L);
  70:         assertThat(resumen.overdue()).isZero();
  71:     }
  73:     private Task tarea(String title, TaskStatus status, LocalDate dueDate) {
  74:         try {
  75:             return new Task(null, title, "desc", status, Priority.MED, 2L, 1L, dueDate);
  76:         } catch (TaskValidationException e) {
  77:             throw new IllegalStateException("dato de prueba inválido", e);
  78:         }
  79:     }
  80: }

test/java/com/taskflow/unit/ProjectSummaryServiceTest.java (65 match(es)):
  1: package com.taskflow.unit;
  3: import com.taskflow.exception.TaskValidationException;
  4: import com.taskflow.model.Priority;
  5: import com.taskflow.model.Project;
  6: import com.taskflow.model.Task;
  7: import com.taskflow.model.TaskStatus;
  8: import com.taskflow.repository.ProjectRepository;
  9: import com.taskflow.repository.TaskRepository;
  10: import com.taskflow.repository.UserRepository;
  11: import com.taskflow.service.ProjectService;
  12: import org.junit.jupiter.api.Test;
  13: import org.junit.jupiter.api.extension.ExtendWith;
  ... 41 more match(es) omitted in this file
  68:         assertEquals(0L, resumen.byStatus().get(TaskStatus.IN_PROGRESS));
  69:         assertEquals(0L, resumen.byStatus().get(TaskStatus.DONE));
  70:         assertEquals(0L, resumen.overdue());
  71:     }
  73:     private Task tarea(Long id, TaskStatus status, LocalDate dueDate) {
  74:         try {
  75:             return new Task(id, "Tarea " + id, "desc", status, Priority.MED, 2L, 1L, dueDate);
  76:         } catch (TaskValidationException e) {
  77:             throw new IllegalStateException("dato de prueba inválido", e);
  78:         }
  79:     }
  80: }

test/java/com/taskflow/slice/ProjectSummaryControllerTest.java (57 match(es)):
  1: package com.taskflow.slice;
  3: import com.taskflow.controller.ProjectController;
  4: import com.taskflow.dto.ProjectSummaryResponse;
  5: import com.taskflow.model.Project;
  6: import com.taskflow.model.TaskStatus;
  7: import com.taskflow.security.JwtAuthenticationFilter;
  8: import com.taskflow.service.ProjectService;
  9: import org.junit.jupiter.api.Test;
  10: import org.springframework.beans.factory.annotation.Autowired;
  11: import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
  12: import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
  13: import org.springframework.test.context.bean.override.mockito.MockitoBean;
  ... 33 more match(es) omitted in this file
  55:                 .andExpect(jsonPath("$.byStatus.IN_PROGRESS").value(2))
  56:                 .andExpect(jsonPath("$.byStatus.DONE").value(1))
  57:                 .andExpect(jsonPath("$.overdue").value(1));
  58:     }
  60:     @Test
  61:     void getProjectSummary_proyectoInexistente_devuelve404Uniforme() throws Exception {
  62:         when(projectService.buscarPorId(99L)).thenReturn(Optional.empty());
  64:         mockMvc.perform(get("/projects/99/summary"))
  65:                 .andExpect(status().isNotFound())
  66:                 .andExpect(jsonPath("$.status").value(404));
  67:     }
  68: }

test/java/com/taskflow/slice/ProjectSummaryEndpointTest.java (56 match(es)):
  1: package com.taskflow.slice;
  3: import com.taskflow.controller.ProjectController;
  4: import com.taskflow.dto.ProjectSummaryResponse;
  5: import com.taskflow.model.Project;
  6: import com.taskflow.model.TaskStatus;
  7: import com.taskflow.security.JwtAuthenticationFilter;
  8: import com.taskflow.service.ProjectService;
  9: import org.junit.jupiter.api.Test;
  10: import org.springframework.beans.factory.annotation.Autowired;
  11: import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
  12: import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
  13: import org.springframework.test.context.bean.override.mockito.MockitoBean;
  ... 32 more match(es) omitted in this file
  54:                 .andExpect(jsonPath("$.byStatus.IN_PROGRESS").value(2))
  55:                 .andExpect(jsonPath("$.byStatus.DONE").value(1))
  56:                 .andExpect(jsonPath("$.overdue").value(1));
  57:     }
  59:     @Test
  60:     void getResumen_proyectoInexistente_devuelve404() throws Exception {
  61:         when(projectService.buscarPorId(99L)).thenReturn(Optional.empty());
  63:         mockMvc.perform(get("/projects/99/summary"))
  64:                 .andExpect(status().isNotFound())
  65:                 .andExpect(jsonPath("$.status").value(404));
  66:     }
  67: }

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>14s</sub>

### `rg`

**##|GET /projects|token|un token|Criterios|Tests:**

`"##|GET /projects|token|un token|Criterios|Tests:" (specs\summary.md)`

<details>
<summary>20 matches</summary>

```
C:\Users\vicen\taskflow-copilot-vicenhr\specs\summary.md:1:## Qué se pide
C:\Users\vicen\taskflow-copilot-vicenhr\specs\summary.md:3:Un endpoint nuevo, `GET /projects/{id}/summary`, que resume un proyecto: **cuántas tareas tiene en
C:\Users\vicen\taskflow-copilot-vicenhr\specs\summary.md:5:proyecto. Pide el token de `POST /auth/login`, como todo lo que no es público.
C:\Users\vicen\taskflow-copilot-vicenhr\specs\summary.md:7:## Respuesta 200
C:\Users\vicen\taskflow-copilot-vicenhr\specs\summary.md:27:## Reglas
C:\Users\vicen\taskflow-copilot-vicenhr\specs\summary.md:33:   (`ProjectNotFoundException`, igual que `GET /projects/{id}`).
C:\Users\vicen\taskflow-copilot-vicenhr\specs\summary.md:34:4. **Sin token** responde **401**, como todo lo que no es público.
C:\Users\vicen\taskflow-copilot-vicenhr\specs\summary.md:35:5. Cualquier usuario autenticado puede pedir el resumen de cualquier proyecto (igual que `GET /projects/{id}/tasks`).
C:\Users\vicen\taskflow-copilot-vicenhr\specs\summary.md:37:## Resultado esperado con la semilla del perfil `h2`
C:\Users\vicen\taskflow-copilot-vicenhr\specs\summary.md:41:| `GET /projects/1/summary` | 5 | `TODO` 3 · `IN_PROGRESS` 1 · `DONE` 1 | 0 (la tarea 2 tiene fecha pasada, pero está `DONE`) |
C:\Users\vicen\taskflow-copilot-vicenhr\specs\summary.md:42:| `GET /projects/2/summary` | 4 | `TODO` 1 · `IN_PROGRESS` 2 · `DONE` 1 | 1 (la tarea 7) |
C:\Users\vicen\taskflow-copilot-vicenhr\specs\summary.md:43:| `GET /projects/3/summary` | 0 | `TODO` 0 · `IN_PROGRESS` 0 · `DONE` 0 | 0 |
C:\Users\vicen\taskflow-copilot-vicenhr\specs\summary.md:44:| `GET /projects/99/summary` | — | — | 404 |
C:\Users\vicen\taskflow-copilot-vicenhr\specs\summary.md:50:## Cómo se construye (convenciones de TaskFlow)
C:\Users\vicen\taskflow-copilot-vicenhr\specs\summary.md:55:- Tests:
C:\Users\vicen\taskflow-copilot-vicenhr\specs\summary.md:60:## Criterios de aceptación
C:\Users\vicen\taskflow-copilot-vicenhr\specs\summary.md:62:- [ ] `GET /projects/2/summary` con el token de `ana` devuelve el JSON del ejemplo.
C:\Users\vicen\taskflow-copilot-vicenhr\specs\summary.md:63:- [ ] `GET /projects/3/summary` devuelve ceros en los cinco números.
C:\Users\vicen\taskflow-copilot-vicenhr\specs\summary.md:64:- [ ] `GET /projects/99/summary` devuelve 404.

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>18s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\src\\main\\java\\com\\taskflow\\model\\Task.java.**

`C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\model\Task.java (lines 140-163)`

<details>
<summary>20 lines</summary>

```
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

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>18s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\src\\main\\java\\com\\taskflow\\config\\SecurityConfig.java.**

`C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\config\SecurityConfig.java (lines 76-103)`

<details>
<summary>29 lines</summary>

```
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

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>18s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\src\\main\\java\\com\\taskflow\\advice\\GlobalExceptionHandler.java.**

`C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\advice\GlobalExceptionHandler.java (lines 38-75)`

<details>
<summary>35 lines</summary>

```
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

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>18s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\src\\main\\java\\com\\taskflow\\controller\\ProjectController.java.**

`C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\controller\ProjectController.java (lines 64-80)`

<details>
<summary>16 lines</summary>

```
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

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>18s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\src\\main\\java\\com\\taskflow\\service\\ProjectService.java.**

`C:\Users\vicen\taskflow-copilot-vicenhr\src\main\java\com\taskflow\service\ProjectService.java (lines 65-88)`

<details>
<summary>21 lines</summary>

```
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

        return ProjectMapper.aSummary(
                project.getId(), project.getName(), tareas.size(), byStatus, overdue);
    }

    /**

[cost: 1% used · $0.30 left]
```

</details>


---

<sub>18s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\src\\test\\java\\com\\taskflow\\slice\\ProjectSummaryControllerTest.java.**

`C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\slice\ProjectSummaryControllerTest.java (lines 20-68)`

<details>
<summary>42 lines</summary>

```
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

<sub>19s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\src\\test\\java\\com\\taskflow\\slice\\ProjectSummaryEndpointTest.java.**

`C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\slice\ProjectSummaryEndpointTest.java (lines 20-67)`

<details>
<summary>41 lines</summary>

```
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

<sub>18s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\src\\test\\java\\com\\taskflow\\unit\\ProjectServiceTest.java.**

`C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\unit\ProjectServiceTest.java (lines 24-72)`

<details>
<summary>39 lines</summary>

```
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


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>19s</sub>

### `view`

**view the file at C:\\Users\\vicen\\taskflow-copilot-vicenhr\\src\\test\\java\\com\\taskflow\\unit\\ProjectSummaryServiceTest.java.**

`C:\Users\vicen\taskflow-copilot-vicenhr\src\test\java\com\taskflow\unit\ProjectSummaryServiceTest.java (lines 24-72)`

<details>
<summary>39 lines</summary>

```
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


[cost: 1% used · $0.30 left]
```

</details>


---

<sub>29s</sub>

### Copilot

| # | Gravedad | Archivo:línea | Punto de la checklist | Qué pasa | Qué harías |
|---|---|---|---|---|---|
| 1 | Corregir | `ProjectSummaryControllerTest.java:24`, `ProjectSummaryEndpointTest.java:23` | 7. Tests | Ambos slices usan `addFilters = false`, así que no comprueban las reglas explícitas de autenticación: sin token debe responder 401 y cualquier usuario autenticado debe poder consultar el proyecto. | Añadir una prueba que atraviese la seguridad y cubra esos casos. |
| 2 | Sugerencia | `ProjectServiceTest.java`, `ProjectSummaryServiceTest.java`; `ProjectSummaryControllerTest.java`, `ProjectSummaryEndpointTest.java` | 1. Alcance | Hay dos clases de servicio y dos de slice que prueban esencialmente los mismos escenarios; la especificación pide una de cada tipo. | Consolidar los casos en una sola clase por tipo. |

**Casos sin test:** petición sin token (401); usuario autenticado que no es dueño del proyecto. Los tests existentes cubren el resumen con tareas, el proyecto sin tareas y el 404.

La ruta, los campos y sus tipos coinciden con la especificación; el servicio reutiliza `Task.estaVencida()`, inicializa todos los estados y el controller traduce el proyecto inexistente al 404 uniforme. El diff no modifica tests existentes.

Veredicto: CAMBIOS PEDIDOS

---

<sub>Generated by [GitHub Copilot CLI](https://github.com/features/copilot/cli)</sub>
