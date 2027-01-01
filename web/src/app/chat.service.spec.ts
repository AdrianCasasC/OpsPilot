import { ChatService } from './chat.service';

function simularRespuesta(cuerpo: string, status = 200) {
  vi.stubGlobal('fetch', vi.fn().mockResolvedValue(new Response(cuerpo, { status })));
}

async function leerTodo() {
  const trozos: string[] = [];
  for await (const t of new ChatService().preguntar('s', 'hola', new AbortController().signal))
    trozos.push(t);
  return trozos;
}

const trozo = (texto: string) => `event:trozo\ndata:${JSON.stringify({ texto })}\n\n`;

describe('ChatService', () => {
  afterEach(() => vi.unstubAllGlobals());

  it('entrega los trozos en orden y termina con «fin»', async () => {
    simularRespuesta(trozo('Ho') + trozo('la') + 'event:fin\ndata:{"texto":""}\n\n');
    expect(await leerTodo()).toEqual(['Ho', 'la']);
  });

  it('lanza el mensaje del evento «error», aunque el estado sea 200', async () => {
    simularRespuesta('event:error\ndata:{"texto":"Modelo caído"}\n\n');
    await expect(leerTodo()).rejects.toThrow('Modelo caído');
  });

  it('no da por buena una respuesta cortada sin «fin»', async () => {
    simularRespuesta(trozo('A medias'));
    await expect(leerTodo()).rejects.toThrow('se ha cortado');
  });

  it('falla si el servidor no responde bien', async () => {
    simularRespuesta('', 500);
    await expect(leerTodo()).rejects.toThrow('No se ha podido conectar');
  });
});
