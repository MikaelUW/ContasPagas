package com.contaspagas.contaspagas.model;

/**
 * Estratégia concreta para cálculo de impostos aplicados a funcionários CLT.
 * Calcula de forma progressiva simplificada o INSS e o IRRF (Imposto de Renda Retido na Fonte).
 */
public class ImpostoCLTStrategy implements CalculoImpostoStrategy {

    @Override
    public double calcularImposto(double salarioBruto) {
        double inss = calcularINSS(salarioBruto);
        // O imposto de renda é calculado sobre a base salarial deduzida do INSS
        double baseCalculoIRRF = salarioBruto - inss;
        double irrf = calcularIRRF(baseCalculoIRRF);
        return inss + irrf;
    }

    /**
     * Tabela progressiva simplificada de INSS
     */
    private double calcularINSS(double salario) {
        if (salario <= 1412.00) {
            return salario * 0.075;
        } else if (salario <= 2666.68) {
            return (salario * 0.09) - 21.18; // com parcela a deduzir simplificada
        } else if (salario <= 4000.03) {
            return (salario * 0.12) - 101.18;
        } else if (salario <= 7786.02) {
            return (salario * 0.14) - 181.18;
        } else {
            return 908.86; // Teto do INSS
        }
    }

    /**
     * Tabela progressiva simplificada de IRRF
     */
    private double calcularIRRF(double baseCalculo) {
        if (baseCalculo <= 2259.20) {
            return 0.0;
        } else if (baseCalculo <= 2826.65) {
            return (baseCalculo * 0.075) - 169.44;
        } else if (baseCalculo <= 3751.05) {
            return (baseCalculo * 0.15) - 381.44;
        } else if (baseCalculo <= 4664.68) {
            return (baseCalculo * 0.225) - 662.77;
        } else {
            return (baseCalculo * 0.275) - 896.00;
        }
    }
}
