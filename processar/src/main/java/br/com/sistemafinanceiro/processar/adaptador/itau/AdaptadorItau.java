package br.com.sistemafinanceiro.processar.adaptador.itau;

import java.util.List;
import java.util.regex.Pattern;
import java.util.ArrayList;
import br.com.sistemafinanceiro.processar.dominio.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.CharBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.CharsetDecoder;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;

public class AdaptadorItau  implements AdaptadorDeBanco {

    private static final Pattern PADRAO_VALOR = Pattern.compile("-?\\d+,\\d{2}");    
    private static final java.time.format.DateTimeFormatter FORMATO_DATA = java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu").withResolverStyle(ResolverStyle.STRICT);
    private static final Charset WINDOWS_1252 = Charset.forName("windows-1252");
    
    @Override
    public int codBanco() {
        return 341;
    }    

    @Override
    public List<Lancamento> ler(byte[] conteudo) {
        
        // Implementação específica para ler os dados do banco Itaú

        if (conteudo == null) {
            throw new ExtratoInvalidoException(List.of(
                    new ProblemaDeLeitura(0, "Conteúdo do arquivo não pode ser nulo")
            ));
        }

        List<ProblemaDeLeitura> problemas = new ArrayList<>();
        final List<Lancamento> listaLanctos = new ArrayList<>();
        
        String conteudoStr = null;

        conteudoStr = decodificar(conteudo);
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
                data = LocalDate.parse(partes[0], FORMATO_DATA  );
            } catch (DateTimeParseException e) {
                problemasLinha.add(new ProblemaDeLeitura(nroLinha + 1, "Data inválida"));                
            }                

            if ( partes[1].isBlank() ) {
                problemasLinha.add(new ProblemaDeLeitura(nroLinha + 1, "Descrição em branco"));                
            }
            else { 
                descricao = partes[1];
            }                

            if ( !PADRAO_VALOR.matcher(partes[2]).matches() ) {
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


    private static String decodificar(byte[] conteudo) {
        try {
            return removerBom(decodificarEstrito(conteudo, StandardCharsets.UTF_8));
        } catch (CharacterCodingException utf8Erro) {
            try {
                return removerBom(decodificarEstrito(conteudo, WINDOWS_1252));
            } catch (CharacterCodingException winErro) {
                List<ProblemaDeLeitura> problemasArquivo = List.of(
                        new ProblemaDeLeitura(
                                0,
                                "Erro ao decodificar o conteúdo do arquivo (UTF-8 e windows-1252): " + winErro.getMessage()
                        )
                );
                throw new ExtratoInvalidoException(problemasArquivo);
            }
        }
    }

    private static String decodificarEstrito(byte[] conteudo, Charset charset) throws CharacterCodingException {
        CharsetDecoder decoder = charset.newDecoder()
                .onMalformedInput(CodingErrorAction.REPORT)
                .onUnmappableCharacter(CodingErrorAction.REPORT);
        CharBuffer buffer = decoder.decode(ByteBuffer.wrap(conteudo));
        return buffer.toString();
    }

    private static String removerBom(String texto) {
        return texto.startsWith("\uFEFF") ? texto.replaceFirst("^\uFEFF", "") : texto;
    }

}
