package com.unla.grupo15.dto.api;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record PlatoCreateRequest(
        @NotBlank(message = "El nombre del plato es obligatorio")
        String nombrePlato,

        @NotNull(message = "El precio de venta es obligatorio")
        @DecimalMin(value = "0.01", message = "El precio de venta debe ser mayor que cero")
        BigDecimal precioVenta,

        @NotNull(message = "El costo de producción es obligatorio")
        @DecimalMin(value = "0.01", message = "El costo de producción debe ser mayor que cero")
        BigDecimal costoProduccion,

        @NotNull(message = "La unidad de venta es obligatoria")
        @Positive(message = "La unidad de venta debe ser un identificador positivo")
        Long unidadVentaId
) {
}
