package io.github.ariborgesj.monitor.service;

import io.github.ariborgesj.monitor.model.Monitor;
import org.springframework.stereotype.Service;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class MonitorService{
    private Map<Long, Monitor> monitorService = new ConcurrentHashMap<>();
    private AtomicLong geradorId = new AtomicLong(1);


}
