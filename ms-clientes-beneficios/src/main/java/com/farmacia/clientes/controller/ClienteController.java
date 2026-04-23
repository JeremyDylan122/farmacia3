package com.farmacia.clientes.controller;

import com.farmacia.clientes.dto.ClienteDto;
import com.farmacia.clientes.model.TipoSalud;
import com.farmacia.clientes.service.ClienteService;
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
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService clienteService;

    public ClienteController(ClienteService clienteService) {
        this.clienteService = clienteService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClienteDto.Response crear(@Valid @RequestBody ClienteDto.Request request) {
        return clienteService.crear(request);
    }

    @PutMapping("/{rut}/{dv}")
    public ClienteDto.Response actualizar(
            @PathVariable String rut,
            @PathVariable String dv,
            @Valid @RequestBody ClienteDto.Request request
    ) {
        return clienteService.actualizar(rut, dv, request);
    }

    @GetMapping("/{rut}/{dv}")
    public ClienteDto.Response obtenerPorRut(@PathVariable String rut, @PathVariable String dv) {
        return clienteService.obtenerPorRut(rut, dv);
    }

    @GetMapping("/{rut}/{dv}/descuento")
    public ClienteDto.DescuentoResponse obtenerDescuento(@PathVariable String rut, @PathVariable String dv) {
        return clienteService.obtenerResumenDescuento(rut, dv);
    }

    @GetMapping
    public List<ClienteDto.Response> buscar(
            @RequestParam(required = false) String query,
            @RequestParam(required = false) TipoSalud salud
    ) {
        return clienteService.buscar(query, salud);
    }
}
