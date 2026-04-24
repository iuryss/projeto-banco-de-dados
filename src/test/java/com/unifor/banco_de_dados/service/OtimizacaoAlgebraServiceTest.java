package com.unifor.banco_de_dados.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OtimizacaoAlgebraServiceTest {

    private final OtimizacaoAlgebraService service = new OtimizacaoAlgebraService();
    private final AlgebraService algebraService = new AlgebraService();

    @Test
    void deveMontarEtapaDeJuncaoNoPadraoDoProfessor() {
        String sql = "Select Tb1.Nome, tb3.sal " +
                "From Tb1 " +
                "Join Tb2 on tb1.pk = tb2.fk " +
                "Join tb3 on tb2.pk = tb3.fk " +
                "Where tb1.id > 300 and tb3.sal <> 0";

        String algebraInicial = algebraService.converter(sql);
        String algebra = service.montarEtapaJuncao(algebraInicial);

        assertEquals(
                "\u03c0 tb1.Nome, tb3.sal (\u03c3 tb1.id > 300 ^ tb3.sal <> 0 (((Tb1 |X| tb1.pk = tb2.fk Tb2) |X| tb2.pk = tb3.fk Tb3)))",
                algebra
        );
    }

    @Test
    void deveAplicarHeuristicaDeReducaoDeTuplas() {
        String sql = "Select Tb1.Nome, tb3.sal " +
                "From Tb1 " +
                "Join Tb2 on tb1.pk = tb2.fk " +
                "Join tb3 on tb2.pk = tb3.fk " +
                "Where tb1.id > 300 and tb3.sal <> 0";

        String algebraInicial = algebraService.converter(sql);
        String algebra = service.montarEtapaReducaoTuplas(algebraInicial);

        assertEquals(
                "\u03c0 tb1.Nome, tb3.sal ((((\u03c3 tb1.id > 300 (Tb1)) |X| tb1.pk = tb2.fk Tb2) |X| tb2.pk = tb3.fk (\u03c3 tb3.sal <> 0 (Tb3))))",
                algebra
        );
    }

    @Test
    void deveAplicarHeuristicaDeReducaoDeCampos() {
        String sql = "Select cliente.nome, pedido.idPedido, pedido.DataPedido, pedido.ValorTotalPedido " +
                "from Cliente " +
                "Join pedido on cliente.idcliente = pedido.Cliente_idCliente " +
                "where cliente.TipoCliente_idTipoCliente = 1 and pedido.ValorTotalPedido = 0";

        String algebraInicial = algebraService.converter(sql);
        String algebra = service.otimizar(algebraInicial);

        assertEquals(
                "\u03c0 cliente.nome, pedido.idPedido, pedido.DataPedido, pedido.ValorTotalPedido " +
                        "(((\u03c0 cliente.nome, cliente.idcliente (\u03c3 cliente.TipoCliente_idTipoCliente = 1 (Cliente))) " +
                        "|X| cliente.idcliente = pedido.Cliente_idCliente " +
                        "(\u03c0 pedido.idPedido, pedido.DataPedido, pedido.ValorTotalPedido, pedido.Cliente_idCliente " +
                        "(\u03c3 pedido.ValorTotalPedido = 0 (Pedido)))))",
                algebra
        );
    }
}
