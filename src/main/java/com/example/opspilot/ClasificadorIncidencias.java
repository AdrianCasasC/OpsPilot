package com.example.opspilot;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
class ClasificadorIncidencias {
  /** Súbela cada vez que cambies el prompt. Coincide con la tabla de evals/clasificador.md. */
  static final String VERSION_PROMPT = "3";

  private final ChatClient clasificador;
  private final String modelo;

  ClasificadorIncidencias(ChatClient.Builder builder, @Value("${spring.ai.ollama.chat.model}") String modelo) {
    this.modelo = modelo;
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

  String modelo() {
    return modelo;
  }

  Clasificacion clasificar(String texto) {
    Clasificacion clasificacion;
    try {
      clasificacion = clasificador.prompt()
          .user(texto)
          .call()
          .entity(Clasificacion.class, spec -> spec
              .useProviderStructuredOutput()
              .validateSchema());
    } catch (RuntimeException e) {
      throw new ClasificacionFallidaException("No se ha podido clasificar la incidencia", e);
    }
    if (clasificacion == null || clasificacion.titulo() == null
        || clasificacion.categoria() == null || clasificacion.urgencia() == null) {
      throw new ClasificacionFallidaException("El modelo ha devuelto una clasificación incompleta", null);
    }
    return clasificacion;
  }
}
