package com.farmacia.clientes.repository;

import com.farmacia.clientes.model.Beneficio;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BeneficioRepository extends JpaRepository<Beneficio, Long> {

    Optional<Beneficio> findByCodigo(Long codigo);

    boolean existsByCodigo(Long codigo);

    List<Beneficio> findAllByOrderByNombreAsc();
}
