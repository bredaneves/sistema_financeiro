package br.com.sistemafinanceiro.processar.dominio;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class NumeradorDeOcorrenciasTest {

    private final NumeradorDeOcorrencias numerador = new NumeradorDeOcorrencias();

    private static Lancamento lancto(int dia, String descricao, String valor) {
        return new Lancamento(LocalDate.of(2026, 11, dia), descricao, new BigDecimal(valor));
    }

    private static List<Integer> ocorrenciasDe(List<LancamentoNumerado> numerados) {
        return numerados.stream().map(LancamentoNumerado::ocorrencia).toList();
    }

    @Test
    void listaVaziaDevolveListaVazia() {
        assertThat(numerador.numerar(List.of())).isEmpty();
    }

    @Test
    void lancamentoUnicoRecebeOcorrenciaUm() {
        var numerados = numerador.numerar(List.of(lancto(10, "PIX X", "-10.00")));

        assertThat(ocorrenciasDe(numerados)).containsExactly(1);
        assertThat(numerados.get(0).lancamento()).isEqualTo(lancto(10, "PIX X", "-10.00"));
    }

    @Test
    void linhasIdenticasRecebemOcorrenciasSequenciais() {
        var numerados = numerador.numerar(List.of(
                lancto(10, "PIX X", "-10.00"),
                lancto(10, "PIX X", "-10.00"),
                lancto(10, "PIX X", "-10.00")));

        assertThat(ocorrenciasDe(numerados)).containsExactly(1, 2, 3);
    }

    @Test
    void linhasDiferentesNaoSeContamJuntas() {
        var numerados = numerador.numerar(List.of(
                lancto(10, "PIX X", "-10.00"),
                lancto(11, "PIX X", "-10.00"),   // outro dia
                lancto(10, "PIX Y", "-10.00"),   // outra descrição
                lancto(10, "PIX X", "-10.01"))); // outro valor

        assertThat(ocorrenciasDe(numerados)).containsExactly(1, 1, 1, 1);
    }

    @Test
    void misturaPreservandoAOrdemDoArquivo() {
        var numerados = numerador.numerar(List.of(
                lancto(10, "A", "1.00"),
                lancto(10, "B", "1.00"),
                lancto(10, "A", "1.00"),
                lancto(10, "A", "1.00")));

        assertThat(ocorrenciasDe(numerados)).containsExactly(1, 1, 2, 3);
    }

    @Test
    void numerarDuasVezesAMesmaListaDaOMesmoResultado() {
        var lancamentos = List.of(lancto(10, "A", "1.00"), lancto(10, "A", "1.00"));

        assertThat(ocorrenciasDe(numerador.numerar(lancamentos))).containsExactly(1, 2);
        assertThat(ocorrenciasDe(numerador.numerar(lancamentos))).containsExactly(1, 2);
    }

    @Test
    void valoresIguaisComCasasDecimaisDiferentesSaoOMesmoLancamento() {
        var numerados = numerador.numerar(List.of(
                lancto(10, "A", "10.0"),
                lancto(10, "A", "10.00")));

        assertThat(ocorrenciasDe(numerados)).containsExactly(1, 2);
    }

    @Test
    void lancamentosNulosNaoSaoAceitos() {
        try {
            numerador.numerar(null);
        } catch (NullPointerException e) {
            assertThat(e).hasMessage("lancamentos não pode ser nulo");
        }
    }
}
