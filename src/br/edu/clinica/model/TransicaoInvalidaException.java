package br.edu.clinica.model;

public class TransicaoInvalidaException extends IllegalStateException {
    public TransicaoInvalidaException(String mensagem){
        super(mensagem);
    }
}
