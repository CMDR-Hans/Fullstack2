package cl.duoc.SonidoVivoReact.controller;

import cl.duoc.SonidoVivoReact.config.SecurityConfig;
import cl.duoc.SonidoVivoReact.dto.AuthResponseDTO;
import cl.duoc.SonidoVivoReact.service.AuthService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = "security.jwt.secret=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=")
class AuthControllerTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @Test
    void allowsPublicLoginAndReturnsBearerToken() throws Exception {
        when(authService.iniciarSesion(any())).thenReturn(
                new AuthResponseDTO("jwt-value", "Bearer", 3600, "cliente@example.com", "CLIENT", 7L));

        mockMvc.perform(post("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"email":"cliente@example.com","password":"contraseña-segura"}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accessToken").value("jwt-value"))
                .andExpect(jsonPath("$.role").value("CLIENT"));

        verify(authService).iniciarSesion(any());
    }

    @Test
    void allowsPublicClientRegistration() throws Exception {
        when(authService.registrar(any())).thenReturn(
                new AuthResponseDTO("jwt-value", "Bearer", 3600, "ana@example.com", "CLIENT", 8L));

        mockMvc.perform(post("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email":"ana@example.com",
                                  "password":"contraseña-segura",
                                  "cliente":{
                                    "primerNombre":"Ana",
                                    "primerApellido":"Pérez",
                                    "emails":["ana@example.com"]
                                  }
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accessToken").value("jwt-value"));

        verify(authService).registrar(any());
    }
}
