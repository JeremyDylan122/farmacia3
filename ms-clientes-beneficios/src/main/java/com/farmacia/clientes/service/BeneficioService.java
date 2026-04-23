package com.farmacia.clientes.service;

import com.farmacia.clientes.dto.BeneficioDto;
import com.farmacia.clientes.exception.BusinessException;
import com.farmacia.clientes.exception.ResourceNotFoundException;
import com.farmacia.clientes.model.Beneficio;
import com.farmacia.clientes.repository.BeneficioRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class BeneficioService {

    private static final Logger log = LoggerFactory.getLogger(BeneficioService.class);

    private final BeneficioRepository beneficioRepository;

    public BeneficioService(BeneficioRepository beneficioRepository) {
        this.beneficioRepository = beneficioRepository;
    }

    @Transactional
    public BeneficioDto.Response crear(BeneficioDto.Request request) {
        if (beneficioRepository.existsByCodigo(request.codigo())) {
            throw new BusinessException("Ya existe un beneficio con el codigo " + request.codigo());
        }

        Beneficio beneficio = new Beneficio();
        beneficio.setCodigo(request.codigo());
        beneficio.setNombre(request.nombre().trim());
        beneficio.setDescuento(request.descuento());

        Beneficio saved = beneficioRepository.save(beneficio);
        log.info("Beneficio creado con codigo {} y descuento {}%", saved.getCodigo(), saved.getDescuento());
        return toResponse(saved);
    }

    @Transactional
    public BeneficioDto.Response actualizar(Long codigo, BeneficioDto.Request request) {
        Beneficio beneficio = beneficioRepository.findByCodigo(codigo)
                .orElseThrow(() -> new ResourceNotFoundException("No existe beneficio con codigo " + codigo));

        if (!beneficio.getCodigo().equals(request.codigo()) && beneficioRepository.existsByCodigo(request.codigo())) {
            throw new BusinessException("No se puede actualizar el beneficio porque el codigo " + request.codigo() + " ya existe");
        }

        beneficio.setCodigo(request.codigo());
        beneficio.setNombre(request.nombre().trim());
        beneficio.setDescuento(request.descuento());

        Beneficio updated = beneficioRepository.save(beneficio);
        log.info("Beneficio actualizado con codigo {}", updated.getCodigo());
        return toResponse(updated);
    }

    @Transactional(readOnly = true)
    public BeneficioDto.Response obtenerPorCodigo(Long codigo) {
        return beneficioRepository.findByCodigo(codigo)
                .map(this::toResponse)
                .orElseThrow(() -> new ResourceNotFoundException("No existe beneficio con codigo " + codigo));
    }

    @Transactional(readOnly = true)
    public List<BeneficioDto.Response> listar() {
        return beneficioRepository.findAllByOrderByNombreAsc().stream().map(this::toResponse).toList();
    }

    @Transactional(readOnly = true)
    public Beneficio obtenerEntidadPorId(Long beneficioId) {
        return beneficioRepository.findById(beneficioId)
                .orElseThrow(() -> new ResourceNotFoundException("No existe beneficio con id " + beneficioId));
    }

    private BeneficioDto.Response toResponse(Beneficio beneficio) {
        return new BeneficioDto.Response(
                beneficio.getId(),
                beneficio.getCodigo(),
                beneficio.getNombre(),
                beneficio.getDescuento()
        );
    }
}
