package io.github.ariborgesj.monitor.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "monitor")
public class Monitor{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String nome;
    private String url;
    private Integer intervaloSegundos;
    private Integer timeoutSegundos;
    private Integer limiteFalhas;
    private Boolean ativo;
    @Enumerated(EnumType.STRING)
    private EstadoMonitor estado;
    private Integer falhasConsecutivas;
    private Long geracao;
    private Instant criadoEm;
    private Instant ultimaVerificacaoEm;

    public Monitor(){
        this.ativo = true;
        this.estado = EstadoMonitor.DESCONHECIDO;
        this.falhasConsecutivas = 0;
        this.geracao = 0L;
        this.criadoEm = Instant.now();
    }

    public void registrarSucesso(Instant verificadoEm){
        this.ultimaVerificacaoEm = verificadoEm;
        this.setFalhasConsecutivas(0);
        this.setEstado(EstadoMonitor.ONLINE);
    }

    public void registrarFalha(Instant verificadoEm){
        this.ultimaVerificacaoEm = verificadoEm;
        this.setFalhasConsecutivas(this.getFalhasConsecutivas() + 1);
        if(this.getFalhasConsecutivas() >= this.getLimiteFalhas()) this.setEstado(EstadoMonitor.OFFLINE);
    }

    public Long getId(){
        return id;
    }

    public void setId(Long id){
        this.id = id;
    }

    public String getNome(){
        return nome;
    }

    public void setNome(String nome){
        this.nome = nome;
    }

    public String getUrl(){
        return url;
    }

    public void setUrl(String url){
        this.url = url;
    }

    public Integer getIntervaloSegundos(){
        return intervaloSegundos;
    }

    public void setIntervaloSegundos(Integer intervaloSegundos){
        this.intervaloSegundos = intervaloSegundos;
    }

    public Integer getTimeoutSegundos(){
        return timeoutSegundos;
    }

    public void setTimeoutSegundos(Integer timeoutSegundos){
        this.timeoutSegundos = timeoutSegundos;
    }

    public Integer getLimiteFalhas(){
        return limiteFalhas;
    }

    public void setLimiteFalhas(Integer limiteFalhas){
        this.limiteFalhas = limiteFalhas;
    }

    public Boolean getAtivo(){
        return ativo;
    }

    public void setAtivo(Boolean ativo){
        this.ativo = ativo;
    }

    public EstadoMonitor getEstado(){
        return estado;
    }

    public void setEstado(EstadoMonitor estado){
        this.estado = estado;
    }

    public Integer getFalhasConsecutivas(){
        return falhasConsecutivas;
    }

    public void setFalhasConsecutivas(Integer falhasConsecutivas){
        this.falhasConsecutivas = falhasConsecutivas;
    }

    public Long getGeracao(){
        return geracao;
    }

    public void setGeracao(Long geracao){
        this.geracao = geracao;
    }

    public Instant getCriadoEm(){
        return criadoEm;
    }

    public void setCriadoEm(Instant criadoEm){
        this.criadoEm = criadoEm;
    }

    public Instant getUltimaVerificacaoEm(){
        return ultimaVerificacaoEm;
    }

    public void setUltimaVerificacaoEm(Instant ultimaVerificacaoEm){
        this.ultimaVerificacaoEm = ultimaVerificacaoEm;
    }
}
