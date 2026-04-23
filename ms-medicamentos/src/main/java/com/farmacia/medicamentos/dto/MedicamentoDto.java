package com.farmacia.medicamentos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public final class MedicamentoDto {

    private MedicamentoDto() {
    }

    public record Request(
            @NotNull(message = "El codigo del medicamento es obligatorio")
            @Positive(message = "El codigo del medicamento debe ser positivo")
            Long codigo,
            @NotBlank(message = "El nombre del medicamento es obligatorio")
            @Size(max = 120, message = "El nombre del medicamento no puede exceder 120 caracteres")
            String nombre,
            @NotNull(message = "La cantidad de comprimidos es obligatoria")
            @Positive(message = "La cantidad de comprimidos debe ser positiva")
            Integer cantidadComprimidos,
            Long recetaId
    ) {
    }

    public record Response(
            Long id,
            Long codigo,
            String nombre,
            Integer cantidadComprimidos,
            boolean requiereReceta,
            RecetaResumen receta
    ) {
    }

    public record RecetaResumen(
            Long id,
            String codigo,
            String tipoReceta
    ) {
    }
}
