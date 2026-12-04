# OuyaLibre 0.10.0-alpha6 — búsqueda, mando y apertura de videos

Versión preliminar para **OUYA / Android 4.1.2 / API 16 / ARMv7**. Funciona en la consola sin PC encendida ni VLC externo.

## Novedades

- Búsqueda con mejor orden por título, idioma y año; modos rápida, amplia y profunda, caché de metadatos y catálogo público Rutube.
- Descubrimiento automático de enlaces Uqload publicados en páginas, iframes y descripciones. No hay catálogo global de Uqload ni se garantiza encontrar un título concreto.
- Lista más compacta, origen de cada resultado, orden y posición de navegación conservados, y deduplicación entre páginas.
- Corrección del foco del mando cuando reaparece el menú del reproductor.
- Avance y retroceso acumulados. En HLS VOD compatible, se abre el segmento de destino para evitar el salto del motor que podía congelar la imagen; el destino puede quedar unos segundos antes.
- Apertura más ligera: se retiran comprobaciones multimedia duplicadas de Uqload y la doble apertura del motor al reanudar HLS.
- Resolución cancelable con presupuesto de 20 s; aviso de conexión lenta a los 12 s y salida de la espera inicial a los 45 s, con Reintentar y Volver.

Se conservan IPTV/M3U, favoritos, historial, reanudación, subtítulos, volumen y las bibliotecas nativas de reproducción.

## Descargar e instalar

Instala **OuyaLibre-0.10.0-alpha6.apk** encima de la versión anterior, **sin desinstalar**, para conservar tus datos. Paquete `org.ouyalibre.tv`, versionCode **26**. Se adjuntan código/dependencias y `SHA256SUMS`. No se distribuye la clave privada de firma.

## Pruebas y límites

En una OUYA real: 11 comprobaciones de saltos HLS/mando, 2 de reanudación y continuidad de imagen, y 5 de conexión bloqueada/recuperación. En la muestra de Uqload, la apertura pasó aproximadamente de 39 a 22 segundos; la red y los servidores pueden cambiar ese tiempo. No es una prueba de estabilidad de todas las películas ni de todos los códecs.

La comparación de búsqueda del primer pase usó 20 consultas y ventanas de 45 s: 247 → 354 entradas con acceso multimedia comprobado; mediana 12.5 → 18.5. No son 354 películas distintas ni una promesa de duplicar resultados. Algunas fuentes seguían pendientes al corte. El informe completo está en `docs/BENCHMARK-0.10.0-pass1.md`.

La reproducción y el audio declarado dependen de la fuente. La búsqueda pública puede recibir límites de acceso. El salto por segmentos requiere HLS VOD ordinario compatible; no se eluden cuentas, pagos, CAPTCHA, permisos ni DRM. Solo debe usarse contenido al que tengas acceso autorizado. **Sigue siendo una alpha.**

## English

This OUYA/API16 update improves public-source search, compact result lists, source labels and pagination; restores controller focus when playback controls return; adds segment-based seeking for supported HLS VOD; and removes repeated startup work. Compatible HLS seeks may land a few seconds before the requested point. Unresponsive initial connections now leave loading after 45 seconds with retry/back controls available.

Install the APK over the previous version to retain local data. No external VLC, always-on PC or replacement firmware is needed. Availability, codecs and network performance remain source-dependent. The app does not include a movie catalog or bypass login, paid access or DRM. Corresponding source/dependencies and checksums are attached; original dependency licenses are retained.


---

## Historical search pass1 notes

# OuyaLibre 0.10.0 alpha — búsqueda pública y relevancia

Versión de desarrollo para Android 4.1.2 / API 16 / ARMv7. Conserva el paquete y
la clave local existente; no es una publicación estable. La rama principal no se
reescribe. El punto de restauración y los cambios locales 0.9.7 están guardados en Git.

Incorpora el catálogo público Rutube y su resolución HLS; ordena candidatos antes
de comprobarlos; conserva títulos Unicode; admite idioma desconocido con etiqueta
honesta y añade español estricto. Incluye modalidades con límites diferentes,
caché SQLite de metadatos, más metadatos públicos de descubrimiento y diagnóstico
de descartes/errores. La deduplicación reconoce alias de dominio Uqload. El menú
lateral, letra pequeña, lista estable, reproductor y todas las fuentes previas se
conservan. En ese primer pase no se modificaron PlayerActivity, EngineVideoView ni las bibliotecas; las correcciones posteriores del reproductor se describen arriba.

