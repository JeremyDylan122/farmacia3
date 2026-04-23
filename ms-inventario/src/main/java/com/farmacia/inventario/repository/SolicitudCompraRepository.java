package com.farmacia.inventario.repository;

import com.farmacia.inventario.model.EstadoSolicitudCompra;
import com.farmacia.inventario.model.Inventario;
import com.farmacia.inventario.model.SolicitudCompra;
import java.util.Collection;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SolicitudCompraRepository extends JpaRepository<SolicitudCompra, Long> {

    boolean existsByInventarioAndEstadoIn(Inventario inventario, Collection<EstadoSolicitudCompra> estados);

    List<SolicitudCompra> findAllByOrderByFechaCreacionDesc();

    List<SolicitudCompra> findByEstadoOrderByFechaCreacionDesc(EstadoSolicitudCompra estado);
}
