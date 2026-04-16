package com.unifor.banco_de_dados.DTOs;

import jakarta.validation.constraints.NotBlank;

public record ConsultaRequestDTO(

        @NotBlank(message = "A consulta não pode ser vazia")
        String consulta
) {
}
