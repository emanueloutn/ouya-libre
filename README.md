# OuyaLibre 0.10.0-alpha6 — OUYA / Android 4.1.2

Pre-release on `codex/0.10.0-alpha-search`; package `org.ouyalibre.tv`, versionCode **26**.

[Download APK / Descargar APK](https://github.com/emanueloutn/ouya-libre/releases/tag/v0.10.0-alpha6)

Install over the previous app without uninstalling to retain lists, favorites and history.
This remains experimental. [Startup fixes](docs/STARTUP-0.10.0-alpha6.md) ·
[HLS seeking](docs/SEEK-0.10.0-alpha5.md) · [Search comparison](docs/BENCHMARK-0.10.0-pass1.md).

## Novedades / Changes

- Rutube: catálogo público, paginación y resolución independiente; acceso y reproducción real comprobados en OUYA.
- Clasificación por título, idioma declarado y año; normalización Unicode; idioma desconocido permitido y señalado; opción de español estricto.
- Modos rápida, amplia y profunda en el menú lateral; límites de 16/36/60 comprobaciones por fuente y presupuestos de 12/18/25 segundos.
- Caché SQLite de metadatos con caducidad; cada resultado vuelve a comprobarse. Descubrimiento adicional de Open Graph, JSON-LD VideoObject, video/source y URLs canónicas.
- Se conserva el descubrimiento automático de Uqload desde páginas, iframes y descripciones; se deduplican sus dominios `.com`/`.vc` sin perder la página de origen.
- Se conserva la lista compacta, mando, posición de navegación, IPTV, subtítulos, volumen, historial, favoritos, reanudación y las bibliotecas nativas de LibVLC. La interfaz del reproductor incorpora las correcciones de mando, saltos HLS y apertura documentadas.

**English:** adds public Rutube search/resolution, Unicode relevance ranking,
explicit/unknown language handling, bounded search modes, expiring metadata cache,
additional declared media discovery and clearer access/container evidence. Native decoder configuration is preserved; playback controls, HLS seeking and startup were updated. Dailymotion is not enabled: anonymous media
checks succeeded, but native playback received HTTP 403. Other investigated video
engines are not advertised as operational without a demonstrated resolver.

See [technical scope and limits](docs/SEARCH-0.10.0.md), [release notes](RELEASE-NOTES.md)
and [verification](VERIFICATION.md). Unknown language is not verified Spanish audio;
media accessibility is not a codec or playback guarantee. A real outside-OK Uqload
success remains unproven; cross-domain fixture tests are reported separately.

---

# Previous 0.9.1 guide / Guía histórica

[Download APK / Descargar APK](https://github.com/emanueloutn/ouya-libre/releases/tag/v0.9.1-alpha) · [Ko-fi](https://ko-fi.com/enmanuelyepez) · [PayPal](https://paypal.me/EnmanuelFYepez)

Free native video player and public-source search app for OUYA, Android 4.1 / API 16 and ARMv7. Runs on the console without an always-on PC. No app advertising, subscriptions, Google Play Services or external VLC installation required.

## New in 0.9.1 / Novedades

- **Public Google Drive files:** open an individual public MP4/M4V/3GP file through **Open public link / Abrir enlace público**. Resource keys supplied in the shared link are retained. Login, access limits and confirmation pages are rejected. No Google account, API key, paid service or PC server is required. Folder listings are **not supported**. Playback uses the original file, whose codec/resolution may exceed OUYA capabilities.
- **Indexed Drive links:** a configurable Google Drive source searches public links via Bing. Ordinary web results may also include Drive files, which were previously filtered out by a Google-domain rule. This is not a global Drive catalog and does not guarantee new film results. Toggle it under **Settings → Search engines → Google Drive**.
- **Search expansion from 0.9.0:** global PeerTube discovery through SepiaSearch, up to two bounded literal query variants, up to 24 media candidates checked per source/page, fair validation scheduling, and distinct IDs for videos hosted on the same PeerTube server. Explicit Spanish/Latino queries require Spanish indicated in title/metadata; this does not verify Latin American dubbing.
- **HLS checks:** try up to two eligible alternatives, use current live segments and resolve relative links against the redirected manifest URL.

**Español:** añade archivos públicos individuales de Drive, conserva el resourcekey del enlace y comprueba acceso sin sesión. Puedes pegar el enlace en **Abrir enlace público**. No lista carpetas. Amplía las consultas e incorpora búsqueda global de PeerTube; no promete encontrar todas las películas ni sustituye la cobertura de Google.

The video engine and PlayerActivity are byte-for-byte unchanged from the corrected 0.8.2 implementation. The subtitle-surface fix and bounded live-HLS recovery below are retained.

## Live HLS recovery in 0.8.2

If an IPTV HLS stream ends unexpectedly, OuyaLibre shows a recovery notice and retries after 5 and 10 seconds, for a maximum of two attempts. Leaving the player cancels delayed retries. An unexpected end does not hide the channel or edit the original M3U. Normal movie/VOD playback is not automatically restarted.

This addresses the case where A&E reported an ended stream while its server playlist later continued updating. It does not repair missing server fragments or guarantee continuous playback.

## Black-picture correction in 0.8.2

Version 0.8.1 could render video underneath an uninitialized subtitle surface: audio played while the screen stayed black, sometimes revealing a frame when leaving the player. Version 0.8.2 explicitly clears that surface to transparency when created or resized and starts it at a minimal size. Hardware video decoding stays enabled.

The failure was reproduced on a real OUYA, with decoded/displayed counters advancing under a black picture. Clearing only the subtitle surface exposed the running video without restarting the stream. The corrected app was then checked visually on Discovery and a real 1080p video opened through the app's history/source selector; the user confirmed the picture was visible without pressing Back.

## What's included

- Embedded legacy LibVLC engine with hardware video decoding and direct rendering when supported; Android system player remains an alternative.
- Import M3U files or URLs. Each playlist retains its own channel listing, groups, favorites and hidden-channel markers. No playlists or channels are bundled.
- Original M3U files stay intact. Restore hidden channels under **TV / IPTV → your playlist → Hidden channels**.
- Spanish and English interface, OUYA system keyboard option, favorites, history and resume.
- Controller navigation, multimedia volume, and playback controls that hide after five seconds. Press a controller key to reveal them; Y toggles visibility.
- Public MP4/HLS playback and searches across public catalogs and web sources. Access restrictions, logins, paywalls and CAPTCHA checks are not bypassed.

## Install / Actualizar

Download `OuyaLibre-0.9.1.apk` from Releases and check `SHA256SUMS`. Install it over the previous OuyaLibre version using the same package/signature; do not uninstall first if you want to retain local data. The app appears in **MAKE → Software**.

Descarga el APK de Releases e instálalo encima de la versión anterior. Conserva las listas, favoritos e historial. No incluye listas IPTV: importa tus propios archivos o enlaces en **TV / IPTV**.

## Tested and limitations

Tested on a real OUYA: local H.264 720p/1080p playback, MPEG Layer II audio in a real TS sample, controller/volume behavior, and three consecutive playback restarts. One 30-second live-channel observation recorded 884 displayed frames and no reported frame loss. These are short tests, not a guarantee for every stream or frame rate.

The confirmed subtitle-surface regression from 0.8.1 is corrected as described above. This does not guarantee compatibility with every stream or codec. Playlist resolution labels can be inaccurate: one channel labeled 1080p delivered a 544×480 interlaced sample.

Wi-Fi/Bluetooth interruptions remain under investigation. Server timeouts, missing HLS segments, unsupported codecs and changing search-engine access can still affect operation. Google may require JavaScript or an access check, and enabled search sources do not guarantee usable results. Audio language metadata does not reliably distinguish Latin American Spanish.

See [verification](VERIFICATION.md) and [hardware integration](HARDWARE-OUYA.md).

## Build from source

Windows, JDK 17 or 21, Android SDK platform 35/build-tools 35.0.0:

```powershell
.\build.ps1 -Sdk E:\SDK -Jdk 'C:\Program Files\Android\Android Studio\jbr'
```

The first build downloads the unchanged pinned LibVLC kit from release v0.8.1-alpha if native libraries are absent, verifies its SHA-256, and unpacks the binaries, bindings, license notices and upstream Android source archive. The complete source ZIP attached to the release already contains those files and builds without that download. The APK is written in the parent directory. The build requires an existing key at `signing/prototype.keystore`; it never generates a replacement maintainer key. For a fresh local clone, create your own RSA keystore first (store/key password `android`, compatible with the sample build script). A separately signed copy cannot update the maintainer-signed APK. The maintainer's private signing key is not distributed.

Own application code: MIT. Dependencies retain their original licenses; see [THIRD-PARTY.md](THIRD-PARTY.md) and `third-party/`. The separate VLC application's GPL interface is not incorporated.

## Apoyo voluntario / Support

Donations help maintain the project and do not unlock features: [Ko-fi](https://ko-fi.com/enmanuelyepez) · [PayPal](https://paypal.me/EnmanuelFYepez).
