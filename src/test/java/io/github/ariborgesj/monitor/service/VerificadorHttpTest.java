package io.github.ariborgesj.monitor.service;

import io.github.ariborgesj.monitor.dto.ResultadoCheck;
import io.github.ariborgesj.monitor.model.ResultadoVerificacao;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class VerificadorHttpTest{
    private final VerificadorHttp verificador = new VerificadorHttp();

    @Test
    void deveRetornarSucessoQuandoSiteResponde200(){
        ResultadoCheck resultado = verificador.verificar(
                "https://example.com",
                5
        );

        assertEquals(ResultadoVerificacao.SUCESSO, resultado.resultado());
        assertEquals(200, resultado.statusHttp());
        assertNull(resultado.erro());
        assertNotNull(resultado.verificadoEm());
        assertTrue(resultado.latenciaMs() >= 0);
    }

    @Test
    void deveRetornarStatusInvalidoQuandoSiteRedireciona(){
        ResultadoCheck resultado = verificador.verificar(
                "https://google.com",
                5
        );

        assertEquals(ResultadoVerificacao.STATUS_INVALIDO, resultado.resultado());
        assertTrue(resultado.statusHttp() >= 300 && resultado.statusHttp() < 400);
        assertNotNull(resultado.erro());
    }

    @Test
    void deveRetornarErroConexaoQuandoUrlInvalida(){
        ResultadoCheck resultado = verificador.verificar(
                "     https://google.com      ",
                5
        );

        assertEquals(ResultadoVerificacao.ERRO_CONEXAO, resultado.resultado());
        assertNull(resultado.statusHttp());
        assertTrue(resultado.erro().contains("URL inválida"));
    }

    @Test
    void deveRetornarErroConexaoQuandoDominioNaoExiste(){
        ResultadoCheck resultado = verificador.verificar(
                "https://dominio-que-nao-existe-123.com",
                5
        );

        assertEquals(ResultadoVerificacao.ERRO_CONEXAO, resultado.resultado());
        assertNull(resultado.statusHttp());
        assertNotNull(resultado.erro());
    }
}
