package com.farmacia.inventario.service;

import com.farmacia.inventario.client.MedicamentosClient;
import com.farmacia.inventario.dto.InventarioDto;
import com.farmacia.inventario.dto.MovimientoInventarioDto;
import com.farmacia.inventario.dto.SolicitudCompraDto;
import com.farmacia.inventario.exception.BusinessException;
import com.farmacia.inventario.exception.ResourceNotFoundException;
import com.farmacia.inventario.model.EstadoSolicitudCompra;
import com.farmacia.inventario.model.Inventario;
import com.farmacia.inventario.model.MovimientoInventario;
import com.farmacia.inventario.model.SolicitudCompra;
import com.farmacia.inventario.model.TipoMovimiento;
import com.farmacia.inventario.repository.InventarioRepository;
import com.farmacia.inventario.repository.MovimientoInventarioRepository;
import com.farmacia.inventario.repository.SolicitudCompraRepository;
import feign.FeignException;
import java.time.LocalDateTime;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class InventarioService {

    private static final Logger log = LoggerFactory.getLogger(InventarioService.class);

    private final InventarioRepository inventarioRepository;
    private final MovimientoInventarioRepository movimientoInventarioRepository;
    private final SolicitudCompraRepository solicitudCompraRepository;
    private final MedicamentosClient medicamentosClient;

    public InventarioService(
            InventarioRepository inventarioRepository,
            MovimientoInventarioRepository movimientoInventarioRepository,
            SolicitudCompraRepository solicitudCompraRepository,
            MedicamentosClient medicamentosClient
    ) {
        this.inventarioRepository = inventarioRepository;
        this.movimientoInventarioRepository = movimientoInventarioRepository;
        this.solicitudCompraRepository = solicitudCompraRepository;
        this.medicamentosClient = medicamentosClient;
    }

    @Transactional
    public InventarioDto.Response crear(InventarioDto.Request request) {
        if (inventarioRepository.existsByCodigoMedicamento(request.codigoMedicamento())) {
            throw new BusinessException("Ya existe inventario para el medicamento " + request.codigoMedicamento());
        }

        MedicamentosClient.MedicamentoResponse medicamento = validarMedicamento(request.codigoMedicamento());

        Inventario inventario = new Inventario();
        inventario.setCodigoMedicamento(request.codigoMedicamento());
        inventario.setCantidadDisponible(request.cantidadInicial());
        inventario.setStockMinimo(request.stockMinimo());
        inventario.setAlertaStockBajo(request.cantidadInicial() <= request.stockMinimo());

        Inventario saved = inventarioRepository.save(inventario);
        if (saved.isAlertaStockBajo()) {
            generarSolicitudSiCorresponde(saved, "Creacion de inventario con stock inicial bajo");
        }

        log.info("Inventario creado para medicamento {} con stock {}", saved.getCodigoMedicamento(), saved.getCantidadDisponible());
        return toInventarioResponse(saved, medicamento.nombre());
    }

    @Transactional(readOnly = true)
    public InventarioDto.Response obtenerPorCodigoMedicamento(Long codigoMedicamento) {
        Inventario inventario = inventarioRepository.findByCodigoMedicamento(codigoMedicamento)
                .orElseThrow(() -> new ResourceNotFoundException("No existe inventario para el medicamento " + codigoMedicamento));
        return toInventarioResponse(inventario, obtenerNombreMedicamento(codigoMedicamento));
    }

    @Transactional(readOnly = true)
    public List<InventarioDto.Response> listar() {
        return inventarioRepository.findAllByOrderByCodigoMedicamentoAsc()
                .stream()
                .map(inventario -> toInventarioResponse(inventario, obtenerNombreMedicamento(inventario.getCodigoMedicamento())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<InventarioDto.Response> listarStockBajo() {
        return inventarioRepository.findByAlertaStockBajoTrueOrderByCantidadDisponibleAsc()
                .stream()
                .map(inventario -> toInventarioResponse(inventario, obtenerNombreMedicamento(inventario.getCodigoMedicamento())))
                .toList();
    }

    @Transactional
    public MovimientoInventarioDto.Response registrarMovimiento(MovimientoInventarioDto.Request request) {
        Inventario inventario = inventarioRepository.findByCodigoMedicamento(request.codigoMedicamento())
                .orElseThrow(() -> new ResourceNotFoundException("No existe inventario para el medicamento " + request.codigoMedicamento()));

        validarMedicamento(request.codigoMedicamento());
        ajustarStock(inventario, request.tipoMovimiento(), request.cantidad());

        MovimientoInventario movimiento = new MovimientoInventario();
        movimiento.setInventario(inventario);
        movimiento.setTipoMovimiento(request.tipoMovimiento());
        movimiento.setCantidad(request.cantidad());
        movimiento.setMotivo(request.motivo().trim());
        movimiento.setUsuarioResponsable(request.usuarioResponsable().trim());
        movimiento.setFechaMovimiento(LocalDateTime.now());

        inventarioRepository.save(inventario);
        MovimientoInventario savedMovement = movimientoInventarioRepository.save(movimiento);

        SolicitudCompra solicitudGenerada = inventario.isAlertaStockBajo()
                ? generarSolicitudSiCorresponde(inventario, "Stock bajo tras movimiento " + request.tipoMovimiento())
                : null;

        log.info(
                "Movimiento {} registrado para medicamento {} por {} unidades. Stock actual {}",
                request.tipoMovimiento(),
                inventario.getCodigoMedicamento(),
                request.cantidad(),
                inventario.getCantidadDisponible()
        );

        return new MovimientoInventarioDto.Response(
                savedMovement.getId(),
                inventario.getCodigoMedicamento(),
                savedMovement.getTipoMovimiento(),
                savedMovement.getCantidad(),
                savedMovement.getMotivo(),
                savedMovement.getUsuarioResponsable(),
                savedMovement.getFechaMovimiento(),
                inventario.getCantidadDisponible(),
                toResumenSolicitud(solicitudGenerada)
        );
    }

    @Transactional(readOnly = true)
    public List<MovimientoInventarioDto.Response> listarMovimientos(Long codigoMedicamento) {
        return movimientoInventarioRepository.findByInventarioCodigoMedicamentoOrderByFechaMovimientoDesc(codigoMedicamento)
                .stream()
                .map(movimiento -> new MovimientoInventarioDto.Response(
                        movimiento.getId(),
                        movimiento.getInventario().getCodigoMedicamento(),
                        movimiento.getTipoMovimiento(),
                        movimiento.getCantidad(),
                        movimiento.getMotivo(),
                        movimiento.getUsuarioResponsable(),
                        movimiento.getFechaMovimiento(),
                        movimiento.getInventario().getCantidadDisponible(),
                        null
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SolicitudCompraDto.Response> listarSolicitudes(EstadoSolicitudCompra estado) {
        List<SolicitudCompra> solicitudes = estado == null
                ? solicitudCompraRepository.findAllByOrderByFechaCreacionDesc()
                : solicitudCompraRepository.findByEstadoOrderByFechaCreacionDesc(estado);

        return solicitudes.stream().map(this::toSolicitudResponse).toList();
    }

    @Transactional
    public SolicitudCompraDto.Response actualizarEstadoSolicitud(Long id, SolicitudCompraDto.EstadoRequest request) {
        SolicitudCompra solicitud = solicitudCompraRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No existe solicitud de compra con id " + id));

        solicitud.setEstado(request.estado());
        SolicitudCompra updated = solicitudCompraRepository.save(solicitud);
        log.info("Solicitud de compra {} actualizada a estado {}", updated.getId(), updated.getEstado());
        return toSolicitudResponse(updated);
    }

    private void ajustarStock(Inventario inventario, TipoMovimiento tipoMovimiento, Integer cantidad) {
        int stockActual = inventario.getCantidadDisponible();
        int stockResultante;

        if (tipoMovimiento == TipoMovimiento.ENTRADA) {
            stockResultante = stockActual + cantidad;
        } else {
            if (cantidad > stockActual) {
                throw new BusinessException("No hay stock suficiente para registrar la salida del medicamento " + inventario.getCodigoMedicamento());
            }
            stockResultante = stockActual - cantidad;
        }

        inventario.setCantidadDisponible(stockResultante);
        inventario.setAlertaStockBajo(stockResultante <= inventario.getStockMinimo());
    }

    private MedicamentosClient.MedicamentoResponse validarMedicamento(Long codigoMedicamento) {
        try {
            return medicamentosClient.obtenerMedicamento(codigoMedicamento);
        } catch (FeignException.NotFound ex) {
            throw new BusinessException("El medicamento " + codigoMedicamento + " no existe en ms-medicamentos");
        } catch (FeignException ex) {
            throw new BusinessException("No fue posible validar el medicamento " + codigoMedicamento + " contra ms-medicamentos");
        }
    }

    private String obtenerNombreMedicamento(Long codigoMedicamento) {
        try {
            return medicamentosClient.obtenerMedicamento(codigoMedicamento).nombre();
        } catch (Exception ex) {
            log.warn("No fue posible obtener el nombre del medicamento {} desde ms-medicamentos", codigoMedicamento);
            return "No disponible";
        }
    }

    private SolicitudCompra generarSolicitudSiCorresponde(Inventario inventario, String motivo) {
        boolean existeAbierta = solicitudCompraRepository.existsByInventarioAndEstadoIn(
                inventario,
                List.of(EstadoSolicitudCompra.PENDIENTE, EstadoSolicitudCompra.EN_PROCESO)
        );

        if (existeAbierta) {
            return null;
        }

        SolicitudCompra solicitud = new SolicitudCompra();
        solicitud.setInventario(inventario);
        solicitud.setCodigoMedicamento(inventario.getCodigoMedicamento());
        solicitud.setCantidadSolicitada(Math.max(inventario.getStockMinimo() * 2, 1));
        solicitud.setEstado(EstadoSolicitudCompra.PENDIENTE);
        solicitud.setMotivo(motivo);
        solicitud.setFechaCreacion(LocalDateTime.now());

        SolicitudCompra saved = solicitudCompraRepository.save(solicitud);
        log.warn("Solicitud de compra generada para medicamento {} por {} unidades", saved.getCodigoMedicamento(), saved.getCantidadSolicitada());
        return saved;
    }

    private InventarioDto.Response toInventarioResponse(Inventario inventario, String nombreMedicamento) {
        return new InventarioDto.Response(
                inventario.getId(),
                inventario.getCodigoMedicamento(),
                nombreMedicamento,
                inventario.getCantidadDisponible(),
                inventario.getStockMinimo(),
                inventario.isAlertaStockBajo()
        );
    }

    private SolicitudCompraDto.Response toSolicitudResponse(SolicitudCompra solicitud) {
        return new SolicitudCompraDto.Response(
                solicitud.getId(),
                solicitud.getCodigoMedicamento(),
                solicitud.getCantidadSolicitada(),
                solicitud.getEstado(),
                solicitud.getMotivo(),
                solicitud.getFechaCreacion()
        );
    }

    private SolicitudCompraDto.Resumen toResumenSolicitud(SolicitudCompra solicitud) {
        if (solicitud == null) {
            return null;
        }

        return new SolicitudCompraDto.Resumen(
                solicitud.getId(),
                solicitud.getCantidadSolicitada(),
                solicitud.getEstado()
        );
    }
}
