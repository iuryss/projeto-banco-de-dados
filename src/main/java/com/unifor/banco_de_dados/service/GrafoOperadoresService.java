package com.unifor.banco_de_dados.service;

import com.unifor.banco_de_dados.DTOs.GrafoOperadoresResult;
import com.unifor.banco_de_dados.DTOs.OperadorNodeDTO;
import org.springframework.stereotype.Service;

@Service
public class GrafoOperadoresService {

    public GrafoOperadoresResult construir(String algebraOtimizada) {
        String algebraNormalizada = normalizar(algebraOtimizada);
        OperadorNodeDTO raiz = montarNo(algebraNormalizada);
        return new GrafoOperadoresResult(raiz);
    }

    private OperadorNodeDTO montarNo(String expressao) {
        String atual = removerParentesesExternos(normalizar(expressao));

        if (atual.startsWith("\u03c0 ")) {
            return montarOperadorUnario(atual, "\u03c0 ");
        }

        if (atual.startsWith("\u03c3 ")) {
            return montarOperadorUnario(atual, "\u03c3 ");
        }

        int indiceJoin = encontrarJoinNoNivelAtual(atual);
        if (indiceJoin >= 0) {
            return montarOperadorJuncao(atual, indiceJoin);
        }

        return new OperadorNodeDTO(atual, null, null);
    }

    private OperadorNodeDTO montarOperadorUnario(String expressao, String simbolo) {
        int inicioConteudo = encontrarInicioConteudo(expressao);
        String valor = expressao.substring(0, inicioConteudo).trim();
        String conteudo = expressao.substring(inicioConteudo).trim();

        return new OperadorNodeDTO(
                valor,
                montarNo(conteudo),
                null
        );
    }

    private OperadorNodeDTO montarOperadorJuncao(String expressao, int indiceJoin) {
        String ladoEsquerdo = expressao.substring(0, indiceJoin).trim();
        String resto = expressao.substring(indiceJoin + " |X| ".length()).trim();

        int inicioDireita = encontrarInicioOperandoDireito(resto);
        String condicao = resto.substring(0, inicioDireita).trim();
        String ladoDireito = resto.substring(inicioDireita).trim();

        return new OperadorNodeDTO(
                "|X| " + condicao,
                montarNo(ladoEsquerdo),
                montarNo(ladoDireito)
        );
    }

    private int encontrarInicioConteudo(String expressao) {
        for (int i = 0; i < expressao.length(); i++) {
            if (expressao.charAt(i) == '(') {
                return i;
            }
        }

        throw new IllegalArgumentException("Expressao invalida: " + expressao);
    }

    private int encontrarJoinNoNivelAtual(String expressao) {
        int profundidade = 0;

        for (int i = 0; i <= expressao.length() - 5; i++) {
            char caractere = expressao.charAt(i);

            if (caractere == '(') {
                profundidade++;
            } else if (caractere == ')') {
                profundidade--;
            }

            if (profundidade == 0 && expressao.startsWith(" |X| ", i)) {
                return i;
            }
        }

        return -1;
    }

    private int encontrarInicioOperandoDireito(String resto) {
        String texto = resto.trim();

        if (texto.endsWith(")")) {
            int profundidade = 0;

            for (int i = texto.length() - 1; i >= 0; i--) {
                char caractere = texto.charAt(i);

                if (caractere == ')') {
                    profundidade++;
                } else if (caractere == '(') {
                    profundidade--;
                }

                if (profundidade == 0) {
                    return i;
                }
            }
        }

        int ultimoEspaco = texto.lastIndexOf(' ');
        if (ultimoEspaco < 0) {
            return 0;
        }

        return ultimoEspaco + 1;
    }

    private String removerParentesesExternos(String texto) {
        String atual = texto.trim();

        while (atual.startsWith("(") && atual.endsWith(")") && fechaBlocoCompleto(atual)) {
            atual = atual.substring(1, atual.length() - 1).trim();
        }

        return atual;
    }

    private boolean fechaBlocoCompleto(String texto) {
        int profundidade = 0;

        for (int i = 0; i < texto.length(); i++) {
            char caractere = texto.charAt(i);

            if (caractere == '(') {
                profundidade++;
            } else if (caractere == ')') {
                profundidade--;
            }

            if (profundidade == 0 && i < texto.length() - 1) {
                return false;
            }
        }

        return profundidade == 0;
    }

    private String normalizar(String texto) {
        return texto.trim().replaceAll("\\s+", " ");
    }
}
