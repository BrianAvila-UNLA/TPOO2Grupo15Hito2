package com.unla.grupo15.dto.api;

import java.math.BigDecimal;

public record PedidoItemResponse(
        Long platoId,
        String nombrePlato,
        long cantidad,
        BigDecimal subtotal
) {
}
