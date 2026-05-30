package com.contaspagas.contaspagas.model;

/**
 * Estratégia concreta para cálculo de impostos aplicados a funcionários PJ.
 * Baseia-se no regime simplificado do Simples Nacional (Anexo III),
 * aplicando uma alíquota única de 6% sobre o faturamento/salário base.
 */
public class ImpostoPJStrategy implements CalculoImpostoStrategy {

    @Override
    public double calcularImposto(double salarioBruto) {
        // Alíquota fixa de 6% correspondente à faixa inicial do Simples Nacional - Anexo III
        return salarioBruto * 0.06;
    }
}
