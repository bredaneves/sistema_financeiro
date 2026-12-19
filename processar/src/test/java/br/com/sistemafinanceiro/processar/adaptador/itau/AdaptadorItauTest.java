package br.com.sistemafinanceiro.processar.adaptador.itau;

import br.com.sistemafinanceiro.processar.dominio.ExtratoInvalidoException;
import br.com.sistemafinanceiro.processar.dominio.ProblemaDeLeitura;
import br.com.sistemafinanceiro.processar.dominio.Lancamento;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class AdaptadorItauTest {

    private final AdaptadorItau adaptador = new AdaptadorItau();

    private byte[] texto(String conteudo) {
        return conteudo.getBytes(StandardCharsets.UTF_8);
    }

    @Test
    void leUmLancamentoDeCredito() {
        var lancamentos = adaptador.ler(texto("06/11/2026;PIX TRANSF Beltrano06/11;500,00"));

        assertThat(lancamentos).containsExactly(
                new Lancamento(LocalDate.of(2026, 11, 6), "PIX TRANSF Beltrano06/11", new BigDecimal("500.00")));
    }

    @Test
    void leVariasLinhasComQuebraDeLinhaDoWindows() {
        var lancamentos = adaptador.ler(texto(
                "04/11/2026;DA ENERGIA ELETRICA 1234;-150,00\r\n06/11/2026;PIX TRANSF Beltrano06/11;500,00\r\n"));

        assertThat(lancamentos).hasSize(2);
        assertThat(lancamentos.get(1).valor()).isEqualByComparingTo("500.00");
    }

    @Test
    void ignoraLinhasEmBranco() {
        var lancamentos = adaptador.ler(texto("\n04/11/2026;DESCRICAO A;1,00\n\n   \n05/11/2026;DESCRICAO B;2,00\n"));

        assertThat(lancamentos).hasSize(2);
    }

        @Test
    void leUmLancamentoDeDebito() {
        var lancamentos = adaptador.ler(texto("04/11/2026;DA ENERGIA ELETRICA 1234;-150,00"));

        assertThat(lancamentos).containsExactly(
                new Lancamento(LocalDate.of(2026, 11, 4), "DA ENERGIA ELETRICA 1234", new BigDecimal("-150.00")));
    }

    // Lê o arquivo esperando que seja rejeitado, e devolve os problemas relatados.
    private List<ProblemaDeLeitura> problemasDe(String conteudo) {
        byte[] bytes = conteudo == null ? null : texto(conteudo);
        try {
            adaptador.ler(bytes);
        } catch (ExtratoInvalidoException e) {
            return e.getProblemas();
        }
        throw new AssertionError("O arquivo deveria ter sido rejeitado: " + conteudo);
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "05/11/2026;SO DOIS CAMPOS",
            "05/11/2026;A;1,00;CAMPO EXTRA",
            "05/11/2026;VALOR VAZIO;",
            "31/02/2026;DATA INEXISTENTE;1,00",
            "2026-11-05;DATA EM OUTRO FORMATO;1,00",
            "05/11/2026;VALOR COM LETRAS;abc",
            "05/11/2026;NOTACAO CIENTIFICA;1e5",
            "05/11/2026;;1,00"
    })
    void rejeitaLinhaInvalida(String linha) {
        var problemas = problemasDe(linha);

        assertThat(problemas).hasSize(1);
        assertThat(problemas.get(0).linha()).isEqualTo(1);
    }

    @Test
    void relataTodasAsLinhasComProblemaContandoAsLinhasEmBranco() {
        var problemas = problemasDe(
                "04/11/2026;A;1,00\n\nSO UM CAMPO\n05/11/2026;B;2,00\n06/11/2026;C;abc");                

        assertThat(problemas).extracting(ProblemaDeLeitura::linha).containsExactly(3, 5);
        assertThat(problemas).allSatisfy(p -> assertThat(p.motivo()).isNotBlank());
    }

    @Test
    void reutilizarOMesmoAdaptadorNaoContaminaAsProximasLeituras() {
        problemasDe("05/11/2026;VALOR INVALIDO;abc"); // primeira leitura: rejeitada

        var lancamentos = adaptador.ler(texto("04/11/2026;DESCRICAO VALIDA;1,00"));

        assertThat(lancamentos).hasSize(1);
    }


    @Test
    void decodificaArquivoEmUtf8ComAcento() {
        var lancamentos = adaptador.ler(
                "04/11/2026;PAGAMENTO ACAO CORPORAÇÃO;1,00".getBytes(StandardCharsets.UTF_8));

        assertThat(lancamentos.get(0).descricao()).isEqualTo("PAGAMENTO ACAO CORPORAÇÃO");
    }

    @Test
    void decodificaArquivoEmIso88591ComAcento() {
        var lancamentos = adaptador.ler(
                "04/11/2026;PAGAMENTO ACAO CORPORAÇÃO;1,00".getBytes(StandardCharsets.ISO_8859_1));

        assertThat(lancamentos.get(0).descricao()).isEqualTo("PAGAMENTO ACAO CORPORAÇÃO");
    }

    @Test
    void ignoraAMarcaDeUtf8NoInicioDoArquivo() {
        byte[] bom = {(byte) 0xEF, (byte) 0xBB, (byte) 0xBF};
        byte[] corpo = "04/11/2026;DESCRICAO;1,00".getBytes(StandardCharsets.UTF_8);
        byte[] conteudo = new byte[bom.length + corpo.length];
        System.arraycopy(bom, 0, conteudo, 0, bom.length);
        System.arraycopy(corpo, 0, conteudo, bom.length, corpo.length);

        assertThat(adaptador.ler(conteudo)).hasSize(1);
    }

    
    @Test
    void rejeitaArquivoNulo() {
        try {
            adaptador.ler(null);
            throw new AssertionError("O arquivo nulo deveria ter sido rejeitado");
        } catch (ExtratoInvalidoException e) {
            var problemas = e.getProblemas();
            assertThat(problemas).hasSize(1);
            assertThat(problemas.get(0).linha()).isEqualTo(0);
            assertThat(problemas.get(0).motivo()).isNotBlank();
        }
    }
}
