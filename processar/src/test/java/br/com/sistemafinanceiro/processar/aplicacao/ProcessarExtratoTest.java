package br.com.sistemafinanceiro.processar.aplicacao;

import br.com.sistemafinanceiro.processar.adaptador.itau.AdaptadorItau;
import br.com.sistemafinanceiro.processar.dominio.NumeradorDeOcorrencias;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ProcessarExtratoTest {

    @Mock
    RepositorioDeUploads uploads;
    @Mock
    RepositorioDeArquivos arquivos;
    @Mock
    RepositorioDeLancamentos lancamentos;

    private ProcessarExtrato processarExtrato;

    @BeforeEach
    void preparar() {
        processarExtrato = new ProcessarExtrato(
                uploads, arquivos, lancamentos,
                List.of(new AdaptadorItau()), new NumeradorDeOcorrencias());
    }

    private UploadExtrato upload(String conteudo) {
        return new UploadExtrato(7L, 1L, 341, conteudo.getBytes(StandardCharsets.UTF_8));
    }

    @Test
    void processaExtratoValidoEGravaOsLancamentosNumerados() {
        var upload = upload("10/11/2026;PIX X;-10,00\n10/11/2026;PIX X;-10,00");
        when(uploads.buscar(7L)).thenReturn(Optional.of(upload));
        when(arquivos.iniciar(upload)).thenReturn(70L);
        when(lancamentos.gravarNovos(eq(70L), eq(upload), anyList())).thenReturn(2);

        var resultado = processarExtrato.processar(7L);

        assertThat(resultado).isEqualTo(new ResultadoProcessamento.Concluido(2, 2));
        verify(arquivos).concluir(70L, 2, 2);
        verify(lancamentos).gravarNovos(eq(70L), eq(upload), argThat(lista ->
                lista.size() == 2
                        && lista.get(0).ocorrencia() == 1
                        && lista.get(1).ocorrencia() == 2));
    }

    @Test
    void rejeitaExtratoInvalidoRegistraOErroENaoGravaNada() {
        var upload = upload("05/11/2026;SO DOIS CAMPOS");
        when(uploads.buscar(7L)).thenReturn(Optional.of(upload));
        when(arquivos.iniciar(upload)).thenReturn(70L);

        var resultado = processarExtrato.processar(7L);

        assertThat(resultado).isInstanceOf(ResultadoProcessamento.Rejeitado.class);
        verify(arquivos).registrarErro(eq(70L), contains("Linha 1"));
        verify(lancamentos, never()).gravarNovos(anyLong(), any(), anyList());
        verify(arquivos, never()).concluir(anyLong(), anyInt(), anyInt());
    }

    @Test
    void rejeitaUploadComBancoSemAdaptadorERegistraErro() {
        var upload = new UploadExtrato(
                7L, 1L, 33, "10/11/2026;PIX X;-10,00".getBytes(StandardCharsets.UTF_8));
        when(uploads.buscar(7L)).thenReturn(Optional.of(upload));
        when(arquivos.iniciar(upload)).thenReturn(70L);

        var resultado = processarExtrato.processar(7L);

        assertThat(resultado).isInstanceOf(ResultadoProcessamento.Rejeitado.class);
        verify(arquivos).registrarErro(eq(70L), anyString());
        verifyNoInteractions(lancamentos);
        verify(arquivos, never()).concluir(anyLong(), anyInt(), anyInt());
    }

    @Test
    void lancaExcecaoQuandoUploadNaoExisteENaoInterageComArquivosOuLancamentos() {
        when(uploads.buscar(7L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> processarExtrato.processar(7L))
                .isInstanceOf(IllegalStateException.class);

        verifyNoInteractions(arquivos, lancamentos);
    }

    @Test
    void propagaFalhaTecnicaAoGravarSemRegistrarErroOuConcluir() {
        var upload = upload("10/11/2026;PIX X;-10,00");
        when(uploads.buscar(7L)).thenReturn(Optional.of(upload));
        when(arquivos.iniciar(upload)).thenReturn(70L);
        when(lancamentos.gravarNovos(eq(70L), eq(upload), anyList()))
                .thenThrow(new RuntimeException("banco fora"));

        assertThatThrownBy(() -> processarExtrato.processar(7L))
                .isInstanceOf(RuntimeException.class)
                .hasMessage("banco fora");

        verify(arquivos, never()).registrarErro(anyLong(), anyString());
        verify(arquivos, never()).concluir(anyLong(), anyInt(), anyInt());
    }
}
