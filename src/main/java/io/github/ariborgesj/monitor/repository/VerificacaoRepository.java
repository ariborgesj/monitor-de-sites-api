package io.github.ariborgesj.monitor.repository;

import io.github.ariborgesj.monitor.model.Verificacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.domain.Pageable;
import java.util.List;

public interface VerificacaoRepository extends JpaRepository<Verificacao, Long>{
    List<Verificacao> findByMonitorIdOrderByVerificadoEmDesc(Long monitorId, Pageable pageable);
    void deleteByMonitorId(Long monitorId);
}
