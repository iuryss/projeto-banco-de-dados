package com.unifor.banco_de_dados.util;

import java.util.*;


public class Schema {

    private static final Map<String, Set<String>> DATABASE = new HashMap<>();

    static {

        DATABASE.put("endereco", Set.of(
                "idEndereco",
                "EnderecoPadrao",
                "Logradouro",
                "Numero",
                "Complemento",
                "Bairro",
                "Cidade",
                "UF",
                "CEP",
                "TipoEndereco_idTipoEndereco",
                "Cliente_idCliente"
        ));

        DATABASE.put("cliente", Set.of(
                "idCliente",
                "Nome",
                "Email",
                "Nascimento",
                "Senha",
                "TipoCliente_idTipoCliente",
                "DataRegistro"
        ));

        DATABASE.put("pedido", Set.of(
                "idPedido",
                "Status_idStatus",
                "DataPedido",
                "ValorTotalPedido",
                "Cliente_idCliente"
        ));

        DATABASE.put("produto", Set.of(
                "idProduto",
                "Nome",
                "Descricao",
                "Preco",
                "QuantEstoque",
                "Categoria_idCategoria"
        ));

        DATABASE.put("status", Set.of(
                "idStatus",
                "Descricao"
        ));

        DATABASE.put("pedido_has_produto", Set.of(
                "idPedidoProduto",
                "Pedido_idPedido",
                "Produto_idProduto",
                "Quantidade",
                "PrecoUnitario"
        ));

        DATABASE.put("categoria", Set.of(
                "idCategoria",
                "Descricao"
        ));

        DATABASE.put("tipoendereco", Set.of(
                "idTipoEndereco",
                "Descricao"
        ));

        DATABASE.put("tipocliente", Set.of(
                "idTipoCliente",
                "Descricao"
        ));

        DATABASE.put("telefone", Set.of(
                "Numero",
                "Cliente_idCliente"
        ));
    }

    public static boolean tableExists(String table) {
        return DATABASE.containsKey(table.toLowerCase());
    }

    public static boolean columnExists(String table, String column) {
        if (!DATABASE.containsKey(table.toLowerCase())) {
            return false;
        }

        for (String colunaExistente : DATABASE.get(table.toLowerCase())) {
            if (colunaExistente.equalsIgnoreCase(column)) {
                return true;
            }
        }

        return false;
    }
}
