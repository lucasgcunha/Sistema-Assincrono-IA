package br.edu.qa.gateway.mq;

import br.edu.qa.gateway.config.RabbitConfig;
import br.edu.qa.gateway.domain.MensagemRepository;
import br.edu.qa.gateway.web.SseRegistry;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class RespostaListener {
    private final MensagemRepository mensagens;
    private final SseRegistry sse;

    public RespostaListener(MensagemRepository mensagens, SseRegistry sse) {
        this.mensagens = mensagens; this.sse = sse;
    }

    @RabbitListener(queues = RabbitConfig.RESPOSTAS_QUEUE)
    public void receber(RespostaMessage msg) {
        mensagens.findByCorrelationId(msg.correlationId()).ifPresent(m -> {
            m.responder(msg.resposta(), msg.status());
            mensagens.save(m);
        });
        sse.enviar(msg.userId(), "resposta", msg);
    }
}
