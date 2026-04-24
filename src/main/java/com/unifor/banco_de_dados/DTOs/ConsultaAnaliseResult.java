package com.unifor.banco_de_dados.DTOs;

import java.util.List;

public record ConsultaAnaliseResult(
        boolean valido,
        List<String> erros,
        String algebraInicial,
        String algebraOtimizada,
        GrafoOperadoresResult grafo
) {
}
