package br.edu.clinica.service;

import br.edu.clinica.iterator.FilaPacientes;
import br.edu.clinica.iterator.OrdemFila;
import br.edu.clinica.iterator.Prioridade;
import br.edu.clinica.model.Paciente;

public class FilaService {
    private final FilaPacientes fila = new FilaPacientes();

    public void adicionar(Paciente p) {
        adicionar(p, Prioridade.NORMAL);
    }

    public void adicionar(Paciente p, Prioridade prioridade) {
        fila.adicionar(p, prioridade);
    }

    public void listar() {
        listar(OrdemFila.CHEGADA);
    }

    public void listarPorPrioridade() {
        listar(OrdemFila.PRIORIDADE);
    }

    public void listar(OrdemFila ordem) {
        System.out.println("[Service] Ordem de " + rotulo(ordem) + ":");
        var it = fila.detalhado(ordem);
        if (!it.hasNext()) {
            System.out.println("[Service] Fila vazia.");
            return;
        }
        while (it.hasNext()) {
            System.out.println("[Service] Na fila: " + it.next());
        }
    }

    private String rotulo(OrdemFila ordem) {
        return switch (ordem) {
            case CHEGADA -> "chegada";
            case PRIORIDADE -> "prioridade";
            case NOME -> "nome";
        };
    }
}
