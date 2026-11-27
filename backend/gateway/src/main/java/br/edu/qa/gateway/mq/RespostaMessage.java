package br.edu.qa.gateway.mq;

/** status: "OK" ou "ERRO". */
public record RespostaMessage(String correlationId, Long userId, String resposta, String status) {}
