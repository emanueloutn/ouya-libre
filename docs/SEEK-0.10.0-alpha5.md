# Alpha5: búsqueda por segmentos HLS VOD

Base de reproducción: opciones y bibliotecas nativas de pass1, cuya reproducción normal a 1080p confirmó estable el usuario. Se retira la selección IOMX de alpha4: no resolvió el fallo.

La película del fallo publica HLS VOD (1699 segmentos, 8499.366 segundos). Pedir rangos al manifiesto no prueba el soporte de búsqueda. Reabrir con `start-time` no llegó al destino en la prueba física. El laboratorio sí abrió el segmento correspondiente a los 10 minutos: 355 fotogramas adicionales y unos 15 segundos de avance después del salto.

Alpha5 prepara en segundo plano una lista local, finita y en memoria, con los segmentos originales desde el destino. Las solicitudes de medios siguen yendo al servidor original. La posición mostrada y guardada suma el desplazamiento de la ventana. El salto puede aterrizar al comienzo del segmento que contiene el destino; no promete precisión por fotograma.

La reproducción actual continúa mientras se prepara el destino. El reinicio del motor solo ocurre una vez lista la ventana. Se conserva la acumulación de pulsaciones y el foco del mando. No hay guardia que pause la reproducción por regresiones del reloj.

Solo admite HLS VOD ordinario sin cifrado, rangos por segmento, mapas de inicialización ni discontinuidades. No convierte una transmisión en vivo en VOD. Si hay varias calidades, exige conservar las dimensiones actuales; no elige otra calidad a ciegas. Los manifiestos y direcciones temporales no se guardan en disco.

Validación de lógica en JVM: HlsSeekWindow 15 y SeekState 22. Esto no sustituye la prueba física de integración, que se registra aparte antes de instalar sobre la app del usuario.

## Resultado físico en copia aislada, antes de instalar

- Integración HLS con la película del fallo: 11 comprobaciones. Destino acumulado 630577 ms, reproducción desde 625701 ms; después 361 fotogramas frente a 1 inicial. Retroceso de cinco minutos: 340375 ms frente al objetivo 340842; después 359 fotogramas frente a 1 inicial. Salto en pausa y foco del mando pasaron.
- Reanudación guardada a 23 minutos: 1376994 ms; 11 a 373 fotogramas y unos 15 segundos de avance. Dos comprobaciones.
- MP4 H264 local sobre HTTP Range con demora: 10 comprobaciones, incluyendo acumulación, retroceso, pausa, modo táctil y botones OUYA.
- Las diez bibliotecas nativas son idénticas byte a byte a pass1. Empaquetado y firma verificados para minSdk 16.

Los fotogramas anteriores demuestran continuidad durante esos intervalos, no estabilidad de una película completa ni de todas las fuentes/calidades. La película probada ofrece 640x360; no debe describirse como una prueba de saltos a 1080p. El usuario confirmó por separado reproducción normal estable a 1080p en pass1.
