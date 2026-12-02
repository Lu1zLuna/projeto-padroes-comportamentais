package br.edu.clinica.service;

import br.edu.clinica.memento.HistoricoProntuario;
import br.edu.clinica.memento.Prontuario;

public class ProntuarioService {
    private final Prontuario prontuario = new Prontuario();
    private final HistoricoProntuario historico = new HistoricoProntuario();

    public void escrever(String texto) {
        historico.guardar(prontuario.salvar());
        prontuario.escrever(texto);
        System.out.println("[Service] Prontuário agora: " + getTextoAtual());
    }

    public void desfazer() {
        var versaoAnterior = historico.retirarUltimaVersao();
        if (versaoAnterior != null) {
            prontuario.restaurar(versaoAnterior);
            System.out.println("[Service] (undo) Restaurado: " + getTextoAtual());
        }
    }

    public String getTextoAtual() {
        return prontuario.getTexto();
    }
}
