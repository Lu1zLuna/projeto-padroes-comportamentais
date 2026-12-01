package br.edu.clinica.iterator;

import br.edu.clinica.model.Paciente;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;

public class FilaPacientes implements Iterable<Paciente> {
    private final List<PacienteNaFila> entradas = new ArrayList<>();
    private int proximaChegada;

    public void adicionar(Paciente paciente, Prioridade prioridade) {
        entradas.add(new PacienteNaFila(paciente, prioridade, proximaChegada++));
    }

    @Override public Iterator<Paciente> iterator() {
        return iterator(OrdemFila.CHEGADA);
    }

    public Iterator<Paciente> iterator(OrdemFila ordem) {
        var pacientes = ordenar(ordem).stream().map(PacienteNaFila::paciente).toList();
        return new IteradorFila<>(pacientes);
    }

    public Iterator<PacienteNaFila> detalhado(OrdemFila ordem) {
        return new IteradorFila<>(ordenar(ordem));
    }

    private List<PacienteNaFila> ordenar(OrdemFila ordem) {
        if (ordem == null) throw new IllegalArgumentException("ordem obrigatória");
        var copia = new ArrayList<>(entradas);
        copia.sort(comparador(ordem));
        return copia;
    }

    private Comparator<PacienteNaFila> comparador(OrdemFila ordem) {
        return switch (ordem) {
            case CHEGADA -> Comparator.comparingInt(PacienteNaFila::ordemChegada);
            case PRIORIDADE -> Comparator
                    .comparingInt((PacienteNaFila e) -> e.prioridade().getPeso())
                    .thenComparingInt(PacienteNaFila::ordemChegada);
            case NOME -> Comparator
                    .comparing((PacienteNaFila e) -> e.paciente().getNome(), String.CASE_INSENSITIVE_ORDER)
                    .thenComparingInt(PacienteNaFila::ordemChegada);
        };
    }
}
