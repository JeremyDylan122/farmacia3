package com.farmacia.inventario.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "inventarios")
public class Inventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "codigo_medicamento", nullable = false, unique = true)
    private Long codigoMedicamento;

    @Column(name = "cantidad_disponible", nullable = false)
    private Integer cantidadDisponible;

    @Column(name = "stock_minimo", nullable = false)
    private Integer stockMinimo;

    @Column(name = "alerta_stock_bajo", nullable = false)
    private boolean alertaStockBajo;

    @OneToMany(mappedBy = "inventario")
    private List<MovimientoInventario> movimientos = new ArrayList<>();

    @OneToMany(mappedBy = "inventario")
    private List<SolicitudCompra> solicitudesCompra = new ArrayList<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getCodigoMedicamento() {
        return codigoMedicamento;
    }

    public void setCodigoMedicamento(Long codigoMedicamento) {
        this.codigoMedicamento = codigoMedicamento;
    }

    public Integer getCantidadDisponible() {
        return cantidadDisponible;
    }

    public void setCantidadDisponible(Integer cantidadDisponible) {
        this.cantidadDisponible = cantidadDisponible;
    }

    public Integer getStockMinimo() {
        return stockMinimo;
    }

    public void setStockMinimo(Integer stockMinimo) {
        this.stockMinimo = stockMinimo;
    }

    public boolean isAlertaStockBajo() {
        return alertaStockBajo;
    }

    public void setAlertaStockBajo(boolean alertaStockBajo) {
        this.alertaStockBajo = alertaStockBajo;
    }

    public List<MovimientoInventario> getMovimientos() {
        return movimientos;
    }

    public void setMovimientos(List<MovimientoInventario> movimientos) {
        this.movimientos = movimientos;
    }

    public List<SolicitudCompra> getSolicitudesCompra() {
        return solicitudesCompra;
    }

    public void setSolicitudesCompra(List<SolicitudCompra> solicitudesCompra) {
        this.solicitudesCompra = solicitudesCompra;
    }
}
