package com.example.opspilot;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/incidencias")
class IncidenciaController {
  private final ChatClient clasificador;

  IncidenciaController(ChatClient.Builder builder) {
    this.clasificador = builder
        .defaultSystem(
            """
                Clasificas incidencias de soporte informático a partir del texto de un usuario.
                - titulo: resumen en español, en un máximo de 8 palabras.
                - categoria y urgencia: según los criterios siguientes.

                Criterios de categoria:
                - HARDWARE: equipos y periféricos, también pedir uno nuevo.
                - SOFTWARE: programas, su instalación y dudas de uso.
                - RED: internet, wifi o VPN.
                - ACCESOS: cuentas, contraseñas, permisos o no poder entrar en un servicio.
                - OTROS: nada de lo anterior.

                Criterios de urgencia:
                - ALTA: no se puede usar algo necesario para trabajar, afecta a varias personas o hay un plazo de menos de una hora.
                - MEDIA: funciona mal, pero se puede usar.
                - BAJA: consulta, mejora o molestia sin impacto en el trabajo.
                - Si se cumplen varios criterios, gana el más alto.

                Ejemplos:
                - "No me arranca el portátil" -> HARDWARE, ALTA
                - "Excel se cierra de vez en cuando" -> SOFTWARE, MEDIA
                - "¿Cómo guardo un documento en PDF?" -> SOFTWARE, BAJA
                - "Mi cuenta está bloqueada" -> ACCESOS, ALTA
                """)
        .build();
  }

  record Peticion(String texto) {
  }

  @PostMapping("/clasificar")
  Incidencia clasificar(@RequestBody Peticion peticion) {
    return clasificador.prompt()
        .user(peticion.texto())
        .call()
        .entity(Incidencia.class, spec -> spec
            .useProviderStructuredOutput()
            .validateSchema());
  }
}
