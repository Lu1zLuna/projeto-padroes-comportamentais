package br.edu.clinica.memento;

import br.edu.clinica.service.ProntuarioService;

public class ProntuarioTeste {
    public static void main(String[] args) {
        snapshotPreservaTextoCapturado();
        desfazEmOrdemInversaAteEstadoInicial();
        novaEdicaoAposDesfazerGuardaEstadoRestaurado();
        prontuariosTemHistoricosIndependentes();
        System.out.println("Todos os testes do Memento passaram.");
    }

    private static void snapshotPreservaTextoCapturado() {
        var prontuario = new Prontuario();
        prontuario.escrever("Primeira versão");
        var snapshot = prontuario.salvar();
        prontuario.escrever("Segunda versão");
        prontuario.restaurar(snapshot);
        verificarTexto("Primeira versão", prontuario.getTexto());
    }

    private static void desfazEmOrdemInversaAteEstadoInicial() {
        var service = new ProntuarioService();
        service.desfazer();
        verificarTexto("", service.getTextoAtual());
        service.escrever("Entrada 1");
        service.escrever("Entrada 2");
        service.escrever("Entrada 3");
        verificarTexto("Entrada 3", service.getTextoAtual());

        service.desfazer();
        verificarTexto("Entrada 2", service.getTextoAtual());
        service.desfazer();
        verificarTexto("Entrada 1", service.getTextoAtual());
        service.desfazer();
        verificarTexto("", service.getTextoAtual());
        service.desfazer();
        verificarTexto("", service.getTextoAtual());
    }

    private static void novaEdicaoAposDesfazerGuardaEstadoRestaurado() {
        var service = new ProntuarioService();
        service.escrever("Original");
        service.escrever("Rascunho descartado");
        service.desfazer();
        service.escrever("Novo rascunho");
        service.desfazer();
        verificarTexto("Original", service.getTextoAtual());
        service.desfazer();
        verificarTexto("", service.getTextoAtual());
    }

    private static void prontuariosTemHistoricosIndependentes() {
        var primeiro = new ProntuarioService();
        var segundo = new ProntuarioService();
        primeiro.escrever("Primeiro prontuário");
        segundo.escrever("Segundo prontuário");

        primeiro.desfazer();
        verificarTexto("", primeiro.getTextoAtual());
        verificarTexto("Segundo prontuário", segundo.getTextoAtual());
        segundo.desfazer();
        verificarTexto("", segundo.getTextoAtual());
    }

    private static void verificarTexto(String esperado, String atual) {
        if (!esperado.equals(atual)) {
            throw new AssertionError("Esperado: '" + esperado + "', obtido: '" + atual + "'.");
        }
    }
}
