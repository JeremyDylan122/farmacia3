package com.farmacia.inventario.repository;

import com.farmacia.inventario.model.MovimientoInventario;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovimientoInventarioRepository extends JpaRepository<MovimientoInventario, Long> {

    List<MovimientoInventario> findByInventarioCodigoMedicamentoOrderByFechaMovimientoDesc(Long codigoMedicamento);
}
