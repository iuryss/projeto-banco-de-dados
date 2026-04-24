package com.unifor.banco_de_dados.service;

import com.unifor.banco_de_dados.DTOs.ValidationResult;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ValidacaoConsultaServiceTest {

    private final ValidacaoConsultaService service = new ValidacaoConsultaService();

    @Test
    void deveAceitarConsultaBasicaComColunasExplicitas() {
        ValidationResult resultado = service.validar("SELECT idPedido, DataPedido FROM pedido");

        assertTrue(resultado.valido());
    }

    @Test
    void deveAceitarConsultaComJoinEOnValidos() {
        ValidationResult resultado = service.validar(
                "SELECT cliente.Nome, pedido.idPedido " +
                        "FROM cliente " +
                        "JOIN pedido ON cliente.idCliente = pedido.Cliente_idCliente " +
                        "WHERE pedido.ValorTotalPedido >= 10"
        );

        assertTrue(resultado.valido());
    }

    @Test
    void deveAceitarConsultaComPontoEVirgulaNoFinal() {
        ValidationResult resultado = service.validar(
                "SELECT cliente.nome FROM Cliente;"
        );

        assertTrue(resultado.valido());
    }

    @Test
    void deveAceitarConsultaComMaiusculasEMinusculasMisturadas() {
        ValidationResult resultado = service.validar(
                "select CLIENTE.nome from cLiEnTe where CLIENTE.IDCLIENTE = 1;"
        );

        assertTrue(resultado.valido());
    }

    @Test
    void deveRejeitarSelectAsterisco() {
        ValidationResult resultado = service.validar("SELECT * FROM pedido");

        assertFalse(resultado.valido());
    }

    @Test
    void deveRejeitarOperadorNaoSuportadoNoWhere() {
        ValidationResult resultado = service.validar(
                "SELECT idPedido FROM pedido WHERE ValorTotalPedido LIKE 10"
        );

        assertFalse(resultado.valido());
    }

    @Test
    void deveRejeitarJoinSemOn() {
        ValidationResult resultado = service.validar(
                "SELECT cliente.Nome FROM cliente JOIN pedido"
        );

        assertFalse(resultado.valido());
    }

    @Test
    void deveRejeitarColunaInexistenteNoSelect() {
        ValidationResult resultado = service.validar("SELECT colunaInexistente FROM pedido");

        assertFalse(resultado.valido());
    }
}
