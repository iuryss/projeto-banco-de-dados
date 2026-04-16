package com.unifor.banco_de_dados.controller;


import com.unifor.banco_de_dados.DTOs.ConsultaRequestDTO;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/consulta")
public class ConsultaController {

    @PostMapping
    public void consulta(@RequestBody ConsultaRequestDTO consulta){
        return;
    }
}
