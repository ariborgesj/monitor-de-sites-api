package io.github.ariborgesj.monitor.config;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executor;

public class AgendadorVerificacoes{
    private final Executor executorVerificacoes;
    private final Set<Long> emExecucao = ConcurrentHashMap.newKeySet();

    public AgendadorVerificacoes(Executor executorVerificacoes){
        this.executorVerificacoes = executorVerificacoes;
    }
}
