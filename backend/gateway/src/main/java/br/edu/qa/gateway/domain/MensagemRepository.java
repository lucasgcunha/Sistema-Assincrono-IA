package br.edu.qa.gateway.domain;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MensagemRepository extends JpaRepository<Mensagem, Long> {
    Optional<Mensagem> findByCorrelationId(String correlationId);
    List<Mensagem> findByUserIdOrderByCriadaEmAsc(Long userId);
    long countByUserIdAndCriadaEmAfter(Long userId, Instant desde);
}
