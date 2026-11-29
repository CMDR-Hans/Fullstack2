package cl.duoc.SonidoVivoReact.controller;

import cl.duoc.SonidoVivoReact.exception.GlobalExceptionHandler;
import cl.duoc.SonidoVivoReact.exception.ConflictException;
import cl.duoc.SonidoVivoReact.exception.ResourceNotFoundException;
import cl.duoc.SonidoVivoReact.config.SecurityConfig;
import cl.duoc.SonidoVivoReact.model.Cliente;
import cl.duoc.SonidoVivoReact.model.Venta;
import cl.duoc.SonidoVivoReact.service.VentaService;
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
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.http.MediaType.APPLICATION_JSON;

@WebMvcTest(VentaController.class)
@Import({GlobalExceptionHandler.class, SecurityConfig.class})
@TestPropertySource(properties = "security.jwt.secret=AAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAAA=")
class VentaControllerValidationTests {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private VentaService ventaService;

    @Autowired
    private JwtEncoder jwtEncoder;

    @Test
    void rejectsSaleWithNonPositiveQuantity() throws Exception {
        mockMvc.perform(post("/ventas")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token("ADMIN", null))
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "clienteId": 1,
                                  "items": [{"productoId": 1, "cantidad": -2}]
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details['items[0].cantidad']").exists());

        verifyNoInteractions(ventaService);
    }

    @Test
    void rejectsNonPositivePathId() throws Exception {
        mockMvc.perform(get("/ventas/0")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token("ADMIN", null)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(ventaService);
    }

    @Test
    void mapsMissingSaleToNotFound() throws Exception {
        when(ventaService.obtenerPorId(99L))
                .thenThrow(new ResourceNotFoundException("Venta no encontrada con ID: 99"));

        mockMvc.perform(get("/ventas/99")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token("ADMIN", null)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Venta no encontrada con ID: 99"));
    }

    @Test
    void mapsStockConflictToConflict() throws Exception {
        when(ventaService.procesarVenta(any()))
                .thenThrow(new ConflictException("Stock insuficiente"));

        mockMvc.perform(post("/ventas")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token("ADMIN", null))
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "clienteId": 1,
                                  "items": [{"productoId": 2, "cantidad": 1}]
                                }
                                """))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void clientPurchaseUsesClientIdFromToken() throws Exception {
        Cliente cliente = new Cliente();
        cliente.setId(42L);
        Venta venta = new Venta();
        venta.setId(12L);
        venta.setCliente(cliente);
        venta.setFechaVenta(java.time.LocalDateTime.now());
        venta.setTotal(100000L);
        when(ventaService.procesarVenta(any())).thenReturn(venta);

        mockMvc.perform(post("/ventas")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token("CLIENT", 42L))
                        .contentType(APPLICATION_JSON)
                        .content("""
                                {
                                  "clienteId": 999,
                                  "items": [{"productoId": 2, "cantidad": 1}]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.clienteId").value(42))
                .andExpect(jsonPath("$.total").value(100000));

        var requestCaptor = org.mockito.ArgumentCaptor.forClass(
                cl.duoc.SonidoVivoReact.dto.VentaRequestDTO.class);
        verify(ventaService).procesarVenta(requestCaptor.capture());
        assertThat(requestCaptor.getValue().getClienteId()).isEqualTo(42L);
    }

    @Test
    void clientCannotReadSales() throws Exception {
        mockMvc.perform(get("/ventas/99")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token("CLIENT", 42L)))
                .andExpect(status().isForbidden());

        verifyNoInteractions(ventaService);
    }

    private String token(String role, Long clienteId) {
        Instant now = Instant.now();
        JwtClaimsSet.Builder claims = JwtClaimsSet.builder()
                .issuer("sonido-vivo")
                .issuedAt(now)
                .expiresAt(now.plusSeconds(3600))
                .subject("test@example.com")
                .claim("role", role);
        if (clienteId != null) {
            claims.claim("clienteId", clienteId);
        }
        return jwtEncoder.encode(JwtEncoderParameters.from(
                JwsHeader.with(MacAlgorithm.HS256).build(), claims.build())).getTokenValue();
    }
}
