package com.unla.grupo15.dto.api;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record PedidoResponse(
        Long id,
        LocalDate fechaPedido,
        Long unidadVentaId,
        Long festivalId,
        BigDecimal total,
        List<PedidoItemResponse> productos
) {
}
