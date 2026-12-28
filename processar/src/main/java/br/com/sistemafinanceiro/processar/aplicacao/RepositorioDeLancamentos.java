package br.com.sistemafinanceiro.processar.aplicacao;

import br.com.sistemafinanceiro.processar.dominio.LancamentoNumerado;

import java.util.List;

public interface RepositorioDeLancamentos {

    /** Grava só os lançamentos que ainda não existem e devolve quantos eram novos. */
    int gravarNovos(long idArquivo, UploadExtrato upload, List<LancamentoNumerado> lancamentos);
}
