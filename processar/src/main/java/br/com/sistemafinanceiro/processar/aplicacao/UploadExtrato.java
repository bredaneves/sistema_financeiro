package br.com.sistemafinanceiro.processar.aplicacao;

public record UploadExtrato(long id, long codUser, int codBanco, byte[] conteudo) {
}
