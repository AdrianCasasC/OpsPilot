package com.example.opspilot;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class ChatController {
  private final ChatClient chat;

  ChatController(ChatClient.Builder builder) {
    this.chat = builder
        .defaultSystem("Eres un asistente de soporte. Si no sabes algo, dilo.")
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
}
