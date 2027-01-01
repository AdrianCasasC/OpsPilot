package com.example.opspilot;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;
import org.springframework.http.MediaType;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
public class ChatController {
  private static final Logger log = LoggerFactory.getLogger(ChatController.class);

  private final ChatClient chat;
  private final ChatClient chatConMemoria;

  ChatController(ChatClient.Builder builder, SessionService sessionService) {
    this.chat = builder
        .defaultSystem(
            """
                Eres el asistente de soporte de una empresa.
                - Responde en español, en un máximo de 3 frases y sin emojis.
                - Si no tienes acceso a un dato, dilo y no lo inventes.
                - Soporte incluye averías, dudas de uso y peticiones de equipos, programas o accesos. Si la pregunta es de otro tema, indícalo y no la respondas.
                """)
        .build();
    this.chatConMemoria = chat.mutate()
        .defaultAdvisors(SessionAdvisors.builder(sessionService)
            .compaction(new TurnCountTrigger(20), WindowCompactionStrategy.builder().lastTurns(10).build())
            .build())
        .build();
  }

  @GetMapping("/chat")
  String chat(@RequestParam String q) {
    return chat.prompt().user(q).call().content();
  }

  record Medicion(String texto, Integer entrada, Integer salida) {
  }

  @GetMapping("/chat/uso")
  Medicion uso(@RequestParam String q) {
    var respuesta = chat.prompt().user(q).call().chatResponse();
    var uso = respuesta.getMetadata().getUsage();
    return new Medicion(
        respuesta.getResult().getOutput().getText(),
        uso.getPromptTokens(),
        uso.getCompletionTokens());
  }

  @PostMapping("/chat/{sesionId}")
  Medicion memoryChat(@RequestBody Map<String, String> q, @PathVariable String sesionId) {
    String pregunta = q.get("q");
    var respuesta = chatConMemoria.prompt()
        .user(pregunta)
        .advisors(SessionAdvisors.session(sesionId))
        .call()
        .chatResponse();
    var uso = respuesta.getMetadata().getUsage();
    return new Medicion(
        respuesta.getResult().getOutput().getText(),
        uso.getPromptTokens(),
        uso.getCompletionTokens());
  }

  record Trozo(String texto) {
  }

  /** Igual que el anterior, pero envía la respuesta según se genera. Termina con un evento «fin» o «error». */
  @PostMapping(path = "/chat/{sesionId}/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
  Flux<ServerSentEvent<Trozo>> stream(@RequestBody Map<String, String> q, @PathVariable String sesionId) {
    return chatConMemoria.prompt()
        .user(q.get("q"))
        .advisors(SessionAdvisors.session(sesionId))
        .stream()
        .content()
        .map(texto -> evento("trozo", texto))
        .concatWith(Mono.fromSupplier(() -> evento("fin", "")))
        .onErrorResume(e -> {
          log.error("Ha fallado el streaming de la sesión {}", sesionId, e);
          return Mono.just(evento("error", "No se ha podido completar la respuesta"));
        });
  }

  private static ServerSentEvent<Trozo> evento(String tipo, String texto) {
    return ServerSentEvent.builder(new Trozo(texto)).event(tipo).build();
  }
}
