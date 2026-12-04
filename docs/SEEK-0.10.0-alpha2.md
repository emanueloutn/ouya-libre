# Corrección de avance/retroceso y mando — alpha2

El usuario informó retrocesos grandes (por ejemplo, de 23 a 7 minutos) al avanzar
en Uqload/OK.ru, y pérdida del manejo con cruceta/O tras reaparecer los controles.
Esta petición justifica la modificación limitada de PlayerActivity y del punto de
entrada de seek en EngineVideoView. El punto de restauración anterior es
`codex/before-seek-fix-2b864c3`. No se cambian bibliotecas LibVLC, decodificación por
hardware, superficies de vídeo/subtítulos ni sus opciones de apertura.

## Cambio concreto

Antes, cada salto sumaba al tiempo que devolvía el motor y enviaba inmediatamente
otro seek. `pendingSeek` no se asignaba al solicitar un salto. Un tiempo nativo
atrasado o temporalmente cero podía convertirse en la base del siguiente salto y
en la posición guardada. La aplicación tampoco distinguía aceptación de la orden
de llegada real al destino.

Ahora `SeekState` mantiene por separado destino solicitado, último destino enviado
y posición confirmada. Las pulsaciones se acumulan sobre el destino pendiente y
se agrupan durante 300 ms. Se exige estabilidad cerca del destino; reproduciendo,
también debe avanzar el reloj. Una lectura temporal de cero o una regresión grande
no sustituye la posición confirmada. La espera tiene límites: una fuente que no
admite búsqueda o no confirma el salto muestra un aviso y permite Reintentar,
conservando el punto. No se afirma que esto pueda reparar un archivo remoto sin
índice válido o un servidor que no permita Range.

La barra de posición permite elegir un punto y usar la cruceta con pasos próximos
a 30 segundos, además de los botones existentes. Actualizar su indicador no genera
otro seek. Desde inicio usa el mismo mecanismo y conserva la pausa si estaba pausado.
El guardado/reintento/reanudación utiliza el destino pendiente o el punto confirmado,
en vez de un cero transitorio. IPTV en directo conserva su ruta de recuperación.

Los botones del reproductor aceptan foco también en modo táctil. Al mostrar el
menú se devuelve el foco al último control y el vídeo deja de ser candidato a foco;
al ocultarlo, el vídeo recupera el foco. Se evita que una pulsación que solo revela
el menú active accidentalmente otro control. La barra mantiene el foco mientras
se ajusta con la cruceta.

## Comprobación real y alcance

- Instalada y confirmada en OUYA: `0.10.0-alpha2`, versionCode 22, mismo paquete/firma.
- 22 comprobaciones de estado: pulsaciones sobre reloj atrasado, cero transitorio,
  dirección inversa, confirmación/pausa, límites, cancelación y tiempos de espera.
- 10 comprobaciones en OUYA con H264 local servido mediante HTTP Range retrasado:
  acumulación, inversión, llegada al destino, pausa y retorno del panel táctil a
  cruceta/O después de mostrar el menú.
- La prueba local previa al cambio pasó sus seis comprobaciones básicas. Por tanto,
  no se presenta como una reproducción negativa del fallo intermitente de Uqload.
  Las lecturas atrasadas se ejercitan de forma controlada y se solicita al usuario
  confirmación sobre su archivo real, sin interrumpir esa prueba con otra instalación.

Se guardó una copia privada de preferencias antes de actualizar. No se distribuye
en el código ni en los informes. No se reescribió la posición del usuario basándose
en una suposición sobre el minuto al que quería ir.

La comparación de 20 búsquedas corresponde a la fase de búsqueda previa (pass1):
247 → 354 resultados con acceso comprobado y mediana 12,5 → 18,5. No mide el avance
de vídeos ni demuestra que se haya alcanzado el objetivo de duplicar resultados.
