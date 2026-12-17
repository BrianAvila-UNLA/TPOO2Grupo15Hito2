package com.unla.grupo15.dto.api;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.time.LocalDate;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record UnidadVentaResponse(
        Long id,
        String tipo,
        String nombreComercial,
        long superficie,
        String codigoUnico,
        LocalDate fechaCreacion,
        Long festivalId,
        String patente,
        Boolean conexionElectrica,
        Long cantidadCarpas,
        Long tiempoMontaje
) {
}
