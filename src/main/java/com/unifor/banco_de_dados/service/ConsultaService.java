package com.unifor.banco_de_dados.service;


import com.unifor.banco_de_dados.DTOs.AlgebraResult;
import com.unifor.banco_de_dados.DTOs.ConsultaAnaliseResult;
import com.unifor.banco_de_dados.DTOs.GrafoOperadoresResult;
import com.unifor.banco_de_dados.DTOs.ValidationResult;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ConsultaService {

    @Autowired
    private ValidacaoConsultaService validacaoConsultaService;

    @Autowired
    private AlgebraService algebraService;

    @Autowired
    private OtimizacaoAlgebraService otimizacaoAlgebraService;

    @Autowired
    private GrafoOperadoresService grafoOperadoresService;


    public ValidationResult isValid(String consulta){
        ValidationResult resultado = validacaoConsultaService.validar(consulta);
        return resultado;
    }

    public AlgebraResult toAlgebra(String consulta){
        String algebra = algebraService.converter(consulta);
        return new AlgebraResult(algebra);
    }

    public AlgebraResult toOptimizedAlgebra(String consulta) {
        String algebraInicial = algebraService.converter(consulta);
        String algebraOtimizada = otimizacaoAlgebraService.otimizar(algebraInicial);
        return new AlgebraResult(algebraOtimizada);
    }

    public GrafoOperadoresResult toGraph(String consulta) {
        String algebraInicial = algebraService.converter(consulta);
        String algebraOtimizada = otimizacaoAlgebraService.otimizar(algebraInicial);
        return grafoOperadoresService.construir(algebraOtimizada);
    }

    public ConsultaAnaliseResult analyze(String consulta) {
        ValidationResult validacao = isValid(consulta);

        if (!validacao.valido()) {
            return new ConsultaAnaliseResult(
                    false,
                    validacao.erros(),
                    null,
                    null,
                    null
            );
        }

        String algebraInicial = algebraService.converter(consulta);
        String algebraOtimizada = otimizacaoAlgebraService.otimizar(algebraInicial);
        GrafoOperadoresResult grafo = grafoOperadoresService.construir(algebraOtimizada);

        return new ConsultaAnaliseResult(
                true,
                validacao.erros(),
                algebraInicial,
                algebraOtimizada,
                grafo
        );
    }


}
