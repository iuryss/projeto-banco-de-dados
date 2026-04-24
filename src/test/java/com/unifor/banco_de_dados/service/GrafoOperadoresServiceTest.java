package com.unifor.banco_de_dados.service;

import com.unifor.banco_de_dados.DTOs.GrafoOperadoresResult;
import com.unifor.banco_de_dados.DTOs.OperadorNodeDTO;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;

class GrafoOperadoresServiceTest {

    private final AlgebraService algebraService = new AlgebraService();
    private final OtimizacaoAlgebraService otimizacaoAlgebraService = new OtimizacaoAlgebraService();
    private final GrafoOperadoresService grafoOperadoresService = new GrafoOperadoresService();

    @Test
    void deveConstruirGrafoAPartirDaAlgebraOtimizadaComUmaJuncao() {
        String sql = "Select cliente.nome, pedido.idPedido, pedido.DataPedido, pedido.ValorTotalPedido " +
                "from Cliente " +
                "Join pedido on cliente.idcliente = pedido.Cliente_idCliente " +
                "where cliente.TipoCliente_idTipoCliente = 1 and pedido.ValorTotalPedido = 0";

        String algebraInicial = algebraService.converter(sql);
        String algebraOtimizada = otimizacaoAlgebraService.otimizar(algebraInicial);

        GrafoOperadoresResult resultado = grafoOperadoresService.construir(algebraOtimizada);

        OperadorNodeDTO raiz = resultado.raiz();
        assertNotNull(raiz);
        assertEquals("\u03c0 cliente.nome, pedido.idPedido, pedido.DataPedido, pedido.ValorTotalPedido", raiz.valor());
        assertNull(raiz.direita());

        OperadorNodeDTO juncao = raiz.esquerda();
        assertEquals("|X| cliente.idcliente = pedido.Cliente_idCliente", juncao.valor());

        OperadorNodeDTO projecaoCliente = juncao.esquerda();
        assertEquals("\u03c0 cliente.nome, cliente.idcliente", projecaoCliente.valor());
        assertEquals("\u03c3 cliente.TipoCliente_idTipoCliente = 1", projecaoCliente.esquerda().valor());
        assertEquals("Cliente", projecaoCliente.esquerda().esquerda().valor());

        OperadorNodeDTO projecaoPedido = juncao.direita();
        assertEquals("\u03c0 pedido.idPedido, pedido.DataPedido, pedido.ValorTotalPedido, pedido.Cliente_idCliente", projecaoPedido.valor());
        assertEquals("\u03c3 pedido.ValorTotalPedido = 0", projecaoPedido.esquerda().valor());
        assertEquals("Pedido", projecaoPedido.esquerda().esquerda().valor());
    }

    @Test
    void deveConstruirGrafoAPartirDaAlgebraOtimizadaComJuncoesEncadeadas() {
        String sql = "Select Tb1.Nome, tb3.sal " +
                "From Tb1 " +
                "Join Tb2 on tb1.pk = tb2.fk " +
                "Join tb3 on tb2.pk = tb3.fk " +
                "Where tb1.id > 300 and tb3.sal <> 0";

        String algebraInicial = algebraService.converter(sql);
        String algebraOtimizada = otimizacaoAlgebraService.otimizar(algebraInicial);

        GrafoOperadoresResult resultado = grafoOperadoresService.construir(algebraOtimizada);

        OperadorNodeDTO raiz = resultado.raiz();
        assertEquals("\u03c0 tb1.Nome, tb3.sal", raiz.valor());

        OperadorNodeDTO juncaoFinal = raiz.esquerda();
        assertEquals("|X| tb2.pk = tb3.fk", juncaoFinal.valor());

        OperadorNodeDTO primeiraJuncao = juncaoFinal.esquerda();
        assertEquals("|X| tb1.pk = tb2.fk", primeiraJuncao.valor());

        OperadorNodeDTO projecaoTb1 = primeiraJuncao.esquerda();
        assertEquals("\u03c0 tb1.Nome, tb1.pk", projecaoTb1.valor());
        assertEquals("\u03c3 tb1.id > 300", projecaoTb1.esquerda().valor());
        assertEquals("Tb1", projecaoTb1.esquerda().esquerda().valor());

        OperadorNodeDTO projecaoTb2 = primeiraJuncao.direita();
        assertEquals("\u03c0 tb2.fk, tb2.pk", projecaoTb2.valor());
        assertEquals("Tb2", projecaoTb2.esquerda().valor());

        OperadorNodeDTO projecaoTb3 = juncaoFinal.direita();
        assertEquals("\u03c0 tb3.sal, tb3.fk", projecaoTb3.valor());
        assertEquals("\u03c3 tb3.sal <> 0", projecaoTb3.esquerda().valor());
        assertEquals("Tb3", projecaoTb3.esquerda().esquerda().valor());
    }
}
