package com.unifor.banco_de_dados.service;


import com.unifor.banco_de_dados.DTOs.AlgebraResult;
import com.unifor.banco_de_dados.DTOs.ValidationResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ConsultaService {

    @Autowired
    private ValidacaoConsultaService validacaoConsultaService;

    @Autowired
    private AlgebraService algebraService;

    public ValidationResult isValid(String consulta){
        ValidationResult resultado = validacaoConsultaService.validar(consulta);
        return resultado;
    }

    public AlgebraResult toAlgebra(String consulta){
        String algebra = algebraService.converter(consulta);
        return new AlgebraResult(algebra);
    }

}
