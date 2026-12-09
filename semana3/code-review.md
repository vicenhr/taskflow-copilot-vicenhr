## El test no verifica que se transmita el assigneeId recibido

Sugerencia de cobertura: anyLong() hace que este test pase aunque el controller ignore el assigneeId recibido y envíe otro al servicio, porque el mock siempre devuelve 2. Restringe el argumento a eq(2L) para comprobar que se transmite el ID del cuerpo.

### Suggested changeset 1 (1)

src/test/java/com/taskflow/slice/ReasignarTareaControllerTest.java
```
     @Test
     void reasignar_tareaExistente_devuelve200ConResponsable() throws Exception {
         when(taskService.buscarPorId(1L)).thenReturn(Optional.of(tarea(1L, TaskStatus.TODO)));
         when(taskService.reasignar(any(Task.class), anyLong()))
         when(taskService.reasignar(any(Task.class), org.mockito.ArgumentMatchers.eq(2L)))
                 .thenReturn(tareaConResponsable(1L, 2L));
         mockMvc.perform(patch("/tasks/1/assignee")
```

## Faltan pruebas de rechazo para assigneeId cero y negativo

El único caso de validación envía {}, por lo que no detectaría la eliminación de @Positive: se aceptarían responsables con ID 0 o negativo, contra la regla 3 de la especificación. Añade casos con ambos valores que comprueben 400, el detalle de assigneeId y que no se invoque la reasignación.

### Suggested changeset 1 (1)

src/test/java/com/taskflow/slice/ReasignarTareaControllerTest.java
```
         verify(taskService, never()).reasignar(any(Task.class), anyLong());
     }
     @org.junit.jupiter.params.ParameterizedTest
     @org.junit.jupiter.params.provider.ValueSource(longs = {0L, -1L})
     void reasignar_assigneeIdNoPositivo_devuelve400YNoReasigna(long assigneeId) throws Exception {
         mockMvc.perform(patch("/tasks/6/assignee")
                         .contentType(MediaType.APPLICATION_JSON)
                         .content("{\"assigneeId\":" + assigneeId + "}"))
                 .andExpect(status().isBadRequest())
                 .andExpect(jsonPath("$.errors[0]").value(org.hamcrest.Matchers.containsString("assigneeId")));
         verify(taskService, never()).reasignar(any(Task.class), anyLong());
     }
     private Task tarea(Long id, TaskStatus status) {
         return nuevaTarea(id, status, 1L);
     }
```