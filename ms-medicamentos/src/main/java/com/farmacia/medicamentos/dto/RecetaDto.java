package com.farmacia.medicamentos.dto;

import com.farmacia.medicamentos.model.TipoReceta;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.util.List;

public final class RecetaDto {

    private RecetaDto() {
    }

    public record Request(
            @NotBlank(message = "El codigo de receta es obligatorio")
            @Pattern(regexp = "\\d{3}", message = "El codigo de receta debe tener exactamente 3 digitos")
            String codigo,
            @NotNull(message = "El tipo de receta es obligatorio")
            TipoReceta tipoReceta
    ) {
    }

    public record Response(
            Long id,
            String codigo,
            TipoReceta tipoReceta,
            List<Long> medicamentosAsociados
    ) {
    }
}
