package com.contaspagas.contaspagas.model;

/**
 * Superclasse Abstrata que serve como base para todos os tipos de funcionários.
 * Demonstra os conceitos de ABSTRAÇÃO e ENCAPSULAMENTO ABSOLUTO, onde
 * todos os atributos são privados e possuem métodos de acesso controlados por
 * regras de negócios que lançam exceções personalizadas em caso de inconsistência.
 */
public abstract class Funcionario {
    private int id;
    private String nome;
    private String cpfCnpj;
    private double salarioBase;
    
    // COMPOSIÇÃO: Um funcionário "TEM UM" DadosBancarios associado
    private DadosBancarios dadosBancarios;
    
    // STRATEGY: Padrão comportamental para calcular impostos de forma dinâmica
    protected CalculoImpostoStrategy impostoStrategy;

    public Funcionario() {
        this.dadosBancarios = new DadosBancarios();
    }

    public Funcionario(int id, String nome, String cpfCnpj, double salarioBase, DadosBancarios dadosBancarios) throws ValorInvalidoException {
        setId(id);
        setNome(nome);
        setCpfCnpj(cpfCnpj);
        setSalarioBase(salarioBase);
        setDadosBancarios(dadosBancarios);
    }

    // Métodos Abstratos que cada regime de contratação (subclasse) deve sobrescrever
    public abstract String getTipo();
    public abstract double calcularSalarioBruto();
    public abstract double calcularSalarioLiquido();
    
    // Método concreto comum que calcula o imposto delegando à estratégia correspondente
    public double calcularImposto() {
        if (impostoStrategy == null) {
            return 0.0;
        }
        return impostoStrategy.calcularImposto(calcularSalarioBruto());
    }

    // Getters e Setters com Encapsulamento Controlado

    public int getId() {
        return id;
    }

    public void setId(int id) {
        // ID gerado pelo Banco de Dados. Valores <= 0 são aceitáveis para novos registros antes da persistência.
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) throws ValorInvalidoException {
        if (nome == null || nome.trim().isEmpty()) {
            throw new ValorInvalidoException("O nome do funcionário não pode ser vazio.");
        }
        if (nome.trim().length() < 3) {
            throw new ValorInvalidoException("O nome do funcionário deve conter pelo menos 3 caracteres.");
        }
        this.nome = nome.trim();
    }

    public String getCpfCnpj() {
        return cpfCnpj;
    }

    public void setCpfCnpj(String cpfCnpj) throws ValorInvalidoException {
        if (cpfCnpj == null || cpfCnpj.trim().isEmpty()) {
            throw new ValorInvalidoException("O CPF ou CNPJ não pode ser nulo ou vazio.");
        }
        // Remove pontuações para validar o comprimento numérico básico
        String limpo = cpfCnpj.replaceAll("[^0-9]", "");
        if (limpo.length() != 11 && limpo.length() != 14) {
            throw new ValorInvalidoException("O CPF deve possuir 11 dígitos e o CNPJ 14 dígitos.");
        }
        this.cpfCnpj = cpfCnpj.trim();
    }

    public double getSalarioBase() {
        return salarioBase;
    }

    public void setSalarioBase(double salarioBase) throws ValorInvalidoException {
        if (salarioBase < 0.0) {
            throw new ValorInvalidoException("O salário base não pode ser negativo.");
        }
        this.salarioBase = salarioBase;
    }

    public DadosBancarios getDadosBancarios() {
        return dadosBancarios;
    }

    public void setDadosBancarios(DadosBancarios dadosBancarios) throws ValorInvalidoException {
        if (dadosBancarios == null) {
            throw new ValorInvalidoException("Os dados bancários do funcionário são obrigatórios.");
        }
        this.dadosBancarios = dadosBancarios;
    }

    public CalculoImpostoStrategy getImpostoStrategy() {
        return impostoStrategy;
    }

    public void setImpostoStrategy(CalculoImpostoStrategy impostoStrategy) {
        this.impostoStrategy = impostoStrategy;
    }
}
