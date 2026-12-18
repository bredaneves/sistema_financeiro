package br.com.sistemafinanceiro.processar.adaptador.itau;

import java.util.List;
import java.util.regex.Pattern;
import java.util.ArrayList;
import br.com.sistemafinanceiro.processar.dominio.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

public class AdaptadorItau  implements AdaptadorDeBanco {

    private static final Pattern pattern = Pattern.compile("-?\\d+,\\d{2}");
    private final java.time.format.DateTimeFormatter dateTimeFormatter = java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    
    @Override
    public int codBanco() {
        return 341;
    }    

    @Override
    public List<Lancamento> ler(byte[] conteudo) {
        
        // Implementação específica para ler os dados do banco Itaú  

        List<ProblemaDeLeitura> problemas = new ArrayList<>();
        final List<Lancamento> listaLanctos = new ArrayList<>();
        String conteudoStr = new String(conteudo, StandardCharsets.UTF_8);

        List<String> linhas = conteudoStr.lines().toList();        

        for (int i = 0; i < linhas.size(); i++) {

            String linha = linhas.get(i).trim();
            if (linha.isBlank()) {
                continue; // em branco: ignorada, mas conta na numeração das linhas
            }            

            try {
                Lancamento lancamento = lerLinha(linha, i);
                listaLanctos.add(lancamento);
            } catch (ExtratoInvalidoException e) {
                problemas.addAll(e.getProblemas());
            }
        }        

        if (!problemas.isEmpty()) throw new ExtratoInvalidoException(problemas);

        return listaLanctos;
    }


    Lancamento lerLinha(String linha, int nroLinha) {

        List<ProblemaDeLeitura> problemasLinha = new ArrayList<>();

        String[] partes = linha.split(";", -1);
        String descricao = null;
        LocalDate data = null;
        BigDecimal valor = null;

        if (partes.length == 3) {            
            
            try {
                data = LocalDate.parse(partes[0], dateTimeFormatter  );
            } catch (DateTimeParseException e) {
                problemasLinha.add(new ProblemaDeLeitura(nroLinha + 1, "Data inválida"));                
            }                

            if ( partes[1].isBlank() ) {
                problemasLinha.add(new ProblemaDeLeitura(nroLinha + 1, "Descrição em branco"));                
            }
            else { 
                descricao = partes[1];
            }                

            if ( !pattern.matcher(partes[2]).matches() ) {
                problemasLinha.add(new ProblemaDeLeitura(nroLinha + 1, "Valor inválido"));                
            }
            else {
                valor = new BigDecimal(partes[2].replace(",", "."));
            }                                            
        }
        else {
            problemasLinha.add(new ProblemaDeLeitura(nroLinha + 1, "Linha com número de campos inválido"));
        }

        if (!problemasLinha.isEmpty()) {            
            throw new ExtratoInvalidoException(problemasLinha);
        }
        else {
            return new Lancamento(data, descricao, valor);
        }

    }

}
