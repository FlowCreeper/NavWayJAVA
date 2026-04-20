package com.example.navwayjava;

public class Empresa {
    private long id;
    private String cnpj;
    private String nomeEmpresa;
    private double valorContrato;
    private String email;
    private String senha;

    public Empresa(long id, String cnpj, String nomeEmpresa, double valorContrato, String email, String senha) {
        this.id = id;
        this.cnpj = cnpj;
        this.nomeEmpresa = nomeEmpresa;
        this.valorContrato = valorContrato;
        this.email = email;
        this.senha = senha;
    }

    // Getters and Setters
    public long getId() { return id; }
    public void setId(long id) { this.id = id; }

    public String getCnpj() { return cnpj; }
    public void setCnpj(String cnpj) { this.cnpj = cnpj; }

    public String getNomeEmpresa() { return nomeEmpresa; }
    public void setNomeEmpresa(String nomeEmpresa) { this.nomeEmpresa = nomeEmpresa; }

    public double getValorContrato() { return valorContrato; }
    public void setValorContrato(double valorContrato) { this.valorContrato = valorContrato; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getSenha() { return senha; }
    public void setSenha(String senha) { this.senha = senha; }
}
