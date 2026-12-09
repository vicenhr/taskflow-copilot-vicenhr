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
