package com.taskflow.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/** Verifica que PATCH /tasks/{id}/assignee exige autenticación con la cadena real de seguridad. */
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ReasignarTareaSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @Test
    void reasignar_sinToken_devuelve401() throws Exception {
        mockMvc.perform(patch("/tasks/1/assignee")
                        .contentType("application/json")
                        .content("{\"assigneeId\":2}"))
                .andExpect(status().isUnauthorized());
    }
}
