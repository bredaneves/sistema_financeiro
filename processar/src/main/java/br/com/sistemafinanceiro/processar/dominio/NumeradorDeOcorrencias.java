package br.com.sistemafinanceiro.processar.dominio;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class NumeradorDeOcorrencias {

    private record Chave(LocalDate data, String descricao, BigDecimal valor) {}

    public List<LancamentoNumerado> numerar(List<Lancamento> lancamentos) {
        Objects.requireNonNull(lancamentos, "lancamentos não pode ser nulo");

        Map<Chave, Integer> contadores = new HashMap<>();
        List<LancamentoNumerado> resultado = new ArrayList<>(lancamentos.size());

        for (Lancamento lancamento : lancamentos) {
            Objects.requireNonNull(lancamento, "lancamento não pode ser nulo");

            Chave chave = new Chave(
                lancamento.data(),
                lancamento.descricao(),
                lancamento.valor().stripTrailingZeros()
            );

            int ocorrencia = contadores.merge(chave, 1, Integer::sum);
            resultado.add(new LancamentoNumerado(lancamento, ocorrencia));
        }

        return resultado;
    }
}
