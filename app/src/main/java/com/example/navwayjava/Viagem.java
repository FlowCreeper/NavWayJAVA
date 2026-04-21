package com.example.navwayjava;

public class Viagem {
    private long id;
    private long idEmpresa;
    private String destino;
    private String dataViagem;
    private double distancia;

    public Viagem(long id, long idEmpresa, String destino, String dataViagem, double distancia) {
        this.id = id;
        this.idEmpresa = idEmpresa;
        this.destino = destino;
        this.dataViagem = dataViagem;
        this.distancia = distancia;
    }

    // Constructor without ID (for insertion)
    public Viagem(long idEmpresa, String destino, String dataViagem, double distancia) {
        this.idEmpresa = idEmpresa;
        this.destino = destino;
        this.dataViagem = dataViagem;
        this.distancia = distancia;
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public long getIdEmpresa() { return idEmpresa; }
    public void setIdEmpresa(long idEmpresa) { this.idEmpresa = idEmpresa; }

    public String getDestino() { return destino; }
    public void setDestino(String destino) { this.destino = destino; }

    public String getDataViagem() { return dataViagem; }
    public void setDataViagem(String dataViagem) { this.dataViagem = dataViagem; }

    public double getDistancia() { return distancia; }
    public void setDistancia(double distancia) { this.distancia = distancia; }
}
