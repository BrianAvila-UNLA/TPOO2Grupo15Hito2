package com.unla.grupo15.dto.api;

import com.unla.grupo15.entities.UnidadVenta;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;

public record UnidadVentaCreateRequest(
        @NotBlank(message = "El tipo de unidad de venta es obligatorio")
        @Pattern(regexp = "FOODTRUCK|PUESTO",
                message = "El tipo debe ser FOODTRUCK o PUESTO")
        String tipo,

        @NotBlank(message = "El nombre comercial es obligatorio")
        String nombreComercial,

        @Positive(message = "La superficie debe ser mayor que cero")
        long superficie,

        @NotBlank(message = "El código único es obligatorio")
        @Pattern(regexp = UnidadVenta.FORMATO_CODIGO_UNICO,
                message = "El código debe tener 10 caracteres: letras, números o guiones")
        String codigoUnico,

        @NotNull(message = "El festival es obligatorio")
        @Positive(message = "El festival debe ser un identificador positivo")
        Long festivalId,

        String patente,

        boolean conexionElectrica,

        long cantidadCarpas,

        long tiempoMontaje
) {
}
