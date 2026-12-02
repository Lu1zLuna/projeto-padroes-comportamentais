package br.edu.clinica.service;

import br.edu.clinica.model.Consulta;
import br.edu.clinica.model.TransicaoInvalidaException;

public class EstadoConsultaService {

    public void avancar(Consulta c){
        try {
            c.avancar();
            System.out.println("[Service] Estado => " + c.getEstado().getNome());
        } catch (TransicaoInvalidaException e) {
            System.out.println("[Service] Bloqueio => " + e.getMessage());
        }
    }

    public void cancelar(Consulta c){
        try {
            c.cancelar();
            System.out.println("[Service] Estado => " + c.getEstado().getNome());
        } catch (TransicaoInvalidaException e) {
            System.out.println("[Service] Bloqueio => " + e.getMessage());
        }
    }
}
