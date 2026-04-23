package com.farmacia.medicamentos.controller;

import com.farmacia.medicamentos.dto.RecetaDto;
import com.farmacia.medicamentos.service.RecetaService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/recetas")
public class RecetaController {

    private final RecetaService recetaService;

    public RecetaController(RecetaService recetaService) {
        this.recetaService = recetaService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RecetaDto.Response crear(@Valid @RequestBody RecetaDto.Request request) {
        return recetaService.crear(request);
    }

    @PutMapping("/{codigo}")
    public RecetaDto.Response actualizar(@PathVariable String codigo, @Valid @RequestBody RecetaDto.Request request) {
        return recetaService.actualizar(codigo, request);
    }

    @GetMapping("/{codigo}")
    public RecetaDto.Response obtenerPorCodigo(@PathVariable String codigo) {
        return recetaService.obtenerPorCodigo(codigo);
    }

    @GetMapping
    public List<RecetaDto.Response> listar() {
        return recetaService.listar();
    }
}
