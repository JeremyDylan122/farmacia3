package com.farmacia.inventario.repository;

import com.farmacia.inventario.model.Inventario;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InventarioRepository extends JpaRepository<Inventario, Long> {

    Optional<Inventario> findByCodigoMedicamento(Long codigoMedicamento);

    boolean existsByCodigoMedicamento(Long codigoMedicamento);

    List<Inventario> findAllByOrderByCodigoMedicamentoAsc();

    List<Inventario> findByAlertaStockBajoTrueOrderByCantidadDisponibleAsc();
}
