package br.edu.clinica.iterator;

public enum Prioridade {
    EMERGENCIA(0),
    PREFERENCIAL(1),
    NORMAL(2);

    private final int peso;

    Prioridade(int peso) { this.peso = peso; }

    public int getPeso() { return peso; }
}
