package com.unifor.banco_de_dados.service;

import com.unifor.banco_de_dados.util.Schema;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Service
public class OtimizacaoAlgebraService {

    private static final Pattern ATRIBUTO_QUALIFICADO = Pattern.compile("(\\w+)\\.(\\w+)");

    public String montarEtapaJuncao(String algebraInicial) {
        return normalizar(algebraInicial);
    }

    public String montarEtapaReducaoTuplas(String algebraInicial) {
        DadosAlgebra dados = extrairDadosDaAlgebraInicial(algebraInicial);

        String cadeiaJuncoes = montarCadeiaJuncoesComBlocos(
                dados.tabelaBase(),
                dados.joinParts(),
                montarBlocosComSelecao(dados)
        );

        return "\u03c0 " + dados.projecaoFinal() + " (" + cadeiaJuncoes + ")";
    }

    public String montarEtapaReducaoCampos(String algebraInicial) {
        DadosAlgebra dados = extrairDadosDaAlgebraInicial(algebraInicial);

        Map<String, String> blocosComSelecao = montarBlocosComSelecao(dados);
        Map<String, String> blocosComProjecao = aplicarProjecoesLocais(dados, blocosComSelecao);

        String cadeiaJuncoes = montarCadeiaJuncoesComBlocos(
                dados.tabelaBase(),
                dados.joinParts(),
                blocosComProjecao
        );

        return "\u03c0 " + dados.projecaoFinal() + " (" + cadeiaJuncoes + ")";
    }

    public String otimizar(String algebraInicial) {
        return montarEtapaReducaoCampos(algebraInicial);
    }

    private DadosAlgebra extrairDadosDaAlgebraInicial(String algebraInicial) {
        AlgebraInicialPartes partes = extrairPartesDaAlgebraInicial(algebraInicial);
        JoinParseResult joinParseResult = extrairJuncoes(partes.cadeiaJuncoes());

        return new DadosAlgebra(
                partes.projecaoFinal(),
                joinParseResult.tabelaBase(),
                joinParseResult.joinParts(),
                partes.condicoesWhere()
        );
    }

    private AlgebraInicialPartes extrairPartesDaAlgebraInicial(String algebraInicial) {
        String algebraNormalizada = normalizar(algebraInicial);

        OperacaoExterna projecao = extrairOperacaoExterna(algebraNormalizada, "\u03c0");
        String corpoInterno = projecao.conteudoInterno();

        if (corpoInterno.startsWith("\u03c3 ")) {
            OperacaoExterna selecao = extrairOperacaoExterna(corpoInterno, "\u03c3");
            List<String> condicoes = dividirCondicoes(selecao.argumento());

            return new AlgebraInicialPartes(
                    projecao.argumento(),
                    selecao.argumento(),
                    condicoes,
                    selecao.conteudoInterno()
            );
        }

        return new AlgebraInicialPartes(
                projecao.argumento(),
                null,
                new ArrayList<>(),
                corpoInterno
        );
    }

    private OperacaoExterna extrairOperacaoExterna(String expressao, String simbolo) {
        String expressaoNormalizada = normalizar(expressao);

        if (!expressaoNormalizada.startsWith(simbolo + " ")) {
            throw new IllegalArgumentException("Expressao de algebra invalida: " + expressao);
        }

        int inicioConteudo = encontrarInicioDoConteudo(expressaoNormalizada);
        String argumento = expressaoNormalizada.substring((simbolo + " ").length(), inicioConteudo).trim();
        String conteudoInterno = removerParentesesExternos(expressaoNormalizada.substring(inicioConteudo).trim());

        return new OperacaoExterna(argumento, conteudoInterno);
    }

    private int encontrarInicioDoConteudo(String expressao) {
        int profundidade = 0;

        for (int i = 0; i < expressao.length(); i++) {
            char caractere = expressao.charAt(i);

            if (caractere == '(') {
                if (profundidade == 0) {
                    return i;
                }
                profundidade++;
                continue;
            }

            if (caractere == ')') {
                profundidade--;
            }
        }

        throw new IllegalArgumentException("Nao foi possivel encontrar o conteudo da expressao: " + expressao);
    }

