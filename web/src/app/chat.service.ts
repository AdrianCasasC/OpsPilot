import { Injectable } from '@angular/core';
import { LectorSse } from './lector-sse';

@Injectable({ providedIn: 'root' })
export class ChatService {
  /** Devuelve la respuesta trozo a trozo. Lanza un error si no llega hasta el final. */
  async *preguntar(
    sesionId: string,
    pregunta: string,
    signal: AbortSignal,
  ): AsyncGenerator<string> {
    // EventSource solo permite GET; con fetch se puede enviar el mensaje por POST
    const respuesta = await fetch(`/chat/${sesionId}/stream`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify({ q: pregunta }),
      signal,
    });
    if (!respuesta.ok || !respuesta.body) {
      throw new Error('No se ha podido conectar con el asistente');
    }

    const red = respuesta.body.getReader();
    const decodificador = new TextDecoder();
    const lector = new LectorSse();
    try {
      while (true) {
        const { done, value } = await red.read();
        if (done) break;
        // stream: true conserva las tildes que llegan partidas entre dos lecturas
        for (const evento of lector.leer(decodificador.decode(value, { stream: true }))) {
          if (evento.tipo === 'trozo') yield evento.texto;
          if (evento.tipo === 'error') throw new Error(evento.texto);
          if (evento.tipo === 'fin') return;
        }
      }
    } finally {
      await red.cancel().catch(() => undefined);
    }
    throw new Error('La respuesta se ha cortado antes de terminar');
  }
}
