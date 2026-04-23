package com.unifor.banco_de_dados.service;

import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.*;

@Service
public class AlgebraService {

    private static final Pattern SELECT_COLS = Pattern.compile(
            "SELECT\\s+(.+?)\\s+FROM",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern FROM_TABELA = Pattern.compile(
            "FROM\\s+(\\w+)",
            Pattern.CASE_INSENSITIVE
    );

    // Captura o par: tabela do JOIN + condição do ON
    private static final Pattern JOIN_COM_ON = Pattern.compile(
            "JOIN\\s+(\\w+)\\s+ON\\s+(.+?)(?=\\s+JOIN|\\s+WHERE|$)",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );

    private static final Pattern WHERE_CONDICAO = Pattern.compile(
            "WHERE\\s+(.+?)(?=;|$)",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );


    public String converter(String sql) {

        String sqlNormalizado = sql.trim().replaceAll("\\s+", " ");

        String colunas = extrairColunas(sqlNormalizado);
        String juncoes = montarJuncoes(sqlNormalizado);
        String where   = extrairWhere(sqlNormalizado);

        return montar(colunas, juncoes, where);
    }


    private String extrairColunas(String sql) {
        Matcher m = SELECT_COLS.matcher(sql);
        if (m.find()) {
            return m.group(1).trim();
        }
        return "";
    }

    private String montarJuncoes(String sql) {

        Matcher fromMatcher = FROM_TABELA.matcher(sql);
        String resultado = "";
        if (fromMatcher.find()) {
            resultado = fromMatcher.group(1);
        }

        Matcher joinMatcher = JOIN_COM_ON.matcher(sql);
        while (joinMatcher.find()) {
            String tabela   = joinMatcher.group(1).trim();
            String condicao = joinMatcher.group(2).trim();
            resultado = resultado + " |X| " + condicao + " " + tabela;
        }

        return resultado;
    }


    private String extrairWhere(String sql) {
        Matcher m = WHERE_CONDICAO.matcher(sql);
        if (m.find()) {
            return m.group(1).trim().replaceAll("(?i)\\s+and\\s+", " ^ ");
        }
        return null;
    }


    private String montar(String colunas, String juncoes, String where) {

        String expressao = juncoes;

        if (where != null) {
            expressao = "σ " + where + " (" + expressao + ")";
        }

        expressao = "π " + colunas + " (" + expressao + ")";

        return expressao;
    }
}