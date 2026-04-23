package com.farmacia.medicamentos.service;

import com.farmacia.medicamentos.dto.RecetaDto;
import com.farmacia.medicamentos.exception.BusinessException;
import com.farmacia.medicamentos.exception.ResourceNotFoundException;
import com.farmacia.medicamentos.model.Receta;
import com.farmacia.medicamentos.repository.RecetaRepository;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RecetaService {

    private static final Logger log = LoggerFactory.getLogger(RecetaService.class);

    private final RecetaRepository recetaRepository;

    public RecetaService(RecetaRepository recetaRepository) {
        this.recetaRepository = recetaRepository;
    }

    @Transactional
    public RecetaDto.Response crear(RecetaDto.Request request) {
        if (recetaRepository.existsByCodigo(request.codigo())) {
            throw new BusinessException("Ya existe una receta con el codigo " + request.codigo());
        }

        Receta receta = new Receta();
        receta.setCodigo(request.codigo());
        receta.setTipoReceta(request.tipoReceta());

        Receta saved = recetaRepository.save(receta);
        log.info("Receta creada con codigo {} y tipo {}", saved.getCodigo(), saved.getTipoReceta());
        return toResponse(saved);
    }

    @Transactional
    public RecetaDto.Response actualizar(String codigo, RecetaDto.Request request) {
        Receta receta = recetaRepository.findByCodigo(codigo)
                .orElseThrow(() -> new ResourceNotFoundException("No existe receta con codigo " + codigo));

        if (!receta.getCodigo().equals(request.codigo()) && recetaRepository.existsByCodigo(request.codigo())) {
            throw new BusinessException("No se puede actualizar la receta porque el codigo " + request.codigo() + " ya existe");
        }

        receta.setCodigo(request.codigo());
        receta.setTipoReceta(request.tipoReceta());

        Receta updated = recetaRepository.save(receta);
        log.info("Receta actualizada a codigo {}", updated.getCodigo());
        return toResponse(updated);
    }

    @Transactional(readOnly = true)
    public RecetaDto.Response obtenerPorCodigo(String codigo) {
        Receta receta = recetaRepository.findByCodigo(codigo)
                .orElseThrow(() -> new ResourceNotFoundException("No existe receta con codigo " + codigo));
        return toResponse(receta);
    }

    @Transactional(readOnly = true)
    public List<RecetaDto.Response> listar() {
        return recetaRepository.findAllByOrderByCodigoAsc()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public Receta obtenerEntidadPorId(Long recetaId) {
        return recetaRepository.findById(recetaId)
                .orElseThrow(() -> new ResourceNotFoundException("No existe receta con id " + recetaId));
    }

    private RecetaDto.Response toResponse(Receta receta) {
        List<Long> medicamentos = receta.getMedicamentos()
                .stream()
                .map(medicamento -> medicamento.getCodigo())
                .sorted()
                .toList();

        return new RecetaDto.Response(
                receta.getId(),
                receta.getCodigo(),
                receta.getTipoReceta(),
                medicamentos
        );
    }
}