Dailymotion queda aislado: tres accesos multimedia comprobados no bastaron para
reproducir desde LibVLC (HTTP 403). Google Videos exigió JavaScript; Brave Videos
devolvió 429; Bing Videos solo produjo YouTube en la muestra. No se habilitan como
nuevas fuentes operativas. Los demás adaptadores propuestos sin pruebas compatibles
se documentan como pendientes, no como servicios universalmente imposibles.

La ampliación literal no inventa traducciones. La certificación universal de códecs,
la selección automática de cada resolución y el desglose completo por solicitud
HTTP siguen fuera de esta implementación. Los límites, pruebas reales, fallos y
referencias/licencias se detallan en [SEARCH-0.10.0](docs/SEARCH-0.10.0.md) y
[VERIFICATION](VERIFICATION.md). La comparación usa 20 consultas y ventanas de 45 s;
no equivale a esperar a que terminen todas las fuentes.

## Release history / Historial

## OuyaLibre 0.9.1 alpha — búsqueda ampliada y archivos públicos de Drive

**OUYA / Android 4.1 / ARMv7.** Descarga **OuyaLibre-0.9.1.apk** e instálala encima de la versión anterior, sin desinstalar, para conservar listas M3U, favoritos e historial. Funciona en la consola sin PC encendida ni VLC externo.

### Novedades

- Abre archivos públicos individuales de Google Drive mediante **Abrir enlace público**. Conserva la clave de recurso del enlace y acepta MP4/M4V/3GP entregados sin sesión. No utiliza cuenta de Google, claves API, servicios de pago ni servidor propio.
- Reconoce enlaces de Drive encontrados en la web. Añade una búsqueda de enlaces indexados mediante Bing, activable/desactivable en **Ajustes → Motores de búsqueda → Google Drive**.
- Incluye las mejoras de búsqueda de 0.9.0: SepiaSearch para descubrir vídeos en distintos servidores PeerTube, consultas alternativas acotadas, hasta 24 candidatos comprobados por fuente/página y validación alternada entre fuentes.
- Corrige la deduplicación que agrupaba vídeos distintos del mismo servidor PeerTube.
- La comprobación HLS prueba alternativas y segmentos actuales en directo, y respeta la URL final del manifiesto para sus enlaces relativos.

### Límites claros

**Drive no admite carpetas en esta versión.** Se rechazan páginas que requieren sesión, permisos, confirmación o cuyo acceso está limitado. Se reproduce el archivo original: no se convierte vídeo ni se garantiza cualquier códec/resolución. La búsqueda depende de enlaces publicados e indexados y del acceso a los buscadores; no es una búsqueda de todo Drive. No se confirmó ningún resultado nuevo de Drive para «Indiana Jones latino».

No se ha integrado un puente SearXNG. Google puede exigir una comprobación de acceso; Brave/DuckDuckGo y otros servicios pueden limitar solicitudes. La disponibilidad de una página no confirma que contenga la película completa ni su doblaje.

### Verificación en una OUYA real

- Drive: **19 comprobaciones** de enlaces, resourcekey, filtrado, acceso público real, rechazo de sesión/confirmación y transferencia por rangos.
- Reproductor: **7 comprobaciones** con un MP4 público de demostración; reproducción en el motor incorporado, avance, imagen real, audio decodificado, salto de posición y conservación de las listas IPTV. Se observaron 195 fotogramas y 768 bloques de audio decodificados durante una prueba breve; no equivale a una prueba auditiva prolongada de Bluetooth.
- Búsqueda: «Big Buck Bunny» produjo 43 enlaces comprobados en dos minutos entre Archive, OK.ru y varios servidores PeerTube. Son enlaces/versiones/extractos del mismo título, no 43 películas distintas. «Dexter latino» no produjo episodios verificables de la serie en español en las fuentes probadas.
- El código del motor de vídeo y PlayerActivity conserva exactamente los hashes de 0.8.2; se mantienen la corrección de imagen negra y los reintentos de HLS en directo.

**English:** adds anonymous individual Google Drive file playback and indexed-link discovery, plus bounded search expansion/global PeerTube discovery from 0.9.0. Drive folders are not supported. No account, paid API or always-on PC is required. Real OUYA checks covered media bytes, access rejection, range requests, native picture/audio decoding and seeking; search coverage remains dependent on public sources and search-engine access. Install over the previous app to retain local data.

**Assets:** APK, complete source/dependency ZIP and **SHA256SUMS**. Own code MIT; dependency licenses retained. Private signing keys, user playlists, account data and test video files are not distributed.

Apoyo voluntario / Support: [Ko-fi](https://ko-fi.com/enmanuelyepez) · [PayPal](https://paypal.me/EnmanuelFYepez).
