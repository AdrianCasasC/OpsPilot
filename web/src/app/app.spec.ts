import { TestBed } from '@angular/core/testing';
import { App } from './app';
import { ChatService } from './chat.service';

async function preguntar(respuesta: () => AsyncGenerator<string>) {
  TestBed.configureTestingModule({
    providers: [{ provide: ChatService, useValue: { preguntar: respuesta } }],
  });
  const fixture = TestBed.createComponent(App);
  await fixture.whenStable();
  const pagina = fixture.nativeElement as HTMLElement;
  const caja = pagina.querySelector('textarea')!;
  caja.value = 'No me va el ratón';
  caja.dispatchEvent(new Event('input'));
  await fixture.whenStable();
  pagina.querySelector<HTMLButtonElement>('button[type=submit]')!.click();
  await new Promise((r) => setTimeout(r));
  await fixture.whenStable();
  return pagina;
}

describe('App', () => {
  it('une los trozos en un solo mensaje', async () => {
    const pagina = await preguntar(async function* () {
      yield 'Cambia';
      yield ' la pila';
    });
    expect(pagina.querySelector('.usuario p')?.textContent).toBe('No me va el ratón');
    expect(pagina.querySelector('.asistente p')?.textContent).toBe('Cambia la pila');
  });

  it('conserva el texto recibido si la respuesta falla a medias', async () => {
    const pagina = await preguntar(async function* () {
      yield 'Cambia';
      throw new Error('Se ha cortado');
    });
    expect(pagina.querySelector('.asistente p')?.textContent).toBe('Cambia');
    expect(pagina.querySelector('.aviso')?.textContent).toBe('Se ha cortado');
  });
});
