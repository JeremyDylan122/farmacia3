package com.farmacia.clientes.repository;

import com.farmacia.clientes.model.Cliente;
import com.farmacia.clientes.model.TipoSalud;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    Optional<Cliente> findByRutAndDv(String rut, String dv);

    boolean existsByRutAndDv(String rut, String dv);

    List<Cliente> findAllByOrderByNombreAsc();

    List<Cliente> findByNombreContainingIgnoreCaseOrderByNombreAsc(String nombre);

    List<Cliente> findByRutContainingOrderByNombreAsc(String rut);

    List<Cliente> findByTipoSaludOrderByNombreAsc(TipoSalud tipoSalud);

    List<Cliente> findByNombreContainingIgnoreCaseAndTipoSaludOrderByNombreAsc(String nombre, TipoSalud tipoSalud);
}
