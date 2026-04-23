package com.farmacia.clientes.service;

import com.farmacia.clientes.dto.ClienteDto;
import com.farmacia.clientes.exception.BusinessException;
import com.farmacia.clientes.exception.ResourceNotFoundException;
import com.farmacia.clientes.model.Beneficio;
import com.farmacia.clientes.model.Cliente;
import com.farmacia.clientes.model.TipoSalud;
import com.farmacia.clientes.repository.ClienteRepository;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClienteService {

    private static final Logger log = LoggerFactory.getLogger(ClienteService.class);

    private final ClienteRepository clienteRepository;
    private final BeneficioService beneficioService;

    public ClienteService(ClienteRepository clienteRepository, BeneficioService beneficioService) {
        this.clienteRepository = clienteRepository;
        this.beneficioService = beneficioService;
    }

    @Transactional
    public ClienteDto.Response crear(ClienteDto.Request request) {
        if (clienteRepository.existsByRutAndDv(request.rut(), normalizeDv(request.dv()))) {
            throw new BusinessException("Ya existe un cliente con rut " + request.rut() + "-" + normalizeDv(request.dv()));
        }

        Cliente cliente = new Cliente();
        aplicarCambios(cliente, request);

        Cliente saved = clienteRepository.save(cliente);
        log.info("Cliente creado con rut {}-{}", saved.getRut(), saved.getDv());
        return toResponse(saved);
    }

    @Transactional
    public ClienteDto.Response actualizar(String rut, String dv, ClienteDto.Request request) {
        Cliente cliente = clienteRepository.findByRutAndDv(rut, normalizeDv(dv))
                .orElseThrow(() -> new ResourceNotFoundException("No existe cliente con rut " + rut + "-" + normalizeDv(dv)));

        String nuevoDv = normalizeDv(request.dv());
        boolean cambioRut = !cliente.getRut().equals(request.rut()) || !cliente.getDv().equals(nuevoDv);
        if (cambioRut && clienteRepository.existsByRutAndDv(request.rut(), nuevoDv)) {
            throw new BusinessException("No se puede actualizar el cliente porque el rut " + request.rut() + "-" + nuevoDv + " ya existe");
        }

        aplicarCambios(cliente, request);

        Cliente updated = clienteRepository.save(cliente);
        log.info("Cliente actualizado con rut {}-{}", updated.getRut(), updated.getDv());
        return toResponse(updated);
    }

    @Transactional(readOnly = true)
    public ClienteDto.Response obtenerPorRut(String rut, String dv) {
        Cliente cliente = clienteRepository.findByRutAndDv(rut, normalizeDv(dv))
                .orElseThrow(() -> new ResourceNotFoundException("No existe cliente con rut " + rut + "-" + normalizeDv(dv)));
        return toResponse(cliente);
    }

    @Transactional(readOnly = true)
    public ClienteDto.DescuentoResponse obtenerResumenDescuento(String rut, String dv) {
        Cliente cliente = clienteRepository.findByRutAndDv(rut, normalizeDv(dv))
                .orElseThrow(() -> new ResourceNotFoundException("No existe cliente con rut " + rut + "-" + normalizeDv(dv)));

        boolean aplica = cliente.getBeneficio() != null;
        Integer descuento = aplica ? cliente.getBeneficio().getDescuento() : 0;
        String beneficio = aplica ? cliente.getBeneficio().getNombre() : "Sin beneficio";

        return new ClienteDto.DescuentoResponse(
                cliente.getRut() + "-" + cliente.getDv(),
                cliente.getNombre(),
                cliente.getTipoSalud().name(),
                aplica,
                descuento,
                beneficio
        );
    }

    @Transactional(readOnly = true)
    public List<ClienteDto.Response> buscar(String query, TipoSalud salud) {
        List<Cliente> resultados = new ArrayList<>();

        if ((query == null || query.isBlank()) && salud == null) {
            resultados.addAll(clienteRepository.findAllByOrderByNombreAsc());
        } else if (query != null && !query.isBlank() && salud != null) {
            resultados.addAll(clienteRepository.findByNombreContainingIgnoreCaseAndTipoSaludOrderByNombreAsc(query, salud));
            resultados.addAll(clienteRepository.findByRutContainingOrderByNombreAsc(query).stream()
                    .filter(cliente -> cliente.getTipoSalud() == salud)
                    .toList());
        } else if (query != null && !query.isBlank()) {
            resultados.addAll(clienteRepository.findByNombreContainingIgnoreCaseOrderByNombreAsc(query));
            resultados.addAll(clienteRepository.findByRutContainingOrderByNombreAsc(query));
        } else {
            resultados.addAll(clienteRepository.findByTipoSaludOrderByNombreAsc(salud));
        }

        Map<String, Cliente> sinDuplicados = new LinkedHashMap<>();
        resultados.forEach(cliente -> sinDuplicados.put(cliente.getRut() + "-" + cliente.getDv(), cliente));
        return sinDuplicados.values().stream().map(this::toResponse).toList();
    }

    private void aplicarCambios(Cliente cliente, ClienteDto.Request request) {
        cliente.setRut(request.rut().trim());
        cliente.setDv(normalizeDv(request.dv()));
        cliente.setNombre(request.nombre().trim());
        cliente.setTipoSalud(request.tipoSalud());
        cliente.setEdad(request.edad());

        Beneficio beneficio = request.beneficioId() != null ? beneficioService.obtenerEntidadPorId(request.beneficioId()) : null;
        cliente.setBeneficio(beneficio);
    }

    private String normalizeDv(String dv) {
        return dv.trim().toUpperCase();
    }

    private ClienteDto.Response toResponse(Cliente cliente) {
        ClienteDto.BeneficioResumen beneficioResumen = cliente.getBeneficio() == null
                ? null
                : new ClienteDto.BeneficioResumen(
                        cliente.getBeneficio().getId(),
                        cliente.getBeneficio().getCodigo(),
                        cliente.getBeneficio().getNombre(),
                        cliente.getBeneficio().getDescuento()
                );

        return new ClienteDto.Response(
                cliente.getId(),
                cliente.getRut(),
                cliente.getDv(),
                cliente.getNombre(),
                cliente.getTipoSalud(),
                cliente.getEdad(),
                beneficioResumen
        );
    }
}
