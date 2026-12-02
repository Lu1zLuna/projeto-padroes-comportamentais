package br.edu.clinica.memento;

import java.util.ArrayDeque;
import java.util.Deque;

public final class HistoricoProntuario {
    private final Deque<Prontuario.Snapshot> versoes = new ArrayDeque<>();

    public void guardar(Prontuario.Snapshot snapshot) {
        versoes.push(snapshot);
    }

    public Prontuario.Snapshot retirarUltimaVersao() {
        return versoes.pollFirst();
    }
}
