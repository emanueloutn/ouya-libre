OuyaLibre 0.9.2 añade una fuente Uqload activable desde Ajustes → Motores de búsqueda. Consulta enlaces individuales de uqload.vc indexados por Bing. También admite pegarlos en «Enlace público» y resolverlos desde resultados web.

La resolución lee fuentes HTML de vídeo y configuraciones públicas de JWPlayer, incluidas las codificadas mediante diccionario base 36. No ejecuta JavaScript, inicia sesión, envía formularios ni solicita tokens por API. Comprueba la fuente antes de ofrecerla; las URL temporales se resuelven de nuevo al abrir el enlace. Las páginas con contraseña, desafíos o un bloqueo de reproducción activado se rechazan. Los cambios de formato del proveedor pueden requerir actualizar el analizador.

Se conserva minSdkVersion 16, targetSdkVersion 16, ARMv7, el reproductor, las bibliotecas nativas y los controles de OUYA de 0.9.1. Esto conserva la base de compatibilidad con Android 4.1.2; no certifica todos los códecs o variantes HLS del proveedor.

Validación: 29 comprobaciones locales del analizador, incluyendo la página pública facilitada por el usuario, enlaces válidos, dominios parecidos, contraseña, desafíos, fuentes HTML y configuración JWPlayer. Además, 7 comprobaciones reales PASS en OUYA Console con Android 4.1.2: resolución sin sesión, inicio, avance, 154 fotogramas mostrados, 617 bloques de audio decodificados, salto de posición y conservación de listas IPTV. El audio decodificado no constituye una prueba subjetiva de escucha. Versión 0.9.2 instalada; firma v1/v2/v3 verificada para API 16.

La búsqueda depende del índice público de Bing; no se garantiza que encuentre cualquier vídeo. Los archivos privados o retirados y los errores HTTP se notifican sin eludirlos.
