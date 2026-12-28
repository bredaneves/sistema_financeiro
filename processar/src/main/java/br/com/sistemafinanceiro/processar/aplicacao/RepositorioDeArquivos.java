package br.com.sistemafinanceiro.processar.aplicacao;

public interface RepositorioDeArquivos {

    /** Cria (ou reaproveita) o registro de processamento, marca PROCESSANDO e devolve o id. */
    long iniciar(UploadExtrato upload);

    void concluir(long idArquivo, int lidos, int novos);

    void registrarErro(long idArquivo, String mensagem);
}
