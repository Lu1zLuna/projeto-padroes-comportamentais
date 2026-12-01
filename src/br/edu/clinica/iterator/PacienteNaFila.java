package br.edu.clinica.iterator;

import br.edu.clinica.model.Paciente;

public record PacienteNaFila(Paciente paciente, Prioridade prioridade, int ordemChegada) {
    public PacienteNaFila {
        if (paciente == null) throw new IllegalArgumentException("paciente obrigatório");
        if (prioridade == null) throw new IllegalArgumentException("prioridade obrigatória");
        if (ordemChegada < 0) throw new IllegalArgumentException("ordem de chegada inválida");
    }

    @Override public String toString() {
        return paciente + " [" + prioridade + "]";
    }
}
