package br.edu.qa.gateway.web;

import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

/** Um emitter por usuario, em memoria (uma unica instancia do gateway). */
@Component
public class SseRegistry {
    private final ConcurrentHashMap<Long, SseEmitter> emitters = new ConcurrentHashMap<>();

    public SseEmitter registrar(Long userId) {
        SseEmitter emitter = new SseEmitter(0L); // sem timeout
        SseEmitter anterior = emitters.put(userId, emitter);
        if (anterior != null) anterior.complete();
        Runnable remover = () -> emitters.remove(userId, emitter);
        emitter.onCompletion(remover);
        emitter.onTimeout(remover);
        emitter.onError(e -> remover.run());
        return emitter;
    }

    public void enviar(Long userId, String evento, Object payload) {
        SseEmitter emitter = emitters.get(userId);
        if (emitter == null) return; // usuario offline: a resposta ja esta no historico
        try {
            emitter.send(SseEmitter.event().name(evento).data(payload));
        } catch (IOException | IllegalStateException e) {
            emitters.remove(userId, emitter);
        }
    }
}
