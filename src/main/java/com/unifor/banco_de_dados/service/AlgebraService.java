package com.unifor.banco_de_dados.service;

import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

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

    private static final Pattern JOIN_COM_ON = Pattern.compile(
            "JOIN\\s+(\\w+)\\s+ON\\s+(.+?)(?=\\s+JOIN|\\s+WHERE|$)",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );

    private static final Pattern WHERE_CONDICAO = Pattern.compile(
            "WHERE\\s+(.+?)(?=;|$)",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );

    public String converter(String sql) {

        String sqlNormalizado = normalizarSql(sql);

        String colunas = extrairColunas(sqlNormalizado);
        String juncoes = montarJuncoes(sqlNormalizado);
        String where = extrairWhere(sqlNormalizado);

        return montar(colunas, juncoes, where);
    }

    private String extrairColunas(String sql) {
        Matcher m = SELECT_COLS.matcher(sql);
        if (m.find()) {
            return normalizarQualificadores(m.group(1).trim());
        }
        return "";
    }

    private String montarJuncoes(String sql) {
        String tabelaBase = "";
        List<JoinPart> joins = new ArrayList<>();

        Matcher fromMatcher = FROM_TABELA.matcher(sql);
        if (fromMatcher.find()) {
            tabelaBase = formatarNomeRelacao(fromMatcher.group(1).trim());
        }

        Matcher joinMatcher = JOIN_COM_ON.matcher(sql);
        while (joinMatcher.find()) {
            String tabela = formatarNomeRelacao(joinMatcher.group(1).trim());
            String condicao = normalizarQualificadores(joinMatcher.group(2).trim());
            joins.add(new JoinPart(tabela, condicao));
        }

        if (joins.isEmpty()) {
            return tabelaBase;
        }

        String resultado = tabelaBase;
        for (int i = 0; i < joins.size(); i++) {
            JoinPart join = joins.get(i);
            resultado = resultado + " |X| " + join.condicao() + " " + join.tabelaDireita();

            if (joins.size() > 1 || i < joins.size() - 1) {
                resultado = "(" + resultado + ")";
            }
        }

        return resultado;
    }

    private String extrairWhere(String sql) {
        Matcher m = WHERE_CONDICAO.matcher(sql);
        if (m.find()) {
            return normalizarQualificadores(m.group(1).trim()).replaceAll("(?i)\\s+and\\s+", " ^ ");
        }
        return null;
    }

    private String montar(String colunas, String juncoes, String where) {

        String expressao = juncoes;

        if (where != null) {
            expressao = "\u03c3 " + where + " (" + expressao + ")";
        }

        expressao = "\u03c0 " + colunas + " (" + expressao + ")";

        return expressao;
    }

    private String normalizarSql(String sql) {
        return sql.trim()
                .replaceAll(";\\s*$", "")
                .replaceAll("\\s+", " ");
    }

    private String normalizarQualificadores(String texto) {
        Matcher matcher = Pattern.compile("(\\b\\w+)\\.").matcher(texto);
        StringBuffer resultado = new StringBuffer();

        while (matcher.find()) {
            matcher.appendReplacement(resultado, matcher.group(1).toLowerCase() + ".");
        }

        matcher.appendTail(resultado);
        return resultado.toString();
    }

    private String formatarNomeRelacao(String tabela) {
        if (tabela.isBlank()) {
            return tabela;
        }

        return Character.toUpperCase(tabela.charAt(0)) + tabela.substring(1);
    }

    private record JoinPart(String tabelaDireita, String condicao) {
    }
}
