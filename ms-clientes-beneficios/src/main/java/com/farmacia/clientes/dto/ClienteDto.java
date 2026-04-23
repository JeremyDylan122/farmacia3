package com.farmacia.clientes.dto;

import com.farmacia.clientes.model.TipoSalud;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public final class ClienteDto {

    private ClienteDto() {
    }

    public record Request(
            @NotBlank(message = "El rut es obligatorio")
            @Pattern(regexp = "\\d{7,8}", message = "El rut debe contener 7 u 8 digitos")
            String rut,
            @NotBlank(message = "El digito verificador es obligatorio")
            @Pattern(regexp = "[0-9Kk]", message = "El digito verificador debe ser numerico o K")
            String dv,
            @NotBlank(message = "El nombre del cliente es obligatorio")
            @Size(max = 120, message = "El nombre del cliente no puede exceder 120 caracteres")
            String nombre,
            @NotNull(message = "El tipo de salud es obligatorio")
            TipoSalud tipoSalud,
            @NotNull(message = "La edad es obligatoria")
            @Min(value = 0, message = "La edad no puede ser negativa")
            @Max(value = 120, message = "La edad no puede ser mayor a 120")
            Integer edad,
            Long beneficioId
    ) {
    }

    public record Response(
            Long id,
            String rut,
            String dv,
            String nombre,
            TipoSalud tipoSalud,
            Integer edad,
            BeneficioResumen beneficio
    ) {
    }

    public record BeneficioResumen(
            Long id,
            Long codigo,
            String nombre,
            Integer descuento
    ) {
    }

    public record DescuentoResponse(
            String rutCompleto,
            String nombreCliente,
            String salud,
            boolean aplicaDescuento,
            Integer porcentajeDescuento,
            String beneficio
    ) {
    }
}
