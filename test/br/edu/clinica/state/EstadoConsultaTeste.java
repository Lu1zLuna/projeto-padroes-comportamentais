package br.edu.clinica.state;

import br.edu.clinica.model.Consulta;
import br.edu.clinica.model.Medico;
import br.edu.clinica.model.Paciente;
import br.edu.clinica.model.TransicaoInvalidaException;

import java.time.LocalDateTime;

public class EstadoConsultaTeste {
    private static int falhas = 0;

    public static void main(String[] args){
        consultaNovaComecaAgendada();
        fluxoValidoConcluiConsulta();
        cancelamentoValido();
        transicoesInvalidasMantemEstado();
        consultasNaoCompartilhamEstado();

        if (falhas > 0){
            throw new AssertionError(falhas + " teste(s) do State falharam.");
        }

        System.out.println("Todos os testes do State passaram.");
    }

    private static void consultaNovaComecaAgendada(){
        var consulta = novaConsulta("Ana", "001");
        verificar("AGENDADA".equals(consulta.getEstado().getNome()),
                "Consulta nova deve iniciar em AGENDADA.");
    }

    private static void fluxoValidoConcluiConsulta(){
        var consulta = novaConsulta("Bruno", "002");

        consulta.avancar();
        verificar("EM_ATENDIMENTO".equals(consulta.getEstado().getNome()),
                "AGENDADA deve avancar para EM_ATENDIMENTO.");

        consulta.avancar();
        verificar("CONCLUIDA".equals(consulta.getEstado().getNome()),
                "EM_ATENDIMENTO deve avancar para CONCLUIDA.");
    }

    private static void cancelamentoValido(){
        var agendada = novaConsulta("Clara", "003");
        agendada.cancelar();
        verificar("CANCELADA".equals(agendada.getEstado().getNome()),
                "AGENDADA deve permitir cancelamento.");

        var emAtendimento = novaConsulta("Diego", "004");
        emAtendimento.avancar();
        emAtendimento.cancelar();
        verificar("CANCELADA".equals(emAtendimento.getEstado().getNome()),
                "EM_ATENDIMENTO deve permitir cancelamento.");
    }

    private static void transicoesInvalidasMantemEstado(){
        var concluida = novaConsulta("Eva", "005");
        concluida.avancar();
        concluida.avancar();

        verificarTransicaoInvalida(concluida, concluida::avancar, "CONCLUIDA",
                "CONCLUIDA nao deve avancar.");
        verificarTransicaoInvalida(concluida, concluida::cancelar, "CONCLUIDA",
                "CONCLUIDA nao deve ser cancelada.");

        var cancelada = novaConsulta("Fabio", "006");
        cancelada.cancelar();

        verificarTransicaoInvalida(cancelada, cancelada::avancar, "CANCELADA",
                "CANCELADA nao deve avancar.");
        verificarTransicaoInvalida(cancelada, cancelada::cancelar, "CANCELADA",
                "CANCELADA nao deve ser cancelada novamente.");
    }

    private static void consultasNaoCompartilhamEstado(){
        var primeira = novaConsulta("Giovana", "007");
        var segunda = novaConsulta("Heitor", "008");

        primeira.avancar();

        verificar("EM_ATENDIMENTO".equals(primeira.getEstado().getNome()),
                "A primeira consulta deve avancar independentemente.");
        verificar("AGENDADA".equals(segunda.getEstado().getNome()),
                "A segunda consulta deve permanecer AGENDADA.");
    }

    private static Consulta novaConsulta(String nome, String cpf){
        return new Consulta(
                new Paciente(nome, cpf),
                new Medico("Medico Teste", "CRM-TESTE", "Clinica Geral"),
                LocalDateTime.of(2026, 12, 1, 10, 0)
        );
    }

    private static void verificarTransicaoInvalida(Consulta consulta, Runnable transicao,
                                                    String estadoEsperado, String descricao){
        boolean excecaoEsperada = false;

        try {
            transicao.run();
        } catch (TransicaoInvalidaException e){
            excecaoEsperada = true;
        } catch (Exception e){
            verificar(false, descricao + " Excecao inesperada: " + e.getClass().getSimpleName());
        }

        verificar(excecaoEsperada, descricao + " Deve lancar TransicaoInvalidaException.");
        verificar(estadoEsperado.equals(consulta.getEstado().getNome()),
                descricao + " O estado nao deve mudar apos a excecao.");
    }

    private static void verificar(boolean condicao, String mensagem){
        if (!condicao){
            falhas++;
            System.out.println("FALHA: " + mensagem);
        }
    }
}
