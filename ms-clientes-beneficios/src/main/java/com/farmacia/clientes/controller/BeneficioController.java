package com.farmacia.clientes.controller;

import com.farmacia.clientes.dto.BeneficioDto;
import com.farmacia.clientes.service.BeneficioService;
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
@RequestMapping("/api/beneficios")
public class BeneficioController {

    private final BeneficioService beneficioService;

    public BeneficioController(BeneficioService beneficioService) {
        this.beneficioService = beneficioService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BeneficioDto.Response crear(@Valid @RequestBody BeneficioDto.Request request) {
        return beneficioService.crear(request);
    }

    @PutMapping("/{codigo}")
    public BeneficioDto.Response actualizar(@PathVariable Long codigo, @Valid @RequestBody BeneficioDto.Request request) {
        return beneficioService.actualizar(codigo, request);
    }

    @GetMapping("/{codigo}")
    public BeneficioDto.Response obtenerPorCodigo(@PathVariable Long codigo) {
        return beneficioService.obtenerPorCodigo(codigo);
    }

    @GetMapping
    public List<BeneficioDto.Response> listar() {
        return beneficioService.listar();
    }
}
