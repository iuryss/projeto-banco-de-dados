package com.unifor.banco_de_dados.service;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AlgebraServiceTest {

    private final AlgebraService service = new AlgebraService();

    @Test
    void deveConverterConsultaComUmaJuncaoNoFormatoAninhado() {
        String sql = "Select cliente.nome from Cliente Join pedido on cliente.idcliente = pedido.Cliente_idCliente";

        String algebra = service.converter(sql);

        assertEquals("\u03c0 cliente.nome ((Cliente |X| cliente.idcliente = pedido.Cliente_idCliente pedido))", algebra);
    }

    @Test
    void deveConverterConsultaComMultiplasJuncoesNoFormatoAninhado() {
        String sql = "Select Tb1.Nome, tb3.sal " +
                "From Tb1 " +
                "Join Tb2 on tb1.pk = tb2.fk " +
                "Join tb3 on tb2.pk = tb3.fk " +
                "Where tb1.id > 300 and tb3.sal <> 0";

        String algebra = service.converter(sql);

        assertEquals(
                "\u03c0 Tb1.Nome, tb3.sal (\u03c3 tb1.id > 300 ^ tb3.sal <> 0 (((Tb1 |X| tb1.pk = tb2.fk Tb2) |X| tb2.pk = tb3.fk tb3)))",
                algebra
        );
    }
}
