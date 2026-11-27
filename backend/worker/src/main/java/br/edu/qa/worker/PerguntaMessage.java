package br.edu.qa.worker;

public record PerguntaMessage(String correlationId, Long userId, String texto) {}
