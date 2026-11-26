package com.ashish.journalApp.controller;

import com.ashish.journalApp.config.SecurityConfig;
import com.ashish.journalApp.dto.UserResponse;
import com.ashish.journalApp.exception.GlobalExceptionHandler;
import com.ashish.journalApp.service.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest({PublicController.class, UserController.class, AdminController.class})
@Import({SecurityConfig.class, GlobalExceptionHandler.class})
class SecurityAccessControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private UserService userService;

    @Test
    void getUserProfile_WithoutCredentials_ReturnsUniform401Json() throws Exception {
        mockMvc.perform(get("/user/me"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.status").value(401))
                .andExpect(jsonPath("$.error").value("UNAUTHORIZED"));
    }

    @Test
    @WithMockUser(username = "ashish", roles = "USER")
    void adminEndpoint_AsNormalUser_ReturnsUniform403Json() throws Exception {
        mockMvc.perform(get("/admin/all-users"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.status").value(403))
                .andExpect(jsonPath("$.error").value("FORBIDDEN"));
    }

    @Test
    @WithMockUser(username = "admin", roles = "ADMIN")
    void adminEndpoint_AsAdmin_Returns200() throws Exception {
        UserResponse dto = new UserResponse(
                "507f1f77bcf86cd799439011", "ashish", "a@b.com", "Hyderabad", true, List.of("USER"), LocalDateTime.now()
        );
        when(userService.getAllUsers()).thenReturn(List.of(dto));

        mockMvc.perform(get("/admin/all-users"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userName").value("ashish"))
                .andExpect(jsonPath("$[0].password").doesNotExist());
    }

    @Test
    void signup_WithInvalidPayload_Returns400WithFieldErrors() throws Exception {
        String invalidJson = """
                {
                  "userName": "a",
                  "email": "not-an-email",
                  "password": "123"
                }
                """;

        mockMvc.perform(post("/public/signup")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.fieldErrors.userName").exists())
                .andExpect(jsonPath("$.fieldErrors.email").exists())
                .andExpect(jsonPath("$.fieldErrors.password").exists());
    }
}