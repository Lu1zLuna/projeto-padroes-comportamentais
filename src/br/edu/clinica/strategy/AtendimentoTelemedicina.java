package br.edu.clinica.strategy;

import br.edu.clinica.model.Paciente;

public class AtendimentoTelemedicina implements EstrategiaAtendimento {
    @Override public void atender(Paciente paciente){
        var link = "https://mediclinic.local/tele/" + paciente.getCpf();
        System.out.println("[Telemedicina] " + paciente.getNome()
                + " — link da teleconsulta enviado: " + link);
    }
}
