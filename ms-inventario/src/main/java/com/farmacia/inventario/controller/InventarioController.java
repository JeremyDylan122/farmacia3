package com.farmacia.inventario.controller;

import com.farmacia.inventario.dto.InventarioDto;
import com.farmacia.inventario.dto.MovimientoInventarioDto;
import com.farmacia.inventario.dto.SolicitudCompraDto;
import com.farmacia.inventario.model.EstadoSolicitudCompra;
import com.farmacia.inventario.service.InventarioService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/inventarios")
public class InventarioController {

    private final InventarioService inventarioService;

    public InventarioController(InventarioService inventarioService) {
        this.inventarioService = inventarioService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InventarioDto.Response crear(@Valid @RequestBody InventarioDto.Request request) {
        return inventarioService.crear(request);
    }

    @GetMapping("/{codigoMedicamento}")
    public InventarioDto.Response obtenerPorCodigoMedicamento(@PathVariable Long codigoMedicamento) {
        return inventarioService.obtenerPorCodigoMedicamento(codigoMedicamento);
    }

    @GetMapping
    public List<InventarioDto.Response> listar() {
        return inventarioService.listar();
    }

    @GetMapping("/alertas/stock-bajo")
    public List<InventarioDto.Response> listarStockBajo() {
        return inventarioService.listarStockBajo();
    }

    @PostMapping("/movimientos")
    @ResponseStatus(HttpStatus.CREATED)
    public MovimientoInventarioDto.Response registrarMovimiento(@Valid @RequestBody MovimientoInventarioDto.Request request) {
        return inventarioService.registrarMovimiento(request);
    }

    @GetMapping("/{codigoMedicamento}/movimientos")
    public List<MovimientoInventarioDto.Response> listarMovimientos(@PathVariable Long codigoMedicamento) {
        return inventarioService.listarMovimientos(codigoMedicamento);
    }

    @GetMapping("/solicitudes-compra")
    public List<SolicitudCompraDto.Response> listarSolicitudes(
            @RequestParam(required = false) EstadoSolicitudCompra estado
    ) {
        return inventarioService.listarSolicitudes(estado);
    }

    @PatchMapping("/solicitudes-compra/{id}/estado")
    public SolicitudCompraDto.Response actualizarEstadoSolicitud(
            @PathVariable Long id,
            @Valid @RequestBody SolicitudCompraDto.EstadoRequest request
    ) {
        return inventarioService.actualizarEstadoSolicitud(id, request);
    }
}
