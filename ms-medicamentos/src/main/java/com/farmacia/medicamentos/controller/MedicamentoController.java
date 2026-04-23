package com.farmacia.medicamentos.controller;

import com.farmacia.medicamentos.dto.MedicamentoDto;
import com.farmacia.medicamentos.service.MedicamentoService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/medicamentos")
public class MedicamentoController {

    private final MedicamentoService medicamentoService;

    public MedicamentoController(MedicamentoService medicamentoService) {
        this.medicamentoService = medicamentoService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MedicamentoDto.Response crear(@Valid @RequestBody MedicamentoDto.Request request) {
        return medicamentoService.crear(request);
    }

    @PutMapping("/{codigo}")
    public MedicamentoDto.Response actualizar(@PathVariable Long codigo, @Valid @RequestBody MedicamentoDto.Request request) {
        return medicamentoService.actualizar(codigo, request);
    }

    @GetMapping("/{codigo}")
    public MedicamentoDto.Response obtenerPorCodigo(@PathVariable Long codigo) {
        return medicamentoService.obtenerPorCodigo(codigo);
    }

    @GetMapping
    public List<MedicamentoDto.Response> buscar(@RequestParam(required = false) String query) {
        return medicamentoService.buscar(query);
    }
}
