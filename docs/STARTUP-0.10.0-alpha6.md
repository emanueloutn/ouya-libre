# Alpha6: apertura de videos

Se conserva la búsqueda de alpha5 y la configuración del decodificador. Las diez bibliotecas nativas coinciden byte a byte con pass1.

## Causas corregidas

UqloadSource.resolve descargaba listas y muestras de segmentos con Playable.probe antes de entregar las opciones al reproductor. Esa comprobación repetía trabajo del filtro de resultados y del propio motor. La resolución ahora solo lee las declaraciones públicas, mantiene las barreras de acceso y deja la comprobación de reproducción al motor. La búsqueda continúa usando Playable.inspect/probe; no se marcan streams sin comprobar como probados.

La reanudación HLS abría primero el comienzo del video y después reiniciaba el motor en la ventana de segmentos guardada. Ahora prepara esa ventana antes de crear el motor. Si la variante no admite esa preparación, conserva la ruta original de apertura. Las preparaciones canceladas se invalidan y cancelan; no deben sustituir un video elegido después.

La resolución desde la lista tiene un presupuesto de 20 segundos y cancelar el diálogo cancela el trabajo. Al conectar, un aviso aparece a los 12 segundos y la espera inicial termina a los 45 segundos con controles visibles de Reintentar/Volver. Una fuente lenta o retirada puede seguir fallando; no se promete carga instantánea.

## Evidencia física

Pruebas aisladas en la misma OUYA API16, enlaces obtenidos del historial del usuario; direcciones y capturas privadas no se publican. Las condiciones externas y las cachés de los proveedores no están controladas.

- Uqload alpha5: resolución 21429 ms, primer fotograma 17415 ms después de abrir el motor; total aproximado 38.8 s. Alpha6: resolución 5820 ms, primer fotograma 16515 ms; total 22340 ms. No es una promesa de ese tiempo para todos los videos.
- Internet Archive: pass1 3309 ms de resolución y 22403 ms hasta imagen; alpha5 1705/15487 ms; alpha6 1731/11957 ms, total 13688 ms. Estos datos muestran variación de red; no prueban que alpha5 haya empeorado el decodificador de Archive.
- El enlace de OK.ru ensayado ya no devolvió una fuente pública compatible; no se intentó eludir esa limitación.
- Reanudación a 23 minutos en alpha6: imagen a los 17690 ms, posición 1376952 ms; 10 a 372 fotogramas en los siguientes 15 segundos. Dos comprobaciones.
- Servidor HTTP local que nunca envía cabeceras: salida de la espera a los 45335 ms, controles disponibles y otro video H264 abre después. Cinco comprobaciones.
- Parser y barreras de acceso Uqload: 28 comprobaciones de lógica JVM; esto no es certificación física del acceso a cada proveedor.

Se descartaron dos cambios de transporte: resolver redirecciones antes del motor no mejoró el tiempo observado; pasar Archive por LocalProxy empeoró la apertura. No se activaron en el producto.
