package com.unifor.banco_de_dados.DTOs;

public record OperadorNodeDTO(
        String valor,
        OperadorNodeDTO esquerda,
        OperadorNodeDTO direita
) {
}
