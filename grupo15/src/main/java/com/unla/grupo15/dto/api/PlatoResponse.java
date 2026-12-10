package com.unla.grupo15.dto.api;

import java.math.BigDecimal;

public record PlatoResponse(
        Long id,
        String nombrePlato,
        BigDecimal precioVenta,
        BigDecimal costoProduccion,
        boolean activo,
        Long unidadVentaId
) {
}
