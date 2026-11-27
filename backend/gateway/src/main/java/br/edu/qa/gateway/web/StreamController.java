package br.edu.qa.gateway.web;

import java.io.IOException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

@RestController
@RequestMapping("/api")
public class StreamController {
    private final SseRegistry registry;
    public StreamController(SseRegistry registry) { this.registry = registry; }

    /** O userId vem do JWT, nunca de parametro do cliente. */
    @GetMapping("/stream")
    public SseEmitter stream(@AuthenticationPrincipal Long userId) throws IOException {
        SseEmitter emitter = registry.registrar(userId);
        emitter.send(SseEmitter.event().name("conectado").data("ok"));
        return emitter;
    }
}
