OuyaLibre 0.9.6 incorpora enlaces de Uqload publicados en los resultados de OK.ru.

Uso: abre Buscar y escribe el título normalmente. Los enlaces externos encontrados y comprobados aparecen en la lista con su servidor y página de origen. No hay que copiar direcciones ni guardar una biblioteca manual.

Se corrigió la ruta pública de búsqueda de OK.ru: /video/search/{consulta}. El lector reconoce referencias literales en las descripciones y datos públicos del resultado coincidente. También puede revisar metadatos públicos de los vídeos y ofrecer Uqload en la selección de archivos conservando las fuentes nativas de OK.ru. Se excluyen resultados bloqueados, títulos ajenos, recomendaciones y anuncios.

Se admiten enlaces publicados de uqload.vc y del dominio antiguo uqload.com. Se conserva el enlace original y se siguen sus redirecciones HTTP normales; no se inventan identificadores ni se envían formularios de acceso. Una comprobación válida del archivo se reutiliza únicamente dentro de esa resolución, evitando una segunda petición que podía agotar el tiempo y descartar el resultado.

Prueba real en OUYA con Android 4.1.2:

- Consulta: el prisionero de azkaban latino.
- Se recibieron 7 resultados públicos relevantes de OK.ru.
- Se extrajo 1 enlace publicado: https://uqload.com/jvlfy5m8fwrn.html
- Página de procedencia: https://ok.ru/video/3095541254726
- El enlace pasó la comprobación real de vídeo accesible sin sesión mediante el resolver de OK.ru usado por la búsqueda.
- Pasaron 9 comprobaciones adicionales con metadatos de prueba: fuentes nativas, enlaces externos, procedencia, duplicados, dominios parecidos, recomendaciones y restricciones.

Esta prueba acredita el descubrimiento automático y la accesibilidad del vídeo. No se volvió a medir imagen y audio en este paso. PlayerActivity y EngineVideoView mantienen su código anterior. Se conserva API 16, ARMv7 y la interfaz lateral compacta.

Los resultados de otros títulos dependen de lo que publiquen las fuentes. Los vídeos retirados, privados o que requieran acceso adicional se descartan; no se garantiza encontrar cualquier película o serie.
