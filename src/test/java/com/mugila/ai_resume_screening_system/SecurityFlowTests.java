package com.mugila.ai_resume_screening_system;

import com.mugila.ai_resume_screening_system.service.JwtService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class SecurityFlowTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtService jwtService;

    private String bearer(String email, String role) {
        return "Bearer " + jwtService.generateToken(email, role);
    }

    @Test
    void protectedApiWithoutTokenIs401() throws Exception {
        mockMvc.perform(get("/admin/users"))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/resume/latest"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void userCannotOpenAdminOrHrApis() throws Exception {
        String user = bearer("someone@test.com", "USER");

        mockMvc.perform(get("/admin/stats").header("Authorization", user))
                .andExpect(status().isForbidden());
        mockMvc.perform(get("/hr/dashboard/applications").header("Authorization", user))
                .andExpect(status().isForbidden());
    }

    @Test
    void hrCannotOpenAdminApis() throws Exception {
        mockMvc.perform(get("/admin/users")
                        .header("Authorization", bearer("hr@test.com", "HR")))
                .andExpect(status().isForbidden());
    }

    @Test
    void adminCanOpenAdminApis() throws Exception {
        String admin = bearer("admin@test.com", "ADMIN");

        mockMvc.perform(get("/admin/users").header("Authorization", admin))
                .andExpect(status().isOk());
        mockMvc.perform(get("/admin/hr").header("Authorization", admin))
                .andExpect(status().isOk());
        mockMvc.perform(get("/admin/stats").header("Authorization", admin))
                .andExpect(status().isOk());
    }

    @Test
    void registrationNeverCreatesAdminOrHr() throws Exception {
        String body = "{\"name\":\"Eve\",\"email\":\"eve@test.com\","
                + "\"password\":\"password123\",\"role\":\"ADMIN\"}";

        mockMvc.perform(post("/user/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());

        // Log in and confirm the role is USER, not ADMIN
        mockMvc.perform(post("/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"eve@test.com\",\"password\":\"password123\"}"))
                .andExpect(status().isOk())
                .andExpect(org.springframework.test.web.servlet.result.MockMvcResultMatchers
                        .jsonPath("$.role").value("USER"));
    }

    @Test
    void wrongPasswordIs401() throws Exception {
        mockMvc.perform(post("/user/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"email\":\"nobody@test.com\",\"password\":\"whatever123\"}"))
                .andExpect(status().isUnauthorized());
    }
}
