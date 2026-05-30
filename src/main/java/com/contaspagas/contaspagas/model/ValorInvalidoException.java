package com.contaspagas.contaspagas.model;

/**
 * Exceção personalizada utilizada para validar as regras de negócio dos
 * atributos das classes do domínio, tais como valores negativos, strings vazias,
 * CPFs/CNPJs mal formatados, etc.
 * 
 * Como estende Exception, é uma checked exception (exceção verificada), forçando
 * o chamador (Controller) a realizar o tratamento adequado com blocos try-catch.
 */
public class ValorInvalidoException extends Exception {
    
    public ValorInvalidoException(String mensagem) {
        super(mensagem);
    }
}
