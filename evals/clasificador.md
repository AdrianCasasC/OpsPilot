# Clasificador de incidencias

Endpoint: `POST /incidencias/clasificar`. Modelo: qwen3:8b, temperatura 0.2. Fecha: 2027-01-01.
Casos y script: `clasificador.ps1`, con 5 repeticiones por caso.

- **AJUSTE:** casos ya usados para decidir cambios en el prompt. No demuestran acierto general.
- **NUEVO:** casos que no se han usado para ajustar el prompt. Es el resultado que importa.

Un caso pasa si la categoría y la urgencia son correctas en todas las repeticiones.

## Resultado final

| Grupo | Urgencia | Categoría | Las dos | Urgencias rebajadas |
|---|---|---|---|---|
| AJUSTE | 10/12 | 12/12 | 10/12 | 1 de 60 respuestas |
| NUEVO | 8/8 | 8/8 | 8/8 | 0 de 40 respuestas |

Una urgencia rebajada (por ejemplo, ALTA clasificada como MEDIA) es el error
más grave, porque deja esperando a alguien que no puede trabajar.

## Evolución del prompt

| Versión | AJUSTE | NUEVO | Qué se aprendió |
|---|---|---|---|
| 1. Criterios de urgencia, sin ejemplos ni definición de categorías | Urgencia: 3/4 (10 repeticiones) | - | El correo salía RED y el monitor, OTROS |
| 2. Con definiciones y 3 ejemplos | 3/4 | 5/8 | El ejemplo de la foto de perfil (ACCESOS, BAJA) parecía causar dos fallos |
| 3. Ejemplo sustituido por dos y regla «gana el más alto» | 10/12 | 8/8 | Los dos fallos desaparecen |

Entre las versiones 2 y 3, los 8 casos nuevos pasaron a AJUSTE y se escribieron
otros 8. La versión 3 incluye dos cambios a la vez, así que no se puede asegurar
cuánto aporta cada uno.

La etiqueta del wifi de la sala de reuniones se corrigió de MEDIA a ALTA porque
contradecía el criterio «afecta a varias personas». Con la etiqueta corregida,
la versión 2 tendría 6/8 en NUEVO.

## Limitaciones conocidas

- «La impresora va lenta y la necesito esta tarde» sale siempre ALTA y se espera
  MEDIA. Se acepta: el error va hacia el lado seguro.
- «El wifi de la sala de reuniones se corta cada dos por tres» salió MEDIA 1 de
  5 veces y se espera ALTA.
- Son pocos casos, con frases claras y un solo problema cada una. Faltan textos
  ambiguos, con erratas o con varias incidencias a la vez.
