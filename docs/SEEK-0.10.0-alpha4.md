# Alpha4: congelaciÃƒÂ³n despuÃƒÂ©s del salto

El usuario confirmÃƒÂ³ que alpha2 y alpha3 seguÃƒÂ­an fallando. No se consideran correcciones verificadas. Alpha3 retirÃƒÂ³ la pausa automÃƒÂ¡tica del detector de regresiones del reloj.

El registro de la OUYA API16 contiene errores repetidos `Exception in MediaCodec.releaseOutputBuffer`, incluso con alpha3. Alpha4 selecciona `iomx,all` exclusivamente para fabricante OUYA y API16. Usa el mÃƒÂ³dulo IOMX incluido; otros dispositivos conservan la selecciÃƒÂ³n anterior. La alternativa Android sigue disponible. Las bibliotecas nativas no se modifican.

Se conserva el foco del mando. Se actualiza la prueba Uqload para exigir aumento de fotogramas mostrados y progreso del reloj durante 15 segundos despuÃƒÂ©s del salto, ademÃƒÂ¡s de la comprobaciÃƒÂ³n previa de posiciÃƒÂ³n. Esta prueba no demuestra estabilidad de todas las fuentes ni confirma el fallo intermitente durante una pelÃƒÂ­cula completa.

## Resultado fÃ­sico

La prueba real Uqload fallÃ³: inicio, audio, fotogramas iniciales y llegada de posiciÃ³n pasaron; la continuidad de fotogramas durante 15 segundos tras el salto fallÃ³. Alpha4 no resuelve el problema y no se recomienda. Se restaura el APK pass1 anterior a los cambios del reproductor, sin borrar datos. La reparaciÃ³n del avance queda pendiente.

## Investigación posterior con base estable

El usuario confirmó reproducción estable a 1080p en pass1, sin los cambios posteriores del reproductor. Las solicitudes Range sobre el enlace de la película devolvieron una lista HLS (`application/vnd.apple.mpegurl`); por tanto ese ensayo NO demuestra que el servidor rechace el avance: pedir rangos al manifiesto no comprueba los segmentos. Se investiga la lista HLS separadamente. El laboratorio de reinicio descartó su primera ejecución por duración cero/sin fotogramas; no valida ni invalida todavía `start-time`.
