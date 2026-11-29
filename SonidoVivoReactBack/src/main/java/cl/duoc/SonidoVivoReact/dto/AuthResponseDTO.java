package cl.duoc.SonidoVivoReact.dto;

public record AuthResponseDTO(
        String accessToken,
        String tokenType,
        long expiresIn,
        String email,
        String role,
        Long clienteId
) {
}
