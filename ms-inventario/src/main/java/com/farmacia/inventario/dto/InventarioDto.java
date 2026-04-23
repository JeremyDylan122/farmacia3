package com.farmacia.inventario.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

public final class InventarioDto {

    private InventarioDto() {
    }

    public record Request(
            @NotNull(message = "El codigo del medicamento es obligatorio")
            @Positive(message = "El codigo del medicamento debe ser positivo")
            Long codigoMedicamento,
            @NotNull(message = "La cantidad inicial es obligatoria")
            @PositiveOrZero(message = "La cantidad inicial no puede ser negativa")
            Integer cantidadInicial,
            @NotNull(message = "El stock minimo es obligatorio")
            @Positive(message = "El stock minimo debe ser positivo")
            Integer stockMinimo
    ) {
    }

    public record Response(
            Long id,
            Long codigoMedicamento,
            String nombreMedicamento,
            Integer cantidadDisponible,
            Integer stockMinimo,
            boolean alertaStockBajo
    ) {
    }
}
