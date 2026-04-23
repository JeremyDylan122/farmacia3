package com.farmacia.medicamentos.repository;

import com.farmacia.medicamentos.model.Receta;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RecetaRepository extends JpaRepository<Receta, Long> {

    Optional<Receta> findByCodigo(String codigo);

    boolean existsByCodigo(String codigo);

    List<Receta> findAllByOrderByCodigoAsc();
}
