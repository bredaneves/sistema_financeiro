package br.com.sistemafinanceiro.processar.adaptador.itau;

import br.com.sistemafinanceiro.processar.dominio.ExtratoInvalidoException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.assertj.core.api.Assertions.assertThat;

// Só roda quando a variável de ambiente EXTRATO_REAL_ITAU aponta para um arquivo.
// O arquivo real NUNCA entra no repositório; este teste só imprime contagens.
class AdaptadorItauExtratoRealTest {

    @Test
    @EnabledIfEnvironmentVariable(named = "EXTRATO_REAL_ITAU", matches = ".+")
    void leOExtratoRealSemProblemas() throws Exception {
        byte[] conteudo = Files.readAllBytes(Path.of(System.getenv("EXTRATO_REAL_ITAU")));
        try {
            var lancamentos = new AdaptadorItau().ler(conteudo);
            var soma = lancamentos.stream()
                    .map(l -> l.valor())
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            System.out.println("Lançamentos lidos: " + lancamentos.size() + " | soma dos valores: " + soma);
            assertThat(lancamentos).isNotEmpty();
        } catch (ExtratoInvalidoException e) {
            e.getProblemas().forEach(p -> System.out.println("Linha " + p.linha() + ": " + p.motivo()));
            throw e;
        }
    }
}
