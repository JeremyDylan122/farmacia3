package com.farmacia.medicamentos.repository;

import com.farmacia.medicamentos.model.Medicamento;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MedicamentoRepository extends JpaRepository<Medicamento, Long> {

    Optional<Medicamento> findByCodigo(Long codigo);

    boolean existsByCodigo(Long codigo);

    List<Medicamento> findAllByOrderByNombreAsc();

    List<Medicamento> findByNombreContainingIgnoreCaseOrderByNombreAsc(String nombre);
}
