export interface Evento {
  tipo: string;
  texto: string;
}

/**
 * Convierte el texto que llega por la red en eventos completos.
 * La red corta donde quiere: un evento puede llegar partido en dos lecturas,
 * así que se guarda lo incompleto hasta que llega el resto.
 */
export class LectorSse {
  private pendiente = '';

  leer(fragmento: string): Evento[] {
    this.pendiente += fragmento;
    const bloques = this.pendiente.split(/\r?\n\r?\n/);
    this.pendiente = bloques.pop() ?? '';
    return bloques.filter((bloque) => bloque.trim()).map(interpretar);
  }
}

function interpretar(bloque: string): Evento {
  let tipo = 'message';
  const datos: string[] = [];
  for (const linea of bloque.split(/\r?\n/)) {
    if (linea.startsWith('event:')) tipo = linea.slice(6).trim();
    if (linea.startsWith('data:')) datos.push(linea.slice(5));
  }
  return { tipo, texto: datos.length ? JSON.parse(datos.join('\n')).texto : '' };
}
