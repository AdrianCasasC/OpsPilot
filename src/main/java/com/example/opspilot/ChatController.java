package com.example.opspilot;

import java.util.Map;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.session.SessionService;
import org.springframework.ai.session.advisor.SessionAdvisors;
import org.springframework.ai.session.compaction.TurnCountTrigger;
import org.springframework.ai.session.compaction.WindowCompactionStrategy;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChatController {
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

                Criterios de urgencia:
                - ALTA: no se puede usar algo necesario para trabajar, afecta a varias personas o hay un plazo de menos de una hora.
                - MEDIA: funciona mal, pero se puede usar.
                - BAJA: consulta, mejora o molestia sin impacto en el trabajo.

                Ejemplos:
                - "No me arranca el portátil" -> ALTA
                - "Excel se cierra de vez en cuando" -> MEDIA
                - "¿Cómo cambio mi foto de perfil?" -> BAJA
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

}
