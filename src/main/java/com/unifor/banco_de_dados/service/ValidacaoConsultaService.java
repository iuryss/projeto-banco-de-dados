package com.unifor.banco_de_dados.service;

import com.unifor.banco_de_dados.DTOs.ValidationResult;
import com.unifor.banco_de_dados.util.Schema;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class ValidacaoConsultaService {

    private static final Set<String> OPERADORES_VALIDOS = Set.of("=", ">", "<", "<=", ">=", "<>");

    private static final Pattern ESTRUTURA = Pattern.compile(
            "^\\s*SELECT\\s+.+\\s+FROM\\s+\\w+(\\s+JOIN\\s+\\w+\\s+ON\\s+.+?)*(\\s+WHERE\\s+.+)?\\s*;?\\s*$",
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
            "ON\\s+(.+?)(?=\\s+JOIN|\\s+WHERE|\\s*;|$)",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );

    private static final Pattern WHERE_BLOCO = Pattern.compile(
            "WHERE\\s+(.+?)(?=\\s*;|$)",
            Pattern.CASE_INSENSITIVE | Pattern.DOTALL
    );

    private static final Pattern COLUNA_COM_TABELA = Pattern.compile(
            "(\\w+)\\.(\\w+)"
    );

    private static final Pattern CONDICAO_SIMPLES = Pattern.compile(
            "^\\(*\\s*([A-Za-z_]\\w*(?:\\.\\w+)?)\\s*(=|<>|<=|>=|<|>)\\s*('[^']*'|\\d+(?:\\.\\d+)?|[A-Za-z_]\\w*(?:\\.\\w+)?)\\s*\\)*$",
            Pattern.CASE_INSENSITIVE
    );

    public ValidationResult validar(String sql) {

        List<String> erros = new ArrayList<>();

        String sqlNormalizado = normalizarSql(sql);

        if (!ESTRUTURA.matcher(sqlNormalizado).matches()) {
            erros.add("Estrutura SQL invalida");
            return new ValidationResult(false, erros);
        }

        Set<String> tabelasUsadas = extrairTabelas(sqlNormalizado);

        validarSelect(sqlNormalizado, tabelasUsadas, erros);

        for (String tabela : tabelasUsadas) {
            if (!Schema.tableExists(tabela)) {
                erros.add("Tabela nÃ£o encontrada no schema: " + tabela);
            }
        }

        validarColunasReferenciadas(sqlNormalizado, erros);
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

    private String normalizarSql(String sql) {
        return sql.trim()
                .replaceAll(";\\s*$", "")
                .replaceAll("\\s+", " ");
    }

    private void validarSelect(String sql, Set<String> tabelasUsadas, List<String> erros) {
        Matcher selectMatcher = SELECT_COLS.matcher(sql);
        if (!selectMatcher.find()) {
            erros.add("Clasula SELECT invalida");
            return;
        }

        String blocoSelect = selectMatcher.group(1).trim();
        if (blocoSelect.equals("*")) {
            erros.add("SELECT * nao permitido. Informe as colunas explicitamente.");
            return;
        }

        String[] colunas = blocoSelect.split("\\s*,\\s*");
        for (String coluna : colunas) {
            if (coluna.isBlank() || coluna.equals("*")) {
                erros.add("clasula SELECT invalida");
                continue;
            }

            if (coluna.contains(".")) {
                validarColunaQualificada(coluna, erros);
            } else if (!colunaExisteEmAlgumaTabela(tabelasUsadas, coluna)) {
                erros.add("Coluna '" + coluna + "' nao existe nas tabelas informadas");
            }
        }
    }

    private void validarOperadores(String sql, List<String> erros) {
        validarBlocoCondicional(sql, ON_CONDICAO, "ON", erros);

        Matcher whereMatcher = WHERE_BLOCO.matcher(sql);
        if (whereMatcher.find()) {
            validarCondicoes(whereMatcher.group(1), "WHERE", erros);
        }
    }

    private void validarBlocoCondicional(String sql, Pattern pattern, String origem, List<String> erros) {
        Matcher matcher = pattern.matcher(sql);
        while (matcher.find()) {
            validarCondicoes(matcher.group(1), origem, erros);
        }
    }

    private void validarCondicoes(String bloco, String origem, List<String> erros) {
        String blocoNormalizado = bloco.trim();

        Matcher opMatcher = Pattern.compile("[!~@#$%&|]{1,2}").matcher(blocoNormalizado);
        if (opMatcher.find()) {
            erros.add("Operador invalido encontrado no " + origem + ": " + opMatcher.group());
            return;
        }

        if (Pattern.compile("\\b(OR|LIKE|BETWEEN|IN|NOT|IS)\\b", Pattern.CASE_INSENSITIVE)
                .matcher(blocoNormalizado)
                .find()) {
            erros.add("Condicao invalida no " + origem + ". Use apenas operadores suportados pelo projeto.");
            return;
        }

        String[] condicoes = blocoNormalizado.split("(?i)\\s+AND\\s+");
        for (String condicao : condicoes) {
            String condicaoLimpa = condicao.trim();
            if (condicaoLimpa.isBlank()) {
                erros.add("Condicao invalida no " + origem);
                continue;
            }

            Matcher matcher = CONDICAO_SIMPLES.matcher(condicaoLimpa);
            if (!matcher.matches()) {
                erros.add("Condicao invalida no " + origem + ": " + condicaoLimpa);
                continue;
            }

            String operador = matcher.group(2);
            if (!OPERADORES_VALIDOS.contains(operador)) {
                erros.add("Operador invalida encontrado no " + origem + ": " + operador);
            }
        }
    }

    private void validarColunasReferenciadas(String sql, List<String> erros) {
        Matcher matcher = COLUNA_COM_TABELA.matcher(sql);
        while (matcher.find()) {
            validarColunaQualificada(matcher.group(), erros);
        }
    }

    private void validarColunaQualificada(String referencia, List<String> erros) {
        String[] partes = referencia.split("\\.", 2);
        String tabela = partes[0];
        String coluna = partes[1];

        if (!Schema.tableExists(tabela)) {
            erros.add("Tabela referenciada nao existe: " + tabela);
        } else if (!Schema.columnExists(tabela, coluna)) {
            erros.add("Coluna '" + coluna + "' nao existe na tabela '" + tabela + "'");
        }
    }

    private boolean colunaExisteEmAlgumaTabela(Set<String> tabelasUsadas, String coluna) {
        for (String tabela : tabelasUsadas) {
            if (Schema.columnExists(tabela, coluna)) {
                return true;
            }
        }
        return false;
    }
}
