package com.contaspagas.contaspagas.model;

/**
 * Subclasse concreta que representa um Funcionário sob o regime CLT.
 * Demonstra o conceito de HERANÇA e POLIMORFISMO ao implementar os métodos
 * abstratos definidos na superclasse Funcionario, utilizando a estratégia
 * de impostos correspondente (ImpostoCLTStrategy).
 */
public class FuncionarioCLT extends Funcionario {
    private double horasExtras; // Horas extras trabalhadas no mês
    private double planoSaudeDesconto; // Desconto em reais do plano de saúde

    public FuncionarioCLT() {
        super();
        // Define a estratégia de impostos correspondente para a CLT
        setImpostoStrategy(new ImpostoCLTStrategy());
    }

    public FuncionarioCLT(int id, String nome, String cpf, double salarioBase, 
                          DadosBancarios dadosBancarios, double horasExtras, 
                          double planoSaudeDesconto) throws ValorInvalidoException {
        super(id, nome, cpf, salarioBase, dadosBancarios);
        setHorasExtras(horasExtras);
        setPlanoSaudeDesconto(planoSaudeDesconto);
        setImpostoStrategy(new ImpostoCLTStrategy());
    }

    @Override
    public String getTipo() {
        return "CLT";
    }

    /**
     * Sobrescrita (@Override) do cálculo do salário bruto de forma polimórfica.
     * Salário Bruto = Salário Base + Valor de Horas Extras.
     * Considera o valor de 1 hora extra = valor da hora base + 50% de acréscimo.
     * Carga horária mensal padrão de 220 horas.
     */
    @Override
    public double calcularSalarioBruto() {
        double valorHora = getSalarioBase() / 220.0;
        double valorHoraExtra = valorHora * 1.5;
        return getSalarioBase() + (this.horasExtras * valorHoraExtra);
    }

    /**
     * Sobrescrita (@Override) do cálculo do salário líquido.
     * Salário Líquido = Salário Bruto - Impostos (INSS + IRRF da Strategy) - Plano de Saúde.
     */
    @Override
    public double calcularSalarioLiquido() {
        double bruto = calcularSalarioBruto();
        double impostos = calcularImposto();
        return bruto - impostos - this.planoSaudeDesconto;
    }

    // Getters e Setters específicos com validações rígidas de encapsulamento

    public double getHorasExtras() {
        return horasExtras;
    }

    public void setHorasExtras(double horasExtras) throws ValorInvalidoException {
        if (horasExtras < 0.0) {
            throw new ValorInvalidoException("A quantidade de horas extras não pode ser negativa.");
        }
        this.horasExtras = horasExtras;
    }

    public double getPlanoSaudeDesconto() {
        return planoSaudeDesconto;
    }

    public void setPlanoSaudeDesconto(double planoSaudeDesconto) throws ValorInvalidoException {
        if (planoSaudeDesconto < 0.0) {
            throw new ValorInvalidoException("O valor do desconto de plano de saúde não pode ser negativo.");
        }
        this.planoSaudeDesconto = planoSaudeDesconto;
    }
}
