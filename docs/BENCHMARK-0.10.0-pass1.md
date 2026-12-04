# Comparación real de búsqueda — 0.9.7 / 0.10.0 alpha

20 consultas reales en la misma OUYA Android 4.1.2, sin modificar los ajustes de red. Ventana de hasta
45 segundos por consulta; algunas fuentes siguen pendientes al corte. La red y los
servidores externos cambian: esto es una observación, no un experimento de red
controlada ni una garantía de resultados futuros. La caché de metadatos empezó vacía.
Las cifras son títulos aceptados con acceso multimedia comprobado, no certificación
universal de audio, códec, imagen o derechos. No se añadieron fixtures a las búsquedas.

Mediana de resultados: **12.5 → 18.5** (1.48×). Total: **247 → 354**. Mejoran 18, empatan 0 y bajan 2 consultas.

Primer resultado, mediana entre consultas con resultados: **6.03 → 6.05 s**. Pico de heap Java, mediana: **16.86 → 17.56 MiB**; máximos **20.26 → 25.08 MiB**. Esto no es PSS total ni memoria nativa de LibVLC.

| Consulta | 0.9.7 | 0.10.0 | Cambio | Primer resultado antes / después (s) |
|---|---:|---:|---:|---:|
| Big Buck Bunny | 16 | 23 | +7 | 9.84 / 5.52 |
| Big Buck Bunny español | 0 | 23 | +23 | — / 4.55 |
| Sintel | 15 | 23 | +8 | 6.31 / 5.27 |
| Sintel castellano | 1 | 16 | +15 | 5.54 / 5.08 |
| Tears of Steel | 13 | 19 | +6 | 5.86 / 6.01 |
| Elephants Dream | 15 | 17 | +2 | 8.54 / 7.04 |
| Cosmos Laundromat | 14 | 18 | +4 | 5.51 / 4.78 |
| Caminandes | 19 | 23 | +4 | 6.82 / 6.08 |
| Spring Blender | 11 | 14 | +3 | 5.77 / 7.53 |
| Sprite Fright | 18 | 22 | +4 | 5.02 / 5.27 |
| Charge Blender | 7 | 9 | +2 | 6.03 / 6.79 |
| Agent 327 | 11 | 15 | +4 | 5.77 / 7.32 |
| Duck and Cover | 12 | 20 | +8 | 7.28 / 6.59 |
| A Trip to the Moon 1902 | 12 | 17 | +5 | 7.54 / 6.76 |
| Viaje a la Luna 1902 | 12 | 19 | +7 | 6.27 / 5.53 |
| NASA Apollo 11 | 14 | 18 | +4 | 6.02 / 6.02 |
| NASA Artemis | 22 | 24 | +2 | 8.02 / 6.79 |
| International Space Station | 28 | 25 | -3 | 5.51 / 4.81 |
| RTVC N.N. | 2 | 6 | +4 | 5.78 / 7.52 |
| open anime animation | 5 | 3 | -2 | 18.18 / 30.85 |

La versión nueva admite idioma desconocido en consultas explícitas de español;
la anterior lo descartaba. Esta mejora no demuestra doblaje: CSV/JSON separan
idioma español declarado y desconocido. El subconjunto sin las dos consultas
explícitas de español permite comparar sin ese cambio de filtro.

En esas 18 consultas: mediana **13.5 → 18.5**, total **246 → 315**.

Los dominios contados son los hosts de las páginas/instancias de alojamiento
del resultado; no todos los nodos CDN ni hashes del contenido. Los orígenes son
páginas editoras explícitamente conservadas; cero no significa que no haya habido
un API o índice. Los errores contados son mensajes registrados, no un inventario
exhaustivo de cada solicitud: los detalles de fuentes pendientes están incompletos.
No se deduplican obras audiovisuales mediante huellas del contenido; sí URLs/IDs y
alias Uqload entre motores.

Una ejecución preliminar de seis consultas fue detenida al medir 11.659 ms para
ordenar 40 candidatos en el hilo UI. Tras cachear puntuaciones/contextos y mover
ese trabajo a segundo plano, el mismo fixture tardó 45 ms. Es una medición CPU;
no se contabilizó como reproducción real. Esa ejecución parcial no se mezcla
con esta comparación completa de 20 consultas.
