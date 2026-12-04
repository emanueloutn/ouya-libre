OuyaLibre 0.9.3 reorganiza la pantalla principal para televisión:

- Menú lateral para buscar, favoritos, historial, enlaces públicos, IPTV, fuentes y ajustes.
- Más espacio vertical para la lista; título de 16 sp y origen de 12 sp en filas de 54 dp.
- Cada resultado muestra el dominio del enlace, la fuente que lo encontró y el idioma declarado. IPTV muestra el dominio del canal y el grupo.
- El estado de búsqueda ocupa un espacio fijo y los títulos largos se recortan; el título completo se puede consultar al abrir el elemento.
- Al empezar a navegar se conserva el orden de los resultados existentes. Los nuevos se añaden al final y las actualizaciones visuales esperan a que termine el desplazamiento.
- Identificadores estables para conservar selección y posición. Historial, favoritos e IPTV conservan el desplazamiento al volver de la reproducción.

Se conserva la compatibilidad base con Android 4.1.2/API 16, ARMv7 y mando de OUYA. La reproducción y la resolución de fuentes permanecen como en 0.9.2.

La prueba ListNavigationTest usa filas ficticias únicamente para reproducir llegadas tardías de resultados, desplazamiento y cambios de estado. No las presenta como búsquedas reales ni modifica historial o listas guardadas.
