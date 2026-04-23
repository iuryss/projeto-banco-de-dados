package com.unifor.banco_de_dados.service;

import com.unifor.banco_de_dados.DTOs.ValidationResult;
import com.unifor.banco_de_dados.util.Schema;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.regex.*;

@Service
public class ValidacaoConsultaService {

    private static final Pattern ESTRUTURA = Pattern.compile(
            "^\\s*SELECT\\s+.+\\s+FROM\\s+\\w+(\\s+JOIN\\s+\\w+\\s+ON\\s+.+?)*(\\s+WHERE\\s+.+)?\\s*$",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );

    private static final Pattern SELECT_COLS = Pattern.compile(
            "SELECT\\s+(.+?)\\s+FROM",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern FROM_TABELA = Pattern.compile(
            "FROM\\s+(\\w+)",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern JOIN_TABELA = Pattern.compile(
            "JOIN\\s+(\\w+)\\s+ON",
            Pattern.CASE_INSENSITIVE
    );

    private static final Pattern ON_CONDICAO = Pattern.compile(
            "ON\\s+(.+?)(?=\\s+JOIN|\\s+WHERE|$)",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );

    private static final Pattern WHERE_BLOCO = Pattern.compile(
            "WHERE\\s+(.+)$",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );

    private static final Pattern COLUNA_COM_TABELA = Pattern.compile(
            "(\\w+)\\.(\\w+)"
    );


    public ValidationResult validar(String sql) {

        List<String> erros = new ArrayList<>();

        String sqlNormalizado = sql.trim().replaceAll("\\s+", " ");

        if (!ESTRUTURA.matcher(sqlNormalizado).matches()) {
            erros.add("Estrutura SQL inválida");
            return new ValidationResult(false, erros);
        }

        Set<String> tabelasUsadas = extrairTabelas(sqlNormalizado);

        for (String tabela : tabelasUsadas) {
            if (!Schema.tableExists(tabela)) {
                erros.add("Tabela não encontrada no schema: " + tabela);
            }
        }

        validarColunas(sqlNormalizado, erros);

        validarOperadores(sqlNormalizado, erros);

        return new ValidationResult(erros.isEmpty(), erros);
    }


    private Set<String> extrairTabelas(String sql) {
        Set<String> tabelas = new LinkedHashSet<>();

        Matcher fromMatcher = FROM_TABELA.matcher(sql);
        if (fromMatcher.find()) {
            tabelas.add(fromMatcher.group(1).toLowerCase());
        }

        Matcher joinMatcher = JOIN_TABELA.matcher(sql);
        while (joinMatcher.find()) {
            tabelas.add(joinMatcher.group(1).toLowerCase());
        }

        return tabelas;
    }

    private void validarColunas(String sql, List<String> erros) {
        Matcher m = COLUNA_COM_TABELA.matcher(sql);
        while (m.find()) {
            String tabela = m.group(1);
            String coluna = m.group(2);

            if (!Schema.tableExists(tabela)) {
                erros.add("Tabela referenciada não existe: " + tabela);
            } else if (!Schema.columnExists(tabela, coluna)) {
                erros.add("Coluna '" + coluna + "' não existe na tabela '" + tabela + "'");
            }
        }
    }

    private void validarOperadores(String sql, List<String> erros) {
        Matcher whereMatcher = WHERE_BLOCO.matcher(sql);
        if (!whereMatcher.find()) return;

        String whereBloco = whereMatcher.group(1);

        Pattern operadorInvalido = Pattern.compile("[!~@#$%&|]{1,2}");
        Matcher opMatcher = operadorInvalido.matcher(whereBloco);
        if (opMatcher.find()) {
            erros.add("Operador inválido encontrado no WHERE: " + opMatcher.group());
        }
    }

}
