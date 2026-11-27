package br.edu.qa.worker;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JavaTypeMapper.TypePrecedence;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** Mesma topologia do gateway (declarar e idempotente), para o worker subir em qualquer ordem. */
@Configuration
public class RabbitConfig {
    public static final String PERGUNTAS_QUEUE = "perguntas.queue";
    public static final String RESPOSTAS_EXCHANGE = "respostas.exchange";
    public static final String RESPOSTAS_KEY = "resposta";

    @Bean DirectExchange perguntasExchange() { return new DirectExchange("perguntas.exchange", true, false); }
    @Bean DirectExchange respostasExchange() { return new DirectExchange(RESPOSTAS_EXCHANGE, true, false); }
    @Bean Queue perguntasQueue() { return QueueBuilder.durable(PERGUNTAS_QUEUE).build(); }
    @Bean Queue respostasQueue() { return QueueBuilder.durable("respostas.queue").build(); }
    @Bean Binding perguntasBinding() { return BindingBuilder.bind(perguntasQueue()).to(perguntasExchange()).with("pergunta"); }
    @Bean Binding respostasBinding() { return BindingBuilder.bind(respostasQueue()).to(respostasExchange()).with(RESPOSTAS_KEY); }

    @Bean Jackson2JsonMessageConverter jsonConverter() {
        var converter = new Jackson2JsonMessageConverter();
        var mapper = new DefaultJackson2JavaTypeMapper();
        mapper.setTypePrecedence(TypePrecedence.INFERRED);
        mapper.setTrustedPackages("*");
        converter.setJavaTypeMapper(mapper);
        return converter;
    }
}
