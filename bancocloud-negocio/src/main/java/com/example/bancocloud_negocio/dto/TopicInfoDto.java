package com.example.bancocloud_negocio.dto;

public class TopicInfoDto {
    private String nombre;
    private int particiones;
    private int factorReplicacion;
    private String retentionMs;
    private String cleanupPolicy;

    public TopicInfoDto() {}

    public TopicInfoDto(String nombre, int particiones, int factorReplicacion,
                        String retentionMs, String cleanupPolicy) {
        this.nombre = nombre;
        this.particiones = particiones;
        this.factorReplicacion = factorReplicacion;
        this.retentionMs = retentionMs;
        this.cleanupPolicy = cleanupPolicy;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getParticiones() { return particiones; }
    public void setParticiones(int particiones) { this.particiones = particiones; }

    public int getFactorReplicacion() { return factorReplicacion; }
    public void setFactorReplicacion(int factorReplicacion) { this.factorReplicacion = factorReplicacion; }

    public String getRetentionMs() { return retentionMs; }
    public void setRetentionMs(String retentionMs) { this.retentionMs = retentionMs; }

    public String getCleanupPolicy() { return cleanupPolicy; }
    public void setCleanupPolicy(String cleanupPolicy) { this.cleanupPolicy = cleanupPolicy; }
}
