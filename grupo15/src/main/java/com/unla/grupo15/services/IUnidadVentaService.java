package com.unla.grupo15.services;

import com.unla.grupo15.entities.UnidadVenta;
import com.unla.grupo15.entities.Usuario;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

public interface IUnidadVentaService {

    List<UnidadVenta> getAll();

    List<UnidadVenta> buscarPorFiltros(
            String nombreComercial,
            long superficieMin,
            long superficieMax,
            String tipo);

    Optional<UnidadVenta> findById(long id);

    UnidadVenta findByResponsableCargo(Usuario responsableCargo);

    UnidadVenta insertOrUpdate(UnidadVenta unidadVenta);

    void delete(long id);

    BigDecimal calcularCanonDeUnidad(Long unidadId);

}
