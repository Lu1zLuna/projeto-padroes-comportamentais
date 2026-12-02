package br.edu.clinica.memento;

public final class Prontuario {
    private String texto = "";

    public String getTexto() {
        return texto;
    }

    public void escrever(String texto) {
        this.texto = texto;
    }

    public Snapshot salvar() {
        return new Snapshot(texto);
    }

    public void restaurar(Snapshot snapshot) {
        texto = snapshot.texto;
    }

    public static final class Snapshot {
        private final String texto;

        private Snapshot(String texto) {
            this.texto = texto;
        }
    }
}
