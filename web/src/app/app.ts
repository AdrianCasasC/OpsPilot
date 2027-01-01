import { Component, ElementRef, afterRenderEffect, inject, signal, viewChild } from '@angular/core';
import { ChatService } from './chat.service';

interface Mensaje {
  autor: 'usuario' | 'asistente';
  texto: string;
  aviso?: string;
}

@Component({
  selector: 'app-root',
  styleUrl: './app.css',
  templateUrl: './app.html',
})
export class App {
  private readonly chat = inject(ChatService);
  private readonly lista = viewChild.required<ElementRef<HTMLElement>>('lista');
  private sesionId = crypto.randomUUID();
  private cancelacion?: AbortController;

  protected readonly mensajes = signal<Mensaje[]>([]);
  protected readonly borrador = signal('');
  protected readonly respondiendo = signal(false);

  constructor() {
    afterRenderEffect(() => {
      this.mensajes();
      const lista = this.lista().nativeElement;
      lista.scrollTop = lista.scrollHeight;
    });
  }

  protected async enviar(evento?: Event) {
    evento?.preventDefault();
    const pregunta = this.borrador().trim();
    if (!pregunta || this.respondiendo()) return;

    this.borrador.set('');
    this.respondiendo.set(true);
    this.mensajes.update((m) => [
      ...m,
      { autor: 'usuario', texto: pregunta },
      { autor: 'asistente', texto: '' },
    ]);

    const cancelacion = (this.cancelacion = new AbortController());
    try {
      for await (const trozo of this.chat.preguntar(this.sesionId, pregunta, cancelacion.signal)) {
        this.cambiarUltimo((m) => ({ ...m, texto: m.texto + trozo }));
      }
    } catch (error) {
      const aviso = cancelacion.signal.aborted
        ? 'Respuesta detenida'
        : error instanceof Error
          ? error.message
          : 'Ha ocurrido un error';
      this.cambiarUltimo((m) => ({ ...m, aviso }));
    } finally {
      this.respondiendo.set(false);
    }
  }

  protected detener() {
    this.cancelacion?.abort();
  }

  protected nuevaConversacion() {
    this.sesionId = crypto.randomUUID();
    this.mensajes.set([]);
  }

  protected alPulsarTecla(evento: KeyboardEvent) {
    if (evento.key === 'Enter' && !evento.shiftKey && !evento.isComposing) this.enviar(evento);
  }

  private cambiarUltimo(cambio: (mensaje: Mensaje) => Mensaje) {
    this.mensajes.update((m) => [...m.slice(0, -1), cambio(m[m.length - 1])]);
  }
}
