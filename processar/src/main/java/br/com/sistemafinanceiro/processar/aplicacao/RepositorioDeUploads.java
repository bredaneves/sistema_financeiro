package br.com.sistemafinanceiro.processar.aplicacao;

import java.util.Optional;

public interface RepositorioDeUploads {

    Optional<UploadExtrato> buscar(long idUpload);
}
