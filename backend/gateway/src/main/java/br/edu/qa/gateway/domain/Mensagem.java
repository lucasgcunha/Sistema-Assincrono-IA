package br.edu.qa.gateway.domain;

import jakarta.persistence.*;
import java.time.Instant;

/** Historico: uma linha por pergunta; a resposta preenche depois. */
@Entity
@Table(name = "mensagens", indexes = @Index(columnList = "userId,criadaEm"))
public class Mensagem {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @Column(unique = true, nullable = false) private String correlationId;
    private Long userId;
    @Column(columnDefinition = "TEXT") private String pergunta;
    @Column(columnDefinition = "TEXT") private String resposta;
    private String status = "PENDENTE";
    private Instant criadaEm = Instant.now();

    protected Mensagem() {}
    public Mensagem(String correlationId, Long userId, String pergunta) {
        this.correlationId = correlationId; this.userId = userId; this.pergunta = pergunta;
    }
    public void responder(String resposta, String status) { this.resposta = resposta; this.status = status; }
    public Long getId() { return id; }
    public String getCorrelationId() { return correlationId; }
    public Long getUserId() { return userId; }
    public String getPergunta() { return pergunta; }
    public String getResposta() { return resposta; }
    public String getStatus() { return status; }
    public Instant getCriadaEm() { return criadaEm; }
}
