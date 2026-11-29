package cl.duoc.SonidoVivoReact.dto;

import cl.duoc.SonidoVivoReact.model.Venta;

import java.time.LocalDateTime;

public record VentaResponseDTO(Long id, Long clienteId, LocalDateTime fechaVenta, Long total) {

    public static VentaResponseDTO from(Venta venta) {
        return new VentaResponseDTO(
                venta.getId(),
                venta.getCliente().getId(),
                venta.getFechaVenta(),
                venta.getTotal()
        );
    }
}
