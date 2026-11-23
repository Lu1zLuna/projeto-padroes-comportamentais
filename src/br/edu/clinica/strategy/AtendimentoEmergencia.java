package br.edu.clinica.strategy;

import br.edu.clinica.model.Paciente;

public class AtendimentoEmergencia implements EstrategiaAtendimento {
    @Override public void atender(Paciente paciente){
        System.out.println("[Emergencia] " + paciente.getNome()
                + " — prioridade máxima; pula a fila e vai direto para a sala de emergência");
    }
}
