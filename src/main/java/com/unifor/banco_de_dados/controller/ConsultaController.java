package com.unifor.banco_de_dados.controller;

import com.unifor.banco_de_dados.DTOs.ConsultaAnaliseResult;
import com.unifor.banco_de_dados.DTOs.ConsultaRequestDTO;
import com.unifor.banco_de_dados.DTOs.ValidationResult;
import com.unifor.banco_de_dados.service.ConsultaService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/consulta")
public class ConsultaController {

    @Autowired
    private ConsultaService consultaService;

    @PostMapping
    public ResponseEntity<ValidationResult> consulta(@RequestBody @Valid ConsultaRequestDTO dto) {
        ValidationResult resultado = consultaService.isValid(dto.consulta());

        if (resultado.valido()) {


            return ResponseEntity.ok(resultado);

        } else {
            return ResponseEntity.badRequest().body(resultado);
        }
    }

    @PostMapping("/analisar")
    public ResponseEntity<ConsultaAnaliseResult> analisar(@RequestBody @Valid ConsultaRequestDTO dto) {
        ConsultaAnaliseResult resultado = consultaService.analyze(dto.consulta());

        if (resultado.valido()) {
            return ResponseEntity.ok(resultado);
        }

        return ResponseEntity.badRequest().body(resultado);
    }

}
