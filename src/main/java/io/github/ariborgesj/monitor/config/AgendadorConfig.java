package io.github.ariborgesj.monitor.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

@Configuration
public class AgendadorConfig{
    @Bean
    public Executor executorVerificacoes(){
        return Executors.newFixedThreadPool(10);
    }
}
