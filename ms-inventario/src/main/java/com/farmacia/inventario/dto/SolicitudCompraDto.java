package com.farmacia.inventario.dto;

import com.farmacia.inventario.model.EstadoSolicitudCompra;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDateTime;

public final class SolicitudCompraDto {

    private SolicitudCompraDto() {
    }

    public record Response(
            Long id,
            Long codigoMedicamento,
            Integer cantidadSolicitada,
            EstadoSolicitudCompra estado,
            String motivo,
            LocalDateTime fechaCreacion
    ) {
    }

    public record Resumen(
            Long id,
            Integer cantidadSolicitada,
            EstadoSolicitudCompra estado
    ) {
    }

    public record EstadoRequest(
            @NotNull(message = "El estado es obligatorio")
            EstadoSolicitudCompra estado
    ) {
    }
}
