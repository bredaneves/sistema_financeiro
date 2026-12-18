package br.com.sistemafinanceiro.processar.dominio;

import java.util.List;

public class ExtratoInvalidoException extends RuntimeException {

    private final List<ProblemaDeLeitura> problemas;

    public ExtratoInvalidoException(List<ProblemaDeLeitura> problemas) {
        super("Extrato inválido: " + problemas.size() + " problema(s) encontrado(s).");
        this.problemas = List.copyOf(problemas);
    }

    public List<ProblemaDeLeitura> getProblemas() {
        return problemas;
    }
}
