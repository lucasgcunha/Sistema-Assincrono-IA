package br.edu.qa.worker;

public record RespostaMessage(String correlationId, Long userId, String resposta, String status) {}
