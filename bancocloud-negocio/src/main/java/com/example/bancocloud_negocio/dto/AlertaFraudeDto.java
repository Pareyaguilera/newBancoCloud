package com.example.bancocloud_negocio.dto;

public class AlertaFraudeDto {
    private Integer transferenciaId;
    private Double monto;
    private String motivo;
    private String nivelRiesgo; // "ALTO" o "MEDIO"
    private String fechaDeteccion;

    public AlertaFraudeDto() {}

    public AlertaFraudeDto(Integer transferenciaId, Double monto, String motivo,
                           String nivelRiesgo, String fechaDeteccion) {
        this.transferenciaId = transferenciaId;
        this.monto = monto;
        this.motivo = motivo;
        this.nivelRiesgo = nivelRiesgo;
        this.fechaDeteccion = fechaDeteccion;
    }

    public Integer getTransferenciaId() { return transferenciaId; }
    public void setTransferenciaId(Integer transferenciaId) { this.transferenciaId = transferenciaId; }

    public Double getMonto() { return monto; }
    public void setMonto(Double monto) { this.monto = monto; }

    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }

    public String getNivelRiesgo() { return nivelRiesgo; }
    public void setNivelRiesgo(String nivelRiesgo) { this.nivelRiesgo = nivelRiesgo; }

    public String getFechaDeteccion() { return fechaDeteccion; }
    public void setFechaDeteccion(String fechaDeteccion) { this.fechaDeteccion = fechaDeteccion; }
}