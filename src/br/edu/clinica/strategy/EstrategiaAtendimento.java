package br.edu.clinica.strategy;

import br.edu.clinica.model.Paciente;

public interface EstrategiaAtendimento {
    void atender(Paciente paciente);
}
