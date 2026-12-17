package com.unla.grupo15.services.implementation;

import com.unla.grupo15.entities.FoodTruck;
import com.unla.grupo15.entities.PuestoDesarmable;
import com.unla.grupo15.entities.UnidadVenta;
import com.unla.grupo15.entities.Usuario;
import com.unla.grupo15.repositories.IUnidadVentaRepository;
import com.unla.grupo15.services.IUnidadVentaService;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Service("unidadVentaService")
@SuppressWarnings("unused")
public class UnidadVentaService implements IUnidadVentaService {

    private final IUnidadVentaRepository unidadVentaRepository;
    private final ModelMapper modelMapper;

    public UnidadVentaService(IUnidadVentaRepository unidadVentaRepository, ModelMapper modelMapper) {
        this.unidadVentaRepository = unidadVentaRepository;
        this.modelMapper = modelMapper;
    }

    @Override
    public List<UnidadVenta> getAll() {
        return unidadVentaRepository.findAll();
    }

    @Override
    public List<UnidadVenta> buscarPorFiltros(
            String nombreComercial,
            String codigoUnico,
            String tipo) {
        String nombreNormalizado = nombreComercial.trim().toLowerCase(Locale.ROOT);
        String codigoNormalizado = codigoUnico.trim().toLowerCase(Locale.ROOT);
        return unidadVentaRepository.findAll().stream()
                .filter(unidad -> unidad.getNombreComercial().toLowerCase(Locale.ROOT)
                        .contains(nombreNormalizado))
                .filter(unidad -> unidad.getCodigoUnico().toLowerCase(Locale.ROOT)
                        .equals(codigoNormalizado))
                .filter(unidad -> coincideTipo(unidad, tipo))
                .toList();
    }

    @Override
    public Optional<UnidadVenta> findById(long id) {
        return unidadVentaRepository.findById(id);
    }

    @Override
    public UnidadVenta insertOrUpdate(UnidadVenta unidadVenta) {
        return unidadVentaRepository.save(unidadVenta);
    }

    @Override
    public void delete(long id) {
        unidadVentaRepository.deleteById(id);
    }

    @Override
    public UnidadVenta findByResponsableCargo(Usuario responsableCargo) {
        return unidadVentaRepository.findByResponsableCargo(responsableCargo);
    }

    @Override
    public BigDecimal calcularCanonDeUnidad(Long unidadId) {
        UnidadVenta unidad = unidadVentaRepository.findById(unidadId)
                .orElseThrow(() -> new RuntimeException("Unidad de venta no encontrada"));
        return unidad.calcularCanon();
    }

    private boolean coincideTipo(UnidadVenta unidad, String tipo) {
        return switch (tipo) {
            case "FOODTRUCK" -> unidad instanceof FoodTruck;
            case "PUESTO" -> unidad instanceof PuestoDesarmable;
            default -> false;
        };
    }

}
