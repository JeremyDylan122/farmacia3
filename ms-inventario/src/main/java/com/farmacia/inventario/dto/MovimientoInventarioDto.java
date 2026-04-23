package com.farmacia.inventario.dto;

import com.farmacia.inventario.model.TipoMovimiento;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import java.time.LocalDateTime;

public final class MovimientoInventarioDto {

    private MovimientoInventarioDto() {
    }

    public record Request(
            @NotNull(message = "El codigo del medicamento es obligatorio")
            @Positive(message = "El codigo del medicamento debe ser positivo")
            Long codigoMedicamento,
            @NotNull(message = "El tipo de movimiento es obligatorio")
            TipoMovimiento tipoMovimiento,
            @NotNull(message = "La cantidad es obligatoria")
            @Positive(message = "La cantidad debe ser positiva")
            Integer cantidad,
            @NotBlank(message = "El motivo es obligatorio")
            @Size(max = 200, message = "El motivo no puede exceder 200 caracteres")
            String motivo,
            @NotBlank(message = "El usuario responsable es obligatorio")
            @Size(max = 80, message = "El usuario responsable no puede exceder 80 caracteres")
            String usuarioResponsable
    ) {
    }

    public record Response(
            Long id,
            Long codigoMedicamento,
            TipoMovimiento tipoMovimiento,
            Integer cantidad,
            String motivo,
            String usuarioResponsable,
            LocalDateTime fechaMovimiento,
            Integer cantidadResultante,
            SolicitudCompraDto.Resumen solicitudCompraGenerada
    ) {
    }
}
