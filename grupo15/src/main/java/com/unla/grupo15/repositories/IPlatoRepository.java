package com.unla.grupo15.repositories;


import com.unla.grupo15.entities.Pedido;
import com.unla.grupo15.entities.Plato;
import com.unla.grupo15.entities.UnidadVenta;
import com.unla.grupo15.entities.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository("platoRepository")
public interface IPlatoRepository extends JpaRepository<Plato, Long> {

    public abstract Optional<Plato> findById(long id);

    public abstract List<Plato> findByUnidadVenta(UnidadVenta unidadVenta);

    List<Plato> findByUnidadVentaAndActivoTrue(UnidadVenta unidadVenta);

    @Query("""
            SELECT p FROM Plato p
            WHERE LOWER(p.nombrePlato) LIKE LOWER(CONCAT('%', :nombre, '%'))
              AND p.unidadVenta.idUnidadVenta = :unidadVentaId
              AND p.activo = :activo
            """)
    List<Plato> buscarPorFiltros(@Param("nombre") String nombre,
                                 @Param("unidadVentaId") long unidadVentaId,
                                 @Param("activo") boolean activo);

}
