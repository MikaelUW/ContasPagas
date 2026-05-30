package com.contaspagas.contaspagas.model;

/**
 * Interface que define a estratégia de cálculo de imposto.
 * Implementação do DESIGN PATTERN STRATEGY para encapsular algoritmos
 * distintos de deduções tributárias dependendo do regime do funcionário (CLT ou PJ).
 */
public interface CalculoImpostoStrategy {
    
    /**
     * Calcula o imposto total com base no salário bruto fornecido.
     * 
     * @param salarioBruto Valor base bruto para cálculo.
     * @return O valor do imposto a ser deduzido.
     */
    double calcularImposto(double salarioBruto);
}
