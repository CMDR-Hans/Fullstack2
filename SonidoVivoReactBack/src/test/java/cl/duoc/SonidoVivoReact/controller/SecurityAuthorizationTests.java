package cl.duoc.SonidoVivoReact.controller;

import cl.duoc.SonidoVivoReact.config.SecurityConfig;
import cl.duoc.SonidoVivoReact.model.Producto;
import cl.duoc.SonidoVivoReact.service.ProductoService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.test.web.servlet.result.MockMvcResultMatchers;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.util.List;
import java.time.Instant;

import static org.mockito.Mockito.when;

@WebMvcTest(ProductoController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = "security.jwt.secret=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=")
class SecurityAuthorizationTests {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtEncoder jwtEncoder;

    @MockitoBean
    private ProductoService productoService;

    @Test
    void allowsPublicCatalogRead() throws Exception {
        when(productoService.obtenerTodos()).thenReturn(List.of());

        mockMvc.perform(MockMvcRequestBuilders.get("/productos"))
                .andExpect(MockMvcResultMatchers.status().isOk());
    }

    @Test
    void deniesAnonymousProductChanges() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/productos")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(MockMvcResultMatchers.status().isUnauthorized());
    }

    @Test
    void deniesClientProductChanges() throws Exception {
        mockMvc.perform(MockMvcRequestBuilders.post("/productos")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token("CLIENT"))
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(MockMvcResultMatchers.status().isForbidden());
    }

    @Test
    void permitsAdminProductChanges() throws Exception {
        Producto producto = new Producto();
        producto.setId(1L);
        when(productoService.guardar(org.mockito.ArgumentMatchers.any(Producto.class))).thenReturn(producto);

        mockMvc.perform(MockMvcRequestBuilders.post("/productos")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token("ADMIN"))
                        .contentType("application/json")
                        .content("""
                                {"nombre":"Guitarra","precio":100000,"stock":2}
                                """))
                .andExpect(MockMvcResultMatchers.status().isCreated());
    }

    private String token(String role) {
        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("sonido-vivo")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(3600))
                .subject("test@example.com")
                .claim("role", role)
                .build();
        return jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims)).getTokenValue();
    }
}
