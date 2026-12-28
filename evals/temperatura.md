# Temperatura y mensaje de sistema

Modelo: qwen3:8b. 10 repeticiones por caso. Fecha: 2026-12-28.

## Temperatura (sin criterios de urgencia)

| Prueba | 0.2 | 1.0 |
|---|---|---|
| Clasificar «impresora lenta» | 10 ALTA | 9 ALTA, 1 con texto extra |
| Redactar una frase | 10 iguales | 10 distintas |

Conclusión: temperatura baja da consistencia, no acierto.

## Clasificación con criterios y ejemplos (0.2)

| Caso | Esperado | Resultado | Veredicto |
|---|---|---|---|
| Impresora lenta, la necesito esta tarde | MEDIA | 10/10 | PASA |
| Sin correo y reunión en 10 minutos | ALTA | 10/10 | PASA |
| VPN caída trabajando desde casa | ALTA | 10/10 | PASA |
| Quiero un segundo monitor | BAJA | 10/10 | PASA |

Regresión detectada: al añadir los primeros criterios, el caso del correo
bajó de ALTA a MEDIA. Se corrigió incluyendo los plazos y ejemplos.

Limitación: el mensaje de sistema se ajustó con estos mismos casos. Faltan
casos nuevos para saber si clasifica bien en general.

## Coste

Los criterios iniciales subieron la entrada de «Hola» de 96 a 153 tokens
(+59 %). Falta medirla con la versión final.
