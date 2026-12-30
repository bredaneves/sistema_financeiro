package br.com.sistemafinanceiro.processar.aplicacao;

import java.util.List;
import java.util.stream.Collectors;
import java.util.Map;
import java.util.function.Function;
import br.com.sistemafinanceiro.processar.dominio.AdaptadorDeBanco;
import br.com.sistemafinanceiro.processar.dominio.ExtratoInvalidoException;
import br.com.sistemafinanceiro.processar.dominio.Lancamento;
import br.com.sistemafinanceiro.processar.dominio.LancamentoNumerado;
import br.com.sistemafinanceiro.processar.dominio.NumeradorDeOcorrencias;

public class ProcessarExtrato {

    private final RepositorioDeUploads uploads;
    private final RepositorioDeArquivos arquivos;
    private final RepositorioDeLancamentos lancamentos;    
    private final Map<Integer, AdaptadorDeBanco> adaptadores;
    private final NumeradorDeOcorrencias numerador;    

    public ProcessarExtrato(RepositorioDeUploads uploads,
                            RepositorioDeArquivos arquivos,
                            RepositorioDeLancamentos lancamentos,
                            List<AdaptadorDeBanco> adaptadores,
                            NumeradorDeOcorrencias numerador) {
        this.uploads = uploads;
        this.arquivos = arquivos;
        this.lancamentos = lancamentos;
        this.adaptadores = adaptadores.stream()
                            .collect(Collectors.toUnmodifiableMap(AdaptadorDeBanco::codBanco, Function.identity()));
        this.numerador = numerador;
    }

    public ResultadoProcessamento processar(long idUpload) {
        // 1. Busca o upload; se não existe, é falha técnica
        UploadExtrato upload = uploads.buscar(idUpload)
                .orElseThrow(() -> new IllegalStateException("Upload não encontrado: " + idUpload));

        // 2. Marca PROCESSANDO
        long idArquivo = arquivos.iniciar(upload);

        // 3. Escolhe o adaptador do banco
        AdaptadorDeBanco adaptador = this.adaptadores.get(upload.codBanco());

        if (adaptador == null) {
            return rejeitar(idArquivo, "Banco não suportado: " + upload.codBanco());
        }

        try {
            // 4. Lê, numera, grava e conclui
            List<Lancamento> lidos = adaptador.ler(upload.conteudo());
            List<LancamentoNumerado> numerados = numerador.numerar(lidos);
            int novos = lancamentos.gravarNovos(idArquivo, upload, numerados);
            arquivos.concluir(idArquivo, lidos.size(), novos);
            return new ResultadoProcessamento.Concluido(lidos.size(), novos);
        } catch (ExtratoInvalidoException e) {
            String mensagem = e.getProblemas().stream()
                    .map(p -> "Linha " + p.linha() + ": " + p.motivo())
                    .collect(Collectors.joining("; "));
            return rejeitar(idArquivo, mensagem);
        }
    }

    private ResultadoProcessamento rejeitar(long idArquivo, String mensagem) {
        arquivos.registrarErro(idArquivo, mensagem);
        return new ResultadoProcessamento.Rejeitado(mensagem);
    }
}
