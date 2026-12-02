package br.edu.clinica.observer;

import br.edu.clinica.controller.NotificacaoController;
import br.edu.clinica.model.Consulta;
import br.edu.clinica.model.Medico;
import br.edu.clinica.model.Paciente;
import br.edu.clinica.service.NotificacaoService;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Testes do Observer sem dependências externas (sem JUnit).
// Executar:
//   javac -d out $(find src test -name "*.java")
//   java -cp out br.edu.clinica.observer.ObserverTeste
public class ObserverTeste {

    private static int falhas = 0;

    public static void main(String[] args) {
        eventoDescreveATransicao();
        publicadoraEntregaEventoATodosOsInscritos();
        inscricaoDuplicadaNotificaUmaVez();
        desinscricaoInterrompeNotificacoes();
        falhaDeObservadorNaoInterrompeOsDemais();
        desinscricaoDuranteNotificacaoNaoQuebra();
        enfermagemReageAEmAtendimentoECancelada();
        farmaciaReageSomenteAConcluida();
        auditoriaReageATodasAsTransicoes();
        controladorDemonstraFluxoComDesinscricao();

        if (falhas > 0) {
            System.out.println("\n" + falhas + " teste(s) falharam.");
            System.exit(1);
        }
        System.out.println("\nTodos os testes do Observer passaram.");
    }

    static void eventoDescreveATransicao() {
        var consulta = consultaDaAna();
        var evento = new EventoConsulta(consulta, "AGENDADA", "EM_ATENDIMENTO");
        verificar("evento carrega consulta, estados e descrição",
                evento.consulta() == consulta
                        && evento.estadoAnterior().equals("AGENDADA")
                        && evento.estadoNovo().equals("EM_ATENDIMENTO")
                        && evento.descricao().equals("Ana | AGENDADA -> EM_ATENDIMENTO"));
    }

    static void publicadoraEntregaEventoATodosOsInscritos() {
        var service = new NotificacaoService();
        var primeiro = new Registrador();
        var segundo = new Registrador();
        service.adicionarObservador(primeiro);
        service.adicionarObservador(segundo);
        var consulta = consultaDaAna();

        service.notificarMudanca(consulta, "AGENDADA");

        // A consulta nasce AGENDADA e o estado atual é lido pela publicadora.
        verificar("todos os inscritos recebem o mesmo evento, com o estado atual da consulta",
                primeiro.eventos.size() == 1
                        && segundo.eventos.size() == 1
                        && primeiro.eventos.get(0) == segundo.eventos.get(0)
                        && primeiro.eventos.get(0).consulta() == consulta
                        && primeiro.eventos.get(0).estadoAnterior().equals("AGENDADA")
                        && primeiro.eventos.get(0).estadoNovo().equals("AGENDADA"));
    }

    static void inscricaoDuplicadaNotificaUmaVez() {
        var service = new NotificacaoService();
        var registrador = new Registrador();
        service.adicionarObservador(registrador);
        service.adicionarObservador(registrador);

        service.notificarMudanca(consultaDaAna(), "AGENDADA");

        verificar("inscrição repetida não duplica a notificação", registrador.eventos.size() == 1);
    }

    static void desinscricaoInterrompeNotificacoes() {
        var service = new NotificacaoService();
        var registrador = new Registrador();
        service.adicionarObservador(registrador);
        service.removerObservador(registrador);
        service.removerObservador(new Registrador());

        service.notificarMudanca(consultaDaAna(), "AGENDADA");

        verificar("observador removido não é notificado e remover não inscrito não falha",
                registrador.eventos.isEmpty());
    }

    static void falhaDeObservadorNaoInterrompeOsDemais() {
        var service = new NotificacaoService();
        var falha = new ObservadorConsulta() {
            @Override public void atualizar(EventoConsulta evento) {
                throw new IllegalStateException("setor indisponivel");
            }
        };
        var registrador = new Registrador();
        service.adicionarObservador(falha);
        service.adicionarObservador(registrador);

        var saida = capturar(() -> service.notificarMudanca(consultaDaAna(), "AGENDADA"));

        verificar("falha isolada não impede os outros e é relatada",
                registrador.eventos.size() == 1
                        && saida.contains("[Notificacao] observador falhou: setor indisponivel"));
    }

    static void desinscricaoDuranteNotificacaoNaoQuebra() {
        var service = new NotificacaoService();
        var segundo = new Registrador();
        var primeiro = new ObservadorConsulta() {
            @Override public void atualizar(EventoConsulta evento) {
                service.removerObservador(segundo);
            }
        };
        service.adicionarObservador(primeiro);
        service.adicionarObservador(segundo);

        service.notificarMudanca(consultaDaAna(), "AGENDADA");
        service.notificarMudanca(consultaDaAna(), "AGENDADA");

        verificar("desinscrição durante a notificação não lança e vale a partir da próxima",
                segundo.eventos.size() == 1);
    }