    private JoinParseResult extrairJuncoes(String cadeiaJuncoes) {
        String expressao = normalizar(cadeiaJuncoes);
        List<JoinPart> joinsInvertidos = new ArrayList<>();

        while (true) {
            String semParenteses = removerParentesesExternos(expressao);
            int indiceJoin = encontrarJoinNoNivelAtual(semParenteses);

            if (indiceJoin < 0) {
                return new JoinParseResult(semParenteses, inverterJuncoes(joinsInvertidos));
            }

            String ladoEsquerdo = semParenteses.substring(0, indiceJoin).trim();
            String resto = semParenteses.substring(indiceJoin + " |X| ".length()).trim();
            int ultimoEspaco = resto.lastIndexOf(' ');

            String condicao = resto.substring(0, ultimoEspaco).trim();
            String tabelaDireita = resto.substring(ultimoEspaco + 1).trim();

            joinsInvertidos.add(new JoinPart(tabelaDireita, condicao));
            expressao = ladoEsquerdo;
        }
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

    private List<JoinPart> inverterJuncoes(List<JoinPart> joinsInvertidos) {
        List<JoinPart> joins = new ArrayList<>();

        for (int i = joinsInvertidos.size() - 1; i >= 0; i--) {
            joins.add(joinsInvertidos.get(i));
        }

        return joins;
    }

    private List<String> dividirCondicoes(String whereCompleto) {
        List<String> condicoes = new ArrayList<>();

        if (whereCompleto == null || whereCompleto.isBlank()) {
            return condicoes;
        }

        String[] partes = whereCompleto.split("\\s+\\^\\s+");
        for (String parte : partes) {
            condicoes.add(parte.trim());
        }

        return condicoes;
    }

    private Map<String, String> montarBlocosComSelecao(DadosAlgebra dados) {
        Map<String, String> blocos = new LinkedHashMap<>();

        Set<String> tabelas = extrairTodasTabelas(dados);
        Map<String, String> tabelasCanonicas = criarMapaDeTabelasCanonicas(dados);
        Map<String, List<String>> condicoesPorTabela = separarCondicoesPorTabela(dados.whereParts(), tabelasCanonicas);

        for (String tabela : tabelas) {
            String bloco = tabela;
            List<String> condicoes = condicoesPorTabela.get(tabela);

            if (condicoes != null && !condicoes.isEmpty()) {
                bloco = "\u03c3 " + juntarComCircunflexo(condicoes) + " (" + bloco + ")";
            }

            blocos.put(tabela, bloco);
        }

        return blocos;
    }

    private Map<String, String> aplicarProjecoesLocais(DadosAlgebra dados, Map<String, String> blocosComSelecao) {
        Map<String, LinkedHashSet<String>> atributosPorTabela = descobrirAtributosNecessarios(dados);
        Map<String, String> blocosComProjecao = new LinkedHashMap<>();

        for (Map.Entry<String, String> entry : blocosComSelecao.entrySet()) {
            String tabela = entry.getKey();
            String bloco = entry.getValue();
            LinkedHashSet<String> atributos = atributosPorTabela.getOrDefault(tabela, new LinkedHashSet<>());

            if (!atributos.isEmpty()) {
                bloco = "\u03c0 " + String.join(", ", atributos) + " (" + bloco + ")";
            }

            blocosComProjecao.put(tabela, bloco);
        }

        return blocosComProjecao;
    }

    private Map<String, LinkedHashSet<String>> descobrirAtributosNecessarios(DadosAlgebra dados) {
        Map<String, LinkedHashSet<String>> atributosPorTabela = new LinkedHashMap<>();
        Map<String, String> tabelasCanonicas = criarMapaDeTabelasCanonicas(dados);

        for (String tabela : extrairTodasTabelas(dados)) {
            atributosPorTabela.put(tabela, new LinkedHashSet<>());
        }

        adicionarAtributosDaProjecaoFinal(dados, atributosPorTabela, tabelasCanonicas);
        adicionarAtributosDasJuncoes(dados.joinParts(), atributosPorTabela, tabelasCanonicas);

        return atributosPorTabela;
    }

    private void adicionarAtributosDaProjecaoFinal(
            DadosAlgebra dados,
            Map<String, LinkedHashSet<String>> atributosPorTabela,
            Map<String, String> tabelasCanonicas
    ) {
        String[] colunas = dados.projecaoFinal().split("\\s*,\\s*");

        for (String coluna : colunas) {
            String colunaLimpa = coluna.trim();
            Matcher matcher = ATRIBUTO_QUALIFICADO.matcher(colunaLimpa);

            if (matcher.matches()) {
                String tabela = normalizarNomeTabela(matcher.group(1), tabelasCanonicas);
                String atributo = matcher.group(2);
                atributosPorTabela.computeIfAbsent(tabela, key -> new LinkedHashSet<>())
                        .add(formatarAtributoQualificado(tabela, atributo));
                continue;
            }

            String tabelaEncontrada = descobrirTabelaDaColuna(colunaLimpa, dados);
            if (tabelaEncontrada != null) {
                atributosPorTabela.computeIfAbsent(tabelaEncontrada, key -> new LinkedHashSet<>())
                        .add(formatarAtributoQualificado(tabelaEncontrada, colunaLimpa));
            }
        }
    }

    private void adicionarAtributosDasJuncoes(
            List<JoinPart> joins,
            Map<String, LinkedHashSet<String>> atributosPorTabela,
            Map<String, String> tabelasCanonicas
    ) {
        for (JoinPart join : joins) {
            Matcher matcher = ATRIBUTO_QUALIFICADO.matcher(join.condition());
            while (matcher.find()) {
                String tabela = normalizarNomeTabela(matcher.group(1), tabelasCanonicas);
                String atributo = matcher.group(2);
                atributosPorTabela.computeIfAbsent(tabela, key -> new LinkedHashSet<>())
                        .add(formatarAtributoQualificado(tabela, atributo));
            }
        }
    }

    private String descobrirTabelaDaColuna(String coluna, DadosAlgebra dados) {
        for (String tabela : extrairTodasTabelas(dados)) {
            if (Schema.columnExists(tabela, coluna)) {
                return tabela;
            }
        }
        return null;
    }

    private Set<String> extrairTodasTabelas(DadosAlgebra dados) {
        LinkedHashSet<String> tabelas = new LinkedHashSet<>();
        tabelas.add(dados.tabelaBase());

        for (JoinPart join : dados.joinParts()) {
            tabelas.add(join.rightTable());
        }

        return tabelas;
    }

    private Map<String, List<String>> separarCondicoesPorTabela(
            List<String> condicoesWhere,
            Map<String, String> tabelasCanonicas
    ) {
        Map<String, List<String>> condicoesPorTabela = new LinkedHashMap<>();

        for (String condicao : condicoesWhere) {
            String tabelaDaCondicao = descobrirTabelaDaCondicao(condicao, tabelasCanonicas);

            if (tabelaDaCondicao == null) {
                continue;
            }

            condicoesPorTabela
                    .computeIfAbsent(tabelaDaCondicao, key -> new ArrayList<>())
                    .add(condicao);
        }

        return condicoesPorTabela;
    }

    private String descobrirTabelaDaCondicao(String condicao, Map<String, String> tabelasCanonicas) {
        LinkedHashSet<String> tabelas = new LinkedHashSet<>();
        Matcher matcher = ATRIBUTO_QUALIFICADO.matcher(condicao);

        while (matcher.find()) {
            tabelas.add(normalizarNomeTabela(matcher.group(1), tabelasCanonicas));
        }

        if (tabelas.size() == 1) {
            return tabelas.iterator().next();
        }

        return null;
    }

    private String montarCadeiaJuncoesComBlocos(String tabelaBase, List<JoinPart> joins, Map<String, String> blocos) {
        String resultado = blocos.getOrDefault(tabelaBase, tabelaBase);

        for (JoinPart join : joins) {
            String blocoEsquerda = prepararOperandoDeJuncao(resultado);
            String blocoDireita = prepararOperandoDeJuncao(blocos.getOrDefault(join.rightTable(), join.rightTable()));
            resultado = "(" + blocoEsquerda + " |X| " + join.condition() + " " + blocoDireita + ")";
        }

        return resultado;
    }

    private String prepararOperandoDeJuncao(String bloco) {
        if (bloco.startsWith("(") || bloco.matches("^\\w+$")) {
            return bloco;
        }

        return "(" + bloco + ")";
    }

    private Map<String, String> criarMapaDeTabelasCanonicas(DadosAlgebra dados) {
        Map<String, String> tabelasCanonicas = new LinkedHashMap<>();

        for (String tabela : extrairTodasTabelas(dados)) {
            tabelasCanonicas.put(tabela.toLowerCase(), tabela);
        }

        return tabelasCanonicas;
    }

    private String normalizarNomeTabela(String tabelaInformada, Map<String, String> tabelasCanonicas) {
        return tabelasCanonicas.getOrDefault(tabelaInformada.toLowerCase(), tabelaInformada);
    }

    private String formatarAtributoQualificado(String tabela, String atributo) {
        return tabela.toLowerCase() + "." + atributo;
    }

    private String normalizar(String texto) {
        return texto.trim().replaceAll("\\s+", " ");
    }

    private String removerParentesesExternos(String texto) {
        String atual = texto.trim();

        while (atual.startsWith("(") && atual.endsWith(")") && fechaTodoOBloque(atual)) {
            atual = atual.substring(1, atual.length() - 1).trim();
        }

        return atual;
    }

    private boolean fechaTodoOBloque(String texto) {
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

    private String juntarComCircunflexo(List<String> partes) {
        return String.join(" ^ ", partes);
    }

    private record OperacaoExterna(String argumento, String conteudoInterno) {
    }

    private record AlgebraInicialPartes(
            String projecaoFinal,
            String whereCompleto,
            List<String> condicoesWhere,
            String cadeiaJuncoes
    ) {
    }

    private record JoinParseResult(String tabelaBase, List<JoinPart> joinParts) {
    }

    private record JoinPart(String rightTable, String condition) {
    }

    private record DadosAlgebra(
            String projecaoFinal,
            String tabelaBase,
            List<JoinPart> joinParts,
            List<String> whereParts
    ) {
    }
}
