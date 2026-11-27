package br.edu.qa.gateway.mq;

/** Contrato com o worker (mesmos campos nos dois projetos). */
public record PerguntaMessage(String correlationId, Long userId, String texto) {}
