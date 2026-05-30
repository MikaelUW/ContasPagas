package com.contaspagas.contaspagas.model;

/**
 * Subclasse concreta que representa um Funcionário sob o regime PJ (Pessoa Jurídica).
 * Demonstra o conceito de HERANÇA e POLIMORFISMO ao implementar os métodos
 * abstratos da superclasse Funcionario, utilizando a estratégia
 * de impostos correspondente para PJs (ImpostoPJStrategy).
 */
public class FuncionarioPJ extends Funcionario {
    private String cnpj;

    public FuncionarioPJ() {
        super();
        // Define a estratégia de impostos correspondente para PJ
        setImpostoStrategy(new ImpostoPJStrategy());
    }

    public FuncionarioPJ(int id, String nome, String cnpj, double salarioBase, 
                        DadosBancarios dadosBancarios) throws ValorInvalidoException {
        // Passamos o CNPJ no lugar do CPF para a superclasse
        super(id, nome, cnpj, salarioBase, dadosBancarios);
        setCnpj(cnpj);
        setImpostoStrategy(new ImpostoPJStrategy());
    }

    @Override
    public String getTipo() {
        return "PJ";
    }

    /**
     * Sobrescrita (@Override) do cálculo do salário bruto.
     * Para PJ, o salário bruto corresponde ao valor cheio da nota fiscal do contrato.
     */
    @Override
    public double calcularSalarioBruto() {
        return getSalarioBase();
    }

    /**
     * Sobrescrita (@Override) do cálculo do salário líquido.
     * Para PJ, o salário líquido é o salário bruto deduzido do imposto do Simples Nacional (Strategy).
     */
    @Override
    public double calcularSalarioLiquido() {
        double bruto = calcularSalarioBruto();
        double impostos = calcularImposto();
        return bruto - impostos;
    }

    // Getters e Setters específicos de PJ com validação de CNPJ

    public String getCnpj() {
        return cnpj;
    }

    public void setCnpj(String cnpj) throws ValorInvalidoException {
        if (cnpj == null || cnpj.trim().isEmpty()) {
            throw new ValorInvalidoException("O CNPJ não pode ser vazio.");
        }
        String limpo = cnpj.replaceAll("[^0-9]", "");
        if (limpo.length() != 14) {
            throw new ValorInvalidoException("CNPJ inválido. Deve conter exatamente 14 dígitos numéricos.");
        }
        this.cnpj = cnpj.trim();
        // Sincroniza com o atributo herdado da superclasse
        super.setCpfCnpj(cnpj);
    }
}
