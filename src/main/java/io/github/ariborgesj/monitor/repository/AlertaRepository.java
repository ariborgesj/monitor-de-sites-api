package io.github.ariborgesj.monitor.repository;

import io.github.ariborgesj.monitor.model.Alerta;
import org.springdoc.core.converters.models.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AlertaRepository extends JpaRepository<Alerta, Long>{
    List<Alerta> findAllByOrderByCriadoEmDesc(Pageable pageble);
}
