package io.github.ariborgesj.monitor.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "alerta")
public class Alerta{
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long monitorId;
    private String nomeMonitor;
    private String url;
    @Enumerated(EnumType.STRING)
    private TipoAlerta tipo;
    private Instant criadoEm;
    private StatusEnvio statusEnvio;

    public Alerta(){
    }

    public Long getId(){
        return id;
    }

    public Long getMonitorId(){
        return monitorId;
    }

    public String getNomeMonitor(){
        return nomeMonitor;
    }

    public String getUrl(){
        return url;
    }

    public TipoAlerta getTipo(){
        return tipo;
    }

    public Instant getCriadoEm(){
        return criadoEm;
    }

    public StatusEnvio getStatusEnvio(){
        return statusEnvio;
    }

    public void setStatusEnvio(StatusEnvio statusEnvio){
        this.statusEnvio = statusEnvio;
    }
}
