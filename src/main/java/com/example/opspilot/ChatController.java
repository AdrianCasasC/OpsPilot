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
}
