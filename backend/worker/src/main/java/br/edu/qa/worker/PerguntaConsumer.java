package br.edu.qa.worker;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class PerguntaConsumer {
    private static final Logger log = LoggerFactory.getLogger(PerguntaConsumer.class);
    private static final String MASCARA = "Levando em conta que voce e um tutor academico de Ciencia da Computacao, "
            + "responda de forma didatica, em portugues, a seguinte pergunta: ";

    private final ChatClient chat;
    private final RabbitTemplate rabbit;

    public PerguntaConsumer(ChatClient.Builder builder, RabbitTemplate rabbit) {
        this.chat = builder.build();
        this.rabbit = rabbit;
    }

    @RabbitListener(queues = RabbitConfig.PERGUNTAS_QUEUE)
    public void consumir(PerguntaMessage pergunta) {
        log.info("Pergunta {} recebida", pergunta.correlationId());
        RespostaMessage resposta;
        try {
            // Chamada bloqueante. O retry (3 tentativas, 2s) vem do spring.ai.retry.* no application.yml
            String texto = chat.prompt().user(MASCARA + pergunta.texto()).call().content();
            resposta = new RespostaMessage(pergunta.correlationId(), pergunta.userId(), texto, "OK");
        } catch (Exception e) {
            log.error("Falha na LLM para {}", pergunta.correlationId(), e);
            resposta = new RespostaMessage(pergunta.correlationId(), pergunta.userId(),
                    "Nao foi possivel gerar a resposta agora. Tente novamente em instantes.", "ERRO");
        }
        // Em caso de falha publicamos uma resposta de erro: o usuario nao fica esperando para sempre.
        rabbit.convertAndSend(RabbitConfig.RESPOSTAS_EXCHANGE, RabbitConfig.RESPOSTAS_KEY, resposta);
    }
}
