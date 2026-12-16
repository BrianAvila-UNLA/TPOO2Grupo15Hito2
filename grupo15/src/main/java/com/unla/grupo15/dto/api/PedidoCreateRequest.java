package com.unla.grupo15.dto.api;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.util.Map;

public record PedidoCreateRequest(
        @NotNull(message = "La unidad de venta es obligatoria")
        @Positive(message = "La unidad de venta debe ser un identificador positivo")
        Long unidadVentaId,

        @NotEmpty(message = "El pedido debe incluir al menos un plato")
        Map<
                @NotNull @Positive Long,
                @NotNull @Positive Long
                > productos
) {
}
