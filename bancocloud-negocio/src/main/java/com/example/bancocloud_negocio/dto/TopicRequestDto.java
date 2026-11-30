package com.example.bancocloud_negocio.dto;

public class TopicRequestDto {
    private String nombre;
    private int particiones = 3;
    private short replicas = 2;
    private String retencionMs = "604800000"; // 7 días por defecto

    public TopicRequestDto() {}

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public int getParticiones() { return particiones; }
    public void setParticiones(int particiones) { this.particiones = particiones; }

    public short getReplicas() { return replicas; }
    public void setReplicas(short replicas) { this.replicas = replicas; }

    public String getRetencionMs() { return retencionMs; }
    public void setRetencionMs(String retencionMs) { this.retencionMs = retencionMs; }
}
