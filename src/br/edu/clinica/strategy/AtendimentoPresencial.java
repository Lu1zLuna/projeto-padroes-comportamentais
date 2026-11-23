package br.edu.clinica.strategy;

import br.edu.clinica.model.Paciente;

public class AtendimentoPresencial implements EstrategiaAtendimento {
    @Override public void atender(Paciente paciente){
        System.out.println("[Presencial] " + paciente.getNome()
                + " — check-in na recepção; aguardar chamada no consultório");
    }
}
