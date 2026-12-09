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
