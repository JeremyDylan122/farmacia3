package com.farmacia.clientes.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public final class BeneficioDto {

    private BeneficioDto() {
    }

    public record Request(
            @NotNull(message = "El codigo del beneficio es obligatorio")
            @Positive(message = "El codigo del beneficio debe ser positivo")
            Long codigo,
            @NotBlank(message = "El nombre del beneficio es obligatorio")
            @Size(max = 120, message = "El nombre del beneficio no puede exceder 120 caracteres")
            String nombre,
            @NotNull(message = "El descuento es obligatorio")
            @Min(value = 0, message = "El descuento no puede ser menor que 0")
            @Max(value = 100, message = "El descuento no puede ser mayor que 100")
            Integer descuento
    ) {
    }

    public record Response(
            Long id,
            Long codigo,
            String nombre,
            Integer descuento
    ) {
    }
}
