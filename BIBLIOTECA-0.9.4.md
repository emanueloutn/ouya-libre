OuyaLibre 0.9.4 añade una biblioteca local y la importación revisada de enlaces de Uqload desde una página pública.

Uso con el mando:

1. Abre «Biblioteca de enlaces» en el menú lateral.
2. Para guardar un enlace conocido, elige «Añadir enlace», pega su URL y escribe un título. El vídeo se comprueba antes de guardar.
3. Para extraer enlaces de una página, elige «Importar página» y pega su URL. Aparecen hasta 40 enlaces o iframes de uqload.vc, sin guardarse automáticamente.
4. Abre un candidato y elige «Guardar con título». Puedes cambiar el título antes de comprobarlo y guardarlo.
5. «Buscar en biblioteca» filtra los títulos y dominios guardados sin usar Internet. La búsqueda general también consulta la biblioteca y comprueba la accesibilidad antes de mostrar sus resultados.

Cada entrada conserva el enlace del vídeo y la página pública donde se encontró. La fila muestra el servidor del vídeo y el dominio de esa página; el detalle muestra ambas URL. Se pueden editar títulos o eliminar entradas desde «Opciones» sin borrar favoritos, historial ni listas IPTV.

La importación lee una sola página HTML, con un límite de 1 MiB. Lee referencias explícitas en enlaces e iframes; no ejecuta JavaScript, inicia sesión, envía formularios, enumera códigos de vídeo ni sigue páginas adicionales. Rechaza contraseñas y comprobaciones de acceso reconocibles. Si el sitio genera los enlaces dinámicamente o necesita acceso adicional, puede no encontrar candidatos.

La biblioteca admite 300 enlaces, sin duplicar la misma URL canónica de Uqload. Guarda las páginas originales, no las direcciones temporales del vídeo. La reproducción vuelve a resolver el enlace y puede fallar si el propietario retira el archivo o cambia sus permisos.

Se mantiene Android 4.1.2/API 16, ARMv7, los controles de OUYA y el reproductor de la versión anterior. La biblioteca no crea un catálogo global de Uqload ni garantiza que Bing encuentre nuevos títulos.
