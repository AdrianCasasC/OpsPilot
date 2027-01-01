import { LectorSse } from './lector-sse';

describe('LectorSse', () => {
  it('une un evento que llega partido en dos lecturas', () => {
    const lector = new LectorSse();
    expect(lector.leer('event:trozo\ndata: {"tex')).toEqual([]);
    expect(lector.leer('to":"Hola"}\n\n')).toEqual([{ tipo: 'trozo', texto: 'Hola' }]);
  });

  it('separa varios eventos de una misma lectura y conserva espacios y saltos', () => {
    const eventos = new LectorSse().leer(
      'event:trozo\ndata:{"texto":" mundo\\n"}\n\nevent:fin\ndata:{"texto":""}\n\n',
    );
    expect(eventos).toEqual([
      { tipo: 'trozo', texto: ' mundo\n' },
      { tipo: 'fin', texto: '' },
    ]);
  });
});
