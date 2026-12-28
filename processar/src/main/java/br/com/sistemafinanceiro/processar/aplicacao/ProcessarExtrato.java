package br.com.sistemafinanceiro.processar.aplicacao;

import br.com.sistemafinanceiro.processar.dominio.AdaptadorDeBanco;
import br.com.sistemafinanceiro.processar.dominio.NumeradorDeOcorrencias;

import java.util.List;

public class ProcessarExtrato {

    public ProcessarExtrato(RepositorioDeUploads uploads,
                            RepositorioDeArquivos arquivos,
                            RepositorioDeLancamentos lancamentos,
                            List<AdaptadorDeBanco> adaptadores,
                            NumeradorDeOcorrencias numerador) {
    }

    public ResultadoProcessamento processar(long idUpload) {
        return null;
    }
}
