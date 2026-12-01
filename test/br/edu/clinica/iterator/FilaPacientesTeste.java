package br.edu.clinica.iterator;

import br.edu.clinica.model.Paciente;
import br.edu.clinica.service.FilaService;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.NoSuchElementException;

// Testes do Iterator sem dependências externas (sem JUnit).
// Executar:
//   javac -d out $(find src test -name "*.java")
//   java -cp out br.edu.clinica.iterator.FilaPacientesTeste
public class FilaPacientesTeste {

    private static int falhas = 0;

    public static void main(String[] args) {
        chegadaPreservaOrdemDeEntrada();
        prioridadeColocaEmergenciaNaFrenteEMantemChegadaNoEmpate();
        iterablePadraoPercorrePorChegada();
        ordemPorNomeNaoExigeOutroIterador();
        iteradorPercorreCopiaENaoVeInclusaoPosterior();
        nextNoFimLancaExcecao();
        removeNaoAlteraAFila();
        entradaInvalidaEhRejeitada();
        servicoListaChegadaEPrioridade();
        servicoSemPrioridadeUsaNormal();
        servicoComFilaVazia();

        if (falhas > 0) {
            System.out.println("\n" + falhas + " teste(s) falharam.");
            System.exit(1);
        }
        System.out.println("\nTodos os testes do Iterator passaram.");
    }

    static void chegadaPreservaOrdemDeEntrada() {
        var fila = filaDeExemplo();
        verificar("chegada preserva a ordem de entrada",
                nomes(fila.iterator(OrdemFila.CHEGADA)).equals(List.of("Clara", "Diego", "Elena", "Fabio")));
    }

    static void prioridadeColocaEmergenciaNaFrenteEMantemChegadaNoEmpate() {
        var fila = filaDeExemplo();
        verificar("prioridade: emergência, preferencial e depois os normais na ordem de chegada",
                nomes(fila.iterator(OrdemFila.PRIORIDADE)).equals(List.of("Diego", "Elena", "Clara", "Fabio")));
    }

    static void iterablePadraoPercorrePorChegada() {
        var fila = filaDeExemplo();
        var peloForEach = new ArrayList<String>();
        for (Paciente paciente : fila) peloForEach.add(paciente.getNome());
        verificar("Iterable padrão é a ordem de chegada",
                peloForEach.equals(List.of("Clara", "Diego", "Elena", "Fabio")));
    }

    static void ordemPorNomeNaoExigeOutroIterador() {
        var fila = new FilaPacientes();
        fila.adicionar(new Paciente("Fabio", "555"), Prioridade.NORMAL);
        fila.adicionar(new Paciente("ana", "111"), Prioridade.NORMAL);
        var it = fila.iterator(OrdemFila.NOME);
        verificar("ordem por nome usa o mesmo IteradorFila",
                it instanceof IteradorFila<?> && nomes(it).equals(List.of("ana", "Fabio")));
    }

    static void iteradorPercorreCopiaENaoVeInclusaoPosterior() {
        var fila = new FilaPacientes();
        fila.adicionar(new Paciente("Clara", "222"), Prioridade.NORMAL);
        Iterator<Paciente> it = fila.iterator();
        fila.adicionar(new Paciente("Diego", "333"), Prioridade.EMERGENCIA);
        verificar("iterador não enxerga paciente incluído depois",
                nomes(it).equals(List.of("Clara")));
    }

    static void nextNoFimLancaExcecao() {
        var fila = new FilaPacientes();
        var it = fila.iterator();
        try {
            it.next();
            verificar("next no fim lança NoSuchElementException", false);
        } catch (NoSuchElementException e) {
            verificar("next no fim lança NoSuchElementException", !it.hasNext());
        }
    }

    static void removeNaoAlteraAFila() {
        var fila = filaDeExemplo();
        var it = fila.iterator();
        it.next();
        try {
            it.remove();
            verificar("remove pelo iterador é recusado", false);
        } catch (UnsupportedOperationException e) {
            verificar("remove pelo iterador é recusado e a fila continua intacta",
                    nomes(fila.iterator()).equals(List.of("Clara", "Diego", "Elena", "Fabio")));
        }
    }

    static void entradaInvalidaEhRejeitada() {
        var fila = new FilaPacientes();
        var pacienteOk = false;
        var prioridadeOk = false;
        try {
            fila.adicionar(null, Prioridade.NORMAL);
        } catch (IllegalArgumentException e) {
            pacienteOk = true;
        }
        try {
            fila.adicionar(new Paciente("Clara", "222"), null);
        } catch (IllegalArgumentException e) {
            prioridadeOk = true;
        }
        verificar("paciente e prioridade nulos são recusados", pacienteOk && prioridadeOk);
    }

    static void servicoListaChegadaEPrioridade() {
        var service = new FilaService();
        service.adicionar(new Paciente("Clara", "222"), Prioridade.NORMAL);
        service.adicionar(new Paciente("Diego", "333"), Prioridade.EMERGENCIA);
        service.adicionar(new Paciente("Elena", "444"), Prioridade.PREFERENCIAL);
        var saida = capturar(() -> {
            service.listar();
            service.listarPorPrioridade();
        });
        verificar("service mostra chegada e depois prioridade",
                saida.contains("Ordem de chegada:")
                        && saida.contains("Ordem de prioridade:")
                        && saida.indexOf("Clara") < saida.indexOf("Diego")
                        && saida.lastIndexOf("Diego") > saida.indexOf("Ordem de prioridade:")
                        && saida.lastIndexOf("Diego") < saida.lastIndexOf("Elena")
                        && saida.contains("[EMERGENCIA]")
                        && saida.contains("[PREFERENCIAL]"));
    }

    static void servicoSemPrioridadeUsaNormal() {
        var service = new FilaService();
        service.adicionar(new Paciente("Ana", "000"));
        var saida = capturar(service::listar);
        verificar("sem prioridade entra como NORMAL", saida.contains("Ana (000) [NORMAL]"));
    }

    static void servicoComFilaVazia() {
        var saida = capturar(() -> new FilaService().listar());
        verificar("fila vazia informa que não há pacientes", saida.contains("Fila vazia."));
    }

    private static FilaPacientes filaDeExemplo() {
        var fila = new FilaPacientes();
        fila.adicionar(new Paciente("Clara", "222"), Prioridade.NORMAL);
        fila.adicionar(new Paciente("Diego", "333"), Prioridade.EMERGENCIA);
        fila.adicionar(new Paciente("Elena", "444"), Prioridade.PREFERENCIAL);
        fila.adicionar(new Paciente("Fabio", "555"), Prioridade.NORMAL);
        return fila;
    }

    private static List<String> nomes(Iterator<Paciente> it) {
        var nomes = new ArrayList<String>();
        while (it.hasNext()) nomes.add(it.next().getNome());
        return nomes;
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
