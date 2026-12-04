# OuyaLibre 0.6

Se incorporaron búsqueda web general, búsqueda anónima de OK.ru y resolución de iframes públicos. Los candidatos solo aparecen tras resolver y comprobar datos del vídeo. Se priorizan títulos que declaran latino; el audio no se certifica automáticamente. Se omiten reseñas/tráilers reconocidos, títulos sin coincidencia, páginas sin vídeo y plataformas de pago conocidas.

Las búsquedas se cancelan al iniciar un vídeo para dejar de competir con la reproducción. La pantalla de reproducción muestra estadísticas del retransmisor cuando detecta una pausa prolongada: datos recibidos, búfer adicional, tiempo sin recibir datos y tipo de error de transporte.

El conector de OK.ru analiza los atributos JSON públicos completos y termina la lectura en cuanto los valida, en lugar de esperar a descargar scripts y contenido ajeno al reproductor. Nunca acepta un JSON incompleto para obtener una fuente.

## Límites observados el 6 de noviembre de 2026

La consulta general de Brave devolvió resultados de varios sitios desde la PC. Desde la OUYA recibió HTTP 429, incluso con la misma conexión de Internet y sin VPN. DuckDuckGo también requirió comprobación de acceso, y Bing no aportó candidatos pertinentes en la consulta de prueba. La app informa esos fallos y mantiene las otras fuentes; esto significa que la búsqueda general no está verificada como operativa en esa consola/red. No hay intermediario que requiera mantener la PC encendida.

La búsqueda pública de OK.ru y los datos de vídeo de enlaces reales sí respondieron en la consola. Algunas respuestas completas de página terminaron con EOF; el nuevo lector acotado evita depender de la cola de la página cuando el JSON del reproductor ya está completo y validado.

Comprobar una muestra de vídeo no garantiza el códec/perfil de todos los archivos ni la reproducción continua. Los vídeos de otros sitios solo funcionan cuando el resolver reconoce sus fuentes o iframes; no se ejecutan reproductores JavaScript arbitrarios, no se usan sesiones y no se omiten controles de acceso.
