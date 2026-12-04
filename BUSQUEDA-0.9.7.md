OuyaLibre 0.9.7 aplica el descubrimiento de Uqload a los resultados generales, sin restringir el dominio de la página que publica el enlace.

- El resolver de páginas públicas busca enlaces e iframes explícitos de Uqload en el HTML. Sigue conservando el soporte de OK.ru y sus metadatos.
- El comprobador común también examina las referencias publicadas en la descripción de un resultado, independientemente de su proveedor.
- Cada vídeo externo comprobado se incorpora como una fila propia de Uqload, con la página de origen. Se eliminan duplicados, se filtran títulos ajenos y se conserva el resultado original cuando también puede reproducirse.
- La validación se realiza antes de mostrar el enlace. Se mantienen la navegación estable, la letra compacta, Android 4.1.2/API 16 y el reproductor de OUYA.

La revisión está limitada por el tiempo y tamaño de las páginas, hasta cuatro referencias de Uqload por página HTML y dos referencias en la descripción de cada resultado. Conserva la exploración limitada de iframes. No ejecuta JavaScript, inicia sesión ni envía formularios para superar restricciones. Por tanto, no garantiza compatibilidad con todo sitio o cadena de redirecciones.

Las pruebas controladas incluyen páginas de dos dominios distintos de OK.ru, procedencia, duplicados, conservación del vídeo original y restricciones de acceso. La prueba real de regresión vuelve a consultar «el prisionero de azkaban latino» y comprueba el enlace público encontrado en OK.ru. Los dominios de las pruebas controladas no se presentan como descubrimientos reales de otros sitios.
