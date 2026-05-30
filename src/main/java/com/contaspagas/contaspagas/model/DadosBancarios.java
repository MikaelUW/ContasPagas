package com.contaspagas.contaspagas.model;

/**
 * Representa os Dados Bancários do Funcionário.
 * É um exemplo claro de COMPOSIÇÃO, onde a classe Funcionario possui
 * um objeto desta classe para concentrar a lógica de dados para depósito.
 */
public class DadosBancarios {
    private String banco;
    private String agencia;
    private String conta;
    private String tipoConta; // e.g., "Corrente", "Poupança", "Salário"

    public DadosBancarios() {
    }

    public DadosBancarios(String banco, String agencia, String conta, String tipoConta) throws ValorInvalidoException {
        setBanco(banco);
        setAgencia(agencia);
        setConta(conta);
        setTipoConta(tipoConta);
    }

    public String getBanco() {
        return banco;
    }

    public void setBanco(String banco) throws ValorInvalidoException {
        if (banco == null || banco.trim().isEmpty()) {
            throw new ValorInvalidoException("O nome do banco não pode ser vazio.");
        }
        this.banco = banco.trim();
    }

    public String getAgencia() {
        return agencia;
    }

    public void setAgencia(String agencia) throws ValorInvalidoException {
        if (agencia == null || agencia.trim().isEmpty()) {
            throw new ValorInvalidoException("A agência bancária não pode ser vazia.");
        }
        this.agencia = agencia.trim();
    }

    public String getConta() {
        return conta;
    }

    public void setConta(String conta) throws ValorInvalidoException {
        if (conta == null || conta.trim().isEmpty()) {
            throw new ValorInvalidoException("A conta bancária não pode ser vazia.");
        }
        this.conta = conta.trim();
    }

    public String getTipoConta() {
        return tipoConta;
    }

    public void setTipoConta(String tipoConta) throws ValorInvalidoException {
        if (tipoConta == null || tipoConta.trim().isEmpty()) {
            throw new ValorInvalidoException("O tipo de conta não pode ser vazio.");
        }
        this.tipoConta = tipoConta.trim();
    }

    @Override
    public String toString() {
        return banco + " - Ag: " + agencia + " / Cc: " + conta + " (" + tipoConta + ")";
    }
}