    static void enfermagemReageAEmAtendimentoECancelada() {
        var consulta = consultaDaAna();
        var saida = capturar(() -> {
            var enfermagem = new EnfermagemObservador();
            enfermagem.atualizar(new EventoConsulta(consulta, "AGENDADA", "EM_ATENDIMENTO"));
            enfermagem.atualizar(new EventoConsulta(consulta, "AGENDADA", "CANCELADA"));
            enfermagem.atualizar(new EventoConsulta(consulta, "AGENDADA", "CONCLUIDA"));
        });

        verificar("Enfermagem reage a EM_ATENDIMENTO e CANCELADA, ignora CONCLUIDA",
                saida.contains("[Enfermagem] Ana | AGENDADA -> EM_ATENDIMENTO")
                        && saida.contains("[Enfermagem] Ana | AGENDADA -> CANCELADA")
                        && !saida.contains("CONCLUIDA"));
    }

    static void farmaciaReageSomenteAConcluida() {
        var consulta = consultaDaAna();
        var saida = capturar(() -> {
            var farmacia = new FarmaciaObservador();
            farmacia.atualizar(new EventoConsulta(consulta, "AGENDADA", "EM_ATENDIMENTO"));
            farmacia.atualizar(new EventoConsulta(consulta, "EM_ATENDIMENTO", "CONCLUIDA"));
            farmacia.atualizar(new EventoConsulta(consulta, "AGENDADA", "CANCELADA"));
        });

        verificar("Farmácia reage somente a CONCLUIDA",
                saida.lines().count() == 1
                        && saida.contains("[Farmacia] separar medicação — Ana | EM_ATENDIMENTO -> CONCLUIDA"));
    }

    static void auditoriaReageATodasAsTransicoes() {
        var consulta = consultaDaAna();
        var saida = capturar(() -> {
            var auditoria = new AuditoriaObservador();
            auditoria.atualizar(new EventoConsulta(consulta, "AGENDADA", "EM_ATENDIMENTO"));
            auditoria.atualizar(new EventoConsulta(consulta, "EM_ATENDIMENTO", "CONCLUIDA"));
            auditoria.atualizar(new EventoConsulta(consulta, "AGENDADA", "CANCELADA"));
        });

        verificar("Auditoria registra todas as transições",
                saida.lines().count() == 3
                        && saida.contains("[Auditoria] evento registrado: Ana | AGENDADA -> EM_ATENDIMENTO")
                        && saida.contains("[Auditoria] evento registrado: Ana | EM_ATENDIMENTO -> CONCLUIDA")
                        && saida.contains("[Auditoria] evento registrado: Ana | AGENDADA -> CANCELADA"));
    }

    static void controladorDemonstraFluxoComDesinscricao() {
        var saida = capturar(() -> new NotificacaoController().dispararNotificacoes());
        var linhas = saida.lines().map(String::trim).toList();

        verificar("demo: Enfermagem e Auditoria na 1ª transição; só Farmácia na 2ª",
                linhas.contains("== Observer — Eventos e Assinantes ==")
                        && linhas.contains("[Enfermagem] Ana | AGENDADA -> EM_ATENDIMENTO")
                        && linhas.contains("[Auditoria] evento registrado: Ana | AGENDADA -> EM_ATENDIMENTO")
                        && linhas.contains("[Farmacia] separar medicação — Ana | EM_ATENDIMENTO -> CONCLUIDA")
                        && linhas.stream().filter(l -> l.startsWith("[Enfermagem]")).count() == 1
                        && linhas.stream().filter(l -> l.startsWith("[Auditoria]")).count() == 1
                        && linhas.stream().filter(l -> l.startsWith("[Farmacia]")).count() == 1);
    }

    private static Consulta consultaDaAna() {
        return new Consulta(
                new Paciente("Ana", "000.111.222-33"),
                new Medico("Carlos", "CRM-1234", "Clínico"),
                LocalDateTime.of(2026, 12, 2, 10, 0));
    }

    private static final class Registrador implements ObservadorConsulta {
        final List<EventoConsulta> eventos = new ArrayList<>();

        @Override public void atualizar(EventoConsulta evento) {
            eventos.add(evento);
        }
    }

    private static String capturar(Runnable acao) {
        var original = System.out;
        var buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer, true));
        try {
            acao.run();
        } finally {
            System.setOut(original);
        }
        return buffer.toString();
    }

    private static void verificar(String nome, boolean ok) {
        System.out.println((ok ? "[OK]    " : "[FALHA] ") + nome);
        if (!ok) falhas++;
    }
}
