package br.edu.clinica.strategy;

import br.edu.clinica.model.Paciente;
import br.edu.clinica.service.EstrategiaAtendimentoService;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;

// Testes do Strategy sem dependências externas (sem JUnit).
// Executar:
//   javac -d out $(find src test -name "*.java")
//   java -cp out br.edu.clinica.strategy.EstrategiaAtendimentoTeste
public class EstrategiaAtendimentoTeste {

    private static int falhas = 0;
    private static final Paciente PACIENTE = new Paciente("Igor", "555");

    public static void main(String[] args){
        presencialFazCheckIn();
        telemedicinaGeraLink();
        emergenciaPulaFila();
        contextoTrocaEstrategiaEmRuntime();
        novaEstrategiaNaoExigeAlterarContexto();
        contextoSemEstrategiaFalha();

        if (falhas > 0) {
            System.out.println("\n" + falhas + " teste(s) falharam.");
            System.exit(1);
        }
        System.out.println("\nTodos os testes do Strategy passaram.");
    }

    static void presencialFazCheckIn(){
        var saida = capturar(() -> new AtendimentoPresencial().atender(PACIENTE));
        verificar("presencial faz check-in", saida.startsWith("[Presencial] Igor") && saida.contains("check-in"));
    }

    static void telemedicinaGeraLink(){
        var saida = capturar(() -> new AtendimentoTelemedicina().atender(PACIENTE));
        verificar("telemedicina gera link", saida.startsWith("[Telemedicina] Igor") && saida.contains("/tele/555"));
    }

    static void emergenciaPulaFila(){
        var saida = capturar(() -> new AtendimentoEmergencia().atender(PACIENTE));
        verificar("emergência pula a fila", saida.startsWith("[Emergencia] Igor") && saida.contains("pula a fila"));
    }

    static void contextoTrocaEstrategiaEmRuntime(){
        var service = new EstrategiaAtendimentoService();

        service.setEstrategia(new AtendimentoPresencial());
        var s1 = capturar(() -> service.atender(PACIENTE));
        service.setEstrategia(new AtendimentoTelemedicina());
        var s2 = capturar(() -> service.atender(PACIENTE));
        service.setEstrategia(new AtendimentoEmergencia());
        var s3 = capturar(() -> service.atender(PACIENTE));

        verificar("context delega para a estratégia atual",
                s1.startsWith("[Presencial]") && s2.startsWith("[Telemedicina]") && s3.startsWith("[Emergencia]"));
    }

    static void novaEstrategiaNaoExigeAlterarContexto(){
        // 4º modo criado só aqui no teste: o Context não precisa mudar.
        EstrategiaAtendimento domiciliar = p -> System.out.println("[Domiciliar] " + p.getNome());
        var service = new EstrategiaAtendimentoService();
        service.setEstrategia(domiciliar);
        var saida = capturar(() -> service.atender(PACIENTE));
        verificar("nova estratégia sem alterar o Context", saida.startsWith("[Domiciliar] Igor"));
    }

    static void contextoSemEstrategiaFalha(){
        var service = new EstrategiaAtendimentoService();
        try {
            service.atender(PACIENTE);
            verificar("context sem estratégia lança exceção", false);
        } catch (IllegalStateException e) {
            verificar("context sem estratégia lança exceção", true);
        }
    }

    private static String capturar(Runnable acao){
        var original = System.out;
        var buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer, true));
        try {
            acao.run();
        } finally {
            System.setOut(original);
        }
        return buffer.toString().trim();
    }

    private static void verificar(String nome, boolean ok){
        System.out.println((ok ? "[OK]    " : "[FALHA] ") + nome);
        if (!ok) falhas++;
    }
}
