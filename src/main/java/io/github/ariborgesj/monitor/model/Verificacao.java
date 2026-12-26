package io.github.ariborgesj.monitor.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "verificacao")
public class Verificacao{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "monitor_id", nullable = false)
    private Monitor monitor;
    @Enumerated(EnumType.STRING)
    private ResultadoVerificacao resultado;
    private Integer statusHttp;
    private long latenciaMs;
    private String erro;
    private Instant verificadoEm;

    public Verificacao(){
    }

    public Verificacao(Monitor monitor, ResultadoVerificacao resultado, Integer statusHttp,
                       long latenciaMs, String erro, Instant verificadoEm){
        this.monitor = monitor;
        this.resultado = resultado;
        this.statusHttp = statusHttp;
        this.latenciaMs = latenciaMs;
        this.erro = erro;
        this.verificadoEm = verificadoEm;
    }

    public Long getId(){
        return id;
    }

    public void setId(Long id){
        this.id = id;
    }

    public Monitor getMonitor(){
        return monitor;
    }

    public void setMonitor(Monitor monitor){
        this.monitor = monitor;
    }

    public ResultadoVerificacao getResultado(){
        return resultado;
    }

    public void setResultado(ResultadoVerificacao resultado){
        this.resultado = resultado;
    }

    public Integer getStatusHttp(){
        return statusHttp;
    }

    public void setStatusHttp(Integer statusHttp){
        this.statusHttp = statusHttp;
    }

    public long getLatenciaMs(){
        return latenciaMs;
    }

    public void setLatenciaMs(long latenciaMs){
        this.latenciaMs = latenciaMs;
    }

    public String getErro(){
        return erro;
    }

    public void setErro(String erro){
        this.erro = erro;
    }

    public Instant getVerificadoEm(){
        return verificadoEm;
    }

    public void setVerificadoEm(Instant verificadoEm){
        this.verificadoEm = verificadoEm;
    }
}
