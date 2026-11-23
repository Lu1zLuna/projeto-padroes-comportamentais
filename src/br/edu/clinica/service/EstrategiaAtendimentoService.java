package br.edu.clinica.service;

import br.edu.clinica.model.Paciente;
import br.edu.clinica.strategy.EstrategiaAtendimento;

public class EstrategiaAtendimentoService {
    private EstrategiaAtendimento estrategia;

    public void setEstrategia(EstrategiaAtendimento estrategia){
        this.estrategia = estrategia;
    }

    public void atender(Paciente p){
        if (estrategia == null) {
            throw new IllegalStateException("nenhuma estratégia de atendimento definida");
        }
        estrategia.atender(p);
    }
}
