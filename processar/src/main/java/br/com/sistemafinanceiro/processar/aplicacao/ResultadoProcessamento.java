package br.com.sistemafinanceiro.processar.aplicacao;

public sealed interface ResultadoProcessamento {

    record Concluido(int lidos, int novos) implements ResultadoProcessamento {
    }

    record Rejeitado(String motivo) implements ResultadoProcessamento {
    }
}
