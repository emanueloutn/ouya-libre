# Verificación del prototipo

## Actualización 0.6 — 6 de noviembre de 2026

En la OUYA física, ejecutando las clases de la APK 0.6 firmada, pasaron **33 comprobaciones**: 16 del nuevo conector/buscador y 17 del transporte existente. Las nuevas incluyen resultados web de otro dominio, exclusión de plataformas de pago y títulos no pertinentes, búsqueda/metadata real de OK.ru guardada para el ensayo, URL embebida, rechazo de dominios parecidos, títulos cortos, iframe anidado, muestra de datos multimedia, rechazo de HTML de acceso y HTTP 401, recuperación de un payload completo ante una cola HTTP cortada y rechazo de payload incompleto. Las páginas de prueba y el servidor local no forman parte del catálogo ni de la APK.

También se consultó la búsqueda de OK.ru en vivo y se recibieron datos reales de vídeo desde un enlace público. La búsqueda general de Brave devolvió candidatos de varios sitios en la PC, pero las solicitudes de la OUYA recibieron HTTP 429. Ambas usan la misma conexión sin VPN, según confirmó el usuario; no se aisló la causa del trato diferente al cliente. DuckDuckGo no entregó resultados sin comprobación de acceso, y Bing no aportó candidatos pertinentes para la consulta de prueba. La búsqueda general permanece limitada por esas respuestas externas, aunque su extracción de resultados pasó las pruebas.

Se corrigió que la búsqueda siguiera validando fuentes mientras se reproducía un resultado. El reproductor ahora expone estadísticas acotadas del retransmisor durante pausas prolongadas; la memoria de su búfer no incluye la caché interna de MediaPlayer.

Comparación controlada de reproducción: con salida Bluetooth A2DP hacia Aeropex, el audio consumió aproximadamente 18 segundos de muestras en 52 segundos reales, mientras la caché estaba llena y la CPU tenía poca carga. Tras reiniciar con esos audífonos apagados, el mismo vídeo de OK.ru a 720p (H.264 1280×532) avanzó de 02:50 a 03:41 en exactamente 51 segundos reales; decodificó de 521 a 1750 fotogramas con cero descartados. AudioTrack reportó 170 ms de latencia frente a 1070 ms antes y AudioFlinger cero escrituras retrasadas. Reinicio y retirada de la ruta Bluetooth se hicieron juntos, así que no se atribuye todo el efecto exclusivamente a uno de ellos. La escucha del audio latino no fue comprobada.

Las pruebas y cifras que siguen corresponden a las versiones anteriores, no a una repetición de todas las fuentes en la versión 0.6.

## Versiones anteriores

Fecha: 5 de noviembre de 2026.

Equipo real: OUYA Console, Android 4.1.2, API 16, armeabi-v7a, salida de vídeo 1920×1080. La APK se instaló con éxito en la consola. La firma se comprobó con el esquema v1 para API 16. No se usó un emulador como sustituto de estas comprobaciones.

Pruebas automáticas:

- La suite completa anterior al buffer anticipado terminó con **32 aserciones correctas en la OUYA**, ejecutando las clases del APK. Incluyó búsquedas reales en Internet Archive, PeerTube, NASA y RTVCPlay; resolución de MP4; bytes reales MP4; manifiesto HLS real; episodios; paginación; rechazo de certificados caducados, autofirmados y de nombre incorrecto; rangos HTTP; reescritura HLS; extracción de enlaces HTML; y errores de acceso restringido.
- La versión 0.5 terminó con **17 aserciones locales correctas en la OUYA**. Además de los casos de transporte local, comprobó que el nuevo buffer mantiene íntegros cinco MiB de datos al envolver su anillo de cuatro MiB. El ensayo genera y valida los datos por bloques, sin cargar los cinco MiB completos en un arreglo.
- Las pruebas de fuentes se ejecutaron contra sus API públicas. Los datos de ejemplo del servidor local solo pertenecen al ensayo de transporte y no se incluyen en los resultados de búsqueda ni en la APK de la aplicación.

Comprobaciones de interfaz y reproducción:

- Arranque y teclado de búsqueda en la OUYA.
- Búsqueda «n.n.»: 41 resultados y cero fuentes fallidas en esa consulta; el resultado de RTVCPlay apareció primero por su idioma español.
- Búsqueda «el club de la pelea»: 12 vídeos relacionados y cero fuentes fallidas en esa consulta. El análisis se identificó como reseña/análisis. No se verificó la disponibilidad de la película completa.
- Favorito N.N. guardado y visible en Favoritos.
- Navegación real por episodios de N.N.; botón O y navegación de lista comprobados.
- Episodio «El graduado»: más de cinco minutos de HLS; una muestra del reproductor reportó 9983 fotogramas y cero descartados.
- El mismo análisis que había reportado el usuario se abrió como MP4 de 1920×1080. El sistema identificó los decodificadores `OMX.Nvidia.h264.decode` y `OMX.Nvidia.eaacp.decoder`.
- La versión 0.5 avanzó desde el inicio hasta 6:14 en ese archivo sin cerrar la aplicación durante la observación. Hubo pausas por buffer vacío: no se considera una prueba de reproducción fluida sostenida.
- Tras salir, el historial conservó el punto de reproducción; antes se había observado un reinicio incorrecto a cero, corregido en la versión 0.4.
- Memoria PSS del proceso de la aplicación: aproximadamente 28 MiB en una medición con MP4 y lectura anticipada. No incluye toda la memoria de los servicios de medios del sistema y no constituye un máximo de consumo.

Limitaciones que siguen presentes:

- La calidad y continuidad dependen de la fuente, la red y el formato del archivo. En el MP4 de Internet Archive se observaron repetidos vaciados del buffer; el buffer adicional no eliminó todas las pausas. No se aisló definitivamente el servidor frente al enlace local como causa exclusiva.
- El catálogo es el de los conectores implementados. No es una búsqueda general de toda la web ni garantiza películas comerciales completas.
- No se verificaron todos los formatos, subtítulos, títulos, canales M3U ni todos los modelos de mando.
- El primer cierre reportado por el usuario no conservó una traza que permitiera establecer su causa. Se añadió un registro de cierres Java para futuras incidencias. Los reemplazos de APK durante el desarrollo también detuvieron la instancia anterior; esos cierres no se clasifican automáticamente como fallos de reproducción.

El proyecto sigue siendo un prototipo funcional y requiere más uso real para valorar estabilidad prolongada.
