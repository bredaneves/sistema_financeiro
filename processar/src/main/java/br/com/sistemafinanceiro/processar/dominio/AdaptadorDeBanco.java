package br.com.sistemafinanceiro.processar.dominio;

import java.util.List;

public interface AdaptadorDeBanco {

    int codBanco();

    List<Lancamento> ler(byte[] conteudo);
}
