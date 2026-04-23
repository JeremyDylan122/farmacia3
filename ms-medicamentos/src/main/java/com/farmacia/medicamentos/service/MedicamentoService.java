package com.farmacia.medicamentos.service;

import com.farmacia.medicamentos.dto.MedicamentoDto;
import com.farmacia.medicamentos.exception.BusinessException;
import com.farmacia.medicamentos.exception.ResourceNotFoundException;
import com.farmacia.medicamentos.model.Medicamento;
import com.farmacia.medicamentos.model.Receta;
import com.farmacia.medicamentos.repository.MedicamentoRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class MedicamentoService {

    private static final Logger log = LoggerFactory.getLogger(MedicamentoService.class);

    private final MedicamentoRepository medicamentoRepository;
    private final RecetaService recetaService;

    public MedicamentoService(MedicamentoRepository medicamentoRepository, RecetaService recetaService) {
        this.medicamentoRepository = medicamentoRepository;
        this.recetaService = recetaService;
    }

    @Transactional
    public MedicamentoDto.Response crear(MedicamentoDto.Request request) {
        if (medicamentoRepository.existsByCodigo(request.codigo())) {
            throw new BusinessException("Ya existe un medicamento con el codigo " + request.codigo());
        }

        Medicamento medicamento = new Medicamento();
        aplicarCambios(medicamento, request);

        Medicamento saved = medicamentoRepository.save(medicamento);
        log.info("Medicamento creado con codigo {} y nombre {}", saved.getCodigo(), saved.getNombre());
        return toResponse(saved);
    }

    @Transactional
    public MedicamentoDto.Response actualizar(Long codigo, MedicamentoDto.Request request) {
        Medicamento medicamento = medicamentoRepository.findByCodigo(codigo)
                .orElseThrow(() -> new ResourceNotFoundException("No existe medicamento con codigo " + codigo));

        if (!medicamento.getCodigo().equals(request.codigo()) && medicamentoRepository.existsByCodigo(request.codigo())) {
            throw new BusinessException("No se puede actualizar el medicamento porque el codigo " + request.codigo() + " ya existe");
        }

        aplicarCambios(medicamento, request);

        Medicamento updated = medicamentoRepository.save(medicamento);
        log.info("Medicamento actualizado con codigo {}", updated.getCodigo());
        return toResponse(updated);
    }

    @Transactional(readOnly = true)
    public MedicamentoDto.Response obtenerPorCodigo(Long codigo) {
        Medicamento medicamento = medicamentoRepository.findByCodigo(codigo)
                .orElseThrow(() -> new ResourceNotFoundException("No existe medicamento con codigo " + codigo));
        return toResponse(medicamento);
    }

    @Transactional(readOnly = true)
    public List<MedicamentoDto.Response> buscar(String query) {
        List<Medicamento> resultados = new ArrayList<>();
        if (query == null || query.isBlank()) {
            resultados.addAll(medicamentoRepository.findAllByOrderByNombreAsc());
        } else {
            resultados.addAll(medicamentoRepository.findByNombreContainingIgnoreCaseOrderByNombreAsc(query));
            try {
                Long codigo = Long.parseLong(query.trim());
                medicamentoRepository.findByCodigo(codigo).ifPresent(resultados::add);
            } catch (NumberFormatException ignored) {
                log.debug("La busqueda [{}] no es un codigo numerico", query);
            }
        }

        Map<Long, Medicamento> sinDuplicados = new LinkedHashMap<>();
        resultados.forEach(medicamento -> sinDuplicados.put(medicamento.getCodigo(), medicamento));
        return sinDuplicados.values().stream().map(this::toResponse).toList();
    }

    private void aplicarCambios(Medicamento medicamento, MedicamentoDto.Request request) {
        medicamento.setCodigo(request.codigo());
        medicamento.setNombre(request.nombre().trim());
        medicamento.setCantidadComprimidos(request.cantidadComprimidos());

        Receta receta = request.recetaId() != null ? recetaService.obtenerEntidadPorId(request.recetaId()) : null;
        medicamento.setReceta(receta);
    }

    private MedicamentoDto.Response toResponse(Medicamento medicamento) {
        MedicamentoDto.RecetaResumen recetaResumen = medicamento.getReceta() == null
                ? null
                : new MedicamentoDto.RecetaResumen(
                        medicamento.getReceta().getId(),
                        medicamento.getReceta().getCodigo(),
                        medicamento.getReceta().getTipoReceta().name()
                );

        return new MedicamentoDto.Response(
                medicamento.getId(),
                medicamento.getCodigo(),
                medicamento.getNombre(),
                medicamento.getCantidadComprimidos(),
                medicamento.getReceta() != null,
                recetaResumen
        );
    }
}
