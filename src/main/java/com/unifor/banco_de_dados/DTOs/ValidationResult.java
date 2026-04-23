package com.unifor.banco_de_dados.DTOs;

import java.util.List;

public record ValidationResult(
        boolean valido,
        List<String> erros
) {
}
