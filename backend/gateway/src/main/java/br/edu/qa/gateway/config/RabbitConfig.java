package br.edu.qa.gateway.config;

import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.DefaultJackson2JavaTypeMapper;
import org.springframework.amqp.support.converter.Jackson2JsonMessageConverter;
import org.springframework.amqp.support.converter.Jackson2JavaTypeMapper.TypePrecedence;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitConfig {
    public static final String PERGUNTAS_EXCHANGE = "perguntas.exchange";
    public static final String PERGUNTAS_QUEUE = "perguntas.queue";
    public static final String PERGUNTAS_KEY = "pergunta";
    public static final String RESPOSTAS_EXCHANGE = "respostas.exchange";
    public static final String RESPOSTAS_QUEUE = "respostas.queue";
    public static final String RESPOSTAS_KEY = "resposta";

    @Bean DirectExchange perguntasExchange() { return new DirectExchange(PERGUNTAS_EXCHANGE, true, false); }
    @Bean DirectExchange respostasExchange() { return new DirectExchange(RESPOSTAS_EXCHANGE, true, false); }
    @Bean Queue perguntasQueue() { return QueueBuilder.durable(PERGUNTAS_QUEUE).build(); }
    @Bean Queue respostasQueue() { return QueueBuilder.durable(RESPOSTAS_QUEUE).build(); }
    @Bean Binding perguntasBinding() {
        return BindingBuilder.bind(perguntasQueue()).to(perguntasExchange()).with(PERGUNTAS_KEY);
    }
    @Bean Binding respostasBinding() {
        return BindingBuilder.bind(respostasQueue()).to(respostasExchange()).with(RESPOSTAS_KEY);
    }

    /** JSON nos dois lados. INFERRED = usa o tipo do parametro do listener, ignorando o
     *  header __TypeId__ (pacotes diferentes no gateway e no worker). */
    @Bean Jackson2JsonMessageConverter jsonConverter() {
        var converter = new Jackson2JsonMessageConverter();
        var mapper = new DefaultJackson2JavaTypeMapper();
        mapper.setTypePrecedence(TypePrecedence.INFERRED);
        mapper.setTrustedPackages("*");
        converter.setJavaTypeMapper(mapper);
        return converter;
    }
}
