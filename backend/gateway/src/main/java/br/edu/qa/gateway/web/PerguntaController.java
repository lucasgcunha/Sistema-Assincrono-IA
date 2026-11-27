package br.edu.qa.gateway.web;

import br.edu.qa.gateway.config.RabbitConfig;
import br.edu.qa.gateway.domain.Mensagem;
import br.edu.qa.gateway.domain.MensagemRepository;
import br.edu.qa.gateway.mq.PerguntaMessage;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api")
public class PerguntaController {
    public record NovaPergunta(@NotBlank @Size(max = 2000) String texto) {}
    public record Aceita(String correlationId) {}

    private final RabbitTemplate rabbit;
    private final MensagemRepository mensagens;
    private final int limitePorMinuto;

    public PerguntaController(RabbitTemplate rabbit, MensagemRepository mensagens,
                              @Value("${app.rate-limit-per-minute}") int limitePorMinuto) {
        this.rabbit = rabbit; this.mensagens = mensagens; this.limitePorMinuto = limitePorMinuto;
    }

    @PostMapping("/perguntas")
    public ResponseEntity<?> perguntar(@AuthenticationPrincipal Long userId, @Valid @RequestBody NovaPergunta body) {
        // Limite por usuario: conta perguntas do ultimo minuto no banco.
        long recentes = mensagens.countByUserIdAndCriadaEmAfter(userId, Instant.now().minus(1, ChronoUnit.MINUTES));
        if (recentes >= limitePorMinuto)
            return ResponseEntity.status(HttpStatus.TOO_MANY_REQUESTS).body("Limite de perguntas por minuto atingido.");

        String correlationId = UUID.randomUUID().toString();
        mensagens.save(new Mensagem(correlationId, userId, body.texto()));
        rabbit.convertAndSend(RabbitConfig.PERGUNTAS_EXCHANGE, RabbitConfig.PERGUNTAS_KEY,
                new PerguntaMessage(correlationId, userId, body.texto()));
        return ResponseEntity.accepted().body(new Aceita(correlationId));
    }

    public record ItemHistorico(String correlationId, String pergunta, String resposta, String status) {}

    @GetMapping("/historico")
    public List<ItemHistorico> historico(@AuthenticationPrincipal Long userId) {
        return mensagens.findByUserIdOrderByCriadaEmAsc(userId).stream()
                .map(m -> new ItemHistorico(m.getCorrelationId(), m.getPergunta(), m.getResposta(), m.getStatus()))
                .toList();
    }
}
