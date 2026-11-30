package com.example.bancocloud_negocio.dto;

public class TransferenciaEventoDto {
    private Integer transferenciaId;
    private String cuentaOrigen;
    private String cuentaDestino;
    private Double monto;
    private String tipoEvento; // "CREADA" o "ANULADA"
    private String fecha;

    public TransferenciaEventoDto() {}

    public TransferenciaEventoDto(Integer transferenciaId, String cuentaOrigen, String cuentaDestino,
                                  Double monto, String tipoEvento, String fecha) {
        this.transferenciaId = transferenciaId;
        this.cuentaOrigen = cuentaOrigen;
        this.cuentaDestino = cuentaDestino;
        this.monto = monto;
        this.tipoEvento = tipoEvento;
        this.fecha = fecha;
    }

    public Integer getTransferenciaId() { return transferenciaId; }
    public void setTransferenciaId(Integer transferenciaId) { this.transferenciaId = transferenciaId; }

    public String getCuentaOrigen() { return cuentaOrigen; }
    public void setCuentaOrigen(String cuentaOrigen) { this.cuentaOrigen = cuentaOrigen; }

    public String getCuentaDestino() { return cuentaDestino; }
    public void setCuentaDestino(String cuentaDestino) { this.cuentaDestino = cuentaDestino; }

    public Double getMonto() { return monto; }
    public void setMonto(Double monto) { this.monto = monto; }

    public String getTipoEvento() { return tipoEvento; }
    public void setTipoEvento(String tipoEvento) { this.tipoEvento = tipoEvento; }

    public String getFecha() { return fecha; }
    public void setFecha(String fecha) { this.fecha = fecha; }
}
